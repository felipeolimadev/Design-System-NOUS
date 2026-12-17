## [R2.0 parallel-agent contract and visual review] — 2026-12-17

- Made `docs/COMPONENT-CONTRACTS.md` mandatory for family agents and reserved central theme/token/docs/catalog ownership for a single integrator; defined disjoint file scopes and explicit dependencies for #31/#32/#33/#45/#470/#471.
- Updated `AGENTS.md` to gate delegation on the validated R2.0 foundation and ten validation gates; family agents provide checkpoint evidence and changelog proposals rather than editing shared records concurrently.
- Corrected the stale Master Reference status in `ART-DIRECTION.md`; the original 1536×1024 PNG is present and its SHA-256 matches `MASTER-REFERENCE.md`.
- Moved `ProvideNousProductProfile` above `GlassStage` so the backdrop and overlay portal inherit the active profile; the lab now selects one product at a time on the same stage.
- Extended catalog visual review to capture all five product profiles in light/dark and verify shared row/field geometry plus the 48dp token. Combined theme+spacing dispatch, package-install diagnostics and one Monkey fallback are covered by 50 Python tests; Android captures remain pending.

## [R2.0 profile contract consistency] — 2026-12-17

- Tightened semantic foreground validation so all Material 3 `on*` roles remain opaque; translucency is reserved for composited surface/material roles.
- Corrected Material `bodyMedium` mapping to use regular body typography; `bodyStrong` remains an explicit emphasis role for contextual components.
- Added regression tests and clarified primitive/component token consumption for parallel family agents. Android profile capture remains pending; no delegation, consumer migration, Maven pin or publication is authorized by this candidate.

## [R2.0 profile foundation candidate] — 2026-12-17

- Introduced immutable `NousProductProfile` contracts for Hub, Orbit, Lens, Folio and Updates, including supported appearance modes, semantic palettes, accent policy, surface-material roles, a shared typography scale with consumer-injected families, content density and typed shared variant defaults.
- Added primitive → semantic → component token resolution with shared 4dp spacing/radius/icon scales, ordinal elevation levels 0–4, validated grid constraints and a hard 48dp minimum interaction target. Component tokens are derived from semantic roles; profile definitions do not contain component implementations or per-component hex values.
- Added pure `resolveNousTokens`, `ProvideNousProductProfile` and `NousTheme(profile, ...)`; legacy `NousThemeConfig`, old theme overloads and existing CompositionLocal APIs remain adapters.
- Added initial JVM tests, the five-profile catalogue specimen, system-font propagation across injected roles and the agent component contract with file ownership and parallel execution gates.
- No consumer, Maven pin, optical engine, dependency, APK, stable release or cross-product build changed. **Validation is pending**; this candidate must not be treated as delegation-ready until CI, ABI and visual review pass.

# Changelog

## Unreleased — Organic Editorial 2.0 development

- Added opt-in product themes, licensed Source Serif 4/Manrope, generated DTCG tokens and semantic statuses.
- Added adaptive navigation/scaffold, optical quality policy and new shared component families.
- Added NOUS Studio labs, original symbols, motion/haptics, unit and instrumentation fixtures.
- Added Guard CLI/Lint, independent Maven smoke, ABI comparison, API 29 feasibility and screenshot candidates.
- Added opt-in physical Macrobenchmark/BaselineProfile generator. Actual profile, golden approval and release validation remain required.


## 0.1.0 — initial source draft

- Reproduced light and dark palette, editorial type and baseline Haze optical parameters from Folio's liquid-glass branch.
- Added shared foundations, actions, navigation, surfaces, inputs, feedback, settings and layout patterns.
- Added catalog, proposed brand concepts, test sources and CI/publication workflows.
- Conservative opaque fallback; visual and build verification pending.

## NOUS — registro contínuo

<!-- NOUS-CHANGELOG-ENTRIES -->
- [catalog-search-back-priority-20261217] [main] **Correções:** Back do catálogo fecha a busca ativa e limpa o foco antes de navegar; BackHandler, GlassTopBar e Find usam a mesma prioridade. O gate cobre o botão persistente do TopBar, Back do sistema após IME e retorno do CreateDock pelo cabeçalho da família.

- [bars-search-back-gate-20261217] [main] **Correções:** O gate editorial/Bars aciona o botão Back do SearchBar uma única vez, sem duplicar com KEYCODE_BACK e sair do espécime; assertions de Previous/Next e retorno preservadas, com testes Python de regressão. Reexecução Android pendente.

- [frame-report-identity-integrity-20261217] [main] **Correções:** Callbacks sem identidade de frame continuam preservados nos CSVs brutos/canônicos, mas deixam de contaminar percentis, GPU P50, deadlines e distribuições por fase. Schema 2 recebe denominadores identificados e contagem explícita de exclusões; nenhuma política de renderização ou default é alterada.

- [artefact-consumer-appearance-014] [main] **Melhorias:** Expõe personalização opcional de tipografia, campo, ações, linhas e scrim em componentes contextuais; preserva os padrões existentes e demonstra a API no catálogo. Publicação experimental .14 sujeita aos gates de CI.
- [hybrid-changelog-v1] [main] **Melhorias:** O histórico de mudanças combina notas registradas pelos agentes e commits não documentados, organizado por categoria na release e no Updates.
- [manual-consumer-sync-v1] [main] **Melhorias:** A publicação do Design System deixa de disparar builds e alterações automáticas de dependência no Lens, Orbit e Folio; a atualização da biblioteca é escolhida em cada aplicativo.
- [reference-pages-bootstrap] [main] **Melhorias:** Registro manual do workflow de publicação do portal NOUS, com checkout exclusivo da branch experimental e sem alterações na biblioteca, consumidores ou disparos de builds Android.
- [reference-pages-web-candidate] [main] **Melhorias:** Workflow manual do NOUS Reference passa a aceitar uma build WebAssembly candidata aprovada no SHA exato da branch experimental e exige teste de carregamento em Chromium no caminho real do Pages antes de publicar. Mantida a opção de documentação estática, sem merge ou release estável.
- [reference-pages-pin-candidate-sha] [main] **Correções:** Publicação WebAssembly usa o checkout imutável do SHA da execução candidata aprovada, verificando repositório, branch, workflow, ancestralidade e manifesto. Evita falha por avanços concorrentes da branch experimental sem misturar versões. Teste Chromium continua obrigatório.
- [reference-pages-pin-browser-os] [main] **Correções:** Fixado Ubuntu 24.04 na validação do portal para compatibilidade com Playwright 1.56 após falha de instalação no Ubuntu 26.04 (run 48845133258). Artefato Wasm e geração das 71 páginas passaram; teste Chromium e publicação permanecem pendentes.
- [reference-pages-browser-locale] [main] **Correções:** Teste de carregamento Chromium usa localidades BCP 47 explícitas pt-BR e en-US após falha de Intl.Locale com en-US@posix. O mesmo artefato foi reproduzido em VM Ubuntu 24.04 ARM64, com falha na localidade inválida e inicialização correta nas duas válidas. Logs de console e erros por localidade passam a ser arquivados. Deploy ainda exige aprovação dos testes.
- [reference-inline-pages-validation] [main] **Melhorias:** Publicação pode aguardar uma execução candidata específica com limite e verificação de proveniência; valida as demonstrações Wasm embutidas por componente, pixels não vazios, abas, viewport móvel e tema antes do deploy. Evidência permanece em artefatos de CI.
- [reference-inline-test-sync] [main] **Correções:** Sincronizados testes das abas com hashchange e estado ativo, usando expectativas com retry em vez de verificações instantâneas. Verificação de tema aguarda o documento correto do iframe e usa locators que atravessam shadow DOM. O artefato 48848245555 foi testado na VM Ubuntu 24.04/Chromium 141 em pt-BR: oito previews não vazios, quatro abas, viewport móvel e alternância de tema aprovados. Deploy público ainda condicionado ao CI.
- [reference-editorial-dual-theme-qa] [main] **Melhorias:** A validação de publicação captura cada espécime real nos dois temas, aguardando o runtime correto e verificando renderização não vazia. Evidências permanecem somente nos artefatos de CI; não substituem revisão visual humana.
- [reference-auto-pages] [main] **Melhorias:** Publicação automática do NOUS Reference após sucesso da CI WebAssembly de pushes da branch experimental, com verificação de origem, SHA, testes Chromium e proteção contra regressão para versões anteriores. Disparo manual preservado para recuperação e evidências.

