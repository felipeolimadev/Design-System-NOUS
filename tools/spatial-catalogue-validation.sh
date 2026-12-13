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
  original_font_scale_entry="$(adb shell settings list system | tr -d '\r' | grep '^font_scale=' || true)"
  adb shell am force-stop "$pkg"
  adb shell am instrument -w -r -e class "$pkg.CatalogueFontScaleTest" "$runner" 2>&1 |
    tee captures/catalogue-font-scale-instrumentation.txt || status=1
  if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/catalogue-font-scale-instrumentation.txt; then
    status=1
  fi
  restored_font_scale_entry="$(adb shell settings list system | tr -d '\r' | grep '^font_scale=' || true)"
  if ! python3 tools/check-font-scale-restoration.py "$original_font_scale_entry" "$restored_font_scale_entry"; then
    echo "::error::Instrumentation did not restore the stored font_scale entry ($original_font_scale_entry -> $restored_font_scale_entry)"
    status=1
    # Recover the original scale on failure. A materialized default is equivalent
    # only when the original key was absent; instrumentation must also pass.
    if [[ -z "$original_font_scale_entry" ]]; then
      adb shell settings put system font_scale 1.0
      adb shell settings delete system font_scale
    elif [[ "$original_font_scale_entry" =~ ^font_scale=([0-9]+([.][0-9]+)?)$ ]]; then
      adb shell settings put system font_scale "${BASH_REMATCH[1]}"
    else
      echo "::error::Unexpected original font_scale entry; refusing to write it"
      exit 1
    fi
    restored_font_scale_entry="$(adb shell settings list system | tr -d '\r' | grep '^font_scale=' || true)"
    if ! python3 tools/check-font-scale-restoration.py "$original_font_scale_entry" "$restored_font_scale_entry"; then
      echo "::error::Could not restore original font_scale entry or equivalent default"
      exit 1
    fi
  fi
  printf 'original=%s\nrestored=%s\n' "$original_font_scale_entry" "$restored_font_scale_entry" > captures/font-scale-restoration.txt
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
  specimens+=(button-default button-pressed-reference button-focused-reference button-disabled field-default field-disabled field-error search-empty search-filled switch-off switch-on switch-disabled card-collapsed card-expanded password-hidden password-visible password-disabled)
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
# The navigable candidate is exercised separately; never mix these images with
# the legacy catalogue's pinned capture inventory.
if [[ "$scope" == full || "$scope" == states ]]; then
  adb shell am force-stop "$pkg"
  mkdir -p captures/library
  adb shell am instrument -w -r -e class "$pkg.LibraryJourneyTest" "$runner" 2>&1 |
    tee captures/library/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/library/instrumentation.txt; then
    status=1
  fi
  adb shell am force-stop "$pkg"
  bash tools/run-recorder-journey.sh "$runner" 2>&1 |
    tee captures/library/recorder-instrumentation.txt || status=1
  recorder_ok=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/library/recorder-instrumentation.txt; then
    status=1
    recorder_ok=0
  fi
  for name in recorder-entered recorder-returned recorder-failure; do
    for extension in txt png; do
      file="captures/library/$name.$extension"
      # Some adb exec-out implementations return success and put remote cat
      # errors on stdout. Check file content, not just the shell return code.
      if adb exec-out run-as "$pkg" cat "files/library-review/$name.$extension" > "$file.partial" 2>"$file.stderr" &&
          python3 -c 'import sys; from pathlib import Path; b=Path(sys.argv[1]).read_bytes(); sys.exit(not (b.startswith(b"\x89PNG\r\n\x1a\n") if sys.argv[2]=="png" else b.startswith(b"resumed=")))' "$file.partial" "$extension"; then
        mv "$file.partial" "$file"
      else
        rm -f "$file.partial"
        if [[ "$recorder_ok" == 1 && "$name" != recorder-failure ]]; then
          echo "::error::Missing recorder journey evidence: $name.$extension"
          status=1
        fi
      fi
    done
  done
  adb shell am force-stop "$pkg"
  mkdir -p captures/scenes
  adb shell am instrument -w -r -e class "$pkg.SampleScenesTest" "$runner" 2>&1 |
    tee captures/scenes/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/scenes/instrumentation.txt; then
    status=1
  fi
  for theme in light dark; do
    for scene in index reading choice precision; do
      name="$theme-$scene"
      file="captures/scenes/$name.png"
      if adb exec-out run-as "$pkg" cat "files/scene-review/$name.png" > "$file.partial" 2>"$file.stderr" &&
          python3 -c 'import sys; from pathlib import Path; sys.exit(not Path(sys.argv[1]).read_bytes().startswith(b"\x89PNG\r\n\x1a\n"))' "$file.partial"; then
        mv "$file.partial" "$file"
      else
        echo "::error::Missing or invalid neutral scene capture: $name"
        status=1
      fi
    done
  done
  adb shell am force-stop "$pkg"
  mkdir -p captures/lab
  adb shell am instrument -w -r -e class "$pkg.SampleLaboratoryTest" "$runner" 2>&1 |
    tee captures/lab/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/lab/instrumentation.txt; then
    status=1
  fi
  for theme in light dark; do
    for page in index materials motion accessibility frost-full optical-full; do
      name="$theme-$page"
      file="captures/lab/$name.png"
      if adb exec-out run-as "$pkg" cat "files/lab-review/$name.png" > "$file.partial" 2>"$file.stderr" &&
          python3 -c 'import sys; from pathlib import Path; sys.exit(not Path(sys.argv[1]).read_bytes().startswith(b"\x89PNG\r\n\x1a\n"))' "$file.partial"; then
        mv "$file.partial" "$file"
      else
        echo "::error::Missing or invalid laboratory capture: $name"
        status=1
      fi
    done
  done
  adb shell am force-stop "$pkg"
  mkdir -p captures/rotation
  adb shell am instrument -w -r -e class "$pkg.LibraryRotationTest" "$runner" 2>&1 |
    tee captures/rotation/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/rotation/instrumentation.txt; then
    status=1
  fi
  for name in portrait-before landscape-detail portrait-return; do
    for extension in png txt; do
      file="captures/rotation/$name.$extension"
      if adb exec-out run-as "$pkg" cat "files/rotation-review/$name.$extension" > "$file.partial" 2>"$file.stderr" &&
          python3 -c 'import sys; from pathlib import Path; b=Path(sys.argv[1]).read_bytes(); sys.exit(not b.startswith(b"\x89PNG\r\n\x1a\n" if sys.argv[2]=="png" else b"orientation="))' "$file.partial" "$extension"; then
        mv "$file.partial" "$file"
      else
        echo "::error::Missing or invalid rotation evidence: $name.$extension"
        rm -f "$file.partial"
        status=1
      fi
    done
  done
  adb shell am force-stop "$pkg"
  mkdir -p captures/menu-journey
  adb shell am instrument -w -r -e class "$pkg.LibraryMenuJourneyTest" "$runner" 2>&1 |
    tee captures/menu-journey/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/menu-journey/instrumentation.txt; then
    status=1
  fi
  for name in light-menu-open light-menu-selected dark-menu-open dark-menu-closed; do
    file="captures/menu-journey/$name.png"
    if adb exec-out run-as "$pkg" cat "files/menu-journey-review/$name.png" > "$file.partial" 2>"$file.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(not Path(sys.argv[1]).read_bytes().startswith(b"\x89PNG\r\n\x1a\n"))' "$file.partial"; then
      mv "$file.partial" "$file"
    else
      echo "::error::Missing or invalid G27 menu capture: $name"
      rm -f "$file.partial"
      status=1
    fi
  done
  for name in light-library light-switch dark-library dark-switch \
      light-switch-rest light-switch-pressed light-switch-cancelled \
      dark-switch-rest dark-switch-pressed dark-switch-cancelled; do
    file="captures/library/$name.png"
    if adb exec-out run-as "$pkg" cat "files/library-review/$name.png" > "$file.partial" 2> "$file.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$file.partial"; then
      mv "$file.partial" "$file"
    else
      echo "::error::Missing or invalid library capture: $name"
      status=1
    fi
  done
