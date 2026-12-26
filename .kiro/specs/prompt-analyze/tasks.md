# Tasks: prompt-analyze

> 契約變更須先回寫 `md/specs/SPEC-2026-001-prompt-analyze.spec.md` 再同步 `design.md`；不可修改 `security/`、`db/migration/`、`pom.xml`。

- [ ] **T1. DTO 與驗證規則**：建立 Request/Response DTO 與 `prompt` / `maxOutputTokens` 驗證約束。
- [ ] **T2. 冪等與稽核寫入**：實作 `requestId` 重複檢查（`ERR_DUPLICATE_REQUEST`）與稽核狀態持久化（`ERR_DB_PERSIST`）。
- [ ] **T3. Gemini 呼叫與逾時控管**：接入模型呼叫、10s 逾時與 5xx 映射（`ERR_UPSTREAM_TIMEOUT`）、失敗寫入 `FAILED`。
- [ ] **T4. Controller 接線**：實作 `POST /api/v1/prompts/analyze` 與統一錯誤碼回應。
- [ ] **T5. 單元測試**：完成 `PromptAnalyzeControllerTest` 與 `PromptAnalyzeServiceTest`。
- [ ] **T6. 驗證與收斂**：
  - [ ] 執行 `./mvnw -B test -Dtest=my.cicd.micicd.api.PromptAnalyzeControllerTest,my.cicd.micicd.service.PromptAnalyzeServiceTest`
  - [ ] 執行 `./mvnw -B test` 與 `curl` 冒煙測試
  - [ ] 核對 `git diff --stat` 未觸碰 `forbidden_paths`，並更新 `SPEC-2026-001` 狀態為 `implemented`
