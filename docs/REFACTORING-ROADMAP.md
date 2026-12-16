# Refatoração NOUS — execução autônoma
Autorização do proprietário em 15/12/2026. Trabalho exclusivamente na main do Design System. A versão de referência .14 e seus artefatos são imutáveis. Sem dispositivo físico nesta jornada; não bloquear tarefas independentes, não declarar óptica, performance ou aprovação física concluída. Não modificar apps nem pins, sobretudo Folio. Não reintroduzir Organic Spatial. Preservar licenças, IDs, assinatura e defaults.
## Protocolo Continue aqui
Em cada rodada: ler AGENTS e este arquivo, atualizar HEAD, verificar CI, screenshots e alterações concorrentes; corrigir primeiro falhas da rodada anterior; avançar próxima fatia independente; avaliar visualmente legibilidade, hierarquia, proporção, materiais, movimento e consistência. Registrar SHA, evidência, limitações e próximo passo. Não atribuir 10/10 sem critérios/evidências; aprovação artística final é de Felipe. Não sobrescrever goldens para ocultar regressão. Não criar branches nem builds cruzados.
## Backlog
| ID | Entrega | Estado inicial |
|---|---|---|
| R0 | Baseline .14, inventário textual, captura Android e contratos | Em andamento |
| R1 | Tema semântico opt-in; adaptadores compatíveis, estado isolado por composição/janela | Pendente |
| R2 | Resolver tokens em superfícies, ações, campos, seleção, navegação, overlays, barras, conteúdo e instrumentos | Pendente |
| R3 | Materiais semânticos e perfil óptico; manter baseline; benchmarks físicos aguardam acesso | Pendente |
| R4 | Motion, interrupção, gestos, háptica e reduced motion | Pendente |
| R5 | Consolidar famílias essenciais, evitar duplicação e domínio upstream | Pendente |
| R6 | JVM, screenshots, semântica, instrumentação, acessibilidade; trabalho contínuo | Em andamento |
| R7 | Catálogo por componente, Theme/Material/Motion Labs, Reference web honesta | Pendente |
| R8 | Gates de lint/API/versão/proveniência; publicação imutável; trabalho contínuo | Pendente |
| R9 | Validação em consumidores apenas em escopo autorizado; release estável e aprovação física/artística | Bloqueado para físico e migração não autorizada |
## Sequência de fatias
R0 captura e revisa catálogo .14. R1 introduz configuração opt-in de papéis semânticos sem mudar chamadas antigas, depois prova em uma família e duas fixtures neutras visualmente distintas. R2 aplica precedência explícito > configuração de produto > tema base > defaults legados, testando igualdade do caminho antigo. Manter assinaturas e pacotes Kotlin públicos; adicionar overloads/adaptadores em vez de substituir ABI. R3/R4 não alterar efeitos globais sem evidência; experimentos desligados. R5/R7 expandir depois da fundação. R6/R8 desde o início.
## Baseline 15/12
- DS: 0c1c64aaa3ea272dc7844fbed27d1c4a936147cc, Maven 0.1.0-artefact.14, validação 49615477864, publicação 49615477744.
- Folio branch de trabalho experiment/artefact-foundation, HEAD 4c0b05aa35d3d3917ca7d488c4e3fb963dd046e8, pin .13; fast feedback 49619681781 aprovado. Preservar aparência e pin, não modificar repo.
- Orbit main 0ef776cb216f34acf55e3d73fd56bd14a23b79ef, pin .14; revalidar CI antes de inferir estado.
- A comparação de GPU por software 49537018350 apresentou regressão e divergência visual. Não extrapolar para hardware. Performance Lab schema 2 permanece.
- O inventário API-INVENTORY.md é lexical, não dump ABI. Capturas de baseline pendentes no workflow Catalog visual review. Revisar imagens e metadados antes de iniciar mudança visual.
## Gates de aceitação
Defaults legados preservados, temas independentes, acessibilidade (contraste, alvo de toque, fonte ampliada, RTL, teclado/foco, redução de movimento/transparência), ausência de regressão funcional, screenshots claros/escuros reais, API/ABI e versões pareadas. Critérios críticos não compensáveis por média. Físico e aceite de Felipe pendentes nesta janela; evidência JVM/emulador não substitui estes. Releases experimentais claramente rotuladas.

## R0 — rodada 002
- Extraída a baseline de assinaturas JVM de um AAR real da .14 (116 classes nomeadas visíveis, 1459 membros; ver VALIDATION.md). Comparação de identidade sem diferenças; 5 testes Python aprovados. Ferramenta de comparação e relatório CI preparados. Ainda não é gate ABI completo; Backdrop sem AAR separado no artefato de referência.
- Captura visual inicial run 49625367041 ainda não concluída no momento da preparação. Não mudar aparência antes de inspecionar as imagens.
- Próxima ação: verificar run visual e corrigir falha se houver. R1 somente após inspeção ou bloqueio registrado; manter alterações não visuais independentes.

## R0.3 / R3 — Performance Engineering
- Baseline visual .14 concluída no run [49625367041](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49625367041), artifact 16919897879: seis PNGs Controls, diálogo e custom appearance em claro/escuro. Inspeção: refração do diálogo visível, paleta upstream dominante, tema claro com baixo contraste de certos elementos, sistema de navegação inferior claro em ambos. Captura custom confirma toggle ligado na hierarquia; imagem do switch pode estar em transição. Não constitui aprovação artística; usar como referência de compatibilidade e melhorar captura de estado estável.
- Frente prioritária PE-P0.1 a PE-P2 incorporada às R3/R4: [PERFORMANCE-ENGINEERING.md](PERFORMANCE-ENGINEERING.md). P0.1 instrumentação inicial e P90 preparados em .15, sem alterar efeitos. Backdrop AAR próprio incluído no próximo CI. R1 continua no backlog; não mudar pins.
- Próxima rodada: conferir validação/publicação .15, extrair AAR Backdrop, revisar diferenças JVM, ampliar cenários e instrumentação de efeitos/uniforms; avançar R1 em paralelo quando possível. Não alegar ganho físico.

## R3 / PE-P0.1 — rodada 002
- .15 validada, Maven e APK publicados. Ver PERFORMANCE-ENGINEERING.md. Baseline JVM Backdrop .15 extraída; instrumentação adicional .16 e testes preparados, CI pendente. Nenhuma alteração de aparência. R1 continua independente. Próxima rodada verificar .16 e iniciar candidato de reuso intra-draw com fixture isolada.

## R3 / PE-P0.2 — rodada 003
- .16 validada e publicada. Captura .15 comparada à baseline .14; controles/diálogos próximos, custom não conclusivo devido à variação, detalhes em PERFORMANCE-ENGINEERING.md. Candidato de reuso intra-draw .17 implementado apenas por API explícita e fixture isolada; workflow A/B preparado. Nenhuma migração de app, padrão visual ou shader. Próxima rodada verificar CI e executar review com export_review=true para o SHA exato .17; se não houver reuso ou imagens corretas, corrigir antes de expandir. R1 permanece em paralelo.

## R1.1 — primeira fatia de Foundation
- .17 validada e publicada (49635381318, 49635381368). A/B óptico disparado em 49636880239; resultado pendente no início desta rodada.
- .18 candidata introduz escopo semântico opt-in de cores de ação/superfície, tipografia de ação/corpo e formas de ação/card/campo. Bridge com API .14 e defaults preservados por fallback. Theme foundation lab e captura dedicada. Ver FOUNDATION.md. R1 em andamento, não é tema completo; isolamento de estado global pendente.
- Próxima rodada verificar CI e A/B .17, capturar tema .18, avaliar contraste/legibilidade, compatibilidade de defaults e corrigir antes de ampliar cobertura. PE-P0.2/3/4 continuam.

- Review A/B .17 concluído (49636880239): oito reusos e 24→16 capturas por tema, zero diferenças RGB na região do espécime. Corrigido fundo do harness escuro; recaptura pendente. Ver PERFORMANCE-ENGINEERING.md. R1.1 .18 em CI.

## R1.1 / PE-P0.3 — rodada 004
- .18 compilada e publicada; correção de contraste do laboratório óptico compilada/publicada no APK 49637688116. Capturas temáticas e recaptura A/B disparadas (49639334096 / 49639339230), pendentes.
- .19 candidata corrige identidade e limita cache de programas AGSL por thread, com quatro testes JVM; nenhuma mudança na qualidade ou nos consumidores. Ver PERFORMANCE-ENGINEERING.md. Próxima rodada: verificar as capturas e CI .19, corrigir eventuais regressões, ampliar tema semântico e evoluir invalidação/medição controlada.

## R1.2 / PE-P0.3 — rodada 005
- .19 validada e publicada. Previews .18 de Foundation e exportação aprovados para verificação funcional; inspeção detectou hierarquia tipográfica incompleta e contraste de barras do sistema. A/B repetido confirma 24→16 registros, zero diferenças RGB na região óptica. Novo A/B .19 em execução (49641598266).
- .20 candidata: papéis editoriais e resolver explícito, bridge de overlays, testes e ajustes do catálogo. Sem alterar consumidores, IDs, assinatura ou renderização de vidro. Revisar CI, capturar claro/escuro e contrastes antes de ampliar. PE-P0.3 ainda exige isolamento/medição da invalidação de efeitos; R1/R2 seguem em paralelo.

## PE-P0.3 — rodada 006
- .20 publicada (49641861323/49641861377). Previews 49643536512 em andamento. A/B .19 falhou antes da medição (49641598266); corrigir harness antes de repetir, não atribuir causa sem log.
- Preparado Effect invalidation lab e testes do harness; somente catálogo e ferramentas, sem novo Maven e sem alterar consumidores. Próxima rodada: conferir CI do catálogo, executar invalidation_review=true, revisar redução e equivalência óptica, verificar nova captura .20 e repetir A/B .19 com diagnósticos. Se falhar, corrigir antes de ampliar; R1/R2 em paralelo conforme evidência.

