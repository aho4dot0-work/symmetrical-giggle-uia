#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/lib-dev-scripts.sh"

ensure_dirs

echo "Stopping development stack..."

# Stop backend using its PID file
stop_pidfile_process "$PIDS_DIR/backend.pid"

echo "Stopping Docker Compose services..."
stop_docker_compose "$ROOT_DIR/backend"

echo "Cleanup complete. Logs available in $LOG_DIR"
