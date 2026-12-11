#!/usr/bin/env bash
set -euo pipefail
# android-emulator-runner executes each line of its script input separately.
# Keep the workflow invocation on one line; dispatch inside this file.
case "${1:-full}" in
  instruments|overlays|states|focus)
    bash tools/spatial-instrument-review.sh "$1"
    ;;
  full)
    bash tools/spatial-review.sh
    python3 tools/spatial-review-video.py
    python3 tools/p0_motion_quality.py compare captures/quality --variant 3 ||
      echo "::warning::Optional matched motion quality experiment failed; inspect captures/quality/comparison.json"
    ;;
  *)
    echo "Invalid spatial review scope" >&2
    exit 2
    ;;
esac
