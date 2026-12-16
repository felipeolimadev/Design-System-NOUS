# NOUS — roadmap da fundação oficial
Decisão do responsável em 15/12/2026: promover Artefact Foundation à main, descontinuar Organic Spatial sem misturar arquiteturas. Tags de recuperação: archive/main-pre-artefact-2026-12-15 e archive/organic-spatial-2026-12-15.
- P0: medir Performance Lab schema 2 em dispositivo físico; preservar baseline, manter experimentos desligados por padrão. Comparação por software apresentou regressão e divergência visual; não inferir ganhos.
- P0: validar fallback, acessibilidade, redução de movimento/transparência, telas claro/escuro e desempenho real.
- P1: completar APIs genéricas de recorder morph, seleção/cards de documentos e editores; ampliar o catálogo Controls, Cards, Bars, Style.
- P1: refinar identidade NOUS, tipografia, materiais, motion e padrões de produto. Não copiar domínio de PDF do upstream.
- P1: reconstruir Reference com demonstrações reais; o índice HTML provisório não é uma portabilidade Wasm nem evidência visual.
- P2: validar individualmente as famílias, registrar maturidade por critérios com evidências; preparar release estável somente após aprovação.
- P2: migração manual de consumidores por versão imutável; sem disparos automáticos. Folio já usa versão experimental.

- Integração dos aplicativos consumidores segue o contrato central em [CONSUMER-INTEGRATION.md](CONSUMER-INTEGRATION.md): pins imutáveis, atualização deliberada por aplicativo e nenhum build cruzado automático.

- Execução da refatoração aprovada: [REFACTORING-ROADMAP.md](REFACTORING-ROADMAP.md) e [VALIDATION.md](VALIDATION.md).

- P0: [Performance Engineering](PERFORMANCE-ENGINEERING.md) integra instrumentação, captura, cache e política adaptativa; P1 inclui resolução óptica, shaders, materiais, barras e morphing; P2 validação integrada. Mantidas R1/R2 e demais obrigações.

- Motion Feedback System: [R3](MOTION-FEEDBACK.md), ActivityBeam, DistortionWave e TransientFeedback implementados como candidatos; lifecycle Android claro/escuro aprovado na R2; revisão óptica e interrupção/repetição R3 aprovadas em emulador. Catálogo web, hardware, publicação Maven pareada e integração deliberada de consumidores ainda pendentes.
