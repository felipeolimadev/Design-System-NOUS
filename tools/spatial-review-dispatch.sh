#!/usr/bin/env bash
set -euo pipefail
# android-emulator-runner executes each line of its script input separately.
# Keep the workflow invocation on one line; dispatch inside this file.
record_motion() {
    python3 tools/spatial-review-video.py
    python3 tools/p0_motion_quality.py compare captures/quality --variant 3 ||
      echo "::warning::Optional matched motion quality experiment failed; inspect captures/quality/comparison.json"
    shopt -s nullglob
    videos=(captures/quality/*.mp4 captures/quality/*.webm)
    if (("${#videos[@]}" > 0)); then
      python3 tools/p0_decoded_motion.py "${videos[@]}" --output captures/quality/decoded-motion.json ||
        echo "::warning::Optional decoded-motion analysis failed; inspect the source video and ffmpeg logs"
    fi
}
case "${1:-full}" in
  instruments|overlays|states|focus|accessibility|contact)
    bash tools/spatial-instrument-review.sh "$1"
    ;;
  full-captures)
    bash tools/spatial-review.sh
    ;;
  motion)
    bash tools/spatial-motion-setup.sh
    record_motion
    ;;
  full)
    bash tools/spatial-review.sh
    record_motion
    ;;
  *)
    echo "Invalid spatial review scope" >&2
    exit 2
    ;;
esac
