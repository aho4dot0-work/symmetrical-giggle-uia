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
    -h|--help)
      echo "Usage: ./scripts/reset-dev.sh [--keep-database]"
      exit 0
      ;;
    *)
      echo "Unknown option: $1" >&2
      exit 2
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
if [ -x "$ROOT_DIR/backend/gradlew" ]; then
  (cd "$ROOT_DIR/backend" && ./gradlew clean)
elif command -v gradle >/dev/null 2>&1; then
  gradle -p "$ROOT_DIR/backend" clean
else
  echo "Gradle wrapper and Gradle installation are both unavailable." >&2
  exit 1
fi


echo "Reset complete. Recreate backend/.env from template if needed."
