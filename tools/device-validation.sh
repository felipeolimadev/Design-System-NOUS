#!/usr/bin/env bash
set -euo pipefail
# CI supplies a prebuilt instrumentation APK; local runs may compile on demand.
apk_dir="${1:-}"
if [[ -z "$apk_dir" ]]; then
  gradle :designsystem:assembleDebugAndroidTest --stacktrace
  apk_dir=designsystem/build/outputs/apk/androidTest/debug
fi
mapfile -t apks < <(find "$apk_dir" -name '*.apk' -type f)
(( ${#apks[@]} == 1 ))
adb install -r -t "${apks[0]}"
runner="$(adb shell pm list instrumentation | tr -d '\r' | sed -n 's/^instrumentation:\(com\.felipeserver\.nous\.designsystem[^ ]*\) (target=.*$/\1/p' | head -n1)"
test -n "$runner"
pkg="${runner%%/*}"
mkdir -p captures
adb shell am instrument -w -r "$runner" | tee captures/instrumentation.txt
grep -Eq 'OK \([1-9][0-9]* tests?\)' captures/instrumentation.txt
if grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|INSTRUMENTATION_ABORTED' captures/instrumentation.txt; then exit 1; fi
for name in editorial-light editorial-dark; do
  adb exec-out run-as "$pkg" cat "/sdcard/Android/data/$pkg/files/nous-screenshots/$name.png" > "captures/$name.png"
  test -s "captures/$name.png"
done
