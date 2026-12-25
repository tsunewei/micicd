import os
import re
import subprocess
import sys
from pathlib import Path

REQUIRED_KEYS = {"spec_id", "status", "owner", "allowed_paths"}
SPEC_PREFIX = "md/specs/"
# 允許所有 PR 連帶修改的檔案前綴（規格本身與 CI 腳本可視需求調整）
GLOBAL_ALLOW_PREFIXES = (SPEC_PREFIX,)


def get_changed_files(base_ref: str, head_sha: str) -> list[str]:
    result = subprocess.run(
        ["git", "diff", "--name-only", f"{base_ref}...{head_sha}"],
        capture_output=True,
        text=True,
        check=True,
    )
    return [line.strip() for line in result.stdout.splitlines() if line.strip()]


def parse_frontmatter(text: str) -> tuple[dict, str]:
    match = re.match(r"^---\s*\n(.*?)\n---\s*\n?(.*)$", text, re.DOTALL)
    if not match:
        raise ValueError("Missing or malformed YAML frontmatter (--- ... ---).")

    raw_meta, body = match.group(1), match.group(2)
    meta: dict = {}
    current_list_key = None

    for line in raw_meta.splitlines():
        stripped = line.strip()
        if not stripped or stripped.startswith("#"):
            continue

        if stripped.startswith("- ") and current_list_key:
            meta[current_list_key].append(stripped[2:].strip().strip('"').strip("'"))
            continue

        current_list_key = None
        if ":" in stripped:
            key, value = stripped.split(":", 1)
            key = key.strip()
            value = value.split("#", 1)[0].strip().strip('"').strip("'")
            if value == "":
                meta[key] = []
                current_list_key = key
            else:
                meta[key] = value

    return meta, body


def path_matches(file_path: str, patterns: list[str]) -> bool:
    for pattern in patterns:
        if pattern.endswith("/") and file_path.startswith(pattern):
            return True
        if file_path == pattern:
            return True
    return False


def main() -> int:
    base_ref = os.environ.get("BASE_REF", "origin/main")
    head_sha = os.environ.get("HEAD_SHA", "HEAD")

    changed_files = get_changed_files(base_ref, head_sha)
    if not changed_files:
        print("No changed files detected.")
        return 0

    spec_files = [
        f
        for f in changed_files
        if f.startswith(SPEC_PREFIX) and f.endswith(".spec.md")
    ]
    if not spec_files:
        print(
            f"ERROR: PR must include or update at least one spec file under {SPEC_PREFIX}*.spec.md."
        )
        return 1

    allowed_paths: list[str] = []
    forbidden_paths: list[str] = []
    errors: list[str] = []

    for spec_path in spec_files:
        path = Path(spec_path)
        if not path.exists():
            continue

        content = path.read_text(encoding="utf-8")
        try:
            meta, body = parse_frontmatter(content)
        except ValueError as exc:
            errors.append(f"[{spec_path}] {exc}")
            continue

        missing = REQUIRED_KEYS - set(meta.keys())
        if missing:
            errors.append(f"[{spec_path}] Missing required keys: {sorted(missing)}")

        status = str(meta.get("status", "")).lower()
        if status not in {"approved", "implemented"}:
            errors.append(
                f"[{spec_path}] Invalid status '{status}'. Must be 'approved' or 'implemented'."
            )

        if "TODO-CONFIRM" in body:
            errors.append(f"[{spec_path}] Contains unresolved 'TODO-CONFIRM' marker.")

        spec_allowed = meta.get("allowed_paths", [])
        spec_forbidden = meta.get("forbidden_paths", [])
        if isinstance(spec_allowed, list):
            allowed_paths.extend(spec_allowed)
        if isinstance(spec_forbidden, list):
            forbidden_paths.extend(spec_forbidden)

    for changed in changed_files:
        if changed.startswith(GLOBAL_ALLOW_PREFIXES):
            continue

        if forbidden_paths and path_matches(changed, forbidden_paths):
            errors.append(f"FORBIDDEN path modified: {changed}")
            continue

        if allowed_paths and not path_matches(changed, allowed_paths):
            errors.append(
                f"OUT-OF-SCOPE path modified (not in allowed_paths): {changed}"
            )

    if errors:
        print("Spec gate failed:")
        for err in errors:
            print(f" - {err}")
        return 1

    print(
        f"Spec gate passed for {len(spec_files)} spec(s) and {len(changed_files)} file(s)."
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
