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

## Open-source credits / Licenças e créditos

| Componente | Autores / créditos | Licença |
|---|---|---|
| [Artefact — código UI adaptado](https://github.com/ArtefactApp/Artefact/tree/e6367a501728683c88e4838b10f0fcf2b1ad8afa) | Chethan616 / Artefact contributors; ArtCraft Team / PdfCraft contributors | MIT OR Apache-2.0 |
| [Artefact — MIT](https://github.com/ArtefactApp/Artefact) | Chethan616 e colaboradores | MIT |
| [Artefact — Apache](https://github.com/ArtefactApp/Artefact) | Chethan616 e colaboradores | Apache-2.0 |
| [AndroidLiquidGlass / Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) | Kyant0 e colaboradores; código adaptado | Apache-2.0 |
| [Kyant Shapes 1.0.0](https://github.com/Kyant0/Shapes) | Kyant0 e colaboradores | Apache-2.0 |
| [AndroidLiquidGlassView / LiquidTracker](https://github.com/QmDeve/AndroidLiquidGlassView) | Donny Yang (QmDeve); técnica reimplementada | MIT |
| [bot-avatars](https://github.com/Jakubantalik/Libraries.dev/tree/main/packages/bot-avatars) | Jakub Antalik / Libraries.dev; contornos adaptados | MIT |
| [Lucide / Feather](https://github.com/lucide-icons/lucide) | Lucide contributors; Cole Bemis | ISC; MIT (Feather) |
| [AndroidX / Jetpack Compose / Material 3](https://github.com/androidx/androidx) | Android Open Source Project; UI, Foundation, Graphics, Activity, Core, Material Icons | Apache-2.0 |
| [Kotlin stdlib](https://github.com/JetBrains/kotlin) | JetBrains e colaboradores | Apache-2.0 |
| [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) | JetBrains e colaboradores | Apache-2.0 |
| [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans) | The Plus Jakarta Sans Project Authors | OFL-1.1 |
| [Outfit](https://github.com/Outfitio/Outfit-Fonts) | The Outfit Project Authors | OFL-1.1 |
| [Fraunces](https://github.com/undercasetype/Fraunces) | The Fraunces Project Authors | OFL-1.1 |
| [Bricolage Grotesque](https://github.com/ateliertriay/bricolage) | The Bricolage Grotesque Project Authors | OFL-1.1 |
| [Doto](https://github.com/oliverlalan/Doto) | The Doto Project Authors | OFL-1.1 |
| [DM Serif Display (regular + italic)](https://github.com/google/fonts/tree/main/ofl/dmserifdisplay) | Adobe / Google LLC (conforme OFL distribuída) | OFL-1.1 |

Full attributions, scope and offline license texts: [THIRD_PARTY.md](THIRD_PARTY.md). In the catalog, open **Style → Sobre → Licenças e créditos**. The original [NOTICE](NOTICE) and [ATTRIBUTION.md](ATTRIBUTION.md) remain intact.