- [artefact-foundation-001] [experiment/artefact-foundation] **Novidades:** Nova base experimental do NOUS extraída do Artefact, com motor Backdrop, camada Glass, tema, componentes compartilhados, catálogo inicial e atribuições originais. Compilação e validação visual ainda pendentes.
- [artefact-foundation-002] [experiment/artefact-foundation] **Novidades:** Extração adicional de barras, ferramentas secundárias, busca, cards empilhados, ondas de áudio e glifos reutilizáveis, mantendo os efeitos originais.
- [artefact-foundation-003] [experiment/artefact-foundation] **Correções:** Validação CI usa SDK Manager pré-instalado, evitando falha da ação setup-android ao buscar o pacote legado tools.
- [artefact-foundation-004] [experiment/artefact-foundation] **Correções:** Restauração da configuração de SDK usada pelo NOUS, com instalação apenas de platform-tools e fallback para API 37.0.
- [artefact-foundation-005] [experiment/artefact-foundation] **Novidades:** Extração do dock animado, barras completas, cards de notas/listas/voz, seletores de aparência, cabeçalhos, estados vazios e controles de edição; catálogo ampliado em quatro abas. Licenças incluídas também nos assets da biblioteca.
- [artefact-foundation-006] [experiment/artefact-foundation] **Melhorias:** Configuração de publicação Maven experimental imutável para integração do Folio, sem publicar versão estável ou alterar a implementação visual validada.
- [artefact-foundation-007] [experiment/artefact-foundation] **Melhorias:** GlassTabs aceita cores de seleção e descrição acessível independentes do rótulo; GlassDialog, GlassSheet e GlassTextField aceitam configuração de cor e estado do consumidor. Mantidos os defaults visuais do Artefact.
- [artefact-foundation-008] [experiment/artefact-foundation] **Melhorias:** GlassPill aceita shape configurável, preservando a cápsula original por padrão e aplicando a forma escolhida diretamente ao motor de vidro, refração, borda e interação.
- [artefact-foundation-009] [experiment/artefact-foundation] **Design:** Perfil opcional OverlayMaterial para menus, diálogos, sheets e morphs, com cor, opacidade, seleção, borda, raio e desfoque definidos pelo consumidor. Defaults Artefact preservados. Alteração local aguardando autorização de compilação.
- [artefact-foundation-010] [experiment/artefact-foundation] **Design:** GlassTextField aceita containerColor para integração transparente em barras de busca, preservando o preenchimento padrão dos campos independentes. Sem compilação.
- [artefact-foundation-011] [experiment/artefact-foundation] **Melhorias:** GlassTabs aceita desfoque e lente de repouso do indicador de seleção; GlassStyle controla separadamente a intensidade do contorno adaptativo e do reflexo óptico. Defaults existentes preservados.
- [artefact-foundation-012] [experiment/artefact-foundation] **Melhorias:** GlassContour permite alternar reflexo direcional, ambiente, uniforme ou ausente. Aplicação no motor Backdrop, abas, superfícies e transição líquida; preferência persistida.
- [artefact-foundation-013] [experiment/artefact-foundation] **Melhorias:** OverlayMaterial permite raios independentes para menus, diálogos e sheets, e cantos contínuos opcionais em diálogo de geometria estável. Defaults anteriores mantidos.
- [artefact-foundation-014] [experiment/artefact-foundation] **Desempenho:** Cache de dependências e tarefas Gradle nas validações e publicações experimentais. A publicação Maven agora reage a mudanças dos arquivos de versão/build dos módulos, evitando republicar coordenadas imutáveis em ajustes apenas de CI.
- [artefact-foundation-015] [experiment/artefact-foundation] **Desempenho:** Perfis opt-in Quality, Adaptive e Performance, cache aquecido em períodos ociosos, limitação de atualizações de posição durante movimento e ajuste de custo óptico por orçamento de frame com histerese. Preservados materiais, contornos e redução de transparência. Testes unitários de política adicionados; desempenho físico ainda não medido.
- [artefact-foundation-016] [experiment/artefact-foundation] **Design:** GlassTabs aceita revelação contínua dos rótulos, mantendo a mesma composição e as duas camadas ópticas durante mudanças de altura. Rótulos de acessibilidade preservados e largura atualizada para o gesto do seletor.
- [artefact-foundation-017] [experiment/artefact-foundation] **Design:** Outfit cobre toda a escala Material; FrauncesText e FrauncesDisplay expõem pesos variáveis e tamanhos ópticos para produtos editoriais. Override de fonte institucional opt-in, preservando o padrão dos outros consumidores.

- [artefact-perf-stage-001] [experiment/artefact-foundation] **Desempenho:** Reaproveitamento experimental da gravação da camada principal da cena no desenho visível e backdrop, sem alterar parâmetros ópticos. Validação física e comparação de desempenho pendentes.

- [artefact-perf-invalidation-001] [experiment/artefact-foundation] **Desempenho:** Evita reconstruir efeitos ópticos quando só mudam callbacks de desenho, conserva cache de contorno e remove observação de movimento sem efeito no perfil Qualidade. Validação pendente.

- [artefact-perf-effects-001] [experiment/artefact-foundation] **Desempenho:** Reutiliza efeitos nativos de cor, desfoque e refração por parâmetros exatos e entrada, com cache limitado por nó e sem simplificar o perfil Qualidade. Validação pendente.

- [artefact-perf-effect-assignment-001] [experiment/artefact-foundation] **Desempenho:** Evita recriar o adaptador Compose e atribuir novamente um efeito nativo idêntico à camada gráfica. Validação pendente.

- [artefact-optical-review-001] [experiment/artefact-foundation] **Desempenho:** Acrescenta comparação manual de catálogos Android de referência e candidato, com temas claro/escuro, rolagem, diálogo e traces Perfetto; sem publicação de pacote ou release.

- [artefact-optical-review-002] [experiment/artefact-foundation] **Correções:** Integra a opção de revisão óptica ao workflow de validação já registrado no GitHub Actions; mede a aba Controls, com conteúdo rolável.

- [artefact-optical-review-003] [experiment/artefact-foundation] **Correções:** Valida a abertura do catálogo na aba padrão, aguarda conteúdo acessível, dispensa a navegação frágil por Bars e preserva capturas, estado da atividade e logcat em falhas; evita recompilar somente por mudanças no script de revisão.

- [artefact-optical-review-004] [experiment/artefact-foundation] **Correções:** Evita interferência do Pixel Launcher observada no run 49529967074 usando emulador AOSP offline; reconhece e fecha somente o ANR de launcher identificado, preservando evidências e falhas do catálogo.

- [artefact-optical-review-005] [experiment/artefact-foundation] **Correções:** Trata a árvore nula do UiAutomator registrada no run 49536115688 com tentativas limitadas e remoção de XML antigo; aguarda foco e composição inicial, registra falhas do sistema e testa a recuperação sem emulador.

- [artefact-performance-lab-001] [experiment/artefact-foundation] **Novidades:** Adiciona coleta manual limitada de frames, GPU, memória, GC, temperatura, contadores ópticos e trace do sistema opcional; três experimentos independentes desligados por padrão. Exportação ZIP local. Validação pendente.

- [artefact-performance-lab-package-001] [experiment/artefact-foundation] **Novidades:** Prepara pacote experimental imutável .11 com Performance Lab e opções ópticas desativadas por padrão; gravação limitada a 60 segundos e exportação manual.

- [artefact-performance-lab-schema2] [experiment/artefact-foundation] **Correções:** Registra identidade VSync dos frames e callbacks brutos, deduplica por identidade e separa prazos contraditórios; acrescenta fases de CPU e testes da sumarização. Pacote experimental .12.
- [nous-artefact-credits-001] [experiment/artefact-foundation] **Melhorias:** Catálogo Style → Sobre → Licenças e créditos, inventário de bibliotecas, código reaproveitado, ícones e seis fontes, com licenças integrais offline e atribuições no README.

- [nous-main-artefact-transition-001] [main] **Novidades:** Promove a fundação Artefact à main e arquiva Organic Spatial. Adapta validação, publicação Maven e catálogo assinado, preservando IDs e o canal histórico; Reference provisória documenta a nova fundação. Aprovação física e versão estável pendentes.

- [nous-reference-deploy-transition-002] [main] **Correções:** Separa upload e deploy do índice Reference e restaura a versão de upload comprovada no fluxo anterior após falha de descoberta do artefato no primeiro run.

- [nous-consumer-main-contract-001] [main] **Melhorias:** Define o contrato oficial para Hub, Orbit, Lens, Folio e Updates consumirem a main por versões Maven imutáveis, com proveniência verificável, pins manuais e sem builds cruzados automáticos.

- [nous-refactor-r0-001] [main] **Melhorias:** Registra baseline .14, inventário lexical, roadmap e protocolo de refatoração; adiciona workflow manual de captura Android do catálogo assinado por SHA, sem build ou publicação, com evidências claro/escuro. Capturas pendentes de execução. Nenhum código visual, motor ou consumidor alterado.

