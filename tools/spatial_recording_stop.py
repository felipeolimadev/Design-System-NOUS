"""Owned recorder shutdown diagnostics; no claim of emulator motion approval."""
import subprocess
import time


def stop_owned_recorder(proc, pid):
    """Stop only the PID printed by the owned adb shell; retain failures and output."""
    start = time.monotonic()
    before = proc.poll()
    report = {"pid": pid, "adbReturnCodeBeforeSignal": before,
              "signal": None, "timedOut": False}
    error = None
    if pid and pid.isdigit() and before is None:
        try:
            signal = subprocess.run(["adb", "shell", "kill", "-2", pid],
                                    capture_output=True, text=True, timeout=30, check=False)
            report["signal"] = {"returnCode": signal.returncode,
                                "stdout": signal.stdout, "stderr": signal.stderr}
            if signal.returncode != 0:
                error = "screenrecord stop signal failed"
        except (OSError, subprocess.SubprocessError) as exc:
            report["signal"] = {"error": str(exc)}
            error = "screenrecord stop signal failed"
    try:
        output, _ = proc.communicate(timeout=15)
    except subprocess.TimeoutExpired:
        report["timedOut"] = True
        proc.kill()  # Only our local adb subprocess; no global device process kill.
        output, _ = proc.communicate()
        error = error or "screenrecord did not stop cleanly"
    report.update(adbReturnCodeAfterStop=proc.returncode, output=output or "",
                  elapsedSeconds=round(time.monotonic()-start, 3))
    return report, error
