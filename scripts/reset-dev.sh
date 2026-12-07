#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/lib-dev-scripts.sh"

KEEP_DB=false
while [ "$#" -gt 0 ]; do
  case "$1" in
    --keep-database|-k)
      KEEP_DB=true
      shift
      ;;
    *)
      shift
      ;;
  esac
done

echo "Resetting development environment"

"$SCRIPT_DIR/stop-dev.sh"

if [ "$KEEP_DB" = false ]; then
  echo "Removing Docker volumes and data..."
  (cd "$ROOT_DIR/backend" && docker compose down --volumes)
else
  echo "Preserving database volumes (--keep-database)"
  (cd "$ROOT_DIR/backend" && docker compose down)
fi

echo "Cleaning backend build artifacts..."
(cd "$ROOT_DIR/backend" && if [ -x ./gradlew ]; then ./gradlew clean || true; else gradle -p . clean || true; fi)


echo "Reset complete. Recreate backend/.env from template if needed."
