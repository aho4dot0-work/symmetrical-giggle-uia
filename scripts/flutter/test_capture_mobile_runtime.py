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


if __name__ == "__main__":
    unittest.main()
