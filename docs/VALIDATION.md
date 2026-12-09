# Validation and release gates

This initial source was not built in the authoring environment. Run CI and device tests before publication.

1. Verify Gradle/JDK/SDK and dependency resolution; fix any compilation incompatibilities.
2. Build release AAR, catalog APK, lint and unit tests; assemble Android test APK. Run instrumentation tests on API 31 and API 33+ devices/emulators. The CI workflow currently assembles but does not run emulator tests.
3. Open catalog and capture light/dark screenshots of all pages. Check pressed, selected, disabled, focus and error states. Verify optical appearance over moving scroll content, then compare reduced transparency, no host, previews, and API 31. Test low-end GPU/frame pacing.
4. Check TalkBack, large text (200%), contrast, RTL, landscape, insets and keyboard. Run screenshots on a real device for Haze. Create approved screenshot baselines and visual regression automation only after owner approval.
5. Review and approve brand artwork and any proposed tokens. Test Folio consumer migration with composite build; do not merge until accepted.
6. Set `nousVersion` in gradle.properties, update CHANGELOG, and after green CI/device sign-off run `git tag v0.1.0` and `git push origin v0.1.0`. Workflow validates tag/version, builds and publishes. Check package access and consume from a clean independent project. Do not declare 1.0 until API and visuals are approved.

The CI is configured to upload a debug APK and reports; artifacts only exist after a successful run. No release tag or package is created by the bootstrap.
