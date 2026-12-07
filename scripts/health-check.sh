#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/lib-dev-scripts.sh"

BACKEND_PORT=${BACKEND_PORT:-8081}
POSTGRES_PORT=${POSTGRES_PORT:-5432}
REDIS_PORT=${REDIS_PORT:-6379}

echo "Running health checks..."

ok=true

echo -n "Checking backend health... "
if curl -fsS "http://localhost:${BACKEND_PORT}/actuator/health" >/dev/null 2>&1; then
  echo "✓ Backend healthy"
else
  echo "✗ Backend unreachable (http://localhost:${BACKEND_PORT}/actuator/health)"
  ok=false
fi

echo -n "Checking Swagger... "
if curl -fsS "http://localhost:${BACKEND_PORT}/swagger-ui/index.html" >/dev/null 2>&1; then
  echo "✓ Swagger reachable"
else
  echo "✗ Swagger unreachable"
  ok=false
fi

echo -n "Checking PostgreSQL port... "
if timeout 2 bash -c "echo > /dev/null" 2>/dev/null; then
  # Try different port check methods
  if (exec 3<>/dev/tcp/localhost/$POSTGRES_PORT) 2>/dev/null; then
    exec 3>&-
    echo "✓ PostgreSQL listening on $POSTGRES_PORT"
  elif command -v nc >/dev/null 2>&1 && nc -z localhost $POSTGRES_PORT >/dev/null 2>&1; then
    echo "✓ PostgreSQL listening on $POSTGRES_PORT"
  else
    echo "✗ PostgreSQL not reachable on $POSTGRES_PORT"
    ok=false
  fi
else
  echo "✗ PostgreSQL not reachable on $POSTGRES_PORT"
  ok=false
fi

echo -n "Checking Docker containers... "
if docker compose -f "$ROOT_DIR/backend/docker-compose.yml" ps >/dev/null 2>&1; then
  echo "✓ Docker Compose containers present"
else
  echo "✗ Docker Compose not responding"
  ok=false
fi

if [ "$ok" = true ]; then
  echo ""
  echo "✓ All services healthy."
  exit 0
else
  echo ""
  echo "✗ One or more checks failed. See above for details."
  exit 2
fi
