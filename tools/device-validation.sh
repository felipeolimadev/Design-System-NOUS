#!/usr/bin/env bash
set -euo pipefail
# AGP uninstalls library test packages after connectedDebugAndroidTest. Run the
# actual instrumentation APK directly so files can be retrieved before cleanup.
gradle :designsystem:connectedDebugAndroidTest --stacktrace
gradle :designsystem:assembleDebugAndroidTest
apk="$(find designsystem/build/outputs/apk/androidTest/debug -name '*.apk' -print -quit)"
test -n "$apk"
adb install -r -t "$apk"
runner="$(adb shell pm list instrumentation | tr -d '\r' | sed -n 's/^instrumentation:\(com\.felipeserver\.nous\.designsystem[^ ]*\) (target=.*$/\1/p' | head -n1)"
test -n "$runner"
pkg="${runner%%/*}"
mkdir -p captures
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.VisualFixtureTest "$runner" | tee captures/instrumentation.txt
grep -Eq 'OK \(2 tests\)' captures/instrumentation.txt
for name in editorial-light editorial-dark; do
  adb exec-out run-as "$pkg" cat "/sdcard/Android/data/$pkg/files/nous-screenshots/$name.png" > "captures/$name.png"
  test -s "captures/$name.png"
done
