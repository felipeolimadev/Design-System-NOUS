"""Exercise dispatcher control flow without an emulator."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).with_name("spatial-review-dispatch.sh").resolve()


class ReviewDispatchTest(unittest.TestCase):
    def run_scope(self, scope, fail=""):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            tools = root / "tools"
            tools.mkdir()
            for name in ("spatial-instrument-review.sh", "spatial-review.sh"):
                (tools / name).write_text(
                    'echo "' + name + '" >> calls\n'
                    'if [[ "$FAIL" == "' + name + '" ]]; then exit 7; fi\n')
            for name in ("spatial-review-video.py", "p0_motion_quality.py"):
                (tools / name).write_text(
                    'import os,sys\nfrom pathlib import Path\n'
                    'with Path("calls").open("a") as f: f.write("' + name + '\\n")\n'
                    'sys.exit(8 if os.environ.get("FAIL") == "' + name + '" else 0)\n')
            result = subprocess.run(["bash", str(SCRIPT), scope], cwd=root,
                                    env=dict(os.environ, FAIL=fail), capture_output=True,
                                    text=True, timeout=10)
            return result, (root / "calls").read_text().splitlines() if (root / "calls").exists() else []

    def test_instruments_only(self):
        result, calls = self.run_scope("instruments")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-instrument-review.sh"])

    def test_overlays_only(self):
        result, calls = self.run_scope("overlays")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-instrument-review.sh"])

    def test_focus_only(self):
        result, calls = self.run_scope("focus")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-instrument-review.sh"])

    def test_states_only(self):
        result, calls = self.run_scope("states")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-instrument-review.sh"])

    def test_full(self):
        result, calls = self.run_scope("full")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-review.sh", "spatial-review-video.py", "p0_motion_quality.py"])

    def test_invalid_scope(self):
        result, calls = self.run_scope("invalid")
        self.assertEqual(result.returncode, 2)
        self.assertEqual(calls, [])

    def test_focused_failure_propagates(self):
        result, calls = self.run_scope("instruments", "spatial-instrument-review.sh")
        self.assertEqual(result.returncode, 7)
        self.assertEqual(len(calls), 1)

    def test_full_failure_stops_followups(self):
        result, calls = self.run_scope("full", "spatial-review.sh")
        self.assertEqual(result.returncode, 7)
        self.assertEqual(calls, ["spatial-review.sh"])

    def test_video_failure_stops_quality(self):
        result, calls = self.run_scope("full", "spatial-review-video.py")
        self.assertEqual(result.returncode, 8)
        self.assertEqual(calls, ["spatial-review.sh", "spatial-review-video.py"])

    def test_optional_quality_failure(self):
        result, calls = self.run_scope("full", "p0_motion_quality.py")
        self.assertEqual(result.returncode, 0)
        self.assertIn("Optional matched motion quality", result.stdout)
        self.assertEqual(len(calls), 3)


if __name__ == "__main__":
    unittest.main()
