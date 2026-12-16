# NOUS — WASM foundation probe

Prova isolada de compilação e execução de contratos Kotlin/Wasm. Não é uma distribuição
da biblioteca, backend de vidro, componente renderizado ou página publicada.

O source set commonMain inclui por allowlist sete arquivos originais dos módulos Android,
sem cópia, reescrita ou alteração das coordenadas Maven. O build Android permanece intacto.
Testes em Chromium headless: spacing, precedência de cores, interação e aritmética de
resolução óptica. A execução não comprova CompositionLocal em tela, equivalência visual,
rasterização, AGSL, acessibilidade web ou performance.

Toolchain candidata isolada: Kotlin 2.3.21 (igual ao Android), Compose Multiplatform 1.11.1
([release](https://github.com/JetBrains/compose-multiplatform/releases/tag/v1.11.1)),
Gradle 8.14.3 e JDK 21. A combinação precisa passar no CI; não é upgrade da toolchain Android.
Executar com Gradle 8.14.3 e Chromium: `gradle -p spikes/wasm-foundation wasmJsBrowserTest`.

Próxima etapa, somente após aprovação: localizar uma primitiva visual real com closure
multiplataforma, separar dependências de tema e backend sem alterar APIs Android, compilar
o mesmo source em WASM e capturar interação real em navegador. Não desenhar cópias CSS
ou afirmar paridade óptica. Shader AGSL/RenderEffect requer investigação independente.

## Visual probe — GlassTick
O CI inicial 49705096401 executou os quatro contratos em ChromeHeadless158, sem falhas.
A segunda fatia extrai o corpo de desenho de GlassTick em GlassTickVisual, com
ink, accent, vetor e AnimationSpec explícitos; o wrapper Android mantém os mesmos
inputs e assinatura. O fixture WASM usa o mesmo arquivo e ícone Material Rounded Check
da biblioteca multiplataforma 1.7.3, spring base explícita (não simula preferências Android).
Captura Chromium por clique off/on/off nos dois temas com teste de pixels no glyph,
resposta .wasm e ausência de page errors. Não prova equivalência pixel a pixel,
acessibilidade integral ou refração. Não publicar no Pages antes de passar.
