#!/usr/bin/env bash
set -euo pipefail
pkg=com.felipeserver.nous.spatial.sample
mkdir -p captures
app="$(find spatial-sample/build/outputs/apk/debug -maxdepth 1 -name '*.apk' -print -quit)"
test_apk="$(find spatial-sample/build/outputs/apk/androidTest/debug -name '*.apk' -print -quit)"
test -s "$app"
test -s "$test_apk"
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
  if [ "$theme" = dark ]; then adb shell cmd uimode night yes; else adb shell cmd uimode night no; fi
  adb shell am force-stop "$pkg"
  adb shell pm clear "$pkg" >/dev/null
  adb logcat -c
  adb shell am instrument -w -r -e theme "$theme" -e class com.felipeserver.nous.spatial.sample.SpatialJourneyTest "$runner" | tee "captures/$theme-instrumentation.txt" || status=1
  if ! grep -Eq 'OK \(2 tests\)' "captures/$theme-instrumentation.txt"; then status=1; fi
  adb logcat -d -s AndroidRuntime:E > "captures/$theme-crashes.txt" || true
  for name in $(adb shell run-as "$pkg" ls files/spatial-review 2>/dev/null | tr -d '\r' || true); do
    case "$name" in "$theme"-*.png)
      adb exec-out run-as "$pkg" cat "files/spatial-review/$name" > "captures/$name"
      test -s "captures/$name" || status=1 ;;
    esac
  done
done
# Preserve partial screenshots even when a journey failed.
exit "$status"
