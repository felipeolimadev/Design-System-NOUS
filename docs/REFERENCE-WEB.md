# NOUS Reference — WebAssembly experimental

W0/W1 IN_PROGRESS. Prova de conceito isolada, sem alterações nas APIs Android ou consumidores. Alvo: NousButton, NousSlider e NousGlassHost/NousGlassSurface. Não declarar preview disponível antes de build e execução reais.

## Fonte única
tools/prepare_reference_web.py gera a fatia a partir dos arquivos Kotlin canônicos no mesmo checkout. Não há cópia mantida manualmente dos componentes. A fronteira de NousInputs preserva geometria, estados, assinatura pública e slots do slider; somente a chamada Material3 é adaptada para o overload controlado Web. O adaptador temporário de NousGlass substitui a checagem Android por opt-in de capacidade; fallback sólido default e fallback interno Haze. Se as âncoras mudarem, a geração falha. Extrair commonMain e expect/actual após verificar API/ABI Android.

Kotlin 2.4.21; CMP 1.12.2; Material3 1.12.0-alpha03 (base Jetpack 1.5.0-alpha22, diferente do 1.5.0 Android); Haze 2.2.0. Compatibilidade SliderState e óptica real pendentes. WasmGC e WebGL2 necessários; Canvas não é HTML DOM nativo.

## Executar
- `gradle -p reference-playground wasmJsBrowserDistribution --stacktrace`
- `gradle -p reference-playground wasmJsBrowserDevelopmentRun`
- `python3 tools/build_reference.py --sha <SHA> --playground reference-playground/build/dist/wasmJs/productionExecutable`
- `python3 tools/test_reference_site.py _reference`

A CI web gera candidata estática com runtime, sem publicar Pages. Sem --playground, a referência mantém docs e capturas Android e indica laboratório pendente. Nenhuma alteração no workflow manual de publicação.

## Backlog
- W0/W1: compilação verde, execução Chromium, clique, slider, temas, RTL, reduced motion, fallback e screenshots reais.
- W2: commonMain com adaptadores expect/actual e compatibilidade Android.
- W3: demais famílias e manifesto de 342 variantes.
- W4: materiais AGSL/SkSL e avaliação GPU.
- W5: playground por componente, carregamento sob demanda.
- W6: paridade Playwright + Android e acessibilidade.
- W7: integração Pages após validação, SHA e proveniência.

## Organização
Navegação agrupada, laboratório e evidências Android separados, filtro de capturas e atalhos de seção por componente. P0 permanece prioritária, esta fatia é documentação/infraestrutura de validação. Não migrar consumidores nem substituir evidências Android por renderização web.

## W1 — correção da primeira compilação
[Run 48841482848](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48841482848), SHA 1386a09: dependências e geração concluíram, compileKotlinWasmJs falhou. O Material3 web oferece Slider(value, onValueChange, valueRange, steps, thumb, track), enquanto Android 1.5 usa Slider(state, onValueChange) e SliderState(trackRange). Adaptar somente a chamada no bridge, preservando slots e estado controlado; teste de regressão compara a geometria e fontes canônicas. Nenhuma mudança no Android. Nova build e validação em navegador pendentes. Não há screenshot nova.

## W1 — capacidade de memória para Wasm de produção
[Run 48842089043](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48842089043), SHA cace3ee: os testes do bridge e compileKotlinWasmJs passaram; compileProductionExecutableKotlinWasmJs falhou com Java heap space durante lowering IR de programa completo. O módulo Gradle é independente e não herda gradle.properties da raiz Android. Configuração própria: Kotlin daemon 8 GiB, Gradle 2 GiB, máximo de dois workers, paralelismo desabilitado e cache habilitado. CI registra capacidade e valida portal estático separadamente antes do link Wasm. Nova execução necessária; nenhum artefato Wasm ou screenshot de navegador confirmado ainda. Não reduzir qualidade do runtime, remover Haze ou alterar builds Android para contornar esta falha.

## W5 — referência editorial integrada
Análise direta em Chromium de m3.material.io: catálogo por famílias, cabeçalho de recursos, quatro abas e índice contextual. Adotar arquitetura de informação, não identidade visual Material. Páginas individuais usam uma instância Wasm integrada, tema sincronizado e nenhuma galeria PNG. Evidências Android permanecem em git/CI. Primeira expansão prevista: oito componentes. Portabilidade restante e paridade visual pendentes.

