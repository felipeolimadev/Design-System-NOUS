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
# Snapshot a device-time cursor instead of clearing logd. Clearing can fail
# on API29 even after a successful test, aborting the second theme.
# Retry reads into a temporary file; failure remains a review failure.
capture_retry() {
  local destination="$1"
  shift
  local attempt
  for attempt in 1 2 3; do
    if "$@" > "${destination}.tmp" 2> "${destination}.stderr"; then
      mv "${destination}.tmp" "$destination"
      return 0
    fi
    sleep 2
  done
  mv "${destination}.tmp" "$destination"
  echo "::error::Diagnostic capture failed: $destination" >&2
  return 1
}
status=0
# Validate compiler or fallback separately; preserve evidence and continue captures.
bash tools/spatial-shader-validation.sh "$runner" captures/procedural-shader-instrumentation.txt || status=1
for theme in light dark; do
  # The instrumentation selects and verifies the actual app palette using its preferences.
  # API29 devices may ignore cmd uimode night yes while charging.
  adb shell am force-stop "$pkg"
  adb shell pm clear "$pkg" >/dev/null
  # Wait for night-mode configuration dispatch before Activity startup.
  sleep 3
  # Use the emulator's own wall clock, not the runner's clock.
  # If the cursor cannot be obtained, preserve full logs and fail the gate,
  # but still run instrumentation and collect partial evidence.
  since=""
  if capture_retry "captures/$theme-log-start.txt" adb shell "date '+%m-%d %H:%M:%S.000'"; then
    since="$(tr -d '\r\n' < "captures/$theme-log-start.txt")"
  fi
  if [[ "$since" =~ ^[0-9]{2}-[0-9]{2}\ [0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}$ ]]; then
    cursor="-T '$since'"
  else
    echo "::error::Invalid device log cursor for $theme"
    status=1
    cursor=""
  fi
  adb shell am instrument -w -r -e theme "$theme" -e class com.felipeserver.nous.spatial.sample.SpatialJourneyTest "$runner" | tee "captures/$theme-instrumentation.txt" || status=1
  if ! grep -Eq 'OK \(6 tests\)' "captures/$theme-instrumentation.txt"; then status=1; fi
  # Preserve failure-only diagnostics outside the canonical screenshot inventory.
  mkdir -p captures/diagnostics
  for ext in txt png; do
    name="$theme-hub-selection.$ext"
    if adb shell run-as "$pkg" test -f "files/spatial-diagnostics/$name"; then
      adb exec-out run-as "$pkg" cat "files/spatial-diagnostics/$name" > "captures/diagnostics/$name" || status=1
    fi
  done
  # Check the complete editorial scale using the Android system font setting.
  adb shell am force-stop "$pkg"
  adb shell am instrument -w -r -e theme "$theme" -e class "$pkg.EditorialTypographyScaleTest" "$runner" 2>&1 |
    tee "captures/$theme-typography-instrumentation.txt" || status=1
  if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' "captures/$theme-typography-instrumentation.txt"; then status=1; fi
  for suffix in "" "-optical"; do
    for scale in 100 130 200; do
      name="$theme-typography$suffix-$scale.png"
      if adb exec-out run-as "$pkg" cat "files/spatial-review/$name" > "captures/$name" && test -s "captures/$name"; then
        :
      else
        echo "::error::Missing editorial typography capture: $name"
        status=1
      fi
    done
  done
  # Dedicated role crops, separate from the fixed 63 screen specimens.
  mkdir -p captures/typography-roles
  for variant in 0 3; do
    for scale in 100 130 200; do
      for role in displayLarge headlineLarge; do
        name="$theme-type-role-$variant-$scale-$role.png"
        if adb exec-out run-as "$pkg" cat "files/spatial-review/$name" > "captures/typography-roles/$name" && test -s "captures/typography-roles/$name"; then
          :
        else
          echo "::error::Missing optical role capture: $name"
          status=1
        fi
      done
    done
  done
  # Record focused-window diagnostics without dismissing or suppressing errors.
  adb shell dumpsys window windows > "captures/$theme-windows.txt" || true
  capture_retry "captures/$theme-crashes.txt" adb shell "logcat -d -b main -b crash $cursor -s AndroidRuntime:E" || status=1
  capture_retry "captures/$theme-events.txt" adb shell "logcat -d -b events $cursor" || status=1
  if grep -E 'am_anr.*(com.felipeserver.nous.spatial.sample|com.google.android.apps.nexuslauncher)' "captures/$theme-events.txt"; then
    echo "::error::ANR during screenshot capture; review evidence is not reliable"
    status=1
  fi
  if grep -q 'FATAL EXCEPTION' "captures/$theme-crashes.txt"; then status=1; fi
  for name in $(adb shell run-as "$pkg" ls files/spatial-review 2>/dev/null | tr -d '\r' || true); do
    case "$name" in
      "$theme"-type-role-*.png) ;; # already collected under typography-roles
      "$theme"-*.png)
      adb exec-out run-as "$pkg" cat "files/spatial-review/$name" > "captures/$name"
      test -s "captures/$name" || status=1 ;;
    esac
  done
  count="$(find captures -maxdepth 1 -name "$theme-*.png" | wc -l)"
  # Previous geometry-four contract (59) + optical factor D + 3 optical scales.
  expected=63
  if [ "$count" -ne "$expected" ]; then echo "::error::Expected $expected $theme screenshots, got $count"; status=1; fi
