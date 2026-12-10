#!/usr/bin/env bash
set -euo pipefail
apk="${1:?APK required}"
[[ "$GITHUB_REF" == refs/heads/experiment/organic-spatial ]]
[[ "$(git rev-parse HEAD)" == "$GITHUB_SHA" ]]
private="$(gh repo view "$GITHUB_REPOSITORY" --json isPrivate --jq .isPrivate)"
[[ "$private" == true || "${ALLOW_PUBLIC:-}" == true ]] || { echo "::error::Public experimental releases are not enabled"; exit 1; }
test -s "$apk"
[[ "$SOURCE_DIGEST" =~ ^sha256:[a-f0-9]{64}$ ]]
printf '%s  %s\n' "${SOURCE_DIGEST#sha256:}" "$apk" | sha256sum -c -
signer="$(find "$ANDROID_HOME/build-tools" -type f -name apksigner | sort -V | tail -1)"
test -n "$signer"
out="$(mktemp -d "$RUNNER_TEMP/nous-spatial-release.XXXXXX")"
trap 'rm -rf -- "$out"' EXIT
name="$(basename "$apk")"
[[ "$name" == "NOUS-Spatial-Sample-$GITHUB_RUN_NUMBER-$GITHUB_RUN_ATTEMPT.apk" ]]
cp -- "$apk" "$out/$name"
NOUS_SIGNING_SHA256=ef38920d1edc0ac610bc25a12f5acda280dcf36fcc94f7255268f8ab1283f587 python3 tools/nous_signing.py verify "$out/$name" "$signer"
"$signer" verify --verbose --print-certs "$out/$name" > "$out/signing.txt"
(cd "$out" && sha256sum "$name" > SHA256SUMS.txt)
jq -n --arg commit "$GITHUB_SHA" --arg run "$GITHUB_RUN_ID" --arg attempt "$GITHUB_RUN_ATTEMPT" \
  --arg artifact "$SOURCE_ARTIFACT" --arg digest "$SOURCE_DIGEST" \
  '{app:"NOUS Spatial Sample",commit:$commit,source_run:$run,run_attempt:$attempt,artifact_id:$artifact,digest:$digest,experimental:true,validation:"build, unit tests and lint passed; separate device and owner review not implied"}' > "$out/build-info.json"
"$(dirname "$signer")/aapt" dump badging "$out/$name" > "$out/badging.txt"
python3 - "$out" "$name" <<'PY'
import hashlib, json, pathlib, re, sys
out, apk = pathlib.Path(sys.argv[1]), sys.argv[2]
badging = (out / "badging.txt").read_text()
pkg, code, version = re.search(r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging, re.M).groups()
sdk = int(re.search(r"^sdkVersion:'(\d+)'", badging, re.M)[1])
assert pkg == "com.felipeserver.nous.spatial.sample"
with (out / apk).open("rb") as stream:
    digest = hashlib.file_digest(stream, "sha256").hexdigest()
(out / "update.json").write_text(json.dumps(dict(schemaVersion=1, appName="Spatial Sample", packageName=pkg, versionCode=int(code), versionName=version, minSdk=sdk, apkName=apk, sha256=digest, signingSha256="ef38920d1edc0ac610bc25a12f5acda280dcf36fcc94f7255268f8ab1283f587", channel="experiment/organic-spatial"), indent=2)+"\n")
PY
tag="spatial-sample-ci-$GITHUB_RUN_NUMBER-$GITHUB_RUN_ATTEMPT"
printf 'Experimental debug APK from successful Android validation.\n\nSource: %s\n\nWorkflow: %s/%s/actions/runs/%s\n\nOriginal artifact; no stable or Maven publication. Emulator results and owner approval are independent.\n' "$GITHUB_SHA" "$GITHUB_SERVER_URL" "$GITHUB_REPOSITORY" "$GITHUB_RUN_ID" > "$out/notes.md"
gh release create "$tag" "$out/$name" "$out/SHA256SUMS.txt" "$out/signing.txt" "$out/build-info.json" "$out/update.json" \
  --repo "$GITHUB_REPOSITORY" --target "$GITHUB_SHA" --prerelease --latest=false \
  --title "NOUS Spatial Sample — Experimental #$GITHUB_RUN_NUMBER.$GITHUB_RUN_ATTEMPT" --notes-file "$out/notes.md"
printf 'Spatial Sample: %s/%s/releases/tag/%s\n' "$GITHUB_SERVER_URL" "$GITHUB_REPOSITORY" "$tag" >> "$GITHUB_STEP_SUMMARY"
