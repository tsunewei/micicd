#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="/Users/tsunewei/Documents/workspace-spring/micicd"
SPEC_FILE="$PROJECT_DIR/.kiro/specs/api/requirements.md"
SYNC_SCRIPT="$PROJECT_DIR/scripts/kiro-spec-sync.sh"
LOG_FILE="/tmp/kiro-spec-watch.log"
PID_FILE="/tmp/kiro-spec-watch.pid"
LOCK_DIR="/tmp/kiro-spec-sync.lockdir"
POLL_INTERVAL="${POLL_INTERVAL:-3}"

if [ ! -f "$SPEC_FILE" ]; then
  echo "Spec file not found: $SPEC_FILE" >&2
  exit 1
fi

if [ ! -x "$SYNC_SCRIPT" ]; then
  echo "Sync script not executable: $SYNC_SCRIPT" >&2
  exit 1
fi

file_fingerprint() {
  if [ ! -f "$SPEC_FILE" ]; then
    echo "missing"
    return 0
  fi
  local mtime hash
  mtime="$(stat -f '%m' "$SPEC_FILE" 2>/dev/null || echo 0)"
  hash="$(shasum -a 256 "$SPEC_FILE" 2>/dev/null | awk '{print $1}')"
  echo "${mtime}:${hash}"
}

stop_watchers() {
  local self_pid="$$"
  local pids=""

  pids="$(pgrep -f "watch-kiro-spec\.sh --daemon|kiro-spec-sync\.sh|kiro-cli|xargs -n1 -I{}.*kiro-spec-sync\.sh" 2>/dev/null || true)"
  if [ -n "$pids" ]; then
    for pid in $pids; do
      if [ "$pid" != "$self_pid" ] && [ "$pid" != "$PPID" ]; then
        kill "$pid" 2>/dev/null || true
      fi
    done
    sleep 1
    for pid in $pids; do
      if [ "$pid" != "$self_pid" ] && [ "$pid" != "$PPID" ] && kill -0 "$pid" 2>/dev/null; then
        kill -9 "$pid" 2>/dev/null || true
      fi
    done
  fi

  rm -f "$PID_FILE"
  rmdir "$LOCK_DIR" 2>/dev/null || true
}

if [ "${1:-}" = "--daemon" ]; then
  cleanup() {
    rm -f "$PID_FILE"
  }
  trap cleanup EXIT INT TERM

  last_fp="$(file_fingerprint)"
  echo "[$(date '+%Y-%m-%d %H:%M:%S')] Polling started on $SPEC_FILE (interval=${POLL_INTERVAL}s)"

  while true; do
    sleep "$POLL_INTERVAL"
    current_fp="$(file_fingerprint)"

    if [ "$current_fp" = "missing" ]; then
      continue
    fi

    if [ "$current_fp" != "$last_fp" ]; then
      last_fp="$current_fp"
      echo "[$(date '+%Y-%m-%d %H:%M:%S')] Change detected in requirements.md, running sync..."
      "$SYNC_SCRIPT" || echo "[$(date '+%Y-%m-%d %H:%M:%S')] Sync exited with status $?"
      last_fp="$(file_fingerprint)"
    fi
  done
  exit 0
fi

if [ "${1:-}" = "--stop" ]; then
  stop_watchers
  echo "Stopped watcher and cleaned PID/lock."
  exit 0
fi

if [ "${1:-}" = "--restart" ]; then
  stop_watchers
  exec "$0"
fi

# 確認既有 PID 是否真的是 watch-kiro-spec.sh --daemon
if [ -f "$PID_FILE" ]; then
  OLD_PID="$(cat "$PID_FILE" 2>/dev/null || true)"
  if [ -n "$OLD_PID" ] && ps -p "$OLD_PID" -o args= 2>/dev/null | grep -q "watch-kiro-spec\.sh --daemon"; then
    echo "Watcher already running (PID $OLD_PID)."
    exit 0
  fi
  rm -f "$PID_FILE"
fi

nohup "$0" --daemon >> "$LOG_FILE" 2>&1 < /dev/null &
WATCH_PID=$!
echo "$WATCH_PID" > "$PID_FILE"
echo "Started polling watcher (PID $WATCH_PID), log: $LOG_FILE"
