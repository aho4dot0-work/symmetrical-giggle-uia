#!/usr/bin/env python3
"""Validate the isolated Easter egg record series and inert language fragments."""
from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE_DIR = Path("scripts/internal/diagnostics/compatibility/legacy/locale/Easter egg")
RECORD_DIR = Path("maintenance/easter-egg/records")
MANIFEST_PATH = Path(".github/documentation/easter-egg-integrity.json")
RECORD_NAME = re.compile(
    r"^EASTER_EGG_(\d+)_(\d+)_(\d+)_(\d+)_(\d{2})(\d{2})(\d{4})\.md$"
)
VERSION_FIELD = re.compile(
    r"^\*\*Phiên bản:\*\* (easter\.egg\.\d+\.\d+\.\d+\.\d+)[ \t]*$",
    re.MULTILINE,
)
TIMESTAMP = re.compile(
    r"^\*\*Thời điểm cập nhật:\*\* (\d{2}):(\d{2}):(\d{2}) "
    r"(\d{2}):(\d{2}):(\d{4}) \(UTC([+-]\d{2}:\d{2})\)[ \t]*$",
    re.MULTILINE,
)
REQUIRED_HEADINGS = (
    "Mục tiêu cập nhật", "Nguyên nhân và lý do", "Mô tả nội dung",
    "Phạm vi thực hiện", "Chẩn đoán và đánh giá", "Kết quả",
    "Bằng chứng kiểm chứng", "Vấn đề còn tồn tại và bước tiếp theo",
    "Tài liệu nền tảng liên quan",
)
COMMENT_PREFIXES = {
    ".java": "//", ".ps1": "#", ".sh": "#", ".py": "#", ".pgsql": "--",
    ".dart": "//", ".c": "//", ".cpp": "//", ".cs": "//", ".go": "//",
    ".rs": "//", ".rb": "#", ".pl": "#", ".lua": "--", ".r": "#",
    ".jl": "#", ".kt": "//", ".swift": "//", ".scala": "//",
    ".groovy": "//", ".hs": "--", ".ex": "#", ".erl": "%",
    ".php": "<?php //", ".js": "//", ".ts": "//", ".clj": ";",
    ".fs": "//", ".ml": "(*", ".f90": "!", ".cob": "*>",
    ".asm": ";", ".vb": "'", ".cr": "#", ".d": "//",
    ".nim": "#", ".zig": "//", ".v": "//", ".tcl": "#",
    ".mm": "//", ".adb": "--", ".pas": "//", ".pro": "%",
    ".m": "%",
}
MESSAGE = "hello, this is easter egg."


def files_with_extensions(root: Path, extensions: set[str]) -> list[Path]:
    absolute = ROOT / root
    if not absolute.is_dir():
        return []
    return sorted(
        path.relative_to(ROOT)
        for path in absolute.rglob("*")
        if path.is_file() and path.suffix.lower() in extensions
    )


def record_files() -> list[Path]:
    absolute = ROOT / RECORD_DIR
    if not absolute.is_dir():
        return []
    return sorted(
        path.relative_to(ROOT)
        for path in absolute.glob("*.md")
        if RECORD_NAME.fullmatch(path.name)
    )


def git_blob_sha(path: Path) -> str:
    result = subprocess.run(
        ["git", "hash-object", f"--path={path.as_posix()}", "--stdin"],
        cwd=ROOT,
        input=(ROOT / path).read_bytes(),
        check=True,
        capture_output=True,
        text=False,
    )
    return result.stdout.decode("ascii").strip()


def git_show(base: str, path: Path) -> str | None:
    result = subprocess.run(
        ["git", "show", f"{base}:{path.as_posix()}"],
        cwd=ROOT,
        capture_output=True,
        text=True,
    )
    return result.stdout if result.returncode == 0 else None


