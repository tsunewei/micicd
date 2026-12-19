project:
  name: micicd
  description: 以 Spring Boot 建立的 REST API 基礎服務
  service_type: API
  version: 0.0.1-SNAPSHOT
  package: my.cicd.micicd

technology:
  language: Java 17
  framework: Spring Boot 2.7.x
  build_tool: Maven
  database: Microsoft SQL Server
  orm: MyBatis
  api_style: RESTful
  data_format: JSON

architecture:
  layers:
    - controller: 處理 HTTP 請求與回應
    - service: 處理業務邏輯
    - mapper: 透過 MyBatis 存取資料庫
    - dto: 定義 API 請求與回應物件
    - model: 定義資料庫實體
    - exception: 統一處理例外
    - config: 管理資料庫與應用程式設定

dependencies:
  - spring-boot-starter-web
  - spring-boot-starter-validation
  - mybatis-spring-boot-starter
  - microsoft-sql-server-jdbc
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

response_format:
  success:
    status: String
    message: String
    timestamp: Instant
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
  my.cicd.micicd.service:
    - ApiService
  my.cicd.micicd.mapper:
    - 功能相關 MyBatis Mapper Interface
  my.cicd.micicd.model:
    - 功能相關資料實體
  my.cicd.micicd.dto:
    - ApiResponse
    - 功能相關 Request/Response DTO
  my.cicd.micicd.exception:
    - GlobalExceptionHandler
    - ApiException
  my.cicd.micicd.config:
    - 應用程式與資料庫設定

non_functional_requirements:
  configuration:
    - 不可將資料庫帳密直接寫入原始碼
    - 使用環境變數或外部設定提供敏感資訊
  logging:
    - 記錄請求來源、處理結果及例外資訊
  security:
    - 不開放不必要的端點
    - 啟用正式驗證前不得使用預設或範例帳密
  testing:
    - 單元測試覆蓋 Service 與業務邏輯
    - MockMvc 測試 Controller
    - 使用 MyBatis 測試資料來源或獨立測試資料庫
  api:
    - 使用正確的 HTTP 狀態碼
    - 錯誤回應格式需一致
    - 長時間實作功能前先確認資料庫與連線設定

implementation_scope:
  included:
    - Spring Boot REST API 基礎架構
    - Controller、Service、DTO 分層
    - Health endpoint
    - Hello endpoint
    - 統一成功及錯誤回應格式
    - Microsoft SQL Server 連線設定
    - MyBatis Mapper 與 XML 設定
  excluded:
    - 完整會員、權限或商品功能
    - 認證與授權機制
    - CI/CD 部署設定