## W5 — composição editorial dos espécimes
Owner feedback: substituir lista de controles com grande espaço vazio por figuras comparativas centradas. Revisão em Chromium de M3 Buttons overview/specs, Icon buttons, Sliders e Switch: superfície ilustrativa dedicada, variantes agrupadas e legenda abaixo. M3 usa principalmente mídia estática; NOUS mantém Compose interativo. Grade adaptativa (2–4 colunas), espécimes em tamanho real, legendas próximas, cores explícitas do palette e LocalContentColor, estados de foco/pressão rotulados como referências, comparação de materiais ópticos. Sem PNG público, sem réplicas CSS e sem alterar Android. Validação em browser e screenshots de QA pendentes.

## W3 — primeira expansão de APIs convencionais
Adicionar 27 candidatos (35/71 no registro web), usando as fontes Kotlin originais no mesmo checkout. Seis arquivos compartilhados integralmente, fatias delimitadas para superfícies, feedback e controles, nenhuma duplicação manual de componentes. O registro reference/web-components.json é fonte única para rotas Kotlin geradas e páginas. StandardSpecimens.kt compõe exemplos neutros com estados representativos; não substitui o código Android. Não declarar cobertura de todas as variantes ou interação aprovada só por compilação. Diálogos, menus, entrada de texto, range slider, APIs Spatial, fontes e shaders permanecem em etapas posteriores. A maturidade Android não muda por esta portabilidade isolada. Validação estática e testes do bridge executados; compilação e Chromium pendentes.

## W7 — publicação automática (decisão do proprietário)
O workflow Pages da main recebe workflow_run completed do candidato WebAssembly da branch experimental. Somente push confiável com sucesso, artefato e SHA verificados, testes estáticos e Chromium aprovados pode publicar. Preserva o portal anterior em caso de falha e impede rollback automático; disparo manual permanece para recuperação e importação de evidências. Mudanças nos componentes, recursos, tokens, catálogo, docs e maturidade disparam nova candidata. Publicação experimental não implica aprovação visual ou release Android.

## W5 — navegação contextual acoplada (decisão do proprietário)
Em desktop (a partir de 1000 px), o menu contextual ocupa uma coluna própria entre o rail e o conteúdo; sem scrim, sem sobrepor o artigo. Cabeçalho medido por ResizeObserver, altura limitada à viewport dinâmica, rolagem independente e título fixo. Abrir por padrão nas seções contextuais em desktop, lembrar escolha durante navegação e manter a família do componente atual expandida. Em larguras menores, painel sobreposto com altura limitada e scrim. Testes reais Chromium: 1366×610, 1440×960, 1600×900, 1024×600, 800×600, 390×640; última entrada alcançável, navegação, Escape e ausência de overflow horizontal. Nenhuma alteração nas APIs Android ou Wasm.

## W3 — segunda expansão de APIs convencionais
19 candidatos adicionais (54/71): navegação avançada, campos, busca, range slider, tooltip, menus, diálogo, justificativa, sheet e scaffold adaptativo. Reutilização do Kotlin canônico, adaptador restrito de RangeSlider e substituição dos ícones Material provisórios pelos símbolos NOUS existentes. Modais abrem por ação explícita e estados são controlados pelo exemplo. Sem alterar Android, maturidade ou consumidores. Compilação, interação, capturas e paridade pendentes.

## W3 — componentes Organic Spatial
17 candidatos adicionais: registro de 71/71 APIs e exemplos Compose. Usa OrganicSpatialTheme, controles, políticas de materiais, papéis, movimento, navegação e padrões Kotlin canônicos. Adaptadores restritos: fallback de acabamento sólido original sem AGSL; fontes Serif/SansSerif temporárias no lugar dos recursos Android; haptics sem efeito no browser; capacidade Haze Balanced experimental e opaca por padrão. Nenhum shader Android é simulado nem se declara equivalência. A próxima validação deve verificar compilação, renderização em ambos os temas, gestos, sheets e transições; portabilidade de shaders e fontes e cobertura das 342 variantes ainda são pendências. Maturidade Android permanece independente e não é alterada. Nenhuma API Android modificada.

