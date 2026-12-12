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
            for name in ("spatial-instrument-review.sh", "spatial-review.sh", "spatial-motion-setup.sh"):
                (tools / name).write_text(
                    'echo "' + name + '" >> calls\n'
                    'if [[ "$FAIL" == "' + name + '" ]]; then exit 7; fi\n')
            for name in ("spatial-review-video.py", "p0_motion_quality.py", "p0_decoded_motion.py"):
                extra = ""
                if name == "p0_motion_quality.py":
                    extra = (
                        'Path("captures/quality").mkdir(parents=True, exist_ok=True)\n'
                        'Path("captures/quality/host.webm").write_bytes(b"video")\n'
                    )
                (tools / name).write_text(
                    "import os,sys\nfrom pathlib import Path\n" + extra +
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

    def test_accessibility_only(self):
        result, calls = self.run_scope("accessibility")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-instrument-review.sh"])

    def test_focus_only(self):
        result, calls = self.run_scope("focus")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-instrument-review.sh"])

    def test_contact_only(self):
        result, calls = self.run_scope("contact")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-instrument-review.sh"])

    def test_states_only(self):
        result, calls = self.run_scope("states")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-instrument-review.sh"])

    def test_full(self):
        result, calls = self.run_scope("full")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-review.sh", "spatial-review-video.py", "p0_motion_quality.py", "p0_decoded_motion.py"])

    def test_capture_only(self):
        result, calls = self.run_scope("full-captures")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-review.sh"])

    def test_motion_fresh_setup(self):
        result, calls = self.run_scope("motion")
        self.assertEqual(result.returncode, 0)
        self.assertEqual(calls, ["spatial-motion-setup.sh", "spatial-review-video.py",
                                 "p0_motion_quality.py", "p0_decoded_motion.py"])

    def test_motion_setup_failure_stops_recording(self):
        result, calls = self.run_scope("motion", "spatial-motion-setup.sh")
        self.assertEqual(result.returncode, 7)
        self.assertEqual(calls, ["spatial-motion-setup.sh"])

    def test_motion_anr_remains_fatal(self):
        result, calls = self.run_scope("motion", "spatial-review-video.py")
        self.assertEqual(result.returncode, 8)
        self.assertEqual(calls, ["spatial-motion-setup.sh", "spatial-review-video.py"])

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

    def test_optional_decoded_motion_failure(self):
        result, calls = self.run_scope("full", "p0_decoded_motion.py")
        self.assertEqual(result.returncode, 0)
        self.assertIn("Optional decoded-motion analysis failed", result.stdout)
        self.assertEqual(calls, ["spatial-review.sh", "spatial-review-video.py", "p0_motion_quality.py", "p0_decoded_motion.py"])

    def test_optional_quality_failure(self):
        result, calls = self.run_scope("full", "p0_motion_quality.py")
        self.assertEqual(result.returncode, 0)
        self.assertIn("Optional matched motion quality", result.stdout)
        self.assertEqual(calls, ["spatial-review.sh", "spatial-review-video.py", "p0_motion_quality.py", "p0_decoded_motion.py"])


if __name__ == "__main__":
    unittest.main()
