from __future__ import annotations

import datetime
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUTPUT = ROOT / "flutter" / "build" / "evidence" / "mobile"
APK = ROOT / "flutter" / "build" / "app" / "outputs" / "flutter-apk" / "app-debug.apk"
PACKAGE = "com.app.chatapp.symmetrical_giggle"


def adb(*arguments: str) -> str:
    return subprocess.check_output(["adb", *arguments], text=True).strip()


def screen_hierarchy() -> tuple[str, list[ET.Element]]:
    adb("shell", "uiautomator", "dump", "/sdcard/flutter-window.xml")
    hierarchy = adb("exec-out", "cat", "/sdcard/flutter-window.xml")
    return hierarchy, list(ET.fromstring(hierarchy).iter("node"))


def matching_nodes(nodes: list[ET.Element], label: str) -> list[ET.Element]:
    expected = label.casefold()
    return [
        node
        for node in nodes
        if any(
            expected in node.get(attribute, "").casefold()
            for attribute in ("text", "content-desc", "hint")
        )
    ]


def require_editable_field() -> None:
    _, nodes = screen_hierarchy()
    editable_fields = [
        node
        for node in nodes
        if node.get("class") == "android.widget.EditText"
        and node.get("enabled") == "true"
        and node.get("focusable") == "true"
        and re.fullmatch(
            r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",
            node.get("bounds", ""),
        )
    ]
    if not editable_fields:
        raise RuntimeError(
            "The Android UI tree does not expose an enabled, focusable text field"
        )


def require_accessibility_labels(labels: list[str]) -> None:
    hierarchy, nodes = screen_hierarchy()
    missing = [label for label in labels if not matching_nodes(nodes, label)]
    if missing:
        OUTPUT.mkdir(parents=True, exist_ok=True)
        (OUTPUT / "accessibility-tree.xml").write_text(
            hierarchy,
            encoding="utf-8",
        )
        raise RuntimeError(
            "Accessibility labels are missing from the Android UI tree: "
            + ", ".join(missing)
        )


def dismiss_launcher_anr_dialog(nodes: list[ET.Element]) -> bool:
    launcher_is_unresponsive = any(
        "pixel launcher isn't responding" in node.get(attribute, "").lower()
        for node in nodes
        for attribute in ("text", "content-desc")
    )
    if not launcher_is_unresponsive:
        return False

    wait_buttons = [
        node
        for node in nodes
        if node.get("text", "").strip().lower() == "wait"
        or node.get("content-desc", "").strip().lower() == "wait"
    ]
    for node in wait_buttons:
        match = re.fullmatch(
            r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",
            node.get("bounds", ""),
        )
        if not match:
            continue
        left, top, right, bottom = map(int, match.groups())
        if right <= left or bottom <= top:
            continue

        x = (left + right) // 2
        y = (top + bottom) // 2
        adb("shell", "input", "tap", str(x), str(y))
        time.sleep(2)
        adb("shell", "am", "force-stop", PACKAGE)
        adb("shell", "am", "start", "-W", "-n", f"{PACKAGE}/.MainActivity")
        return True

    return False


def wait_for_nodes(label: str, timeout: float = 45) -> list[ET.Element]:
    deadline = time.monotonic() + timeout
    last_hierarchy = ""
    last_nodes: list[ET.Element] = []
    anr_recoveries = 0
    while time.monotonic() < deadline:
        try:
            last_hierarchy, last_nodes = screen_hierarchy()
            if anr_recoveries < 2 and dismiss_launcher_anr_dialog(last_nodes):
                anr_recoveries += 1
                continue
            matches = matching_nodes(last_nodes, label)
            if matches:
                return matches
        except (ET.ParseError, subprocess.CalledProcessError):
            pass
        time.sleep(1)

    OUTPUT.mkdir(parents=True, exist_ok=True)
    if last_hierarchy:
        (OUTPUT / "uiautomator-window.xml").write_text(
            last_hierarchy, encoding="utf-8"
        )
    screenshot = subprocess.check_output(["adb", "exec-out", "screencap", "-p"])
    if screenshot.startswith(b"\x89PNG\r\n\x1a\n"):
        (OUTPUT / "diagnostic-screen.png").write_bytes(screenshot)
    available_labels = sorted({
        value
        for node in last_nodes
        for value in (node.get("text", ""), node.get("content-desc", ""))
        if value
    })
    label_summary = "; ".join(available_labels[:60]) or "No accessible labels were exposed"
    raise RuntimeError(
        f"Expected UI label was not found: {label}. "
        f"Available labels: {label_summary}. "
        "The UI hierarchy and diagnostic screenshot were saved to the runtime artifact."
    )