fi
if [[ "$scope" == full || "$scope" == focus ]]; then
  adb shell am force-stop "$pkg"
  mkdir -p captures/library-keyboard
  adb shell am instrument -w -r -e class "$pkg.LibraryKeyboardTest" "$runner" 2>&1 |
    tee captures/library-keyboard/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/library-keyboard/instrumentation.txt; then
    status=1
  fi
  for name in light-row-focused light-switch-focused-on light-row-returned; do
    file="captures/library-keyboard/$name.png"
    if adb exec-out run-as "$pkg" cat "files/library-keyboard-review/$name.png" > "$file.partial" 2>"$file.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(not Path(sys.argv[1]).read_bytes().startswith(b"\x89PNG\r\n\x1a\n"))' "$file.partial"; then
      mv "$file.partial" "$file"
    else
      echo "::error::Missing or invalid keyboard evidence: $name"
      rm -f "$file.partial"
      status=1
    fi
  done
fi
if [[ "$scope" == full || "$scope" == instruments ]]; then
  adb shell am force-stop "$pkg"
  mkdir -p captures/library-slider
  adb shell am instrument -w -r -e class "$pkg.LibrarySliderTest" "$runner" 2>&1 |
    tee captures/library-slider/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/library-slider/instrumentation.txt; then
    status=1
  fi
  for name in light-slider light-precision dark-precision dark-range light-range-disabled dark-range-reset dark-title-condensed; do
    file="captures/library-slider/$name.png"
    if adb exec-out run-as "$pkg" cat "files/slider-review/$name.png" > "$file.partial" 2>"$file.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(not Path(sys.argv[1]).read_bytes().startswith(b"\x89PNG\r\n\x1a\n"))' "$file.partial"; then
      mv "$file.partial" "$file"
    else
      echo "::error::Missing or invalid G30 capture: $name"
      rm -f "$file.partial"
      status=1
    fi
  done