## PE-P0.3 / P0.4 — rodada 007
- Catálogo de invalidação compilado/publicado (49643984933), A/B 49645886206 disparado. Repetição .19 falhou com ANR Quickstep confirmado por hierarquia e dumpsys; recuperação corrigida com confirmação de pacote. Foundation .20 preview aprovado para estado estático (49643536512), sem aprovação artística completa.
- .21 candidata acrescenta host experimental de deadline real e política online com cinco testes, sem mudar comportamento padrão. Próxima rodada: conferir CI, A/B invalidação, repetir exportação .19 com harness atualizado, instrumentar transições/telemetria por gargalo e validar host em fixture. Físico indisponível; não ativar automaticamente.

## PE-P0.3 / P0.4 — rodada 008
- .21 publicada; A/B invalidação e exportação .19 aprovados (49645886206/49646238742). ROI de invalidação idêntica, 24→0 criações nativas por mudança de wash com alterações de blur preservadas. Evidência restrita; flags permanecem desligadas por padrão.
- .22 candidata acrescenta relatório de fases offline e observação de níveis de qualidade, fixture com scroll/Window real e captura por perfil, sem alterar políticas existentes. Próxima rodada: revisar CI, executar deadline_review=true, avaliar capturas e medir resolução óptica/thermal em fatias independentes. Sem alterações em consumidores.

## PE-P0.4 / P1.1 — rodada 009
- .22 publicada e validada (49657764313/49657764302). Review dos perfis 49659121931 disparado.
- .23 candidata: primeiro caminho explícito de alvo óptico reduzido limitado a blur clamp, quatro escalas, contadores de área e Optical Resolution Lab. Não altera os shaders de lente, defaults nem consumidores. Testes e evidências Android pendentes. Avaliar screenshots e área solicitada, não confundir com área efetivamente rasterizada ou FPS.

## PE-P0.4 / P1.1 — rodada 010
- .23 aprovada/publicada; review da resolução 49661274314 disparado, pendente. Review .22 49659121931 aprovado: Full→Moving→Full por scroll, perfis fixos preservados, sem evidência de pressão sustentada no Adaptive.
- .24 candidata: pressão térmica opt-in independente da pressão de deadline, histerese e testes, diagnóstico no laboratório. Próxima rodada: revisar CI, resolução e preview térmico; decidir extensão óptica somente após evidência. Sem alterações em consumidores.

## PE-P1.1 / P0.4 — rodada 011
- .24 aprovada/publicada; review térmico 49663267956 disparado. Review .23 49661274314 aprovado, oito capturas por nível em cada tema, 50% solicita aproximadamente 25% da área, texto e geometria preservados no espécime. Diferenças de blur existem, 25% não recomendado como default.
- .25 candidata estende o experimento somente a lente não dispersiva com compensação de uniforms, mantém APIs anteriores e cria captura de quatro escalas com atividade de lente e bounds nativos. CI/review pendentes. Próxima rodada: revisar CI, review térmico e lens_resolution_review=true, comparar PNGs; não ativar automaticamente e não confundir área com ganho físico.

## PE-P1.3 / R1.3 — rodada 012
- .25 publicada; A/B da lente 49665173086 disparado. Review térmico .24 49663267956 aprovado, Adaptive Full→Economy→Moving→Full, status 0 no estado final, transição térmica severa não validada.
- .26 candidata introduz quatro papéis de material explícitos, fallback opaco e laboratório de cinco modos; três testes JVM preparados. Sem migração de componentes, apps ou defaults. Próxima rodada: revisar CI e evidência da lente, executar material_review=true, inspecionar contraste/contornos e contadores; ampliar somente após validação. P1.2/P1.4/P1.5 seguem pendentes.

## PE-P1.4 — rodada 013
- .26 publicada; review material 49666987815 disparado. Review lente .25 aprovado com bounds invariantes, 25% apresenta perda visual substancial e não deve ser integrado automaticamente; detalhes em PERFORMANCE-ENGINEERING.md.
- .27 candidata restringe otimização GlassTabs a preenchimento exatamente opaco com provider explícito, conserva highlight, fonte tonal e cápsula. Fixture e teste de elegibilidade preparados. Próxima rodada: verificar CI, material review, executar tabs_review=true, avaliar semântica e equivalência visual; validar arraste e transições antes de ampliar. P1.2 dispersão e P1.5 morph continuam pendentes.

## PE-P1.3 / P1.5 — rodada 014
- .27 publicada; tabs_review 49668750210 em execução. Material review .26 aprovado: três caminhos não ópticos sem capturas/criações/lente; fosco só blur, refrativo com lente; fonte ativa. Inspeção identifica necessidade de contraste do estático sobre fundo complexo.
- .28 candidata corrige duplicação de callback de conclusão no morph líquido e fallback retangular, com gate por sessão, quatro testes JVM e laboratório de ciclo de vida. Próxima rodada: verificar CI e tabs_review, executar morph_review=true, revisar capturas e comportamento de fechamento/interrupção. Próximas fatias: continuidade visual, custo do handoff, foco e redução de movimento, P1.2 de dispersão; não ativar experimento automaticamente.

## PE-P1.4/P1.5 — rodada 015
- .28 Maven publicado, catálogo falhou por import de LucideIcons; corrigido apenas catálogo. Tabs baseline .27 mostrou ações/seleção no pai virtual, gate original incorreto; harness atualizado e testes preparados. Sem mudar bibliotecas/pins. Próximo: executar tabs_review no SHA .27 com harness corrigido, verificar CI do catálogo e executar morph_review no novo SHA, corrigir falhas antes de expandir.

## PE-P1.4/P1.5 — rodada 016
- .28 catálogo corrigido e aprovado (49670989409); morph_review 49672263254 disparado. Tabs .27 repetição 49671005062: semântica e ROI estática aprovadas no claro, criações 153→59 mas capturas 67→109, gate reprovado; escuro não avaliado.
- .29 candidata instrumenta fonte de cada camada de GlassTabs e repete A/B contrabalançado nos dois temas; mantém gate de redução, não modifica defaults. Ver PERFORMANCE-ENGINEERING.md. Próxima rodada: revisar CI/morph, executar tabs_review com .29; se regressão persistir, isolar custo e quantidade de frames e corrigir antes de promover. P1.2 e validação física pendentes.

## PE-P1.4/P1.5 — rodada 017
- .29 publicada; A/B por camada 49673967230 em execução. Morph .28 49672263254 bloqueado pelo ANR externo confirmado; correção do harness para janela visível sem campo de foco, sem alterar módulos. Repetir review e avaliar; P1.2/validação física continuam pendentes.

## PE-P1.2/P1.4/P1.5 — rodada 018
- Morph .28 aprovado no emulador nos cenários de ciclo de vida; validação de continuidade/foco/redução de movimento pendente. Tabs .29 reprovado em performance nos dois temas, eliminação tonal confirmada; manter opt-in, investigar registros por frame deduplicado.
- .30 candidata estende a API explícita de raster reduzido à dispersão, preservando classificação lógica de 1/3/7 amostras, dois testes JVM e laboratório dedicado. Próxima rodada: verificar CI, executar dispersion_review=true, inspecionar PNGs e medir diferenças; validar custo por frame das abas independentemente. Sem mudanças nos consumidores.

## PE-P1.4 — rodada 019
- .30 publicada, review de dispersão 49676913654 em execução. Catálogo prepara benchmark Tabs com normalização baseada no FrameReport já existente, denominador conservador e testes. Próxima: conferir CI/catalogo, review dispersão e executar tabs_review no SHA do novo APK; interpretar taxas apenas se denominador completo, manter opt-in até evidência suficiente. Sem alterar biblioteca ou pins.

## PE-P1.2 / R1.4 — rodada 020
- .30 dispersion review 49676913654 aprovado, 75/50 candidatos no espécime e 25% inadequado como default; GPU pendente. Catálogo normalizado aprovado 49677133532, Tabs review 49678354194 disparado.
- .31 candidata introduz spacing semântico para linhas/campos preservando defaults e assinaturas, três testes JVM e medição de dois escopos 48/60dp. Próxima: revisar CI, benchmark Tabs normalizado e spacing_review=true; comparar PNGs e manter validação física/artística em aberto.

## PE-P1.4 / R4 — rodada 021
- .31 publicada, review spacing 49679947598 disparado. Tabs .30 49678354194 com denominadores completos: 189→256 frames válidos, 1,709→1,613 capturas/frame, 3,989→0,898 criações/frame, área/frame -8%, custo inclusivo de registro/frame -18,8%; gate agregado reprovado (323→413 capturas). Flag permanece opt-in e ganho físico não comprovado.
- .32 candidata aplica política de movimento reduzido ao morph líquido/retangular, preserva ciclo de vida, três testes e reduced_morph_review. Próxima: CI, spacing e review reduzido; não declarar movimento/foco/qualidade final aprovados. P2 e demais famílias continuam em aberto.

## R1.4 / R4 / PE-P1.5 — rodada 022
- .32 publicada; reduced_morph_review 49681539946 disparado. Spacing .31 49679947598 aprovado: Editorial 132/132px, Spatial 166/165px; revisão apontou contraste de ícones no escuro, corrigido apenas na fixture .33.
- .33 candidata bloqueia interação/semântica de linhas de morph enquanto a geometria não está medida e em repouso, protege switches/choose e acrescenta testes e review de ciclo com switch. Próximo: conferir CI, reduced review, executar morph_interaction_review e spacing_review no APK .33. Verificar latência, foco e estados intermediários antes de aprovação; físico pendente.

## R1.5 / R4 — rodada 023
- .33 publicada, reduced morph .32 aprovado 49681539946. Reviews interação e espaçamento corrigido .33 disparados 49683112219/49683115416. .34 candidata separa cores de ícone, foco, destrutivo e erro em escopo de feedback, com testes e laboratório de foco real. Próxima: verificar resultados .33 e CI .34, executar feedback_review=true, inspecionar contraste e foco. Sem mudanças em consumidores ou aceite físico.

