# NOUS — direção estratégica da fundação oficial

Decisão do responsável em 15/12/2026: promover Artefact Foundation à main, descontinuar Organic Spatial sem misturar arquiteturas. Tags de recuperação: archive/main-pre-artefact-2026-12-15 e archive/organic-spatial-2026-12-15.

## Gestão do trabalho

O [TODO oficial do Design System](https://github.com/users/felipeolimadev/projects/1/views/12) é a única fonte oficial de tarefas de produto, prioridades, pendências e progresso. A partir de 16/12/2026 este roadmap deixa de manter uma fila de execução paralela. O painel de coordenação e suas Issues continuam sendo a fonte oficial das reservas, dependências e checkpoints de agentes; uma tarefa de backlog não concede autorização nem reserva escopo.

## Direção aprovada em 16/12/2026

O [contrato de direção artística](ART-DIRECTION.md) é obrigatório e prevalece sobre orientações visuais históricas conflitantes. A avaliação física da build 89.1 identificou uma lacuna de identidade entre índice e componentes. A etapa atual prioriza o acabamento das famílias existentes: legibilidade, tema, composição, tipografia, materiais, geometria e motion. Corrigir defeitos críticos e consolidar a gramática visual antes de expandir inventário. Não rebaixar gates técnicos, acessibilidade ou desempenho; a ordem de trabalho está no TODO oficial.

## Direção técnica e artística

Artefact Foundation é a base tecnológica, não a identidade artística final. Preservar a linguagem editorial, espacial, tátil, Floating UI, Morphing UI e conteúdo como protagonista. Os contratos de APIs genéricas, materiais, tipografia, componentes, catálogo e acessibilidade devem respeitar as especificações e a evidência registrada. Não importar o domínio PDF upstream. Preservar defaults e compatibilidade, manter experimentos desativados até evidência A/B e não extrapolar desempenho de software GPU para hardware.

A documentação de execução, metodologia e critérios permanece em [REFACTORING-ROADMAP.md](REFACTORING-ROADMAP.md), [PERFORMANCE-ENGINEERING.md](PERFORMANCE-ENGINEERING.md), [FOUNDATION.md](FOUNDATION.md), [MOTION-FEEDBACK.md](MOTION-FEEDBACK.md) e [VALIDATION.md](VALIDATION.md). Não tratar índice HTML ou demonstração parcial como paridade Compose WASM. Maturidade exige evidências por família; aprovação física e artística e release estável dependem do responsável.

Integração dos aplicativos segue [CONSUMER-INTEGRATION.md](CONSUMER-INTEGRATION.md): pins imutáveis, atualização deliberada por aplicativo e nenhum build cruzado automático. O histórico factual das alterações permanece no [CHANGELOG](../CHANGELOG.md).


## Redirecionamento R2.0 — padronização e adaptação por produto (17/12/2026)

Esta seção substitui qualquer interpretação de que cada consumidor deve ter cópias de componentes próprios. A direção agora é uma fundação única com perfis semânticos limitados. O inventário completo está em [`COMPONENT-INVENTORY.md`](COMPONENT-INVENTORY.md); as regras estão em [`ADAPTIVE-DESIGN-SYSTEM.md`](ADAPTIVE-DESIGN-SYSTEM.md).

### Sequência de execução

1. **P0 — Theme/Profile ([#469](https://github.com/felipeolimadev/Hub-by-NOUS/issues/469)):** criar `NousProductProfile`, tokens em três camadas, precedência e adaptação compatível de `NousTheme`; separar defaults de preferências persistidas.
2. **P0 — Controls ([#31](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31)):** consolidar Button/IconButton, Chip, TextField e Selection; 48dp de área interativa, estados/semântica uniformes e wrappers antigos preservados.
3. **P0/P1 — Navigation ([#33](https://github.com/felipeolimadev/Hub-by-NOUS/issues/33), [#471](https://github.com/felipeolimadev/Hub-by-NOUS/issues/471)):** consolidar NavigationItem/ToolbarItem, TopBar, NavigationBar/Rail e ActionDock; separar SegmentControl de NavigationBar e usar WindowSizeClass.
4. **P1 — Surfaces/Cards/Rows ([#32](https://github.com/felipeolimadev/Hub-by-NOUS/issues/32)):** uma anatomia de Card/Surface/ListItem; cards de domínio compostos sobre a base; corrigir conteúdo que some por heurística de texto e nested click.
5. **P1 — Overlays/Feedback/Motion ([#30](https://github.com/felipeolimadev/Hub-by-NOUS/issues/30), [#45](https://github.com/felipeolimadev/Hub-by-NOUS/issues/45)):** host explícito, Dialog/Sheet/Menu por semântica, feedback com lifecycle, haptics e motion tokens; comparar Legacy/Bouncy com Precise sem reduzir qualidade óptica.
6. **P1 — Typography/Icons ([#470](https://github.com/felipeolimadev/Hub-by-NOUS/issues/470)):** papéis tipográficos e família de ícones únicos; resolver a discrepância `LucideIcons`/Material Rounded.
7. **P0/P1 — Catalog/Quality:** specimen individual por componente visual/variante/estado, capturas atuais com SHA, 10 gates 10/10 e testes `break-ui`.
8. **Integração:** somente depois de a fundação estar estável e por solicitação formal; migrar um consumidor por vez sem atualizar pins cruzados automaticamente.

### Dependências e bloqueios

- Não ampliar o inventário de componentes antes de consolidar famílias existentes.
- Não marcar maturidade 100% por contagem de specimens ou build verde.
- Não reduzir refração, blur, profundidade, iluminação, dispersão, translucidez ou física para mascarar custo; otimizar motor/captura/cache e comprovar por medição.
- Não atualizar API baseline `.14` para `.51` sem inventário JVM e comparação de ABI.
- O backlog executável está exclusivamente nas Issues `nous-backlog` e no [TODO geral NOUS — Project #1, View 12](https://github.com/users/felipeolimadev/projects/1/views/12).
