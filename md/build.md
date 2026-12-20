schema_version: "1.1"

project:
  name: micicd
  description: 以 Spring Boot 建立的 REST API 基礎服務，整合 Google AI Studio (Gemini API)
  service_type: API
  version: 0.0.1-SNAPSHOT
  base_package: my.cicd.micicd

tech_stack:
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
  pattern: MVC + Component
  division_of_responsibilities:
    controller: 負責流程控制、HTTP 請求與回應、參數驗證與呼叫 Service／View（不寫交易邏輯或底層實作）
    service: 負責交易邏輯處理、交易邊界與跨模組編排（呼叫 Mapper 與 Component）
    component: 負責具體功能實作與通用模組封裝（可重用元件，如外部 API 封裝、加解密、格式化、共用檢核）
    mapper: 透過 MyBatis 存取資料庫
    dto: 定義 API 請求與回應物件
    model: 定義資料庫實體（snake_case 欄位對應 camelCase 屬性）
    exception: 統一處理例外（含 400 / 429 / 502 與逾時）
    config: 管理資料庫、AI Client 與應用程式設定
  layers:
    controller: 處理流程控制、HTTP 請求與回應、參數驗證
    service: 處理交易邏輯與跨元件／資料存取編排
    component: 承載具體功能實作與通用模組封裝
    mapper: 透過 MyBatis 存取資料庫
    dto: 定義 API 請求與回應物件
    model: 定義資料庫實體（snake_case 欄位對應 camelCase 屬性）
    exception: 統一處理例外（含 400 / 429 / 502 與逾時）
    config: 管理資料庫、AI Client 與應用程式設定
  package_structure:
    my.cicd.micicd:
      - MicicdApplication.java
    my.cicd.micicd.config:
      - GeminiConfig.java
      - DatabaseConfig.java # 若需要獨立設定
    my.cicd.micicd.controller:
      - ApiController.java
      - AiController.java
    my.cicd.micicd.service:
      - ApiService.java
      - GeminiChatService.java
    my.cicd.micicd.component:
      - "*Component.java" # 具體功能實作與通用元件（如 GeminiClientComponent.java）
    my.cicd.micicd.mapper:
      - "*Mapper.java"
    my.cicd.micicd.model:
      - "*Entity.java / *.java"
    my.cicd.micicd.dto:
      - ApiResponse.java
      - ApiErrorResponse.java
      - AiChatRequest.java
      - AiChatResponse.java
    my.cicd.micicd.exception:
      - ApiException.java
      - GlobalExceptionHandler.java

