# Validation and release gates

Development CI and Maven publication have succeeded for earlier revisions; verify the exact current SHA. Do not infer device or visual approval from compilation.

1. Verify Gradle/JDK/SDK and dependency resolution; fix any compilation incompatibilities.
2. Build release AAR, catalog APK, lint and unit tests; assemble Android test APK. Run instrumentation tests on API 29, 31 and API 33+ devices/emulators. Device semantics and visual capture runs the API 29/31/35 matrix; inspect exact results.
3. Open catalog and capture light/dark screenshots of all pages. Check pressed, selected, disabled, focus and error states. Verify optical appearance over moving scroll content, then compare reduced transparency, no host, previews, and API 31. Test low-end GPU/frame pacing.
4. Check TalkBack, large text (200%), contrast, RTL, landscape, insets and keyboard. Run screenshots on a real device for Haze. Create approved screenshot baselines and visual regression automation only after owner approval.
5. Review and approve brand artwork and any proposed tokens. Test consumers using the published remote Maven package only; no composite fallback.
6. Set `nousVersion` in gradle.properties, update CHANGELOG, and after green CI/device sign-off run `git tag v0.1.0` and `git push origin v0.1.0`. Workflow validates tag/version, builds and publishes. Check package access and consume from a clean independent project. Do not declare 1.0 until API and visuals are approved.

The CI is configured to upload a debug APK and reports; artifacts only exist after a successful run. Development publications are automatic; stable tags remain separately approved.

## Independent Maven smoke build

The `smoke-consumer` is a standalone Gradle build (`gradle -p smoke-consumer assembleDebug -PnousSmokeVersion=<published-version> --refresh-dependencies`). It has its own `gradle.properties`, because the parent project's JVM settings are not inherited. Use a 3 GiB Gradle heap and at most two workers to avoid D8 heap exhaustion on CI. Keep the authenticated POM provenance check and independent consumer build as required development publication gates. Device/emulator validation is a separate workflow; it is not required to assemble consumer APKs, but device/visual evidence remains necessary for stable release approval.


### Jornada do Spatial Sample da R61

O escopo manual `journey` de `spatial-visual-review.yml` instala o APK normal com dados limpos no API 35. O gravador abre o ícone real e recolhe os dois trajetos da R61 com XML nativo, checkpoints, metadados e prova de decodificação integral. Em `states` e `full`, a mesma jornada roda mesmo se outro teste falhar. O vídeo documenta navegação e continuidade visual no emulador. Desempenho físico e provas de foco, rasterização exata e nível de material têm etapas próprias.
