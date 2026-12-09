#!/usr/bin/env python3
"""Validate Markdown links and the required structure of changed evolution records."""
from __future__ import annotations
import argparse
import re
import subprocess
import sys
from pathlib import Path
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
RECORD_ROOT = Path("docs/records")
RECORD_NAME = re.compile(r"^\d+\.\d+\.\d+\.\d+_\d{8}_[a-z0-9]+(?:-[a-z0-9]+)*\.md$")
STABLE_NAME = re.compile(r"^[A-Z0-9]+(?:_[A-Z0-9]+)*\.md$")
TIMESTAMP = re.compile(r"^\*\*Thời điểm cập nhật:\*\* \d{2}:\d{2}:\d{2} \d{2}:\d{2}:\d{4} \(UTC[+-]\d{2}:\d{2}\)[ \t]*$", re.MULTILINE)
REQUIRED_HEADINGS = (
    "Mục tiêu cập nhật", "Nguyên nhân và lý do", "Mô tả nội dung",
    "Phạm vi thực hiện", "Chẩn đoán và đánh giá", "Kết quả",
    "Bằng chứng kiểm chứng", "Vấn đề còn tồn tại và bước tiếp theo",
    "Tài liệu nền tảng liên quan",
)

def markdown_files() -> list[Path]:
    return sorted(path.relative_to(ROOT) for path in ROOT.rglob("*.md")
                  if ".git" not in path.parts and not any(part.startswith(".") for part in path.parts))

def changed_files(base: str | None) -> dict[Path, str]:
    if not base:
        return {path: "A" for path in markdown_files()}
    result = subprocess.run(["git", "diff", "--name-status", f"{base}...HEAD"],
                            cwd=ROOT, check=True, capture_output=True, text=True)
    changed: dict[Path, str] = {}
    for line in result.stdout.splitlines():
        fields = line.split("\t")
        status = fields[0]
        path = Path(fields[-1])
        if path.suffix == ".md":
            changed[path] = status
    return changed

def remove_fenced_code(content: str) -> str:
    return re.sub(r"^\s*(\x60{3,}|~{3,}).*?^\s*\1\s*$", "", content, flags=re.MULTILINE | re.DOTALL)

def validate_names(paths: list[Path]) -> list[str]:
    errors: list[str] = []
    for path in paths:
        if path.name == "README.md":
            continue
        if path.parts[:2] == RECORD_ROOT.parts:
            if path.name == "RECORD_TEMPLATE.md" or RECORD_NAME.match(path.name):
                continue
        if not STABLE_NAME.fullmatch(path.name):
            errors.append(f"{path}: tài liệu nền tảng phải dùng tên SNAKE_UPPER_CASE.md")
    return errors

def validate_links(paths: list[Path]) -> list[str]:
    errors: list[str] = []
    link_pattern = re.compile(r"(?<!!)\[[^\]]*\]\(([^)]+)\)")
    for relative in paths:
        source = ROOT / relative
        content = remove_fenced_code(source.read_text(encoding="utf-8"))
        for match in link_pattern.finditer(content):
            target = match.group(1).strip().split(maxsplit=1)[0].strip("<>")
            parsed = urlsplit(target)
            if parsed.scheme or target.startswith("//"):
                continue
            raw_path = unquote(parsed.path)
            destination = (source.parent / raw_path).resolve() if raw_path else source.resolve()
            try:
                destination.relative_to(ROOT)
            except ValueError:
                errors.append(f"{relative}: liên kết vượt ra ngoài repository: {target}")
                continue
            if not destination.exists():
                line = content.count("\n", 0, match.start()) + 1
                errors.append(f"{relative}:{line}: đích liên kết không tồn tại: {target}")
    return errors

def validate_record(path: Path) -> list[str]:
    errors: list[str] = []
    if not RECORD_NAME.match(path.name):
        errors.append(f"{path}: tên hồ sơ sai quy tắc phiên bản và ngày")
    content = (ROOT / path).read_text(encoding="utf-8")
    if not TIMESTAMP.search(content):
        errors.append(f"{path}: thiếu thời điểm hh:mm:ss dd:mm:yyyy kèm UTC offset")
    for heading in REQUIRED_HEADINGS:
        if f"## {heading}" not in content:
            errors.append(f"{path}: thiếu mục bắt buộc '## {heading}'")
    return errors

def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--base", help="Git ref dùng để xác định các file Markdown thay đổi")
    args = parser.parse_args()
    files = markdown_files()
    errors = validate_names(files) + validate_links(files)
    changed = changed_files(args.base)
    for path, status in sorted(changed.items()):
        if path.parts[:2] == RECORD_ROOT.parts and path.name not in {"README.md", "RECORD_TEMPLATE.md"}:
            content = (ROOT / path).read_text(encoding="utf-8")
            current_format = TIMESTAMP.search(content) and all(
                f"## {heading}" in content for heading in REQUIRED_HEADINGS
            )
            if status.startswith("A") or current_format:
                errors.extend(validate_record(path))
    if errors:
        print("Kiểm tra tài liệu phát hiện vấn đề:")
        for error in errors:
            print(f"- {error}")
        return 1
    print(f"Kiểm tra thành công: {len(files)} file Markdown, {len(changed)} file thay đổi.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