- [nous-refactor-r0-002] [main] **Melhorias:** Extrai baseline de assinaturas JVM do AAR .14 validado, registra hash e inventário compilado, testa a comparação e prepara relatório informativo de diferenças no CI. Não declara compatibilidade Kotlin/ABI completa nem altera código visual.

- [nous-perf-engineering-001] [main] **Desempenho:** Integra a missão óptica R3/R4 e registra baseline visual .14; instrumenta registros de stage/backdrop/exportação, dimensões solicitadas, tempos inclusivos de registro/atualização de efeitos/compilação de shaders, e P90 no Performance Lab schema 2. Prepara versão pareada .15 e teste de P90. Efeitos e defaults preservados; CI e validação física pendentes.

- [nous-perf-engineering-002] [main] **Desempenho:** Separa criação nativa de RenderEffect, atribuição a camada e atualização de uniforms no diagnóstico opt-in; acrescenta testes de contadores e baseline JVM do Backdrop .15. Prepara .16 pareada sem alterar parâmetros ópticos ou consumidores. CI pendente.

- [nous-perf-engineering-003] [main] **Desempenho:** Implementa API experimental de reuso de registro óptico dentro da mesma operação draw para exportação simples, fallback por geometria/densidade e contador específico; adiciona Optical export lab e opção de captura A/B. Mantém APIs anteriores e comportamento padrão; versão candidata .17, CI e avaliação A/B pendentes.

- [nous-foundation-r1-001] [main] **Melhorias:** Adiciona configuração semântica opt-in para formas, cores e tipografia de ações, cards e campos, com bridge para aparência contextual legada; demonstra dois escopos no Theme foundation lab e prepara testes/preview. Versão candidata .18; sem migração de consumidores ou alterações ópticas.

- [nous-export-lab-review-001] [main] **Correções:** Registra A/B de exportação .17 (24→16 registros por tema, região de lente idêntica no estado capturado), corrige contraste do fundo do laboratório escuro. Sem mudança da biblioteca ou ganho físico alegado.

- [nous-perf-engineering-004] [main] **Correções:** Cache de programas AGSL passa a identificar nome e fonte exatos, limitar retenção a 16 entradas LRU por thread e evitar compartilhamento de instâncias entre threads pelo cache. Quatro testes de identidade, reuso, expulsão e falha de criação. Versão candidata .19; sem alterar shaders, uniforms ou perfis. CI pendente.

- [nous-foundation-r1-002] [main] **Melhorias:** Adiciona papéis tipográficos editoriais e resolver semântico para textos, integra ao bridge contextual sem substituir APIs .18; refina tipografia dos espécimes e corrige contraste das barras de sistema nos laboratórios. Registra evidência visual .18 e validação .19; .20 candidata com CI pendente.

- [nous-perf-engineering-005] [main] **Melhorias:** Laboratório A/B de invalidação de efeitos com fases de wash e blur, contadores e checks isolados; fortalece diagnóstico e recuperação de ANR externo nas capturas. Sete testes Python aprovados; compilação do catálogo e comparação Android pendentes. Bibliotecas .20 intactas.

- [nous-perf-engineering-006] [main] **Melhorias:** Host experimental de pressão óptica por deadline HWUI real, identidade de frame e histerese, sem alterar host nominal existente. Cinco testes preparados; corrige recuperação do ANR Quickstep identificado no emulador. Versão pareada .21 candidata; CI e A/B pendentes.

- [nous-perf-engineering-007] [main] **Melhorias:** Registra A/B de invalidação seletiva e exportação aprovados; acrescenta percentis e sinais de pressão por fase no relatório offline, observação opt-in de qualidade e laboratório de perfis com scroll real. Versão pareada .22 candidata; CI e previews pendentes. Defaults e consumidores preservados.

- [nous-perf-engineering-008] [main] **Melhorias:** Candidato de resolução óptica explícita para blur clamp em LayerBackdrop, quatro escalas, raio compensado e conteúdo nativo. Adiciona contadores de área e laboratório de comparação; versão pareada .23 candidata. Sem ativação por perfil ou migração de consumidor. CI, capturas e ganho físico pendentes.

- [nous-perf-engineering-009] [main] **Melhorias:** Adiciona política térmica opt-in para Adaptive, recuperação com histerese, sinal independente de deadlines e diagnóstico no laboratório; registra validação dos perfis .22 e publicação .23. Versão pareada .24 candidata; CI e validação física pendentes. Nenhum consumidor alterado.

- [nous-perf-engineering-010] [main] **Melhorias:** Registra validação do fosco em quatro escalas e acrescenta candidato explícito de lente não dispersiva em raster reduzido, com compensação de uniforms e laboratório dedicado. Versão pareada .25 candidata, CI e review pendentes; sem ativação por perfil ou mudança de consumidores.

- [nous-perf-engineering-011] [main] **Melhorias:** Introduz quatro materiais semânticos explícitos, caminhos não ópticos e fallback opaco prioritário, laboratório de comparação e testes de resolução de papel. Versão pareada .26 candidata; CI e previews pendentes. Registra publicação .25 e review térmico .24; sem migrar consumidores.

- [nous-perf-engineering-012] [main] **Melhorias:** Registra evidência da lente reduzida, preserva escala integral por padrão e acrescenta candidato opt-in que evita a captura tonal redundante de GlassTabs somente com seleção totalmente opaca. Laboratório A/B, teste de elegibilidade e verificações de semântica preparados. Versão pareada .27 candidata; CI e previews pendentes.

- [nous-perf-engineering-013] [main] **Correções:** Impede duplicação de onGone no fechamento de morph líquido e retangular, com quatro testes de ciclo de vida e laboratório de portal real. Registra evidência dos materiais semânticos e publicação .27. Versão pareada .28 candidata; CI e revisão Android pendentes.

- [nous-catalog-review-002] [main] **Correções:** Corrige import do laboratório Morph e interpretação dos nós virtuais de acessibilidade das abas; adiciona quatro testes do verificador, valida seleção após toque e salva contadores antes do gate. Bibliotecas .28 permanecem imutáveis; novo APK e reviews pendentes.

- [nous-perf-engineering-014] [main] **Melhorias:** Instrumenta as fontes ópticas das camadas do GlassTabs e a decoração tonal opaca, adiciona teste de contagem e repete benchmark contrabalançado com área e duração de registro. Documenta reprovação do A/B .27 e preserva opt-in. Versão pareada .29 candidata, CI pendente.

- [nous-catalog-review-003] [main] **Correções:** Recupera ANR externo do launcher confirmado por janela ativa quando dump não traz foco, preserva diagnósticos e rejeita ANR do catálogo. Registra CI/Maven .29 aprovados e review morph bloqueado. Bibliotecas permanecem imutáveis.

- [nous-perf-engineering-015] [main] **Melhorias:** Adiciona variante explícita de dispersão cromática em raster reduzido, preservando limiares lógicos de 1/3/7 amostras, testes e laboratório de quatro escalas. Registra ciclo de vida morph aprovado e reprovação de performance Tabs .29. Versão pareada .30 candidata; CI e previews pendentes.

- [nous-catalog-review-004] [main] **Melhorias:** Acrescenta ao benchmark GlassTabs métricas de FrameMetrics deduplicadas e taxas por frame válido, com validação conservadora do denominador e três testes Python. Mantém gate anterior e versões Maven .30 imutáveis.

- [nous-foundation-004] [main] **Melhorias:** Acrescenta espaçamento semântico independente de linha e campo, mínimos de altura opcionais e demonstração de ritmos distintos no catálogo, mantendo defaults e APIs existentes. Registra evidência de dispersão .30 e execução do benchmark normalizado. Versão pareada .31 candidata, CI e previews pendentes.

- [nous-motion-001] [main] **Melhorias:** Adiciona política semântica de movimento reduzido para morphing, respeitando a remoção de animações do Android, com endpoints diretos e preservação do ciclo de vida. Testes e laboratório preparados. Registra comparação normalizada Tabs e publicação .31. Versão pareada .32 candidata, CI pendente.

- [nous-motion-002] [main] **Correções:** Impede interação antecipada das linhas durante a transição de morph, protege ação de switch e escolha do corpo, preserva medição e shaders. Adiciona testes e cenário de switch, corrige contraste de ícones apenas na fixture de tema escuro. Registra aprovação .32 e espaçamento .31. Versão pareada .33 candidata; CI e previews pendentes.

- [nous-foundation-005] [main] **Melhorias:** Separa cores semânticas de ícones de linha, foco, ações destrutivas e erro de campo, preservando escolhas explícitas e defaults existentes; acrescenta testes e laboratório de foco e feedback. Registra publicação .33 e ciclo de vida reduzido aprovado. Versão pareada .34 candidata; CI e previews pendentes.

