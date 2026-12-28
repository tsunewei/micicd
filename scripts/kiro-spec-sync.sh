run_kiro_with_retry() {
  local tools="$1"
  local prompt="$2"
  local attempt=1
  local max_attempts=3
  local delay=30
  local max_delay=120

  while [ "$attempt" -le "$max_attempts" ]; do
    if kiro-cli chat --no-interactive --trust-tools="$tools" "$prompt"; then
      return 0
    fi
    if [ "$attempt" -eq "$max_attempts" ]; then
      return 1
    fi

    local jitter=$((RANDOM % 6))
    local sleep_sec=$((delay + jitter))
    echo "Attempt $attempt failed, sleeping ${sleep_sec}s..." >&2
    sleep "$sleep_sec"

    delay=$((delay * 2))
    if [ "$delay" -gt "$max_delay" ]; then
      delay="$max_delay"
    fi
    attempt=$((attempt + 1))
  done
}

# 1) 先同步 design.md 與 tasks.md
run_kiro_with_retry "read,grep,write" \
  "請根據 .kiro/specs/api/requirements.md 更新同目錄的 design.md 與 tasks.md，對齊目前 Spring 專案架構。"

sleep 15

# 2) 再依 tasks.md 實作程式碼與測試
run_kiro_with_retry "read,grep,write,shell" \
  "依照 .kiro/specs/api/tasks.md 實作對應的程式碼與測試，完成後列出異動檔案。"
