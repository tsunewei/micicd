#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="/Users/tsunewei/Documents/workspace-spring/micicd"
SPEC_FILE="$PROJECT_DIR/.kiro/specs/api/requirements.md"
SYNC_SCRIPT="$PROJECT_DIR/scripts/kiro-spec-sync.sh"
LOG_FILE="/tmp/kiro-spec-watch.log"
PID_FILE="/tmp/kiro-spec-watch.pid"

if [ ! -f "$SPEC_FILE" ]; then
  echo "Spec file not found: $SPEC_FILE" >&2
  exit 1
fi

if [ ! -x "$SYNC_SCRIPT" ]; then
  echo "Sync script not executable: $SYNC_SCRIPT" >&2
  exit 1
fi

# 若已有監聽程序在跑就不再重複啟動
if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
  echo "Watcher already running (PID $(cat "$PID_FILE"))."
  exit 0
fi

nohup fswatch -o --latency=2 "$SPEC_FILE" \
  | xargs -n1 -I{} "$SYNC_SCRIPT" \
  >> "$LOG_FILE" 2>&1 &

WATCH_PID=$!
echo "$WATCH_PID" > "$PID_FILE"
echo "Started watcher (PID $WATCH_PID), log: $LOG_FILE"
