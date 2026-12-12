"""Exercise the shell contract runner with isolated command doubles, not Android."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).with_name("run-device-contracts.sh").resolve()


class DeviceContractSessionTest(unittest.TestCase):
    def test_preserves_both_gates_and_evidence(self):
        for gradle, verify, expected in ((0, 0, 0), (0, 3, 3), (4, 0, 4), (4, 3, 4)):
            with self.subTest(gradle=gradle, verify=verify), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                bin_dir = root / "bin"
                bin_dir.mkdir()
                captures = root / "captures"
                captures.mkdir()
                (captures / "device-test-report.json").write_text("stale")
                report = root / "designsystem/build/outputs/androidTest-results/connected"
                report.mkdir(parents=True)
                (report / "stale.xml").write_text("stale")
                commands = {
                    "adb": 'echo "$*"; exit 0',
                    "gradle": f'test ! -e {report.relative_to(root)}/stale.xml || exit 99; exit {gradle}',
                    "python3": f'test ! -e captures/device-test-report.json || exit 98; exit {verify}',
                }
                for name, body in commands.items():
                    executable = bin_dir / name
                    executable.write_text("#!/bin/sh\n" + body + "\n")
                    executable.chmod(0o755)
                result = subprocess.run(
                    ["bash", str(SCRIPT)], cwd=root, capture_output=True, text=True,
                    env={**os.environ, "PATH": str(bin_dir) + os.pathsep + os.environ["PATH"]},
                    timeout=20,
                )
                self.assertEqual(result.returncode, expected, result.stderr)
                out = captures / "device-session"
                self.assertEqual((out / "contract-status.txt").read_text(), f"gradle={gradle}\nverify={verify}\n")
                self.assertEqual((out / "session-status.txt").read_text(), f"exit={expected}\n")
                for name in ("before.txt", "ready.txt", "after.txt", "logcat.txt"):
                    self.assertTrue((out / name).is_file(), name)


if __name__ == "__main__":
    unittest.main()