file_policy:
  pre_edit_requirement: 修改既有檔案前，必須先列出預計修改檔案、變更重點與影響範圍。
  delete_policy: 嚴禁自行刪除任何檔案；刪除前必須取得明確確認。

  naming_policy:
    style:
      classes: PascalCase   # 首字大寫 + 角色後綴（如 FindUserIdService.java、AiChatRequest.java）
      functions: camelCase  # 駝峰式（如 findUserID）
    pattern:
      classes: <PascalCaseDomainOrAction><RoleSuffix>
      functions: <action><2-3 words>
    examples:
      classes:
        - FindUserIdService
        - AiChatRequest
        - AiChatResponse
        - UserMapper
        - GeminiClientComponent
      functions:
        - findUserID
        - modifyUserProfile
        - removeUserSession
        - callGeminiApi
    role_suffixes:
      - Controller
      - Service
      - Component
      - Request
      - Response
      - Dto
      - Mapper
      - Model
      - Config
      - Exception
    package_suffix_alignment:
      src/main/java/my/cicd/micicd/controller/**: [Controller]
      src/main/java/my/cicd/micicd/service/**: [Service]
      src/main/java/my/cicd/micicd/component/**: [Component]
      src/main/java/my/cicd/micicd/dto/**: [Request, Response, Dto]
      src/main/java/my/cicd/micicd/mapper/**: [Mapper]
      src/main/java/my/cicd/micicd/model/**: [Model]
      src/main/java/my/cicd/micicd/config/**: [Config]
      src/main/java/my/cicd/micicd/exception/**: [Exception]
      src/test/java/my/cicd/micicd/**: [Tests, Test]
    action_prefixes:
      query: findXX
      mutate: modifyXX
      remove: removeXX
      invoke: callXX
    notes:
      - Class 程式（檔案與類別名稱）採用首字大寫（PascalCase），並須搭配角色後綴（如 Service、Component、Request、Response），禁止直接以 findUserID.java 等操作函式名作為 Java 類別檔。
      - 新增或移動類別時，檔名後綴須符合 package_suffix_alignment 對應的套件目錄。
      - Function／方法採用駝峰式（camelCase），操作後接 2 至 3 個語意明確的英文單字（避免縮寫不明或單字過長）。
      - 需確認「修改」對應 removeXX 是否為團隊既有慣例；若實務上代表刪除或撤銷，建議在 spec 註明或改為 updateXX／deleteXX。

  existing_files:
    allowed:
      - src/main/java/my/cicd/micicd/MicicdApplication.java
      - src/main/java/my/cicd/micicd/config/GeminiConfig.java
      - src/main/java/my/cicd/micicd/controller/AiController.java
      - src/main/java/my/cicd/micicd/dto/AiChatRequest.java
      - src/main/java/my/cicd/micicd/dto/AiChatResponse.java
      - src/main/java/my/cicd/micicd/dto/ApiErrorResponse.java
      - src/main/java/my/cicd/micicd/dto/ApiResponse.java
      - src/main/java/my/cicd/micicd/exception/ApiException.java
      - src/main/java/my/cicd/micicd/exception/GlobalExceptionHandler.java
      - src/main/java/my/cicd/micicd/service/GeminiChatService.java
      - src/test/java/my/cicd/micicd/MicicdApplicationTests.java
      - src/main/resources/application.yaml
      - src/main/resources/static/ai-test.html
    requires_approval:
      - pom.xml
      - src/main/java/my/cicd/micicd/controller/ApiController.java
      - src/main/java/my/cicd/micicd/service/ApiService.java
      - src/main/java/my/cicd/micicd/mapper/**
      - src/main/java/my/cicd/micicd/model/**
      - src/main/resources/mapper/**/*.xml

  new_files:
    pre_create_requirement: 新增檔案前，須說明檔名、所屬套件／目錄與建立理由（不得重複既有 DTO/Service/Component）。
    allowed_paths:
      - src/main/java/my/cicd/micicd/dto/**
      - src/main/java/my/cicd/micicd/service/**
      - src/main/java/my/cicd/micicd/component/**
      - src/main/java/my/cicd/micicd/config/**
      - src/test/java/my/cicd/micicd/**
    requires_approval_paths:
      - src/main/java/my/cicd/micicd/controller/**
      - src/main/java/my/cicd/micicd/mapper/**
      - src/main/java/my/cicd/micicd/model/**
      - src/main/resources/mapper/**/*.xml
      - src/main/resources/**
    forbidden_paths:
      - src/main/java/my/cicd/micicd/MicicdApplication.java
      - "**/*Impl.java"

dependencies_required:
  - spring-boot-starter-web
  - spring-boot-starter-validation
  - mybatis-spring-boot-starter
  - com.microsoft.sqlserver:mssql-jdbc
  - com.google.genai:google-genai
  - spring-boot-starter-test

configuration:
  server_port: 8080
  api_prefix: /api/v1
  secrets_policy: 禁止將帳密或 API Key 硬編碼或提交至 Git；僅透過環境變數注入。
  database:
    url: jdbc:sqlserver://localhost:1433;databaseName=micicd
    username: ${DB_USERNAME} # required
    password: ${DB_PASSWORD} # required
  ai:
    google_ai_studio:
      api_key: ${GOOGLE_API_KEY} # required
      model: ${GEMINI_MODEL:gemini-4-hydrogen} # TODO: 確認是否為實際可用模型代號
      timeout_seconds: 30
  mybatis:
    mapper_locations: classpath:/mapper/**/*.xml
    type_aliases_package: my.cicd.micicd.model
    map_underscore_to_camel_case: true
  jackson:
    write_dates_as_timestamps: false

