# tasks.md — AI Chat API 實作任務

## 關聯需求
- 規格文件：`.kiro/specs/api/requirements.md`
- 技術設計：`.kiro/specs/api/design.md`

## 實作任務

### Task 1：移除 AiController 的 System.out.println ⬜
- **目標檔案**：`src/main/java/my/cicd/micicd/controller/AiController.java`
- **變更說明**：移除 `System.out.println("789")` 這行除錯輸出
- **目前狀態**：`AiController.java` 仍含 `System.out.println("789")`，尚未移除
- **狀態**：待實作

### Task 2：更新 Controller 測試以對齊移除後行為 ⬜

移除 `System.out.println` 後，`AiControllerTest` 目前的 stdout 斷言需要同步調整。

#### 2a. `AiControllerTest.java`（需更新）
- **路徑**：`src/test/java/my/cicd/micicd/controller/AiControllerTest.java`
- **測試框架**：`@WebMvcTest(controllers = AiController.class)` + `@MockBean GeminiChatService`
- **目前狀態**：
  - `captureStdout` / `restoreStdout` 的 `@BeforeEach` / `@AfterEach` 以及 `chatReturns200AndPrints789` 中的 stdout 斷言（`assertThat(outContent.toString()).contains("789")`），在移除 println 後將失敗
- **需更新的內容**：
  - 移除 `ByteArrayOutputStream`、`captureStdout`、`restoreStdout` 相關程式碼
  - 將測試方法 `chatReturns200AndPrints789` 更名為 `chatReturns200WithGeneratedReply`，移除 stdout 斷言，保留 HTTP 200 與 JSON 結構驗證
  - 保留 `chatReturns400WhenPromptIsBlank` 不變（與 println 無關）
- **狀態**：待更新

#### 2b. `MicicdApplicationTests.java`（無需修改）
- **路徑**：`src/test/java/my/cicd/micicd/MicicdApplicationTests.java`
- **測試框架**：`@WebMvcTest(controllers = AiController.class)` + `@MockBean GeminiChatService`
- **測試案例**：
  - `aiChatReturnsGeneratedReply`：驗證正常請求回傳 200 OK 與完整 JSON 結構，以 `verify()` 確認 service 被呼叫一次
  - `aiChatRejectsBlankPrompt`：驗證全空格 prompt（`"   "`）回傳 400 BAD_REQUEST，且回應含 `$.path` 欄位
- **狀態**：已完成，移除 println 後不受影響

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
### Task 4：PR Gate spec 檔案（走 PR 流程時必要）
- **目標檔案**：`md/specs/<spec-id>.spec.md`（新增）
- **說明**：CI pipeline（`.github/workflows/pr-gate.yml`）的 `spec-check` job 執行 `scripts/check_spec.py`，要求每個 PR 的 changed files 中至少包含一個 `md/specs/*.spec.md`。直接 push 至主線不觸發此 job，無需此檔案；若走 PR 流程合併則必須同時新增。
- **spec 檔案必要欄位**：

  ```yaml
  ---
  spec_id: ai-controller-log-change
  status: implemented
  owner: <負責人>
  allowed_paths:
    - src/main/java/my/cicd/micicd/controller/
    - src/test/java/my/cicd/micicd/controller/
    - src/test/java/my/cicd/micicd/
  ---
  ```

- **狀態**：直接 push 則無需此檔案；走 PR 流程則需新增

## 驗收條件對應

| 驗收條件 | 測試方法 | 測試檔案 | 狀態 |
|----------|----------|----------|------|
| 正常流程能順利完成且回傳預期狀態碼 | `aiChatReturnsGeneratedReply` | `MicicdApplicationTests` | ✅ |
| 正常流程能順利完成且回傳預期狀態碼 | `chatReturns200AndPrints789`（移除 println 後需更新為 `chatReturns200WithGeneratedReply`） | `AiControllerTest` | ⬜ |
| 輸入異常資料時顯示清楚的錯誤提示 | `aiChatRejectsBlankPrompt` | `MicicdApplicationTests` | ✅ |
| 輸入異常資料時顯示清楚的錯誤提示 | `chatReturns400WhenPromptIsBlank` | `AiControllerTest` | ✅ |
| `System.out.println` 已從 AiController 移除 | `AiController.java`（待移除）+ `AiControllerTest` stdout 斷言（待移除） | `AiController` / `AiControllerTest` | ⬜ |