- [nous-foundation-006] [main] **Melhorias:** Separa cores semânticas de seleção e ajuste em switches, rádios, ticks e sliders, preservando defaults e overrides explícitos. Inclui testes e laboratório de estados independentes. Registra publicação .34 e reviews .33 aprovados. Versão pareada .35 candidata; CI e previews pendentes.

- [nous-catalog-review-005] [main] **Correções:** Valida foco de feedback por navegação de teclado em vez de toque, exige alvo focado real e ativa a linha por ENTER. Adiciona três testes do harness e registra CI/Maven .35. Sem alteração das bibliotecas imutáveis.

- [nous-accessibility-001] [main] **Correções:** Expõe seleção do radio e semântica de intervalo/ajuste do slider, limita solicitações de acessibilidade válidas e preserva interação visual. Acrescenta testes e review de seleção/arraste. Registra aprovação de feedback .34 e seleção .35. Versão pareada .36 candidata; CI pendente.

- [nous-accessibility-002] [main] **Melhorias:** Permite focar e ajustar GlassSlider por teclado com passo de 5%, espelhamento horizontal em RTL, limites e ring semântico. Preserva gestos e defaults; adiciona três testes JVM e review de teclado. Registra publicação .36. Versão pareada .37 candidata; CI e previews pendentes.

- [nous-catalog-review-006] [main] **Correções:** Reconhece papel e rótulo de radio em irmãos virtuais co-localizados com estado no pai focável, valida bounds e rejeita ambiguidade. Três testes adicionais; registra publicação .37 e repetição do review .36. Sem novo Maven.

- [nous-accessibility-003] [main] **Melhorias:** Acrescenta foco de teclado e ativação do GlassToggle com gate de press/release, cancelamento por perda de foco, ring semântico e preservação do gesto óptico. Testes JVM e review preparados; registra seleção/arraste .36 e teclado .37 aprovados. Versão pareada .38 candidata, CI pendente.

- [nous-catalog-review-007] [main] **Testes:** Acrescenta regressão de arraste do GlassToggle nos dois sentidos, toque e estado semântico, com coordenadas derivadas dos bounds da fixture e dois testes Python. Registra publicação .38 e reviews de teclado/morph; sem novo Maven.

- [nous-accessibility-004] [main] **Correções:** Resolve soltura do GlassToggle pelo deslocamento acumulado do gesto, não pelo alvo assíncrono da animação. Preserva limiar, toque, callbacks e spring; três testes preparados. Registra teclado/morph .38 aprovados e arraste reprovado, baseline .37 em validação. Versão pareada .39 candidata.

- [nous-reference-001] [main] **Documentação:** Reestrutura a Reference web por famílias, busca e escopos semânticos, com links versionados de evidência, limites explícitos e layout responsivo claro/escuro. Adiciona gate de browser e screenshots da referência documental. Registra publicação .39 e baseline de arraste .37 reprovada. Sem novo Maven, WASM ou mudanças em consumidores.

- Evidência posterior: review de arraste .39 49695734848 reprovado; correção candidata ainda não aprovada. Os demais reviews permanecem pendentes.

- [nous-catalog-review-008] [main] **Diagnóstico:** Instrumentação opt-in somente no catálogo para investigar entrega de eventos, deslocamentos Compose, consumo e callback do switch. Mantém gate de arraste e bibliotecas .39 imutáveis. Registra teclado/morph .39 aprovados e Reference Pages publicada.

- [nous-reference-002] [main] **Melhorias:** Organiza os 13 laboratórios nativos da aba Style por fundação, engenharia óptica e movimento/interação, com descrições e navegação do Design System. Acrescenta review de alcance e abertura real. Registra CI do catálogo instrumentado e execução do trace. Sem novo Maven.

- [nous-accessibility-005] [main] **Correções:** Aplica o deslocamento horizontal do evento UP antes da decisão de GlassToggle, após trace confirmar descarte de 74,43 de 81px. Cancela sem commit e mantém motor compartilhado, efeitos e APIs. Três testes de replay preparados. Versão pareada .40 candidata, CI e reviews pendentes.

- [nous-catalog-review-009] [main] **Correções:** Reutiliza inicialização com recuperação estrita de ANR externo no review de diretório, após bloqueio Quickstep confirmado. Preserva gates e APK original. Registra publicação .40 e execução dos três reviews de regressão. Sem novo Maven.

- [nous-catalog-review-010] [main] **Validação:** Registra arraste, teclado e morph .40 aprovados, atualiza Reference para evidências e coordenadas .40, corrige verificação do cabeçalho real do catálogo e adiciona teste de launch sem extra. Sem novo Maven.

- [nous-reference-003] [main] **Melhorias:** Separa os laboratórios da longa página Style em diretório nativo de três famílias com entrada direta e retorno, reduzindo dependência de rolagem. Registra evidência parcial e reprovação do roteiro anterior. Verificador exige alcance de todos os 13 rótulos por seleção de família e abertura real. Sem novo Maven.

- [nous-wasm-probe-001] [main] **Engenharia:** Prepara prova isolada Kotlin/Wasm de sete arquivos reais da fundação, com quatro testes no Chromium e CI separado. Não altera código Android, Maven, publicação Pages ou consumidores. Registra CI do diretório aprovado e review disparado.

- [nous-wasm-probe-002] [main] **Engenharia:** Extrai o desenho existente de GlassTick para primitiva compartilhada, preservando wrapper Android, e prepara prova visual Compose/Wasm com cliques e screenshots nos dois temas. Registra contratos WASM e diretório aprovados. Versão pareada .41 candidata; CI e preview pendentes.

- [nous-wasm-probe-003] [main] **Correções:** Compara pixels do GlassTick WASM fora do estado hover sem relaxar gate; registra publicação .41 e evidência parcial de clique real. Refina contraste de ícones e barras do diretório nativo. Sem novo Maven ou alterações de consumidores.

- [nous-wasm-probe-004] [main] **Melhorias:** Integra exemplo GlassTick Compose/Wasm sob demanda na Reference .41, com build e testes de distribuição e subpath desktop/mobile antes de publicar. Registra validação WASM e Android .41 e recaptura do contraste. Sem alteração de biblioteca ou consumidores.

- [nous-wasm-probe-005] [main] **Engenharia:** Compartilha desenho de GlassRadio sem mudar wrapper Android, acrescenta escolhas exclusivas ao exemplo Compose/Wasm e gates de interação standalone/embedded. Registra Reference .41 publicada e recaptura do diretório aprovada. Versão pareada .42 candidata; CI e previews pendentes.

- [nous-wasm-optics-001] [main] **Engenharia:** Registra .42 publicada e Reference interativa aprovada, atualiza coordenadas e prepara prova isolada de compilação dos shaders originais por Skiko/Wasm, com contrato de raster software. CI pendente; nenhum novo Maven ou consumidor alterado.

- [nous-wasm-optics-002] [main] **Correções:** Substitui acesso interno a awaitSkiko pelo callback público de inicialização no teste óptico, sem alterar shader ou critérios. Registra regressão Android .42 e Reference aprovadas; prova óptica ainda pendente. Sem novo Maven.

- [nous-wasm-optics-003] [main] **Engenharia:** Registra execução SkSL original aprovada no raster WASM e prepara prova visual Compose com fonte procedural mutável, refração e dispersão, comparação de pixels e capturas. Preserva teste anterior, módulos Android e consumidores; CI visual pendente.

- [nous-wasm-optics-004] [main] **Correções:** Adapta Shader do Skia ao wrapper Compose 1.11.1 na prova visual WASM, após erro de tipo confirmado. Preserva shaders, teste raster e gates de captura. Sem novo Maven ou consumidor.

- [nous-wasm-optics-005] [main] **Engenharia:** Registra prova visual dos shaders originais aprovada e prepara espécime de captura explícita de conteúdo Compose via GraphicsLayer, com imagem filha dos efeitos, gates de recaptura e restauração. Não é backend em tempo real; CI pendente, sem novo Maven ou consumidores.

- [nous-wasm-optics-006] [main] **Correções:** Separa fidelidade da captura e invariância do shader com painel de imagem capturada sem efeito; mantém igualdade exata do núcleo óptico, mede diferenças live/snapshot e inclui referência nos gates de recaptura. Registra reprovação inicial. Sem novo Maven.

- [nous-wasm-optics-007] [main] **Engenharia:** Registra captura óptica aprovada e acrescenta comparação experimental de replay em Skia Surface raster com snapshot direto versus bitmap Compose. Preserva shaders, gates e consumidores. Sem novo Maven; CI pendente.

