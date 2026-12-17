# NOUS Design System — Extensions of the mind
Official Android Jetpack Compose foundation, extracted from [Artefact](https://github.com/ArtefactApp/Artefact), upstream commit e6367a501728683c88e4838b10f0fcf2b1ad8afa. The official main branch uses this foundation; stable production approval remains pending. Organic Spatial is archived.

- `:designsystem`: glass components, optical adaptation, motion, haptics, themes, icons, typography, shared sheet primitives, adaptive layout, mascots and card primitives.
- `:backdrop`: upstream AndroidLiquidGlass backend, retained as a separate transitive library.
- `:catalog`: independent Android demo app.
- Android API 29+, compile SDK 37, JDK 17+; upstream Gradle and dependency versions.

Use as a Gradle composite/module dependency: `implementation(project(":designsystem"))`. The current compatibility API is `NousTheme { GlassStage(...) }`; import `com.nous.designsystem.ui.glass.*`. The new `NousProductProfile` contract is specified but not yet implemented; do not call it from consumers until a version is published and the consumer migration is authorized.
Build: `./gradlew :designsystem:assembleRelease :designsystem:testDebugUnitTest :catalog:assembleDebug`.
Local Maven publication: `./gradlew :backdrop:publishToMavenLocal :designsystem:publishToMavenLocal`; Consumers must explicitly select an immutable GitHub Packages version; no automatic consumer builds.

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

## Distribuição e transição

- Biblioteca publicada documentada: `com.nous:designsystem:0.1.0-artefact.50` (Backdrop transitivo), versão experimental publicada no [run 49826267953](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49826267953).
- Código-fonte main auditado em 17/12/2026: `0.1.0-artefact.51`, SHA `8a99ae64144d3dbbc9bed55f56d1f41c2377aaa1`. Não assumir que `.51` foi publicado em Maven até verificar pacote, proveniência e release. Nenhuma atualização automática de consumidor.
- Catálogo Android: [Design-System.apk](https://github.com/felipeolimadev/Design-System-NOUS/releases/tag/artefact-catalog-main), novo canal com ID existente `com.nous.catalog.artefact`; o canal histórico `main` mantém seu identificador original. O canal novo só existe após CI de publicação aprovado.
- [Reference](https://felipeolimadev.github.io/Design-System-NOUS/) — índice provisório; demos nativas no catálogo Android.
- [TODO oficial do Design System](https://github.com/users/felipeolimadev/projects/1/views/12) (painel privado de tarefas) · [Direção estratégica](docs/ROADMAP.md) · [Histórico Organic Spatial](https://github.com/felipeolimadev/Design-System-NOUS/tree/archive/organic-spatial-2026-12-15).

## Documentação normativa

- [Direção artística](docs/ART-DIRECTION.md)
- [Sistema padronizado e adaptável](docs/ADAPTIVE-DESIGN-SYSTEM.md)
- [Inventário detalhado de componentes](docs/COMPONENT-INVENTORY.md)
- [Foundation](docs/FOUNDATION.md) · [API Inventory](docs/API-INVENTORY.md)
- [Catálogo](docs/CATALOG.md) · [Validação](docs/VALIDATION.md) · [Roadmap](docs/ROADMAP.md)

## Aplicativos consumidores

A política normativa de integração, coordenadas Maven, proveniência, pins e CI está em [docs/CONSUMER-INTEGRATION.md](docs/CONSUMER-INTEGRATION.md). A única fonte oficial é a branch [main](https://github.com/felipeolimadev/Design-System-NOUS/tree/main). Refatoração: [contratos e histórico de execução](docs/REFACTORING-ROADMAP.md). Prioridades e pendências atuais exclusivamente no [TODO oficial — Project #1, View 12](https://github.com/users/felipeolimadev/projects/1/views/12).


## Aplicativos de referência

- `:catalog`: catálogo interno de espécimes, laboratórios e gates visuais.
- `:sample`: consumidor Android independente do Maven NOUS, com cinco experiências representativas, galeria compartilhada de componentes e inspetor de tokens. Regras e proveniência em [`docs/CATALOG.md`](docs/CATALOG.md) e [`docs/CONSUMER-INTEGRATION.md`](docs/CONSUMER-INTEGRATION.md).
