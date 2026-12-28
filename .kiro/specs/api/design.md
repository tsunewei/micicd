# design.md — AiController log 修改

## 關聯需求
- 規格文件：`.kiro/specs/api/requirements.md`

## 技術背景

### 專案概覽
- **Maven 座標**：`my.cicd:micicd:0.0.1-SNAPSHOT`
- **框架**：Spring Boot 2.7.18 / Java 17
- **套件根目錄**：`my.cicd.micicd`
- **Web**：`spring-boot-starter-web`
- **AI 整合**：Google GenAI SDK (`com.google.genai:google-genai:1.0.0`)
- **驗證**：`spring-boot-starter-validation`（JSR-303，`@NotBlank` / `@Size`，使用 `javax.validation` 命名空間）
- **資料庫**：MyBatis (`mybatis-spring-boot-starter:2.3.2`) + MS SQL Server (`mssql-jdbc:12.6.1.jre11`)（與本次修改無關，僅記錄依賴完整性）
- **測試**：`spring-boot-starter-test`（JUnit 5 + Mockito + MockMvc）

### 層次架構

```
Controller  →  Service  →  外部 AI Provider
AiController   GeminiChatService   Google Gemini API
                    ↑
              GeminiConfig（@Bean Client）
```

### 專案入口點

`MicicdApplication`（`src/main/java/my/cicd/micicd/MicicdApplication.java`）標注 `@SpringBootApplication`，透過 `SpringApplication.run(MicicdApplication.class, args)` 啟動。

### 靜態資源

`src/main/resources/static/ai-test.html`：瀏覽器端測試頁面，以 `fetch("/api/v1/ai/chat", { method: "POST", ... })` 直接呼叫 API，預設提示詞為「用一句話說明 CI/CD」。Spring Boot 啟動後可透過 `http://localhost:8080/ai-test.html` 訪問，供開發期手動驗證使用。

## 修改目標

將 `AiController.chat()` 內的 `System.out.println("123")` 改為 `System.out.println("789")`。

> **狀態**：已完成。`AiController.java` 目前確認含 `System.out.println("789")`。

## 受影響檔案

| 檔案 | 路徑 | 變更類型 |
|------|------|----------|
| `AiController.java` | `src/main/java/my/cicd/micicd/controller/AiController.java` | 程式碼修改 |

## 設計說明

### AiController

**端點**：`POST /api/v1/ai/chat`

**主要 import**：`javax.validation.Valid`（Spring Boot 2.7.x 使用 `javax.*` 命名空間，非 `jakarta.*`）

**請求流程**：
1. 接收 `@Valid @RequestBody AiChatRequest`（`prompt` 欄位：`@NotBlank`、`@Size(max = 10000)`）
2. 執行 `System.out.println("789")`（臨時除錯輸出；本次需求已完成修改）
3. 呼叫 `GeminiChatService.generateReply(prompt)`
4. 回傳 `ApiResponse<AiChatResponse>`（HTTP 200）

**回應結構**：
```json
{
  "status": "OK",
  "message": "生成成功",
  "timestamp": "2026-12-28T07:00:00Z",
  "data": {
    "model": "gemini-3.5-flash-lite",
    "reply": "..."
  }
}
```

### 錯誤處理

由 `GlobalExceptionHandler`（`@RestControllerAdvice`）統一處理：

| 例外類型 | HTTP 狀態碼 | message 來源 |
|----------|-------------|--------------|
| `ApiException`（本專案） | `exception.getHttpStatus()` | `exception.getMessage()` |
| `MethodArgumentNotValidException` | 400 Bad Request | 所有 `FieldError.getDefaultMessage()` 去重後以 `", "` 合併；若結果為空白則 fallback `"Invalid request"` |
| `HttpMessageNotReadableException` | 400 Bad Request | 固定字串 `"Invalid request body"` |
| `Exception`（未預期） | 500 Internal Server Error | 固定字串 `"Internal server error"`；以 `log.error` 記錄（格式：`Unhandled API exception: type={}`，欄位名稱為 `type`） |

**private helper**：所有 `@ExceptionHandler` 方法最終都呼叫 `private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String message, HttpServletRequest request)`，由它統一組裝 `ApiErrorResponse`（填入 `status.name()`、`message`、`Instant.now()`、`request.getRequestURI()`）並回傳 `ResponseEntity`。

`GeminiChatService` 拋出的 `ApiException` 實例：

| 情境 | HttpStatus | message |
|------|-----------|---------|
| `apiKey` 為空白 | 502 Bad Gateway | `"AI provider is not configured"` |
| Google API rate limit（code 429） | 429 Too Many Requests | `"AI provider rate limit exceeded"` |
| 其他 `RuntimeException` | 502 Bad Gateway | `"AI provider request failed or timed out"` |

**錯誤回應結構**：
```json
{
  "status": "BAD_REQUEST",
  "message": "must not be blank",
  "timestamp": "2026-12-28T07:00:00Z",
  "path": "/api/v1/ai/chat"
}
```

### DTO 結構

