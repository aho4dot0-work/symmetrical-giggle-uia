#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/lib-dev-scripts.sh"

echo "Restarting development stack..."

"$SCRIPT_DIR/stop-dev.sh"
"$SCRIPT_DIR/start-dev.sh"

echo "Restart complete."
