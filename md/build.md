project:
  name: micicd
  description: 以 Spring Boot 建立的 REST API 基礎服務，整合 Google AI Studio (Gemini API)
  service_type: API
  version: 0.0.1-SNAPSHOT
  package: my.cicd.micicd

technology:
  language: Java 17
  framework: Spring Boot 2.7.x
  build_tool: Maven
  database: Microsoft SQL Server
  orm: MyBatis
  ai_provider: Google AI Studio (Gemini Developer API)
  ai_sdk: com.google.genai:google-genai
  api_style: RESTful
  data_format: JSON

architecture:
  layers:
    - controller: 處理 HTTP 請求與回應
    - service: 處理業務邏輯與 AI API 呼叫
    - mapper: 透過 MyBatis 存取資料庫
    - dto: 定義 API 請求與回應物件
    - model: 定義資料庫實體
    - exception: 統一處理例外（含 AI API 限流與逾時）
    - config: 管理資料庫、AI Client 與應用程式設定

dependencies:
  - spring-boot-starter-web
  - spring-boot-starter-validation
  - mybatis-spring-boot-starter
  - microsoft-sql-server-jdbc
  - com.google.genai:google-genai
  - spring-boot-starter-test

configuration:
  server_port: 8080
  api_prefix: /api/v1
  database:
    url: jdbc:sqlserver://localhost:1433;databaseName=micicd
    username: ${DB_USERNAME}
    username_required: true
    password: ${DB_PASSWORD}
    password_required: true
  ai:
    google_ai_studio:
      api_key: ${GOOGLE_API_KEY}
      api_key_required: true
      model: ${GEMINI_MODEL:gemini-4-hydrogen}
      timeout_seconds: 30
  mybatis:
    mapper_locations: classpath:/mapper/**/*.xml
    type_aliases_package: my.cicd.micicd.model
    map_underscore_to_camel_case: true
  jackson:
    write_dates_as_timestamps: false

api_specification:
  base_path: /api/v1
  endpoints:
    - method: GET
      path: /health
      description: 檢查服務是否正常
      success_status: 200
      response:
        status: UP
        message: API is running
        timestamp: 2026-12-19T11:32:31Z

    - method: GET
      path: /hello
      description: 回傳問候訊息
      parameters:
        - name: name
          type: query
          required: false
          default: World
      success_status: 200
      response:
        status: OK
        message: Hello, World!
        timestamp: 2026-12-19T11:32:31Z

    - method: POST
      path: /ai/chat
      description: 呼叫 Google AI Studio (Gemini) 進行文字對話生成
      request_body:
        prompt:
          type: String
          required: true
          validation: NotBlank
          description: 使用者輸入的提示詞
      success_status: 200
      response:
        status: OK
        message: 生成成功
        timestamp: 2026-12-19T11:32:31Z
        data:
          model: gemini-4-hydrogen
          reply: AI 模型產生的回覆內容
      error_cases:
        - http_status: 400
          reason: prompt 為空或格式錯誤
        - http_status: 429
          reason: 超過 Google AI Studio 免費層呼叫額度或頻率限制
        - http_status: 502
          reason: 外部 AI API 連線失敗或逾時

response_format:
  success:
    status: String
    message: String
    timestamp: Instant
    data: Object (optional)
  error:
    status: String
    message: String
    timestamp: Instant
    path: String

database_conventions:
  primary_key: bigint
  naming_style: snake_case
  timestamp_fields:
    - created_at
    - updated_at
  soft_delete:
    enabled: false

package_structure:
  my.cicd.micicd:
    - MicicdApplication
  my.cicd.micicd.controller:
    - ApiController
    - AiController
  my.cicd.micicd.service:
    - ApiService
    - GeminiChatService
  my.cicd.micicd.mapper:
    - 功能相關 MyBatis Mapper Interface
  my.cicd.micicd.model:
    - 功能相關資料實體
  my.cicd.micicd.dto:
    - ApiResponse
    - AiChatRequest
    - AiChatResponse
    - 功能相關 Request/Response DTO
  my.cicd.micicd.exception:
    - GlobalExceptionHandler
    - ApiException
  my.cicd.micicd.config:
    - 應用程式與資料庫設定
    - GeminiConfig

static_resources:
  - path: src/main/resources/static/ai-test.html
    access_path: /ai-test.html
    purpose: 開發與聯測用靜態測試頁，呼叫 POST /api/v1/ai/chat 並顯示 HTTP 狀態與原始回應
    verification:
      - 確認檔案路徑為 src/main/resources/static/ai-test.html
      - 確認 HTML/JS 無語法截斷
    content: |
      <!doctype html>
      <html lang="zh-Hant">
      <meta charset="utf-8" />
      <title>AI Chat Test</title>
      <body style="font-family: sans-serif; max-width: 720px; margin: 40px auto;">
        <h2>micicd AI Chat 測試</h2>
        <textarea id="prompt" rows="3" style="width: 100%;">用一句話說明 CI/CD</textarea><br/><br/>
        <button id="send">送出</button>
        <pre id="out" style="background:#f4f4f4; padding:12px; margin-top:16px; white-space:pre-wrap;"></pre>
        <script>
          document.getElementById("send").onclick = async () => {
            const out = document.getElementById("out");
            out.textContent = "請求中...";
            const res = await fetch("/api/v1/ai/chat", {
              method: "POST",
              headers: { "Content-Type": "application/json" },
              body: JSON.stringify({ prompt: document.getElementById("prompt").value })
            });
            out.textContent = `HTTP ${res.status}\n` + await res.text();
          };
        </script>
      </body>
      </html>

non_functional_requirements:
  configuration:
    - 不可將資料庫帳密與 GOOGLE_API_KEY 直接寫入原始碼或提交至版控
    - 使用環境變數或外部設定提供敏感資訊
  logging:
    - 記錄請求來源、處理結果及例外資訊
    - 記錄 AI 呼叫之模型名稱、耗時與狀態，但避免將完整敏感提示詞寫入日誌
  security:
    - 不開放不必要的端點
    - 啟用正式驗證前不得使用預設或範例帳密
    - 免費層 API 不得傳送機密資料或個人敏感資訊
  testing:
    - 單元測試覆蓋 Service 與業務邏輯（AI Client 需使用 Mock，避免測試消耗 API 額度）
    - MockMvc 測試 Controller（含 /ai/chat 驗證錯誤與正常回應）
    - 使用 MyBatis 測試資料來源或獨立測試資料庫
  api:
    - 使用正確的 HTTP 狀態碼
    - 錯誤回應格式需一致（含 AI API 限流 429 與上游錯誤 502）
    - 長時間實作功能前先確認資料庫與連線設定
    - 呼叫外部 AI API 需設定逾時與適當的錯誤處理

implementation_scope:
  included:
    - Spring Boot REST API 基礎架構
    - Controller、Service、DTO 分層
    - Health endpoint
    - Hello endpoint
    - Google AI Studio (Gemini) SDK 整合與 /ai/chat endpoint
    - 靜態測試頁 (src/main/resources/static/ai-test.html -> /ai-test.html)
    - 統一成功及錯誤回應格式
    - Microsoft SQL Server 連線設定
    - MyBatis Mapper 與 XML 設定
  excluded:
    - 完整會員、權限或商品功能
    - 認證與授權機制
    - AI 對話歷史持久化與多輪記憶
    - CI/CD 部署設定