```
AiChatRequest（class，非 record）
  └─ prompt: String  (@NotBlank, @Size(max=10000)，均未指定 message 屬性，使用框架預設訊息)
  └─ getPrompt() / setPrompt()

AiChatResponse (record)
  └─ model: String
  └─ reply: String

ApiResponse<T> (record, @JsonInclude NON_NULL)
  └─ status: String
  └─ message: String
  └─ timestamp: Instant
  └─ data: T
  └─ static success(message, data) → status="OK"

ApiErrorResponse (record)
  └─ status: String
  └─ message: String
  └─ timestamp: Instant
  └─ path: String
```

> **注意**：`AiChatRequest` 為一般 class（非 record），使用 getter/setter；其餘 response DTO 均為 Java record。

### 服務層

`GeminiChatService` 負責：
- 建構子注入 `Client`（由 `GeminiConfig` 提供）、`apiKey`（`${gemini.api-key:}`）、`model`（`${gemini.model:gemini-4-hydrogen}`）
- 驗證 `apiKey` 是否空白（否則拋出 `my.cicd.micicd.exception.ApiException(HttpStatus.BAD_GATEWAY, ...)`）
- 呼叫 `client.models.generateContent(model, prompt, null)`，並以 nano time 計算耗時（`elapsedMillis`）
- SLF4J `log.info` 記錄成功請求（格式：`Gemini request completed: model={}, status=success, durationMs={}`）
- SLF4J `log.warn` 記錄 rate limit（格式：`Gemini request rate limited: model={}, durationMs={}`）
- SLF4J `log.warn` 記錄其他失敗（格式：`Gemini request failed: model={}, errorType={}, durationMs={}`）
- Google API rate limit（`com.google.genai.errors.ApiException` code 429）→ 拋出 `my.cicd.micicd.exception.ApiException(HttpStatus.TOO_MANY_REQUESTS, ...)`
- 其他 `RuntimeException` → 拋出 `my.cicd.micicd.exception.ApiException(HttpStatus.BAD_GATEWAY, ...)`

> **注意**：`GeminiChatService` 中有兩個名稱相同的 `ApiException`：`com.google.genai.errors.ApiException`（Google SDK）與 `my.cicd.micicd.exception.ApiException`（本專案）。程式碼以 fully-qualified name 區分，`catch` 區塊 instanceof 判斷用的是 Google SDK 的版本。

### 設定（GeminiConfig）

`GeminiConfig`（`@Configuration`）宣告 `@Bean(destroyMethod = "close")` Client，`@Bean` 方法名為 `geminiClient`，透過 `Client.builder()` 設定：
- `apiKey`（`${gemini.api-key:}`）
- `httpOptions.timeout`（`${gemini.timeout-seconds:30}` × 1000 ms）

### 設定（application.yaml）

```yaml
spring:
  application:
    name: micicd
  datasource:
    url: ${DB_URL:jdbc:sqlserver://localhost:1433;databaseName=micicd;encrypt=true;trustServerCertificate=true}
    username: ${DB_USERNAME:}
    password: ${DB_PASSWORD:}
    driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
  jackson:
    serialization:
      write-dates-as-timestamps: false

server:
  port: ${SERVER_PORT:8080}

mybatis:
  mapper-locations: classpath:/mapper/**/*.xml
  type-aliases-package: my.cicd.micicd.model
  configuration:
    map-underscore-to-camel-case: true

gemini:
  api-key: ${GOOGLE_API_KEY}
  model: ${GEMINI_MODEL:gemini-3.5-flash-lite}
  timeout-seconds: ${GEMINI_TIMEOUT_SECONDS:30}
```

> **注意**：`application.yaml` 的 `gemini.model` 預設值為 `gemini-3.5-flash-lite`，`GeminiChatService` 建構子的 `@Value` fallback 為 `gemini-4-hydrogen`。實際執行時以 `GEMINI_MODEL` 環境變數或 `application.yaml` 值為準；建構子 fallback 僅在完全未設定 Spring property 時生效（實際不會發生，因 `application.yaml` 已設定預設值）。

## 驗收條件對應

| 驗收條件 | 實作位置 | 狀態 |
|----------|----------|------|
| 正常流程能順利完成且回傳預期狀態碼 | `AiController.chat()` → `ApiResponse.success()` → HTTP 200 | ✅ |
| 輸入異常資料時顯示清楚的錯誤提示 | `GlobalExceptionHandler.handleValidation()` → `ApiErrorResponse` → HTTP 400 | ✅ |

## 注意事項

- `System.out.println("789")` 為臨時除錯輸出。正式環境建議改用 SLF4J（`GeminiChatService` 已示範正確用法），但改用 SLF4J 不在本次需求範圍內。
- `AiController` 使用建構子注入（constructor injection），符合 Spring 最佳實踐。
- 專案包含 MyBatis 與 SQL Server 依賴，但目前 `src/main` 無 mapper 或 model 實作；相關設定（`mybatis.*`、`spring.datasource.*`）已存在於 `application.yaml`，啟動時若無資料庫連線則可能出現 datasource 初始化警告。
