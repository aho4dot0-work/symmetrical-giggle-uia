from __future__ import annotations

import unittest
from unittest.mock import call, patch
import xml.etree.ElementTree as ET

import capture_mobile_runtime


class LauncherAnrRecoveryTests(unittest.TestCase):
    def test_ignores_unrelated_dialogs(self) -> None:
        nodes = [
            ET.Element("node", text="Application isn't responding"),
            ET.Element("node", text="Wait", bounds="[100,200][300,260]"),
        ]

        with patch.object(capture_mobile_runtime, "adb") as adb:
            self.assertFalse(capture_mobile_runtime.dismiss_launcher_anr_dialog(nodes))

        adb.assert_not_called()

    def test_waits_for_launcher_and_restarts_flutter_activity(self) -> None:
        nodes = [
            ET.Element("node", text="Pixel Launcher isn't responding"),
            ET.Element("node", text="Close app", bounds="[100,200][300,260]"),
            ET.Element("node", text="Wait", bounds="[300,200][500,260]"),
        ]

        with (
            patch.object(capture_mobile_runtime, "adb") as adb,
            patch.object(capture_mobile_runtime.time, "sleep") as sleep,
        ):
            recovered = capture_mobile_runtime.dismiss_launcher_anr_dialog(nodes)

        self.assertTrue(recovered)
        self.assertEqual(
            adb.call_args_list,
            [
                call("shell", "input", "tap", "400", "230"),
                call("shell", "am", "force-stop", capture_mobile_runtime.PACKAGE),
                call(
                    "shell",
                    "am",
                    "start",
                    "-W",
                    "-n",
                    f"{capture_mobile_runtime.PACKAGE}/.MainActivity",
                ),
            ],
        )
        sleep.assert_called_once_with(2)

    def test_does_not_dismiss_launcher_dialog_without_wait_action(self) -> None:
        nodes = [
            ET.Element("node", text="Pixel Launcher isn't responding"),
            ET.Element("node", text="Close app", bounds="[100,200][300,260]"),
        ]

        with patch.object(capture_mobile_runtime, "adb") as adb:
            self.assertFalse(capture_mobile_runtime.dismiss_launcher_anr_dialog(nodes))

        adb.assert_not_called()





class AccessibilityTreeTests(unittest.TestCase):
    def test_accepts_visible_text_and_content_description_labels(self) -> None:
        nodes = [
            ET.Element("node", text="Tìm hội thoại"),
            ET.Element("node", **{"content-desc": "2 tin nhắn chưa đọc"}),
            ET.Element("node", hint="Nhập tên hoặc nội dung"),
        ]

        with patch.object(
            capture_mobile_runtime,
            "screen_hierarchy",
            return_value=("<hierarchy />", nodes),
        ):
            capture_mobile_runtime.require_accessibility_labels(
                [
                    "Tìm hội thoại",
                    "2 tin nhắn chưa đọc",
                    "Nhập tên hoặc nội dung",
                ]
            )

    def test_reports_missing_accessibility_labels(self) -> None:
        nodes = [ET.Element("node", text="Tin nhắn")]

        with patch.object(
            capture_mobile_runtime,
            "screen_hierarchy",
            return_value=("<hierarchy />", nodes),
        ):
            with self.assertRaisesRegex(
                RuntimeError,
                "Accessibility labels are missing.*Gửi tin nhắn",
            ):
                capture_mobile_runtime.require_accessibility_labels(
                    ["Gửi tin nhắn"]
                )


class EditableFieldTests(unittest.TestCase):
    def test_accepts_enabled_focusable_native_edit_text(self) -> None:
        nodes = [
            ET.Element(
                "node",
                **{
                    "class": "android.widget.EditText",
                    "enabled": "true",
                    "focusable": "true",
                    "bounds": "[42,398][1038,524]",
                },
            )
        ]

        with patch.object(
            capture_mobile_runtime,
            "screen_hierarchy",
            return_value=("<hierarchy />", nodes),
        ):
            capture_mobile_runtime.require_editable_field()

    def test_rejects_missing_or_non_focusable_native_edit_text(self) -> None:
        nodes = [
            ET.Element(
                "node",
                **{
                    "class": "android.widget.EditText",
                    "enabled": "true",
                    "focusable": "false",
                    "bounds": "[42,398][1038,524]",
                },
            )
        ]

        with patch.object(
            capture_mobile_runtime,
            "screen_hierarchy",
            return_value=("<hierarchy />", nodes),
        ):
            with self.assertRaisesRegex(RuntimeError, "enabled, focusable text field"):
                capture_mobile_runtime.require_editable_field()

class ResponsiveViewportTests(unittest.TestCase):
    def test_configures_display_density_and_rotation(self) -> None:
        with (
            patch.object(capture_mobile_runtime, "adb") as adb,
            patch.object(capture_mobile_runtime.time, "sleep") as sleep,
        ):
            capture_mobile_runtime.configure_viewport(960, 1600, 160, 1)

        self.assertEqual(
            adb.call_args_list,
            [
                call("shell", "wm", "size", "960x1600"),
                call("shell", "wm", "density", "160"),
                call("shell", "settings", "put", "system", "accelerometer_rotation", "0"),
                call("shell", "settings", "put", "system", "user_rotation", "1"),
            ],
        )
        sleep.assert_called_once_with(3)

    def test_rejects_invalid_viewport_before_running_adb(self) -> None:
        with patch.object(capture_mobile_runtime, "adb") as adb:
            with self.assertRaises(ValueError):
                capture_mobile_runtime.configure_viewport(0, 1600, 160, 1)

        adb.assert_not_called()

    def test_resets_display_overrides_after_runtime_capture(self) -> None:
        with (
            patch.object(capture_mobile_runtime, "adb") as adb,
            patch.object(capture_mobile_runtime.time, "sleep") as sleep,
        ):
            capture_mobile_runtime.reset_viewport()

        self.assertEqual(
            adb.call_args_list,
            [
                call("shell", "wm", "size", "reset"),
                call("shell", "wm", "density", "reset"),
                call("shell", "settings", "put", "system", "user_rotation", "0"),
                call("shell", "settings", "put", "system", "accelerometer_rotation", "1"),
            ],
        )
        sleep.assert_called_once_with(2)


if __name__ == "__main__":
    unittest.main()