done
# Deterministic logical-clock evidence, separate from real-time clips and screen count.
adb shell am force-stop "$pkg"
adb shell am instrument -w -r -e class "$pkg.LivingSelectionClockTest" "$runner" 2>&1 |
  tee captures/clock-motion-instrumentation.txt || status=1
if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/clock-motion-instrumentation.txt; then status=1; fi
mkdir -p captures/clock-motion
for variant in 0 1 2; do
  for phase in before early middle settled; do
    for ext in png txt; do
      name="variant-$variant-$phase.$ext"
      if ! adb exec-out run-as "$pkg" cat "files/clock-motion/$name" > "captures/clock-motion/$name" || ! test -s "captures/clock-motion/$name"; then
        echo "::error::Missing clock-motion evidence: $name"
        status=1
      fi
    done
  done
done
# Additional exact-bounds clock evidence; retain the original four-phase files.
for variant in 0 1 2; do
  for phase in before before-repeat early middle settled; do
    name="variant-$variant-$phase-option.png"
    if ! adb exec-out run-as "$pkg" cat "files/clock-motion/$name" > "captures/clock-motion/$name" || ! test -s "captures/clock-motion/$name"; then
      echo "::error::Missing isolated clock evidence: $name"
      status=1
    fi
  done
  name="variant-$variant-before-repeat.png"
  if ! adb exec-out run-as "$pkg" cat "files/clock-motion/$name" > "captures/clock-motion/$name" || ! test -s "captures/clock-motion/$name"; then
    echo "::error::Missing repeated clock evidence: $name"
    status=1
  fi
done
# B/C interruption evidence is separate from the original clock audit.
for variant in 1 2; do
  for phase in pressed-selected cancelled-selected pressed-unselected cancelled-unselected forward reversing reversed-settled; do
    for suffix in .png -option.png .txt; do
      name="variant-$variant-$phase$suffix"
      if ! adb exec-out run-as "$pkg" cat "files/clock-motion/$name" > "captures/clock-motion/$name" || ! test -s "captures/clock-motion/$name"; then
        echo "::error::Missing interruption evidence: $name"
        status=1
      fi
    done
  done
done
# Debug-only neutral content kit, separate from the existing capture contracts.
adb shell am force-stop "$pkg"
adb shell am instrument -w -r -e class "$pkg.ContentKitReviewTest" "$runner" 2>&1 |
  tee captures/content-kit-instrumentation.txt || status=1
if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/content-kit-instrumentation.txt; then status=1; fi
mkdir -p captures/content-kit
for theme in light dark; do
  for fixture in illustration crop-square crop-standard crop-wide crop-portrait contain loading empty unavailable; do
    name="$theme-$fixture.png"
    if ! adb exec-out run-as "$pkg" cat "files/content-kit-review/$name" > "captures/content-kit/$name" || ! test -s "captures/content-kit/$name"; then
      echo "::error::Missing content kit capture: $name"
      status=1
    fi
  done
done
# Original iconography review, separate from the catalogue and factor count.
adb shell am force-stop "$pkg"
adb shell am instrument -w -r -e class "$pkg.IconographyReviewTest" "$runner" 2>&1 |
  tee captures/iconography-instrumentation.txt || status=1
if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/iconography-instrumentation.txt; then status=1; fi
mkdir -p captures/iconography
for theme in light dark; do
  for fixture in board-navigation board-commands board-instrument ltr-back rtl-back ltr-search rtl-search unselected selected; do
    name="$theme-$fixture.png"
    if ! adb exec-out run-as "$pkg" cat "files/iconography-review/$name" > "captures/iconography/$name" || ! test -s "captures/iconography/$name"; then
      echo "::error::Missing iconography capture: $name"
      status=1
    fi
  done
done
# Mineral solid-gradient study; no production material override.
adb shell am force-stop "$pkg"
adb shell am instrument -w -r -e class "$pkg.MineralReviewTest" "$runner" 2>&1 |
  tee captures/mineral-instrumentation.txt || status=1
if ! grep -Eq '^OK \(1 test\)[[:space:]]*$' captures/mineral-instrumentation.txt; then status=1; fi
mkdir -p captures/mineral
for theme in light dark; do
  for variant in control slate warm moss; do
    name="$theme-$variant.png"
    if ! adb exec-out run-as "$pkg" cat "files/mineral-review/$name" > "captures/mineral/$name" || ! test -s "captures/mineral/$name"; then
      echo "::error::Missing mineral capture: $name"
      status=1
    fi
  done
done
# Exercise the actual catalogue launcher after the historical fixtures.
# Keep its captures separate from the 63 sample fixtures per theme.
bash tools/spatial-catalogue-validation.sh "$runner" || status=1
# Preserve partial screenshots even when a journey failed.
exit "$status"