## R1.6 / R4 — rodada 024
- .34 publicada, feedback_review 49684720654 pendente. Morph interaction e spacing .33 aprovados; revisão visual confirma switch e melhora de contraste. Estados intermediários e foco global continuam pendentes.
- .35 candidata acrescenta seleção/ajuste semânticos independentes em switch, radio, tick e slider, mantendo defaults e parâmetros explícitos. Três testes e selection_review preparados. Próxima: CI, feedback e seleção; revisar capturas e estados, corrigir antes de ampliar. Sem alterações em consumidores.

## R1.5 / R1.6 — rodada 025
- .35 publicada, selection_review 49686128865 disparado. Feedback .34 falhou ao solicitar foco por toque; XML mostra alvos focáveis, nenhum focado. Corrigido roteiro para navegação por teclado e ativação do alvo realmente focado, com três testes. Repetir review no APK .34 exato; não promover nem atribuir causa conclusiva sem execução. Sem alteração de biblioteca, novo Maven ou consumidores.

## R2/R6 — rodada 026
- Feedback .34 49686334525 e selection .35 49686128865 aprovados nos dois temas; foco real via teclado, ação e estados independentes. Capturas revisadas; contraste e interação integral não aprovados.
- .36 candidata fecha lacunas de semântica do radio e slider, com intervalo/ação de ajuste, três testes JVM e novo gate de seleção/arraste em Android. Próxima: verificar CI e executar selection_accessibility_review=true, avaliar árvore e gesto, não confundir com teste real de ACTION_SET_PROGRESS. P2/físico pendente; flag GlassTabs desligada; sem consumidores.

## R2/R6 — rodada 027
- .36 publicada (CI 49687866757, Maven 49687866520), review selection_accessibility 49689103216 disparado. .37 candidata acrescenta foco e ajuste do Slider por setas, preserva gesto e semântica .36; três testes JVM e review real de teclado preparados. Próxima: verificar CI, evidência de arraste .36 e selection_keyboard_review da .37; se falhar, corrigir antes de expandir. Não comprova TalkBack/RTL físico; sem consumidores.

## R2/R6 — rodada 028
- .37 publicada (49689312584/49689312626); teclado 49690506571 disparado. .36 49689103216 falhou antes do arraste no gate de papel radio, XML confirma papel/rótulo em irmãos co-localizados e estado no pai focável; corrigido harness, três testes. Repetir review .36 sem alterar módulos/pins. Próxima: verificar ambos reviews, não aprovar arraste/teclado sem execução; manter TalkBack/RTL/físico pendentes.

## R2/R6 — rodada 029
- .36 seleção/arraste 49690710457 e .37 teclado 49690506571 aprovados nos dois temas; valores 65→37 no arraste e 65→70→75→70→65 nas setas, Spatial inalterado. CI do harness 49690693220 aprovado. .38 candidata cobre foco/ativação do switch sem mudar desenho ou gesto, gate de tecla completa e três testes JVM. Próxima: CI, toggle_keyboard_review, revisar estados e revalidar toque/arraste de switch e menu. TalkBack/RTL/físico pendentes, sem consumidores.

## R2/R6 — rodada 030
- .38 CI/Maven aprovados. Keyboard 49693076953 e morph 49693080218 em execução. Acrescentado review isolado de arraste do switch nos dois sentidos e toque após arraste, sem novo Maven. Próxima: verificar os três reviews, corrigir falhas antes de ampliar, e avançar R7 catálogo/Reference quando controles estiverem validados. Sem consumidor/físico.

## R2/R6 — rodada 031
- .38 teclado 49693076953 e morph 49693080218 aprovados nos dois temas; drag 49693231633 falhou antes de concluir tema claro. Baseline .37 49694534472 disparada. .39 candidata decide soltura do switch pela fração síncrona do gesto em vez de alvo assíncrono da spring; preserva tap/limiar e inclui três testes. Próxima: comparar baseline e candidato com mesmo roteiro; repetir teclado/morph após correção, não atribuir causa antes da evidência. R7 permanece independente após estabilizar controles; sem consumidores.

## R2/R6 / R7 — rodada 032
- .39 CI/Maven aprovados; .37 baseline drag 49694534472 reprovado como .38, indicando cenário anterior ao teclado, sem provar causa. Três reviews .39 disparados (drag 49695734848, keyboard 49695738678, morph 49695742778).
- R7 independente: Reference Pages deixa de ser índice provisório de quatro famílias e passa a documentação navegável por família, busca normalizada, tema claro/escuro responsivo e links de evidência versionada. Não simula componentes ou divulga maturidade sem critérios; destaca limitações, experimentos e pins imutáveis. CI Pages preparado para checagens reais de browser e capturas desktop/mobile; publicação e inspeção ainda pendentes. Sem WASM ou modificação do catálogo Android/bibliotecas/consumidores. Próxima: verificar .39 e Pages, corrigir gates e revisar capturas; catálogo nativo e viabilidade Compose WASM continuam no backlog.

- Atualização da rodada 032: .39 drag 49695734848 reprovado; não declarar correção aprovada. Próxima fatia do controle: verificar sequência e deltas de pointer input, coordenadas visuais versus bounds semânticos e callback; isolar causa sem mudar DampedDragAnimation global. Reference segue independente.

## R2/R6 / R7 — rodada 033
- Reference Pages 49696148738 publicada, artifact 16951743848: seis capturas Chromium, busca/anchors/responsividade/temas aprovados em desktop/mobile. Inspeção confirma direção editorial; mobile usa navegação em fluxo, documentação ainda sem exemplos Compose/WASM. CI catalog 49696148672 aprovado.
- .39 keyboard/morph aprovados, arraste reprovado. Instrumentação exclusiva do catálogo para eventos do Android, observação passiva Compose e callback, sem alterar Maven ou recognizer; toggle_trace_review usa mesmo gesto e gate anterior. Próxima: verificar CI, executar trace, analisar deltas e consumo antes de outra correção; avançar exemplos reais R7 independentemente.

## R7 / R2-R6 — rodada 034
- Catálogo instrumentado .39 aprovado no CI 49697359893; toggle_trace_review 49698461704 disparado com SHA 61911c4. Não alterar recognizer antes da evidência.
- Catálogo nativo organiza os 13 laboratórios antes apresentados em ações isoladas na aba Style em três grupos: Foundation (4), Optical engineering (7), Motion & interaction (2). Usa componentes nativos SettingsSection/SettingsPanel/SettingRow e descrições, preserva rotas, nomes e extras. Review catalog_directory_review verifica todos os rótulos via scroll, abertura de Reduced morph lab e capturas dos dois temas. CI e evidências pendentes. Não altera Maven, exemplos, APIs ou consumidores. Próxima: conferir trace, CI e directory review, corrigir falhas; avaliação artística e WASM em aberto.

## R2/R6 / R7 — rodada 035
- CI da organização nativa 49698653326 aprovado; catalog_directory_review 49699793673 disparado para SHA 89b4151.
- Trace .39 49698461704 demonstrou descarte de delta UP (74,43 de 81px) no recognizer do switch, sem consumo externo. .40 candidata aplica delta final antes da resolução e cancela sem commit, isoladamente em GlassToggle, três testes de replay e limites. Próxima: verificar CI .40, repetir trace e review de arraste nos dois temas, teclado e morph; verificar directory review e inspecionar capturas. Validação física e WASM pendentes, nenhum consumidor alterado.

## R2/R6 / R7 — rodada 036
- .40 CI/Maven aprovados; trace 49700987250, keyboard 49700990504, morph 49700994365 disparados. Aguardar resultados antes de promover correção.
- Directory review 49699793673 (artifact 16954871446) bloqueado antes de abrir Style: árvore mostra Quickstep isn't responding e dumpsys confirma ANR do launcher3. O roteiro usava ui.launch legado, que não reconhece esse título. Reutiliza launch_lab com extra opcional e recovery estrito de ANR externo; dump real classificado corretamente e variante de ANR do catálogo rejeitada. Mantém verificação dos 13 rótulos e abertura de Reduced morph. Repetir no APK original 89b4151; nenhuma alteração visual, de módulos ou consumidores. Próxima: conferir reviews .40 e diretório, revisar capturas, avançar R7 e PE independente.

## R2/R6 / R7 — rodada 037
- .40 trace/teclado/morph 49700987250/49700990504/49700994365 aprovados em claro/escuro, com callback único por gesto observado e segundo escopo invariável. Encerra falha reproduzida de arraste do switch no emulador; não encerra acessibilidade/RTL/cancelamento físico. Reference passa a documentar .40 e reviews aprovados.
- Directory retry 49701102085 artifact 16955263675 alcançou catálogo Controls, mas readiness exigia "Design system" em vez do cabeçalho nativo "DESIGN SYSTEM". XML real confirma header e Style. Ajusta somente gate, acrescenta teste de launch sem extra; repetir APK 89b4151. Próxima: inspecionar organização real e avançar R7/Reference nativa, estudo de Compose WASM e PE-P2. Sem novo Maven ou consumidores.

