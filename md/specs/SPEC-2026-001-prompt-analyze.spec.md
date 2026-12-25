---
spec_id: SPEC-2026-001
status: approved # draft | approved | implemented
owner: backend-team
allowed_paths:
  - src/main/java/my/cicd/micicd/
  - src/main/resources/
  - src/test/java/my/cicd/micicd/
forbidden_paths:
  - src/main/java/my/cicd/micicd/security/
  - src/main/resources/db/migration/
  - pom.xml
---

## 目標與非目標
- 目標：新增 `POST /api/v1/prompts/analyze` REST API，接收使用者提示詞與模型設定，呼叫 Gemini 服務取得分析結果，並將請求紀錄寫入資料庫後回傳追蹤 ID 與摘要。
- 非目標（Out of Scope）：
  - 不修改既有使用者認證、權限或 API Key 輪替機制。
  - 不新增或修改資料庫 Schema / Migration 腳本。
  - 不實作非同步 Webhook 推播或前端 UI 頁面。

## API / 契約與錯誤碼
- 端點或介面：
  - `POST /api/v1/prompts/analyze`
  - Request Body（JSON）：
    ```json
    {
      "requestId": "req-20261225-001",
      "prompt": "Summarize this CI failure log",
      "modelTier": "fast",
      "maxOutputTokens": 512
    }
    ```
  - Response `200 OK`（JSON）：
    ```json
    {
      "traceId": "trc-987654",
      "status": "COMPLETED",
      "summary": "NullPointerException in OrderService line 42."
    }
    ```
- 錯誤碼：
  - `400 BAD_REQUEST`（`ERR_INVALID_PROMPT`）：`prompt` 為空、空白或超過 4000 字元；或 `maxOutputTokens` 不在 `1..2048`。
  - `409 CONFLICT`（`ERR_DUPLICATE_REQUEST`）：相同 `requestId` 已存在且處理中/已完成。
  - `502 BAD_GATEWAY`（`ERR_UPSTREAM_TIMEOUT`）：外部模型 API 逾時或回傳 5xx。
  - `500 INTERNAL_SERVER_ERROR`（`ERR_DB_PERSIST`）：寫入稽核紀錄失敗。

## 驗收條件（Given / When / Then）
- Given：合法的 `requestId`、`prompt` 與 `modelTier: "fast"`
  When：呼叫 `POST /api/v1/prompts/analyze` 且外部模型回應 200
  Then：回傳 `200 OK` 與 `traceId`、`summary`，且稽核表新增一筆 `COMPLETED` 紀錄。
- Given：`prompt` 為空字串
  When：呼叫 `POST /api/v1/prompts/analyze`
  Then：回傳 `400 BAD_REQUEST` 與 `ERR_INVALID_PROMPT`，且不呼叫外部模型 API。
- Given：外部模型逾時超過 10 秒
  When：呼叫 `POST /api/v1/prompts/analyze`
  Then：回傳 `502 BAD_GATEWAY` 與 `ERR_UPSTREAM_TIMEOUT`，且稽核表紀錄 `FAILED`。

## 測試與驗證
- 單元測試：
  - `my.cicd.micicd.api.PromptAnalyzeControllerTest`（參數驗證、錯誤碼映射）
  - `my.cicd.micicd.service.PromptAnalyzeServiceTest`（冪等 `requestId`、逾時與 DB 例外處理）
- 手動驗證指令：
  - `./mvnw -B test -Dtest=my.cicd.micicd.api.PromptAnalyzeControllerTest,my.cicd.micicd.service.PromptAnalyzeServiceTest`
  - `curl -X POST http://localhost:8080/api/v1/prompts/analyze -H "Content-Type: application/json" -d '{"requestId":"req-test-1","prompt":"ping","modelTier":"fast","maxOutputTokens":128}'`
