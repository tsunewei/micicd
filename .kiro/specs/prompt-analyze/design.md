# Design: prompt-analyze

> Source Contract: `md/specs/SPEC-2026-001-prompt-analyze.spec.md`

## 1. 路徑邊界（對齊 Frontmatter）
- **Allowed**：
  - `src/main/java/my/cicd/micicd/`
  - `src/main/resources/`
  - `src/test/java/my/cicd/micicd/`
- **Forbidden**：
  - `src/main/java/my/cicd/micicd/security/`
  - `src/main/resources/db/migration/`
  - `pom.xml`

## 2. 介面與錯誤映射
- **Endpoint**：`POST /api/v1/prompts/analyze`
- **Request**：`requestId`、`prompt`（1..4000 字元，非空白）、`modelTier`、`maxOutputTokens`（1..2048）。
- **Response (`200 OK`)**：`traceId`、`status`（`COMPLETED` / `FAILED`）、`summary`。
- **Error Mapping**：
  - `400 BAD_REQUEST` → `ERR_INVALID_PROMPT`
  - `409 CONFLICT` → `ERR_DUPLICATE_REQUEST`
  - `502 BAD_GATEWAY` → `ERR_UPSTREAM_TIMEOUT`（逾時門檻 10s / 上游 5xx）
  - `500 INTERNAL_SERVER_ERROR` → `ERR_DB_PERSIST`

## 3. 驗證策略
- 控制器測試：`my.cicd.micicd.api.PromptAnalyzeControllerTest`
- 服務測試：`my.cicd.micicd.service.PromptAnalyzeServiceTest`
- 整體建置門檻：參照 `md/build.md`
