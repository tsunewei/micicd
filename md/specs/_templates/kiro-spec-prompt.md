# Kiro 轉規格指令範本（交接 Eclipse 實作）

請根據下方「需求內容」，在專案中整理並產出正式開發規格，供 Eclipse 端進行實作與除錯。

## 需求內容
<貼上功能需求、輸入輸出預期、限制條件>

## 嚴格檔案邊界（只寫規格，不寫程式碼）
- **允許修改／新增**：`md/specs/SPEC-YYYY-NNN-<slug>.spec.md`、`.kiro/specs/<feature>/` 下的 `requirements.md`、`design.md`、`tasks.md`
- **禁止修改**：`src/`、`pom.xml`、`security/`、`db/migration/`、CI/CD 設定檔與任何既有原始碼
- 若發現既有架構缺口（例如 DTO 缺少欄位或 Exception 層需擴充），**只寫進規格的風險／前置項**，不要直接改程式

## 規格必含內容
1. **範圍與非目標**：明確寫出包含什麼、不包含什麼。
2. **API / 介面契約**：端點或方法簽名、Request/Response DTO 欄位、型別與 Bean Validation 約束（需先註明專案既有命名空間，例如 `javax.validation` 或 `jakarta.validation`）。
3. **錯誤碼與狀態碼對應**：列出錯誤碼（如 `ERR_INVALID_PROMPT`）、HTTP 狀態碼，並標明是否需要動到全域 `ExceptionHandler`。
4. **任務拆解（T1, T2...）**：每個任務附上：
   - `allowed_paths`（精準到檔案或測試目錄）
   - `forbidden_paths`
   - 驗收條件與測試案例（JUnit / 整合測試）
5. **Eclipse 交接備註**：提醒需要特別留意的相容性、DB/Migration 依賴或手動驗證步驟。

## 輸出回報格式
完成後只列出：
- 新增／修改的規格檔案清單
- `git status --short` 確認沒有觸碰程式與禁改路徑
