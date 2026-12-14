#!/usr/bin/env bash
set -euo pipefail
target=com.felipeserver.nous.spatial.sample
runner="$target.test/androidx.test.runner.AndroidJUnitRunner"
out=captures/physical
mkdir -p "$out"
adb install -r spatial-sample/build/outputs/apk/debug/spatial-sample-debug.apk
adb install -r spatial-sample/build/outputs/apk/androidTest/debug/spatial-sample-debug-androidTest.apk
adb shell wm size > "$out/viewport.txt"
adb shell wm density >> "$out/viewport.txt"
adb shell getprop ro.build.version.sdk > "$out/api.txt"
status=0
adb shell am instrument -w -r -e class com.felipeserver.nous.spatial.sample.PhysicalReviewPageTest "$runner" | tee "$out/instrumentation.txt" || status=1
grep -Eq '^OK \(2 tests\)[[:space:]]*$' "$out/instrumentation.txt" || status=1
for theme in light dark; do
  for variant in A B; do
    for component in button switch slider dial menu; do
      name="$theme-$variant-$component.png"
      if adb exec-out run-as "$target" cat "files/physical-review/$name" > "$out/$name.partial" &&
          python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$out/$name.partial"; then
        mv "$out/$name.partial" "$out/$name"
      else
        echo "::error::Missing physical review evidence: $name"
        status=1
      fi
    done
  done
done
find "$out" -name '*.png' -print0 | sort -z | xargs -0 -r sha256sum > "$out/screenshots.sha256"
# I02 constructor diagnostics, isolated from the navigation journey; no GPU draw claim.
adb shell am instrument -w -r -e class com.felipeserver.nous.spatial.sample.ProceduralMaterialShaderTest "$runner" | tee "$out/shader-instrumentation.txt" || status=1
grep -Eq '^OK \(3 tests\)[[:space:]]*$' "$out/shader-instrumentation.txt" || status=1
adb logcat -d -s NOUS-I02:I > "$out/shader-construction.log" || status=1
grep -q 'constructionNs=' "$out/shader-construction.log" || status=1
exit "$status"
