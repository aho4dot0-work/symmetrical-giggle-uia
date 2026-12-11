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
    return [
        node
        for node in nodes
        if any(label in node.get(attribute, "") for attribute in ("text", "content-desc"))
    ]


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
            r"\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]",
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


def capture(name: str, expected_label: str) -> None:
    wait_for_nodes(expected_label)
    foreground = adb("shell", "dumpsys", "activity", "activities")
    if not any(PACKAGE in line for line in foreground.splitlines()
               if "mResumedActivity" in line or "topResumedActivity" in line):
        raise RuntimeError("Flutter activity is not in the foreground")
    image = subprocess.check_output(["adb", "exec-out", "screencap", "-p"])
    if not image.startswith(b"\x89PNG\r\n\x1a\n"):
        raise ValueError(f"Invalid screenshot: {name}")
    (OUTPUT / name).write_bytes(image)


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

    capture("messaging-inbox.png", "Tin nhắn")
    tap_label("Mai Anh")
    capture("messaging-conversation.png", "Mình đã rà lại luồng tạo Workspace")

    adb("shell", "input", "keyevent", "4")
    wait_for_nodes("Tin nhắn")
    tap_label("Workspace", bottom_navigation=True)
    capture("workspace-list.png", "Không gian cộng tác của bạn")
    tap_label("Sản phẩm")
    capture("workspace-detail.png", "Công việc gần đây")

    adb("shell", "input", "keyevent", "4")
    wait_for_nodes("Không gian cộng tác của bạn")
    tap_label("Mọi người", bottom_navigation=True)
    capture("people-directory.png", "Những người bạn có thể kết nối")


if __name__ == "__main__":
    main()