## R7 — rodada 038
- Reference .40 publicada em 49702514217; CI 49702514106 aprovado. Directory review 49702512263 (artifact 16954334921) chegou à aba Style, mas alcançou somente três de 13 rótulos após 14 swipes; quatro screenshots claros mostram grupo Foundation e rolagem lenta. Não concluiu teste de navegação. O resultado não mede desempenho físico.
- Em vez de ampliar tentativas de scroll, separa diretório da tela Style: entrada acima dos pickers e página de referência com três seletores Foundation/Optics/Motion, cada uma com o grupo correspondente, header compacto e retorno via botão/BackHandler. Mantém nomes, rotas, componentes e extras. Roteiro verifica todos os rótulos de cada grupo sem scroll na fixture de 440dpi, retorno a Style e abertura real do Reduced morph lab. Sem alteração de biblioteca, consumidores ou pins. CI e capturas pendentes. Próxima: conferir CI, executar directory_review no novo SHA e ajustar se faltar alcance.
- Auditoria inicial de viabilidade WASM: 54 arquivos Kotlin do módulo designsystem e 32 do backdrop; 19 e 11, respectivamente, importam android.*, androidx.activity.* ou androidx.core.* (contagem conservadora; não é inventário completo de incompatibilidades). BackdropEffectScope/DrawBackdropModifier/RuntimeShaderCache/effects e highlight dependem de android.graphics.RenderEffect/RuntimeShader e Build SDK. Gradle atual Android-only. Não é viável simplesmente publicar o AAR como wasm; requer separar código comum e backend óptico web com contrato de equivalência. Não duplicar componentes para simular paridade. Próxima fatia independente: inventariar dependências transitivas e propor prova de compilação de primitiva comum antes de portar shader.

## R7 — rodada 039
- Catálogo do diretório separado aprovado 49703871666; review 49704894141 disparado para SHA ed1838b, pendente. Sem afirmar alcance completo até captura.
- Primeira prova WASM isolada em spikes/wasm-foundation: Kotlin 2.3.21/Compose Multiplatform 1.11.1/Gradle 8.14.3 candidatos, sem alteração da toolchain Android. Allowlist de sete arquivos originais (spacing, feedback, seleção, slider, toggle, teclado, resolução óptica) compilados diretamente no commonMain. Quatro testes de contratos executáveis no Chromium via wasmJsBrowserTest. Workflow separado, sem publicação ou migração Maven/Android/Pages; código compartilhado não copiado. Ignora somente caminhos do spike no workflow Android. Não demonstra componente renderizado, material, acessibilidade web ou paridade óptica. Próxima: verificar CI e corrigir problemas de compatibilidade, revisar diretório, identificar closure de primitiva visual e comprovar renderização real. Hardware pendente.

## R7 — rodada 040
- Directory 49704894141 (artifact 16956103916) aprovado nos dois temas: 13/13 rótulos sem scroll, retorno e abertura real do Reduced morph; oito PNGs inspecionados. Contraste de ícones e barras de sistema escuro ainda merece refinamento; não aprovar artisticamente.
- WASM foundation 49705096401 (artifact 16957530809) aprovado: XML reporta quatro testes wasmJs/browser/ChromeHeadless158, 0 falhas/erros/skips. Sete arquivos originais compilados; não renderização.
- .41 candidata extrai GlassTickVisual, corpo existente do GlassTick, para arquivo comum com ink/accent/vector/motion explícitos. Wrapper Android preserva assinatura, valores e animação existentes; não muda óptica. Spike compila o mesmo arquivo (oitavo), usa ícone Rounded.Check multiplataforma e fixture ComposeViewport com estado controlado. Workflow compila distribuição WASM e captura claro/escuro off/on/off, exige resposta wasm e mudança de pixels no glyph após cliques. Sem publicação Pages automática do spike. CI Android/Maven e WASM pendentes. Próxima: revisar ambas plataformas, verificar imagens e comparar Android .40/.41; corrigir contraste catálogo separadamente. Sem consumidores; física/RTL e shaders web pendentes.

## R7 — rodada 041
- Android .41 CI 49706461830 e Maven 49706461862 aprovados. Selection review 49707760322 disparado no SHA 9e067bf para inspeção de regressão do Tick.
- WASM 49706461976: contratos e distribuição compilados, duas respostas .wasm HTTP 200, screenshots light-off/light-on (artifact 16957742666) mostram renderização e mudança do glyph e texto por clique. Gate de pixels exatos do accent reprovado com indicação hover visível sobre a linha; não comprova ainda paridade de cor ou dark/restored. Move o ponteiro para fora após cada clique e conserva limiares de cor originais; imprime pixels selecionados antes da asserção. Repetição pelo CI, sem alteração do código visual compartilhado.
- Catálogo: SettingIcon desenha glyph branco invariável; substitui tile inkSoft (claro demais no tema escuro) por cores opacas azul-ardósia de contraste calculável, incluindo entrada Laboratories; aplica LabSystemBars apenas na página do diretório, restaurando flags ao sair. Recaptura Android pendente. Sem mudança de biblioteca, versão, consumidor ou backend óptico. Próxima: conferir CI, pixels WASM nos dois temas, seleção Android e diretório corrigido. Não publicar preview WASM antes de passar gate.

## R7 — rodada 042
- WASM 49707839641 (artifact 16958163951) aprovado: estados off/on/restored nos dois temas, pixels accent em repouso 0/298/0 claro e 0/320/0 escuro, respostas WASM e ausência de page errors. Android selection .41 49707760322 aprovado; não afirmar equivalência pixel a pixel entre plataformas. Contraste catálogo CI 49707839571 aprovado, recaptura 49709063661 disparada.
- Integração Pages candidata: exemplo GlassTick carregado somente sob solicitação em iframe com link de página própria, layout do fixture limitado em larguras estreitas. CI Pages compila/testa o mesmo SHA, copia a distribuição gerada para subpath previews/tick, exige gates de browser existentes, teste standalone e interação embutida desktop claro/escuro/mobile escuro sob prefixo, antes do deploy. Publica exatamente staging testado, não PNG nem CSS simulando componente. Versão documental .41; nenhum módulo Android ou consumidor alterado. Próxima: conferir gates e deploy, mostrar previews reais, revisar contraste Android; avaliar próxima primitiva compartilhada e backend óptico sem prometer equivalência.

## R7 — rodada 043
- Pages 49709366469 build/deploy aprovados, artifact 16959101210; probe 49709366391 aprovado. Tick interativo publicado em previews/tick/ com testes desktop claro/escuro e mobile escuro. Diretório de contraste 49709063661 artifact 16957709514 aprovado claro/escuro; 13 rótulos, retorno e abertura, ícones opacos e barras do sistema mais legíveis nas capturas. Não mede contraste em todas as superfícies.
- .42 candidata extrai desenho de GlassRadio em GlassRadioVisual com ink/accent/motion explícitos, mantém wrapper Android com modificadores size/pressable/semantics originais. Web reutiliza o mesmo arquivo e selectableGroup/selectable em duas escolhas exclusivas, sem portar pressable/haptics. Preserva fixture/ROI e gates Tick; acrescenta testes de exclusividade e retorno Radio, independência Tick, standalone e embedded. Frame web cresce para 400px. CI Android/Maven e WASM/Pages pendentes; base Maven documental fica .41 até confirmação .42. Sem consumidores. Próxima: conferir resultados, comparar Android e capturas reais web, depois investigar backend óptico independente. Não declarar paridade completa.

## R7 — rodada 044
- .42 CI/Maven 49710608616/49710608315 aprovados; WASM probe 49710608386 artifact 16959252079 e Pages 49710608391 aprovados; Tick/Radio com escolhas exclusivas e independência publicados, dez PNGs reais nos dois temas. Review Android semântica/arraste 49711590934 disparado. Reference atualiza coordenadas .42.
- Prova óptica independente em spikes/wasm-optics usa RuntimeEffect/RuntimeShaderBuilder do Skiko para compilar fontes originais de refração, dispersão e dispersão escalada. Gerador remove apenas anotações IDE JVM, preserva literais e registra SHA256. Fixture de raster software com shader filho procedural; verifica núcleo invariável, alteração no rim e por dispersão, equivalência escala 1. Não é implementação de captura de backdrop, não usa GPU como evidência, não publica exemplo óptico no Pages, não muda Android/Maven ou consumidores. CI e compatibilidade pendentes. Próxima: verificar execução real, ajustar se necessário, mostrar artefatos e avançar para preview Compose de shader apenas quando contrato passar; sem afirmar paridade AGSL/SkSL.

## R7 — rodada 045
- Android .42 selection accessibility 49711590934 aprovado (artifact 16960670484); Pages 49711869269 e foundation 49711869282 aprovados. Mantém coordenadas e consumidores.
- Optics probe 49711869252 reprovado em compileTestKotlinWasmJs: awaitSkiko é internal na dependência resolvida, além de inferência de tipo Promise. Nenhum shader foi executado. Substitui por callback público documentado onWasmReady, com suspendCancellableCoroutine e proteção de cancelamento. Preserva fontes originais, fixture, todos os gates de pixels e limpeza. Compatibilidade da API na versão resolvida e execução SkSL ainda pendentes; não afirmar falha ou sucesso dos shaders. Próxima: conferir compilação e raster contract, inspecionar resultados, só então avançar para preview óptico real. Sem alterações Android, Maven ou Pages.

## R7 — rodada 046
- Optics probe 49713076211 (artifact 16959808342) aprovado: XML 1/1 wasmJs/browser/ChromeHeadless158 sem falhas, rimChanges=9685, chromaticChanges=3040; núcleo invariável e dispersão escala 1 equivalente no ROI. Shader literals originais preservados. Não é paridade Android, GPU ou captura.
- Prova visual candidata: executável ComposeViewport no spike óptico, ShaderBrush com Skia RuntimeEffect original, três painéis fonte/refração/dispersão; mesma fonte procedural muda fase 0→8→0 por clique. Recursos Skia vinculados à fase, descarte explícito; mantém teste raster. Gate browser exige respostas Wasm, núcleo igual, mudanças rim/dispersão, atualização do núcleo e restauração de pixels nos dois temas, seis PNGs previstos. Fixture desktop fixa 900×440 DPR1, sem backdrop real ou publicação Pages. CI pendente. Próxima: conferir distribuição e capturas, ajustar incompatibilidades; então investigar recording de camada Compose e coordenadas. Sem alteração Android/Maven/consumidores.

