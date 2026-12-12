"""Mock the isolated mdpi harness; not Android rendering evidence."""
import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from subprocess import CompletedProcess
import library_divider_density_review as review


class DividerDensityTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.out = Path(self.tmp.name)
        self.state = {"size": None, "density": "420"}
        self.calls = []
        self.emulator = "1"

    def fake_adb(self, *args):
        self.calls.append(args)
        if args == ("shell", "getprop", "ro.kernel.qemu"):
            return self.emulator
        if args[:2] == ("shell", "wm"):
            key = args[2]
            if len(args) == 4:
                self.state[key] = None if args[3] == "reset" else args[3]
                return ""
            physical = "1080x2400" if key == "size" else "440"
            result = f"Physical {key}: {physical}"
            if self.state[key]:
                result += f"\nOverride {key}: {self.state[key]}"
            return result
        if args == ("shell", "settings", "get", "system", "font_scale"):
            return "1.0"
        return ""

    def execute(self, density=b"density=1.0\n", returncode=0, invalid_png=False):
        def fake_pull(args, **kwargs):
            if args[-1].endswith("density.txt"):
                return density
            return b"not-png" if invalid_png else b"\x89PNG\r\n\x1a\n"
        with patch.object(review, "adb", side_effect=self.fake_adb), \
             patch.object(review, "await_configuration", return_value="config: port-mdpi"), \
             patch.object(review.subprocess, "run", return_value=CompletedProcess([], returncode, b"OK (1 test)\n", b"")), \
             patch.object(review.subprocess, "check_output", side_effect=fake_pull):
            review.run("runner", self.out)

    def report(self):
        return json.loads((self.out / "report.json").read_text())

    def test_success_preserves_original_override_and_reset(self):
        self.execute()
        self.assertTrue(self.report()["passed"])
        self.assertEqual(self.state, {"size": None, "density": "420"})
        self.assertEqual(len(list(self.out.glob("*.png"))), 6)

    def test_wrong_density_fails_and_restores(self):
        with self.assertRaisesRegex(RuntimeError, "invalid mdpi evidence"):
            self.execute(density=b"density=2.625\n")
        self.assertFalse(self.report()["passed"])
        self.assertEqual(self.state["density"], "420")

    def test_bad_png_fails(self):
        with self.assertRaisesRegex(RuntimeError, "invalid mdpi evidence"):
            self.execute(invalid_png=True)
        self.assertFalse(self.report()["passed"])

    def test_instrumentation_failure_restores(self):
        with self.assertRaisesRegex(RuntimeError, "instrumentation failed"):
            self.execute(returncode=1)
        self.assertEqual(self.state, {"size": None, "density": "420"})

    def test_refuse_physical_device(self):
        self.emulator = "0"
        with self.assertRaisesRegex(RuntimeError, "Disposable emulator"):
            self.execute()
        self.assertEqual(self.calls, [("shell", "getprop", "ro.kernel.qemu")])


if __name__ == "__main__":
    unittest.main()
