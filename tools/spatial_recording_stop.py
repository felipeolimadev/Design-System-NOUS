"""Owned recorder shutdown diagnostics; no claim of emulator motion approval."""
import subprocess
import time


def inspect_owned_pid(pid):
    """Read the process table, without sending another signal to a possibly reused PID."""
    if not pid or not pid.isdigit():
        return {"status": "unknown", "reason": "invalid PID"}
    try:
        result = subprocess.run(["adb", "shell", "ps", "-A"], capture_output=True,
                                text=True, timeout=5, check=False)
        lines = result.stdout.splitlines()
        if result.returncode != 0 or not lines:
            return {"status": "unknown", "returnCode": result.returncode,
                    "stderr": result.stderr}
        header = lines[0].split()
        pid_column = header.index("PID")
        for line in lines[1:]:
            fields = line.split()
            if len(fields) > pid_column and fields[pid_column] == pid:
                return {"status": "present", "row": line.strip()}
        return {"status": "absent"}
    except (OSError, ValueError, subprocess.SubprocessError) as exc:
        return {"status": "unknown", "error": str(exc)}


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
        # A successful signal does not prove the recorder exited. Distinguish
        # remote process liveness from a lingering local ADB transport.
        report["remoteAtTimeout"] = inspect_owned_pid(pid)
        proc.kill()  # Only our local adb subprocess; no global device process kill.
        output, _ = proc.communicate()
        report["remoteAfterAdbKill"] = inspect_owned_pid(pid)
        error = error or "screenrecord did not stop cleanly"
    if proc.returncode != 0:
        error = error or "screenrecord adb exited unsuccessfully"
    report.update(adbReturnCodeAfterStop=proc.returncode, output=output or "",
                  elapsedSeconds=round(time.monotonic()-start, 3))
    return report, error
