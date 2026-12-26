---
spec_id: SPEC-2026-003
status: implemented
owner: backend-team
allowed_paths:
  - src/main/java/my/cicd/micicd/controller/
  - src/test/java/my/cicd/micicd/
forbidden_paths:
  - src/main/java/my/cicd/micicd/MicicdApplication.java
  - src/main/java/my/cicd/micicd/config/
  - src/main/java/my/cicd/micicd/service/
  - src/main/java/my/cicd/micicd/dto/
  - src/main/java/my/cicd/micicd/exception/
  - src/main/resources/application.yaml
  - pom.xml
  - mvnw
  - mvnw.cmd
---

# SPEC-2026-003：聊天控制器臨時輸出清除

## 1. 目標與非目標（Out of Scope）
- 目標：
  - 移除 `AiController.chat()` 中的臨時標準輸出 `System.out.println("123")`。
  - 確保聊天 API 的請求處理與回應格式維持不變。
- 非目標（Out of Scope）：
  - 不修改 Gemini 呼叫邏輯、請求驗證或回應 DTO。
  - 不新增正式的日誌框架或日誌欄位。
  - 不修改其他控制器、服務、設定或相依套件。

## 2. API / 契約與錯誤碼
- 端點或介面：維持 `POST /api/v1/ai/chat`
- Request / Response 範例：維持現有契約，不在本次規格中變更。
- 錯誤碼與映射：維持現有契約，不在本次規格中變更。

## 3. 驗收條件（Given / When / Then）
- Given：`AiController.chat()` 接收到合法且通過驗證的 `AiChatRequest`
  When：呼叫 Gemini 聊天服務並產生成功回應
  Then：回傳既有的成功 `ApiResponse<AiChatResponse>`，且不執行臨時標準輸出。
- Given：專案測試正常執行
  When：執行 Maven 測試
  Then：既有聊天 API 測試全部通過。

## 4. 測試與驗證
- 單元測試：執行既有 `MicicdApplicationTests` 與聊天控制器相關測試，確認回應不受修改影響。
- 驗證指令：
  - `./mvnw -B test`