fi
if [[ "$scope" == full || "$scope" == instruments ]]; then
  adb shell am force-stop "$pkg"
  mkdir -p captures/library-live-only
  adb shell am instrument -w -r -e class "$pkg.LibraryLiveOnlyTest" "$runner" 2>&1 |
    tee captures/library-live-only/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/library-live-only/instrumentation.txt; then
    status=1
  fi
  for name in live-system live-dark; do
    file="captures/library-live-only/$name.png"
    if adb exec-out run-as "$pkg" cat "files/live-only-review/$name.png" > "$file.partial" 2>"$file.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(not Path(sys.argv[1]).read_bytes().startswith(b"\x89PNG\r\n\x1a\n"))' "$file.partial"; then
      mv "$file.partial" "$file"
    else
      echo "::error::Missing or invalid live editor capture: $name"
      rm -f "$file.partial"
      status=1
    fi
  done
fi
if [[ "$scope" == full || "$scope" == instruments ]]; then
  adb shell am force-stop "$pkg"
  mkdir -p captures/library-divider
  adb shell am instrument -w -r -e class "$pkg.LibraryDividerTest" "$runner" 2>&1 |
    tee captures/library-divider/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/library-divider/instrumentation.txt; then
    status=1
  fi
  for name in light-horizontal-ltr dark-horizontal-ltr dark-horizontal-rtl light-horizontal-rtl light-vertical dark-vertical; do
    file="captures/library-divider/$name.png"
    if adb exec-out run-as "$pkg" cat "files/divider-review/$name.png" > "$file.partial" 2>"$file.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(not Path(sys.argv[1]).read_bytes().startswith(b"\x89PNG\r\n\x1a\n"))' "$file.partial"; then
      mv "$file.partial" "$file"
    else
      rm -f "$file.partial"
      echo "::error::Missing or invalid G25 candidate evidence: $name"
      status=1
    fi
  done
  if ! adb exec-out run-as "$pkg" cat files/divider-review/density.txt > captures/library-divider/density.txt ||
      ! grep -Eq '^density=[0-9]+(\.[0-9]+)?$' captures/library-divider/density.txt; then
    status=1
  fi
  # Separate mdpi proof; keep the default-density images and restore AVD settings.
  python3 tools/library_divider_density_review.py "$runner" || status=1
fi
if [[ "$scope" == full || "$scope" == accessibility ]]; then
  adb shell am force-stop "$pkg"
  mkdir -p captures/library-ax
  adb shell input keyevent KEYCODE_WAKEUP || status=1
  adb shell wm dismiss-keyguard || status=1
  adb shell am instrument -w -r -e class "$pkg.LibraryAccessibilityTest" "$runner" 2>&1 |
    tee captures/library-ax/instrumentation.txt || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/library-ax/instrumentation.txt; then
    status=1
  fi
  for name in search-focused switch-on switch-disabled search-returned failure; do
    for ext in png txt; do
      file="captures/library-ax/$name.$ext"
      if adb exec-out run-as "$pkg" cat "files/library-ax-review/$name.$ext" > "$file.partial" 2>"$file.stderr" &&
          python3 -c 'import sys; from pathlib import Path; b=Path(sys.argv[1]).read_bytes(); sys.exit(not b.startswith(b"\x89PNG\r\n\x1a\n" if sys.argv[2]=="png" else b"package="))' "$file.partial" "$ext"; then
        mv "$file.partial" "$file"
      else
        rm -f "$file.partial"
        if [[ "$name" != failure ]]; then
          echo "::error::Missing native accessibility evidence: $name.$ext"
          status=1
        fi
      fi
    done
  done
  for phase in before requested ready restored; do
    file="captures/library-ax/service-$phase.txt"
    if adb exec-out run-as "$pkg" cat "files/library-ax-review/service-$phase.txt" > "$file.partial" 2>"$file.stderr" &&
        grep -q '^package=' "$file.partial"; then
      mv "$file.partial" "$file"
    else
      rm -f "$file.partial"
      echo "::error::Missing native accessibility session evidence: $phase"
      status=1
    fi
  done
  python3 tools/library_adaptive_review.py "$runner" || status=1
fi
exit "$status"
