#!/usr/bin/env bash
set -euo pipefail
# Fresh disposable emulator, same APK and API as instrumented job.
mkdir -p captures
app="$(find spatial-sample/build/outputs/apk/debug -maxdepth 1 -name '*.apk' -print -quit)"
test -s "$app"
adb shell settings put secure anr_show_background 0
adb shell input keyevent KEYCODE_HOME
sleep 5
adb install -r "$app"
{
  adb shell wm size
  adb shell wm density
  adb shell getprop ro.build.version.sdk
  adb shell settings get system font_scale
} > captures/motion-device.txt
