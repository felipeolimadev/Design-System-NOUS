# NOUS Motion Feedback System — R1
Base: main / 561067ec0bd39bb1b68c55d9b26d3318eedd2c2d. Artefact Foundation, sem nova arquitetura óptica.

## Activity beam (candidato)
`Modifier.nousActivityBeam(active, shape, color, headColor, style, forceCanvas)` desenha sobre a superfície existente; o consumidor mantém o estado, texto e semântica. Usa cor semântica actionPrimary ou primary, duração NOUS, escala do sistema, política de motion reduzido e nível óptico. O feixe tem perfil assimétrico com ponta mais luminosa, fade, velocidade e direção controláveis. Android 33+ AGSL para retângulos e cantos circulares uniformes; demais geometrias, API 29–32 e economia usam Canvas. Shape genérico suporta perímetro de contorno único; múltiplos contornos não validados. Halo reduzido em Clean/economia; movimento reduzido usa traço estático. Sem loop de fase inativo; posições fora da janela, lifecycle abaixo de STARTED ou descarte suspendem o loop. Sem porcentagem fictícia.
O backend AGSL adapta SDF/perímetro do Border Beam (MIT, SHA 0855cf96819203fa803c4f3b5be1657e8b4620d7); evita o loop de 24 gaussianas original como candidato a custo menor, ainda sem benchmark. O fallback tem segmentos e não promete fidelidade óptica.
Exemplo no catálogo, Motion & interaction > Motion feedback lab; launch extra motion_feedback_lab=true. Controles de estado, backend, motion, material, sentido e velocidade. Ainda faltam validação de emendas/resize, vídeo claro/escuro, acessibilidade e hardware. Não migrar consumidores.

## Próximas primitivas
- DistortionWave: referência Libraries.dev React Native Skia, SHA 9194b0e215390773abbc753da506b35a081ad501, licença MIT verificada. Front SDF com normal, deformação por amostragem dos pixels da camada, iluminação e dissipação. Adaptar ao AGSL/SkSL evitando 12 inputs e múltiplos blur passes do original; não prometer distorção real no fallback.
- TransientFeedback: lifecycle externo; distinguir processamento, persistência, fila offline e erro; preservar callbacks, timeout acessível, sem navegação ou domínio.
- Web: port/fallback Compose WASM com interação e testes próprios, sem simular efeito por imagem.
- Só publicar Maven após as três primitivas e gates previstos; sem disparar consumidores. Handoff Folio deve registrar coordenadas e evidências reais.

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
