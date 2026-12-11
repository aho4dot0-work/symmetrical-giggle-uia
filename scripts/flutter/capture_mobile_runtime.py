from __future__ import annotations

import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUTPUT = ROOT / "flutter" / "build" / "evidence" / "mobile"


def run(command: list[str], *, capture_output: bool = False) -> str:
    result = subprocess.run(
        command,
        check=True,
        text=True,
        capture_output=capture_output,
    )
    return result.stdout if capture_output else ""


def device_dimensions() -> tuple[int, int]:
    output = run(["adb", "shell", "wm", "size"], capture_output=True)
    match = re.search(r"(\d+)x(\d+)", output)
    if match is None:
        raise RuntimeError(f"Unable to read emulator dimensions: {output}")
    return int(match.group(1)), int(match.group(2))


def find_and_tap(
    label: str,
    fallback: tuple[int, int],
    *,
    bottom_navigation: bool = False,
    screen_height: int,
) -> None:
    matches: list[tuple[int, int]] = []
    try:
        subprocess.run(
            ["adb", "shell", "uiautomator", "dump", "/sdcard/window.xml"],
            check=False,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )
        xml = run(
            ["adb", "exec-out", "cat", "/sdcard/window.xml"],
            capture_output=True,
        )
        root = ET.fromstring(xml)

        for node in root.iter("node"):
            if node.attrib.get("text") != label:
                continue

            bounds = re.search(
                r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",
                node.attrib.get("bounds", ""),
            )
            if bounds is None:
                continue

            left, top, right, bottom = map(int, bounds.groups())
            center = ((left + right) // 2, (top + bottom) // 2)
            if not bottom_navigation or center[1] > screen_height * 0.72:
                matches.append(center)
    except (OSError, subprocess.CalledProcessError, ET.ParseError):
        matches = []

    x, y = matches[-1] if matches else fallback
    run(["adb", "shell", "input", "tap", str(x), str(y)])
    time.sleep(3)


def capture(name: str) -> None:
    with (OUTPUT / name).open("wb") as image:
        subprocess.run(
            ["adb", "exec-out", "screencap", "-p"],
            check=True,
            stdout=image,
        )


def main() -> None:
    OUTPUT.mkdir(parents=True, exist_ok=True)
    package_output = run(
        ["adb", "shell", "pm", "list", "packages"],
        capture_output=True,
    )
    package = next(
        (
            line.removeprefix("package:")
            for line in package_output.splitlines()
            if line.endswith("symmetrical_giggle")
        ),
        None,
    )
    if package is None:
        raise RuntimeError("Flutter Android package was not found on the emulator.")

    run(["adb", "install", "flutter/build/app/outputs/flutter-apk/app-debug.apk"])
    run(["adb", "shell", "monkey", "-p", package, "1"])
    time.sleep(12)

    width, height = device_dimensions()
    metadata = [
        run(["adb", "shell", "wm", "size"], capture_output=True).strip(),
        run(["adb", "shell", "wm", "density"], capture_output=True).strip(),
        run(["adb", "shell", "getprop", "ro.product.model"], capture_output=True).strip(),
        run(["adb", "shell", "getprop", "ro.build.version.release"], capture_output=True).strip(),
        run(["adb", "shell", "getprop", "ro.build.version.sdk"], capture_output=True).strip(),
    ]
    (OUTPUT.parent / "mobile-environment.txt").write_text(
        "\n".join(metadata) + "\n",
        encoding="utf-8",
    )

    capture("messaging-inbox.png")
    find_and_tap(
        "Mai Anh",
        (width // 2, int(height * 0.28)),
        screen_height=height,
    )
    capture("messaging-conversation.png")

    run(["adb", "shell", "input", "keyevent", "4"])
    time.sleep(2)
    find_and_tap(
        "Workspace",
        (width // 2, height - 190),
        bottom_navigation=True,
        screen_height=height,
    )
    capture("workspace-list.png")

    find_and_tap(
        "Sản phẩm",
        (width // 2, int(height * 0.32)),
        screen_height=height,
    )
    capture("workspace-detail.png")

    run(["adb", "shell", "input", "keyevent", "4"])
    time.sleep(2)
    find_and_tap(
        "Mọi người",
        (width * 5 // 6, height - 110),
        bottom_navigation=True,
        screen_height=height,
    )
    capture("people-directory.png")


if __name__ == "__main__":
    main()
