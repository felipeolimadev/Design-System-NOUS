"""Exercise the actual CI helper with a fake adb, never a simulated GPU result."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).with_name("spatial-shader-validation.sh").resolve()
FAKE_ADB = r'''#!/usr/bin/env bash
if [[ "$*" == "shell getprop ro.build.version.sdk" ]]; then
  printf '%s\r\n' "$FAKE_SDK"
  exit "$FAKE_SDK_EXIT"
fi
printf '%s\n' "$*" > "$FAKE_CALL"
printf '%s\n' "$FAKE_RESULT"
exit "$FAKE_EXIT"
'''


class ShaderValidationTest(unittest.TestCase):
    def exercise(self, sdk="35", result="OK (2 tests)", exit_code=0, sdk_exit=0):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            adb = root / "adb"
            adb.write_text(FAKE_ADB)
            adb.chmod(0o755)
            report = root / "captures" / "shader.txt"
            call = root / "call.txt"
            env = dict(os.environ, PATH=f"{root}:{os.environ['PATH']}",
                       FAKE_SDK=sdk, FAKE_RESULT=result, FAKE_EXIT=str(exit_code),
                       FAKE_SDK_EXIT=str(sdk_exit), FAKE_CALL=str(call))
            run = subprocess.run(["bash", str(SCRIPT), "sample.test/Runner", str(report)],
                                 env=env, capture_output=True, text=True, timeout=10)
            return run.returncode, report.read_text(), call.read_text() if call.exists() else ""

    def test_supported_api(self):
        code, report, call = self.exercise()
        self.assertEqual(code, 0)
        self.assertIn("API 35: compiler", report)
        self.assertIn("ProceduralMaterialShaderTest sample.test/Runner", call)

    def test_older_api_runs_fallback(self):
        code, report, call = self.exercise(sdk="29")
        self.assertEqual(code, 0)
        self.assertIn("unsupported-api-fallback", report)
        self.assertIn("ProceduralMaterialShaderTest", call)

    def test_missing_success_is_failure(self):
        self.assertNotEqual(self.exercise(result="OK (0 tests)")[0], 0)

    def test_failure_transcript(self):
        code, report, _ = self.exercise(result="FAILURES!!!\nTests run: 2, Failures: 1")
        self.assertNotEqual(code, 0)
        self.assertIn("Failures: 1", report)

    def test_adb_failure_even_with_success_text(self):
        self.assertNotEqual(self.exercise(exit_code=1)[0], 0)

    def test_invalid_sdk(self):
        code, report, call = self.exercise(sdk="unknown")
        self.assertNotEqual(code, 0)
        self.assertIn("invalid device SDK", report)
        self.assertEqual(call, "")

    def test_sdk_query_failure(self):
        code, report, call = self.exercise(sdk_exit=1)
        self.assertNotEqual(code, 0)
        self.assertIn("unable to query device SDK", report)
        self.assertEqual(call, "")

    def test_conflicting_success_and_failure(self):
        self.assertNotEqual(self.exercise(result="OK (2 tests)\nINSTRUMENTATION_FAILED")[0], 0)


if __name__ == "__main__":
    unittest.main()
