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
