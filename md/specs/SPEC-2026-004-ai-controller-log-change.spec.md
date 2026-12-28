---
spec_id: SPEC-2026-004
status: implemented
owner: backend-team
allowed_paths:
  - src/main/java/my/cicd/micicd/controller/
  - src/test/java/my/cicd/micicd/controller/
  - src/test/java/my/cicd/micicd/
---

# SPEC-2026-004：AiController 除錯輸出修正

## 1. 目標與非目標（Out of Scope）
- 目標：
  - 將 `AiController.chat()` 中的 `System.out.println("123")` 改為 `System.out.println("789")`。
  - 補充對應測試，驗證 stdout 輸出已更新且回應格式正確。
- 非目標（Out of Scope）：
  - 不移除或替換為 SLF4J 日誌框架（屬後續工作）。
  - 不修改 Gemini 呼叫邏輯、請求驗證、回應 DTO 或任何其他類別。

## 2. API / 契約與錯誤碼
- 端點：維持 `POST /api/v1/ai/chat`
- Request / Response 範例：維持現有契約，本次不變更。
- 錯誤碼：維持現有契約，本次不變更。

## 3. 驗收條件（Given / When / Then）
- Given：`AiController.chat()` 接收合法的 `AiChatRequest`
  When：呼叫成功並取得 `GeminiChatService` 回應
  Then：回傳 HTTP 200、`$.status = "OK"`、`$.message = "生成成功"`，且 stdout 含 `"789"` 而不含 `"123"`。
- Given：`AiChatRequest.prompt` 為空字串或全空白
  When：送出請求
  Then：回傳 HTTP 400、`$.status = "BAD_REQUEST"`、回應含 `$.path`。

## 4. 測試與驗證
- 測試類別：`AiControllerTest`（`chatReturns200AndPrints789`、`chatReturns400WhenPromptIsBlank`）
- 測試類別：`MicicdApplicationTests`（`aiChatReturnsGeneratedReply`、`aiChatRejectsBlankPrompt`）
- 驗證指令：
  - `./mvnw -B test`