## R7 — rodada 047
- Optics visual 49714335325 falhou em compileKotlinWasmJs: ShaderBrush requer androidx.compose.ui.graphics.Shader, não org.jetbrains.skia.Shader. A documentação oficial do Compose Multiplatform 1.11.1 confirma a mudança de typealias para wrapper e conversão asComposeShader(). Aplicada somente na fronteira de desenho do fixture. Preservados shader Skia para child(), descarte, fontes e todos os gates de pixels. Prova raster anterior 49713076211 continua aprovada; nenhum novo frame visual foi capturado. Repetição CI pendente. Próxima: inspecionar capturas e métricas antes de implementar captura de camada. Não alterar Android/Maven/Pages/consumidores.

## R7 — rodada 048
- Optics visual 49715518646 aprovado, artifact 16960039966: seis PNGs inspecionados, claro/escuro e fases 0/8/restaurada; refração 9658 pixels, dispersão 3040, todos 14080 pixels do núcleo mudaram nos três painéis e ROI restaurada idêntica. Shader original efetivamente desenhado no Compose Wasm, sem comprovar GPU.
- Segundo espécime candidato registra texto e formas Compose em GraphicsLayer, captura explícita via toImageBitmap e fornece Skia Image como child dos shaders originais. Teste preserva gate procedural anterior, exige núcleo idêntico, refração/dispersão presentes, snapshot estável quando fonte muda, recaptura e restauração, retorno à prova procedural. DPR1, extent 256x160, descarte do shader/image e coroutine do escopo. Snapshot pode alocar bitmap/readback; não é backdrop contínuo nem zero-copy, não ativar em produção. CI e capturas pendentes. Próxima: verificar execução, investigar alternativa sem readback e transforms/clip antes de projetar backend contínuo. Sem alteração Android, Maven, Pages ou consumidores.

## R7 — rodada 049
- Capture 49716915652 compilou e mostrou texto/formas reais refratados, artifact 16962911980, mas falhou no gate de igualdade exata live vs lens. Inspeção do PNG: 1147/14080 pixels do núcleo diferentes em cada saída; MAE RGB 0,2887, 594 pixels com algum canal >3, máximo 32. Hipótese de diferenças raster/antialias não é causa conclusivamente provada. Não aprovar captura.
- Acrescenta quarto painel de referência com imagem capturada sem efeito no mesmo ShaderBrush; viewport capture 900x640 e procedural original 900x440. Exige igualdade exata núcleo referência→lentes, mantém gates rim/dispersão e inclui referência em stale/recaptura/restauração. Fidelidade live→snapshot separada, MAE <1 e proporção >3 <8%, limites provisórios de fixture escolhidos pelo agente, não aprovação perceptual. Repetição CI pendente. Não alterar Android, Maven, Pages ou consumidores. Próxima: revisar evidências e, se aprovadas, investigar captura sem readback/transformações; física pendente.

## R7 — rodada 050
- Captura 49718076007 aprovada (artifact 16961244309), dois temas: núcleo óptico exato vs snapshot; MAE live/capture .2887/.2142 e >3 594/307 de 14080 pixels, refração 3910/3959, dispersão 2268/2273. Stale/recaptura/restauração aprovados. Seis capturas de estados inspecionadas. Não equivale a GPU/backdrop contínuo.
- Candidato A/B acrescenta replay da mesma GraphicsLayer em Surface.makeRasterN32Premul reutilizável via CanvasDrawScope/asComposeCanvas, makeImageSnapshot como entrada direta, sem chamada explícita a toImageBitmap nesse caminho. Método anterior preservado; imagem/surface com descarte explícito. Ainda raster CPU e snapshot pode alocar/copiar, não zero-copy. Testes com mesmos estados, fidelidade, igualdade óptica exata e restauração por método; comparação de métodos com limites provisórios existentes. CI pendente. Próxima: verificar compilação e evidências, investigar superfície GPU/contexto e evitar trabalho por frame antes de escolher arquitetura. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 051
- A/B raster 49719307654 aprovado (artifact 16964035536). Ambos temas, fases 0/1: núcleo óptico exato, stale/recaptura/restauração aprovados. MAE live/surface .3599/.2976 vs bitmap .2887/.2142; MAE entre métodos .07552/.08608, máximo 3/2, nenhum pixel >3 no núcleo. Refração/dispersão com mesmas contagens, capturas inspecionadas. Sem ganho físico comprovado.
- Próxima otimização isolada no spike: LensPrograms opt-in reutiliza somente os dois RuntimeEffect imutáveis, chave fonte completa e lifetime da tela. Builders/child/uniforms ainda por espécime; default sem cache, sem mudanças no motor Android. Review A/B mantém Surface e fase 0/1/0 e exige ROI exata e logs de chamadas bem-sucedidas makeForShader (esperado 6 vs 2 em três capturas). Não representa tempo de compilação nativa/GPU/FPS; CI pendente. Próxima: verificar contagens, capturas e lifecycle, investigar render target GPU/contexto ou invalidação por revisão. Sem novo Maven, Pages ou consumidores.

## R7 / PE — rodada 052
- Cache 49720515700 aprovado (artifact 16963461881), claro/escuro: chamadas makeForShader 6→2, ROI exata nos estados 0/1/restaurado. Não mede tempo de compilação, GPU ou FPS.
- Candidato isolado de captura automática por revisão explícita no spike: manual default, ao habilitar e mudar revisão registra uma captura após confirmação do GraphicsLayer correspondente, espera limitada e cancelável; desabilita alterações de método/cache durante modo automático. Não usa loop periódico. Gate exige três novas capturas em 0→1→0, zero durante dois intervalos de repouso e após desabilitar, ROI exata vs Surface cache anterior. Revisions são fornecidas pelo fixture, não detecção genérica de draw/scroll; ainda raster software e snapshots/builders por alteração. CI pendente. Próxima: verificar eventos e imagens, investigar coordenadas e custo por frame antes de generalizar. Sem Android, Maven, Pages ou consumidores.

## R7 / PE — rodada 053
- Atualização por revisão 49721703543 aprovada, artifact 16964946232: ambos temas 3 capturas, zero extras em dois intervalos de repouso e após desativação, ROI exata vs surface/cache manual. Não é detecção genérica.
- Próxima prova isolada de coordenadas: lente 128x80 sobre snapshot 256x160, origem x16→112→16, y40, adaptador child eval(p+origin) sem alterar fontes ópticas, programas reutilizados e recursos locais descartados. Desenha sobre referência igual; exige núcleo e área externa à lente exatos, rim/dispersão presentes, imagem fonte e restauração exatas, zero recapturas ao mover. Apenas translação DPR1, dois estados discretos, não comprova movimento contínuo, transformações arbitrárias ou GPU. CI e capturas pendentes. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 054
- Lente posicionada 49723055962 aprovada (artifact 16965152557), dois temas: núcleo e área externa exatos, referência e restauração idênticas, x16→112→16 sem recapturas, refração 556/608 e dispersão 315/313 pixels. Capturas inspecionadas. DPR1, posições discretas.
- Remove trabalho redundante candidato por reuso opt-in do RuntimeEffect imutável do adaptador de coordenadas, independente dos dois programas ópticos. Cache por tela e fonte fixa, builders/uniforms/child locais, propriedade e descarte separados. Mantém caminho anterior e exige 3→1 chamadas makeForShader, pixels exatos nos três painéis completos, zero novas capturas. CI pendente. Próxima: confirmar A/B antes de animação/arraste contínuo, medir criação de builders e investigar GPU. Sem alteração Android/Maven/Pages/consumidores.

## R7 / PE — rodada 055
- Adapter A/B 49724259122 aprovado (artifact 16965432372): ambos temas, chamadas makeForShader 3→1 e três painéis completos idênticos, zero recapturas. Capturas inspecionadas.
- Candidato arraste horizontal real opt-in na lente com cache: draggable Compose, acumulador fracionário limitado [16,112], origem desenhada em pixel inteiro DPR1. Preserva toggle discreto e comparação anterior. Gate pointer down/move/up real nos dois sentidos exige três posições interiores distintas em cada direção, monotonicidade, núcleo/clip no meio, endpoints/restauração exatos, zero compilação de adaptador/programas ópticos e zero captura; repouso 2,5s sem rebuild. Contabiliza builders ainda criados por posição, não tempo/FPS. CI e capturas pendentes; investigar reuso de builders/alternativa sem raster antes de backend produtivo. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 056
- Drag 49725577508 aprovado (artifact 16964509861), dois temas: 22 posições ida + 20 volta, 126 builders, zero compilação e captura, x65 intermediário validado, extremos/restauração exatos e repouso sem rebuild. Previews inspecionados; sem medição FPS.
- Candidato opt-in de três builders reutilizados por snapshot/escopo único, sem compartilhar mutabilidade entre fontes/threads; uniforms fixos configurados uma vez, origin e child atualizados, shaders novos por posição. Teste raster compara fresh/reuse e reavalia shaders antigos após mutação. Browser mantém baseline, repete arraste e exige 3 builders iniciais/0 durante gesto, extremos exatos, núcleo/clip, zero recompilação/captura e repouso estável. Número de posições pode variar; não afirmar redução de tempo/GPU. CI pendente. Sem Android/Maven/Pages/consumidores. Próxima: confirmar segurança de snapshots, medir custo e investigar GPU/contexto antes de generalizar.

