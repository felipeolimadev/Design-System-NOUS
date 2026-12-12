#!/usr/bin/env bash
# Run the unchanged full Android contract suite and retain evidence on failures.
set -euo pipefail
out=captures/device-session
mkdir -p "$out"

snapshot() {
  local phase=$1
  {
    timeout 15s adb devices -l
    timeout 15s adb shell pidof system_server
    timeout 15s adb shell dumpsys power
    timeout 15s adb shell dumpsys window windows
    timeout 15s adb shell dumpsys input
  } > "$out/$phase.txt" 2>&1 || true
}

collect_after() {
  local rc=$?
  trap - EXIT
  snapshot after
  timeout 30s adb logcat -d -v threadtime -b main -b system -b crash -b events > "$out/logcat.txt" 2>&1 || true
  printf 'exit=%s\n' "$rc" > "$out/session-status.txt"
  exit "$rc"
}
trap collect_after EXIT
snapshot before
# Window focus is a prerequisite for real hardware-key injection. Wake the
# pristine test emulator and dismiss its keyguard, never replace keys by clicks.
timeout 15s adb shell input keyevent KEYCODE_WAKEUP
timeout 15s adb shell wm dismiss-keyguard
snapshot ready
# Clear only generated reports: the verifier must reject an incomplete run even
# when AGP returns success (as happened on R19/API29).
rm -rf designsystem/build/outputs/androidTest-results/connected
rm -f captures/device-test-report.json
gradle_rc=0
verify_rc=0
gradle :designsystem:connectedDebugAndroidTest --stacktrace || gradle_rc=$?
python3 tools/verify_device_test_report.py designsystem/build/outputs/androidTest-results/connected --out captures/device-test-report.json || verify_rc=$?
printf 'gradle=%s\nverify=%s\n' "$gradle_rc" "$verify_rc" > "$out/contract-status.txt"
if (( gradle_rc != 0 )); then exit "$gradle_rc"; fi
exit "$verify_rc"
