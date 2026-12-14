#!/usr/bin/env bash
set -euo pipefail
# AGP uninstalls library test packages after connectedDebugAndroidTest. Run the
# actual instrumentation APK directly so files can be retrieved before cleanup.
status=0
# Keep the contract result while collecting independent platform evidence.
bash tools/run-device-contracts.sh || status=1
gradle :designsystem:assembleDebugAndroidTest
apk="$(find designsystem/build/outputs/apk/androidTest/debug -name '*.apk' -print -quit)"
test -n "$apk"
adb install -r -t "$apk"
# The screenshot belongs to targetContext, not necessarily the runner package.
entry="$(adb shell pm list instrumentation | tr -d '\r' | sed -n '/^instrumentation:com\.felipeserver\.nous\.designsystem.* (target=/p' | head -n1)"
runner="$(printf '%s\n' "$entry" | sed -n 's/^instrumentation:\([^ ]*\) (target=.*$/\1/p')"
target="$(printf '%s\n' "$entry" | sed -n 's/^instrumentation:[^ ]* (target=\([^)]*\)).*$/\1/p')"
test -n "$runner"
test -n "$target"
mkdir -p captures
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.VisualFixtureTest "$runner" |
  tee captures/instrumentation.txt || status=1
grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/instrumentation.txt || status=1
for name in editorial-light editorial-dark; do
  tmp="captures/$name.png.partial"
  # Internal app-private storage works with run-as on debuggable targets.
  # ADB can return error text with a successful transport exit status.
  if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/$name-export.stderr" &&
      python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
    mv "$tmp" "captures/$name.png"
  else
    echo "::error::Invalid or missing screenshot: $name"
    status=1
  fi
done
# Native M02 comparison stays separate from historical editorial goldens.
mkdir -p captures/switches
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.SwitchVisualFixtureTest "$runner" |
  tee captures/switches/instrumentation.txt || status=1
grep -Eq '^OK \(3 tests\)[[:space:]]*$' captures/switches/instrumentation.txt || status=1
for theme in light dark rtl-custom; do
  for id in standalone settings tactile; do
    name="switch-$theme-$id"
    tmp="captures/switches/$name.png.partial"
    if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/switches/$name-export.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
      mv "$tmp" "captures/switches/$name.png"
    else
      echo "::error::Invalid or missing switch screenshot: $name"
      status=1
    fi
  done
done
# Compare the real secondary action and slider before choosing a control finish.
mkdir -p captures/contact
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.ControlFinishStudyTest "$runner" |
  tee captures/contact/instrumentation.txt || status=1
grep -Eq '^OK \(3 tests\)[[:space:]]*$' captures/contact/instrumentation.txt || status=1
for theme in light dark font200; do
  for finish in current directional satin-full satin-balanced satin-minimal; do
    name="contact-$theme-$finish"
    tmp="captures/contact/$name.png.partial"
    if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/contact/$name-export.stderr" &&
      python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
      mv "$tmp" "captures/contact/$name.png"
    else
      echo "::error::Invalid or missing control finish screenshot: $name"
      status=1
    fi
  done
done
# Keep intermediate control frames separate from the resting baseline.
mkdir -p captures/control-motion
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.ControlMotionReviewTest "$runner" |
  tee captures/control-motion/instrumentation.txt || status=1
grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/control-motion/instrumentation.txt || status=1
for name in segment-{rest,adjacent,returning,restored,distant-early,distant-middle,distant-settled} switch-{off,forward,returning,restored,on}; do
  tmp="captures/control-motion/$name.png.partial"
  if adb exec-out run-as "$target" cat "files/motion-review/$name.png" > "$tmp" 2> "captures/control-motion/$name-export.stderr" &&
      python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
    mv "$tmp" "captures/control-motion/$name.png"
  else
    echo "::error::Invalid or missing control motion screenshot: $name"
    status=1
  fi
done
# G32 physical relief, isolated from the original M02 fixtures.
mkdir -p captures/switch-relief
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.SwitchReliefStudyTest "$runner" |
  tee captures/switch-relief/instrumentation.txt || status=1
grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/switch-relief/instrumentation.txt || status=1
for theme in light dark; do
  for phase in off pressed cancelled forward on returning restored; do
    name="switch-relief-$theme-$phase"
    tmp="captures/switch-relief/$name.png.partial"
    if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/switch-relief/$name-export.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
      mv "$tmp" "captures/switch-relief/$name.png"
    else
      echo "::error::Invalid or missing switch relief screenshot: $name"
      status=1
    fi
  done
