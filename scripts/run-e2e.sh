#!/usr/bin/env bash
set -Eeuo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
BACKEND_DIR="$ROOT_DIR/backend"
COMPOSE_FILE="$BACKEND_DIR/docker-compose.yml"
ENV_FILE="$BACKEND_DIR/.env"
TIMEOUT_SECONDS="${E2E_TIMEOUT_SECONDS:-120}"
REMOVE_VOLUMES=false
BASE_URL="${BASE_URL:-}"

usage() {
  cat <<'EOF'
Usage: ./scripts/run-e2e.sh [--base-url URL] [--timeout SECONDS] [--remove-volumes]
Options:
  --base-url URL       Backend URL used by the E2E tests
  --timeout SECONDS    Health-check timeout (default: 120)
  --remove-volumes     Remove Docker volumes after the run; deletes local service data
  -h, --help           Show this help
EOF
}
while (($#)); do
  case "$1" in
    --base-url) [[ $# -ge 2 ]] || { echo "Missing value for --base-url" >&2; exit 2; }; BASE_URL="$2"; shift 2 ;;
    --timeout) [[ $# -ge 2 ]] || { echo "Missing value for --timeout" >&2; exit 2; }; TIMEOUT_SECONDS="$2"; shift 2 ;;
    --remove-volumes) REMOVE_VOLUMES=true; shift ;;
    -h|--help) usage; exit 0 ;;
    *) echo "Unknown option: $1" >&2; usage >&2; exit 2 ;;
  esac
done

[[ "$TIMEOUT_SECONDS" =~ ^[1-9][0-9]*$ ]] || { echo "Timeout must be a positive integer." >&2; exit 2; }
command -v docker >/dev/null 2>&1 || { echo "Docker CLI is required." >&2; exit 1; }
command -v curl >/dev/null 2>&1 || { echo "curl is required." >&2; exit 1; }
[[ -x "$BACKEND_DIR/gradlew" ]] || { echo "Gradle wrapper is missing or not executable: $BACKEND_DIR/gradlew" >&2; exit 1; }
[[ -f "$COMPOSE_FILE" ]] || { echo "Docker Compose file not found: $COMPOSE_FILE" >&2; exit 1; }

if [[ ! -f "$ENV_FILE" ]]; then
  cp "$BACKEND_DIR/.env.template" "$ENV_FILE"
  echo "Created backend/.env from template. Configure required values and run again." >&2
  exit 1
fi
set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

if [[ -z "${POSTGRES_PASSWORD:-}" || "$POSTGRES_PASSWORD" == CHANGE_ME_* ]]; then
  echo "Set POSTGRES_PASSWORD in backend/.env." >&2; exit 1
fi
if [[ -z "${JWT_SECRET:-}" || "$(printf %s "$JWT_SECRET" | wc -c)" -lt 32 ]]; then
  echo "JWT_SECRET must contain at least 32 bytes. Generate one with: openssl rand -hex 32" >&2; exit 1
fi
if [[ -z "${SPRING_DATASOURCE_PASSWORD:-}" ]]; then SPRING_DATASOURCE_PASSWORD="$POSTGRES_PASSWORD"; fi
if [[ "$SPRING_DATASOURCE_PASSWORD" != "$POSTGRES_PASSWORD" ]]; then
  echo "SPRING_DATASOURCE_PASSWORD must match POSTGRES_PASSWORD." >&2; exit 1
fi
export SPRING_DATASOURCE_PASSWORD
export SPRING_DATASOURCE_URL="${SPRING_DATASOURCE_URL:-jdbc:postgresql://localhost:${POSTGRES_PORT:-5432}/${POSTGRES_DB:-myapp}}"
export SPRING_DATASOURCE_USERNAME="${SPRING_DATASOURCE_USERNAME:-${POSTGRES_USER:-appuser}}"
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-local}"
if [[ -z "$BASE_URL" ]]; then
  BACKEND_PORT="${BACKEND_PORT:-8081}"
  BASE_URL="http://localhost:$BACKEND_PORT"
else
  BASE_URL="${BASE_URL%/}"
  if [[ -z "${BACKEND_PORT:-}" ]]; then
    authority="${BASE_URL#*://}"
    authority="${authority%%/*}"
    if [[ "$authority" == *:* ]]; then
      BACKEND_PORT="${authority##*:}"
    elif [[ "$BASE_URL" == https://* ]]; then
      BACKEND_PORT=443
    else
      BACKEND_PORT=80
    fi
  fi
fi
export BACKEND_PORT BASE_URL

BOOT_RUN_PID=""
COMPOSE_STARTED=false
cleanup() {
  local exit_code=$?
  trap - EXIT INT TERM
  if [[ -n "$BOOT_RUN_PID" ]] && kill -0 "$BOOT_RUN_PID" >/dev/null 2>&1; then
    echo "Stopping Backend process $BOOT_RUN_PID..."
    kill "$BOOT_RUN_PID" 2>/dev/null || true
    for _ in {1..10}; do
      kill -0 "$BOOT_RUN_PID" >/dev/null 2>&1 || break
      sleep 1
    done
    if kill -0 "$BOOT_RUN_PID" >/dev/null 2>&1; then kill -9 "$BOOT_RUN_PID" 2>/dev/null || true; fi
    wait "$BOOT_RUN_PID" 2>/dev/null || true
  fi
  rm -f "$BACKEND_DIR/build/bootRun.pid"
  if [[ "$COMPOSE_STARTED" == true ]]; then
    echo "Stopping E2E infrastructure..."
    if [[ "$REMOVE_VOLUMES" == true ]]; then
      docker compose -f "$COMPOSE_FILE" down --volumes || exit_code=1
    else
      docker compose -f "$COMPOSE_FILE" down || exit_code=1
    fi
  fi
  exit "$exit_code"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

echo "Validating Docker Compose configuration..."
docker compose -f "$COMPOSE_FILE" config --quiet
echo "Starting E2E infrastructure..."
COMPOSE_STARTED=true
docker compose -f "$COMPOSE_FILE" up -d

mkdir -p "$BACKEND_DIR/build"
echo "Starting Backend..."
(
  cd "$BACKEND_DIR"
  nohup ./gradlew bootRun > build/bootRun.log 2>&1 &
  echo $! > build/bootRun.pid
  echo $!
) > "$BACKEND_DIR/build/bootRun.launcher"
BOOT_RUN_PID="$(cat "$BACKEND_DIR/build/bootRun.launcher")"
rm -f "$BACKEND_DIR/build/bootRun.launcher"

HEALTH_URL="$BASE_URL/actuator/health"
echo "Waiting for Backend health at $HEALTH_URL (timeout ${TIMEOUT_SECONDS}s)..."
healthy=false
for ((elapsed=0; elapsed<TIMEOUT_SECONDS; elapsed+=2)); do
  if curl --silent --show-error --fail "$HEALTH_URL" 2>/dev/null | grep -q '"status"[[:space:]]*:[[:space:]]*"UP"'; then
    healthy=true
    break
  fi
  sleep 2
done
if [[ "$healthy" != true ]]; then
  echo "Backend did not become healthy. Recent log output:" >&2
  tail -n 100 "$BACKEND_DIR/build/bootRun.log" >&2 || true
  exit 1
fi
echo "Backend is healthy. Running E2E tests against $BASE_URL..."
(cd "$BACKEND_DIR" && ./gradlew e2eTest)
