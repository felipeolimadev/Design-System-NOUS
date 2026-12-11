"""Mocked shutdown-contract tests; not device tests."""
import subprocess
import unittest
from unittest.mock import Mock, patch
from spatial_recording_stop import stop_owned_recorder


class RecorderStopTest(unittest.TestCase):
    def test_success_records_signal_and_output(self):
        proc = Mock(returncode=0)
        proc.poll.return_value = None
        proc.communicate.return_value = ("recorder output", None)
        with patch("spatial_recording_stop.subprocess.run", return_value=Mock(returncode=0, stdout="", stderr="")) as run:
            report, error = stop_owned_recorder(proc, "123")
        run.assert_called_once_with(["adb", "shell", "kill", "-2", "123"], capture_output=True, text=True, timeout=30, check=False)
        self.assertIsNone(error)
        self.assertEqual(report["output"], "recorder output")
        self.assertEqual(report["signal"]["returnCode"], 0)
        proc.kill.assert_not_called()

    def test_signal_failure_is_not_ignored(self):
        proc = Mock(returncode=1)
        proc.poll.return_value = None
        proc.communicate.return_value = ("", None)
        with patch("spatial_recording_stop.subprocess.run", return_value=Mock(returncode=1, stdout="", stderr="No such process")):
            report, error = stop_owned_recorder(proc, "123")
        self.assertEqual(error, "screenrecord stop signal failed")
        self.assertEqual(report["signal"]["stderr"], "No such process")

    def test_timeout_retains_output_and_fails(self):
        proc = Mock(returncode=-9)
        proc.poll.return_value = None
        proc.communicate.side_effect = [subprocess.TimeoutExpired("adb", 15), ("late output", None)]
        with patch("spatial_recording_stop.subprocess.run", return_value=Mock(returncode=0, stdout="", stderr="")):
            report, error = stop_owned_recorder(proc, "123")
        self.assertTrue(report["timedOut"])
        self.assertEqual(report["output"], "late output")
        self.assertEqual(error, "screenrecord did not stop cleanly")
        proc.kill.assert_called_once()

    def test_invalid_pid_never_signaled(self):
        proc = Mock(returncode=1)
        proc.poll.return_value = None
        proc.communicate.return_value = ("", None)
        with patch("spatial_recording_stop.subprocess.run") as run:
            report, _ = stop_owned_recorder(proc, "not-a-pid")
        run.assert_not_called()
        self.assertIsNone(report["signal"])

    def test_already_exited_never_signaled(self):
        proc = Mock(returncode=0)
        proc.poll.return_value = 0
        proc.communicate.return_value = ("", None)
        with patch("spatial_recording_stop.subprocess.run") as run:
            report, _ = stop_owned_recorder(proc, "123")
        run.assert_not_called()
        self.assertEqual(report["adbReturnCodeBeforeSignal"], 0)


if __name__ == "__main__":
    unittest.main()