## R7 / PE — rodada 057
- Builder reuse 49727025026 falhou no segundo teste assíncrono (artifact 16965997586, XML 2 testes/1 falha, timeout 2000ms); contrato original passou. Nenhuma falha de pixel reportada, distribuição/captura não executadas. Não aprovar reuso.
- Hipótese de registro repetido onWasmReady no mesmo runtime: readiness compartilhada por módulo via CompletableDeferred lazy, registra callback uma vez, mantém conclusão entre testes, cancelamento individual não cancela sinal. Sem aumentar timeout ou modificar builders, shader, assertions e roteiro visual. CI pendente. Próxima: confirmar dois testes e A/B do gesto, medir custo por atualização se aprovados. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 058
- 49728097820 reprovou novamente no segundo teste (artifact 16966951746, 2/1 falha, timeout 2000ms); primeiro contrato aprovado. Sinal compartilhado não resolveu, causa não comprovada. Não aprovar reuso.
- Ajuste de harness: renderLens usa área real 128x80 integral (10.240 pixels, 75% menos leituras por render frente a 256x160), mantém todas posições e invariância dos shaders antigos, acrescenta teste não-vacuoso de mudança na translação. Checkpoints identificam espera do runtime e fases de raster. Orçamento de teste explícito 15s via karma.config.d/Mocha, antes 2s; não confundir prazo do teste com latência do motor. Contrato original full-size, implementação dos builders e gates visuais preservados. CI pendente. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 059
- 49729323088: raster 2/2 aprovado (artifact 16966773678), logs readiness e todas posições x16/65/112/16 concluídas, igualdade integral da lente e invariância de shaders anteriores. Browser falhou no gate pool_events vazio; artifact 16966524103 mostra Builders: recreate mesmo após clique. Não aprovar reuso no Compose ainda.
- Move seletor de builders para coluna central na mesma linha dos outros dois controles, dentro de viewport 900x880 já ativa; remove resize imediatamente antes da ativação. Hipótese de sincronização do resize não comprovada. Preserva comparação A/B, logs, contagem de builders, gates de gesto e pixels. CI pendente. Sem alteração Android/Maven/Pages/consumidores. Próxima: confirmar ativação e A/B, avaliar custo por atualização; GPU e física pendentes.

## R7 / PE — rodada 060
- Builder A/B 49730581151 aprovado (artifact 16967947368), ambos temas: mesma sequência 22 ida/20 volta, 126 builders baseline vs 0 durante gesto candidato, 3 na inicialização; núcleo/clip e painéis completos nos estados comparáveis inclusive x65 exatos, zero captura/compilação/rebuild em repouso. Capturas inspecionadas. Não é ganho FPS.
- Próxima fatia: instrumentação do custo síncrono de construção de PositionedFrame com relógio monotônico, fora do logging; amostras ns brutas, count, zeros, total, max, P50/P90/P95/P99 nearest rank, indicador de sequência igual. Exclui inicialização do pool, descarte, composição, draw, GPU, apresentação e input; relógio pode quantizar, A/B ordem fixa e uma repetição por tema, observacional sem gate temporal. Preserva gates ópticos e contadores. CI pendente. Próxima: revisar distribuição real e resolução do relógio, benchmark pareado alternado se necessário, investigar backend GPU. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 061
- Telemetria 49731918252 aprovada (artifact 16968706738), trajetórias idênticas 42 posições/método/tema. Construção síncrona claro 2,5→1,7ms e escuro 2,7→1,2ms acumulados; 18/26 e 15/30 zeros; quantização 0,1ms, uma repetição, ordem fixa. Redução observada agregada 44,2%, não ganho robusto de FPS.
- Candidato teste pareado em lotes: sequência real 42 posições, 8 sweeps/336 atualizações por lote, 6 pares AB/BA alternados, aquecimento dois sweeps/método, programas compilados e pool inicializado. Cronometra construção, contagem e descarte; zero recompilações e contagens exatas. Preserva contratos raster/visuais, sem gate de velocidade. Extrai JSON de XML com pares brutos, medianas e diferenças; exclui desenho, raster, GPU, input, apresentação e custo inicial do pool. CI pendente. Próxima: avaliar resultados e variabilidade antes de investigar novo backend. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 062
- Benchmark 49733172920 aprovado (contratos 16968894579, visual 16969670573): 6 pares x336 por método, 4032 atualizações; medianas 9,65→2,40ms (-75,13%), diferença pareada mediana 7,25ms, totais 78,5/15,9ms, nenhum lote zero. Primeiro lote 30,5/3,4ms atípico, reuso melhor nos seis; inclui construção/contagem/descarte, exclui draw/GPU e inicialização do pool. Não é ganho FPS.
- Próxima investigação separada: instrumenta getContext efetivamente chamado no realm da página (canvas HTML/OffscreenCanvas), sem solicitar contextos extras; após renderização coleta tipo, tamanho e renderer se disponível. CDP SystemInfo.getInfo identifica ambiente do navegador, não surface específica. Executa fixture procedural e captura real com gates existentes em Chromium default e controle --disable-gpu; default deve passar, controle registra falha se houver. Contextos de workers podem escapar; ausência não prova software, flag não garante backend. Exporta JSON e capturas em artifact separado. CI pendente. Próxima: interpretar contexto observado e delimitar superfície GPU compatível antes de implementar. Sem mudanças Android/Maven/Pages/consumidores.

