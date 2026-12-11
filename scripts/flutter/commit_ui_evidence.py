from __future__ import annotations

import datetime
import glob
import json
import os
import re
import shutil
import subprocess
from pathlib import Path
from zoneinfo import ZoneInfo

ROOT = Path(__file__).resolve().parents[2]
CHECKLISTS = ROOT / "docs" / "records" / "checklists"
EVIDENCE = CHECKLISTS / "evidence" / "flutter"
BUILD_EVIDENCE = ROOT / "flutter" / "build" / "evidence"
MANIFEST = ROOT / ".github" / "documentation" / "record-integrity.json"
README = CHECKLISTS / "README.md"


def git_output(*arguments: str) -> str:
    return subprocess.check_output(
        ["git", *arguments],
        cwd=ROOT,
        text=True,
    ).strip()


def copy_screenshot(source: Path, target: Path) -> None:
    if not source.is_file():
        raise FileNotFoundError(f"Runtime screenshot is missing: {source}")
    if source.read_bytes()[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError(f"Runtime screenshot is not a valid PNG: {source}")
    if target.exists():
        if source.read_bytes() != target.read_bytes():
            raise ValueError(f"Evidence already exists with different bytes: {target}")
        return
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(source, target)


def next_version() -> str:
    existing = glob.glob(
        str(CHECKLISTS / "*_flutter-initial-ui-acceptance.md")
    )
    revisions = []
    for path in existing:
        match = re.match(
            r"1\.0\.0\.(\d+)_",
            Path(path).name,
        )
        if match:
            revisions.append(int(match.group(1)))
    return f"1.0.0.{max(revisions, default=-1) + 1}"


def main() -> None:
    metadata = ROOT / "flutter" / "build" / "runtime-metadata"
    source_sha = (metadata / "source-sha.txt").read_text(encoding="utf-8").strip()
    base_sha = (metadata / "base-sha.txt").read_text(encoding="utf-8").strip()
    if not all(re.fullmatch(r"[0-9a-f]{40}", sha) for sha in (source_sha, base_sha)):
        raise ValueError("Runtime evidence metadata must contain full Git commit SHAs.")
    if git_output("rev-parse", "HEAD") != source_sha:
        raise ValueError("Evidence must be recorded from the exact source revision.")
    now = datetime.datetime.now(ZoneInfo("Asia/Ho_Chi_Minh"))
    date_stamp = now.strftime("%d%m%Y")
    timestamp = now.strftime("%H:%M:%S %d:%m:%Y")
    version = next_version()
    filename = f"{version}_{date_stamp}_flutter-initial-ui-acceptance.md"
    record_path = CHECKLISTS / filename
    relative_record_path = record_path.relative_to(ROOT).as_posix()

    destinations = {
        ("messaging", "inbox", "mobile.png"): BUILD_EVIDENCE / "mobile" / "messaging-inbox.png",
        ("messaging", "inbox", "desktop.png"): BUILD_EVIDENCE / "desktop" / "messaging-inbox.png",
        ("messaging", "inbox", "landscape.png"): BUILD_EVIDENCE / "mobile" / "landscape" / "messaging-inbox.png",
        ("messaging", "inbox", "tablet.png"): BUILD_EVIDENCE / "mobile" / "tablet" / "messaging-inbox.png",
        ("messaging", "inbox", "narrow-window.png"): BUILD_EVIDENCE / "mobile" / "narrow-window" / "messaging-inbox.png",
        ("messaging", "conversation", "mobile.png"): BUILD_EVIDENCE / "mobile" / "messaging-conversation.png",
        ("messaging", "conversation", "narrow-window.png"): BUILD_EVIDENCE / "mobile" / "narrow-window" / "messaging-conversation.png",
        ("workspace", "overview", "mobile.png"): BUILD_EVIDENCE / "mobile" / "workspace-list.png",
        ("workspace", "overview", "desktop.png"): BUILD_EVIDENCE / "desktop" / "workspace-overview.png",
        ("workspace", "overview", "landscape.png"): BUILD_EVIDENCE / "mobile" / "landscape" / "workspace-overview.png",
        ("workspace", "overview", "tablet.png"): BUILD_EVIDENCE / "mobile" / "tablet" / "workspace-overview.png",
        ("workspace", "overview", "narrow-window.png"): BUILD_EVIDENCE / "mobile" / "narrow-window" / "workspace-overview.png",
        ("workspace", "detail", "mobile.png"): BUILD_EVIDENCE / "mobile" / "workspace-detail.png",
        ("workspace", "detail", "narrow-window.png"): BUILD_EVIDENCE / "mobile" / "narrow-window" / "workspace-detail.png",
        ("people", "directory", "mobile.png"): BUILD_EVIDENCE / "mobile" / "people-directory.png",
        ("people", "directory", "desktop.png"): BUILD_EVIDENCE / "desktop" / "people-directory.png",
        ("people", "directory", "landscape.png"): BUILD_EVIDENCE / "mobile" / "landscape" / "people-directory.png",
        ("people", "directory", "tablet.png"): BUILD_EVIDENCE / "mobile" / "tablet" / "people-directory.png",
        ("people", "directory", "narrow-window.png"): BUILD_EVIDENCE / "mobile" / "narrow-window" / "people-directory.png",
        ("people", "profile", "mobile.png"): BUILD_EVIDENCE / "mobile" / "people-profile.png",
        ("people", "profile", "desktop.png"): BUILD_EVIDENCE / "desktop" / "people-profile.png",
    }

    for (feature, screen, name), source in destinations.items():
        target = EVIDENCE / feature / screen / source_sha / name
        copy_screenshot(source, target)

    mobile_environment = (
        BUILD_EVIDENCE / "mobile-environment.txt"
    ).read_text(encoding="utf-8").strip().splitlines()
    desktop_environment = (
        BUILD_EVIDENCE / "desktop-environment.txt"
    ).read_text(encoding="utf-8").strip().splitlines()
    landscape_environment = (
        BUILD_EVIDENCE / "landscape-environment.txt"
    ).read_text(encoding="utf-8").strip().splitlines()
    tablet_environment = (
        BUILD_EVIDENCE / "tablet-environment.txt"
    ).read_text(encoding="utf-8").strip().splitlines()
    narrow_window_environment = (
        BUILD_EVIDENCE / "narrow-window-environment.txt"
    ).read_text(encoding="utf-8").strip().splitlines()
    mobile_details = "; ".join(mobile_environment)
    desktop_details = "; ".join(desktop_environment)
    landscape_details = "; ".join(landscape_environment)
    tablet_details = "; ".join(tablet_environment)
    narrow_window_details = "; ".join(narrow_window_environment)
    workflow_run = os.environ.get("GITHUB_RUN_ID", "unknown")

    record = f"""# Nghiệm thu giao diện Flutter — đợt đầu

**Phiên bản:** {version}
**Thời điểm cập nhật:** {timestamp} (UTC+07:00)
**Loại hồ sơ:** checklist
**Trạng thái:** blocked

## Mục tiêu cập nhật

Ghi nhận bộ ảnh runtime phục vụ nghiệm thu giao diện Flutter độc lập trên mobile và desktop, bao gồm Messaging, Workspace và People. Bộ ảnh được gắn với revision đã kiểm tra. Kết luận thị giác cần được ghi nhận sau khi người rà soát xem ảnh và kiểm tra các tiêu chí còn thiếu.

## Nguyên nhân và lý do

Giao diện Flutter được xây dựng với hệ thống điều hướng, phân cấp nội dung và responsive layout độc lập với Android Native. Mỗi thay đổi giao diện cần có bằng chứng runtime trên hai target trước khi được xác nhận hoàn tất.

## Mô tả nội dung

### Thông tin phạm vi

- **Feature:** Flutter application shell, Messaging, Workspace, People.
- **Màn hình:** Inbox, conversation, Workspace overview/list/detail, People directory và People profile.
- **Pull Request:** [#29](https://github.com/rango-udi/symmetrical-giggle/pull/29).
- **Commit SHA được nghiệm thu:** {source_sha}.
- **Base branch revision:** {base_sha}.
- **Thời điểm chụp:** {timestamp} (UTC+07:00).
- **Trạng thái giao diện:** populated và interaction.

### Môi trường mobile

- **Target:** Android Emulator.
- **Hệ điều hành và phiên bản:** Android API 35.
- **Thiết bị hoặc emulator:** Pixel 6 profile.
- **Kích thước viewport và DPI:** {mobile_details}.
- **Build variant:** Flutter Android debug APK.

### Môi trường desktop

- **Target:** Flutter Web.
- **Trình duyệt:** {desktop_details}.
- **Hệ điều hành:** GitHub Actions Ubuntu runner.
- **Kích thước cửa sổ / viewport:** 1440x960.
- **DPI / device pixel ratio:** 1.
- **Build variant:** Flutter Web release.

### Responsive runtime bổ sung

- **Landscape phone:** {landscape_details}.
- **Tablet-sized viewport:** {tablet_details}. Đây là kích thước hiển thị mô phỏng trên Pixel 6 Emulator, không phải thiết bị tablet vật lý.
- **Narrow-window viewport:** {narrow_window_details}. Cấu hình này kiểm tra bố cục compact ở chiều rộng khoảng 480 logical pixels; không được xem là phiên chạy Android multi-window/split-screen.

### Danh sách kiểm tra

- [x] Ứng dụng chạy thực tế trên Android Emulator.
- [x] Ứng dụng chạy thực tế trên Flutter Web desktop.
- [x] Ảnh mobile và desktop được chụp từ runtime của cùng commit SHA.
- [ ] Người rà soát đã xác nhận ảnh hiển thị đầy đủ vùng giao diện thuộc phạm vi.
- [ ] Người rà soát đã kiểm tra responsive layout, safe area, scroll, overflow và khả năng đọc trên hai target.
- [x] Đã kiểm tra điều hướng, mở hội thoại và chuyển vùng nghiệp vụ.
- [ ] Người rà soát đã đối chiếu các nguyên tắc thiết kế giao diện Flutter.
- [ ] Người rà soát đã kiểm tra ảnh không chứa thông tin xác thực hoặc dữ liệu cá nhân.
- [x] Flutter analyze, widget tests, Web build và Android APK build đạt.
- [x] Đã chụp runtime landscape phone, tablet-sized viewport và narrow-window viewport trên Android Emulator.
- [ ] Android multi-window/split-screen thực tế và thiết bị tablet vật lý đã được nghiệm thu.
- [ ] TalkBack trên thiết bị và điều hướng focus bằng bàn phím trên mọi feature đã được kiểm tra trực tiếp.
- [ ] Toàn bộ workflow và hồ sơ đã được kiểm tra trên revision được đề nghị hợp nhất.
- [ ] Documentation CI xác nhận hồ sơ và manifest sau khi commit.

## Phạm vi thực hiện

Repository rango-udi/symmetrical-giggle, thư mục flutter/, Flutter SDK 3.50.3, Android Emulator API 35 và Flutter Web trên Chrome. Revision {source_sha} là mã nguồn được build; revision {base_sha} ghi nhận nhánh đích của PR tại lần chạy. Hồ sơ này ghi nhận bằng chứng phục vụ đánh giá giao diện; không xác nhận tích hợp Backend.

## Chẩn đoán và đánh giá

Các màn hình sử dụng dữ liệu preview có nhãn nhận biết. UI state và thao tác trong phạm vi xem trước hoạt động trên client; REST, WebSocket, xác thực, upload và quyền Workspace chưa được tích hợp. Các nội dung này không được suy diễn thành nghiệp vụ Backend đã đồng bộ.

### Ảnh nghiệm thu

**Messaging — Inbox**
- Mobile: [mobile.png](evidence/flutter/messaging/inbox/{source_sha}/mobile.png)
- Desktop: [desktop.png](evidence/flutter/messaging/inbox/{source_sha}/desktop.png)

**Messaging — Conversation**
- Mobile: [mobile.png](evidence/flutter/messaging/conversation/{source_sha}/mobile.png)
- Desktop multi-pane: [desktop.png](evidence/flutter/messaging/inbox/{source_sha}/desktop.png)

**Workspace — Overview**
- Mobile: [mobile.png](evidence/flutter/workspace/overview/{source_sha}/mobile.png)
- Desktop: [desktop.png](evidence/flutter/workspace/overview/{source_sha}/desktop.png)

**Workspace — Detail**
- Mobile: [mobile.png](evidence/flutter/workspace/detail/{source_sha}/mobile.png)
- Desktop multi-pane: [desktop.png](evidence/flutter/workspace/overview/{source_sha}/desktop.png)

**People — Directory**
- Mobile: [mobile.png](evidence/flutter/people/directory/{source_sha}/mobile.png)
- Desktop: [desktop.png](evidence/flutter/people/directory/{source_sha}/desktop.png)
- Landscape phone: [landscape.png](evidence/flutter/people/directory/{source_sha}/landscape.png)
- Tablet-sized viewport: [tablet.png](evidence/flutter/people/directory/{source_sha}/tablet.png)
- Narrow window: [narrow-window.png](evidence/flutter/people/directory/{source_sha}/narrow-window.png)

**Responsive variants**
- Messaging inbox: [landscape](evidence/flutter/messaging/inbox/{source_sha}/landscape.png) · [tablet](evidence/flutter/messaging/inbox/{source_sha}/tablet.png) · [narrow window](evidence/flutter/messaging/inbox/{source_sha}/narrow-window.png).
- Messaging conversation in narrow window: [narrow-window.png](evidence/flutter/messaging/conversation/{source_sha}/narrow-window.png).
- Workspace overview: [landscape](evidence/flutter/workspace/overview/{source_sha}/landscape.png) · [tablet](evidence/flutter/workspace/overview/{source_sha}/tablet.png) · [narrow window](evidence/flutter/workspace/overview/{source_sha}/narrow-window.png).
- Workspace detail in narrow window: [narrow-window.png](evidence/flutter/workspace/detail/{source_sha}/narrow-window.png).

**People — Profile**
- Mobile: [mobile.png](evidence/flutter/people/profile/{source_sha}/mobile.png)
- Desktop: [desktop.png](evidence/flutter/people/profile/{source_sha}/desktop.png)

## Kết quả

- **Trạng thái:** blocked; cần rà soát trực quan và xác minh revision trước khi kết luận nghiệm thu.
- **Kiểm thử đã chạy:** Dart format, Flutter analyze --fatal-infos, Flutter test, Flutter Web release build và Android debug APK build.
- **Workflow run:** [GitHub Actions run #{workflow_run}](https://github.com/rango-udi/symmetrical-giggle/actions/runs/{workflow_run}).
- **Giới hạn:** chưa nghiệm thu tích hợp Backend hoặc các trạng thái loading, empty và error từ API thực.

## Bằng chứng kiểm chứng

- Source revision: {source_sha}.
- Base revision: {base_sha}.
- Pull Request: [#29](https://github.com/rango-udi/symmetrical-giggle/pull/29).
- Ảnh runtime được lưu tại docs/records/checklists/evidence/flutter/.
- Môi trường chụp được ghi trong metadata của hồ sơ và artifact flutter-runtime-evidence.

## Vấn đề còn tồn tại và bước tiếp theo

Rà soát trực quan ảnh, kiểm tra các tiêu chí còn thiếu và ghi kết luận bằng hồ sơ mới. Tích hợp REST, WebSocket, authentication, upload, membership permission, task, poll, reminder và mention theo hợp đồng Backend. Khi có thay đổi giao diện tiếp theo, tạo hồ sơ nghiệm thu mới và bộ ảnh gắn với commit SHA mới.

## Tài liệu nền tảng liên quan

- [Thiết kế kỹ thuật ứng dụng Flutter](../../flutter/FLUTTER_DESIGN.md).
- [Nguyên tắc thiết kế giao diện Flutter](../../flutter/FLUTTER_INTERFACE_DESIGN_PRINCIPLES.md).
- [Nguyên tắc chất lượng mã nguồn Flutter](../../flutter/FLUTTER_CODE_QUALITY.md).
- [Mẫu nghiệm thu giao diện Flutter](../../flutter/FLUTTER_UI_ACCEPTANCE_TEMPLATE.md).
"""
    record_path.write_text(record, encoding="utf-8")

    readme = README.read_text(encoding="utf-8")
    readme += (
        f"\n- [{filename}]({filename}) — bằng chứng runtime Flutter "
        "mobile và desktop.\n"
    )
    README.write_text(readme, encoding="utf-8")

    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    blob_sha = git_output("hash-object", relative_record_path)
    manifest["records"][relative_record_path] = blob_sha
    MANIFEST.write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )

    print(f"Recorded {relative_record_path}")
    print(f"Source revision: {source_sha}")


if __name__ == "__main__":
    main()