- [nous-wasm-optics-008] [main] **Engenharia:** Registra A/B raster aprovado e prepara reuso opt-in de dois programas ópticos imutáveis por tela, com builders independentes e comparação isolada de pixels e chamadas de compilação. Sem novo Maven ou consumidores.

- [nous-wasm-optics-009] [main] **Engenharia:** Registra A/B de cache óptico aprovado e prepara captura automática opt-in por revisão explícita, aguardando recording correspondente e sem refresh periódico. Gates de repouso, desativação e pixels; manual preservado. Sem novo Maven ou consumidores.

- [nous-wasm-optics-010] [main] **Engenharia:** Registra atualização por revisão aprovada e prepara prova isolada de lente posicionada sobre snapshot existente, adaptador de coordenadas, reuso de programas e gates de alinhamento e ausência de recaptura. Sem novo Maven ou consumidores.

- [nous-wasm-optics-011] [main] **Engenharia:** Registra lente posicionada aprovada e prepara A/B de reuso opt-in do programa de adaptação de coordenadas, com ownership independente, contagem separada e igualdade dos painéis. Sem novo Maven ou consumidores.

- [nous-wasm-optics-012] [main] **Engenharia:** Registra cache de coordenadas aprovado e acrescenta arraste horizontal real na lente experimental com cache, contadores de trabalho e gates de posições intermediárias, restauração e repouso. Sem novo Maven ou consumidores.

- [nous-wasm-optics-013] [main] **Engenharia:** Registra arraste aprovado e prepara reuso opt-in de três builders por snapshot, com shaders independentes por posição, teste de imutabilidade e comparação de gestos. Sem novo Maven ou consumidores.

- [nous-wasm-optics-014] [main] **Correções:** Compartilha o sinal de inicialização Skiko entre testes WASM após timeout assíncrono no segundo teste. Preserva timeout, validação de imutabilidade e comparação visual; causa ainda sujeita à confirmação. Sem novo Maven ou consumidores.

- [nous-wasm-optics-015] [main] **Testes:** Registra segundo timeout do teste de builders; limita raster ao extent efetivo da lente, acrescenta logs e comparação não-vacuosa e define orçamento de 15s no harness. Sem alterar shaders ou implementação produtiva; repetição pendente.

- [nous-wasm-optics-016] [main] **Correções:** Registra contratos raster dos builders aprovados e reorganiza os três controles do laboratório na mesma linha para evitar resize antes do clique de ativação. Preserva gates de interação e pixels. Sem novo Maven.

- [nous-wasm-optics-017] [main] **Engenharia:** Registra A/B de builders aprovado e instrumenta duração síncrona da construção por posição, com amostras brutas, percentis e contagem de zeros, preservando gates e sem alegar desempenho GPU. Sem novo Maven ou consumidores.

- [nous-wasm-optics-018] [main] **Engenharia:** Registra telemetria óptica aprovada e prepara benchmark observacional pareado em lotes com ordem alternada, aquecimento e descarte, contadores e exportação JSON. Não altera motor, shaders ou gates visuais. Sem novo Maven ou consumidores.

- [nous-wasm-optics-019] [main] **Engenharia:** Registra benchmark pareado aprovado e prepara diagnóstico do backend gráfico efetivamente utilizado pelo navegador, com observação de contextos existentes e capturas verificadas, controle sem GPU e metadados separados. Sem novo Maven ou consumidores.

- [nous-wasm-optics-020] [main] **Engenharia:** Registra backend WebGL2/SwiftShader confirmado e limitações da API Skiko instalada; prepara fonte Picture shader a partir da camada Compose, sem snapshot de imagem explícito, preservando métodos e gates anteriores. Sem novo Maven ou consumidores.

- [nous-wasm-optics-021] [main] **Diagnóstico:** Registra reprovação do Picture Shader e adiciona replay direto e controle nativo para localizar a perda de conteúdo, com métricas antes do gate de fidelidade preservado. Sem novo Maven ou consumidores.

- [nous-wasm-optics-022] [main] **Correções:** Isola incompatibilidade Picture-as-shader confirmada, retira candidato do seletor normal e mantém diagnóstico explícito com gate estrito. Suite regular reporta experimento não executado, preserva regressões anteriores e não promove caminho reprovado. Sem novo Maven.

- [nous-reference-004] [main] **Acessibilidade e documentação:** Registra regressão óptica aprovada após quarentena, corrige referências .42 e prepara semântica de checkbox e foco visível no espécime WASM de seleção, com testes de teclado e capturas. Sem alteração Android ou Maven.

- [nous-reference-005] [main] **Testes:** Corrige falso negativo na validação de seleção por teclado sob tonalidade de foco do Compose. Compara os glyphs sem foco após navegação real, mantém capturas focadas e thresholds e preserva diagnóstico em falhas Pages. Sem mudança de componente, Android ou Maven.

- [artefact.43] [main] **Reference:** Extrai a trilha original do GlassSlider para desenho compartilhável, preservando o wrapper óptico Android e acrescentando espécime web de ajuste por toque/setas, gates de extensão e integração. Mantém .42 como base verificada até publicação .43; sem migração de consumidores.

- [nous-reference-006] [main] **Reference:** Registra .43 publicada e trilha compartilhada validada. Acrescenta espécime web de ajuste com polegar opaco próprio e arraste, gates de posição, limites e capturas; não altera Android ou Maven e não afirma paridade óptica.

- [nous-reference-007] [main] **Interação:** Registra arraste web e regressão Android .43 aprovados; refina pega do polegar para preservar o ponto de contato e acrescenta testes de ausência de salto, deslocamento proporcional e reversão. Sem mudança Android/Maven.

- [artefact.44] [main] **Reference:** Registra refinamento de pega aprovado e extrai trilha original do GlassToggle para compartilhamento com WASM, preservando wrapper e óptica Android. Exemplo web de toque/teclado com polegar opaco e testes responsivos; CI pendente, sem migração de consumidores.

- [nous-reference-008] [main] **Interação:** Registra .44 publicada e switch WASM validado; acrescenta candidato de arraste web com resolução compartilhada, progresso direto e testes de movimento/reversão/vertical. Sem alteração Android ou Maven.

- [nous-reference-009] [main] **Testes:** Registra regressão Android .44 aprovada e corrige falso negativo de cor no gate intermediário de arraste web do switch, preservando geometria, contraste, limites e testes finais. Validado offline com capturas reais; CI completo pendente. Sem mudança Android/Maven.

- [artefact.45] [main] **Reference:** Registra gesto do switch aprovado e extrai indicador morphing original do GlassLoader para uso compartilhado, mantendo wrapper óptico Android. Espécime web independente com início/parada, fallback estático e gates visuais. CI pendente; sem migração de consumidores.

- [nous-reference-010] [main] **Compatibilidade:** Registra .45 Android/Maven aprovados e falha Expressive no WASM. Fixa Material3 1.11.0-alpha07 exclusivamente no spike web após inspeção das APIs publicadas, preservando indicador e testes; compatibilidade ainda pendente. Sem alterar artefatos Android ou consumidores.

- [nous-reference-011] [main] **Documentação e validação:** Registra compatibilidade Expressive aprovada no laboratório WASM, regressão dos controles e evidências de movimento/parada/reduzido. Corrige coordenadas .45 e registra bloqueio temporário Maven Central no Pages; novo CI mantém todos gates. Sem alteração Android ou consumidores.

- [nous-reference-012] [main] **Acessibilidade:** Registra publicação da Reference e regressão Android .45 aprovadas; prepara observação de movimento reduzido durante carregamento com listener por montagem e descarte, testes sem recarregar e repouso. Sem mudança Android/Maven.

- [artefact.46] [main] **Reference:** Registra preferência dinâmica de movimento aprovada e extrai estrutura original do GlassToast para WASM, preservando wrapper Android. Espécime opaco com ação opcional, expiração e gates de interação; CI pendente, sem migração de consumidores.

- [nous-reference-013] [main] **Acessibilidade:** Registra .46 publicada e Toast WASM validado; prepara suspensão de expiração durante foco da ação e restauração do foco, com novo prazo após blur e testes de teclado. Atualiza coordenadas .46. Sem alteração Android/Maven ou consumidores.

- [artefact.47] [main] **Reference:** Registra Toast acessível aprovado e prepara compartilhamento dos filhos visuais do GlassTabs com espécime web independente, cápsula opaca e testes de navegação. Preserva Android óptico e não migra consumidores; CI pendente.

- [nous-reference-014] [main] **Validação:** Registra .47 Android/Maven aprovados e prepara revisão funcional isolada de GlassTabs no APK exato, sem executar ou aprovar experimento de otimização óptica. Sem novo Maven ou consumidores.

