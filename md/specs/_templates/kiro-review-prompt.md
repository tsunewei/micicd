請執行**唯讀審查**，不要修改任何檔案。

請對照以下規格與任務：
- 規格書：`md/specs/<spec-file>.spec.md`
- 任務清單：`.kiro/specs/<feature>/tasks.md`（目標任務：`<T1 / T2...>`）

請執行 `git status --short` 與 `git diff`（包含新增的未追蹤檔案），並依以下 4 點簡短回報：
1. **邊界檢查**：是否有任何檔案超出該任務的 `allowed_paths`？是否有動到 `forbidden_paths`（如 `pom.xml`、`security/`、`db/migration/` 或無關既有類別）？
2. **規格符合度**：DTO 欄位、驗證約束（如 `@NotBlank`、`@Size`、`@Min`/`@Max`）與錯誤碼是否完全符合規格？若有缺漏請列出。
3. **相容性風險**：是否破壞既有建構子、Controller、全域 `ExceptionHandler` 或套件命名空間（`javax` vs `jakarta`）？
4. **結論**：給出 `PASS` 或 `NEEDS_FIX`，並只列出必須修正的具體項目（附檔名與行號）。
EOF
