# Validação incremental

> Gestão de tarefas: consulte o [TODO oficial do Design System](https://github.com/users/felipeolimadev/projects/1/views/12). Este documento preserva contratos, metodologia e registros técnicos históricos. Estados, prioridades e próximos passos mencionados em rodadas anteriores são snapshots daquelas rodadas, não um backlog vigente.

1. JVM: contratos, resolução de tokens, estados e políticas. Lint e inventário de API/ABI como gates a implementar.
2. Screenshot JVM: avaliar layout e semântica usando Roborazzi se a stack for compatível; não representa refração AGSL. Goldens existentes só mudam com revisão.
3. Android emulador: workflow manual Catalog visual review baixa APK assinado de run bem-sucedido (SHA explícito), não compila nem publica. Captura o catálogo real em claro/escuro, diálogo e variação de aparência. SwiftShader não é GPU física. Guardar hierarquia e log de falha. Nunca usar o script em dispositivo real.
4. Hardware: aguardar acesso para validação óptica, performance, háptica e comportamento real. Não ativar experimentos por padrão.
5. Aprovação: proprietário decide arte final. Verificar o pin efetivo de cada consumidor e exigir comparação antes/depois nas integrações autorizadas. Não atualizar consumidores automaticamente.

## Baseline binária preliminar (.14)
- Artefato original do run [49615477864](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49615477864), artifact 16914549538, SHA de origem 0c1c64aaa3ea272dc7844fbed27d1c4a936147cc. AAR SHA-256 5cfaba480649a9a738b178c095bf38f317de91d0f8e6815a556293d4dffe99d7. 116 classes nomeadas visíveis e 1459 declarações de membros JVM. Não equivale à contagem da API pública Kotlin.
- `docs/baselines/designsystem-artefact.14-jvm.json` foi extraído do AAR compilado com javap, não deduzido de fontes. Ferramenta `tools/inspect_jvm_api.py`; comparação do mesmo AAR produziu zero diferenças. Testes unitários das ferramentas: 5 aprovados.
- O workflow de validação emitirá snapshot e relatório de diferenças. Nesta etapa a comparação é informativa: inclui possíveis símbolos Kotlin internal e detalhes gerados pelo compilador, não cobre toda ABI/metadata Kotlin, recursos, argumentos default/inline semânticos, ou Backdrop separado. O artefato de referência não continha AAR próprio do Backdrop. Não declarar compatibilidade integral com base neste relatório. Revisar remoções e mudanças de assinatura antes de evoluir para gate bloqueante; adicionar verificação semântica/consumidores em fase posterior.
- Comando: `python3 tools/inspect_jvm_api.py CANDIDATO.aar --baseline docs/baselines/designsystem-artefact.14-jvm.json --output review/api.json --report review/diff.json`.

- Baseline visual .14: run 49625367041, artifact 16919897879, seis PNGs reais, temas claro/escuro, Controls, diálogo e custom appearance. Ver PERFORMANCE-ENGINEERING.md para a metodologia A/B e limites das novas métricas.

- Baseline JVM Backdrop .15 extraída do AAR real no artifact 16921882523, run 49628135088, commit 40e60fdc9f18f17770bb1aa5fa7719d655fc634e. SHA-256 defaebb1eed01074b17c8faa74e78100089751483e4c4791cc3b12499871d9fa; 55 classes e 460 declarações visíveis. Snapshot docs/baselines/backdrop-artefact.15-jvm.json, namespace com/kyant/backdrop/. Comparação informativa no CI; sem inferir compatibilidade integral. Comparação do DS .15 contra .14 indica mudanças apenas no modelo interno FrameReport.Result. A partir da .16, ambos os módulos terão testes JVM explícitos nos workflows.

- Candidato .17: Catalog visual review com export_review=true exige dois cenários e ambos os temas, salva contagens e PNGs reais de lentes encadeadas. Captura Controls padrão continua independente. Ver PERFORMANCE-ENGINEERING.md; não confundir reuso CPU com benefício GPU.

- R1.1: Theme foundation lab e captura manual theme_review=true. Comparar dois escopos e caminho legado, sem atribuir conformidade a testes de modelo isolados; revisar API/ABI e capturas de ambos os temas.

- R1.1: review 49639334096 (artifact 16925483133), dois escopos em claro/escuro funcionam visualmente no estado capturado. Correção de tipografia e barras de sistema na .20 candidata; não assumir conformidade de acessibilidade. A/B .18 repetido 49639339230 (artifact 16926808426): 24→16 registros e ROI idêntica por tema. A/B .19 49641598266 pendente.

- Harness dos laboratórios: launch verifica marcadores do pacote; em falha tenta guardar PNG, árvore, logcat, atividade, janela e progresso independentemente. Testes Python 7/7. Novo modo invalidation_review=true compara wash-only versus alterações de blur, sem confundir contagem de atualizações com FPS. Evidência Android pendente.

- DeadlinePressureTest: cinco testes JVM de deadline exato, histerese, duplicatas adjacentes, conflito, telemetria ausente e perda/ordem regressiva. .21 candidata ainda sem aprovação Android; host opt-in, não é substituição automática. Quickstep ANR confirmado em 49644014712 (artifact 16930195362); novo harness verifica foco do launcher.

- .21 aprovada 49646210459/49646211204. Invalidação A/B 49645886206: 24→0 criações wash, 12→12 blur, zero diferenças RGB em ROI de 768.000 pixels/tema. Exportação .19 aprovada 49646238742. .22 prepara três testes de fase e captura deadline_review=true; Quality Full, Performance Economy, Adaptive observado sem expectativa fixa. Relatório frame-phases.json não reconstrói caminho crítico.

- .22 CI/publicação aprovados; deadline_review 49659121931 pendente. .23 prepara testes de dimensões e workflow resolution_review=true, valida relação de área solicitada nos quatro alvos, registra imagens em claro/escuro; comparar texto e recorte, verificar GPU/Perfetto separadamente.

- .23 CI/publicação aprovados (49659599475/49659599737); resolution_review 49661274314 pendente. .22 review 49659121931 confirmou níveis fixos e transição por scroll nos dois temas, não Economy automático. .24 prepara quatro testes térmicos e observação real do status no Deadline Quality Lab; validação física pendente.

- .24 CI/Maven aprovados 49661612069/49661612030. Review .23 49661274314: área solicitada 2.662.000/1.498.464/665.984/166.980, oito registros em cada escala/tema. Texto e recorte preservados no estado final, blur difere; ver PERFORMANCE-ENGINEERING.md. .25 lens_resolution_review=true verifica uniforms e geometria do texto além de área; pendente.

- .25 CI/Maven 49663569594/49663569498 aprovados. Lens review 49665173086 pendente. Review térmico 49663267956 aprovado, transição Full→Economy→Moving→Full observada; sem prova física de aquecimento. .26 material_review=true verifica fonte ativa, ausência de trabalho óptico em três modos não ópticos, presença de blur e lens nos modos apropriados; três testes de resolução preparados.

- .26 CI/Maven 49665549041/49665549205 aprovados. Lens review 49665173086 aprovado; ROI mostra perda importante a 25%, não adotar automaticamente. Material review 49666987815 pendente. .27 tabs_review=true mede sequência animada, captura estado final e taps, exige três alvos acessíveis únicos e seleção final equivalente; teste de elegibilidade impede caminho opaco para alpha <1. CI e revisão pendentes.

- .27 CI/Maven 49667371876/49667371579 aprovados. Material review 49666987815 aprovado, ver contadores em PERFORMANCE-ENGINEERING.md. Tabs review 49668750210 pendente. .28 morph_review=true testa Back, ação única e solicitação de interrupção com exatamente um callback de conclusão por portal; quatro testes de gate preparados. Não substitui validação de animação física.

- .28 Maven 49669112169 aprovado; catálogo 49669112256 falhou por import ausente, corrigido sem republicar módulos. Tabs 49668750210 falhou no verificador, não demonstrou defeito do componente: árvore XML tem ação/seleção no pai focável de mesmo bounds. Novo gate valida alvos e seleção após tap, quatro testes Python adicionais.

- Catálogo .28 aprovado 49670989409. Morph review 49672263254 disparado. Tabs .27 49671005062: semântica e tap aprovados no claro, ROI RGB idêntica, gate de performance falhou (67→109 capturas, 153→59 criações). .29 atribui invocações de fonte por camada, acrescenta teste e coleta contrabalançada B/C/C/B em ambos os temas antes de avaliar gate; não reclassifica reprovação como sucesso.

- .29 CI/Maven 49672748977/49672749085 aprovados. Morph .28 49672263254 bloqueado por Quickstep visível, sem mCurrentFocus no dump; recuperação reforçada e teste adicional. A/B por camada 49673967230 pendente.

- Morph .28 review 49674170492 aprovado claro/escuro (três conclusões, uma ação). Tabs .29 49673967230 reprovado em performance apesar de semântica aprovada e tonal zerada; ver PERFORMANCE-ENGINEERING.md. .30 dispersion_review=true verifica atividade de uniforms dispersivos, área solicitada e geometria nativa do texto, dois testes de conversão/estrutura preparados. GPU física pendente.

- .30 CI/Maven aprovados 49675627126/49675627260; dispersão review 49676913654 pendente. Tabs usa export schema 2 do PerformanceLab e normaliza por frames canônicos válidos com identidade completa; três testes Python de denominador preparados. Gate agregado preservado; não equivale a apresentação física de frames.

- Dispersion .30 review 49676913654 aprovado: oito registros e 16 lotes dispersivos por escala/tema, bounds invariantes; 25% perda relevante. Catálogo normalizado 49677133532 aprovado, tabs_review 49678354194 pendente. .31 spacing_review=true verifica dimensões reais de linha/campo em dois escopos; três testes JVM preparados.

- .31 CI/Maven aprovados. Tabs normalizado 49678354194 concluiu claro/escuro com denominadores completos; melhora das taxas por frame, gate agregado reprovado. Spacing 49679947598 pendente. .32 reduced_morph_review=true verifica ciclo de vida com política explícita de movimento reduzido; três testes de precedência preparados, não mede fluidez ou apresentação física.

- .32 CI/Maven 49680310801/49680310893 aprovados, reduced review 49681539946 disparado. Spacing .31 49679947598 aprovado: 132/132px e 166/165px nos dois temas. .33 morph_interaction_review=true acrescenta cenário de switch que permanece aberto e executa uma única ação; três testes de gate de prontidão preparados. Não é prova de bloqueio de todos os gestos/foco durante a animação.

- .33 CI/Maven 49681916470/49681916119 aprovados. Reduced morph .32 49681539946 aprovado nos dois temas, sem evidência quadro a quadro. Reviews interação/spacing .33 49683112219/49683115416 pendentes. .34 feedback_review=true valida foco programático, alvo na árvore e ativação de linha, capturas claro/escuro; três testes JVM preparados.

- .34 CI/Maven aprovados; feedback_review 49684720654 disparado. .33 morph interaction 49683112219 e spacing 49683115416 aprovados; switch único sem fechar, dimensões preservadas e contraste visual melhorado. .35 selection_review=true verifica estados independentes de switch e rádio, captura também slider/tick; três testes de tokens preparados. Não comprova arraste/foco físico.

- .35 CI/Maven 49684997803/49684997805 aprovados. Selection review 49686128865 pendente. Feedback .34 49684720654 falhou no foco solicitado por toque; artifact 16947881200 preservado. Harness verifica foco via TAB/ENTER e árvore real; três testes adicionais, repetição pendente.

- Feedback .34 49686334525 e selection .35 49686128865 aprovados claro/escuro; alvo focado real, ação única e estados independentes. .36 selection_accessibility_review=true valida papel/estado do radio, SeekBar e arraste preservando outro escopo. Três testes JVM e dois Python preparados; SetProgress real via serviço de acessibilidade e físico pendentes.

- .36 CI/Maven aprovados; seleção/arraste 49689103216 pendente. .37 selection_keyboard_review=true exige foco real na árvore, 65→70→75→70→65 por setas, estado Spatial independente, dez capturas previstas; três testes JVM preparados. RTL lógico testado, físico pendente.

- .37 CI/Maven 49689312584/49689312626 aprovados; teclado 49690506571 pendente. .36 review 49689103216 bloqueado no gate que não reconhecia nós irmãos virtuais; XML confirma estado e papel. Novo verificador preserva unicidade, relação geométrica e estado explícito; três testes adicionais. Arraste ainda não executado.

- .36 review 49690710457 e .37 review 49690506571 aprovados claro/escuro; evidência de seleção, arraste 65→37 e teclado 65→70→75→70→65. .38 toggle_keyboard_review=true verifica foco, Enter/Espaço/D-pad central, toque, checked e independência; três testes JVM preparados. Não equivale a validação física ou TalkBack.

- .38 CI/Maven 49692146737/49692146916 aprovados. Toggle keyboard 49693076953 e morph 49693080218 pendentes. Novo toggle_drag_review=true verifica ambos sentidos, toque posterior, estado real e independência, dois testes Python. Não modifica a biblioteca.

- .38 teclado 49693076953/morph 49693080218 aprovados claro/escuro. Drag 49693231633 reprovado no primeiro gesto, checked permanece true. Baseline .37 49694534472 pendente. .39 candidata resolve soltura pela fração do gesto, três testes JVM preparados; CI e reviews pendentes.

- .39 CI/Maven 49694619988/49694620019 aprovados. .37 baseline drag 49694534472 reprovada no primeiro gesto claro; .39 drag/keyboard/morph 49695734848/49695738678/49695742778 em execução. Reference Pages: teste real Chromium de navegação, busca, responsividade e temas, screenshots desktop/mobile como artefato, sem confundir com Compose. CI pendente.

- .39 drag 49695734848 reprovado, artifact 16953140299. Correção síncrona insuficiente neste cenário. Não atribuir causa sem instrumentação dos eventos.

- Reference Pages 49696148738 aprovada e publicada; artifact 16951743848 (capturas reais Chromium, não Compose). .39 teclado 49695738678 e morph 49695742778 aprovados. Novo toggle_trace_review=true registra evidência do gesto antes do gate de estado, CI pendente.

- Catálogo instrumentado 49697359893 aprovado; toggle_trace_review 49698461704 em execução. catalog_directory_review=true valida acesso aos 13 laboratórios agrupados no catálogo, abertura real do laboratório reduzido e capturas claro/escuro; CI pendente.

- .39 trace 49698461704 artifact 16952334871 reprovado com diagnóstico: MOVE -6,574px, UP -74,426px, total -81px, consumo zero, nenhum callback. .40 candidata inclui delta final no acumulador do switch e restaura estado em cancelamento, três testes adicionais. Repetir trace/drag e regressões. Directory CI 49698653326 aprovado, review 49699793673 pendente.

- .40 CI/Maven aprovados 49699980388/49699980293, reviews trace/keyboard/morph 49700987250/49700990504/49700994365 pendentes. Directory 49699793673 bloqueado por ANR externo Quickstep antes da navegação; artifact 16954871446 preservado. Novo roteiro reutiliza recovery estrito; classificação do dump real e rejeição de ANR do catálogo verificadas. Repetição pendente.

- .40 trace/keyboard/morph 49700987250/49700990504/49700994365 aprovados. Trace confirma três callbacks por tema com delta UP dominante e estados corretos, oito PNGs revisados. Directory retry 49701102085 falhou por diferença de caixa no cabeçalho, XML real mostra DESIGN SYSTEM e Style; gate corrigido e teste de inicialização sem extra adicionado. Nova repetição pendente.

- Directory 49702512263: três rótulos alcançados de 13, quatro screenshots claros, gate reprovado. Diretório separado por família em catálogo candidato, verifica alcance sem scroll, retorno e abertura; CI/review pendentes. Reference .40 publicada 49702514217.

- Diretório CI 49703871666 aprovado; review 49704894141 pendente. WASM foundation probe preparado: sete arquivos originais, quatro testes de contratos, workflow Chromium isolado. Compilação/execução pendentes; não é preview nem equivalência visual.

- Directory 49704894141 aprovado, 13/13 em ambos temas e abertura real. WASM 49705096401 aprovado, quatro testes browser sem falhas; .41 candidata GlassTickVisual compartilhado com captura real Chromium e teste de pixels após clique; CI pendente. Não equivale a paridade óptica ou acessibilidade integral.

- .41 CI/Maven 49706461830/49706461862 aprovados. Selection review 49707760322 pendente. WASM 49706461976 compilou distribuição e mostrou clique real em light, mas gate de accent falhou com hover ativo (artifact 16957742666). Captura em repouso preparada, limiares mantidos. Diretório: tiles opacos de alto contraste com glyph branco e flags de barras scoped; recaptura pendente.

- WASM 49707839641 aprovado, pixels accent 0/298/0 claro e 0/320/0 escuro, seis PNGs. Android seleção .41 49707760322 aprovado. Catálogo contraste CI 49707839571 aprovado, recaptura 49709063661 pendente. Pages candidata testa distribuição standalone e embutida sob subpath antes do deploy, publicação/preview pendentes.

- Pages 49709366469 e WASM 49709366391 aprovados; diretório contraste 49709063661 aprovado. .42 GlassRadioVisual compartilhado; gates Radio exclusivos em ambos temas e embedded desktop/mobile, preservando Tick. CI e publicação pendentes; validação física/web integral pendentes.

- .42 CI/Maven 49710608616/49710608315, WASM 49710608386 e Pages 49710608391 aprovados. Radio/Tick compartilhados nos dois temas, Android extra 49711590934 pendente. Prova Skiko/WASM independente preparada, test-only raster e fonte original; não valida GPU, captura ou paridade.

- .42 selection accessibility 49711590934 aprovado; Pages 49711869269 e foundation 49711869282 aprovados. Optics 49711869252 falhou antes da execução por acesso a awaitSkiko interno; corrige inicialização via onWasmReady documentado, preservando gates e fontes. Repetição pendente.

- Optics 49713076211 aprovado, XML 1/1, rimChanges=9685, chromaticChanges=3040, núcleo invariável e escala 1 equivalente no ROI. Prova Compose ShaderBrush interativa preparada, exige seis capturas claro/escuro e igualdade/restauração; CI pendente. Não comprova captura dinâmica de backdrop ou GPU.

- Optics visual 49714335325 falhou na compilação por mudança de tipo Shader em Compose 1.11.1; usa asComposeShader() documentado sem alterar fontes, uniforms ou gates. Raster 49713076211 permanece aprovado; novo preview pendente.

- Optics visual 49715518646 aprovado (16960039966), 9658/3040 mudanças no ROI, 14080 pixels de núcleo atualizados por painel, restauração idêntica. Segundo espécime de snapshot real GraphicsLayer preparado, gates de núcleo, atualização explícita, estabilidade e restauração. CI pendente; não mede desempenho nem captura contínua.

- Capture 49716915652 falhou igualdade live→lens, artifact 16962911980. PNG comprova conteúdo capturado; 1147/14080 diferenças no núcleo, MAE 0,2887/canal, 594 pixels >3, máximo 32. Novo painel fonte capturada sem efeito preserva igualdade exata óptica e mede fidelidade live→snapshot separadamente (MAE <1, >3 <8%); gates de recaptura incluem referência. CI pendente.

- Captura 49718076007 aprovada nos dois temas, núcleo exato e stale/recaptura/restauração, MAE .2887/.2142. A/B candidato usa replay em Surface raster com snapshot direto; não chama toImageBitmap nesse caminho, mas não comprova zero-copy ou GPU. Gates e capturas dos dois métodos preparados; CI pendente.

- 49719307654 raster A/B aprovado; entre métodos MAE núcleo .07552/.08608, máximo 3/2, sem pixel >3; mesmos gates e contagens ópticas. Novo A/B opt-in de RuntimeEffect reutilizado, exige igualdade ROI e contagem real de chamadas de compilação, não FPS; CI pendente.

- Cache óptico 49720515700 aprovado, 6→2 makeForShader nos dois temas, ROI exata. Candidato auto por revisão: três capturas, zero em repouso e após desabilitar, ROI exata; CI pendente. Não mede GPU/FPS.

- Atualização automática 49721703543 aprovada: 3 capturas, 0 em repouso e após desativar, ROI exata nos dois temas. Candidato lente posicionada exige núcleo/área externa exatos, translação x16→112→16, restauração, zero novas capturas. CI pendente.

- Lente posicionada 49723055962 aprovada nos dois temas, referência/núcleo/área externa/restauração exatos, zero recapturas. A/B reuso do adaptador por tela exige 3→1 compilações e pixels exatos nos painéis completos; CI pendente.

- Adapter A/B 49724259122 aprovado: 3→1 chamadas, painéis completos idênticos, zero captura extra nos dois temas. Arraste horizontal real candidato com gates de posições intermediárias, monotonicidade, geometria, endpoints/restauração e contadores de compilação/builders/captura. CI pendente.

- Drag 49725577508 aprovado: 42 posições por tema, 126 builders, zero recapturas/recompilações, restauração exata. Candidato de pool por fonte com teste de imutabilidade dos shaders anteriores e A/B por gesto: 3 builders iniciais, 0 novos em movimento; CI pendente.

- Builder reuse 49727025026: original passou; teste novo expirou em 2000ms (XML 2/1 falha, artifact 16965997586), sem execução visual. Readiness de Skiko compartilhada por módulo candidata; todos os gates preservados, repetição pendente.

- Builder reuse 49728097820 repetiu timeout de 2s (artifact 16966951746), original aprovado. Reduz readback ao extent integral da lente 128x80, acrescenta mudança não-vacuosa e logs de etapas; orçamento explícito 15s para testes raster. Assertions existentes e gates visuais preservados, CI pendente.

- 49729323088: raster 2/2 aprovado (artifact 16966773678), imutabilidade e igualdade integral da lente. Browser pool_events vazio, screenshot Builders: recreate (artifact 16966524103). Seletor reposicionado para viewport já ativa, sem resize no momento do clique. Gate integral preservado; replay pendente.

- Builder A/B 49730581151 aprovado, artifact 16967947368: 42 posições iguais em ambos métodos/temas, 126→0 builders durante gesto, 3 iniciais, pixels iguais e zero recaptura/compilação. Telemetria de construção síncrona por posição, ns/P50/90/95/99 e quantização preparada; CI pendente. Não mede FPS.

- Telemetria 49731918252 aprovada: 42 posições idênticas; claro 2,5/1,7ms, escuro 2,7/1,2ms construção acumulada, relógio quantizado e muitos zeros. Novo teste em lotes pareados 336 atualizações, 6 pares AB/BA, warmup, inclui descarte e exporta JSON; CI pendente, sem gate temporal.

- Benchmark 49733172920 aprovado: 4032 atualizações, 6 pares, mediana 9,65/2,40ms, diferença pareada 7,25ms, reuso melhor em todos; sem alegação FPS. Diagnóstico separado de backend real canvas/CDP com controle --disable-gpu e gates ópticos preparado, CI pendente.

- Backend 49734503098 aprovado: WebGL2/ANGLE SwiftShader nos dois modos, ambos gates visuais; não comprova GPU física. Skiko 0.144.6 sem Canvas.surface; novo caminho Picture shader opt-in de GraphicsLayer preparado com A/B, stale/restauração e contagem de capturas. CI pendente.

- Picture 49736098792 reprovado, artifact 16970940982: MAE 70,304498 e 14080 pixels >3 no núcleo; três painéis vazios, fonte viva. Diagnóstico de replay/controle simples e amostras persistidas antes do gate original preparado. Sem aprovação de Picture.

- 49737331644: Picture rejeitado, replay exato 0 diferenças, shader vazio 14080 diferenças, MAE 70,304498; controle nativo MAE 146,30303. Separa reprodução opt-in picture_probe=true com gate estrito e relatório not-run no CI normal; regressões aprovadas preservadas, CI pendente.

- Quarentena Picture 49738652358 aprovada: baseline nos dois temas, Picture status not-run (artifact 16972100609). Reference candidata corrige evidência .42, registra óptica sem promover Picture, adiciona semântica checkbox e outline de foco e gates Tab/Espaço no Chromium; CI pendente.

- 49740033047/49740033037 reprovaram comparador de cor no Tick focado; artifact 16971942966 confirma seleção real após Espaço e 298 pixels com tint de foco (58/91/65 vs 65/101/72). Harness compara glyph após transferência de foco por Tab/Shift+Tab, preservando gates de cor e foco, sem clique. Capturas Pages também em falha; novo CI pendente.

- Keyboard 49741447496 e Pages 49741447336 aprovados, evidências 16971683653/16973245912. .43 extrai trilha do Slider com wrappers específicos, testes de extensão visual e toque/setas em WASM e embedded; CI/Android review pendentes.

- .43 Android/Maven/WASM/Pages aprovados (49742939173/49742939180/49742938922/49742938943); preview track 16973876135 inspecionado, review Android 49743958647 em execução. Candidato thumb opaco web e arraste real, gates de posição/fill/extensão e extremos, CI pendente.

- .43 review Android 49743958647 aprovado; WASM 49744250733 (16973968241) e Pages 49744250644 aprovados, arraste e extremos. Candidato web de pega ancorada por delta/travel mantém tap absoluto, gate de borda/retorno/embedded mobile; CI pendente.

- Contato Slider 49745675110 e Pages 49745674988 aprovados, artifacts 16973977902/16975020624. .44 candidata compartilha trilha original de switch, gates on/off por clique/teclado, cores/posição do polegar e integração responsiva; CI pendente.

- .44 Android/Maven/WASM/Pages aprovados (49747128858/49747128758/49747128806/49747128834), switch off/on/teclado inspecionado, review Android 49748250921 pendente. Candidato arraste web no track com helpers compartilhados, gates meio/curto/reversão/vertical/label e independência. CI pendente.

- .44 review Android 49748250921 aprovado (16976405102); WASM 49748597762/Pages 49748597775 reprovados em midpoint claro, PNG 16976330798 confirma polegar centralizado com tint de pressão RGB 229. Comparador geométrico corrigido e testado offline em quatro PNGs reais (1 midpoint aceito, 3 estados finais rejeitados); restante da sequência e ambos temas pendentes.

- Switch arraste 49750107979/49750107987 aprovados (16976212292/16975713974). .45 candidata compartilha indicador morphing original, prova start/stop, frames alterados e reduced motion estático; CI e evidência Android pendentes.

- .45 Android 49751827138/Maven 49751827474 aprovados. WASM 49751827545/Pages 49751827930 reprovados por API Expressive ausente/interna. POM/source jar de Material3 WASM 1.11.0-alpha07 confirmam API pública; pin isolado candidato, preserva todos gates, nova execução pendente. Sem previews de loader.

- WASM 49753365740 aprovado (16977647032/16979075014): seleção completa, morphing em ambos temas, reduzido 0 diferenças adjacentes, idle/restauração exatos. Pages 49753365912 falhou antes de compilar por Maven Central HTTP 429; deploy skipped. Reference atualiza .45 e evidências, nova publicação pendente. Review Android .45 separado.

- .45 WASM 49754953109, Pages 49754953181 e catálogo Android 49754950051 aprovados; publicação recuperada do 429. Candidato live reduced-motion via listener com descarte, gates de cinco frames animado/estático/retorno e idle; CI pendente.

- Live motion 49756582519/49756582437 aprovados; captura 16979482636. .46 candidata compartilha layout GlassToastContent, Android preservado, web com ação opcional e expiração/substituição, gates visuais e de interação pendentes.

- .46 Android 49758322422/Maven 49758322469/WASM 49758322494 (16979994591)/Pages 49758322476 (16979919390) aprovados. Toast candidato web-only pausa expiração no foco da ação, restaura foco ao gatilho, novo prazo 6s no blur. Gates Tab/Espaço e timeout preparados, CI pendente; sem alegação WCAG/físico.

- Toast foco 49759994137/49759994243 aprovados (16981700179/16980993236), publicação concluída. .47 candidata extrai conteúdo visual de tabs; gates seleção por ponteiro/teclado e integração responsive pendentes.

- .47 Android/Maven 49762072865/49762072795 aprovados. Review funcional tabs_selection_review preparado para APK exato .47, quatro estados por tema, verificador semântico existente; distinto do gate A/B de performance. CI e inspeção pendentes.

- .47 WASM 49762072799/Pages 49762072933/review Android 49763615290 aprovados, caminho óptico padrão e estados semânticos únicos nos dois temas. Candidato web-only de setas/Home/End, foco transferido, retargeting e reduced-motion dinâmico com gates de pixels/rótulos; CI pendente.

- Navegação direcional 49765542694/49765542920 aprovada, deploy concluído. Tint retangular observado. Candidato clip e drag web com checks de canto, centro da cápsula e destino durante/apos gesto, reversão e vertical; CI pendente.

- Reference lifecycle: candidato desmonta espécime WASM quando excluído pela busca, preserva contexto quando ainda corresponde e não remonta ao limpar filtro. Gates reais de detach e estado do botão em três viewports, inclusive loader ativo. Sem medição de CPU/GPU; CI pendente.

- 49767814278/49767814178 falharam no drag-grab por tonalidade pressionada não reconhecida; clip claro passou. Comparador discreto de tint corrigido e replay de cinco capturas claro aprovado; dark pressionado e gesto ainda pendentes, CI requerido.

- 49770578418 WASM aprovado (16983734848), arraste e recorte ambos temas. Pages 49770578897 build aprovado incluindo ciclo de vida, deploy pendente na revisão. Candidato feedback único durante drag e pressão explícita, gates de pixels e foco após commit/reversão; CI pendente.

- CI Reference/WASM: gates de captura independentes após preparo único do navegador; falha em uma família não omite as demais evidências, mas continua bloqueando o job e o deploy. Scripts e critérios anteriores preservados. Validação da configuração em CI pendente.

- Feedback GlassTabs 49772639750/49772639877 aprovado e publicado (16986552151). .48 candidata compartilha GlassTextActionLabel e resolução de tinta; gates WASM de ações e integração preparados. Android óptico preservado; CI pendente.

- .48 Android/Maven 49776183626/49776183650 aprovados; review 49776907499 disparado. Lab Text action baseline preparado, ações e tentativa de foco em modos óptico/clean, verifica contadores e registra semântica real do disabled sem confundir bloqueio de callback com acessibilidade. Build e captura pendentes.

- .48 Android review 49776907499 aprovado; lab de ações 49777179912 aprovado/publicado, baseline 49777582597 disparado. WASM 49776183618 falhou na expectativa pós-Tab: capturas comprovam wrap para Save, Unavailable pulado, 1/1/0→2/1/0 após Espaço. Novo gate verifica foco e compara status com segunda ativação por ponteiro; validação completa pendente.

- .48 baseline 49777582597/16987722812: role Android enabled=true nos quatro casos, callbacks bloqueados e foco solicitado não atingiu alvo. .49 candidata preserva assinatura pública e superfície, remove interação disabled e declara role/disabled explícitos. Gate exige role único sem foco/clique, mantém bloqueio de callbacks e testa nós divididos. CI, screenshots e TalkBack pendentes. WASM .48 49778003957 aprovado.

- A1 acabamento: candidato diretório editorial do catálogo, sem mudar biblioteca .49. Gate existente catalog_directory_review testa 14 destinos, três grupos, Back e abertura real nos dois temas; nova build/capturas pendentes. .49 text_action_review 49785394470 disparado. Não confundir paleta candidata com aprovação artística ou desempenho físico.

- .49 review 49785394470 (16992739093) falhou no gate de role-only virtual node. XML real mostra proprietário disabled e filhos virtuais enabled, todos sem clique/foco; corrigido verificador por estrutura estrita e registrado roleNodeEnabled. Repetição completa pendente; não constitui validação TalkBack.

- .49 49786009484 aprovado em optical/clean claro/escuro (16994630462), com proprietário desabilitado e ausência de foco/clique. A1 catálogo 49786011781 aprovado, review 49786970876 disparado. A2 Controls editorial preparado, mantém os gates anteriores de diálogo/override; build/capturas reais pendentes.

## Gate artístico vigente — 16/12/2026

Aplicar [ART-DIRECTION.md](ART-DIRECTION.md) e seus critérios de aceitação por família. A auditoria física #98 da build 89.1 é baseline de observações visuais, não aprovação integral. Repetir capturas comparáveis no SHA candidato, medir contraste nos estados aplicáveis, verificar tema/gestos/fallback e preservar os caminhos legados. Registrar evidências e limitações no TODO. Revisão bloqueada não autoriza substituir APK oficial nem declarar aprovação. Não expor capturas com notificações pessoais em registros públicos.

### Revisão editorial acumulada
Candidato fb2ad36: build 49867103174 aprovada, signed-catalog 17030649404, sem promoção do canal. Revisão de diretório 49867977503 iniciada. O modo catalog_directory_review=editorial do workflow manual usa o mesmo APK exato e captura espécimes isolados de Controls, Cards e Bars em ambos temas, diálogo aberto e Dock expandido. Verifica presença dos marcadores e retorno ao índice; não prova contraste, animação, RTL ou aprovação artística. Inspecionar PNGs reais e corrigir falhas do harness sem relaxar os gates de publicação.

O GitHub recusou a configuração com 26 inputs (HTTP 422). O seletor catalog_directory_review agora é choice false/true/editorial, mantendo true para diretório e false para desativado; total de 25 inputs.

Revisões 49867977503 e 49868649592 falharam na abertura de Buttons, artifacts 17030729578 e 17030828609. PNG e árvore do segundo run confirmam índice Controls ainda aberto. O texto filho Buttons não é clicável; seu proprietário clicável habilitado tem bounds [55,629][1025,783], confirmados nos dois XMLs. O harness passa a selecionar proprietário único, tocar no centro da linha e exigir destino distinto; uma repetição limitada é registrada somente se a origem permanecer visível. 29 testes Python aprovados, replay dos dois XMLs aprovado. Isso não prova causa definitiva da falha nem correção de toque do app; repetir Android sobre o mesmo APK fb2ad36 antes de promover.

Repetição 49870048748 aprovada no mesmo APK fb2ad36, artifact 17033982126: 18 PNGs reais, claro/escuro, 15/15 laboratórios em cada tema, busca GlassSlider, espécimes isolados e abertura/retorno do Reduced morph lab. As dez navegações registradas pelo novo seletor ocorreram na primeira tentativa. Inspeção visual de índice, Buttons e Selection nos dois temas: slider com indicador delimitado no claro, paleta de ações coerente; controles neutros claros ainda pouco destacados e páginas isoladas com espaço ocioso. Não constitui contraste quantitativo, interação completa, tema explícito oposto ao sistema ou aprovação física. Revisão das famílias 49870061553 permanece em execução; não promover APK antes da inspeção.

Revisão 49870061553 aprovada, artifact 17033587409: 32 PNGs reais, 14 espécimes por tema, diálogo e Dock expandido. Inspeção das 32 capturas confirma título Sample inteiro, hierarquia tipográfica dos cinco cards mais coerente, ausência de roxo involuntário no diálogo e campo de texto sem painel externo. Achados restantes: superfícies claras próximas demais do fundo; Dock escuro pouco destacado; instrumentos azuis e rótulos pequenos; espaço ocioso nos espécimes isolados. Candidato seguinte reutiliza papéis adjustment/choice e pista inativa nos instrumentos, preserva fallback original; catálogo reforça contorno dos cards, neutros e par do atalho. A revisão anterior não comprova o novo candidato nem movimento, contraste quantitativo, fontes ampliadas ou RTL.

3006602: CI 49884355978 aprovado, signed-catalog 17039932259. Recaptura editorial 49886985824 disparada. O modo catalog_directory_review=theme-override exercita o seletor Style real, escolhendo Claro com sistema escuro e Escuro com sistema claro, navega até Motion Feedback e retorna ao índice. Captura Auto, escolha, índice explícito, lab e retorno em ambos os cenários. Gates de rota não comprovam aparência: relatório conserva pixelReview=pending até inspeção de fundo real; nenhuma configuração do dispositivo físico é alterada.

Recaptura 49886985824 SUCCESS, artifact 17041234783, APK 3006602: 32 PNGs reais inspecionados, 14 espécimes por tema mais diálogo e Dock expandido. Comparação visual com fb2ad36 confirma melhor definição dos neutros e dos cards, instrumentos sem azul fixo e atalho Dock escuro mais legível. Não comprova contraste numérico, fontes ampliadas, RTL ou desempenho físico. Tema explícito 49887370989 FAILURE, artifact 17042275054: três PNGs comprovam Auto claro, seleção Dark no Style e índice escuro com sistema claro. ADB device offline ao entrar no Motion Feedback, árvore indisponível; sem evidência suficiente para atribuir causa ao app ou aprovar propagação para o lab. Repetir cenário isolado sem relaxar gates; publicação permanece pendente.

e55b800: CI 49892303666 aprovado, signed-catalog 17043707230. Revisão Style/tema explícito 49910045679 iniciada. Modo catalog_directory_review=backdrop exercita Editorial/Optical test/Editorial em cada tema, exige semântica selecionada, captura índice e Buttons antes/depois e retorno ao fundo inicial. Não afirmar mudança de pixels sem inspeção das capturas; não altera wallpaper de diagnóstico nem dispositivo físico.

### Contraste amostral de pixels — 16/12/2026
APK e55b800, revisão 49910424116, artifact 17052015762: fundo Editorial/Optical test/restauração aprovados nos dois temas (16 PNGs). Amostra de contraste calculada a partir dos PNGs 1080x2400 e bounds do texto na árvore nativa: cor modal do recorte como fundo, cor de maior diferença de luminância com pelo menos 12 pixels como tinta, fórmula de luminância relativa sRGB. Primary em claro: branco RGB(255,255,255) sobre RGB(98,131,145), 4.06:1 nos dois fundos, abaixo de 4.5:1. Escuro: 5.00:1 editorial e 4.79:1 óptico. Neutral e Filter: 10.63–13.46:1 nas quatro combinações amostradas. Rótulos e subtítulos de Style amostrados: mínimo 5.55:1. Método diagnóstico de regiões estáticas, não certificação WCAG nem pior caso de iluminação/movimento. O candidato seguinte escurece apenas a cor de ação clara do catálogo de #3D6577 para #2B4D5F, mantendo o acento editorial e o tema escuro. A nova cor ainda precisa de recaptura e medição, inclusive diálogo e ações de seleção. Tema explícito Motion 49910045679 continua sem aprovação (ADB offline/not found). Não substituir o gate por resultados de fundo.

Recaptura b815716, build 49914430185 SUCCESS e revisão 49916143049 SUCCESS (artifact 17054981081). Mesmo método amostral e rótulos: Primary claro editorial 5.33:1 (branco sobre RGB83,111,126), óptico 5.51:1 (RGB80,109,123), ambos contra 4.06:1 anterior. Escuro permanece 5.00:1 editorial e 4.79:1 óptico. Neutral e Filter permanecem acima de 10.63:1 nas combinações amostradas. Comparação das capturas confirma ação clara mais escura e legível. Aprovação restrita às amostras estáticas; não equivale a conformidade integral de contraste, interação ou desempenho. Revisão editorial 49916155044 ainda pendente no registro; tema Motion permanece pendente. Sem promoção do canal.

Revisão editorial do mesmo APK b815716: 49916155044 SUCCESS, artifact 17053714442, 32 PNGs reais inspecionados, 14 espécimes por tema e estados de diálogo e Dock expandido. Método amostral anterior: Done 5.25:1 claro / 4.93:1 escuro; Open sheet 5.34/5.00; Chip 9.01/5.35; Sample 14.52/12.50. Título e conteúdo do diálogo, rótulo Edit e metadados da gravação também apresentaram contraste amostral acima de 4.5:1. Os resultados são de regiões estáticas, não certificação WCAG ou de todos os estados. Mantém-se o título Sample visível, cards coerentes e Dock legível. Tema explícito no Motion Feedback continua pendente após duas perdas ADB. A solicitação #121 trata estabilidade de backend e consumo de eventos sob pressão adaptativa e deve ser validada separadamente, sem presumir que explica a perda ADB. Não promover canal nem migrar consumidores nesta rodada.

### Motion Feedback — candidato de estabilidade adaptativa, primeira fatia
A inspeção do código após a revisão editorial b815716 confirmou que o nível Moving/Economy fazia parte da condição quiet da wave. Uma mudança adaptativa podia consumir o evento sem renderização ou cancelar a animação já iniciada. Separar pressão dinâmica de supressão explícita: a wave mantém seu relógio e pode iniciar em Canvas ou rebaixar de AGSL para Canvas uma única vez durante o evento; recuperação de qualidade não promove novamente o backend do mesmo evento. Canvas é confirmação visual não distorcida. O perfil Performance explícito, Clean, contraste elevado, redução de transparência/movimento e lifecycle fora de STARTED continuam suprimindo/cancelando, sem replay do ID consumido. Falha de shader mantém fallback. APIs públicas, duração, presets e wrapper permanecem; não é uma correção comprovada do problema físico nem da perda ADB. Três testes JVM de decisões de backend preparados, integração Compose com mudanças reais de nível, continuidade visual, custo térmico e validação física ainda pendentes. Beam e configuração externa completa do wrapper são escopos posteriores; nenhuma versão Maven ou consumidor alterado.

Segunda fatia de estabilidade adaptativa: CI 49922032274 SUCCESS para 5a230ad, signed-catalog 17057345793; wave ainda sem validação Android de transições. Activity Beam passa a resolver política monotônica por operação (borda false→true), incluindo fade de saída: Moving/Economy rebaixam para Canvas sem halo; recuperação não restaura AGSL/halo até nova operação. ForceCanvas mantém backend simplificado sem retirar halo por si só. Fase, duração, paleta, geometria e lifecycle originais preservados. Redução de movimento, Clean, transparência reduzida e contraste elevado continuam independentes; falha de shader conserva fallback. Mudança geométrica incompatível com AGSL ainda pode requerer Canvas. Três testes JVM de política preparados; não demonstram continuidade visual da troca, desempenho, resolução do problema Folio ou causa de perda ADB. Próxima evidência necessária: host Adaptive real, pressão antes/durante operação, recuperação, conclusão, nova operação, ambos temas e dispositivo físico. Sem alteração de wrapper ou publicação Maven.

### Configuração óptica do feedback transitório — candidato
Beam 15ff111 passou no CI 49923992040, com APK assinado 17057641094. O overload adicional de NousTransientFeedback recebe NousFeedbackOptics, conservando as assinaturas anteriores. A configuração encaminha preset/cor do feixe, paleta/cor/origem/unidades/escala da onda e superfície clara aos renderers existentes. Os gates beamEnabled e waveEnabled são independentes. A onda é elegível apenas em Success após o morph; desabilitá-la limpa o evento, sem reemitir confirmação já contabilizada. External continua sem timer interno e Queued não emite onda. O wrapper mantém o corte imediato do feixe na confirmação. O laboratório External demonstra Reference e Elegant e permite desabilitar os dois efeitos. A escolha óptica Elegant por estilo segue o contrato do overload existente. Três testes de defaults, elegibilidade e entradas inválidas preparados; integração Compose, transições adaptativas, captura Android e validação física ainda necessárias. Sem publicação Maven, troca de pin ou promoção de catálogo.

CI 49926886219 SUCCESS para 40e3315, signed-catalog 17058757393. A revisão Motion Feedback manual foi recusada com HTTP 422 porque motion_feedback_review está declarado somente em workflow_call. O seletor manual catalog_directory_review passa a aceitar motion-feedback, acionando o mesmo gate existente sem adicionar um 26º input ou remover o contrato reutilizável. Este gate revisa óptica e lifecycle, não substitui o cenário de mudança de nível sob host Adaptive. Nenhuma alteração ao APK ou publicação.

Revisão Motion Feedback 49927934236 FAILURE, artifact 17059172098: emulador saiu do ADB antes da primeira captura do laboratório; nenhum tema concluído. Não há causa comprovada, nem aprovação visual. Espécime compacto opt-in no laboratório (Adaptive specimen; lançamento diagnóstico motion_feedback_lab=true e motion_adaptive_lab=true) usa GlassPerformanceHost Adaptive sem Window e GlassPerformanceMotion com sinal manual, para exercitar Full/Moving/Full sem injetar métricas ou pressão térmica. Contém uma superfície, controles do feixe e onda, histórico de callbacks de backend e reduced motion. Preserva laboratório completo e gate original. O sinal é controlado, não benchmark nem demonstração de Economy por pressão real. Compilação e captura pendentes; nenhuma alteração à biblioteca ou consumidores.

CI 49929767169 SUCCESS para 97dc1cc, signed-catalog 17061315054. O seletor motion-adaptive executa o cenário compacto isolado nos dois temas, preservando o gate motion-feedback e os 25 inputs. Exige Moving durante início de feixe e onda, Canvas no evento iniciado em Moving, AGSL no próximo evento Full, sequência AGSL→Canvas sem novo upgrade após dois sinais de movimento durante o evento, e None com reduced motion. As ações durante a wave usam bounds previamente obtidos e limite temporal nominal de 4.18s; falha de timing ou de backend não é aprovada. Capturas e XML registram estados, não provam continuidade de pixels durante toda a wave, nem Economy por pressão real. 35 testes Python existentes aprovados; novo cenário Android ainda pendente. Nenhuma mudança no APK ou publicação.

Revisão isolada 49931619188 SUCCESS, artifact 17061261472, APK 97dc1cc. Ambos os temas concluídos, 16 PNGs inspecionadas, histórico nativo Canvas no início Moving, Agsl em novo evento Full, Agsl→Canvas durante evento e sem novo upgrade após recuperação, None em reduced motion. Intervalos entre comandos da transição 2.168s e 2.139s, não duração medida da animação. Capturas legíveis, confirmam estado e labels; wave capturada após assentamento e feixe de baixo destaque nas imagens, sem prova suficiente de continuidade/visibilidade durante a operação. O teste usa sinal de movimento controlado, não Economy por pressão real, métricas térmicas ou hardware. Gate completo 49927934236 permanece bloqueado pela perda ADB; não declarar aprovação óptica ou física. Próxima validação deve capturar frames durante o evento e avaliar feixe, wrapper External, gates de espera/restauração e ambos temas. Sem publicação.

Inspeção ampliada de 49931619188: o feixe existe no espécime compacto, mas o traço é fino em ambos os temas; a diferença de pixels em relação ao estado idle, excluindo o centro com texto, está localizada no perímetro e muda de posição. Ordem anterior background→border→beam permite que a borda cubra parte do núcleo. Candidato altera somente os dois cartões demonstrativos para background→beam→border, sem mudança de shader, paleta, preset ou consumidor. A hipótese de sobreposição exige comparação posterior. Novo seletor motion-adaptive-frames preserva os gates anteriores e os 25 inputs; coleta amostras PNG com intervalos reais de cada screencap em Full, Moving e recuperação do feixe, e durante ondas Full/Moving, exige cobertura temporal nominal e histórico de backend correspondente. Amostras ADB não equivalem a captura de todos os frames, duração de renderização ou FPS. 35 testes Python existentes aprovados; CI do APK e revisão temporal pendentes.

Espécime External compacto opt-in, independente do Adaptive e do laboratório completo: usa NousTransientFeedback real com NousFeedbackOptics, card de texto e cápsulas, seleção Reference/Elegant, espera com beam desabilitado, fila sem sucesso, confirmação nova, sucesso restaurado com wave desabilitada, reativação explícita do gate, visibilidade externa e reduced motion. Contadores de morph/dismiss e callbacks de backend são observáveis. Lançamento diagnóstico motion_feedback_lab=true e motion_external_lab=true ou ação External specimen no laboratório completo. Sem GlassStage neste cenário e sem duplicação dos renderers. CI, automação e capturas pendentes. A revisão temporal 49936095702 permanece vinculada ao APK a34f0be, não a este candidato. Nenhuma alteração de biblioteca, publicação ou consumidor.

CI 49936775707 SUCCESS para 33b1fe8, APK assinado 17063910425. A revisão temporal 49936095702 falhou após Start beam em Full, com perda do emulador antes da série; artifact 17063436163 contém idle claro apenas. Causa não comprovada. Novo gate motion-external-canvas usa modo diagnóstico explícito do espécime External e exige espera, fila sem onda, confirmação Reference, hide/show sem replay ou dismiss automático, sucesso restaurado com gate desligado e religado, confirmação Elegant e reduced motion sem backend. Capturas e contadores em ambos temas; preserva revisão AGSL e demais gates, 25 inputs. 35 testes Python existentes passaram; execução Android do novo gate ainda pendente. Canvas não comprova qualidade AGSL, continuidade física ou pressão térmica. Sem alteração de biblioteca ou consumidor.

Revisão External Canvas 49941611488 SUCCESS, artifact 17065142159, APK 4eafb1a. Ambos temas concluídos; 20 PNGs inspecionadas. Testes nativos confirmaram contadores esperados, nenhum dismiss automático, espera, fila sem onda, confirmação Reference/Elegant em Canvas, hide/show sem replay, restauração sem replay após reativação do gate e reduced motion sem backend. Feixe Canvas visível nas capturas de processamento; não há prova de continuidade temporal ou equivalência AGSL. Inspeção encontrou cartão/cápsula praticamente indistinguíveis do fundo porque ambos usam p.panel. Candidato troca apenas o fundo do espécime External para p.ground da paleta editorial, preservando superfície p.panel, wrapper, API e consumidores. CI e nova comparação visual pendentes; não constitui aprovação física ou publicação.

CI 49943208283 SUCCESS para b61b9f6, APK assinado 17065772208; comparação External com fundo editorial iniciada em 49944622362. Nova revisão independente theme-foundation verifica Style real → Selection colors lab com tema Auto → tema explícito oposto ao sistema → retorno e retenção semântica → restauração Auto → reentrada no laboratório. Capturas PNG/XML em ambos temas; não altera APK e não substitui gate Motion anterior, bloqueado por perda ADB. Seleção e rotas exigem asserções; aparência requer inspeção de pixels. 35 testes Python existentes passaram; execução Android pendente. Nenhuma publicação.

Marcação Refined solicitada por Felipe: evidência inicial 49916155044 (14 espécimes em ambos temas, 32 PNGs previamente inspecionadas). Índice, busca, página individual e All specimens usam a mesma fonte por ID; Rows, Empty state, Mascot e laboratórios sem evidência de acabamento completo não recebem a marca. Não indica aprovação física ou estável. Teste JVM de registro preparado, build e nova revisão visual da marca pendentes. As revisões 49944622362 (External) e 49944900581 (Foundation) retornaram SUCCESS; inspeção visual dos novos artefatos ainda pendente. Nenhuma mudança de biblioteca/consumidor.

Evidência consolidada da inspeção independente #190: External Canvas 49944622362 SUCCESS (artifact 17067420655, APK b61b9f6, 20 PNGs); superfície e fundo distintos nas capturas claro RGB 250,249,246 / 240,238,233 e escuro 37,46,53 / 27,34,40. Lifecycle continua aprovado em Canvas; AGSL temporal e físico pendentes. Foundation 49944900581 SUCCESS (artifact 17067412029, APK b61b9f6, 16 PNGs): tema explícito oposto mantido após navegação e Auto restaurado visualmente nos dois sentidos. Fundo modal Selection Colors claro RGB179,197,232 e escuro RGB20,18,58 confirma tema, mas diverge da identidade editorial. Candidato corrige apenas fundo, painéis, contorno e tinta deste laboratório com papéis editoriais existentes; conserva paletas funcionais distintas, callbacks, labels, sliders, trace e adiciona scroll para conteúdo ampliado. Validação de fonte ampliada e nova captura pendentes. Marcações Refined de 80d57c5 preservadas, CI 49946292866 SUCCESS; sua revisão visual ainda pendente. Sem mudança de biblioteca/consumidor.

Direção motion solicitada por Felipe: reduzir aspecto cartunesco e tomar como referência funcional o cartão de salvamento Folio d3e77c3 (morph 320ms bottom-centered, slots estáveis por estado, External). Auditoria de Motion.kt e MorphButton.kt encontrou default Bouncy e molas subamortecidas. Primeiro candidato opt-in NousMorphCharacter.Precise, scoped e capturado antes do portal, independente de reduced motion e perfil óptico. Reutiliza renderers LiquidMorphSurface e RectMorphSurface, reduz oscilações com molas criticamente amortecidas (Liquid abertura 360, fechamento 500, seleção 700; Rect abertura 500/440/360, fechamento existente já crítico). Legacy preserva specs anteriores e preferências, não altera configurações globais. Lab Morph Lifecycle permite comparar os caracteres quando fechado; reduced permanece prioritário. Teste JVM preparado para preservação Legacy e parâmetros Precise. CI, A/B real, interrupções e validação física pendentes; não declarar ausência de overshoot em reversões com velocidade inicial, nem promover defaults. Revisões 49949426889 e 49949436591 SUCCESS; inspeção dos respectivos artefatos ainda pendente neste checkpoint. Sem Maven ou alteração de consumidores.

Inspeção #196 do APK 97933e0 (CI 49947995500): Foundation 49949426889 SUCCESS, artifact 17067633902, 16 PNGs; fundo e painel editoriais confirmados em claro RGB240,238,233 / 250,249,246 e escuro RGB27,34,40 / 37,46,53, inclusive tema oposto e retorno Auto. Diretório 49949436591 SUCCESS, artifact 17069466351, 18 PNGs, 15/15 labs por tema. XML confirma legenda Refined no índice, cinco marcas em Controls, uma em Buttons, duas na busca (legenda e resultado), uma em Selection e nenhuma nos grupos de laboratórios; 34 capturas inspecionadas. Demais famílias e All specimens não cobertos neste run. 9eda980 CI 49951105374 SUCCESS, Precise ainda requer A/B visual e temporal. Novo gate foundation-font testa Selection Colors com fonte do sistema 150% e 200% nos dois temas, estados independentes de toggle/radio, scroll e retorno, restaura font_scale no finally em emulador descartável. Preserva gates existentes e 25 inputs. 35 testes Python existentes aprovados; execução nativa e inspeção de legibilidade pendentes. Sem alteração de APK/biblioteca/consumidor.

Revisão de fonte ampliada 49952438714 SUCCESS (artifact 17069429304, APK 9eda980): Selection Colors 150%/200%, ambos temas, estados e retorno aprovados; 20 PNGs inspecionados em montagem, conteúdo e controles permanecem alcançáveis; inspeção amostral, não certificação TalkBack/RTL. Configuração restaurada. Novo gate morph-characters usa o mesmo APK e menu real para Legacy/Precise em ambos temas e Precise reduced. Reutiliza asserções de seleção, switch, Back, interrupção e callbacks; registra vídeos de 5s em abertura, fechamento, seleção e interrupção com offsets dos comandos, mais PNG/XML. Screenrecord altera carga de renderização; não comprova FPS ou desempenho físico. 35 testes Python existentes aprovados, execução nativa e inspeção temporal pendentes. Fallback sólido/versões antigas e reversões arbitrárias continuam pendentes. Não marcar Refined nem promover defaults antes de evidência. Sem mudança do APK ou consumidor.

Complemento da inspeção #202 do gate 49952438714: embora estados e retorno tenham passado, as capturas do índice a 200% em ambos temas mostram ordinais 01/02 quebrados verticalmente. Causa no layout: coluna fixa 25dp em CatalogLabGroup. Candidato mede os ordinais reais com TextMeasurer no estilo tabular e densidade/font scale vigentes, mantém mínimo de 25dp e uma linha, adapta o recuo dos separadores à coluna. Não reduz fonte ou área de toque. Gate foundation-font passa a cobrir 100/150/200% e captura índice Controls após retorno para comparação; 35 testes Python existentes aprovados. CI e inspeção de novo APK pendentes; não declarar correção visual confirmada ainda. A/B motion 49953813137 permanece independente no APK 9eda980. Sem mudança de biblioteca ou consumidores.

Felipe solicitou disponibilizar cada Sample concluído diretamente em Releases. Novo workflow Publish reviewed catalog, opt-in por workflow_dispatch, promove o APK assinado exato de build main bem-sucedido após revisões visuais relevantes inspecionadas; valida SHA ancestral, vínculo ao run de origem e digest das evidências, ambos temas e gate sem falha. Script canônico preserva verificação de assinatura, versionCode monotônico e metadados/changelog, registrando run original, reviews e run de promoção. Syntax Bash e YAML verificadas com script_run suportado pela VM; publicação real pendente. Primeiro candidato selecionado 97933e0 (49947995500; Foundation 49949426889, diretório 49949436591), já inspecionado; Precise 49953813137 agora SUCCESS mas vídeos ainda não inspecionados; ordinal b294d7f CI aprovado, gate visual pendente. Sem publicação estável, Maven ou alteração de consumidor.

Retomada do acabamento anterior à frente motion, por solicitação de Felipe: gate editorial passa de 14 para 17 espécimes, acrescentando Rows, Empty state e Mascot em ambos temas, ação de linha, ação de estado vazio e semântica do Mascot. 35 testes Python existentes aprovados; captura nativa e inspeção pendentes, marcas Refined ainda não alteradas. Revisão ordinal 100/150/200% pendente no APK b294d7f, CI 49955111701 aprovado. Promoção 49955818657: verificação da origem e do APK revisado passou; assets APK, SHA256SUMS, assinatura e build-info do 97933e0 (109.1) foram enviados, mas a API recusou a atualização da tag HTTP403 e update.json permanece 91.1. APK baixado de Releases e digest confirmado idêntico ao review; manifesto de atualização não corresponde. Canal automático inconsistente, não declarar publicação integral nem contornar proteção; #204 bloqueado.

Gate foundation-font 49956472889 SUCCESS sobre o APK exato b294d7f (build 49955111701; SHA256 f9a53ac99888f917d08f383a424d0605bdcc93ef1ffd469ec9e5c1f637b777a3). Ambos temas, escalas 100/150/200, estados independentes e retorno passaram. Inspeção dos 12 PNGs/XML: ordinais visíveis sem quebra vertical; altura 45px em 100%, 69px em 150% e 87px em 200%. ScrollView presente nas escalas maiores. Evidência alcança apenas parte superior do Controls a 200%; Rows/All specimens não foram rolados até o fim. Gate complementar acrescenta checagem de bounds inteiramente dentro do viewport, rolagem real até Rows/ordinal 05 e All specimens/ordinal 07 em todas as escalas/temas, comparando altura do ordinal 05 com título Rows para detectar wrap. Restauração de font_scale preservada. 35 testes Python existentes aprovados; novo CI e capturas Android pendentes. Emulador API35/software GPU, não prova física, TalkBack ou RTL.

Revisão editorial 49956463717 SUCCESS, artifact 17071634522, sobre APK assinado exato de 49955111701 (commit b294d7feae3d1426e429aef0650bac77915250c2, SHA256 f9a53ac99888f917d08f383a424d0605bdcc93ef1ffd469ec9e5c1f637b777a3). Gate percorreu 17/17 espécimes em claro/escuro. Inspeção visual dedicada de Rows, Empty state e Mascot nas duas paletas: Row preserva conteúdo e mostra retorno Row/Dismiss; Empty state mantém ilustração, hierarquia Nothing here/Create e Create abre Sheet action; Mascot apresenta contentDescription acessível. Nenhuma divergência de tema ou clipping evidente nesta amostra. Atualizadas evidências Refined desses três IDs para o run 49956463717; marca não certifica acessibilidade completa, desempenho, integração física ou publicação. Testes JVM atualizados para exigir 17 marcas, os três novos IDs e manter motion-feedback fora do conjunto. Build/JVM pendentes.

A/B motion 49953813137 SUCCESS apenas nos estados e lifecycle; revisão independente dos 16 MP4s concluiu evidência temporal insuficiente (taxa de quadros/PTS irregular, duração divergente do limite e transição sem quadros intermediários úteis). Não declarar fluidez ou ausência de overshoot. Teste JVM complementar em MorphMotionTest usa TargetBasedAnimation/Float.VectorConverter do Compose para amostrar a cada 8ms os quatro stiff nesses do caráter Precise, interrompe abertura em 48/96/144/192/240ms carregando velocidade inicial, reverte fechamento e reabre; exige geometria em [0,1], no máximo um ponto de retorno por segmento e convergência. Teste local offline bloqueado porque plugin AGP 9.2.1 não está no cache; CI GitHub pendente. Não altera renderer nem defaults; Legacy e reduced preservados.

Gate foundation-font ampliado 49958458267 SUCCESS, artifact 17073737393, APK exato b294d7f (run 49955111701; SHA256 f9a53ac99888f917d08f383a424d0605bdcc93ef1ffd469ec9e5c1f637b777a3). Em ambos temas e escalas 100/150/200%, asserções confirmam estado, retorno, Controls, Rows/ordinal 05 e All specimens/ordinal 07 totalmente dentro do viewport após rolagem real. Inspecionei PNGs/XML: ordinais permanecem em uma linha e o fim da lista é alcançável a 200% nos dois temas. Configuração font_scale restaurada; nenhuma falha de performance reportada. Emulador API35/software GPU; não certifica TalkBack, RTL ou dispositivo físico.

Revisão do mapa Refined após 9050993: gate 49959770914 SUCCESS confirma o APK e os seis rótulos visíveis em Controls (Buttons, Selection, Input, Feedback, Rows, Instruments), ambos temas. Limite identificado: gate não cobre Cards/Bars; extensão em curso passa a exigir contagens explícitas 6 Controls + 7 Cards + 4 Bars, abrir páginas representativas Rows/Buttons, Empty/Mascot e quatro Bars, zero marca em índice raiz/laboratórios, e preservar busca/rotas. Capturas Android pendentes.

CI manual dispatch: Artefact Foundation Validation agora separa build/validação de publicação rolling. Input publish_catalog é opt-in e default false; push em main mantém publicação automática existente, salvo commits catalog-review-only. Isso permite validar testes JVM sem criar versão/pré-release artificial. YAML e condições estáticas verificados; execução manual sem publish pendente.

P0 #33 Bars: auditoria de interação identificou que SubFace/ColorDot e CreateDock não expunham o estado selecionado/expandido na árvore semântica; ColorDot/SubProperty tinham largura 46dp; QuickToolbar duplicava o rótulo More no tool e no overflow. Candidato adiciona selected semântico a SubFace/ColorDot/PlusButton, normaliza os dois alvos sub para 48dp e renomeia o tool de amostra para Bookmark, mantendo More reservado ao overflow. Gate editorial ampliado para TopBar search/IME, QuickToolbar overflow/feedback, seleção exclusiva SubToolbar, CreateDock aberto/fechado/Find, fontes 100/150/200, RTL forçado e animator scales zero, com restauração de todas as configurações. 35 testes Python aprovados; CI, captura Android e inspeção de pixels pendentes. Topbar header circles 40dp permanecem no contrato legado; não alterados nesta rodada.

Ajuste do gate Bars: SearchBar só expõe a ação Clear depois de a consulta deixar de estar vazia; o cenário agora digita NOUS antes de exigir Clear, evitando falsa falha sem alterar o componente. Capturas editorial/bars-adaptive rodam em ambos temas no APK c664136; revisão Android pendente.

Promoção manual 49955818657: todas as verificações de build, visual, artefato e certificado passaram; HTTP 403 ocorreu somente no passo Publish exact signed reviewed APK. O script não identificava qual operação GitHub falhou. Candidato adiciona marcadores de etapa e trap com linha de falha, sem mudar token, permissões, tag ou lógica de publicação. Diagnóstico final depende de próxima promoção explicitamente revisada.

Gate Bars 49964590860 detectou bug no espécime: callback Back do SearchBar era vazio, deixando a busca aberta e fazendo o Back seguinte sair do espécime. MainActivity agora passa search=false para o botão Back compartilhado entre TopBar e CreateDock. O gate exige que Previous/Next desapareçam após Back e que o fluxo retorne ao Bars family index. Falha anterior foi diagnóstico funcional real, não falha de infraestrutura.

Gate editorial Bars ampliado agora cobre 17 espécimes, interações, 100/150/200%, RTL e animator scales zero em dois temas. Timeout do job nativo ampliado de 20 para 35 minutos para acomodar captura completa e retries de UIAutomator sem cortar evidência; não altera critérios nem testes.


Integridade de FrameReport — candidato P0 #40: callbacks sem identidade recuperável continuam em `frame-callbacks.csv` e `frames.csv`, porém não entram em percentis, GPU P50, deadlines ou distribuições por fase. A exportação schema 2 adiciona `metric_frames` e `unidentified_callbacks_excluded`; `frames` mantém a contagem canônica anterior. Teste sintético cobre timestamps fallback identificados e callbacks sem identidade com tempos/deadlines extremos. Validação JVM/CI ainda pendente; nenhuma alegação de desempenho físico.


Gate editorial/Bars após SearchBar Back — run 50042356040 (APK assinado 067079b) percorreu Controls e Cards, mas falhou no retorno do TopBar. Diagnóstico: o harness enviava KEYCODE_BACK e em seguida acionava o botão Back do SearchBar, causando navegação dupla; não há evidência de nova falha no componente. `tools/catalog_visual_review.py` agora exercita apenas o botão do componente e mantém assertions de Previous/Next ausentes e retorno ao índice; dois testes unitários cobrem ação única e estado restaurado. Suíte Python `test_catalog_visual_review.py`: 40 testes OK (inclui asserções anteriores), `test_inspect_jvm_api.py`: 3 OK. Reexecução do gate Android no APK após correção do harness pendente.


SearchBar / Bars — revisão do gate 50044955638 (APK 0644d66): a segunda captura confirmou que o botão persistente `Back` do GlassTopBar saía do espécime porque `onBack` chamava `back()` sem priorizar `search`; SearchBar não desenha um Back próprio, reserva o slot persistente do viewer. Correção candidata no catálogo: `handleCatalogBack` fecha busca e limpa foco primeiro; BackHandler do sistema, GlassTopBar Back e ação Find seguem a mesma prioridade. CreateDock, que não renderiza GlassTopBar, retorna pela ação `Back to catalogue` do cabeçalho. Gate agora verifica que TopBar continua no espécime após Back, system Back fecha busca depois do IME e Dock retorna à família sem duplo pop. Suíte Python 41/41 e inspect_jvm_api 3/3 OK; teste JVM `CatalogBackActionTest` e novo gate Android ainda pendentes no CI.


Morph temporal — gate A/B preserva os testes de lifecycle e adiciona relatório por MP4 com PTS de frames decodificados pelo ffprobe, contagem, span observado, mediana, maior intervalo e lacunas superiores a 50/100 ms. Timestamp ausente, não monotônico ou falha do decoder é reportado explicitamente, sem estimar pela taxa nominal. Os offsets dos comandos host não são sincronizados com os PTS: transitionCoverage permanece unverified e videoReview pending até inspeção real. Nenhum ganho físico ou aprovação artística inferido.


## Gate de qualidade 10/10 por componente (17/12/2026)

Nenhum componente pode ser declarado concluído ou 100% maduro sem comprovar todos os gates abaixo. Uma média não pode esconder falha crítica.

1. Identidade NOUS e perfil correto, sem cópia local.
2. Anatomia, geometria, espaçamento, alinhamento e hierarquia consistentes.
3. Tipografia e cor semânticas; contraste medido sobre materiais compostos.
4. Variantes justificadas e matriz de estados completa.
5. Interação, foco, teclado, gestos, cancelamento, reversão e back corretos.
6. 48×48dp, TalkBack, semântica, RTL, fontScale e reduced motion/transparency.
7. Janela compacta/média/expandida, landscape, split-screen, foldables e conteúdo extremo.
8. Motion com propósito, easing/duração/origem/interrupção/fallback comprovados.
9. Materiais e performance medidos sem degradar parâmetros ópticos aprovados.
10. Screenshots reais por variante/estado, light/dark, testes verdes, ABI preservada e SHA exato registrado.

### Evidência obrigatória

- Screenshot deve vir de renderização real Compose/Android no workflow do catálogo; imagem gerada por IA não é evidência de implementação.
- Cada captura registra commit SHA, run, aparelho/emulador, densidade, fontScale, tema, perfil, variante e estado.
- A evidência de emulador/software GPU não comprova desempenho físico, thermal behavior ou custo de shader em hardware real.
- Screenshot não comprova animação. Motion exige vídeo/frame timing, interrupção, reversão e inspeção temporal.
- `refined` em um specimen antigo não certifica a API atual. Atualizar evidência após mudanças de componente e verificar SHA exato.
- O workflow atual de GitHub Actions é a rota de preview; não introduzir Paparazzi/Roborazzi ou outra dependência sem avaliação e autorização.

### Stress e acessibilidade

Aplicar `break-ui` a texto longo/curto, campos vazios/ausentes, zero/um/muitos itens, mídia ausente, strings traduzidas, RTL, fontScale 2.0, compact/expanded e janelas redimensionáveis. Verificar foco, teclado físico/IME, semântica de valor/progresso, `LiveRegion`, dismiss acessível, hit target e reduced motion/transparency.

### Skills obrigatórias

Antes de cada alteração visual, executar o Skill Gate de [`ADAPTIVE-DESIGN-SYSTEM.md`](ADAPTIVE-DESIGN-SYSTEM.md): UI UX Pro Max (busca focada + stack Compose) e as skills Emil aplicáveis. Registrar SHAs, queries, resultados rejeitados, testes e evidências no issue/PR/checkpoint.


## Validação do consumidor Sample independente

A aprovação da fundação inclui dois níveis diferentes: `:catalog` exercita implementação e laboratórios internos; `:sample` prova integração pública via Maven como consumidor externo. Para `:sample`, verificar o run de `NOUS Library Package`, SHA exato, versão Maven pareada imutável, ausência de dependências `project(:designsystem)`/`project(:backdrop)`, testes/build consumidor, assinatura unificada, metadados e hash do APK. Instalar no Poco e percorrer cinco perfis, todos os temas suportados, as três áreas (Experiências/Componentes/Fundação), a dock flutuante, controles, font scale, TalkBack/foco e retorno. O APK deve vir de `nous-sample-main`, nunca do canal do catálogo. Emulador e CI não substituem validação física.