def tap_label(label: str, *, bottom_navigation: bool = False) -> None:
    candidates = []
    for node in wait_for_nodes(label):
        match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.get("bounds", ""))
        if match:
            left, top, right, bottom = map(int, match.groups())
            if right > left and bottom > top:
                candidates.append(((right - left) * (bottom - top), (left + right) // 2, (top + bottom) // 2))
    if not candidates:
        raise RuntimeError(f"No actionable bounds for {label}")
    if bottom_navigation:
        _, x, y = max(candidates, key=lambda item: item[2])
    else:
        _, x, y = min(candidates)
    adb("shell", "input", "tap", str(x), str(y))


def capture(
    name: str,
    expected_label: str,
    *,
    output_directory: Path = OUTPUT,
) -> None:
    wait_for_nodes(expected_label)
    foreground = adb("shell", "dumpsys", "activity", "activities")
    if not any(
        PACKAGE in line
        for line in foreground.splitlines()
        if "mResumedActivity" in line or "topResumedActivity" in line
    ):
        raise RuntimeError("Flutter activity is not in the foreground")
    image = subprocess.check_output(["adb", "exec-out", "screencap", "-p"])
    if not image.startswith(b"\x89PNG\r\n\x1a\n"):
        raise ValueError(f"Invalid screenshot: {name}")
    output_directory.mkdir(parents=True, exist_ok=True)
    (output_directory / name).write_bytes(image)


def configure_viewport(
    width: int,
    height: int,
    density: int,
    rotation: int,
) -> None:
    if width <= 0 or height <= 0 or density <= 0 or rotation not in range(4):
        raise ValueError("Viewport dimensions, density and rotation are invalid")

    adb("shell", "wm", "size", f"{width}x{height}")
    adb("shell", "wm", "density", str(density))
    adb("shell", "settings", "put", "system", "accelerometer_rotation", "0")
    adb("shell", "settings", "put", "system", "user_rotation", str(rotation))
    time.sleep(3)


def reset_viewport() -> None:
    adb("shell", "wm", "size", "reset")
    adb("shell", "wm", "density", "reset")
    adb("shell", "settings", "put", "system", "user_rotation", "0")
    adb("shell", "settings", "put", "system", "accelerometer_rotation", "1")
    time.sleep(2)


def restart_application() -> None:
    adb("shell", "am", "force-stop", PACKAGE)
    adb("shell", "am", "start", "-W", "-n", f"{PACKAGE}/.MainActivity")
    wait_for_nodes("Tin nhắn")


def write_viewport_metadata(
    name: str,
    rotation: int,
) -> None:
    metadata = [
        adb("shell", "wm", "size"),
        adb("shell", "wm", "density"),
        adb("shell", "getprop", "ro.product.model"),
        adb("shell", "getprop", "ro.build.version.release"),
        adb("shell", "getprop", "ro.build.version.sdk"),
        f"Display rotation: {rotation}",
        "Viewport is an Android Emulator display override, not a separate device.",
        datetime.datetime.now(datetime.timezone.utc).isoformat(),
    ]
    (OUTPUT.parent / f"{name}-environment.txt").write_text(
        "\n".join(metadata) + "\n",
        encoding="utf-8",
    )


def capture_responsive_variant(
    name: str,
    *,
    width: int,
    height: int,
    density: int,
    rotation: int,
    compact: bool,
) -> None:
    configure_viewport(width, height, density, rotation)
    write_viewport_metadata(name, rotation)
    restart_application()
    variant_output = OUTPUT / name

    capture("messaging-inbox.png", "Tin nhắn", output_directory=variant_output)
    require_accessibility_labels(["2 tin nhắn chưa đọc"])
    require_editable_field()
    if compact:
        tap_label("Mai Anh")
        capture(
            "messaging-conversation.png",
            "Mình đã rà lại luồng tạo Workspace",
            output_directory=variant_output,
        )
        require_accessibility_labels(["Gửi tin nhắn", "Quay lại danh sách"])
        require_editable_field()
        adb("shell", "input", "keyevent", "4")
        wait_for_nodes("Tin nhắn")
        tap_label("Workspace", bottom_navigation=True)
        capture(
            "workspace-overview.png",
            "Không gian cộng tác của bạn",
            output_directory=variant_output,
        )
        tap_label("Sản phẩm")
        capture(
            "workspace-detail.png",
            "Công việc gần đây",
            output_directory=variant_output,
        )
        require_accessibility_labels(["Tổng quan", "Công việc", "Thành viên"])
        adb("shell", "input", "keyevent", "4")
        wait_for_nodes("Không gian cộng tác của bạn")
        tap_label("Mọi người", bottom_navigation=True)
    else:
        tap_label("Workspace")
        capture(
            "workspace-overview.png",
            "Công việc gần đây",
            output_directory=variant_output,
        )
        tap_label("Mọi người")
    capture(
        "people-directory.png",
        "Những người bạn có thể kết nối",
        output_directory=variant_output,
    )
    require_editable_field()


def main() -> None:
    OUTPUT.mkdir(parents=True, exist_ok=True)
    adb("install", "-r", str(APK))
    adb("shell", "am", "start", "-W", "-n", f"{PACKAGE}/.MainActivity")
    metadata = [
        adb("shell", "wm", "size"),
        adb("shell", "wm", "density"),
        adb("shell", "getprop", "ro.product.model"),
        adb("shell", "getprop", "ro.build.version.release"),
        adb("shell", "getprop", "ro.build.version.sdk"),
        datetime.datetime.now(datetime.timezone.utc).isoformat(),
    ]
    (OUTPUT.parent / "mobile-environment.txt").write_text(
        "\n".join(metadata) + "\n", encoding="utf-8"
    )

    try:
        capture("messaging-inbox.png", "Tin nhắn")
        require_accessibility_labels(["2 tin nhắn chưa đọc"])
        require_editable_field()
        tap_label("Mai Anh")
        capture("messaging-conversation.png", "Mình đã rà lại luồng tạo Workspace")
        require_accessibility_labels(["Gửi tin nhắn", "Quay lại danh sách"])
        require_editable_field()

        adb("shell", "input", "keyevent", "4")
        wait_for_nodes("Tin nhắn")
        tap_label("Workspace", bottom_navigation=True)
        capture("workspace-list.png", "Không gian cộng tác của bạn")
        tap_label("Sản phẩm")
        capture("workspace-detail.png", "Công việc gần đây")
        require_accessibility_labels(["Tổng quan", "Công việc", "Thành viên"])

        adb("shell", "input", "keyevent", "4")
        wait_for_nodes("Không gian cộng tác của bạn")
        tap_label("Mọi người", bottom_navigation=True)
        capture("people-directory.png", "Những người bạn có thể kết nối")
        require_editable_field()
        tap_label("Mở hồ sơ của Mai Anh")
        capture("people-profile.png", "Quan hệ xã hội")
        require_accessibility_labels(["Chặn", "Tắt tiếng", "Đóng hồ sơ"])

        capture_responsive_variant(
            "landscape",
            width=1080,
            height=2400,
            density=420,
            rotation=1,
            compact=False,
        )
        capture_responsive_variant(
            "tablet",
            width=960,
            height=1600,
            density=160,
            rotation=1,
            compact=False,
        )
        capture_responsive_variant(
            "narrow-window",
            width=1080,
            height=2400,
            density=360,
            rotation=0,
            compact=True,
        )
    finally:
        reset_viewport()


if __name__ == "__main__":
    main()