## W4 — materiais procedurais no Wasm
O bridge gera SpatialProceduralMaterials.kt a partir da fonte Android no mesmo SHA, preservando o programa AGSL/SkSL, os presets, o cálculo de uniforms e safeAlpha. Somente a execução RuntimeShader é substituída por WebShaderBackend.kt (Skiko RuntimeEffect / RuntimeShaderBuilder, conversão sRGB e asComposeShader). Um efeito compilado por documento; brush por tamanho/paleta via drawWithCache, com limite canônico de 1.500.000 pixels e fallback de gradiente original em falhas. Materiais opacos são independentes da óptica e da preferência de transparência; desligar texturas no espécime ou usar procedural=off mantém o fallback. SpatialSurface mostra 10 acabamentos procedurais reais (Paper 5, Porcelain 3, Graphite e Mineral) e Frost/Optical separados; estes últimos continuam sob política Haze, sem declarar refração aprovada. A CI candidata exige marcadores de desenho dos 10 acabamentos e diferença de pixels em claro/escuro contra fallback em Chromium antes de gerar o artefato publicável. Capturas e relatório são evidências privadas de CI, não PNGs públicos. Não implicam paridade Android nem desempenho aprovado; verificar GPU real, contraste e os mesmos acabamentos em dispositivo físico posteriormente. Fontes originais e háptica permanecem pendentes. Nenhum componente Android ou registro de maturidade foi alterado.

## P0 — correções de integração da evidência e bridge

Candidatas web [48874838758](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48874838758) e [48877192162](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877192162) falharam respectivamente na compilação do bridge (helper nousUnfocusedFieldBorder entrou no cabeçalho comum de três slices) e na referência estática (regex rejeitava dark-button-font130.png). Corrigido limite de origem canônica do slice de campos, teste compara o trecho completo e impede duplicação nos slices de seleção/instrumentos; validador aceita dígitos nos nomes mantendo verificação de hash. Corrigido também glob do coletor full que duplicaria os novos crops tipográficos na raiz e quebraria contagem 63. Testes bridge 2/2, bash -n e referência estática com 74 evidências/16 componentes/71 páginas passaram na VM temporária. Nenhuma mudança UI, shaders, layout, gatilhos ou maturidade. Compilação Wasm/Chromium e publicação Pages continuam dependentes da candidata automática. Matriz Android pós-correção pendente.


## R119 — volume direcional no botão e no slider
A comparação experimental B usa a face canônica compartilhada; a referência continua com o default A. Nenhum novo componente Web nem mudança de API. Validar a ponte, screenshots do candidato, legibilidade em ambos os temas e fallback antes de promover o acabamento.


## R120 — candidato de relevo G32
O desenho opt-in do interruptor permanece na fatia canônica de seleção. O estado público e o default da Reference continuam M02; a comparação é instrumentação Android. A ponte deve compilar sem nova API ou replicação HTML. Revisão visual e desempenho pendentes.


## R122 — contato G02
A fatia canônica inclui o candidato interno de pressão e a ponte háptica existente (no-op no Web). A Reference pública não seleciona o opt-in; não duplicar a pintura em HTML. Validar compilação e navegação Web, sem alegar equivalência física.


## R123 — instrumentos G30
A ponte canônica copia a fatia do slider e SpatialControls; candidato interno não ativado na Reference pública. Sem nova API ou shader; validar compilação e interação da Reference, sem inferir custo físico.


## R124 — coroa G30
A implementação experimental permanece no SpatialControls canônico, copiado pela ponte Web. O padrão público continua inalterado e o candidato é exercitado nas fixtures Android, sem replicação HTML. Validar build Web do SHA e evidência física separadamente.


## R125 — menu G27
NousSurfaces é copiado canonicamente pela ponte; candidato Popup opt-in, referência pública mantém DropdownMenu padrão. A validação Web precisa compilar a implementação e conservar equivalência canônica; evidência das janelas e foco permanece Android.


## R126 — morfismo G27
NousSurfaces canônico inclui molas Compose e outline arredondado, sem runtime JavaScript adicional. R125 e default preservados. Validar build da Reference e capturas nativas; não inferir 60/120 FPS a partir da galeria de PNGs.


## R129 — acabamento G27
A ponte copia NousSurfaces canônico, sem nova dependência. Candidato opt-in separado mantém R125/R128 e default; testar build Web do SHA, comparar capturas Android e validar comportamento de janela em dispositivo.
