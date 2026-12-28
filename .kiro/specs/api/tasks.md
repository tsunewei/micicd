# tasks.md — AiController log 修改

## 關聯需求
- 規格文件：`.kiro/specs/api/requirements.md`
- 技術設計：`.kiro/specs/api/design.md`

## 實作任務

### Task 1：修改 AiController 輸出 ✅
- **目標檔案**：`src/main/java/my/cicd/micicd/controller/AiController.java`
- **變更說明**：將 `System.out.println("123")` 改為 `System.out.println("789")`
- **狀態**：已完成（實際檔案已含 `System.out.println("789")`）

### Task 2：補充測試驗證 controller 行為 ✅
三個測試檔案均已存在，整體覆蓋驗收條件。

#### 2a. `AiControllerTest.java`
- **路徑**：`src/test/java/my/cicd/micicd/controller/AiControllerTest.java`
- **測試框架**：`@WebMvcTest(controllers = AiController.class)` + `@MockBean GeminiChatService`
- **測試準備**：`@BeforeEach captureStdout()` 將 `System.out` 重導至 `ByteArrayOutputStream`；`@AfterEach restoreStdout()` 復原原始 `PrintStream`
- **測試案例**：
  - `chatReturns200AndPrints789`：驗證正常請求回傳 200 OK 與正確 JSON 結構（`$.status`、`$.message`、`$.data.reply`），並從 `ByteArrayOutputStream` 讀取 stdout 確認含 `"789"` 且不含 `"123"`
  - `chatReturns400WhenPromptIsBlank`：驗證空白 prompt 回傳 400 BAD_REQUEST，且回應含 `$.path` 欄位
- **狀態**：已完成

#### 2b. `MicicdApplicationTests.java`
- **路徑**：`src/test/java/my/cicd/micicd/MicicdApplicationTests.java`
- **測試框架**：`@WebMvcTest(controllers = AiController.class)` + `@MockBean GeminiChatService`
- **測試案例**：
  - `aiChatReturnsGeneratedReply`：驗證正常請求回傳 200 OK 與完整 JSON 結構（`$.status`、`$.message`、`$.data.model`、`$.data.reply`），並以 `verify()` 確認 service 被呼叫一次
  - `aiChatRejectsBlankPrompt`：驗證全空格 prompt（`"   "`）回傳 400 BAD_REQUEST，且回應含 `$.path` 欄位
- **狀態**：已完成

#### 2c. `PrGateSmokeTest.java`
- **路徑**：`src/test/java/my/cicd/micicd/PrGateSmokeTest.java`
- **用途**：PR gate 煙霧測試佔位（檔案僅含一行 `// pr gate verification`，無 package 宣告或 import）；CI workflow `pr-gate.yml` 以此確認測試套件可執行
- **狀態**：已存在

#### 2d. `dto/` 測試目錄
- **路徑**：`src/test/java/my/cicd/micicd/dto/`
- **說明**：目錄存在但無任何測試檔案。DTO 類別（`AiChatRequest`、`AiChatResponse`、`ApiResponse`、`ApiErrorResponse`）的行為已透過 `AiControllerTest` 與 `MicicdApplicationTests` 的整合測試間接覆蓋，本次需求範圍內不需額外單元測試。
- **狀態**：目錄存在，無測試檔案（符合預期，不影響驗收）

### Task 3：靜態測試頁面確認 ✅
- **目標檔案**：`src/main/resources/static/ai-test.html`
- **說明**：瀏覽器端測試頁面已存在，透過 `fetch("/api/v1/ai/chat", { method: "POST" })` 直接呼叫 API，預設提示詞為「用一句話說明 CI/CD」。Spring Boot 啟動後可透過 `http://localhost:8080/ai-test.html` 手動驗證端對端行為。本次修改不影響此頁面。
- **狀態**：已存在，無需修改

## 驗收條件對應

| 驗收條件 | 測試方法 | 測試檔案 | 狀態 |
|----------|----------|----------|------|
| 正常流程能順利完成且回傳預期狀態碼 | `aiChatReturnsGeneratedReply` | `MicicdApplicationTests` | ✅ |
| 正常流程能順利完成且回傳預期狀態碼 | `chatReturns200AndPrints789` | `AiControllerTest` | ✅ |
| 輸入異常資料時顯示清楚的錯誤提示 | `aiChatRejectsBlankPrompt` | `MicicdApplicationTests` | ✅ |
| 輸入異常資料時顯示清楚的錯誤提示 | `chatReturns400WhenPromptIsBlank` | `AiControllerTest` | ✅ |
| println 輸出已由 `"123"` 改為 `"789"` | `chatReturns200AndPrints789`（stdout 斷言） | `AiControllerTest` | ✅ |