- [nous-reference-015] [main] **Navegação:** Registra .47 e regressão óptica Android aprovadas, corrige documentação e prepara navegação direcional com transferência de foco, atalhos e testes de retargeting e movimento reduzido na Reference. Sem alterar Android/Maven ou consumidores.

- [nous-reference-016] [main] **Navegação:** Registra navegação direcional aprovada e prepara recorte arredondado do foco e arraste relativo da cápsula web, com gates visuais e de estado. Sem alteração Android/Maven ou consumidores.

- [nous-reference-017] [main] **Reference:** Unifica montagem/desmontagem lazy de seleção, feedback e navegação; encerra contexto WASM ao ocultar por busca, preserva estado dos exemplos que continuam visíveis. Testes integrados de ciclo de vida preparados. Sem alteração Android/Maven ou consumidores.

- [nous-reference-018] [main] **Validação:** Registra falha de reconhecimento do fill pressionado do GlassTabs e corrige o comparador com variantes discretas e replay de capturas reais. Preserva todos gates e implementação do gesto. Sem Android/Maven/consumidores.

- [nous-reference-019] [main] **Navegação:** Registra arraste aprovado e lifecycle integrado aprovado na build Pages; prepara feedback visual único na cápsula em movimento, sem duplicar contorno de foco, com novos gates. Sem Android/Maven ou consumidores.

- [nous-reference-020] [main] **CI:** Separa os gates de navegador em etapas independentes para preservar evidências de todas as famílias mesmo em caso de falha, sem flexibilizar a publicação. Sem alterações em componentes ou Maven.

- [artefact.48] [main] **Reference:** Registra feedback de navegação aprovado e prepara compartilhamento do rótulo GlassTextAction, espécime web de ações e testes de ativação/foco/desabilitado. Sem alteração de recipiente óptico ou consumidores; CI pendente.

- [nous-catalog-actions-001] [main] **Validação:** Prepara laboratório Android de ações, com contadores, foco e estados desabilitados em material óptico e clean. Registra limitação legada sem alterar artefato Maven .48. Sem consumidores.

- [nous-reference-021] [main] **Validação:** Corrige expectativa de foco circular do GlassTextAction web a partir de capturas reais: exige que Tab pule desabilitado e retorne a Save, e que Espaço execute apenas a ação focada. Registra laboratório Android publicado e revisão baseline disparada. Sem alteração Maven ou consumidores.

- [artefact.49] [main] **Acessibilidade:** Corrige semântica do GlassTextAction desabilitado em vidro e Clean; mantém assinatura pública e desenho em repouso, remove ativação, foco e gestos de pressão no estado desabilitado. Registra baseline real .48 e prepara gates nativos. CI pendente; sem consumidores.

- [nous-art-direction-001] [main] **Catálogo:** Inicia acabamento editorial com luz mineral estática, tipografia hierárquica, acento contido e lista sólida numerada, reservando vidro às ações de navegação. Preserva 14 laboratórios e componentes da biblioteca .49; CI e capturas pendentes. Sem consumidores.

- [nous-catalog-actions-002] [main] **Validação:** Distingue proprietário desabilitado de nó virtual de papel Button na árvore Android real. Mantém gate de ausência de foco/clique e rejeição do legado .48; repetição da revisão .49 pendente.

- [nous-art-direction-002] [main] **Catálogo:** Inicia composição editorial da tela Controls em seis famílias, fundo mineral, acento unificado, superfícies sólidas de conteúdo e ações ópticas em destaque. Usa escopos semânticos existentes, preserva componentes e comportamento. Candidato a revisão visual, sem alterar Maven ou consumidores.

- [nous-motion-feedback-r1] [main] **Novidades:** Prepara ActivityBeam com perímetro AGSL, fallback Canvas, parâmetros e política de movimento, créditos MIT e laboratório Android. Testes e evidências Android pendentes; sem nova coordenada Maven, sem consumidores.

- [nous-coordination-v1] [main] **Infraestrutura:** Adota coordenação obrigatória por Issues privadas do Hub e Project #1; nenhuma alteração funcional ou de distribuição.

- [nous-motion-feedback-r2] [main] **Novidades:** Candidato DistortionWave e TransientFeedback, refinamento de alto contraste do ActivityBeam, demonstração nativa de estados e captura de sequência; correção do caminho de revisão Controls para recuperação verificada de ANR do launcher. Testes e validação visual pendentes; sem publicação Maven ou consumidores.

- [nous-motion-feedback-r2-ci] [main] **Infraestrutura:** Mantém os 25 parâmetros históricos de revisão e cria entrada dedicada reutilizando o job de captura, após falha de definição do workflow. Sem mudança de biblioteca ou Maven.

- [nous-motion-feedback-r2-review-gate] [main] **Validação:** Separa gate de captura nativa da publicação de prerelease; exige job build aprovado, run concluído, SHA/branch/workflow exatos e APK assinado do artefato. Publicação do candidato 295f6bd falhou com HTTP 403 e precisa recuperação separada.

- [nous-motion-feedback-r3] [main] **Validação:** Registra R2 aprovado em lifecycle claro/escuro e lacuna de evidência óptica; acrescenta espécime de grade com onda lenta diagnóstica, capturas por backend e interrupção/repetição de sucesso. Opt-in de CI preserva canal publicado durante revisão. Sem mudança de biblioteca ou Maven.

- [nous-motion-feedback-r3-contract] [main] **Documentação:** Atualiza roadmap e contrato candidato de integração, registra build R3 e revisão iniciada, medição periférica do feixe R2 e limitações. Sem publicação ou mudança de biblioteca.

- [artefact.50] [main] **Novidades:** Prepara versão Maven experimental pareada de ActivityBeam, DistortionWave e TransientFeedback após gates JVM e revisão Android R2/R3. Publicação a verificar; sem consumidores.

- [nous-backlog-central] [main] **Documentação:** Centraliza as tarefas e prioridades do Design System no GitHub Projects, torna a consulta e atualização do TODO obrigatórias em AGENTS.md e converte backlogs históricos em referências técnicas. Preserva registros, critérios, coordenação e código dos módulos.

- [nous-motion-feedback-r5-reference] [main] **Novidades:** Candidato de Motion Feedback com shader AGSL original de órbita e 24 gaussianas, presets de referência, port Center de Waves com timeline/OKLab/blur local/partículas, lifecycle externo opt-in e gate de morph. Catálogo e testes ampliados, licenças MIT preservadas. Diferenças e validações pendentes documentadas; sem Maven novo ou consumidores.

- [nous-motion-feedback-r5-invariant] [main] **Desempenho:** Move geometria e pesos invariantes das 24 gaussianas do Border Beam para uniforms por frame, preservando o modelo óptico e presets. Candidato após duas perdas do emulador na revisão R5; gate nativo mantido, sem publicação antecipada.

- [coordination-v2-20261216] [main] **Melhorias:** Adota leases temporárias e checkpoints não bloqueantes do NOUS v2, sem alterar aplicativo ou pin.

- [catalog-directory-v2-20261216] [main] **Melhorias:** Reorganiza o catálogo Android com índice inicial, busca de componentes e APIs, acesso por família, espécimes isolados, Style separado dos laboratórios e restauração de navegação; preserva as demonstrações existentes e adiciona testes do índice.

- [nous-motion-feedback-r6-elegant] [main] **Melhorias:** Adiciona presets Elegant selecionáveis de ActivityBeam e DistortionWave, preserva os estilos de referência e APIs existentes, sincroniza geometria e troca de conteúdo do feedback transitório em uma transição compartilhada e inclui seleção de estilo no catálogo. Validação pendente.

- [nous-art-direction-89-20261216] [main] **Documentação:** Estabelece a direção artística aprovada após auditoria física do catálogo 89.1, com gramática visual, contratos por família e gates de qualidade; prioriza acabamento dos componentes existentes e preserva a fundação, compatibilidade e consumidores.

- [nous-motion-feedback-r6-maven-051] [main] **Melhorias:** Prepara a publicação experimental pareada .51 do Motion Feedback R6, incluindo os estilos Reference e Elegant e o lifecycle externo. Código R6 validado no CI 49857468601 e catálogo 91.1 (49858092427); publicação Maven e validação física dos consumidores ainda pendentes. Nenhuma migração automática de aplicativo.

- [catalog-shared-appearance-20261216] [main] **Correções:** Centraliza o tema e a aparência do catálogo, propaga a escolha aos laboratórios, alinha a identificação de tema nas métricas de Tabs e remove o painel externo redundante do campo Input. Adiciona testes da resolução de tema; revisão Android pendente. Sem mudança de biblioteca ou consumidores.

