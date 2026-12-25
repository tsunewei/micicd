schema_version: "1.1"

project:
  name: micicd
  description: 使用 Spring Boot 提供 Gemini 聊天 REST API
  version: 0.0.1-SNAPSHOT
  base_package: my.cicd.micicd

tech_stack:
  language: Java 17
  framework: Spring Boot 2.7.18
  build_tool: Maven
  ai_provider: Google AI Studio (Gemini Developer API)
  ai_sdk: com.google.genai:google-genai
  api_style: REST
  data_format: JSON

  # pom.xml 與 application.yaml 中有 SQL Server／MyBatis 依賴及設定，
  # 但目前沒有 Mapper、Model 或資料庫存取功能。
  database_support: configured_but_not_used

architecture:
  pattern: Controller + Service
  packages:
    my.cicd.micicd:
      - MicicdApplication.java
    my.cicd.micicd.config:
      - GeminiConfig.java
    my.cicd.micicd.controller:
      - AiController.java
    my.cicd.micicd.service:
      - GeminiChatService.java
    my.cicd.micicd.dto:
      - AiChatRequest.java
      - AiChatResponse.java
      - ApiResponse.java
      - ApiErrorResponse.java
    my.cicd.micicd.exception:
      - ApiException.java
      - GlobalExceptionHandler.java

configuration:
  server_port: ${SERVER_PORT:8080}
  api_prefix: /api/v1
  secrets_policy: API Key 與資料庫帳密透過環境變數提供，不寫入程式碼。
  gemini:
    api_key: ${GOOGLE_API_KEY}
    model: ${GEMINI_MODEL:gemini-3.5-flash-lite}
    timeout_seconds: ${GEMINI_TIMEOUT_SECONDS:30}
  jackson:
    write_dates_as_timestamps: false

api:
  base_path: /api/v1
  response_envelopes:
    success: "{ status, message, timestamp, data? }"
    error: "{ status, message, timestamp, path }"
  endpoints:
    - method: POST
      path: /ai/chat
      request:
        prompt:
          type: String
          required: true
          validation:
            - NotBlank
            - max_length: 10000
      success:
        status_code: 200
        message: 生成成功
        data:
          model: "<active_model>"
          reply: "<generated_text>"
      errors:
        400: 請求本文格式錯誤，或 prompt 為空／超過長度限制
        429: Gemini API 回報限流
        502: Gemini API 未設定、請求失敗或逾時
        500: 未預期的伺服器錯誤

static_resources:
  - file: src/main/resources/static/ai-test.html
    access_path: /ai-test.html
    purpose: 手動呼叫聊天 API，顯示 HTTP 狀態與原始回應內容

logging:
  - 記錄 Gemini 模型、請求耗時及例外摘要。
  - 不記錄完整提示詞或 API Key。

testing:
  existing_coverage:
    - MockMvc 測試聊天 API 成功回應。
    - MockMvc 測試空白 prompt 回應 400。
  note: 目前測試尚未涵蓋 429、502 等錯誤路徑。

scope:
  in_scope:
    - POST /api/v1/ai/chat
    - 統一成功／錯誤回應及例外處理
    - /ai-test.html 手動測試頁
  not_implemented:
    - /health、/hello
    - SQL Server 資料存取與 MyBatis Mapper
    - 使用者、權限、對話歷史及其他業務功能