def read_manifest() -> tuple[dict | None, list[str]]:
    absolute = ROOT / MANIFEST_PATH
    if not absolute.is_file():
        return None, [f"{MANIFEST_PATH}: thiếu manifest"]
    try:
        value = json.loads(absolute.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        return None, [f"{MANIFEST_PATH}: JSON không hợp lệ: {error}"]
    if not isinstance(value, dict):
        return None, [f"{MANIFEST_PATH}: nội dung phải là JSON object"]
    return value, []


def validate_record(path: Path) -> list[str]:
    errors: list[str] = []
    match = RECORD_NAME.fullmatch(path.name)
    if not match:
        return [f"{path}: tên hồ sơ không đúng quy tắc Easter egg"]
    content = (ROOT / path).read_text(encoding="utf-8")
    expected_version = "easter.egg." + ".".join(match.group(i) for i in range(1, 5))
    version = VERSION_FIELD.search(content)
    if not version or version.group(1) != expected_version:
        errors.append(f"{path}: phiên bản nội dung không khớp {expected_version}")
    timestamp = TIMESTAMP.search(content)
    if not timestamp:
        errors.append(f"{path}: thiếu thời điểm hh:mm:ss dd:mm:yyyy kèm UTC offset")
    else:
        filename_date = "".join(match.group(i) for i in range(5, 8))
        content_date = "".join(timestamp.group(i) for i in range(4, 7))
        if filename_date != content_date:
            errors.append(f"{path}: ngày trong tên file không khớp thời điểm cập nhật")
    for heading in REQUIRED_HEADINGS:
        if f"## {heading}" not in content:
            errors.append(f"{path}: thiếu mục bắt buộc '## {heading}'")
    return errors


def validate_source_files(paths: list[Path]) -> list[str]:
    errors: list[str] = []
    if len(paths) < 30:
        errors.append(f"{SOURCE_DIR}: cần ít nhất 30 phần mở rộng ngôn ngữ, hiện có {len(paths)}")
    for path in paths:
        extension = path.suffix.lower()
        prefix = COMMENT_PREFIXES.get(extension)
        if prefix is None:
            errors.append(f"{path}: phần mở rộng chưa có quy tắc chú thích")
            continue
        lines = [
            line.strip()
            for line in (ROOT / path).read_text(encoding="utf-8").splitlines()
            if line.strip()
        ]
        if len(lines) != 1:
            errors.append(f"{path}: mỗi mảnh nguồn phải chỉ có một dòng chú thích")
            continue
        line = lines[0]
        if extension == ".cob":
            valid_comment = line.startswith("*>")
        elif extension == ".vb":
            valid_comment = line.startswith("'")
        elif extension == ".asm":
            valid_comment = line.startswith(";")
        else:
            valid_comment = line.startswith(prefix)
        if extension == ".ml" and not line.endswith("*)"):
            valid_comment = False
        if not valid_comment:
            errors.append(f"{path}: nội dung phải là chú thích theo cú pháp của ngôn ngữ")
        if MESSAGE not in line.lower():
            errors.append(f"{path}: thiếu thông điệp chuẩn '{MESSAGE}'")
    return errors


def validate_append_only(base: str | None, field: str, current: dict) -> list[str]:
    if not base:
        return []
    previous_text = git_show(base, MANIFEST_PATH)
    if previous_text is None:
        return []
    try:
        previous = json.loads(previous_text)
    except json.JSONDecodeError:
        return [f"{MANIFEST_PATH}: manifest tại revision gốc không hợp lệ"]
    old_entries = previous.get(field, {})
    new_entries = current.get(field, {})
    errors: list[str] = []
    for key, value in old_entries.items():
        if new_entries.get(key) != value:
            errors.append(f"{MANIFEST_PATH}: không được sửa hoặc xóa mục '{key}'")
    return errors


def validate_manifest(base: str | None, records: list[Path], sources: list[Path]) -> list[str]:
    manifest, errors = read_manifest()
    if manifest is None:
        return errors
    if manifest.get("schema_version") != 1:
        return errors + [f"{MANIFEST_PATH}: schema_version phải bằng 1"]
    record_entries = manifest.get("records")
    source_entries = manifest.get("sources")
    if not isinstance(record_entries, dict) or not isinstance(source_entries, dict):
        return errors + [f"{MANIFEST_PATH}: records và sources phải là JSON object"]

    current_records = {path.as_posix() for path in records}
    current_sources = {path.as_posix() for path in sources}
    for path in sorted(current_records - set(record_entries)):
        errors.append(f"{path}: chưa được đăng ký trong {MANIFEST_PATH}")
    for path in sorted(set(record_entries) - current_records):
        errors.append(f"{path}: manifest tham chiếu hồ sơ không tồn tại")
    for path in sorted(current_sources - set(source_entries)):
        errors.append(f"{path}: chưa được đăng ký trong {MANIFEST_PATH}")
    for path in sorted(set(source_entries) - current_sources):
        errors.append(f"{path}: manifest tham chiếu mảnh nguồn không tồn tại")

    for name, expected_sha in sorted(record_entries.items()):
        path = Path(name)
        if path not in records or not (ROOT / path).is_file():
            continue
        actual_sha = git_blob_sha(path)
        if actual_sha != expected_sha:
            errors.append(f"{name}: hồ sơ đã thay đổi; expected {expected_sha}, actual {actual_sha}")
    for name, expected_sha in sorted(source_entries.items()):
        path = Path(name)
        if path not in sources or not (ROOT / path).is_file():
            continue
        actual_sha = git_blob_sha(path)
        if actual_sha != expected_sha:
            errors.append(f"{name}: mảnh nguồn đã thay đổi; expected {expected_sha}, actual {actual_sha}")

    errors.extend(validate_append_only(base, "records", manifest))
    errors.extend(validate_append_only(base, "sources", manifest))
    return errors


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--base", help="Git ref dùng để kiểm tra tính bất biến của manifest")
    args = parser.parse_args()

    records = record_files()
    sources = files_with_extensions(SOURCE_DIR, set(COMMENT_PREFIXES))
    errors: list[str] = []
    if not records:
        errors.append(f"{RECORD_DIR}: chưa có hồ sơ Easter egg")
    for path in records:
        errors.extend(validate_record(path))
    errors.extend(validate_source_files(sources))
    errors.extend(validate_manifest(args.base, records, sources))

    if errors:
        print("Easter egg validation phát hiện vấn đề:")
        for error in errors:
            print(f"- {error}")
        return 1
    print(
        f"Easter egg validation passed: {len(sources)} mảnh chú thích, "
        f"{len(records)} hồ sơ phiên bản độc lập."
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