- [slider-overlay-editorial-20261216] [main] **Melhorias:** Adiciona aparência opcional de pista e indicador do slider, mantendo o caminho legado, e aplica material editorial aos overlays do catálogo. Testes de papéis independentes e entradas inválidas; revisão visual pendente. Sem alteração de pin, versão Maven ou consumidor.

- [bars-adaptive-editorial-20261216] [main] **Melhorias:** Introduz layout de título adaptativo opt-in e papéis de seleção/contraste para barras e Dock. Catálogo usa a nova configuração, preservando o comportamento legado, as ações e a animação do fan; testes JVM preparados e revisão visual pendente. Sem nova versão Maven ou migração de consumidores.

- [cards-editorial-20261216] [main] **Melhorias:** Unifica a linguagem editorial dos cards do catálogo por papéis tipográficos e geométricos existentes e aparência opcional de material. Refina checklist, nota, coleção, stack e áudio, mantendo as APIs, os caminhos legados e os consumidores. Testes JVM preparados; revisão visual pendente.

- [editorial-review-coverage-20261216] [main] **Validação:** Amplia a revisão visual manual para os espécimes de Controls, Cards e Bars em claro/escuro, diálogo e Dock expandido, usando APK assinado de SHA explícito. Sem alteração de componentes ou distribuição.

- [catalog-review-input-limit-20261216] [main] **Correções:** Mantém o workflow de revisão dentro do limite de 25 inputs do GitHub, com escolha de revisão de diretório ou famílias editoriais no mesmo parâmetro.

- [catalog-row-review-20261216] [main] **Correções:** O harness de revisão resolve a linha clicável a partir do rótulo nativo, exige navegação efetiva e registra tentativas limitadas. Evidência de duas falhas em Buttons preservada; três testes de seleção semântica adicionais. Sem mudança de APK.

- [catalog-directory-evidence-20261216] [main] **Validação:** Registra revisão Android aprovada do diretório editorial, incluindo busca, 15 laboratórios por tema e navegação de espécimes no APK fb2ad36. Capturas reais de Controls revisadas; acabamento adicional e revisão integral pendentes.

- [editorial-review-refinement-20261216] [main] **Melhorias:** Após inspeção de 32 capturas Android reais, refina contraste dos controles neutros, cards e atalho Dock no catálogo; FeltSlider, StraightenDial, ToolTab e Chip reutilizam papéis de seleção existentes com fallback legado. Nova validação visual pendente.

- [catalog-theme-override-review-20261216] [main] **Validação:** Acrescenta revisão de tema explícito oposto ao sistema no catálogo e Motion Feedback, com capturas de ida e retorno. Preserva os 25 parâmetros e os gates existentes.

- [editorial-refinement-evidence-20261216] [main] **Validação:** Registra 32 capturas revisadas do candidato refinado 3006602 e confirmação parcial de tema explícito; revisão do laboratório interrompida por perda de ADB. Sem alteração de APK ou promoção de canal.

- [catalog-style-editorial-20261216] [main] **Melhorias:** Refina Style com escolhas nativas de tema, material e fundo editorial/óptico efetivo; conserva configurações originais de wallpaper em diagnóstico, espécime Settings row e créditos. Contagens excluem All specimens. Revisão Android pendente. Sem mudança de biblioteca ou consumidor.

- [catalog-backdrop-review-20261216] [main] **Validação:** Acrescenta revisão do novo Style, seleção e restauração de fundo óptico com semântica nativa e capturas comparáveis em ambos temas. Sem alteração de APK ou novos inputs do workflow.

- [catalog-action-contrast-20261216] [main] **Correções:** Medição amostral em captura Android identificou 4.06:1 no botão primário claro. Escurece a cor de ação do catálogo para reservar margem de iluminação óptica; recaptura obrigatória. Tema escuro, biblioteca e consumidores preservados.

- [catalog-action-contrast-evidence-20261216] [main] **Validação:** Confirma correção de contraste amostral do botão primário claro, de 4.06:1 para 5.33:1 no fundo editorial e 5.51:1 no óptico. Escuro preservado. Registra evidência Android sem alterar APK ou promover canal.

- [catalog-editorial-final-evidence-20261216] [main] **Validação:** Registra revisão de 32 capturas do APK b815716 e amostras de contraste de diálogo, ações e barras acima de 4.5:1; mantém validação Motion Feedback e demais gates pendentes. Sem alteração de APK ou publicação.

- [wave-adaptive-event-20261216] [main] **Correções:** Separa pressão adaptativa de supressão explícita no Motion Feedback. A wave pode iniciar em Canvas ou degradar uma vez sem reiniciar seu relógio, mantendo cancelamento acessível, lifecycle e consumo one-shot. Testes de decisão preparados; validação Android e física pendentes.

- [beam-adaptive-operation-20261216] [main] **Correções:** Estabiliza política de renderer e halo do Activity Beam por operação e fade de saída; pressão adaptativa rebaixa uma vez e recuperação não alterna novamente até nova operação. Preserva fase e acessibilidade. Três testes de decisão preparados; validação visual pendente.

- [transient-optical-roles-20261216] [main] **Melhorias:** Novo overload de Transient Feedback com configuração óptica explícita e gates independentes do feixe e da onda. Encaminha os parâmetros aos renderers existentes, preserva overloads anteriores e lifecycle External. Lab e testes de contrato preparados; validação Android pendente.

- [motion-manual-review-selector-20261216] [main] **Validação:** Disponibiliza o gate Motion Feedback no seletor manual existente do workflow de revisão, preservando a chamada reutilizável e o limite de 25 inputs. Sem alteração de APK.

- [adaptive-motion-specimen-20261216] [main] **Validação:** Acrescenta espécime compacto opt-in de Motion Feedback com host Adaptive e sinal de movimento controlado, histórico de backend e controles independentes. Mantém o laboratório completo. Evidência Android pendente.

- [adaptive-motion-review-20261216] [main] **Validação:** Adiciona gate manual isolado de Motion Feedback sob Full/Moving/Full, com histórico de backend, limite temporal da transição e reduced motion. Preserva gate óptico completo. 35 testes Python aprovados; captura Android pendente.

- [adaptive-motion-evidence-20261216] [main] **Validação:** Confirma revisão Android isolada em claro/escuro e histórico de renderer com downgrade único e redução de movimento. 16 capturas inspecionadas; continuidade visual, gate completo e validação física pendentes.

- [adaptive-motion-temporal-20261216] [main] **Correções e validação:** Corrige a ordem do feixe e contorno nos cartões de demonstração; acrescenta revisão temporal isolada com amostras de PNG e timestamps. Mantém renderers, presets e gates existentes. 35 testes Python aprovados; evidência Android pendente.

- [external-motion-compact-20261216] [main] **Validação:** Acrescenta espécime isolado do Transient Feedback External para observar espera, fila, confirmação, restauração de sucesso, presets e gates ópticos. Preserva laboratório Adaptive e APIs. CI e evidências Android pendentes.

- [external-motion-canvas-gate-20261216] [main] **Validação:** Adiciona modo diagnóstico Canvas e gate isolado de lifecycle External, incluindo espera, fila, sucesso restaurado sem replay, Reference/Elegant e reduced motion. 35 testes Python aprovados; build e captura Android pendentes.

- [external-motion-evidence-20261216] [main] **Validação e acabamento:** Gate External Canvas aprovado em ambos temas, 20 capturas inspecionadas. Separa fundo editorial e superfície do espécime para leitura do morph. Nova comparação visual pendente; AGSL e hardware permanecem pendentes.

- [theme-foundation-review-20261216] [main] **Validação:** Acrescenta revisão independente de propagação de tema explícito e restauração Auto no laboratório Selection Colors. Mantém revisão Motion e limite de 25 inputs. 35 testes Python aprovados; evidência Android pendente.

- [catalog-refinement-mark-20261216] [main] **Melhorias:** Marca Refined com check e texto nos espécimes de acabamento visual revisado, baseada em evidência por ID. Legenda, índice, busca e demonstrações; regra normativa para futuras rodadas. 14 espécimes iniciais, teste JVM preparado; CI e revisão visual da marca pendentes.

- [selection-lab-editorial-20261216] [main] **Acabamento:** Integra Selection Colors à paleta editorial do catálogo, preserva cores funcionais e acrescenta scroll. Consolida revisões External e Foundation aprovadas. CI e comparação do novo visual pendentes.

- [precise-morph-character-20261216] [main] **Motion:** Direção premium aprovada pelo usuário, referência funcional do Folio e caráter Precise opt-in para os dois renderers de menus morphing. Assentamento crítico, comparação no lab, Legacy e reduced preservados. Teste JVM preparado; CI e evidência visual pendentes.

