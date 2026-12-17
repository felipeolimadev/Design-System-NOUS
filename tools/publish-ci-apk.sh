#!/usr/bin/env bash
set -euo pipefail
trap 'rc=$?; echo "::error title=NOUS release::publish-ci-apk.sh failed at line ${LINENO} (exit ${rc})"; exit "$rc"' ERR
step() { echo "::notice title=NOUS release::$1"; }
app="${1:?app name required}"
apk="${2:?APK required}"
[[ "$GITHUB_REF" == refs/heads/main ]] || { echo "::error::CI releases require main"; exit 1; }
# Public CI prereleases are permitted only in this official repository.
[[ "${GITHUB_ACTIONS:-}" == true && "${GITHUB_SERVER_URL:-}" == https://github.com ]] || { echo "::error::CI releases require GitHub Actions on github.com"; exit 1; }
[[ "${GITHUB_REPOSITORY:-}" == felipeolimadev/Design-System-NOUS ]] || { echo "::error::Refusing CI release outside the official NOUS repository"; exit 1; }
case "$app" in
  Design-System) expected_package="com.nous.catalog.artefact"; tag="artefact-catalog-main" ;;
  NOUS-Sample) expected_package="com.nous.sample.artefact"; tag="nous-sample-main" ;;
  *) echo "::error::Unexpected application for this repository"; exit 1 ;;
esac
case "${GITHUB_EVENT_NAME:-}" in
  push|workflow_dispatch|workflow_run) ;;
  *) echo "::error::Refusing CI release for untrusted event"; exit 1 ;;
esac
test -s "$apk" || { echo "::error::APK missing or empty"; exit 1; }
validation="Library unit tests and catalog compilation passed; device tests not run"
if [[ "$app" == NOUS-Sample ]]; then validation="Standalone Maven consumer compiled and tested; physical device validation is recorded separately"; fi
if [[ "${NOUS_CATALOG_PROFILE:-validated}" == catalog-only ]]; then validation="Catalog compiled and signature verified; library validation is independent"; fi
sha="$(git rev-parse HEAD)"
source_run="$GITHUB_RUN_ID"
source_number="$GITHUB_RUN_NUMBER"
source_attempt="$GITHUB_RUN_ATTEMPT"
review_ids='[]'
if [[ -n "${NOUS_PROMOTION_PROOF:-}" ]]; then
  [[ "$GITHUB_EVENT_NAME" == workflow_dispatch && "$GITHUB_WORKFLOW" == 'Publish reviewed catalog' ]]
  jq -e '(.sourceCommit|test("^[0-9a-f]{40}$")) and (.sourceRunId|test("^[0-9]+$")) and (.sourceRunNumber|type=="number") and (.sourceRunAttempt|type=="number") and (.visualReviewRunIds|length>0)' "$NOUS_PROMOTION_PROOF" >/dev/null
  sha="$(jq -r .sourceCommit "$NOUS_PROMOTION_PROOF")"
  source_run="$(jq -r .sourceRunId "$NOUS_PROMOTION_PROOF")"
  source_number="$(jq -r .sourceRunNumber "$NOUS_PROMOTION_PROOF")"
  source_attempt="$(jq -r .sourceRunAttempt "$NOUS_PROMOTION_PROOF")"
  review_ids="$(jq -c .visualReviewRunIds "$NOUS_PROMOTION_PROOF")"
  git merge-base --is-ancestor "$sha" HEAD
  [[ "$(sha256sum "$apk" | cut -d' ' -f1)" == "$(jq -r .sha256 "$NOUS_PROMOTION_PROOF")" ]]
  validation="Exact signed catalog from successful library build and selected native visual reviews; not physical or stable approval"
