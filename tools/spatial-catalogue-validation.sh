#!/usr/bin/env bash
set -euo pipefail
runner="${1:?instrumentation runner required}"
pkg=com.felipeserver.nous.spatial.sample
mkdir -p captures/catalogue
status=0
adb shell am force-stop "$pkg"
adb shell pm clear "$pkg" >/dev/null
adb shell am instrument -w -r -e class "$pkg.ContinuousCatalogueTest" "$runner" 2>&1 |
  tee captures/catalogue-instrumentation.txt || status=1
if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/catalogue-instrumentation.txt; then
  status=1
fi
for theme in light dark; do
  for specimen in button-default button-pressed-reference button-focused-reference button-disabled field-error switch-off switch-on switch-disabled card-collapsed card-expanded; do
    name="$theme-$specimen"
    file="captures/catalogue/$name.png"
    if adb exec-out run-as "$pkg" cat "files/catalogue-review/$name.png" > "$file.partial" 2> "$file.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$file.partial"; then
      mv "$file.partial" "$file"
    else
      echo "::error::Missing or invalid catalogue capture: $name"
      status=1
    fi
  done
done
exit "$status"
