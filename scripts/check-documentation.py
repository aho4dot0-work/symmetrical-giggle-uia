#!/usr/bin/env python3
"""Validate Markdown links, record structure, parent update links, legacy aliases, and immutable record integrity."""
from __future__ import annotations

import argparse
import json
import os
import re
import subprocess
import sys
from pathlib import Path
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
RECORD_ROOT = Path("docs/records")
RECORD_MANIFEST = Path(".github/documentation/record-integrity.json")
LEGACY_PATHS_FILE = Path(".github/documentation/legacy-paths.json")
RECORD_NAME = re.compile(r"^(\d+\.\d+\.\d+\.\d+)_(\d{2})(\d{2})(\d{4})_[a-z0-9]+(?:-[a-z0-9]+)*\.md$")
STABLE_NAME = re.compile(r"^[A-Z0-9]+(?:_[A-Z0-9]+)*\.md$")
TIMESTAMP = re.compile(
    r"^\*\*Thời điểm cập nhật:\*\* (\d{2}):(\d{2}):(\d{2}) "
    r"(\d{2}):(\d{2}):(\d{4}) \(UTC([+-]\d{2}:\d{2})\)[ \t]*$",
    re.MULTILINE,
)
VERSION_FIELD = re.compile(r"^\*\*Phiên bản:\*\* ([0-9]+\.[0-9]+\.[0-9]+\.[0-9]+)[ \t]*$", re.MULTILINE)
REQUIRED_HEADINGS = (
    "Mục tiêu cập nhật",
    "Nguyên nhân và lý do",
    "Mô tả nội dung",
    "Phạm vi thực hiện",
    "Chẩn đoán và đánh giá",
    "Kết quả",
    "Bằng chứng kiểm chứng",
    "Vấn đề còn tồn tại và bước tiếp theo",
    "Tài liệu nền tảng liên quan",
)


def markdown_files() -> list[Path]:
    return sorted(
        path.relative_to(ROOT)
        for path in ROOT.rglob("*.md")
        if ".git" not in path.parts and not any(part.startswith(".") for part in path.parts)
    )


def record_files() -> list[Path]:
    root = ROOT / RECORD_ROOT
    if not root.exists():
        return []
    return sorted(
        path.relative_to(ROOT)
        for path in root.rglob("*.md")
        if RECORD_NAME.fullmatch(path.name)
    )


def changed_files(base: str | None) -> dict[Path, str]:
    if not base:
        return {}
    result = subprocess.run(
        ["git", "diff", "--name-status", f"{base}...HEAD"],
        cwd=ROOT,
        check=True,
        capture_output=True,
        text=True,
    )
    changed: dict[Path, str] = {}
    for line in result.stdout.splitlines():
        fields = line.split("\t")
        if len(fields) < 2:
            continue
        status = fields[0]
        path = Path(fields[-1])
        if path.suffix == ".md":
            changed[path] = status
    return changed


def git_show(base: str, path: Path) -> str | None:
    result = subprocess.run(
        ["git", "show", f"{base}:{path.as_posix()}"],
        cwd=ROOT,
        capture_output=True,
        text=True,
    )
    return result.stdout if result.returncode == 0 else None


def git_blob_sha(path: Path) -> str:
    result = subprocess.run(
        ["git", "hash-object", "--stdin"],
        cwd=ROOT,
        input=(ROOT / path).read_bytes(),
        check=True,
        capture_output=True,
        text=False,
    )
    return result.stdout.decode("ascii").strip()


