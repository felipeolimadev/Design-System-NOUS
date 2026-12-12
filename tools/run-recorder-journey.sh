#!/usr/bin/env bash
# Real native input requires an awake, unlocked review emulator. Do not retry
# a failed test or substitute a semantic action for the physical gesture.
set -euo pipefail
runner="${1:?instrumentation runner required}"
pkg=com.felipeserver.nous.spatial.sample
out=captures/library/recorder-session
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
prepare_rc=0
timeout 15s adb shell input keyevent KEYCODE_WAKEUP || prepare_rc=1
timeout 15s adb shell wm dismiss-keyguard || prepare_rc=1
snapshot ready
test_rc=0
adb shell am instrument -w -r -e class "$pkg.RecorderJourneyTest" "$runner" || test_rc=$?
printf 'prepare=%s\ninstrumentation=%s\n' "$prepare_rc" "$test_rc" > "$out/gates.txt"
if (( prepare_rc != 0 )); then exit "$prepare_rc"; fi
exit "$test_rc"