## R7 / PE — rodada 063
- Backend 49734503098 aprovado (artifact 16969957416): HTMLCanvasElement WebGL2 900x640, ANGLE Vulkan SwiftShader, default e --disable-gpu mesmos renderer e gates (procedural 9658/3040, captura 3910/2268, MAE 0,2887). Não é A/B de hardware.
- POM Compose 1.11.1 WASM exige Skiko 0.144.6; fontes Maven exatas inspecionadas: Surface.makeSurface/recordingContext disponíveis, Canvas.surface ausente (upstream #1313, 7eef65916a). Não criar DirectContext concorrente nem depender de API master. Alternativa disponível: PictureRecorder reproduz GraphicsLayer em Picture imutável, Picture.makeShader CLAMP/NEAREST, extent 256x160, ownership no espécime, fechamento após shaders; método experimental opt-in, defaults bitmap/raster preservados. Sem toImageBitmap/makeImageSnapshot explícitos no novo caminho; raster/cache internos possíveis. Gate mantém todos anteriores e verifica três capturas picture, stale, alteração/restauração, núcleo e fidelidade comparada ao Surface, reuso de programas. CI pendente. Próxima: inspecionar pixels e custo; se falhar, não promover. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 064
- Picture 49736098792 compilou, falhou no primeiro gate de fidelidade claro: MAE 70,304498, 14.080/14.080 pixels do núcleo acima de 3; artifact 16970940982 screenshot confirma fonte viva e três painéis vazios. Contratos raster e baseline até gesto claro passaram; escuro não executado. Picture reprovado, não promover.
- Diagnóstico isolado na fixture opt-in: contagem aproximada de operações do Picture, replay direto do Picture capturado, controle nativo de duas cores e replay/shader desse mesmo controle. Captura e JSON com amostras e diferenças antes do gate original (inalterado). Permite distinguir recording/replay e sampling; sem presumir causa, alterar shaders ou flexibilizar tolerância. CI pendente. Sem mudanças Android/Maven/Pages/consumidores.

## R7 / PE — rodada 065
- Picture diagnóstico 49737331644 reprovado (artifact 16970569424): replay direto do GraphicsLayer em Picture exato no núcleo, 0/14080 diferenças; Picture shader 14080/14080 diferentes, MAE 70,304498; controle nativo replay funciona, shader vazio MAE 146,30303. Falha isolada ao caminho Picture-as-shader neste ambiente, causa nativa exata não comprovada. Não promover.
- Quarentena: seletor normal só bitmap/raster; botão diagnóstico explicitamente não aprovado, desabilita automático/gesto óptico para Picture. Suite regular mantém todos gates previamente aprovados nos dois temas, reporta pictureShader.status=not-run com motivo, não sucesso. workflow_dispatch picture_probe=true reexecuta candidato com gates estritos intactos, não mascara falha. Próxima: validar regressão normal, avaliar alternativa de backend sem dependência de API não disponível; avançar tarefas independentes do catálogo. Sem Android/Maven/Pages/consumidores.

## R7 / PE — rodada 066
- Regressão após quarentena 49738652358 aprovada (visual 16972100609, contratos 16971692069, backend 16971536300), pictureShader.status=not-run explícito nos dois temas. Caminho reprovado continua isolado, GPU física bloqueada.
- Reference: corrige texto .41 obsoleto com evidência .42 (49710608386/49710608391/49711590934), adiciona registro da óptica e Picture reprovado. Fixture WASM Tick usa toggleable Role.Checkbox; Radio mantém selectableGroup/selectable, outline de foco sem mudar glyph/geometria. Gate standalone Tab real e pixels do foco, Espaço alterna Tick e seleciona segundo Radio independente; preserva testes de ponteiro, cores, embedded/mobile. Capturas de teclado no artifact Pages. Compilação/teste/publicação pendentes; leitores de tela e físico não comprovados. Sem Android/Maven/consumidores. Próxima: revisar CI/capturas, corrigir traversal se necessário e avançar componentes compartilháveis.

## R7 — rodada 067
- 49740033047/49740033037 falharam em Space no tema claro, Pages deploy skipped. Artifact 16971942966: foco via Tab confirmado, screenshot mostra Tick selecionado após Espaço; 298 pixels RGB 65/101/72 no estado sem foco tornam-se 298 pixels RGB 58/91/65 sob indicação de foco (background 242/244/237→217/219/213). Falso negativo do comparador RGB, não falha comprovada da ação. Radio/escuro de teclado não executados.
- Corrige harness sem mudar componente ou limiar: mantém Tab/Shift+Tab real e verificação de outline; captura estados focados, transfere foco por teclado e verifica glyph sem foco com os mesmos gates de ponteiro para Tick on/off e Radio exclusivo. Sem clique para ativar. Pages coleta capturas mesmo em falha, deploy continua condicionado a build. CI pendente. Próxima: validar ambos temas, sequência completa e integração; avançar componentes só após revisão. Sem Android/Maven/consumidores.

## R7 — rodada 068
- Keyboard 49741447496 (16971683653) e Pages 49741447336 (16973245912) aprovados; capturas reais inspecionadas claro/escuro Tab/Shift+Tab, Espaço, exclusividade e foco. Embedded desktop/mobile aprovado, leitores de tela pendentes.
- .43 candidata extrai GlassSliderTrack do Android: duas boxes originais, shape Capsule, modifier layerBackdrop, interação de tap e progress de drag preservados pelo wrapper; thumb óptico e drag inalterados. Web reutiliza o mesmo arquivo, shape circular explícito, LTR, toque/setas e helpers acessíveis originais. Não é GlassSlider completo. Gate visual extensão 50/25/75% e 80/75% por setas, embedded desktop/mobile respeita largura real; mantém gates Tick/Radio. Iframe 480px e documentação candidata, base verificada permanece .42 até confirmação Maven. CI Android/Maven/WASM/Pages pendentes. Próxima: revisar compilação e capturas, corrigir diferenças, executar selection_accessibility_review no SHA .43. Nenhum consumidor alterado; GPU/validação física pendentes.

## R7 — rodada 069
- .43 validada/publicada (Android 49742939173, Maven 49742939180, WASM 49742938922 artifact 16973876135, Pages 49742938943 artifact 16973019852); previews claros/escuros 25/75/80% inspecionados. Review selection_accessibility_review 49743958647 em execução.
- Reference corrige base verificada .43. Candidato web-only adiciona polegar opaco 40x24 com contorno/sombra, viagem limitada, arraste absoluto down/move/up com clamp e preserva toque/setas. Sem alterar trilha compartilhada, Android, pins, Maven. Gate de scanline exclui somente footprint esperado do polegar e sombra, mantém tolerância e acrescenta prova de fill/posição do polegar; gesto real em estado intermediário, soltura e extremos fora dos limites, Tick/Radio independentes; capturas no Pages. Não é paridade óptica nem física. CI pendente. Próxima: revisar regressão Android .43 e capturas web; corrigir antes de avançar.

## R7 — rodada 070
- .43 review Android 49743958647 aprovado (16972619207). Polegar/arraste WASM 49744250733 (16973968241) e Pages 49744250644 aprovados, capturas claro/escuro 0/50/100% inspecionadas. Estado de foco/limites e seleção independente preservados.
- Refinamento web-only: pega do polegar preserva contato inicial e usa delta/travel (largura menos 40dp); toque fora do polegar conserva ajuste absoluto. Sem salto na pega de borda, travel zero preserva valor; geometria, trilha, teclado e Android/Maven inalterados. Gate standalone de pega 75%, deslocamento +5%, reversão, arraste e extremos; embedded mede largura real e +10%, inclusive viewport mobile. Não é teste de touchscreen físico ou paridade óptica. CI/novas capturas pendentes. Próxima: revisar resultados e avançar família de seleção compartilhável; sem consumidores.

## R7 — rodada 071
- Refinamento contato 49745675110 (16973977902), Pages 49745674988 (16975020624) aprovados; previews claro/escuro pega 75→80→75 inspecionados, embedded largura mobile. .43 segue publicada.
- .44 candidata extrai GlassToggleTrack original 64x28: ordem layerBackdrop/clip/drawBehind/size e progress no draw preservados, Android gesto, thumb e assinatura inalterados. Web usa o mesmo desenho com cápsula, thumb opaco 40x24, animação, toggleable Role.Switch e foco visível. Gate on/off por clique e Espaço, transferência de foco para comparar cores originais e independência do Slider/Radio/Tick; embedded usa largura real desktop/mobile. Iframe 590px, evidências coletadas; .43 base verificada até publicação. Sem paridade de arraste óptico, haptics, leitores de tela ou físico. CI pendente. Próxima: verificar Android/Maven/WASM/Pages e capturas, review selection_accessibility no SHA .44. Sem consumidores.

## R7 — rodada 072
- .44 publicada: Android 49747128858, Maven 49747128758, WASM 49747128806 (16974852498), Pages 49747128834 (16973924931) aprovados; capturas claro/escuro de off/on/foco inspecionadas. Android review 49748250921 disparado, pendente.
- Candidato web-only: atualiza Reference para base .44 verificada, adiciona gesto no track do switch reutilizando advanceToggleFraction/resolveToggleRelease, travel 20dp e limiar horizontal 3dp; progresso direto ao segurar e spring na soltura. Pai toggleable preservado para label/teclado; consumo evita duplicidade, vertical/cancelamento não deve cometer valor. Gates de arraste curto, meio, ida/volta, vertical e toque label, independência dos controles, mantém testes anteriores e embedded/mobile. CI/capturas pendentes; limiar é escolha experimental, sem alegação de paridade óptica, haptics, leitor de tela ou físico. Sem Android/Maven/consumidores. Próxima: verificar review Android, CI/capturas e corrigir falhas antes de ampliar.

## R7 — rodada 073
- .44 review Android 49748250921 aprovado (16976405102). WASM 49748597762 e Pages 49748597775 falharam em posição intermediária claro; deploy não aprovado. Artifact 16976330798: polegar centralizado durante pressão, RGB 229/229/229 vs branco 255 em repouso, comparador >=247 retorna zero. Toque/teclado e arraste curto passaram; reversão/vertical/escuro ainda não exercitados.
- Corrige apenas gate intermediário: amostra platô neutro brilhante central, exige contraste com trilha descoberta dos dois lados e conserva contagem estrita nos quatro probes geométricos. Verificação offline com PNGs reais aceita midpoint e rejeita off, drag-short e on. Sem mudança de componente, limiar de gesto, sequência ou gates finais. CI pendente; próxima rodada verificar ambos temas e cancelamento antes de expandir. Sem Android/Maven/consumidores.

## R7 — rodada 074
- Switch 49750107979 (16976212292), Pages 49750107987 (16975713974) aprovados; capturas claro/escuro midpoint/on/off inspecionadas; reversão, vertical e independência aprovadas. .44 publicada, review Android aprovado anteriormente.
- .45 candidata extrai somente LoadingIndicator original do GlassLoader em GlassLoaderIndicator, preserva wrapper Android, tamanho 78%, polígonos, cor, entrada e óptica. Reference adiciona espécime independente carregado sob demanda no mesmo binário WASM via query, recipiente opaco, inicia/para explicitamente, fallback estático se prefers-reduced-motion na abertura. Gates de pixels em cinco estados, movimento vs reduzido, restauração exata e repouso; embedded desktop/mobile, remoção iframe, preserva seleção. Sem alegação de FPS, leitores de tela, paridade óptica ou físico. CI Android/Maven/WASM/Pages pendentes. Próxima: revisar compilação/capturas e verificar regressão Android do loader. Sem consumidores.

## R7 — rodada 075
- .45 Android 49751827138 e Maven 49751827474 aprovados; WASM 49751827545/Pages 49751827930 falharam na compilação por ExperimentalMaterial3ExpressiveApi interno e LoadingIndicator/Defaults ausentes. Deploy não executado, nenhum preview de loader.
- Auditoria POM e source jars Maven: org.jetbrains.compose.material3:material3-wasm-js:1.11.0-alpha07 contém annotation pública, overload indeterminado com modifier/color/polygons e sete polígonos originais. POM Compose 1.11.0-beta03/Kotlin 2.3.20 compatibilidade candidata com toolchain 1.11.1/2.3.21; 1.13.0 requer Compose 1.13.0/Kotlin 2.4.20, descartado como upgrade amplo nesta fatia. Pin explícito somente Material3 no spike WASM a 1.11.0-alpha07. Preserva implementação original e todos gates seleção/feedback, Android/Maven .45 imutáveis; risco alpha e paridade pendentes. CI pendente. Próxima: validar compilação e regressão seleção, capturas loader animação/reduzido/parada e Pages; se incompatível, isolar loader. Sem consumidores.

## R7 — rodada 076
- WASM 49753365740 aprovado com Material3 1.11.0-alpha07 (contratos 16979075014, PNG 16977647032); regressão Tick/Radio/Slider/Toggle aprovada. Loader claro diferenças ROI [100,166,182,220], escuro [85,188,180,214]; reduzido [0,0,0,0] em ambos, parada restaura repouso exato e permanece estável no intervalo amostrado. Capturas reais inspecionadas. Não comprova FPS, GPU física, leitura de tela, paridade óptica ou mudança dinâmica de preferência.
- Pages 49753365912 falhou na resolução Maven Central HTTP 429 do POM Material3, antes de compilar; deploy skipped. Não é falha de API confirmada. Corrige coordenadas verificadas .45 e documentação de evidência standalone, mantém dependências e todos gates. Push normal repete Pages sem retry concorrente. Review Android catálogo .45 separado (APK run 49751827138), sem novo Maven. Próxima: conferir Pages/integração e captura Android; se bloqueio externo persistir, registrar e avançar tarefa independente. Sem consumidores.

## R7 — rodada 077
- 49754953109 WASM, 49754953181 Pages (16979420943) e 49754950051 catálogo Android (16978592472) aprovados. HTTP 429 resolvido sem mudar dependência; publicação Pages concluída. Review Android geral de Controls/dialog/custom, não gate isolado de GlassLoader.
- Candidato web-only: media query prefers-reduced-motion observada via listener único por montagem, leitura inicial, DisposableEffect remove listener no descarte. Estado running independente da preferência, sem polling. Gate standalone em ambos temas alterna animado→estático→animado sem reload ou novo clique, cinco frames por estado e restauração exata após stop; mudanças enquanto idle não podem iniciar indicador. Mantém gates originais e embedded. CI pendente; descarte efetivo do listener e custo em background não medidos. Sem paridade óptica, leitores de tela, validação física, alteração Android/Maven ou consumidores. Próxima: revisar CI, capturas e ampliar feedback.

## R7 — rodada 078
- 49756582519 WASM (16979482636) e 49756582437 Pages (16978509694) aprovados; capturas reais animado→estático→animado→repouso nos dois temas inspecionadas, mudança de preferência sem reload e idle preservado.
- .46 candidata: extrai Row original GlassToastContent (padding, weight da mensagem, espaçador e ação opcional) via slots, mantém modifier, óptica, luminância, motion, texto e GlassPill Android. Web adiciona espécime opaco no feedback, ação Undo, variante sem ação, liveRegion polite, entrada reduzida e expiração 6s com cancelamento na substituição. Estado/duração apenas fixture, não altera API de lifetime Android. Gates reais de pixels, ação/dismiss, expiração/substituição e status independente em claro/escuro e embedded. Reference 510px, .45 base verificada até publicar .46. CI Android/Maven/WASM/Pages pendente; validar capturas e corrigir antes de ampliar. Sem consumidores, paridade óptica/leitores de tela/físico pendentes.

## R7 — rodada 079
- .46 Android 49758322422/Maven 49758322469/WASM 49758322494 (16979994591)/Pages 49758322476 (16979919390) aprovados. Capturas de Toast com/sem ação, Undo, substituição e expiração claro/escuro inspecionadas; Reference publicada.
- Candidato web-only: expiração suspensa enquanto ação possui foco, novo intervalo integral 6s no blur; restaura foco ao gatilho Show undo antes de remover ação focada. Contorno de foco próprio. Gate Tab/Espaço real: mantém ação além de 6s, aciona uma vez, reabre pelo foco restaurado, segundo foco mantém, blur concede prazo e expira sem ação. Preserva testes anteriores. Atualiza coordenadas verificadas .46 e evidência de movimento dinâmico. Política do espécime escolhida para acessibilidade, não declaração WCAG/leitor de tela; CI/capturas pendentes. Sem alteração Android/Maven, consumidores ou dispositivo físico. Próxima: revisar CI e ampliar feedback/navegação.

## R7 — rodada 080
- Toast foco 49759994137 (16981700179) e Pages 49759994243 (16980993236) aprovados, deploy concluído. Capturas de foco além do prazo, ação e reabertura inspecionadas nos dois temas. .46 publicada.
- .47 candidata extrai apenas filhos visuais das células ópticas de GlassTabs e tabLabelReveal compartilhado; mantém sólidos, gesto, fontes ópticas, cores e API Android. Web route independente com três destinos, seleção exclusiva, cápsula opaca animada, preferência reduzida observada, teclado Tab/Espaço. Gates de pixels de cápsula, mudança de rótulo, seleção e integração responsive, lazy mount/remove. Sem alegar paridade óptica, drag, haptics, leitor de tela ou físico. CI Android/Maven/WASM/Pages pendentes; próxima rodada revisar capturas e regressão Android tabs. Sem consumidores.

## R7 — rodada 081
- .47 Android 49762072865 e Maven 49762072795 concluídos com sucesso no SHA c34ef7455864f25b57996602e4a0f1bf00dea334. WASM 49762072799 e Pages 49762072933 ainda em execução na revisão inicial; sem aprovação visual antecipada.
- Review Android funcional separado: usa APK exato .47 e TabsOpticalLab existente sem iniciar experimento A/B; sequência Read→Notes→Index→Read nos dois temas, captura screenshot/UI tree por estado e verifica unicidade do alvo semântico, seleção exclusiva, ação e foco acessível via verificador existente. Sem habilitar otimização reprovada, sem alegação de ganho de desempenho. CI pendente. Próxima: inspecionar evidência WASM/Pages e review Android; corrigir antes de ampliar. Sem alteração de biblioteca, Maven ou consumidores.

## R7 — rodada 082
- .47 WASM 49762072799 (16982266389), Pages 49762072933 (16982447379, deploy aprovado), review Android 49763615290 (16981429986) aprovados. Capturas reais Read→Notes→Index→Read verificadas nos dois temas; caminho óptico default, unicidade e seleção semântica, não benchmark.
- Candidato web-only: setas horizontais transferem foco e selecionam a partir da célula focada, wrap nas pontas, Home/End primeiro/último, direção lógica Compose. Mantém Tab/Espaço/ponteiro. Gates novos de rótulo contra capturas estáveis, contorno de foco, retargeting rápido, preferência reduzida dinâmica e estabilidade ROI; não comprova continuidade quadro a quadro, leitor de tela, RTL físico ou GPU. Reference corrige coordenadas .47 e evidências. CI pendente; sem alteração Android/Maven/consumidores. Próxima: verificar CI e previews, corrigir antes de ampliar gesto.

## R7 — rodada 083
- WASM 49765542694 (16984280580) e Pages 49765542920 (16984186230, deploy aprovado) passaram. Setas/wrap/Home/End, foco, retargeting e movimento reduzido confirmados. Capturas revelam tint retangular fora da cápsula em foco.
- Candidato somente web: clip da célula à cápsula, mantém feedback e foco. Gesto em Initial pass preserva clique dos filhos até slop horizontal 6dp, apenas pega na cápsula visível; deslocamento relativo ao contato, posição limitada e RTL lógico, confirmação pelo destino mais próximo na soltura, estado transitório limpo em cancelamento. Teste de pixels do canto, centro da cápsula em pega/movimento/soltura, rótulo imutável até confirmar, reversão e vertical. Gates anteriores preservados. CI pendente; não comprova continuidade frame a frame, físico/RTL real, leitor de tela ou paridade óptica. Sem Android/Maven/consumidores. Próxima: revisar capturas e corrigir se necessário.

## R7 — rodada 084
- 8aebf5e: WASM 49767814278 e Pages 49767814178 ainda em execução na revisão inicial; contratos e compilação standalone passaram, capturas de drag/foco pendentes. Não alterar gesto concorrente até evidência.
- Melhoria independente da Reference: busca ocultava cards sem desmontar iframes, podendo conservar runtime WASM e loader animado ocultos. Unifica ciclo de vida dos três espécimes lazy; filtro que mantém correspondência preserva iframe e estado, filtro que exclui remove browsing context e restaura aria-expanded/texto, limpar busca não remonta automaticamente. Teste integrado real nos três viewports: montagem, correspondência preserva contexto, exclusão detach, estado do botão e não remontagem; no feedback inicia loader antes de filtrar e verifica presença por pixels. Sem alegar medição CPU/GPU, preserva navegação, interação e gates anteriores. CI pendente. Sem mudança Android/Maven ou consumidores.

## R7 — rodada 085
- 49767814278 WASM (16985635181) e 49767814178 Pages reprovados no primeiro drag-grab, antes de mover; clip/foco claro passou. Capturas reais: fill 185/210/184 sem foco, 166/189/165 focado, 129/147/128 focado+pressionado. Falha de reconhecimento do estado pressionado; arraste integral não comprovado.
- Corrige comparador com variantes discretas de fill 1/.9/.78/.702 e tolerância original 3/canal, não threshold amplo; replay offline cinco PNGs reais claro: centros 78.0/78.5/78.5/179.73/280.99, contagens 492/462/462/457/452. Escuro pressionado previsto, não validado. Todos gates geométricos, estado, gesto, reversão e foco preservados; sem alteração no componente. Pages 49769013036 ainda em execução na revisão inicial, ciclo de vida não aprovado. Próxima: conferir nova execução e evidências claro/escuro, detach, corrigir falhas reais. Sem Android/Maven/consumidores.

## R7 — rodada 086
- WASM 49770578418 aprovado (16983734848): foco arredondado, pega, deslocamento, confirmação, reversão e vertical nos dois temas. Pages 49770578897 build aprovado, inclusive lifecycle de busca nos três viewports; deploy ainda na fila na revisão. Capturas mostram sobreposição do contorno estático da célula focada com cápsula deslocada.
- Candidato web-only: interação explícita e wash preto 12% arredondado durante pressão, desativa indicação padrão, mantém foco real até soltura; suprime contorno estático durante drag e desenha contorno único na cápsula, restaura foco no destino. Comparador mantém tolerância e gates geométricos, usa fill normal/overlay 12%, exige ausência do contorno antigo e presença do novo durante gesto, foco após confirmar/reverter. CI pendente. Sem afirmar continuidade quadro a quadro, paridade óptica, leitores de tela, GPU/físico. Sem Android/Maven/consumidores. Próxima: revisar capturas e publicar após gates.

## R7 — rodada 087
- d9a2d0f: contratos e distribuição WASM concluídos na execução 49772639750, capturas ainda pendentes na revisão inicial; Pages 49772639877 em execução. Não declarar aprovação do feedback visual antes de evidência.
- Melhoria independente de CI: separa gates de documentação, seleção, feedback, navegação e integração Pages (standalone separa seleção/feedback/navegação) após preparo único do Chromium; cada gate executa se preparo passou e job não foi cancelado, mesmo se outro gate falhou. Nenhum continue-on-error; falha permanece impeditiva do build/deploy. Preserva artefatos de evidência, compilação e scripts existentes. Resolve perda de diagnóstico observada nas falhas anteriores que impediam validar lifecycle. Sem alterar componentes, Android/Maven/consumidores; nova execução pendente.

## R7 — rodada 088
- Feedback único 49772639750 (16986552151) e Pages 49772639877 aprovados, deploy concluído. Capturas mostram contorno único durante arraste e foco restaurado nos dois temas. CI independente 49774254896 aprovado; Pages 49774255053 ainda pendente na revisão.
- .48 candidata extrai somente rótulo TextAction e precedência de tinta (primary+enabled branco, enabled ink, disabled faint), preserva GlassPill, dimensões, tipografia, defaults e callback Android. Atenção: sem alterar semântica disabled legada Android nesta fatia. Espécime web independente com três ações, altura hit 48dp/visual 42dp, estados primário/secundário/desabilitado, feedback pressionado e foco contrastante, clique e Espaço, contador de ação; testes de tinta Kotlin e snapshots dos estados, skip disabled, integração e lifecycle. Recipiente opaco, não porta óptica/gesto/háptica; nenhuma aprovação de leitor de tela. Coordenadas Maven pareadas .48 candidatas, CI pendente, sem consumidores. Próxima: verificar compilação, previews e regressão Android.