def read_json(path: Path) -> tuple[dict | None, list[str]]:
    errors: list[str] = []
    absolute = ROOT / path
    if not absolute.is_file():
        return None, [f"{path}: thiếu tệp manifest bắt buộc"]
    try:
        value = json.loads(absolute.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        return None, [f"{path}: JSON không hợp lệ: {error}"]
    if not isinstance(value, dict):
        return None, [f"{path}: nội dung gốc phải là JSON object"]
    return value, errors


def validate_append_only(base: str | None, path: Path, field: str, current: dict) -> list[str]:
    if not base:
        return []
    previous_text = git_show(base, path)
    if previous_text is None:
        return []
    try:
        previous = json.loads(previous_text)
    except json.JSONDecodeError:
        return [f"{path}: manifest ở revision gốc không phải JSON hợp lệ"]
    previous_entries = previous.get(field, {})
    current_entries = current.get(field, {})
    errors: list[str] = []
    for key, value in previous_entries.items():
        if current_entries.get(key) != value:
            errors.append(
                f"{path}: không được sửa hoặc xóa mục đã ghi nhận '{key}'"
            )
    return errors


def load_legacy_aliases() -> tuple[dict[str, str], list[str]]:
    data, errors = read_json(LEGACY_PATHS_FILE)
    if data is None:
        return {}, errors
    aliases = data.get("aliases")
    if data.get("schema_version") != 1 or not isinstance(aliases, dict):
        return {}, errors + [f"{LEGACY_PATHS_FILE}: schema_version hoặc aliases không hợp lệ"]
    return aliases, errors


def validate_names(paths: list[Path], aliases: dict[str, str]) -> list[str]:
    errors: list[str] = []
    alias_paths = set(aliases)
    for path in paths:
        relative = path.as_posix()
        if path.name == "README.md" or relative in alias_paths:
            continue
        if path.parts[:2] == RECORD_ROOT.parts:
            if path.name == "RECORD_TEMPLATE.md" or RECORD_NAME.fullmatch(path.name):
                continue
        if not STABLE_NAME.fullmatch(path.name):
            errors.append(f"{relative}: tài liệu nền tảng phải dùng tên SNAKE_UPPER_CASE.md")
    return errors


def validate_legacy_aliases(aliases: dict[str, str]) -> list[str]:
    errors: list[str] = []
    for old_name, canonical_name in sorted(aliases.items()):
        old_path = Path(old_name)
        canonical_path = Path(canonical_name)
        old_absolute = ROOT / old_path
        canonical_absolute = ROOT / canonical_path
        if not old_absolute.is_file():
            errors.append(f"{old_name}: thiếu trang tương thích cho đường dẫn lịch sử")
            continue
        if not canonical_absolute.is_file():
            errors.append(f"{old_name}: tài liệu chính thức không tồn tại: {canonical_name}")
            continue
        expected_link = os.path.relpath(canonical_absolute, old_absolute.parent).replace(os.sep, "/")
        content = old_absolute.read_text(encoding="utf-8")
        if f"]({expected_link})" not in content:
            errors.append(f"{old_name}: trang tương thích phải liên kết đến {canonical_name}")
    return errors


def remove_fenced_code(content: str) -> str:
    return re.sub(
        r"^\s*(\x60{3,}|~{3,}).*?^\s*\1\s*$",
        "",
        content,
        flags=re.MULTILINE | re.DOTALL,
    )


def validate_links(paths: list[Path]) -> list[str]:
    errors: list[str] = []
    link_pattern = re.compile(r"(?<!!) \[[^\]]*\]\(([^)]+)\)", re.VERBOSE)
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
    match = RECORD_NAME.fullmatch(path.name)
    if not match:
        return [f"{path}: tên hồ sơ sai quy tắc phiên bản và ngày"]
    content = (ROOT / path).read_text(encoding="utf-8")
    timestamp = TIMESTAMP.search(content)
    if not timestamp:
        errors.append(f"{path}: thiếu thời điểm hh:mm:ss dd:mm:yyyy kèm UTC offset")
    else:
        filename_date = f"{match.group(2)}{match.group(3)}{match.group(4)}"
        content_date = f"{timestamp.group(4)}{timestamp.group(5)}{timestamp.group(6)}"
        if filename_date != content_date:
            errors.append(f"{path}: ngày trong tên file không khớp thời điểm cập nhật")
    version_field = VERSION_FIELD.search(content)
    if not version_field or version_field.group(1) != match.group(1):
        errors.append(f"{path}: phiên bản trong nội dung không khớp tên file")
    for heading in REQUIRED_HEADINGS:
        if f"## {heading}" not in content:
            errors.append(f"{path}: thiếu mục bắt buộc '## {heading}'")
    return errors


def record_type(content: str) -> str | None:
    match = re.search(r"^\*\*Loại hồ sơ:\*\* ([a-z]+)[ \t]*$", content, re.MULTILINE)
    return match.group(1) if match else None


def record_version(path: Path, content: str) -> str | None:
    filename = RECORD_NAME.fullmatch(path.name)
    field = VERSION_FIELD.search(content)
    if not filename or not field:
        return None
    return field.group(1)


def section_text(content: str, heading: str) -> str | None:
    pattern = rf"^## {re.escape(heading)}[ \t]*\n(.*?)(?=^## |\Z)"
    match = re.search(pattern, content, re.MULTILINE | re.DOTALL)
    return match.group(1) if match else None


def resolve_markdown_target(source: Path, target: str) -> Path | None:
    parsed = urlsplit(target.strip())
    if parsed.scheme or target.startswith("//") or not parsed.path:
        return None
    destination = (ROOT / source.parent / unquote(parsed.path)).resolve()
    try:
        destination.relative_to(ROOT)
    except ValueError:
        return None
    return destination.relative_to(ROOT)


def markdown_targets(content: str) -> list[str]:
    return [
        match.group(1).strip().split(maxsplit=1)[0].strip("<>")
        for match in re.finditer(r"(?<!!)\[[^\]]*\]\(([^)]+)\)", content)
    ]


def validate_record_parent(path: Path, changed: dict[Path, str]) -> list[str]:
    absolute = ROOT / path
    content = absolute.read_text(encoding="utf-8")
    kind = record_type(content)
    if kind == "update" or kind is None:
        return []

    errors: list[str] = []
    parent_section = section_text(content, "Hồ sơ cập nhật cha")
    if parent_section is None:
        return [f"{path}: hồ sơ thành phần mới phải có mục '## Hồ sơ cập nhật cha'"]

    parent_targets = markdown_targets(parent_section)
    if len(parent_targets) != 1:
        return [f"{path}: mục 'Hồ sơ cập nhật cha' phải chứa đúng một liên kết update"]

    parent_path = resolve_markdown_target(path, parent_targets[0])
    if parent_path is None:
        return [f"{path}: liên kết hồ sơ cập nhật cha phải là đường dẫn nội bộ hợp lệ"]
    if parent_path.parts[:3] != ("docs", "records", "updates"):
        errors.append(f"{path}: hồ sơ cha phải nằm trong docs/records/updates")
        return errors
    if not (ROOT / parent_path).is_file():
        return errors + [f"{path}: hồ sơ cập nhật cha không tồn tại: {parent_path}"]

    if changed.get(parent_path, "").startswith("A") is False:
        errors.append(f"{path}: hồ sơ cập nhật cha phải được thêm trong cùng Pull Request")
    parent_content = (ROOT / parent_path).read_text(encoding="utf-8")
    if record_type(parent_content) != "update":
        errors.append(f"{parent_path}: hồ sơ cha phải có loại hồ sơ update")

    child_version = record_version(path, content)
    parent_version = record_version(parent_path, parent_content)
    if child_version is None or parent_version is None or child_version != parent_version:
        errors.append(
            f"{path}: phiên bản hồ sơ thành phần phải trùng phiên bản update cha "
            f"({child_version or 'không hợp lệ'} != {parent_version or 'không hợp lệ'})"
        )

    component_section = section_text(parent_content, "Hồ sơ thành phần")
    if component_section is None:
        errors.append(f"{parent_path}: hồ sơ update phải có mục '## Hồ sơ thành phần'")
    else:
        linked_children = {
            resolve_markdown_target(parent_path, target)
            for target in markdown_targets(component_section)
        }
        if path not in linked_children:
            errors.append(f"{parent_path}: thiếu liên kết ngược đến hồ sơ thành phần {path}")
    return errors


def validate_record_integrity(base: str | None) -> list[str]:
    manifest, errors = read_json(RECORD_MANIFEST)
    if manifest is None:
        return errors
    records = manifest.get("records")
    if manifest.get("schema_version") != 1 or not isinstance(records, dict):
        return errors + [f"{RECORD_MANIFEST}: schema_version hoặc records không hợp lệ"]

    current_files = {path.as_posix() for path in record_files()}
    manifest_files = set(records)
    for path in sorted(current_files - manifest_files):
        errors.append(f"{path}: hồ sơ chưa được đăng ký trong {RECORD_MANIFEST}")
    for path in sorted(manifest_files - current_files):
        errors.append(f"{path}: manifest tham chiếu hồ sơ không tồn tại")

    for name, expected_sha in sorted(records.items()):
        path = Path(name)
        if not RECORD_NAME.fullmatch(path.name) or path.parts[:2] != RECORD_ROOT.parts:
            errors.append(f"{RECORD_MANIFEST}: đường dẫn hồ sơ không hợp lệ: {name}")
            continue
        if not (ROOT / path).is_file():
            continue
        actual_sha = git_blob_sha(path)
        if actual_sha != expected_sha:
            errors.append(
                f"{name}: nội dung đã thay đổi; expected blob {expected_sha}, actual {actual_sha}"
            )

    errors.extend(validate_append_only(base, RECORD_MANIFEST, "records", manifest))
    return errors


def validate_release_scope(version: str) -> list[str]:
    if not re.fullmatch(r"\d+\.\d+\.\d+\.\d+", version):
        return [f"Phiên bản phát hành không hợp lệ: {version}"]
    target = tuple(int(part) for part in version.split("."))
    errors: list[str] = []
    release_records: list[Path] = []
    for path in record_files():
        match = RECORD_NAME.fullmatch(path.name)
        record_version = tuple(int(part) for part in match.group(1).split("."))
        if record_version > target:
            errors.append(
                f"{path}: hồ sơ phiên bản {match.group(1)} nằm sau bản phát hành {version}"
            )
        if path.parts[2] == "releases" and match.group(1) == version:
            release_records.append(path)
    if len(release_records) != 1:
        errors.append(
            f"Phát hành {version} phải có đúng một hồ sơ trong docs/records/releases; "
            f"tìm thấy {len(release_records)}"
        )
    for path in release_records:
        errors.extend(validate_record(path))
    return errors


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--base", help="Git ref dùng để xác định các file Markdown thay đổi")
    parser.add_argument("--release-version", help="Kiểm tra phạm vi hồ sơ của phiên bản phát hành")
    args = parser.parse_args()

    files = markdown_files()
    aliases, alias_errors = load_legacy_aliases()
    errors = alias_errors
    errors.extend(validate_names(files, aliases))
    errors.extend(validate_legacy_aliases(aliases))
    errors.extend(validate_append_only(args.base, LEGACY_PATHS_FILE, "aliases", {"aliases": aliases}))
    errors.extend(validate_links(files))
    errors.extend(validate_record_integrity(args.base))

    changed = changed_files(args.base)
    for path, status in sorted(changed.items()):
        if not path.parts[:2] == RECORD_ROOT.parts:
            continue
        if path.name in {"README.md", "RECORD_TEMPLATE.md"} or not (ROOT / path).is_file():
            continue
        content = (ROOT / path).read_text(encoding="utf-8")
        current_format = TIMESTAMP.search(content) and all(
            f"## {heading}" in content for heading in REQUIRED_HEADINGS
        )
        if status.startswith("A") or current_format:
            errors.extend(validate_record(path))
        if status.startswith("A"):
            errors.extend(validate_record_parent(path, changed))

    if args.release_version:
        errors.extend(validate_release_scope(args.release_version))

    if errors:
        print("Kiểm tra tài liệu phát hiện vấn đề:")
        for error in errors:
            print(f"- {error}")
        return 1
    print(
        f"Kiểm tra thành công: {len(files)} file Markdown, "
        f"{len(record_files())} hồ sơ bất biến, {len(aliases)} đường dẫn tương thích."
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
