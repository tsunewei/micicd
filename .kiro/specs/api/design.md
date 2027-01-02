# design.md — AI Chat API 架構設計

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
- **資料庫**：MyBatis (`mybatis-spring-boot-starter:2.3.2`) + MS SQL Server (`mssql-jdbc:12.6.1.jre11`)（與 AI Chat 功能無關，僅記錄依賴完整性）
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

## AiController

**路由前綴**：`/api/v1/ai`

**主要 import**：`javax.validation.Valid`（Spring Boot 2.7.x 使用 `javax.*` 命名空間，非 `jakarta.*`）

**使用建構子注入（constructor injection）**，符合 Spring 最佳實踐。

### 端點一：POST /api/v1/ai/chat（已完成）

**請求流程**：
1. 接收 `@Valid @RequestBody AiChatRequest`（`prompt` 欄位：`@NotBlank`、`@Size(max = 10000)`）
2. 呼叫 `GeminiChatService.generateReply(prompt)`
3. 回傳 `ApiResponse<AiChatResponse>`（HTTP 200）

> `System.out.println("789")` 已於前一迭代移除，目前程式碼無除錯輸出。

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

### 端點二：POST /api/v1/ai/adducer（待實作）

對應需求：在 `AiController` 新增 `adducer()` 方法。

**設計原則**：
- 方法名稱：`adducer`，對應 `@PostMapping("/adducer")`
- 接收與 `chat` 相同的請求結構（`@Valid @RequestBody AiChatRequest`），亦以 `prompt` 作為輸入
- 在呼叫 AI 前，將 prompt 前綴一段引導語（`"請提供支持以下主張的論據："`），使 Gemini 以「舉例佐證」的角色回應
- 呼叫 `GeminiChatService.generateReply(enrichedPrompt)`
- 回傳 `ApiResponse<AiChatResponse>`（HTTP 200），`message` 固定為 `"論據生成成功"`

**請求流程**：
1. 接收 `@Valid @RequestBody AiChatRequest`
2. 組合 enrichedPrompt：`"請提供支持以下主張的論據：" + prompt`
3. 呼叫 `GeminiChatService.generateReply(enrichedPrompt)`
4. 回傳 `ApiResponse.success("論據生成成功", result)`（HTTP 200）

**回應結構**（與 `/chat` 相同格式）：
```json
{
  "status": "OK",
  "message": "論據生成成功",
  "timestamp": "2026-12-28T07:00:00Z",
  "data": {
    "model": "gemini-3.5-flash-lite",
    "reply": "..."
  }
}
```

**錯誤處理**：沿用現有 `GlobalExceptionHandler`，不需額外處理；驗證失敗回 400，AI 服務異常回 502 / 429。

