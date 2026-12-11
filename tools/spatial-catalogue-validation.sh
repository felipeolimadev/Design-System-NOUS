#!/usr/bin/env bash
set -euo pipefail
runner="${1:?instrumentation runner required}"
pkg=com.felipeserver.nous.spatial.sample
scope="${2:-full}"
case "$scope" in full|instruments|overlays|states|focus|accessibility) ;; *) echo "Invalid scope: $scope" >&2; exit 2 ;; esac
mkdir -p captures/catalogue
status=0
adb shell am force-stop "$pkg"
adb shell pm clear "$pkg" >/dev/null
if [[ "$scope" == full || "$scope" == states ]]; then
adb shell am instrument -w -r -e class "$pkg.ContinuousCatalogueTest" "$runner" 2>&1 |
  tee captures/catalogue-instrumentation.txt || status=1
if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/catalogue-instrumentation.txt; then
  status=1
fi
fi
if [[ "$scope" == full || "$scope" == focus ]]; then
  adb shell am force-stop "$pkg"
  adb shell am instrument -w -r -e class "$pkg.CatalogueFocusTest" "$runner" 2>&1 |
    tee captures/catalogue-focus-instrumentation.txt || status=1
  if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/catalogue-focus-instrumentation.txt; then
    status=1
  fi
fi
if [[ "$scope" == full || "$scope" == accessibility ]]; then
  original_font_scale="$(adb shell settings get system font_scale | tr -d '\r')"
  adb shell am force-stop "$pkg"
  adb shell am instrument -w -r -e class "$pkg.CatalogueFontScaleTest" "$runner" 2>&1 |
    tee captures/catalogue-font-scale-instrumentation.txt || status=1
  if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/catalogue-font-scale-instrumentation.txt; then
    status=1
  fi
  restored_font_scale="$(adb shell settings get system font_scale | tr -d '\r')"
  if [[ "$restored_font_scale" != "$original_font_scale" ]]; then
    echo "::error::Instrumentation did not restore font scale ($original_font_scale -> $restored_font_scale)"
    status=1
    # Restore even when instrumentation crashed before its @After hook.
    if [[ "$original_font_scale" == null ]]; then
      adb shell settings delete system font_scale
    elif [[ "$original_font_scale" =~ ^[0-9]+([.][0-9]+)?$ ]]; then
      adb shell settings put system font_scale "$original_font_scale"
    else
      echo "::error::Unexpected original font scale; refusing to write it"
      exit 1
    fi
    restored_font_scale="$(adb shell settings get system font_scale | tr -d '\r')"
    if [[ "$restored_font_scale" != "$original_font_scale" ]]; then
      echo "::error::Could not restore original font scale"
      exit 1
    fi
  fi
  printf 'original=%s\nrestored=%s\n' "$original_font_scale" "$restored_font_scale" > captures/font-scale-restoration.txt
fi
if [[ "$scope" == full || "$scope" == overlays ]]; then
# Exercise real windows separately, without clearing the first suite's captures.
adb shell am force-stop "$pkg"
adb shell am instrument -w -r -e class "$pkg.CatalogueOverlayTest" "$runner" 2>&1 |
  tee captures/catalogue-overlay-instrumentation.txt || status=1
if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/catalogue-overlay-instrumentation.txt; then
  status=1
fi
fi
if [[ "$scope" == full || "$scope" == instruments ]]; then
# Capture the instrument changes from the actual launcher.
adb shell am force-stop "$pkg"
adb shell am instrument -w -r -e class "$pkg.CatalogueInstrumentCaptureTest" "$runner" 2>&1 |
  tee captures/catalogue-instrument-capture.txt || status=1
if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/catalogue-instrument-capture.txt; then
  status=1
fi
fi
specimens=()
if [[ "$scope" == full || "$scope" == instruments ]]; then
  specimens+=(slider-default slider-disabled range-default range-disabled precision-slider-default precision-slider-disabled)
fi
if [[ "$scope" == full || "$scope" == overlays ]]; then
  specimens+=(overlay-select overlay-dialog overlay-permission-rationale overlay-menu overlay-sheet overlay-action-sheet overlay-detent-partial overlay-detent-expanded)
fi
if [[ "$scope" == full || "$scope" == states ]]; then
  specimens+=(button-default button-pressed-reference button-focused-reference button-disabled field-error switch-off switch-on switch-disabled card-collapsed card-expanded password-hidden password-visible password-disabled)
fi
if [[ "$scope" == full || "$scope" == focus ]]; then
  specimens+=(button-focused-actual field-focused-actual)
fi
if [[ "$scope" == full || "$scope" == accessibility ]]; then
  specimens+=(button-font130 field-font130 button-font200 field-font200)
fi
for theme in light dark; do
  for specimen in "${specimens[@]}"; do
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
