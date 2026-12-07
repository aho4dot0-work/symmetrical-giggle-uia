#!/usr/bin/env bash
set -euo pipefail

# Start backend development services and infrastructure
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/lib-dev-scripts.sh"

ensure_dirs

echo "Starting development stack..."

check_dependencies || {
  echo "Install missing dependencies and retry. See docs/scripts.md"
  exit 1
}

start_docker_compose "$ROOT_DIR/backend"

# Wait for database to be ready before starting backend
wait_for_db 60

# Start backend in the background with PID and log files
export BACKEND_PORT=${BACKEND_PORT:-8081}

start_backend "$ROOT_DIR/backend" "$PIDS_DIR/backend.pid" "$LOG_DIR/backend.log"

echo ""
echo "✓ Startup complete. Open the following URLs:"
echo "  Backend API: http://localhost:${BACKEND_PORT}"
echo "  Swagger:     http://localhost:${BACKEND_PORT}/swagger-ui/index.html"
echo ""
echo "Logs:"
echo "  Backend: $LOG_DIR/backend.log"
echo ""
