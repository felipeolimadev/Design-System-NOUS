#!/usr/bin/env bash
set -euo pipefail
runner="${1:?instrumentation runner required}"
report="${2:?report path required}"
mkdir -p "$(dirname "$report")"
if ! sdk="$(adb shell getprop ro.build.version.sdk | tr -d '\r\n')"; then
  printf 'ERROR: unable to query device SDK\n' > "$report"
  exit 1
fi
if ! [[ "$sdk" =~ ^[1-9][0-9]*$ ]]; then
  printf 'ERROR: invalid device SDK: %s\n' "$sdk" > "$report"
  exit 1
fi
if (( sdk >= 33 )); then
  mode=compiler
else
  mode=unsupported-api-fallback
fi
printf 'API %s: %s\n' "$sdk" "$mode" > "$report"
status=0
adb shell am instrument -w -r -e class com.felipeserver.nous.spatial.sample.ProceduralMaterialShaderTest "$runner" 2>&1 | tee -a "$report" || status=1
if ! grep -Eq '^OK \(2 tests\)[[:space:]]*$' "$report" || grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|INSTRUMENTATION_ABORTED' "$report"; then
  status=1
fi
if (( status != 0 )); then
  echo '::error::Procedural material shader/fallback tests did not pass'
fi
exit "$status"
