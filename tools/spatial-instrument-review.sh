#!/usr/bin/env bash
set -euo pipefail
# Disposable emulator, same app and instrumentation APKs as full review.
scope="${1:-instruments}"
case "$scope" in instruments|overlays|states|focus|accessibility|contact) ;; *) echo "Invalid focused scope" >&2; exit 2 ;; esac
pkg=com.felipeserver.nous.spatial.sample
mkdir -p captures
app="$(find spatial-sample/build/outputs/apk/debug -maxdepth 1 -name '*.apk' -print -quit)"
test_apk="$(find spatial-sample/build/outputs/apk/androidTest/debug -name '*.apk' -print -quit)"
test -s "$app"
test -s "$test_apk"
adb shell input keyevent KEYCODE_HOME
adb install -r "$app"
adb install -r -t "$test_apk"
runner="$(adb shell pm list instrumentation | tr -d '\r' | awk -v p="$pkg" '$1 ~ "^instrumentation:" p "\\.test/" {sub(/^instrumentation:/,"",$1); print $1; exit}')"
test -n "$runner"
adb shell wm size > captures/device.txt
adb shell wm density >> captures/device.txt
adb shell getprop ro.build.version.sdk >> captures/device.txt
adb shell settings get system font_scale >> captures/device.txt
printf 'SHA=%s\nScope=%s\n' "${GITHUB_SHA:-unknown}" "$scope" > captures/provenance.txt
if [[ "$scope" == contact ]]; then
  bash tools/spatial-clock-review.sh "$runner"
else
  bash tools/spatial-catalogue-validation.sh "$runner" "$scope"
fi
