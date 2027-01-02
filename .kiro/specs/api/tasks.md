# tasks.md — AI Chat API 實作任務

## 關聯需求
- 規格文件：`.kiro/specs/api/requirements.md`
- 技術設計：`.kiro/specs/api/design.md`

---

## 已完成任務

### Task 1：移除 AiController 的 System.out.println ✅
- **目標檔案**：`src/main/java/my/cicd/micicd/controller/AiController.java`
- **變更說明**：已移除 `System.out.println("789")` 除錯輸出
- **狀態**：已完成

### Task 2：更新 AiControllerTest 對齊移除後行為 ✅

#### 2a. `AiControllerTest.java`（已更新）
- **路徑**：`src/test/java/my/cicd/micicd/controller/AiControllerTest.java`
- **已完成的變更**：
  - 移除 `ByteArrayOutputStream`、`captureStdout`、`restoreStdout` 相關程式碼
  - 測試方法已更名為 `chatReturns200WithGeneratedReply`，移除 stdout 斷言，保留 HTTP 200 與 JSON 結構驗證
  - `chatReturns400WhenPromptIsBlank` 不變
- **狀態**：已完成

#### 2b. `MicicdApplicationTests.java`（無需修改）
- **路徑**：`src/test/java/my/cicd/micicd/MicicdApplicationTests.java`
- **測試案例**：
  - `aiChatReturnsGeneratedReply`：驗證正常請求回傳 200 OK 與完整 JSON 結構，以 `verify()` 確認 service 被呼叫一次
  - `aiChatRejectsBlankPrompt`：驗證全空格 prompt（`"   "`）回傳 400 BAD_REQUEST，且回應含 `$.path` 欄位
- **狀態**：已完成，不受影響

#### 2c. `PrGateSmokeTest.java`（無需修改）
- **路徑**：`src/test/java/my/cicd/micicd/PrGateSmokeTest.java`
- **用途**：PR gate 煙霧測試佔位（檔案僅含一行 `// pr gate verification`）
- **狀態**：已存在，無需修改

#### 2d. `dto/` 測試目錄（無需修改）
- **路徑**：`src/test/java/my/cicd/micicd/dto/`
- **說明**：DTO 行為已透過 `AiControllerTest` 與 `MicicdApplicationTests` 的整合測試間接覆蓋，不需額外單元測試
- **狀態**：目錄存在，無測試檔案（符合預期）

### Task 3：靜態測試頁面 ✅
- **目標檔案**：`src/main/resources/static/ai-test.html`
- **說明**：瀏覽器端測試頁面已存在，透過 `fetch("/api/v1/ai/chat", { method: "POST" })` 直接呼叫 API，預設提示詞為「用一句話說明 CI/CD」。Spring Boot 啟動後可透過 `http://localhost:8080/ai-test.html` 手動驗證端對端行為。
- **狀態**：已存在，無需修改

---

## 待實作任務

### Task 4：在 AiController 新增 adducer() 端點 ⬜
- **目標檔案**：`src/main/java/my/cicd/micicd/controller/AiController.java`
- **對應需求**：`requirements.md` — 新增 function adducer()
- **變更說明**：
  - 在 `AiController` 中新增 `adducer()` 方法，對應路由 `POST /api/v1/ai/adducer`
  - 方法簽章：`public ApiResponse<AiChatResponse> adducer(@Valid @RequestBody AiChatRequest request)`
  - 在呼叫 service 前，將 prompt 前綴引導語組成 enrichedPrompt：`"請提供支持以下主張的論據：" + request.getPrompt()`
  - 呼叫 `geminiChatService.generateReply(enrichedPrompt)`
  - 回傳 `ApiResponse.success("論據生成成功", result)`
- **不需修改**：`GeminiChatService`、所有 DTO、`GlobalExceptionHandler`
- **狀態**：待實作

### Task 5：為 adducer() 新增測試案例 ⬜
- **目標檔案**：`src/test/java/my/cicd/micicd/controller/AiControllerTest.java`
- **測試框架**：`@WebMvcTest(controllers = AiController.class)` + `@MockBean GeminiChatService`（沿用現有）
- **需新增的測試方法**：

  **5a. `adducerReturns200WithGeneratedReply`**（驗收條件：正常流程能順利完成且回傳預期狀態碼）
  - mock `geminiChatService.generateReply("請提供支持以下主張的論據：AI 可提升開發效率")` 回傳 `new AiChatResponse("gemini-pro", "一、... 二、...")`
  - POST `{"prompt":"AI 可提升開發效率"}` 至 `/api/v1/ai/adducer`
  - 斷言：`status().isOk()`、`$.status == "OK"`、`$.message == "論據生成成功"`、`$.data.reply == "一、... 二、..."`

  **5b. `adducerReturns400WhenPromptIsBlank`**（驗收條件：輸入異常資料時顯示清楚的錯誤提示）
  - POST `{"prompt":""}` 至 `/api/v1/ai/adducer`
  - 斷言：`status().isBadRequest()`、`$.status == "BAD_REQUEST"`、`$.path == "/api/v1/ai/adducer"`

- **狀態**：待實作

### Task 6：PR Gate spec 檔案（走 PR 流程時必要）⬜
- **目標檔案**：`md/specs/<spec-id>.spec.md`（新增）
- **說明**：CI pipeline（`.github/workflows/pr-gate.yml`）的 `spec-check` job 執行 `scripts/check_spec.py`，要求每個 PR 的 changed files 中至少包含一個 `md/specs/*.spec.md`。直接 push 至主線不觸發此 job，無需此檔案；若走 PR 流程合併則必須同時新增。
- **spec 檔案必要欄位**：

  ```yaml
  ---
  spec_id: ai-controller-adducer
  status: implemented
  owner: <負責人>
  allowed_paths:
    - src/main/java/my/cicd/micicd/controller/
    - src/test/java/my/cicd/micicd/controller/
  ---
  ```

- **狀態**：直接 push 則無需此檔案；走 PR 流程則需新增

---

## 驗收條件對應

| 驗收條件 | 測試方法 | 測試檔案 | 狀態 |
|----------|----------|----------|------|
| 正常流程能順利完成且回傳預期狀態碼（chat） | `aiChatReturnsGeneratedReply` | `MicicdApplicationTests` | ✅ |
| 正常流程能順利完成且回傳預期狀態碼（chat） | `chatReturns200WithGeneratedReply` | `AiControllerTest` | ✅ |
| 輸入異常資料時顯示清楚的錯誤提示（chat） | `aiChatRejectsBlankPrompt` | `MicicdApplicationTests` | ✅ |
| 輸入異常資料時顯示清楚的錯誤提示（chat） | `chatReturns400WhenPromptIsBlank` | `AiControllerTest` | ✅ |
| 正常流程能順利完成且回傳預期狀態碼（adducer） | `adducerReturns200WithGeneratedReply` | `AiControllerTest` | ⬜ |
| 輸入異常資料時顯示清楚的錯誤提示（adducer） | `adducerReturns400WhenPromptIsBlank` | `AiControllerTest` | ⬜ |