- [selection-font-scale-20261216] [main] **Validação:** Consolida evidência editorial e marcações amostradas; prepara gate de fonte ampliada 150%/200% no Selection Colors, scroll e estados independentes, com restauração da configuração. 35 testes Python aprovados; revisão Android pendente.

- [precise-morph-ab-review-20261216] [main] **Validação:** Gate de fonte ampliada aprovado; acrescenta comparação nativa Legacy/Precise com vídeos, lifecycle e reduced. 35 testes Python aprovados; revisão temporal pendente.

- [catalog-scaled-ordinals-20261216] [main] **Acessibilidade:** Dimensiona coluna de ordinais pelas métricas de texto reais, mantém uma linha e recuo coerente dos separadores. Amplia revisão de fonte para 100/150/200% e índice Controls. 35 testes Python aprovados; CI e evidência visual pendentes.

- [catalog-reviewed-promotion-20261216] [main] **Melhorias:** Workflow de promoção explícita do APK já revisado ao canal rolling de Releases, com vínculo de SHA, hash, assinatura, versão e metadados; preserva pré-release e distribuição independente dos consumidores. Publicação real pendente.

- [editorial-all-specimens-20261216] [main] **Validação:** Amplia revisão editorial para todos os 17 espécimes, incluindo Rows, Empty state e Mascot. Testes Python aprovados; revisão Android pendente.

- [catalog-index-scroll-accessibility-20261217] [main] **Acessibilidade:** Expande gate de fonte ampliada para provar visibilidade integral de Rows e All specimens no índice Controls, incluindo ordinal 05 em uma linha, em 100/150/200% e ambos temas. 35 testes Python existentes aprovados; execução Android pendente.

- [editorial-refined-17-20261217] [main] **Catálogo:** Rows, Empty state e Mascot recebem marca Refined com evidência Android real em ambos temas e ações verificadas. O catálogo passa a 17/17 espécimes com evidência; testes JVM reforçam IDs e exclusões. CI pendente.

- [precise-morph-reversal-tests-20261217] [main] **Motion:** Acrescenta teste JVM com amostragem real do spring Compose Precise e velocidade herdada em interrupções/reversões duplas, cobrindo os stiff nesses usados pelos morphs. Exige geometria limitada, no máximo um ponto de retorno e convergência; Legacy/reduced preservados. CI pendente.

- [catalog-index-scroll-verified-20261217] [main] **Acessibilidade:** Gate Android confirma Rows/05 e All specimens/07 alcançáveis após rolagem em 100/150/200% e ambos temas; ordinais sem quebra. Capturas revisadas; TalkBack/RTL e validação física permanecem separados.

- [refined-family-directory-gate-20261217] [main] **Validação:** Expande gate de diretório para conferir distribuição 6 Controls / 7 Cards / 4 Bars, páginas individuais e ausência de marcas em laboratórios. Capturas nos dois temas pendentes.

- [manual-catalog-publish-opt-in-20261217] [main] **CI:** Workflow manual passa a exigir opt-in explícito para publicar a pré-release rolling; builds de validação por dispatch não publicam por padrão. Push main mantém o fluxo automático existente.

- [bars-accessibility-20261217] [main] **Bars:** SubToolbar e ColorDot expõem seleção semântica, alvos estreitos passam a 48dp, CreateDock expõe estado aberto e QuickToolbar remove duplicação do rótulo More. Gate editorial passa a exercitar teclado, overflow, seleção, dock, fontScale, RTL e reduced system motion; validação Android pendente.

- [bars-search-gate-20261217] [main] **Validação:** Gate de busca agora verifica Clear após inserir texto, respeitando a visibilidade condicional do SearchBar.

- [promotion-http403-diagnostics-20261217] [main] **CI:** Publicador rolling registra etapa GitHub exata e linha em caso de erro, para diagnosticar 403 sem expor credenciais nem alterar permissões.

- [bars-search-back-20261217] [main] **Bars:** Corrige o botão Back do SearchBar no espécime, fechando a busca sem abandonar a página; compartilhado entre TopBar e CreateDock.

- [catalog-visual-timeout-20261217] [main] **CI:** Gate nativo de catálogo recebe timeout de 35 minutos para a matriz editorial/Bars ampliada em dois temas.

- [morph-video-cadence-20261217] [main] **Validação:** A/B Morph registra PTS reais dos vídeos e lacunas de amostragem por arquivo, sem confundir taxa nominal, offsets do host e fluidez da transição.

- [deadline-replay-guard-20261217] [main] **Desempenho:** Política experimental de deadline descarta replays de identidades já observadas após callback perdido ou fora de ordem; preserva histerese, reset e perfis. Três testes de regressão adicionados; CI pendente.


## 2026-12-17 — R2.0: componentes padronizados e perfis adaptáveis

### Added
- `docs/ADAPTIVE-DESIGN-SYSTEM.md`: arquitetura normativa de componentes compartilhados, tokens em três camadas, `NousProductProfile`, variantes controladas, skill gate UUPM/Emil e Definition of Done 10/10.
- `docs/COMPONENT-INVENTORY.md`: inventário detalhado de APIs, estados, problemas encontrados, mudanças exigidas e mapeamento para o backlog oficial.

### Changed
- `AGENTS.md` agora exige a leitura dos novos contratos e aplicação das skills antes de cada alteração visual.
- `ART-DIRECTION.md` formaliza componentes padronizados entre produtos, perfis limitados e preservação da qualidade óptica.
- `FOUNDATION.md`, `ROADMAP.md`, `VALIDATION.md`, `CATALOG.md` e `API-INVENTORY.md` foram alinhados ao novo contrato e à evidência atual.
- Referências ao TODO geral foram corrigidas para Project #1, View 12.
- `README.md` distingue a versão de source `.51` da última publicação documentada `.50`.

### Scope / validation
- Somente documentação e coordenação de backlog; nenhum código de componente, consumidor, pin Maven, parâmetro óptico, build ou release foi alterado nesta rodada.
- Inventário baseado no HEAD `8a99ae64144d3dbbc9bed55f56d1f41c2377aaa1`; evidências visuais anteriores foram identificadas como históricas e não promovidas a validação do HEAD atual.

### Backlog oficial sincronizado — 17/12/2026
- [#469 — DS-P0-06](https://github.com/felipeolimadev/Hub-by-NOUS/issues/469): perfil de produto e tokens semânticos.
- [#470 — DS-P1-10](https://github.com/felipeolimadev/Hub-by-NOUS/issues/470): iconografia e tipografia compartilhadas.
- [#471 — DS-P1-11](https://github.com/felipeolimadev/Hub-by-NOUS/issues/471): layout adaptativo e navegação.
- Issues existentes #30–35, #37, #40–43 e #45 receberam critérios R2.0; todas as tarefas novas foram adicionadas ao Project #1/View12.


## 2026-12-17 — Master Visual Reference v2.0

- **Direção visual:** definida a prancha Master Reference v2.0 como referência canônica; especificadas regras obrigatórias de padronização, materiais, geometria, estados, temas e comparação de previews em `docs/MASTER-REFERENCE.md`.
- **Navegação:** formalizada a Navigation Dock/tabbar sempre flutuante sobre o conteúdo e separada da Action Dock contextual.
- **Instruções:** `AGENTS.md`, `ART-DIRECTION.md` e `ADAPTIVE-DESIGN-SYSTEM.md` agora exigem consulta e comparação com a referência antes/depois de alterações visuais.
- **Asset canônico:** `docs/assets/nous-master-reference-v2.png` incluído diretamente por upload do PNG original (1536 × 1024 px; 1.675.970 bytes) e verificado por SHA-256 `879a14212fc5b58cdae23202123f7639def652a78f879752ddf4331f929c976d`. A imagem está incorporada nesta especificação por link relativo. Nenhum código, consumidor, pin, build ou release foi alterado.


## 2026-12-17 — Foundation consumer Sample

- Corrigido crash do ThemeFoundationLab: `selectionContainer` translúcido agora é composto sobre `navigationSurface` antes de entrar no contrato opaco de `NousBarAppearance`; invariantes preservadas e testes de regressão adicionados.
- Preparada publicação experimental imutável do par Maven `0.1.0-artefact.52`, com os mesmos números em `designsystem` e `backdrop`, para incluir a fundação de perfis atual.
- Criado o módulo Android independente `:sample`, consumidor exclusivo do Maven .52, com cinco experiências representativas, galeria de componentes e inspetor de tokens; o `:catalog` permanece intacto e interno.
- Criado workflow consumidor acionado após publicação Maven bem-sucedida e canal de APK separado `nous-sample-main`, com assinatura e proveniência. Validação física no Poco e publicação ainda pendentes até conclusão dos workflows.
