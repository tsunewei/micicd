---
spec_id: SPEC-YYYY-NNN
status: draft # draft | approved | implemented
owner: backend-team
allowed_paths:
  - src/main/java/my/cicd/micicd/controller/
  - src/main/java/my/cicd/micicd/service/
  - src/main/java/my/cicd/micicd/dto/
  - src/main/java/my/cicd/micicd/exception/
  - src/main/resources/static/
  - src/test/java/my/cicd/micicd/
forbidden_paths:
  - src/main/java/my/cicd/micicd/MicicdApplication.java
  - src/main/java/my/cicd/micicd/config/
  - src/main/resources/application.yaml
  - pom.xml
  - mvnw
  - mvnw.cmd
---

# SPEC-YYYY-NNN：<功能名稱>

## 1. 目標與非目標（Out of Scope）
- 目標：
- 非目標（Out of Scope）：
  - TODO-CONFIRM（若有尚未確認的邊界或依賴，請先列在此）

## 2. API / 契約與錯誤碼
- 端點或介面：
- Request / Response 範例：
- 錯誤碼與映射：

## 3. 驗收條件（Given / When / Then）
- Given：
  When：
  Then：

## 4. 測試與驗證
- 單元測試：
- 驗證指令：
  - `./mvnw -B test`
