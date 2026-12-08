#!/usr/bin/env bash
set -euo pipefail

# Shared helper functions for dev scripts

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SCRIPTS_DIR="$ROOT_DIR/scripts"
LOG_DIR="$ROOT_DIR/logs"
PIDS_DIR="$LOG_DIR/pids"

DEFAULT_BACKEND_DIR="$ROOT_DIR/backend"

ensure_dirs() {
  mkdir -p "$LOG_DIR"
  mkdir -p "$PIDS_DIR"
  touch "$LOG_DIR/startup.log" "$LOG_DIR/backend.log" || true
}

check_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "✗ Missing required command: $1"
    return 1
  fi
  return 0
}

check_dependencies() {
  echo "Checking required dependencies..."
  local ok=true
  for cmd in java docker curl; do
    if ! check_cmd "$cmd"; then
      ok=false
    else
      echo "  ✓ $cmd"
    fi
  done
  if docker compose version >/dev/null 2>&1; then
    echo "  ✓ docker compose"
  else
    echo "✗ Docker Compose plugin is unavailable (run: docker compose version)"
    ok=false
  fi
  # gradle wrapper is per-project; check backend/gradlew
  if [ -x "$DEFAULT_BACKEND_DIR/gradlew" ] || command -v gradle >/dev/null 2>&1; then
    echo "  ✓ gradle/gradlew"
  else
    echo "✗ gradle or backend/gradlew not found"
    ok=false
  fi

  if [ "$ok" = false ]; then
    echo "One or more dependencies are missing. See docs/scripts.md for prerequisites."
    return 1
  fi
  return 0
}

is_running_pidfile() {
  local pidfile="$1"
  if [ ! -f "$pidfile" ]; then
    return 1
  fi
  local pid
  pid=$(cat "$pidfile" 2>/dev/null || true)
  if [ -z "$pid" ]; then
    return 1
  fi
  if kill -0 "$pid" >/dev/null 2>&1; then
    return 0
  fi
  return 1
}

start_background() {
  # start_background <cmd-line> <pidfile> <logfile>
  local cmd="$1"
  local pidfile="$2"
  local logfile="$3"

  if is_running_pidfile "$pidfile"; then
    echo "Process already running (pidfile $pidfile)"
    return 0
  fi

  echo "Starting: $cmd"
  nohup bash -c "exec $cmd" >>"$logfile" 2>&1 &
  echo $! >"$pidfile"
  sleep 1
}

wait_for_http() {
  # wait_for_http <url> <timeout_seconds>
  local url="$1"
  local timeout=${2:-60}
  local start_ts=$(date +%s)
  while true; do
    if curl -fsS "$url" >/dev/null 2>&1; then
      return 0
    fi
    now=$(date +%s)
    if [ $((now - start_ts)) -ge $timeout ]; then
      return 1
    fi
    sleep 1
  done
}

wait_for_port() {
  # wait_for_port <host> <port> <timeout>
  local host=${1:-localhost}
  local port=${2}
  local timeout=${3:-60}
  local start_ts=$(date +%s)
  while true; do
    if nc -z "$host" "$port" >/dev/null 2>&1; then
      return 0
    fi
    now=$(date +%s)
    if [ $((now - start_ts)) -ge $timeout ]; then
      return 1
    fi
    sleep 1
  done
}

start_docker_compose() {
  # start_docker_compose <compose-file-dir>
  local dir=${1:-$DEFAULT_BACKEND_DIR}
  if [ -f "$dir/docker-compose.yml" ]; then
    echo "Starting Docker Compose services from $dir/docker-compose.yml"
    (cd "$dir" && docker compose up -d)
    
    # Give services a moment to start
    sleep 2
    
    # Validate that services started
    echo "Validating Docker services..."
    if ! (cd "$dir" && docker compose ps | grep -q "postgres"); then
      echo "✗ PostgreSQL container failed to start"
      return 1
    fi
    
    echo "✓ Docker Compose services started"
  else
    echo "No docker-compose.yml found in $dir"
    return 1
  fi
}

wait_for_db() {
  # wait_for_db <timeout_seconds>
  local timeout=${1:-60}
  local db_host=${DB_HOST:-localhost}
  local db_port=${POSTGRES_PORT:-5432}
  local start_ts=$(date +%s)
  
  echo "Waiting for database to be ready on $db_host:$db_port..."
  
  while true; do
    # Try to connect to database using /dev/tcp or fallback to psql
    if (exec 3<>/dev/tcp/$db_host/$db_port) 2>/dev/null; then
      exec 3>&-
      echo "✓ Database is ready"
      return 0
    fi
    
    now=$(date +%s)
    if [ $((now - start_ts)) -ge $timeout ]; then
      echo "✗ Database did not become ready within ${timeout}s"
      return 1
    fi
    sleep 1
  done
}

stop_docker_compose() {
  local dir=${1:-$DEFAULT_BACKEND_DIR}
  if [ -f "$dir/docker-compose.yml" ]; then
    echo "Stopping Docker Compose services from $dir/docker-compose.yml"
    (cd "$dir" && docker compose down)
  else
    echo "No docker-compose.yml found in $dir"
  fi
}

start_backend() {
  # start_backend <backend-dir> <pidfile> <logfile>
  local dir=${1:-$DEFAULT_BACKEND_DIR}
  local pidfile=${2:-$PIDS_DIR/backend.pid}
  local logfile=${3:-$LOG_DIR/backend.log}

  if is_running_pidfile "$pidfile"; then
    echo "Backend process is already running according to $pidfile"
    if wait_for_http "http://localhost:${BACKEND_PORT:-8081}/actuator/health" 10; then
      echo "Backend is healthy"
      return 0
    fi
    echo "Backend process exists but its health endpoint is unavailable." >&2
    return 1
  fi

  local gradle_cmd
  if [ -x "$dir/gradlew" ]; then
    local wrapper_path
    printf -v wrapper_path '%q' "$dir/gradlew"
    gradle_cmd="SPRING_PROFILES_ACTIVE=local $wrapper_path bootRun"
  else
    local backend_path
    printf -v backend_path '%q' "$dir"
    gradle_cmd="SPRING_PROFILES_ACTIVE=local gradle -p $backend_path bootRun"
  fi

  start_background "$gradle_cmd" "$pidfile" "$logfile"
  echo "Waiting for backend HTTP health on http://localhost:${BACKEND_PORT:-8081}/actuator/health"
  if wait_for_http "http://localhost:${BACKEND_PORT:-8081}/actuator/health" 120; then
    echo "Backend is healthy"
  else
    echo "Backend did not become healthy within timeout. Check $logfile" >&2
    stop_pidfile_process "$pidfile"
    return 1
  fi
}


stop_pidfile_process() {
  local pidfile=$1
  if [ -f "$pidfile" ]; then
    local pid
    pid=$(cat "$pidfile" 2>/dev/null || true)
    if [ -n "$pid" ]; then
      if kill -0 "$pid" >/dev/null 2>&1; then
        echo "Stopping process $pid"
        kill "$pid" || true
        sleep 1
        if kill -0 "$pid" >/dev/null 2>&1; then
          echo "Process $pid still running; killing..."
          kill -9 "$pid" || true
        fi
      fi
    fi
    rm -f "$pidfile" || true
  fi
}
