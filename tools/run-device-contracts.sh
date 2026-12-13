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
# Do not send a key into a booting launcher without a focused window.
power=$(timeout 15s adb shell dumpsys power)
if [[ "$power" != *"mWakefulness=Awake"* ]]; then
  timeout 15s adb shell input keyevent KEYCODE_WAKEUP
fi
timeout 15s adb shell wm dismiss-keyguard
home=$(timeout 15s adb shell cmd package resolve-activity --brief --user current \
  -a android.intent.action.MAIN -c android.intent.category.HOME | tr -d '\r' | tail -n 1)
[[ "$home" == */* ]] || { echo "Could not resolve emulator HOME" >&2; exit 1; }
home_package=${home%%/*}

wait_for_home() {
  local focus recovered=0
  for _ in {1..12}; do
    focus=$(timeout 8s adb shell dumpsys window | tr -d '\r' | sed -n '/mCurrentFocus=/p') || return 1
    printf '%s\n' "$focus" >> "$out/window-readiness.txt"
    if [[ "$focus" == *"Application Not Responding: $home_package"* ]]; then
      if (( recovered )); then return 1; fi
      recovered=1
      timeout 15s adb shell am force-stop --user current "$home_package" || return 1
      timeout 15s adb shell am start -W -a android.intent.action.MAIN \
        -c android.intent.category.HOME -n "$home" || return 1
    elif [[ "$focus" == *"$home_package/"* ]]; then
      return 0
    fi
    sleep 1
  done
  return 1
}
wait_for_home || { echo "Focused launcher window never became ready; see $out/window-readiness.txt" >&2; exit 1; }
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
