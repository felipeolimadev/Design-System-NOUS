#!/usr/bin/env bash
set -euo pipefail
pkg=com.felipeserver.nous.spatial.sample
mkdir -p captures
app="$(find spatial-sample/build/outputs/apk/debug -maxdepth 1 -name '*.apk' -print -quit)"
test_apk="$(find spatial-sample/build/outputs/apk/androidTest/debug -name '*.apk' -print -quit)"
test -s "$app"
test -s "$test_apk"
# Let HOME settle before instrumentation; force-stopping the active launcher
# can itself create an input-dispatch ANR on API35. Disposable emulator only.
adb shell settings put secure anr_show_background 0
adb shell input keyevent KEYCODE_HOME
sleep 5
adb install -r "$app"
adb install -r -t "$test_apk"
runner="$(adb shell pm list instrumentation | tr -d '\r' | awk -v p="$pkg" '$1 ~ "^instrumentation:" p "\\.test/" {sub(/^instrumentation:/,"",$1); print $1; exit}')"
test -n "$runner"
adb shell wm size > captures/device.txt
adb shell wm density >> captures/device.txt
adb shell getprop ro.build.version.sdk >> captures/device.txt
adb shell settings get system font_scale >> captures/device.txt
status=0
for theme in light dark; do
  # The instrumentation selects and verifies the actual app palette using its preferences.
  # API29 devices may ignore cmd uimode night yes while charging.
  adb shell am force-stop "$pkg"
  adb shell pm clear "$pkg" >/dev/null
  # Wait for night-mode configuration dispatch before Activity startup.
  sleep 3
  adb logcat -c
  adb logcat -b events -c
  adb shell am instrument -w -r -e theme "$theme" -e class com.felipeserver.nous.spatial.sample.SpatialJourneyTest "$runner" | tee "captures/$theme-instrumentation.txt" || status=1
  if ! grep -Eq 'OK \(6 tests\)' "captures/$theme-instrumentation.txt"; then status=1; fi
  # Record focused-window diagnostics without dismissing or suppressing errors.
  adb shell dumpsys window windows > "captures/$theme-windows.txt" || true
  adb logcat -d -s AndroidRuntime:E > "captures/$theme-crashes.txt" || true
  adb logcat -d -b events > "captures/$theme-events.txt" || true
  if grep -E 'am_anr.*(com.felipeserver.nous.spatial.sample|com.google.android.apps.nexuslauncher)' "captures/$theme-events.txt"; then
    echo "::error::ANR during screenshot capture; review evidence is not reliable"
    status=1
  fi
  if grep -q 'FATAL EXCEPTION' "captures/$theme-crashes.txt"; then status=1; fi
  for name in $(adb shell run-as "$pkg" ls files/spatial-review 2>/dev/null | tr -d '\r' || true); do
    case "$name" in "$theme"-*.png)
      adb exec-out run-as "$pkg" cat "files/spatial-review/$name" > "captures/$name"
      test -s "captures/$name" || status=1 ;;
    esac
  done
  count="$(find captures -maxdepth 1 -name "$theme-*.png" | wc -l)"
  # 49 prior fixtures + 3 Living Materials interaction variants per theme.
  expected=52
  if [ "$count" -ne "$expected" ]; then echo "::error::Expected $expected $theme screenshots, got $count"; status=1; fi
done
# Preserve partial screenshots even when a journey failed.
exit "$status"
