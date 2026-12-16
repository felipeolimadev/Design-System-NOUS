# Atribuições de terceiros — NOUS Design System

Inventário da fundação oficial (main), baseado nas dependências declaradas, fontes e código efetivamente reaproveitado. Os créditos não alteram a licença dos trabalhos de origem nem concedem nova licença sobre código próprio do NOUS.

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

Os avisos e os textos integrais ficam em [designsystem/src/main/assets/nous_credits](designsystem/src/main/assets/nous_credits/) e são acessíveis no catálogo em **Style → Sobre → Licenças e créditos**. O [NOTICE original](NOTICE) e [ATTRIBUTION.md](ATTRIBUTION.md) são preservados como documentação da origem Artefact; incluem referências a partes do aplicativo upstream que não integram esta biblioteca (por exemplo, os motores de documentos). As seis fontes possuem suas OFLs originais, sem redistribuição de fontes adicionais. A adaptação de código, namespaces e componentes está registrada em [docs/ARTEFACT-PORT.md](docs/ARTEFACT-PORT.md).

Ferramentas de desenvolvimento não distribuídas como parte da biblioteca: Gradle / AGP / plugin Kotlin Compose (Apache-2.0), JUnit 4 (EPL-1.0). JNA, ExifInterface e outros aliases do catálogo de versões não usados nas dependências dos módulos atuais não são listados como runtime.

Manutenção: revisar este inventário, o índice TSV e os textos integrais quando houver alterações de dependências, recursos ou código incorporado. A lista cobre dependências declaradas e transitivas identificadas, não é ainda uma SBOM certificada da árvore Gradle resolvida.

O CI verifica a existência e legibilidade de cada aviso offline e exporta a árvore efetivamente resolvida de `debugRuntimeClasspath` como evidência de auditoria. A árvore deve ser revisada quando dependências mudarem.

### Border Beam Android
- MIT, copyright (c) 2026 ismnoiet. Pinned source: https://github.com/ismnoiet/border-beam-android/tree/0855cf96819203fa803c4f3b5be1657e8b4620d7. Retains upstream rounded-box SDF, palette, envelope, tight halo, inverse perimeter and 24 Gaussian blobs; NOUS lifecycle, stroke/glow parameters and Canvas path fallback. Full notice: designsystem/src/main/assets/nous_credits/border-beam-android.txt.

### Distortion Waves (React Native Skia port)
- MIT, copyright (c) 2026 Jakub Antalik. Pinned source: https://github.com/Jakubantalik/Libraries.dev/tree/9194b0e215390773abbc753da506b35a081ad501/packages/distortion-waves/ports/react-native. Adapted smooth Center shader, timeline, OKLab palette, edge lumps and particles to the Android single-layer RuntimeShader contract. Full notice: designsystem/src/main/assets/nous_credits/distortion-waves.txt.