fi
export RELEASE_SOURCE_RUN="$source_run" RELEASE_SOURCE_NUMBER="$source_number" RELEASE_SOURCE_ATTEMPT="$source_attempt" RELEASE_REVIEW_IDS="$review_ids"
out="$(mktemp -d "$RUNNER_TEMP/nous-release.XXXXXX")"
trap 'rm -rf -- "$out"' EXIT
cp -- "$apk" "$out/$app.apk"
apksigner="$(find "$ANDROID_HOME/build-tools" -name apksigner -type f | sort -V | tail -1)"
test -n "$apksigner"
"$apksigner" verify --verbose --print-certs "$out/$app.apk" > "$out/signing.txt"
(cd "$out" && sha256sum "$app.apk" > SHA256SUMS.txt)
export RELEASE_SHA="$sha" RELEASE_APP="$app" RELEASE_OUT="$out" RELEASE_VALIDATION="$validation" NOUS_EXPECTED_PACKAGE="$expected_package"
python3 - <<'PY'
import json, os, pathlib, subprocess
out = pathlib.Path(os.environ["RELEASE_OUT"])
sha = os.environ["RELEASE_SHA"]
lock = subprocess.run(["git","show",sha+":gradle/nous-design-system.lock.json"], capture_output=True, text=True)
info = {"app": os.environ["RELEASE_APP"], "commit": sha, "run_id": os.environ["RELEASE_SOURCE_RUN"], "run_number": os.environ["RELEASE_SOURCE_NUMBER"], "run_attempt": os.environ["RELEASE_SOURCE_ATTEMPT"], "design_system": json.loads(lock.stdout) if lock.returncode == 0 else None, "variant": "debug", "validation": os.environ["RELEASE_VALIDATION"]}
if os.environ["RELEASE_APP"] == "NOUS-Sample":
    info["design_system_consumer"] = {
        "group": "com.nous", "artifact": "designsystem",
        "version": os.environ["NOUS_PACKAGE_VERSION"],
        "repository": "https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS",
        "package_workflow_run_id": os.environ["NOUS_PACKAGE_RUN_ID"],
        "package_source_commit": os.environ["NOUS_PACKAGE_SOURCE_SHA"],
        "immutable": True,
    }
if os.environ["RELEASE_REVIEW_IDS"] != "[]":
    info.update(promotion_run_id=os.environ["GITHUB_RUN_ID"], visual_review_run_ids=json.loads(os.environ["RELEASE_REVIEW_IDS"]))
(out / "build-info.json").write_text(json.dumps(info, indent=2) + "\n")
PY
aapt="$(dirname "$apksigner")/aapt"
"$aapt" dump badging "$out/$app.apk" > "$out/badging.txt"
python3 - "$out" "$app" <<'PY'
import hashlib, json, os, pathlib, re, sys
out, app = pathlib.Path(sys.argv[1]), sys.argv[2]
badging = (out / "badging.txt").read_text()
m = re.search(r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging, re.M)
sdk = re.search(r"^sdkVersion:'(\d+)'", badging, re.M)
assert m and sdk, "Missing APK manifest metadata"
pkg, code, name = m.groups()
assert pkg == os.environ.get("NOUS_EXPECTED_PACKAGE", "com.nous.catalog.artefact")
assert int(code) == int(os.environ["RELEASE_SOURCE_NUMBER"])*1000 + int(os.environ["RELEASE_SOURCE_ATTEMPT"])
report = (out / "signing.txt").read_text()
counts = re.findall(r"(?im)^\s*Number of signers:\s*(\d+)\s*$", report)
digests = re.findall(r"(?im)^\s*(?:V[1234](?:\.\d+)?\s+)?Signer(?:\s+#\d+)?\s*:?\s*certificate SHA-?256 digest:\s*([0-9a-f: ]+)\s*$", report)
cert = sorted({re.sub(r"[: ]", "", d).lower() for d in digests})
assert counts and set(counts) == {"1"} and cert == ["ef38920d1edc0ac610bc25a12f5acda280dcf36fcc94f7255268f8ab1283f587"], "Unexpected unified signing certificate"
apk = out / (app+".apk")
with apk.open("rb") as f: digest = hashlib.file_digest(f, "sha256").hexdigest()
data = dict(schemaVersion=1, appName=app, packageName=pkg, versionCode=int(code), versionName=name, minSdk=int(sdk[1]), apkName=apk.name, sha256=digest, signingSha256=cert[0], channel="main")
(out / "update.json").write_text(json.dumps(data, indent=2)+"\n")
PY
printf "Automated debug prerelease; %s.\n\nSource: %s\n\nWorkflow: %s/%s/actions/runs/%s\n\n" "$validation" "$sha" "$GITHUB_SERVER_URL" "$GITHUB_REPOSITORY" "$source_run" > "$out/notes.md"
if [[ "$app" == NOUS-Sample ]]; then
  printf "Consumer Maven pair: com.nous:designsystem:%s (GitHub Packages). Package workflow: %s; package source: %s.\n\n" "$NOUS_PACKAGE_VERSION" "$NOUS_PACKAGE_RUN_ID" "$NOUS_PACKAGE_SOURCE_SHA" >> "$out/notes.md"
