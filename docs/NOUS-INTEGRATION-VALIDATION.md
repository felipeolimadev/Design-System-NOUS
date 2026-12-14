# Protocolo de validação do Sol

14/12/2026 · R131 · base [45a9297](https://github.com/felipeolimadev/Design-System-NOUS/commit/45a9297c9b5aef7a38f32addb59df7093f030967) · proposta documental, sem implementação

[Auditoria](NOUS-EXTERNAL-REUSE-AUDIT.md) · [Arquitetura](NOUS-RENDERING-ARCHITECTURE.md) · [Procedência](NOUS-THIRD-PARTY-INTEGRATION.md) · [Fila](NOUS-INTEGRATION-ROADMAP.md) · [Execução](NOUS-ASTRA-TO-SOL-HANDOFF.md) · [Provas](NOUS-INTEGRATION-VALIDATION.md)

Plano prospectivo. Nenhum resultado novo de produto nesta rodada. O ID de teste em cada ficha abaixo seleciona um conjunto. Usar o ambiente fixado nas workflows. Nunca executar publicação para obter evidência. Nunca automatizar captura de tela em dispositivo pessoal sem autorização.

## P0 · Integridade e origem

Anotar HEAD e base A antes de editar. Separar A atual, B candidato por flag local desligada e C fallback em mesma compilação quando possível. Preservar baseline M02 e coroa R124, R129 e página R130. R123 somente comparação histórica. Verificar git diff, APIs, dependências e licença. Contar fontes por host e estados antes de alterar. Conferir exemplos e ambiente de medições. Para arquivos sem alteração reaproveitar evidência com SHA e abrangência exatos. Conferir pré-requisitos do Gradle 9.6.0, Java 21, SDK 37. Comandos da raiz, usar diretórios de saída descartáveis e árvore limpa. Não usar diretórios gerados como fonte.

```sh
git status --short
git log -1 --format=%H
git diff --check
python3 tools/validate_component_destinations.py
python3 -m unittest discover -s tools -p 'test_component_destinations.py'
python3 tools/generate_tokens.py --check
gradle :designsystem:dependencyInsight --dependency dev.chrisbanes.haze --configuration debugRuntimeClasspath
gradle :designsystem:testDebugUnitTest :designsystem:lintDebug :spatial-sample:lintDebug
```

## P1 · Android

Build normal isolado do QA. Guardar hash e inspecionar manifesto, classes e assets pelo APK Analyzer. No normal somente LibraryActivity como launcher, sem catálogo antigo. A rota física é debug. Conferir ausência do bridge de revisão no AAR release. Não usar o artefato com fixtures como distribuição. Rodar a suíte instrumentada em um emulador descartável por vez, APIs 29, 31 e 35. Não rodar connected com aparelho pessoal conectado. Usar device-validation.yml para matriz e spatial-visual-review.yml para apresentação e movimento.

```sh
gradle :designsystem:assembleRelease :spatial-sample:assembleDebug :spatial-sample:assembleDebugAndroidTest
gradle :designsystem:connectedDebugAndroidTest
gradle :spatial-sample:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.felipeserver.nous.spatial.sample.PhysicalReviewPageTest
# Checkout de QA separado
gradle -PnousReviewFixtures=true :spatial-sample:assembleDebug :spatial-sample:assembleDebugAndroidTest
python3 -m unittest discover -s tools -p 'test_spatial_shader_validation.py'
```

- P1a · GlassPolicyTest, NousOpticalPolicyTest, SpatialOpticalPolicyTest, SpatialFinishPolicyTest, ProceduralMaterialShaderTest. Combinar host presente/ausente, fonte desconhecida, alfa parcial, aceleração, 0/1/1.500.000/1.500.001 px, troca de tema, redução e memória baixa. Duas peças de pigmentos diferentes na mesma tela. Alternar ordem de desenho e remover uma. Nenhuma mutação de uniform na outra. Registrar caminho efetivo e imagem de fallback.
- Para o APK normal exercitar também `gradle :spatial-sample:connectedDebugAndroidTest` em ambiente descartável. Se algum teste depender da configuração de revisão do repositório, executá-lo no conjunto isolado previsto e registrar a diferença.
- P1b · ButtonPressureStudyTest, ControlMotionReviewTest, SwitchContractTest, SwitchReliefStudyTest, SwitchHapticContractTest, InstrumentRangeSliderTest, InstrumentReliefStudyTest e SpatialDialMathTest. Tocar centro, limite e margem, arrastar para fora, cancelar, desabilitar no meio, negar alteração no chamador e realimentar estado externo. Provar zero callbacks indevidos e uma confirmação por transição aceita. Conferir a área exterior à máscara e texto estável. Não mascarar o gate RGB de Lidos.
- P1c · MenuOriginStudyTest, NousMenuPlacementTest, LibraryMenuJourneyTest. Usar quatro cantos e teclado real aberto. Verificar última ação, toque fora, Escape, Voltar, reabertura antes do fim, janela redimensionada e foco devolvido. Reter três vsyncs, capturas lógicas 80/112/144 ms e corte original >200 pixels quando aplicável. Manter comparação ARGB por linha. Guardar todas as amostras, incluindo falhas. Teste separado sem redução para interromper a 25/50/75%. Não mudar tempos para capturar apenas o melhor quadro.
- P1d · PhysicalReviewPageTest, LibraryAdaptiveTest, LibraryKeyboardTest, LibraryRotationTest e LibraryAccessibilityTest. Navegar até Laboratório → Teste físico. Comparar Padrão/Novo, desabilitar, restaurar. Trocar aba, rail e drawer, preservar consulta, primeiro item visível e seleção. Executar a jornada S3 de SPATIAL-SAMPLE.md. Disparar a modalidade de fixture correspondente no CI se a classe estiver no source set isolado.

## P2 · Reference e Wasm

```sh
python3 tools/test_prepare_reference_web.py
gradle -p reference-playground wasmJsBrowserDistribution --stacktrace
python3 tools/build_reference.py --sha "$(git rev-parse HEAD)" --playground reference-playground/build/dist/wasmJs/productionExecutable
python3 tools/test_reference_site.py _reference
python3 tools/test_reference_navigation.py _reference _shader-evidence/navigation
python3 tools/test_reference_runtime_failure.py _reference _shader-evidence/runtime-failure
python3 tools/test_reference_switch_lab.py _reference _shader-evidence/switch-lab
python3 tools/test_reference_keyboard.py _reference _shader-evidence/keyboard
python3 tools/test_reference_zoom.py _reference _shader-evidence/zoom
python3 tools/test_reference_shaders.py _reference _shader-evidence
```

Executar com ambiente Chromium da workflow e SHA que inclua a mudança. Além da suíte, verificar árvore de acessibilidade (papel, nome, checked, disabled, foco e anúncio único), recarga, botão Voltar, 320/390/768/1024/1440 px, baixa altura, zoom 200%, RTL e mudança dinâmica de redução. Demonstrar os dez procedurais, ambos os temas e fallback desligando o suporte. Comparar programa, ordem de uniforms, escala e safeAlpha. Verificar Frost e Optical separadamente sobre conteúdo móvel. Se o teste mede apenas instalação ou draw, registrar como tal. Comparar estados finais, limites de componente, direção e interrupção. Não exigir igualdade de rasterização entre plataformas nem relaxar goldens exatos na mesma plataforma.

## P3 · Arte, leitura e gesto

- Cenas fixas. Leitura em papel, impressão de alto contraste em rolagem, foto sintética com faixa branca e preta, gradiente suave, ruído, xadrez 1/4/16 dp, painel com dois tons, seleção rápida A→B→A e A→B→C, precisão 0→95→50→100, faixa com extremos coincidentes. Uma variável por estudo. Comparar 1×, cinza, ampliação para clipping e vídeo sem câmera lenta artificial.
- Capturar repouso, toque, meio, cancelamento, reversão e fim em claro/escuro. Fonte 100/130/200%, RTL, foco por teclado, TalkBack real, redução de movimento, duração zero, transparência reduzida e ambas. Testar 320/360/600/840 dp e paisagem nas telas que mudam layout. Alvo ≥48 dp, foco contínuo, texto sem truncamento funcional. Teste semântico não certifica TalkBack ou háptica.
- Medir contraste do pixel composto contra a cor do texto em máscara interna sem antialias das extremidades, usando prova irmã sem glifos para o fundo. Guardar mínimo, posição e quadro. Texto ≥4,5, grande e sinais essenciais ≥3, foco separado. Se a margem for insuficiente, exigir suporte sólido. Conferir luminância linear, pixels transparentes, preto/branco extremos, fundo desconhecido e stale. Perfil de teste sem conteúdo privado.

## P4 · Métrica física

O módulo nous-benchmark aponta a **:catalog**, TARGET com.felipeserver.nous.catalog. StudioBenchmark mede abertura e rolagem desse catálogo. Não usá-lo como prova da página física. Listar tarefas com `gradle -PenableNousBenchmarks=true :nous-benchmark:tasks --all`. Priorizar Perfetto/System Trace com o mesmo aparelho e a página correta. No debug usar números apenas para diagnóstico comparativo. Para orçamento de release usar variante profileable equivalente sem debugger e dados de teste, sem mudar assinatura ou distribuir candidato. Se indisponível, registrar impedimento.

1. Preferir Poco X8 Pro, Mali-G720 MC8, anotar build, driver, refresh real, bateria, temperatura, economia, brilho e densidade. Sem gravação durante benchmark. Três aquecimentos, depois cinco pares alternados AB/BA de 10 s por gesto sob carga semelhante. Medir também primeira abertura após início de processo em separado, sem chamar isso de cache de driver frio. Se aquecer ou perder taxa, descartar par com justificativa e repetir. Guardar valores individuais e mediana dos pares. Não extrapolar SwiftShader.
2. Em dispositivo de teste autorizado, pacote com.felipeserver.nous.spatial.sample. `adb shell dumpsys gfxinfo com.felipeserver.nous.spatial.sample reset` antes da sequência e `adb shell dumpsys gfxinfo com.felipeserver.nous.spatial.sample framestats` ao fim como apoio. Usar [FrameTimeline](https://perfetto.dev/docs/data-sources/frametimeline) em sistema compatível e trilhas de UI/RenderThread/GPU. Em 29/31 registrar fonte disponível e lacunas. `adb shell dumpsys meminfo com.felipeserver.nous.spatial.sample` antes e após 30 ciclos abrir/fechar e estabilizar. Usar Profiler de alocações em rodada separada.
3. Medir p50/p95/p99 de frame e tempo até apresentação, frames fora do prazo e jank por 100 quadros, taxa real de tela, primeira resposta DOWN→primeiro frame alterado e UP→assentamento. Referências 16,67/11,11/8,33 ms a 60/90/120 Hz. Registrar CPU e GPU separadas. Não somar tempos sobrepostos. Ausência de dado fica sem medição.
4. Se necessário inserir traces somente de diagnóstico para resolução, criação do programa, primeiro draw, coleta de estatística, contagem de hosts e invalidações. Tempo do construtor RuntimeShader não equivale ao custo do driver. Contar instâncias, duração de captura quando observável, pixels, passes, bytes alocados por gesto, PSS, nós retidos, recomposições do pai e irmãos, e 10 s em repouso. Usar tracing Compose ou Layout Inspector fora do ensaio de frame. Sem leitura interna disponível marcar desconhecido.
5. Rejeitar regressão reproduzida na segunda série com mediana p95 >1,05 × A ou jank acima de A em pelo menos quatro dos cinco pares. Investigar qualquer regressão de cauda p99. Rejeitar atraso extra sustentado ≥1 intervalo de tela no p95 de toque, criação de shader por frame, polling em repouso, efeitos duplicados, recomposição por quadro de irmãos estáticos, bitmap retido após saída ou crescimento monotônico de objetos da peça em três séries. Se diferença for indistinguível escolher a variante mais simples. Limiares são critérios futuros, não ganhos medidos.

## P5 · Registro e recuperação

Por combinação registrar ID, A/B, SHA, build, API, viewport, tema, fonte, idioma, perfil, preferências, estado, backend, fonte, comando, resultado esperado/observado, PNGs, vídeo, XML, trace, limitações e veredito. Não armazenar arquivos pesados na árvore. Vincular run e artifact, mostrar as capturas no chat. Falha de rede exige registrar HTTP e repetir quando normalizado. Falha de produto exige caso mínimo, correção e revalidação do mesmo caminho. Em falha intermitente manter status aberto. Não excluir asserções, alargar limites, atualizar baseline ou filtrar frames para obter aprovação. Reverter apenas a opção local ou commit isolado sem apagar concorrência. Revisitar downstream só quando o contrato/arquivo afetado mudar.
