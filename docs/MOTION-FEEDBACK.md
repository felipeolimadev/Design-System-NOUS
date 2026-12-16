# NOUS Motion Feedback System — R1

> Gestão de tarefas: consulte o [TODO oficial do Design System](https://github.com/users/felipeolimadev/projects/1/views/11). Este documento preserva contratos, metodologia e registros técnicos históricos. Estados, prioridades e próximos passos mencionados em rodadas anteriores são snapshots daquelas rodadas, não um backlog vigente.

Base: main / 561067ec0bd39bb1b68c55d9b26d3318eedd2c2d. Artefact Foundation, sem nova arquitetura óptica.

## Activity beam (candidato)
`Modifier.nousActivityBeam(active, shape, color, headColor, style, forceCanvas)` desenha sobre a superfície existente; o consumidor mantém o estado, texto e semântica. Usa cor semântica actionPrimary ou primary, duração NOUS, escala do sistema, política de motion reduzido e nível óptico. O feixe tem perfil assimétrico com ponta mais luminosa, fade, velocidade e direção controláveis. Android 33+ AGSL para retângulos e cantos circulares uniformes; demais geometrias, API 29–32 e economia usam Canvas. Shape genérico suporta perímetro de contorno único; múltiplos contornos não validados. Halo reduzido em Clean/economia; movimento reduzido usa traço estático. Sem loop de fase inativo; posições fora da janela, lifecycle abaixo de STARTED ou descarte suspendem o loop. Sem porcentagem fictícia.
O backend AGSL adapta SDF/perímetro do Border Beam (MIT, SHA 0855cf96819203fa803c4f3b5be1657e8b4620d7); evita o loop de 24 gaussianas original como candidato a custo menor, ainda sem benchmark. O fallback tem segmentos e não promete fidelidade óptica.
Exemplo no catálogo, Motion & interaction > Motion feedback lab; launch extra motion_feedback_lab=true. Controles de estado, backend, motion, material, sentido e velocidade. Ainda faltam validação de emendas/resize, vídeo claro/escuro, acessibilidade e hardware. Não migrar consumidores.

## Especificação histórica das primitivas (R1)
DistortionWave: referência Libraries.dev React Native Skia, SHA 9194b0e215390773abbc753da506b35a081ad501, licença MIT verificada. Front SDF com normal, deformação por amostragem dos pixels da camada, iluminação e dissipação. Adaptar ao AGSL/SkSL evitando 12 inputs e múltiplos blur passes do original; não prometer distorção real no fallback.

TransientFeedback: distinguir processamento, persistência, fila offline e erro; preservar callbacks, timeout acessível, sem navegação ou domínio. Web: port/fallback Compose WASM com interação e testes próprios, sem simular efeito por imagem. Publicação Maven exige gates das primitivas, sem disparar consumidores; handoff registra coordenadas e evidências reais.

## R2 — candidato integrado (solicitação Folio #11)
- Modifier.nousDistortionWave(eventId: Long?, origin: Offset, shape, style: NousWaveStyle, color, forceCanvas): IDs únicos por evento; null não dispara. Origem normalizada, preset Success, onda finita, shader AGSL sobre a própria camada; cache lazy por instância, filtro atualizado com uniforms. Fallback Canvas não refrata. Clean, alto contraste, economia e movimento reduzido suprimem a onda; cancelamento ao sair de STARTED. A implementação radial é independente; nenhuma captura externa.
- NousTransientFeedback(operationId: Long, state: NousTransientFeedbackState, onDismiss, ... slots): Processing/Success/Error/Queued, slots localizados, morph de tamanho e raio, beam apenas em processamento, onda apenas em Success. Timeout recomendado pelo AccessibilityManager, padrão 2s; callback único por operação montada, cancelado por troca de estado/ID ou descarte. Consumidor fornece ID único e estado real, não confundir fila com sucesso. Não há persistência, navegação ou retry automático.
- Demo usa operações simuladas explicitamente rotuladas, controles para backend e reduced motion; gate Android coleta amostras de frames e verifica confirmação, desaparecimento, fila/erro persistentes e retry. Amostras não equivalem a vídeo contínuo ou FPS físico; inspeção e validação ainda pendentes.
- A2: review 49807590390 interrompido por ANR Quickstep no emulador; usar caminho de recuperação existente que verifica identidade da janela do launcher, sem dispensar ANR do catálogo.
- Sem alteração de versões Maven ou consumidores até gates. Publicação separada após validação.

- Revisão dedicada: motion-feedback-review.yml recebe run_id e source_sha, reutilizando catalog-visual-review.yml sem ultrapassar o limite de 25 inputs do dispatch anterior.

- Run 49818380233: job build aprovado (AARs, testes JVM, APK assinado); publish-catalog falhou HTTP 403. O review permite artefato do build aprovado sem inferir publicação de release. O canal rolling não deve ser usado até reconciliação dos metadados.

## R3 — evidência e diagnóstico
- R2 review 49819484142/artifact 17012095425 aprovado em claro/escuro: sucessos 1/2/3, fila e erro persistentes, retry, modo reduzido. Capturas mostram feixe em posições distintas, card/cápsula legíveis, contorno estático em reduced. Amostras espaçadas (primeira 0,377–0,721s; sequência até 3,788s) insuficientes para isolar onda 620ms ou ausência de seam em todo perímetro. Não declarar aprovação óptica plena.
- R3 amplia laboratório com alvo de grade estático, duração diagnóstica 2800ms e amplitude/decaimento do preset original, baselines, frames e estado final nos backends automático, Canvas e reduced. Interrupção programada antes de timeout e repetição de confirmação verificam contagem de callbacks. Defaults da biblioteca não alterados.
- Canal rolling 83.1 restaurado após 403 (APK exato CI 49793431821, SHA256, assinatura e changelog conferidos). Opt-in [catalog-review-only] mantém testes/compilação e artefato assinado, sem atualizar canal durante revisão. Não alterar proteção/permissões do GitHub para contornar falha de publicação.

- Build R3 49821324099 aprovado (AARs, testes JVM e APK assinado); publicação rolling pulada conforme opt-in. Review 49822275244 iniciado com SHA 077c2ac. Últimas coordenadas Maven verificadas pela API Packages: designsystem e backdrop 0.1.0-artefact.49; não contêm estas APIs candidatas.
- Medição retrospectiva R2: quatro capturas de feixe em 1080×2400 por tema; ROI manual da cápsula [177,903)×[501,732), MAE RGB dos três frames contra o primeiro: claro 1,0721/1,1077/0,7788; escuro 1,1134/1,0115/0,6195. ROI central [225,855)×[558,675) idêntica (MAE 0) em todas as comparações. Demonstra alteração periférica sem alterar pixels centrais nestas amostras; não verifica continuidade de volta completa, acessibilidade ou FPS.

## Integração após publicação experimental verificada
Os exemplos abaixo descrevem as APIs publicadas experimentalmente na .50; verificar a proveniência e os metadados conforme o contrato de integração.
O dono da operação mantém um identificador Long único, não derivado da recomposição. O estado deve ser observado de uma fonte de verdade externa; processamento só enquanto existe operação real, fila não é sucesso e erro conserva ação de retry. A confirmação deve vir depois de persistência bem-sucedida, não da aceitação de uma tarefa em background.

```kotlin
NousTransientFeedback(
    operationId = operation.id,
    state = when (operation.status) {
        Status.Running -> NousTransientFeedbackState.Processing
        Status.Committed -> NousTransientFeedbackState.Success
        Status.Failed -> NousTransientFeedbackState.Error
        Status.Queued -> NousTransientFeedbackState.Queued
    },
    onDismiss = { id -> owner.dismissIfCurrent(id) },
    surfaceColor = productSurface,
    accentColor = productAccent,
    processingContent = { ProcessingCardContent() },
    successContent = { SuccessCapsuleContent() },
    errorContent = { ErrorCardContent(onRetry = owner::retry) },
    queuedContent = { QueuedContent() },
)
```

Os nomes Operation, Status, owner e os conteúdos acima são ilustrativos, pertencem ao consumidor. Os slots devem fornecer texto localizado, geometria card/cápsula, semântica e ações acessíveis. Evitar fillMaxWidth/altura fixa na raiz de sucesso se a intenção é encolher a cápsula. O feedback não abre outra tela, não remove dados e não substitui o journal da operação. O callback carrega o ID: o consumidor deve ignorar IDs obsoletos e evitar remontar o mesmo sucesso já descartado. Timeout recomendado pelo sistema pode exceder 2s; não impor outro timer concorrente que ignore acessibilidade. Não duplicar beam/wave em torno deste componente.

Para uso avulso, `Modifier.nousActivityBeam(active, shape, color, headColor, style, forceCanvas)` acompanha o contorno real, não uma porcentagem. `Modifier.nousDistortionWave(eventId, origin, shape, style, color, forceCanvas)` exige que pixels a deformar estejam abaixo desse modificador, inclusive background se desejado; passar null quando não houver evento. Nunca capturar superfície de outro aplicativo. O fallback Canvas não refrata; reduced/clean/alto contraste/economia suprimem a onda. `forceCanvas` permite diagnóstico. Não confundir confirmação visual com persistência.

Publicação: verificar ausência de coordenada em ambos os pacotes antes de subir a próxima versão pareada, preservar POM transitivo e pin exato. A entrega é experimental; inspeção Android em software GPU não comprova desempenho físico, TalkBack, API29–32 real ou qualidade visual final. Não alterar pins nem disparar builds de consumidores.

## R4 — publicação experimental .50
- Review R3 49822275244, artifact 17013485327: AGSL deformou a grade em claro/escuro, Canvas exibiu anel sem refração, reduced e settled retornaram exatamente ao baseline. Interrupção e repetição aprovadas. Duração diagnóstica 2800ms; hardware, TalkBack e volta completa do feixe pendentes.
- Coordenadas pareadas 0.1.0-artefact.50 preparadas após verificação de ausência nos dois pacotes. Publicação e POMs a verificar; sem migração de consumidores.

- Publicação .50 concluída com sucesso no run 49826267953 (attempt 1), SHA d8b47abffdbec24e3d69d14ff011184c90a61b86; ambos os módulos registrados e tarefas de geração de POM/publicação aprovadas nos logs. Build 49826267837 aprovada, sem substituir catálogo rolling. A leitura direta dos POMs remotos não foi concluída nesta sessão. A aprovação física permanece distinta; consulte o TODO para pendências atuais.

## R5 — port de referência, candidato

- Border Beam: shader AGSL upstream com SDF, perímetro inverso, bell profile, halo e 24 gaussianas. `NousBeamStyle.ReferenceLarge` (2.4s, fade 600ms, arco 0.36, glow 20dp) e `ReferenceSmall` (arco 0.50, glow 4dp); `NousBeamReferencePalette.Colorful` ou `single(color)`, overload de até oito cores. Os parâmetros existentes continuam aceitos; Canvas não reproduz a óptica completa.
- Waves: port Center smooth do shader e timeline MIT fixados na documentação anterior, inclusive campo, lente, blur progressivo, OKLab, franjas, bordas, hairline, sete lumps e 89 partículas. `NousWaveStyle.ReferenceCenter` usa 4180ms (antecipação 250ms; travel 3430ms; decay/fade e partículas conforme referência). Overload com `palette = NousWavePalette.ReferenceGreen` ou `ProductTint`, `referenceScale` opcional (dp por ponto de referência; null adapta largura a 390pt), `lightSurface` explícito para o material do produto. O overload antigo aceita amplitude/largura em dp; o novo usa pontos de referência por padrão. Success continua 620ms, versão temporal comprimida. Decay/illumination modulam settling/intensidade. Fallback Canvas não refrata; reduced/clean/economia/alto contraste suprimem a wave.
- Diferenças técnicas explícitas: RenderEffect Android recebe somente pixels da própria camada (sem captura externa, troca de duas views, pressão ou live layers Skia); blur near/far é amostrado com kernel local de nove taps, não as texturas gaussianas pré-computadas da referência. Port smooth Center não inclui modo dither, outros eixos ou modos de pressão/gesto. Origem é ponto normalizado, não retângulo do gatilho. Radius usa shape circular efetivo. Não afirmar equivalência de pixels nem desempenho sem comparação.
- Lifecycle: overload `NousTransientFeedback(..., dismissalMode = NousFeedbackDismissalMode.External, visible = ...)` deixa o caller controlar tempo, visibilidade, ações e lifecycle. Sem timer/callback interno nesse modo; `onMorphComplete(id,state)` comunica geometria assentada uma vez por estado de confirmação. Success e Queued podem usar cápsula; apenas Success dispara wave após tamanho e raio finais; eventId nulo antes do morph evita consumo antecipado. Overload Automatic anterior e timeout acessível preservados; slots, cores, raios, alinhamento e duração configuráveis no novo contrato.
- Catálogo: card com texto e grade, duração original, seleção da paleta de referência, indicador do backend de fato usado, controle externo e captura nominal de uma volta. Candidato ainda precisa compilar, executar gates nativos, inspecionar PNGs, comparar a referência e validar fisicamente. Sem publicação Maven antecipada ou alteração de consumidores.

## R5.1 — custo invariante do feixe
- As duas execuções de revisão nativa R5 perderam o emulador após iniciar a Activity, antes da primeira captura; não há diagnóstico conclusivo de driver ou app. Preservado o gate de ambos os temas.
- Candidato: posições, paleta e peso normalizado das 24 gaussianas calculados uma vez por frame em Kotlin, enviados por uniforms; shader mantém distância, cutoff, soma premultiplicada, equação do halo e perfil original. Não reduzir quantidade de blobs ou alterar preset. Comparação e build pendentes, sem afirmação de desempenho físico.

## R6 — estilos Reference e Elegant, candidato
- Preserva ReferenceLarge, ReferenceSmall, ReferenceCenter, Success e assinaturas existentes. Novos overloads com `preset = NousBeamPreset.Reference / Elegant` e `preset = NousWavePreset.ReferenceCenter / Elegant`, `style` opcional para override completo (use `NousBeamStyle.Elegant.copy(...)` ou `NousWaveStyle.Elegant.copy(...)`). Não são componentes/renderers distintos. Sem cor explícita, Reference usa paletas originais; Elegant usa acento do tema. A API antiga aceita o valor exato NousWaveStyle.Elegant para uso no feedback transitório; para personalizar a óptica Elegant avulsa, escolha o preset explicitamente.
- Beam Elegant: 1.9dp de núcleo, 32% de arco, 6dp de halo, intensidade do halo .22, volta 2.4s. Mantém as 24 gaussianas. Wave Elegant: 1150ms, 4dp amplitude, banda 32dp, decay 2.2, iluminação .055; mesmo campo de onda, frente e cauda cromáticas estreitas, rim reduzido, partículas discretas, sem kernel multi-tap; deslocamento único limitado a 1.25 unidades da referência. Preserva branch óptico Reference.
- Morph: Transition compartilhada para tamanho e raio, easing FastOutSlowIn, saída de conteúdo nos primeiros 28% e entrada após 30%; uma superfície, sem dois fundos, sem sobreposição intencional de texto; gate aguarda transição assentada para wave e callback. Conteúdo de saída perde semântica. Reduced usa transição instantânea. Callbacks e timeout existentes preservados.
- Catálogo: controle Style alterna Reference/Elegant nos espécimes de feixe, onda e lifecycle; replays usam IDs monotônicos. Revisão física R5.1 88.1 confirmou shader AGSL e feixe em fases distintas no escuro, mas revelou ghosting de texto durante a onda. R6 é candidato, não aprovação física, sem alteração de consumidor.

## R6 — publicação experimental solicitada
Felipe autorizou a publicação do par imutável 0.1.0-artefact.51 para integração deliberada ao Folio (Hub #102/#104). O HEAD documental f18ba1b conserva a árvore dos módulos do R6 3518de7, validado no CI 49857468601 e catálogo 91.1 no run 49858092427. Ambos os pacotes .51 estavam ausentes antes da alteração. O workflow artefact-package executa testes dos módulos e publica os dois artefatos. Confirmar conclusão, coordenadas remotas e POM transitivo no consumidor antes de atualizar o pin. Não constitui aprovação física/artística ou release estável; sem build cruzado.
