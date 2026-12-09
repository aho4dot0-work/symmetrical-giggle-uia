#!/usr/bin/env bash
set -Eeuo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
BACKEND_DIR="$ROOT_DIR/backend"
COMPOSE_FILE="$BACKEND_DIR/docker-compose.yml"
ENV_FILE="$BACKEND_DIR/.env"
LOG_DIR="$BACKEND_DIR/build/multi-instance-e2e"
FIRST_PID=""
SECOND_PID=""
COMPOSE_STARTED=false
INITIAL_RUNNING_SERVICES=""
TIMEOUT_SECONDS="${REALTIME_E2E_TIMEOUT_SECONDS:-180}"

usage() {
  cat <<'EOF'
Usage: bash scripts/run-realtime-multi-instance-e2e.sh [options]

Options:
  --timeout SECONDS   Maximum wait for infrastructure and Backend startup (default: 180)
  --help              Show this help

The script starts shared Docker infrastructure, builds the Backend, starts two
independent Backend JVM processes with distinct RabbitMQ instance IDs, runs the
multi-process Realtime E2E test, and stops only the processes and services it
started. Docker volumes are preserved.
EOF
}

while (($#)); do
  case "$1" in
    --timeout)
      (($# >= 2)) || { echo "Missing value for --timeout" >&2; exit 2; }
      TIMEOUT_SECONDS="$2"
      shift 2
      ;;
    --help|-h)
      usage
      exit 0
      ;;
    *)
      echo "Unknown option: $1" >&2
      usage >&2
      exit 2
      ;;
  esac
done

[[ "$TIMEOUT_SECONDS" =~ ^[1-9][0-9]*$ ]] || {
  echo "Timeout must be a positive integer." >&2
  exit 2
}

for command_name in docker curl java; do
  command -v "$command_name" >/dev/null 2>&1 || {
    echo "Required command is unavailable: $command_name" >&2
    exit 1
  }
done

docker compose version >/dev/null 2>&1 || {
  echo "Docker Compose plugin is unavailable." >&2
  exit 1
}
[[ -x "$BACKEND_DIR/gradlew" ]] || {
  echo "Gradle wrapper is missing or not executable: $BACKEND_DIR/gradlew" >&2
  exit 1
}
[[ -f "$COMPOSE_FILE" ]] || {
  echo "Docker Compose file not found: $COMPOSE_FILE" >&2
  exit 1
}

if [[ ! -f "$ENV_FILE" ]]; then
  cp "$BACKEND_DIR/.env.template" "$ENV_FILE"
  echo "Created backend/.env from the repository template. Configure the required values and run again."
  exit 1
fi

set -a
# The local environment file is maintained by the repository owner.
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

: "${POSTGRES_DB:?Set POSTGRES_DB in backend/.env}"
: "${POSTGRES_USER:?Set POSTGRES_USER in backend/.env}"
: "${POSTGRES_PASSWORD:?Set POSTGRES_PASSWORD in backend/.env}"
: "${JWT_SECRET:?Set JWT_SECRET in backend/.env}"
if [[ "$POSTGRES_PASSWORD" == CHANGE_ME_* ]]; then
  echo "Replace the POSTGRES_PASSWORD placeholder in backend/.env." >&2
  exit 1
fi
if (("${#JWT_SECRET}" < 32)); then
  echo "JWT_SECRET must contain at least 32 characters. Generate one with: openssl rand -hex 32" >&2
  exit 1
fi

: "${SPRING_DATASOURCE_PASSWORD:=$POSTGRES_PASSWORD}"
: "${SPRING_DATASOURCE_USERNAME:=${POSTGRES_USER}}"
: "${SPRING_DATASOURCE_URL:=jdbc:postgresql://localhost:${POSTGRES_PORT:-5432}/${POSTGRES_DB}}"
if [[ "$SPRING_DATASOURCE_PASSWORD" != "$POSTGRES_PASSWORD" ]]; then
  echo "SPRING_DATASOURCE_PASSWORD must match POSTGRES_PASSWORD for the Compose database." >&2
  exit 1
fi

: "${RABBITMQ_DEFAULT_USER:=guest}"
: "${RABBITMQ_DEFAULT_PASS:=guest}"
: "${SPRING_RABBITMQ_HOST:=localhost}"
: "${SPRING_RABBITMQ_PORT:=5672}"
: "${SPRING_RABBITMQ_USERNAME:=$RABBITMQ_DEFAULT_USER}"
: "${SPRING_RABBITMQ_PASSWORD:=$RABBITMQ_DEFAULT_PASS}"
if [[ "$SPRING_RABBITMQ_USERNAME" != "$RABBITMQ_DEFAULT_USER" || "$SPRING_RABBITMQ_PASSWORD" != "$RABBITMQ_DEFAULT_PASS" ]]; then
  echo "SPRING_RABBITMQ_USERNAME/PASSWORD must match the RabbitMQ credentials used by Docker Compose." >&2
  exit 1
fi

: "${BACKEND_PORT:=8081}"
: "${REALTIME_SECOND_BACKEND_PORT:=8082}"
: "${REALTIME_FIRST_INSTANCE_ID:=realtime-e2e-a}"
: "${REALTIME_SECOND_INSTANCE_ID:=realtime-e2e-b}"
if [[ "$BACKEND_PORT" == "$REALTIME_SECOND_BACKEND_PORT" ]]; then
  echo "BACKEND_PORT and REALTIME_SECOND_BACKEND_PORT must be different." >&2
  exit 1
fi
if [[ "$REALTIME_FIRST_INSTANCE_ID" == "$REALTIME_SECOND_INSTANCE_ID" ]]; then
  echo "The two Backend processes must use different Realtime broker instance IDs." >&2
  exit 1
fi

: "${APP_REALTIME_OUTBOX_POLL_INTERVAL:=PT1S}"
: "${APP_REALTIME_OUTBOX_ROUTING_KEY:=message.lifecycle}"
: "${ELASTICSEARCH_HTTP_PORT:=9200}"
: "${REDIS_PORT:=6379}"
: "${MAILPIT_SMTP_PORT:=1025}"
: "${MAILPIT_HTTP_PORT:=8025}"
: "${SPRING_REDIS_HOST:=localhost}"
: "${SPRING_REDIS_PORT:=$REDIS_PORT}"
: "${SPRING_ELASTICSEARCH_URIS:=http://localhost:$ELASTICSEARCH_HTTP_PORT}"
: "${SPRING_MAIL_HOST:=localhost}"
: "${SPRING_MAIL_PORT:=$MAILPIT_SMTP_PORT}"
: "${SPRING_MAIL_AUTH:=false}"
: "${SPRING_MAIL_STARTTLS_ENABLE:=false}"
: "${SPRING_MAIL_STARTTLS_REQUIRED:=false}"
: "${SPRING_MAIL_USERNAME:=}"
: "${SPRING_MAIL_PASSWORD:=}"
: "${APP_REALTIME_DLQ_OPERATIONS_ENABLED:=false}"

# The e2e profile intentionally disables RabbitMQ; this suite requires the local runtime profile.
SPRING_PROFILES_ACTIVE="${REALTIME_E2E_SPRING_PROFILE:-local}"
if [[ ",$SPRING_PROFILES_ACTIVE," == *",e2e,"* ]]; then
  echo "The e2e Spring profile disables RabbitMQ. Use REALTIME_E2E_SPRING_PROFILE=local or another broker-enabled profile." >&2
  exit 1
fi
APP_REALTIME_BROKER_ENABLED=true

export SPRING_DATASOURCE_PASSWORD SPRING_DATASOURCE_USERNAME SPRING_DATASOURCE_URL
export SPRING_RABBITMQ_HOST SPRING_RABBITMQ_PORT SPRING_RABBITMQ_USERNAME SPRING_RABBITMQ_PASSWORD
export SPRING_REDIS_HOST SPRING_REDIS_PORT SPRING_ELASTICSEARCH_URIS
export SPRING_MAIL_HOST SPRING_MAIL_PORT SPRING_MAIL_AUTH SPRING_MAIL_STARTTLS_ENABLE SPRING_MAIL_STARTTLS_REQUIRED
export SPRING_MAIL_USERNAME SPRING_MAIL_PASSWORD
export SPRING_PROFILES_ACTIVE APP_REALTIME_BROKER_ENABLED APP_REALTIME_OUTBOX_POLL_INTERVAL
export APP_REALTIME_OUTBOX_ROUTING_KEY APP_REALTIME_DLQ_OPERATIONS_ENABLED

mkdir -p "$LOG_DIR"
rm -f "$LOG_DIR/backend-a.log" "$LOG_DIR/backend-b.log"

stop_backend_process() {
  local pid="$1"
  if [[ -z "$pid" ]] || ! kill -0 "$pid" 2>/dev/null; then
    return 0
  fi
  kill "$pid" 2>/dev/null || true
  for _ in {1..10}; do
    kill -0 "$pid" 2>/dev/null || break
    sleep 1
  done
  if kill -0 "$pid" 2>/dev/null; then
    kill -9 "$pid" 2>/dev/null || true
  fi
  wait "$pid" 2>/dev/null || true
}

cleanup() {
  local status=$?
  trap - EXIT INT TERM
  stop_backend_process "$SECOND_PID"
  stop_backend_process "$FIRST_PID"

  if [[ "$COMPOSE_STARTED" == true ]]; then
    while IFS= read -r service; do
      [[ -n "$service" ]] || continue
      if ! grep -Fxq -- "$service" <<<"$INITIAL_RUNNING_SERVICES"; then
        docker compose -f "$COMPOSE_FILE" stop "$service" >/dev/null 2>&1 || true
      fi
    done < <(docker compose -f "$COMPOSE_FILE" ps --services --filter status=running 2>/dev/null || true)
  fi
  exit "$status"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

wait_for_service() {
  local label="$1"
  shift
  local deadline=$((SECONDS + TIMEOUT_SECONDS))
  until "$@" >/dev/null 2>&1; do
    if ((SECONDS >= deadline)); then
      echo "$label did not become ready within $TIMEOUT_SECONDS seconds." >&2
      return 1
    fi
    sleep 2
  done
  echo "$label is ready."
}

echo "Validating Docker Compose configuration..."
docker compose -f "$COMPOSE_FILE" config --quiet
INITIAL_RUNNING_SERVICES="$(docker compose -f "$COMPOSE_FILE" ps --services --filter status=running 2>/dev/null || true)"
COMPOSE_STARTED=true

echo "Starting shared PostgreSQL, RabbitMQ, Redis, Elasticsearch and Mailpit services..."
docker compose -f "$COMPOSE_FILE" up -d

wait_for_service "PostgreSQL" docker compose -f "$COMPOSE_FILE" exec -T postgres pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB"
wait_for_service "RabbitMQ" docker compose -f "$COMPOSE_FILE" exec -T rabbitmq rabbitmq-diagnostics -q ping
wait_for_service "Redis" docker compose -f "$COMPOSE_FILE" exec -T redis redis-cli ping
wait_for_service "Elasticsearch" curl --silent --show-error --fail "http://localhost:$ELASTICSEARCH_HTTP_PORT"
wait_for_service "Mailpit" curl --silent --show-error --fail "http://localhost:$MAILPIT_HTTP_PORT/api/v1/info"

echo "Building Backend application..."
(
  cd "$BACKEND_DIR"
  ./gradlew --no-daemon bootJar
)

shopt -s nullglob
jars=("$BACKEND_DIR"/build/libs/*.jar)
shopt -u nullglob
boot_jars=()
for jar in "${jars[@]}"; do
  [[ "$jar" == *-plain.jar ]] || boot_jars+=("$jar")
done
if (("${#boot_jars[@]}" != 1)); then
  echo "Expected exactly one executable Backend JAR; found ${#boot_jars[@]}." >&2
  exit 1
fi
BACKEND_JAR="${boot_jars[0]}"

FIRST_BACKEND_PORT="$BACKEND_PORT"
export APP_REALTIME_BROKER_INSTANCE_ID="$REALTIME_FIRST_INSTANCE_ID"
export BACKEND_PORT="$FIRST_BACKEND_PORT"
echo "Starting first Backend process on port $FIRST_BACKEND_PORT..."
java -jar "$BACKEND_JAR" >"$LOG_DIR/backend-a.log" 2>&1 &
FIRST_PID=$!

export APP_REALTIME_BROKER_INSTANCE_ID="$REALTIME_SECOND_INSTANCE_ID"
export BACKEND_PORT="$REALTIME_SECOND_BACKEND_PORT"
echo "Starting second Backend process on port $REALTIME_SECOND_BACKEND_PORT..."
java -jar "$BACKEND_JAR" >"$LOG_DIR/backend-b.log" 2>&1 &
SECOND_PID=$!

wait_for_backend() {
  local port="$1"
  local pid="$2"
  local label="$3"
  local log_file="$4"
  local deadline=$((SECONDS + TIMEOUT_SECONDS))
  until curl --silent --show-error --fail "http://localhost:$port/actuator/health" | grep -q '"status"[[:space:]]*:[[:space:]]*"UP"'; do
    if ! kill -0 "$pid" 2>/dev/null; then
      echo "$label Backend process exited before becoming healthy." >&2
      tail -n 100 "$log_file" >&2 || true
      return 1
    fi
    if ((SECONDS >= deadline)); then
      echo "$label Backend did not become healthy within $TIMEOUT_SECONDS seconds." >&2
      tail -n 100 "$log_file" >&2 || true
      return 1
    fi
    sleep 2
  done
  echo "$label Backend is healthy on port $port."
}

wait_for_backend "$FIRST_BACKEND_PORT" "$FIRST_PID" "First" "$LOG_DIR/backend-a.log"
wait_for_backend "$REALTIME_SECOND_BACKEND_PORT" "$SECOND_PID" "Second" "$LOG_DIR/backend-b.log"

export BASE_URL="http://localhost:$FIRST_BACKEND_PORT"
export REALTIME_SECOND_BASE_URL="http://localhost:$REALTIME_SECOND_BACKEND_PORT"
export MAILPIT_API_URL="${MAILPIT_API_URL:-http://localhost:$MAILPIT_HTTP_PORT}"

echo "Running cross-process Realtime verification..."
(
  cd "$BACKEND_DIR"
  ./gradlew --no-daemon e2eTest --tests com.ec.chat_backend.e2e.RealtimeMultiInstanceEndToEndTests
)

echo "Multi-process Realtime E2E verification succeeded."
