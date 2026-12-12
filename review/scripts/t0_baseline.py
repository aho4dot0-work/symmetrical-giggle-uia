#!/usr/bin/env python3
"""T0 baseline script: generate scope-guard.txt (BEFORE manifest) and case-conflict evidence."""

import hashlib
import os
import subprocess
from collections import defaultdict
from datetime import datetime, timezone
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
REVIEW_DIR = REPO_ROOT / "review"
EVIDENCE_T0 = REVIEW_DIR / "evidence" / "T0"


def git_output(*args: str) -> str:
    return subprocess.check_output(
        ["git", *args], cwd=REPO_ROOT, text=True, encoding="utf-8"
    )


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def main() -> None:
    EVIDENCE_T0.mkdir(parents=True, exist_ok=True)

    head_sha = git_output("rev-parse", "HEAD").strip()
    branch = git_output("branch", "--show-current").strip()
    remotes = git_output("remote", "-v").strip()
    status_full = git_output("status").strip()
    status_porcelain_src = git_output(
        "status", "--porcelain", "backend", "android", "flutter"
    ).strip()

    (EVIDENCE_T0 / "git-remote.txt").write_text(remotes + "\n", encoding="utf-8")
    (EVIDENCE_T0 / "git-status.txt").write_text(status_full + "\n", encoding="utf-8")

    # 1. Case-sensitivity conflict scan across all git-tracked files
    all_files = [line for line in git_output("ls-files").splitlines() if line.strip()]
    by_lower: dict[str, list[str]] = defaultdict(list)
    for rel in all_files:
        by_lower[rel.lower()].append(rel)

    conflicts = {k: sorted(v) for k, v in sorted(by_lower.items()) if len(v) > 1}
    conflict_lines = [
        f"Total git-tracked files: {len(all_files)}",
        f"Case-insensitive collision groups: {len(conflicts)}",
        "",
    ]
    for lower_path, variants in conflicts.items():
        conflict_lines.append(f"- {lower_path}:")
        for v in variants:
            conflict_lines.append(f"    * {v}")
    (EVIDENCE_T0 / "case-conflicts.txt").write_text(
        "\n".join(conflict_lines) + "\n", encoding="utf-8"
    )

    # 2. Scope-guard BEFORE manifest for backend/, android/, flutter/
    target_dirs = ["backend", "android", "flutter"]
    guard_lines = [
        "# Scope Guard & Baseline Manifest",
        f"Generated-At-UTC: {datetime.now(timezone.utc).isoformat()}",
        f"Branch: {branch}",
        f"Baseline-Commit-SHA: {head_sha}",
        f"Source-Dirs-Git-Status-Porcelain: {'EMPTY' if not status_porcelain_src else status_porcelain_src}",
        "",
        "=== BEFORE ===",
    ]

    for d in target_dirs:
        files = sorted(
            line for line in git_output("ls-files", d).splitlines() if line.strip()
        )
        manifest_hasher = hashlib.sha256()
        file_entries: list[str] = []
        missing = 0
        for rel in files:
            p = REPO_ROOT / rel
            if p.is_file():
                digest = sha256_file(p)
            else:
                digest = "MISSING"
                missing += 1
            entry = f"{digest}  {rel}"
            file_entries.append(entry)
            manifest_hasher.update((entry + "\n").encode("utf-8"))

        guard_lines.append(
            f"[{d}/] tracked_files={len(files)} missing={missing} manifest_sha256={manifest_hasher.hexdigest()}"
        )
        guard_lines.extend(file_entries)
        guard_lines.append("")

    (REVIEW_DIR / "scope-guard.txt").write_text(
        "\n".join(guard_lines), encoding="utf-8"
    )

    print(f"Baseline SHA: {head_sha}")
    print(f"Branch: {branch}")
    print(f"Total tracked files: {len(all_files)}")
    print(f"Case-conflict groups: {len(conflicts)}")
    for d in target_dirs:
        files = [line for line in git_output("ls-files", d).splitlines() if line.strip()]
        print(f"  {d}/: {len(files)} tracked files")


if __name__ == "__main__":
    main()