done
# G02 physical action study, separate from the original directional fixtures.
mkdir -p captures/button-pressure
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.ButtonPressureStudyTest "$runner" |
  tee captures/button-pressure/instrumentation.txt || status=1
grep -Eq '^OK \(5 tests\)[[:space:]]*$' captures/button-pressure/instrumentation.txt || status=1
for theme in light dark font200 unified-light unified-dark; do
  for phase in rest early pressed cancelled returning restored; do
    name="button-pressure-$theme-$phase"
    tmp="captures/button-pressure/$name.png.partial"
    if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/button-pressure/$name-export.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
      mv "$tmp" "captures/button-pressure/$name.png"
    else
      echo "::error::Invalid or missing button pressure screenshot: $name"
      status=1
    fi
  done
done
# G30 instrument relief comparisons.
mkdir -p captures/instrument-relief
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.InstrumentReliefStudyTest "$runner" |
  tee captures/instrument-relief/instrumentation.txt || status=1
grep -Eq '^OK \(9 tests\)[[:space:]]*$' captures/instrument-relief/instrumentation.txt || status=1
for kind in slider dial crown; do
  for theme in light dark rtl200; do
    for phase in rest moving settled max min restored; do
      name="instrument-$kind-$theme-$phase"
      tmp="captures/instrument-relief/$name.png.partial"
      if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/instrument-relief/$name-export.stderr" &&
          python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
        mv "$tmp" "captures/instrument-relief/$name.png"
      else
        echo "::error::Invalid or missing instrument screenshot: $name"
        status=1
      fi
    done
  done
done
# Native G27 anchor/transition study. Device screenshots contain both windows.
mkdir -p captures/menu-origin
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.MenuOriginStudyTest "$runner" |
  tee captures/menu-origin/instrumentation.txt || status=1
grep -Eq '^OK \(12 tests\)[[:space:]]*$' captures/menu-origin/instrumentation.txt || status=1
for study in menu-origin menu-morph menu-polished; do
for theme in light dark rtl200; do
  for phase in current rest opening open closing restored; do
    name="$study-$theme-$phase"
    tmp="captures/menu-origin/$name.png.partial"
    if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/menu-origin/$name-export.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
      mv "$tmp" "captures/menu-origin/$name.png"
    else
      echo "::error::Invalid or missing menu origin screenshot: $name"
      status=1
    fi
  done
done
done
# I06: retain every fixed-time sample, not just the selected representative.
for study in menu-morph menu-polished; do
  for theme in light dark; do
    for phase in opening closing; do
      for at in 80 112 144; do
        name="$study-$theme-$phase-$at"
        tmp="captures/menu-origin/$name.png.partial"
        if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/menu-origin/$name-export.stderr" &&
            python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
          mv "$tmp" "captures/menu-origin/$name.png"
        else
          echo "::error::Missing original menu sample: $name"
          status=1
        fi
      done
    done
  done
done
# I01: actual Reference optical A/B and capability fallback. No runtime draw claim.
mkdir -p captures/render-plan
adb shell am instrument -w -r -e class com.felipeserver.nous.designsystem.RenderPlanStudyTest "$runner" |
  tee captures/render-plan/instrumentation.txt || status=1
grep -Eq '^OK \(2 tests\)[[:space:]]*$' captures/render-plan/instrumentation.txt || status=1
for theme in light dark; do
  for state in hosted unknown nohost reduced; do
    name="render-plan-$theme-$state"
    tmp="captures/render-plan/$name.png.partial"
    if adb exec-out run-as "$target" cat "files/nous-screenshots/$name.png" > "$tmp" 2> "captures/render-plan/$name-export.stderr" &&
        python3 -c 'import sys; from pathlib import Path; sys.exit(Path(sys.argv[1]).read_bytes()[:8] != b"\x89PNG\r\n\x1a\n")' "$tmp"; then
      mv "$tmp" "captures/render-plan/$name.png"
    else
      echo "::error::Missing render plan screenshot: $name"
      status=1
    fi
  done
  adb exec-out run-as "$target" cat "files/nous-screenshots/render-plan-$theme.txt" > "captures/render-plan/$theme.txt" || status=1
  test -s "captures/render-plan/$theme.txt" || status=1
done
exit "$status"
