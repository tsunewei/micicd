#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="/Users/tsunewei/Documents/workspace-spring/micicd"
SPEC_FILE="$PROJECT_DIR/.kiro/specs/api/requirements.md"
LOCK_DIR="/tmp/kiro-spec-sync.lockdir"

if [ ! -f "$SPEC_FILE" ]; then
  echo "Spec file not found: $SPEC_FILE" >&2
  exit 1
fi

cd "$PROJECT_DIR"

if ! mkdir "$LOCK_DIR" 2>/dev/null; then
  exit 0
fi
trap 'rmdir "$LOCK_DIR" 2>/dev/null || true' EXIT

# 若工作區已有未提交變更，先提示（不讓 grep 無匹配中斷腳本）
if [ -n "$(git status --porcelain)" ]; then
  echo "Warning: working tree has uncommitted changes"
fi

run_kiro_with_retry() {
  local tools="$1"
  local prompt="$2"
  local attempt=1
  local max_attempts=4
  local delay=5

  while [ "$attempt" -le "$max_attempts" ]; do
    if kiro-cli chat --no-interactive --trust-tools="$tools" "$prompt"; then
      return 0
    fi
    if [ "$attempt" -eq "$max_attempts" ]; then
      return 1
    fi
    echo "Attempt $attempt failed, sleeping ${delay}s..." >&2
    sleep "$delay"
    delay=$((delay * 2))
    attempt=$((attempt + 1))
  done
}

# 1) 先同步 design.md 與 tasks.md
run_kiro_with_retry "read,grep,write" \
  "請根據 .kiro/specs/api/requirements.md 更新同目錄的 design.md 與 tasks.md，對齊目前 Spring 專案架構。"

sleep 5

# 2) 再依 tasks.md 實作程式碼與測試
run_kiro_with_retry "read,grep,write,shell" \
  "依照 .kiro/specs/api/tasks.md 實作對應的程式碼與測試，完成後列出異動檔案。"
