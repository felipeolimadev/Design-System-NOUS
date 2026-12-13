#!/usr/bin/env bash
set -euo pipefail
runner="${1:?instrumentation runner required}"
pkg=com.felipeserver.nous.spatial.sample
status=0
mkdir -p captures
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
# The immediate variant has a real hold and cancellation in addition to its position frames.
for phase in pressed-selected cancelled-selected; do
  for suffix in .png -option.png .txt; do
    name="variant-0-$phase$suffix"
    if ! adb exec-out run-as "$pkg" cat "files/clock-motion/$name" > "captures/clock-motion/$name" || ! test -s "captures/clock-motion/$name"; then
      echo "::error::Missing immediate contact evidence: $name"
      status=1
    fi
  done
done
# Compare the native display sampler with the original Compose capture without
# substituting either PNG or relaxing the original RGB audit.
for phase in before early settled cancelled-selected; do
  for ext in png txt; do
    name="variant-0-$phase-display-option.$ext"
    if ! adb exec-out run-as "$pkg" cat "files/clock-motion/$name" > "captures/clock-motion/$name" || ! test -s "captures/clock-motion/$name"; then
      echo "::error::Missing native option evidence: $name"
      status=1
    fi
  done
  name="variant-0-$phase-label-layout.txt"
  if ! adb exec-out run-as "$pkg" cat "files/clock-motion/$name" > "captures/clock-motion/$name" || ! grep -q '^glyphs=' "captures/clock-motion/$name"; then
    echo "::error::Missing native label geometry: $name"
    status=1
  fi
done
exit "$status"