api_specification:
  base_path: /api/v1
  response_envelope:
    success: "{ status, message, timestamp (ISO-8601 Instant), data? }"
    error: "{ status, message, timestamp (ISO-8601 Instant), path }"
  endpoints:
    - method: GET
      path: /health
      success_status: 200
      example_response:
        status: UP
        message: API is running
        timestamp: "2026-12-19T11:32:31Z"
    - method: GET
      path: /hello
      query_params:
        - name: name
          type: String
          required: false
          default: World
      success_status: 200
      example_response:
        status: OK
        message: Hello, World!
        timestamp: "2026-12-19T11:32:31Z"
    - method: POST
      path: /ai/chat
      request_body:
        prompt: String (required, @NotBlank)
      success_status: 200
      example_response:
        status: OK
        message: 生成成功
        timestamp: "2026-12-19T11:32:31Z"
        data:
          model: <active_model>
          reply: <generated_text>
      error_mapping:
        400: 請求參數驗證失敗（prompt 為空或格式錯誤）
        429: 外部 AI API 限流或額度耗盡
        502: 外部 AI API 連線失敗、逾時或非預期錯誤

database_conventions:
  primary_key: bigint
  naming_style: snake_case
  timestamp_fields: [created_at, updated_at]
  soft_delete: false

static_resources:
  - path: src/main/resources/static/ai-test.html
    access_path: /ai-test.html
    purpose: 開發與聯測用靜態頁，呼叫 POST /api/v1/ai/chat，將 HTTP/API 狀態、訊息、時間、模型與回答分段格式化顯示
    checks:
      - 路徑正確且 HTML/JS 無截斷
      - 分段顯示 HTTP 狀態、API 狀態、訊息、時間、模型與 AI 回答
      - 非成功回應時顯示失敗狀態及可用的 API 錯誤資訊
      - JSON 無法解析或伺服器連線失敗時顯示原始回應或連線錯誤
      - 請求處理期間停用送出按鈕，完成後恢復

guardrails:
  logging:
    - 記錄請求來源、模型名稱、耗時、狀態碼與例外摘要
    - 禁止在日誌輸出完整敏感提示詞或密鑰
  security:
    - 不開放多餘端點；正式啟用驗證前不使用預設帳密
    - 免費層 API 不得送入機密或個資
  testing:
    - Service 測試必須 Mock AI Client，避免消耗真實額度
    - Controller 使用 MockMvc 測試 200、400、429、502 路徑
    - Controller 測試缺少 prompt 欄位時回應 400，並確認 GeminiChatService 未被呼叫
    - 每次修改後執行完整回歸測試；不得為了通過測試而刪除或放寬既有斷言（僅可為新功能新增測試）

execution_workflow:
  - step: 1
    action: 盤點需新增/修改的檔案清單與依賴差異，若涉及白名單外檔案先請示。
  - step: 2
    action: 確認 DB 與環境變數設定策略，再實作 Config、DTO、Exception、Component、Service、Controller。
  - step: 3
    action: 執行單元測試與 MockMvc 回歸測試（mvn test）。
  - step: 4
    action: 啟動 Spring Boot 服務並驗證 /health、/hello、/ai/chat 與 /ai-test.html。
  - step: 5
    action: 進行 Code Review 對照規格；若有失敗，附上失敗原因與重現步驟。

scope:
  in_scope:
    - REST 基礎架構、/health、/hello、/ai/chat、/ai-test.html
    - 統一成功/錯誤回應、例外映射
    - SQL Server 與 MyBatis 基礎設定
  out_of_scope:
    - 會員/權限/商品、Auth、對話歷史持久化、CI/CD 部署腳本