fi
printf "See build-info.json, signing.txt and SHA256SUMS.txt. Not a stable or device-approved release.\n" >> "$out/notes.md"
# Rolling channel: only verified APKs with monotonic version codes may replace it.
title="$app — main · Build $source_number.$source_attempt"
step "Inspect rolling release $tag"
if gh release view "$tag" --repo "$GITHUB_REPOSITORY" --json assets,isDraft > "$out/existing.json" 2>/dev/null; then
  mkdir -p "$out/previous"
  if jq -e '.assets | any(.name=="update.json")' "$out/existing.json" >/dev/null; then
    step "Download previous channel metadata"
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
    step "Delete obsolete validation asset"
    gh release delete-asset "$tag" validation.json --repo "$GITHUB_REPOSITORY" --yes
  fi
else
  if gh api "repos/$GITHUB_REPOSITORY/git/ref/tags/$tag" > "$out/tag.json" 2>/dev/null; then
    [[ "$(jq -r .object.sha "$out/tag.json")" == "$sha" ]]
  else
    gh api --method POST "repos/$GITHUB_REPOSITORY/git/refs" -f ref="refs/tags/$tag" -f sha="$sha" >/dev/null
  fi
  step "Create rolling prerelease"
  gh release create "$tag" --repo "$GITHUB_REPOSITORY" --verify-tag --draft --prerelease --latest=false --title "$title" --notes-file "$out/notes.md"
fi
step "Generate release changelog"
python3 tools/release_changelog.py "$out" "$tag" "$sha"
step "Upload APK and provenance assets"
gh release upload "$tag" "$out/$app.apk" "$out/SHA256SUMS.txt" "$out/build-info.json" "$out/signing.txt" "$out/CHANGELOG.md" --repo "$GITHUB_REPOSITORY" --clobber
step "Advance rolling Git tag without force"
current_tag_sha="$(gh api "repos/$GITHUB_REPOSITORY/git/ref/tags/$tag" --jq '.object.sha')"
if [[ "$current_tag_sha" == "$sha" ]]; then
  echo "Rolling tag already points to the exact release source; no mutation required"
else
  relation="$(gh api "repos/$GITHUB_REPOSITORY/compare/$current_tag_sha...$sha" --jq '.status')"
  [[ "$relation" == ahead ]] || { echo "::error::Refusing non-fast-forward rolling tag update ($relation)"; exit 1; }
  gh api --method PATCH "repos/$GITHUB_REPOSITORY/git/refs/tags/$tag" -f sha="$sha" -F force=false >/dev/null
fi
# Metadata is the commit marker. Readers must check APK digest; concurrent reads fail closed.
step "Upload update.json commit marker"
gh release upload "$tag" "$out/update.json" --repo "$GITHUB_REPOSITORY" --clobber
step "Finalize rolling release metadata"
gh release edit "$tag" --repo "$GITHUB_REPOSITORY" --title "$title" --notes-file "$out/notes.md" --draft=false --prerelease --latest=false
