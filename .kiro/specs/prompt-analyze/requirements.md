# Requirements: prompt-analyze

> Source Contract: `md/specs/SPEC-2026-001-prompt-analyze.spec.md` (`approved`, `backend-team`)
> Build & Test Gate: `md/build.md`

## 1. 目標與非目標
- **目標**：實作 `POST /api/v1/prompts/analyze`，接收 `requestId`、`prompt`、`modelTier`、`maxOutputTokens`，呼叫 Gemini 取得分析結果，寫入稽核紀錄並回傳 `traceId`、`status`、`summary`。
- **Out of Scope**：
  - 不修改既有認證、權限或 API Key 輪替機制。
  - 不新增或修改資料庫 Schema / Migration 腳本。
  - 不實作非同步 Webhook 推播或前端 UI。

## 2. 驗收條件（EARS）
- **AC-1（正常完成與稽核）**：WHEN 收到合法請求（如 `modelTier: "fast"`）且外部模型回應 200，THE SYSTEM SHALL 寫入 `COMPLETED` 稽核紀錄並回傳 `200 OK`（含 `traceId`、`status`、`summary`）。
- **AC-2（輸入驗證）**：WHEN `prompt` 為空、空白或超過 4000 字元，或 `maxOutputTokens` 不在 `1..2048`，THE SYSTEM SHALL 回傳 `400 BAD_REQUEST`（`ERR_INVALID_PROMPT`）且不呼叫外部模型 API。
- **AC-3（冪等衝突）**：WHEN 相同 `requestId` 已存在且處理中或已完成，THE SYSTEM SHALL 回傳 `409 CONFLICT`（`ERR_DUPLICATE_REQUEST`）。
- **AC-4（上游逾時／5xx）**：WHEN 外部模型逾時超過 10 秒或回傳 5xx，THE SYSTEM SHALL 寫入 `FAILED` 稽核紀錄並回傳 `502 BAD_GATEWAY`（`ERR_UPSTREAM_TIMEOUT`）。
- **AC-5（稽核寫入失敗）**：WHEN 寫入稽核紀錄發生例外，THE SYSTEM SHALL 回傳 `500 INTERNAL_SERVER_ERROR`（`ERR_DB_PERSIST`）。
