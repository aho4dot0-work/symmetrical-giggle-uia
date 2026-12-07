#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
CD_BACKEND="$ROOT_DIR/backend"
BACKEND_PORT=${BACKEND_PORT:-8081}

echo "Starting infrastructure..."
docker compose -f "$CD_BACKEND/docker-compose.yml" up -d

if [ ! -f "$CD_BACKEND/.env" ]; then
  cp "$CD_BACKEND/.env.template" "$CD_BACKEND/.env"
fi

echo "Starting backend (bootRun) in background..."
cd "$CD_BACKEND"
nohup ./gradlew bootRun > build/bootRun.log 2>&1 &
GRADLE_RUN_PID=$!
echo $GRADLE_RUN_PID > build/bootRun.pid

echo "Waiting for backend /actuator/health to be UP (timeout 120s)..."
HEALTH_URL="http://localhost:${BACKEND_PORT:-8081}/actuator/health"
SECONDS=0
until curl -sSf "$HEALTH_URL" | grep -q 'UP' || [ $SECONDS -gt 120 ]; do
  sleep 2
done

if [ $SECONDS -gt 120 ]; then
  echo "✗ Backend did not become healthy within timeout. See $CD_BACKEND/build/bootRun.log"
  tail -n 100 "$CD_BACKEND/build/bootRun.log"
  exit 1
fi

echo "✓ Backend is healthy. Running e2e tests..."
./gradlew e2eTest

EXIT_CODE=$?

echo "Stopping backend..."
if [ -f build/bootRun.pid ]; then
  kill $(cat build/bootRun.pid) || true
  rm -f build/bootRun.pid
fi

echo "Tearing down infrastructure..."
docker compose -f "$CD_BACKEND/docker-compose.yml" down --volumes

exit $EXIT_CODE
