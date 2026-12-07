#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "$BASH_SOURCE")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
BACKEND_DIR="$ROOT_DIR/backend"
ENV_FILE="$BACKEND_DIR/.env"
source "$SCRIPT_DIR/lib-dev-scripts.sh"

if [[ ! -f "$ENV_FILE" ]]; then
  cp "$BACKEND_DIR/.env.template" "$ENV_FILE"
  echo "Created backend/.env. Configure POSTGRES_PASSWORD, SPRING_DATASOURCE_PASSWORD and JWT_SECRET, then retry."
  exit 1
fi

set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

if [[ -z "$POSTGRES_PASSWORD" || "$POSTGRES_PASSWORD" == CHANGE_ME_* ]]; then
  echo "Replace POSTGRES_PASSWORD in backend/.env."; exit 1
fi
if [[ -z "$JWT_SECRET" ]] || [ "$(printf %s "$JWT_SECRET" | wc -c)" -lt 32 ]; then
  echo "JWT_SECRET must contain at least 32 characters. Generate it with: openssl rand -hex 32"; exit 1
fi
if [[ -z "$SPRING_DATASOURCE_PASSWORD" ]]; then SPRING_DATASOURCE_PASSWORD="$POSTGRES_PASSWORD"; fi
if [[ "$SPRING_DATASOURCE_PASSWORD" != "$POSTGRES_PASSWORD" ]]; then
  echo "SPRING_DATASOURCE_PASSWORD must match POSTGRES_PASSWORD."; exit 1
fi
export SPRING_DATASOURCE_PASSWORD
export SPRING_DATASOURCE_URL
export SPRING_DATASOURCE_USERNAME
export BACKEND_PORT
SPRING_DATASOURCE_URL="${SPRING_DATASOURCE_URL:-jdbc:postgresql://localhost:5432/$POSTGRES_DB}"
SPRING_DATASOURCE_USERNAME="${SPRING_DATASOURCE_USERNAME:-$POSTGRES_USER}"
BACKEND_PORT="${BACKEND_PORT:-8081}"

ensure_dirs
check_dependencies
start_docker_compose "$BACKEND_DIR"
wait_for_db 60
start_backend "$BACKEND_DIR" "$PIDS_DIR/backend.pid" "$LOG_DIR/backend.log"
echo "Backend: http://localhost:$BACKEND_PORT"
echo "Swagger: http://localhost:$BACKEND_PORT/swagger-ui/index.html"
