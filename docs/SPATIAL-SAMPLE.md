# NOUS Spatial Sample

Independent debug APK, application ID com.felipeserver.nous.spatial.sample, minimum API29.
The experimental branch builds :spatial-sample:assembleDebug and :spatial-sample:lintDebug alongside library CI; raw APK artifact is NOUS-Spatial-Sample-<run>-<attempt>.apk. No Maven or stable publication from this branch. Successful Android validation automatically publishes the original raw APK as a separate experimental prerelease (visibility policy permitting).

Initial view: interactive component gallery. Tap the top-left home icon or plus at bottom to switch between Hub, Orbit, Folio, Lens and Components. Preferences allow dark mode, reduced transparency/motion, RTL, font scaling, direction selection and compact dock. The app uses local mock content, synthetic viewfinder, no camera permission, no network. It is an experimental UI, not the actual consumer apps.

Debug signing is the runner's debug keystore; successive builds may require uninstalling the previous sample if the signing key differs. No production signing keys are touched.

Use the library project directly only inside this monorepo's sample. Consumer apps continue to use verified GitHub Packages artifacts.

## Automatic experimental APK distribution

After the build job passes and the raw APK is uploaded, Android validation's publish-spatial-sample job checks the artifact ID, source run/SHA, digest, signature and repository visibility. It publishes the original APK with SHA256SUMS.txt, signing.txt and build-info.json under spatial-sample-ci-<run number>-<attempt>, with prerelease=true and latest=false. A successful release is a test delivery, not an owner-approved design or a guarantee of device tests. The old #68 pinned workflow is historical; do not rerun to publish new builds.

Public repository safety: previous distribution was private. If the repository is public, the owner must explicitly enable public sample distribution in Settings → Secrets and variables → Actions → Variables using NOUS_SPATIAL_ALLOW_PUBLIC_RELEASES=true. Until then the job reports the visibility blocker and retains the APK artifact; no public release is made. Repository visibility is never changed by this workflow. No production secrets or assets are bundled.
