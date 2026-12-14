# NOUS — Artefact foundation (experimental)
A fresh Android Jetpack Compose design library extracted from [Artefact](https://github.com/ArtefactApp/Artefact), upstream commit e6367a501728683c88e4838b10f0fcf2b1ad8afa. Not a PDF application or a replacement for the existing stable NOUS branch yet.

- `:designsystem`: glass components, optical adaptation, motion, haptics, themes, icons, typography, shared sheet primitives, adaptive layout, mascots and card primitives.
- `:backdrop`: upstream AndroidLiquidGlass backend, retained as a separate transitive library.
- `:catalog`: independent Android demo app.
- Android API 29+, compile SDK 37, JDK 17+; upstream Gradle and dependency versions.

Use as a Gradle composite/module dependency: `implementation(project(":designsystem"))`. Call `NousTheme { GlassStage(...) }` and import `com.nous.designsystem.ui.glass.*`.
Build: `./gradlew :designsystem:assembleRelease :designsystem:testDebugUnitTest :catalog:assembleDebug`.
Experimental local Maven publication: `./gradlew :backdrop:publishToMavenLocal :designsystem:publishToMavenLocal`; do not pin consumers until validated.

Original copyrights and third-party licenses remain in LICENSE-MIT, LICENSE-APACHE, NOTICE, ATTRIBUTION.md, backdrop/LICENSE and the library's asset licences. Original visual code is used under MIT OR Apache-2.0. NOUS changes are marked in extracted files. No upstream engine, signing credentials, document data or app identities are included.
See [migration scope](docs/ARTEFACT-PORT.md).
