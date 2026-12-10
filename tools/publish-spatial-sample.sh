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
[[ "$name" == "Design-System-experiment-organic-spatial.apk" ]]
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
tag="experiment-organic-spatial"
printf 'Experimental debug APK from successful Android validation.\n\nSource: %s\n\nWorkflow: %s/%s/actions/runs/%s\n\nOriginal artifact; no stable or Maven publication. Emulator results and owner approval are independent.\n' "$GITHUB_SHA" "$GITHUB_SERVER_URL" "$GITHUB_REPOSITORY" "$GITHUB_RUN_ID" > "$out/notes.md"
# Rolling channel: only verified APKs with monotonic version codes may replace it.
title="NOUS Spatial Sample — experiment/organic-spatial · Build $GITHUB_RUN_NUMBER.$GITHUB_RUN_ATTEMPT"
sha="$GITHUB_SHA"
if gh release view "$tag" --repo "$GITHUB_REPOSITORY" --json assets,isDraft > "$out/existing.json" 2>/dev/null; then
  mkdir -p "$out/previous"
  if jq -e '.assets | any(.name=="update.json")' "$out/existing.json" >/dev/null; then
    gh release download "$tag" --repo "$GITHUB_REPOSITORY" --pattern update.json --dir "$out/previous"
    decision="$(python3 - "$out/previous/update.json" "$out/update.json" <<'PY'
import json,sys
old,new = (json.load(open(p)) for p in sys.argv[1:])
assert old["packageName"] == new["packageName"] and old["signingSha256"] == new["signingSha256"]
if old["versionCode"] == new["versionCode"]:
    assert old["sha256"] == new["sha256"], "Same version, different APK"
print("stale" if old["versionCode"] > new["versionCode"] else "publish")
PY
)"
    if [[ "$decision" == stale ]]; then echo "Newer channel APK already published"; exit 0; fi
  else
    jq -e '.isDraft' "$out/existing.json" >/dev/null
  fi
  if jq -e '.assets | any(.name=="validation.json")' "$out/existing.json" >/dev/null; then
    gh release delete-asset "$tag" validation.json --repo "$GITHUB_REPOSITORY" --yes
  fi
else
  if gh api "repos/$GITHUB_REPOSITORY/git/ref/tags/$tag" > "$out/tag.json" 2>/dev/null; then
    [[ "$(jq -r .object.sha "$out/tag.json")" == "$sha" ]]
  else
    gh api --method POST "repos/$GITHUB_REPOSITORY/git/refs" -f ref="refs/tags/$tag" -f sha="$sha" >/dev/null
  fi
  gh release create "$tag" --repo "$GITHUB_REPOSITORY" --verify-tag --draft --prerelease --latest=false --title "$title" --notes-file "$out/notes.md"
fi
python3 tools/release_changelog.py "$out" "$tag" "$sha"
gh release upload "$tag" "$out/$name" "$out/SHA256SUMS.txt" "$out/build-info.json" "$out/signing.txt" "$out/CHANGELOG.md" --repo "$GITHUB_REPOSITORY" --clobber
gh api --method PATCH "repos/$GITHUB_REPOSITORY/git/refs/tags/$tag" -f sha="$sha" -F force=true >/dev/null
# Metadata is the commit marker. Readers must check APK digest; concurrent reads fail closed.
gh release upload "$tag" "$out/update.json" --repo "$GITHUB_REPOSITORY" --clobber
gh release edit "$tag" --repo "$GITHUB_REPOSITORY" --title "$title" --notes-file "$out/notes.md" --draft=false --prerelease --latest=false