## 錯誤處理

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
  "path": "/api/v1/ai/adducer"
}
```

## DTO 結構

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

> **注意**：`AiChatRequest` 為一般 class（非 record），使用 getter/setter；其餘 response DTO 均為 Java record。`adducer()` 端點直接複用現有所有 DTO，不需新增 DTO 類別。

## 服務層

`GeminiChatService` 負責：
- 建構子注入 `Client`（由 `GeminiConfig` 提供）、`apiKey`（`${gemini.api-key:}`）、`model`（`${gemini.model:gemini-4-hydrogen}`）
- 驗證 `apiKey` 是否空白（否則拋出 `my.cicd.micicd.exception.ApiException(HttpStatus.BAD_GATEWAY, ...)`）
- 呼叫 `client.models.generateContent(model, prompt, null)`，並以 `private long elapsedMillis(long startedAt)` 計算耗時（單位 ms，使用 `System.nanoTime()`）
- SLF4J `log.info` 記錄成功請求（格式：`Gemini request completed: model={}, status=success, durationMs={}`）
- SLF4J `log.warn` 記錄 rate limit（格式：`Gemini request rate limited: model={}, durationMs={}`）
- SLF4J `log.warn` 記錄其他失敗（格式：`Gemini request failed: model={}, errorType={}, durationMs={}`）
- Google API rate limit（`com.google.genai.errors.ApiException` code 429）→ 拋出 `my.cicd.micicd.exception.ApiException(HttpStatus.TOO_MANY_REQUESTS, ...)`
- 其他 `RuntimeException` → 拋出 `my.cicd.micicd.exception.ApiException(HttpStatus.BAD_GATEWAY, ...)`

> `adducer()` 端點直接呼叫現有 `generateReply(String prompt)`，prompt 在 Controller 層已完成前綴拼接，服務層無需感知端點差異。

**耗時計算實作細節**：
- 成功路徑：`log.info` 直接呼叫 `elapsedMillis(startedAt)`
- 失敗路徑：`catch (RuntimeException exception)` 區塊內先以 `long duration = elapsedMillis(startedAt)` 儲存耗時，再傳入對應的 `log.warn`

> **注意**：`GeminiChatService` 中有兩個名稱相同的 `ApiException`：`com.google.genai.errors.ApiException`（Google SDK，以 `import` 引入）與 `my.cicd.micicd.exception.ApiException`（本專案，以 fully-qualified name 拋出）。`catch` 區塊以 Java 16 pattern matching instanceof 語法區分：`exception instanceof ApiException googleException && googleException.code() == 429`，其中 `ApiException` 指的是已 import 的 Google SDK 版本。

## 設定（GeminiConfig）

`GeminiConfig`（`@Configuration`）宣告 `@Bean(destroyMethod = "close")` Client，`@Bean` 方法名為 `geminiClient`，透過 `Client.builder()` 設定：
- `apiKey`（`${gemini.api-key:}`）
- `httpOptions`：`HttpOptions.builder().timeout(timeoutSeconds * 1000).build()`，其中 `timeoutSeconds` 注入自 `${gemini.timeout-seconds:30}`（預設 30 秒，乘 1000 後單位為 ms）

**import**：`com.google.genai.types.HttpOptions`

## 設定（application.yaml）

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

## CI/CD Pipeline

### PR Gate（`.github/workflows/pr-gate.yml`）

PR 合併至 `master` 或 `main` 前，GitHub Actions 會依序執行兩個 job：

**job 1：`spec-check`**（`Spec & Boundary Check`）
- 環境：ubuntu-latest + Python 3.11
- 執行腳本：`scripts/check_spec.py`
- 功能：
  1. 比對 PR 的 changed files（`git diff --name-only BASE...HEAD`）
  2. 要求至少一個 `md/specs/*.spec.md` 被新增或修改；若無則直接 fail
  3. 解析各 spec 檔的 YAML frontmatter（`--- ... ---` 區塊），驗證必要欄位、`status` 值及無 `TODO-CONFIRM` 標記
  4. 以 `allowed_paths` 與 `forbidden_paths` 清單檢查所有 changed files 是否在允許範圍內

**job 2：`build-and-test`**（`Build & Unit Tests`）
- 需要 `spec-check` 通過後才執行（`needs: spec-check`）
- 環境：ubuntu-latest + JDK 17（Temurin，Maven cache）
- 執行：`./mvnw -B test`

### Spec 檔案格式（`md/specs/*.spec.md`）

每個 spec 檔案必須在文件頂端包含 YAML frontmatter，欄位說明如下：

```yaml
---
spec_id: <唯一識別字串>
status: approved   # 或 implemented
owner: <負責人>
allowed_paths:
  - src/main/java/my/cicd/micicd/controller/
  - src/test/java/my/cicd/micicd/controller/
# 選填
forbidden_paths:
  - src/main/resources/db/
---
```

| 欄位 | 必填 | 說明 |
|------|------|------|
| `spec_id` | ✅ | spec 唯一識別字串 |
| `status` | ✅ | 只接受 `approved` 或 `implemented` |
| `owner` | ✅ | 負責人識別字串 |
| `allowed_paths` | ✅ | 此 PR 允許修改的路徑清單（目錄以 `/` 結尾；精確檔案直接列出完整路徑）；`md/specs/` 下的檔案全域免除檢查 |
| `forbidden_paths` | ❌ | 明確禁止修改的路徑清單（選填） |

> **注意**：`check_spec.py` 的路徑比對邏輯：以 `/` 結尾的 pattern 採前綴比對；不以 `/` 結尾則進行完整路徑比對。changed files 中屬於 `md/specs/` 前綴的檔案直接略過路徑檢查。

## 受影響檔案

| 檔案 | 路徑 | 說明 |
|------|------|------|
| `AiController.java` | `src/main/java/my/cicd/micicd/controller/AiController.java` | POST /api/v1/ai/chat 與 POST /api/v1/ai/adducer 端點 |
| `AiControllerTest.java` | `src/test/java/my/cicd/micicd/controller/AiControllerTest.java` | adducer 端點測試（需新增） |
| `GeminiChatService.java` | `src/main/java/my/cicd/micicd/service/GeminiChatService.java` | Gemini API 呼叫與錯誤處理（無需修改） |
| `GeminiConfig.java` | `src/main/java/my/cicd/micicd/config/GeminiConfig.java` | Gemini Client Bean（無需修改） |
| `GlobalExceptionHandler.java` | `src/main/java/my/cicd/micicd/exception/GlobalExceptionHandler.java` | 統一錯誤回應（無需修改） |
| `ApiException.java` | `src/main/java/my/cicd/micicd/exception/ApiException.java` | 業務例外（無需修改） |
| `AiChatRequest.java` | `src/main/java/my/cicd/micicd/dto/AiChatRequest.java` | 請求 DTO（無需修改） |
| `AiChatResponse.java` | `src/main/java/my/cicd/micicd/dto/AiChatResponse.java` | 回應 DTO（無需修改） |
| `ApiResponse.java` | `src/main/java/my/cicd/micicd/dto/ApiResponse.java` | 通用成功回應包裝（無需修改） |
| `ApiErrorResponse.java` | `src/main/java/my/cicd/micicd/dto/ApiErrorResponse.java` | 錯誤回應包裝（無需修改） |

## 驗收條件對應

| 驗收條件 | 實作位置 | 狀態 |
|----------|----------|------|
| 正常流程能順利完成且回傳預期狀態碼（chat） | `AiController.chat()` → `ApiResponse.success()` → HTTP 200 | ✅ |
| 正常流程能順利完成且回傳預期狀態碼（adducer） | `AiController.adducer()` → `ApiResponse.success()` → HTTP 200 | ⬜ |
| 輸入異常資料時顯示清楚的錯誤提示（chat） | `GlobalExceptionHandler.handleValidation()` → `ApiErrorResponse` → HTTP 400 | ✅ |
| 輸入異常資料時顯示清楚的錯誤提示（adducer） | 同上，沿用 `GlobalExceptionHandler`，不需額外實作 | ⬜ |

## 注意事項

- `System.out.println("789")` 已從 `AiController.java` 移除（前一迭代完成），目前程式碼以建構子注入為唯一副作用。
- 專案包含 MyBatis 與 SQL Server 依賴，但目前 `src/main` 無 mapper 或 model 實作；相關設定（`mybatis.*`、`spring.datasource.*`）已存在於 `application.yaml`，啟動時若無資料庫連線則可能出現 datasource 初始化警告。
- 任何欲合併至主線的 PR 必須在 `md/specs/` 下提供對應的 `.spec.md` 檔案，否則 `spec-check` job 會阻擋合併。
