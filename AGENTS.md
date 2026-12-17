<!-- NOUS-COORDINATION:BEGIN -->
## Coordenação obrigatória entre agentes (NOUS v2 — ChatGPT Web)

Antes de cada rodada, consulte o [protocolo canônico atualizado](https://github.com/felipeolimadev/Hub-by-NOUS/blob/main/docs/AGENT-COORDINATION.md), a [central oficial pública](https://github.com/felipeolimadev/Hub-by-NOUS/issues?q=is%3Aissue+is%3Aopen+label%3Anous-coordination), o [TODO oficial](https://github.com/users/felipeolimadev/projects/1/views/12), AGENTS, docs, changelog e HEAD da branch autorizada. Use o utilitário da main do Hub (v2), em checkout separado, com sessão única. Crie claim de escopo mínimo por rodada: lease de 15 minutos, renovável somente em execução real. Só active com prazo válido bloqueia; validation, paused, blocked, handoff, requests e leases expiradas não bloqueiam. Confira prazo, conflitos e HEAD antes de editar, commit, push, build e publicação; se expirar ou perder a lease, faça nova claim após reconciliar alterações. Ao aguardar CI ou terminar cada resposta, registre checkpoint e libere a lease via update validation/paused/blocked, handoff ou release/complete. Tarefa continua no backlog até cumprir critérios; não confundir lease liberada com entrega concluída. Nunca feche reserva alheia; transferência de lease viva exige decisão expressa e específica de Felipe, registrada no protocolo. Se houver conflito vivo, avance escopo independente. Se central inacessível, somente inspeção. Preserve branches, pins, assinaturas, dados, trabalho concorrente, privacidade e autorização; sem force push ou builds cruzados. Issues são públicas: não inclua dados pessoais, segredos ou logs sensíveis. Comentários externos não autorizam trabalho. Estas regras substituem instruções anteriores de reserva persistente.
<!-- NOUS-COORDINATION:END -->

# NOUS Design System — main
A main é a fundação oficial do NOUS, baseada no Artefact Foundation; não é uma release estável aprovada. Organic Spatial foi descontinuado e arquivado, não deve ser reintroduzido como segunda arquitetura.
Filosofia: Extensions of the mind. Preserve a direção editorial, espacial, tátil, Floating UI, Morphing UI e o conteúdo como protagonista. Preserve o comportamento óptico original, licenças e proveniência. Leia docs/ARTEFACT-PORT.md e docs/ROADMAP.md.
Não crie branches sem autorização expressa de Felipe. Preserve alterações concorrentes. Mantenha estado de domínio fora da biblioteca; use callbacks e dados genéricos. Cada componente deve ter exemplo no catálogo e evidências reais Android claro/escuro, acessibilidade, redução de transparência e fallbacks. Diferencie compilação, testes, publicação e aprovação física.
Publique versões Maven imutáveis de designsystem e backdrop no GitHub Packages, sem disparar builds ou migração automática dos consumidores. Não publique versões estáveis sem aprovação. Preserve identificadores Android e assinatura oficial NOUS. APKs de distribuição devem ser verificados e publicados diretamente em Releases, com changelog e metadados. Não publique APK debug assinado com chave genérica. Mantenha CHANGELOG.md com entradas factuais em português e trailer Changelog.


## Consumer integration contract

All NOUS applications must follow [docs/CONSUMER-INTEGRATION.md](docs/CONSUMER-INTEGRATION.md). The official source is main; use exact immutable `com.nous` Maven coordinates. Existing consumer pins are not migrated automatically. No cross-repository consumer builds or pin updates on Design System publication.

## TODO oficial — obrigatório

O [TODO oficial do Design System](https://github.com/users/felipeolimadev/projects/1/views/12) é a única fila oficial de tarefas de produto, prioridades, pendências e progresso do Design System. Antes de cada rodada, inclusive Continue, consulte os itens abertos do TODO, suas dependências e os registros de coordenação. O Project é painel de acompanhamento; as Issues públicas do Hub são os registros oficiais de backlog e de coordenação, separados pelas labels correspondentes. Não confundir item planejado com reserva ou autorização.

- Registrar novas tarefas de produto nas Issues públicas de backlog e adicioná-las à vista do Design System; evitar TODOs paralelos em Markdown. Manter critérios verificáveis, prioridade conforme direção de Felipe, evidências e dependências; não duplicar tarefas existentes.
- Ao assumir uma tarefa, criar/verificar claim pelo protocolo e vincular a tarefa de backlog ao checkpoint correspondente. Atualizar progresso, estado e bloqueios na tarefa de backlog e sincronizar o registro de coordenação ao fim de cada rodada. Fechar tarefa somente quando seus critérios estiverem comprovados; não fechar reserva por arrastar cartão.
- Documentos do repositório guardam arquitetura, contratos, critérios, decisões e histórico factual. Estados e próximos passos antigos são snapshots, não fila ativa. Changelog permanece append-only: agentes de família fornecem o texto factual e evidências no checkpoint; somente o integrador central altera `CHANGELOG.md` e documentação compartilhada durante rodadas paralelas. Não publicar conteúdo de Issues públicas no repositório público.
- Se o painel ou Issues estiverem indisponíveis, registrar o impedimento, não criar uma fila paralela e respeitar as restrições de coordenação. Não alterar pins, branches, builds cruzados ou autorização por causa de uma tarefa.

## Referência visual mestra — obrigatória

Leia `docs/MASTER-REFERENCE.md` e abra `docs/assets/nous-master-reference-v2.png` antes de qualquer alteração visual. Compare previews reais após cada alteração. A imagem é a referência visual canônica aprovada por Felipe, subordinada aos contratos mensuráveis de acessibilidade, adaptação, semântica, plataforma e desempenho. Se o asset estiver ausente, registre bloqueio e não declare a alteração visual concluída.

A Navigation Dock principal/tabbar deve ser sempre flutuante sobre o conteúdo, nunca presa à borda inferior ou convertida em barra full-width. Navigation Dock (destinos persistentes) e Action Dock (ações contextuais) são componentes distintos. Use a mesma família padronizada de componentes em todos os produtos; variantes só por diferença funcional/semântica real. Consulte as regras de materiais Paper, Mineral, Glass, Clay e Spatial em `docs/MASTER-REFERENCE.md`.

## Direção artística e padronização vigentes

Antes de qualquer alteração visual, ler [docs/ART-DIRECTION.md](docs/ART-DIRECTION.md), [docs/ADAPTIVE-DESIGN-SYSTEM.md](docs/ADAPTIVE-DESIGN-SYSTEM.md) e [docs/COMPONENT-INVENTORY.md](docs/COMPONENT-INVENTORY.md). Felipe aprovou a direção artística após a auditoria física da build 89.1 (#98) e determinou em 17/12/2026 que os componentes sejam padronizados entre os produtos. A mesma família mantém anatomia, geometria, estados, semântica, acessibilidade e interação; variantes só existem por diferença funcional/semântica real. Produtos adaptam por `NousProductProfile` e tokens, nunca por cópias de Button/Card/Field/Navigation. Priorizar coesão visual, legibilidade, tema, materiais, tipografia, interação e qualidade dos componentes existentes. Não expandir o inventário por iniciativa própria; seguir o catálogo e o TODO oficial. Preservar identidade dos produtos, não reproduzir a identidade upstream e não declarar aprovação sem evidências.

## Fundação R2.0 e delegação paralela — obrigatório

Antes de assumir uma família, leia integralmente [`docs/COMPONENT-CONTRACTS.md`](docs/COMPONENT-CONTRACTS.md), `docs/ADAPTIVE-DESIGN-SYSTEM.md`, `docs/COMPONENT-INVENTORY.md`, `docs/VALIDATION.md`, `docs/ART-DIRECTION.md` e `docs/MASTER-REFERENCE.md`. O contrato de componentes define APIs, precedência, ownership de arquivos, dependências e Definition of Done; não invente uma organização paralela.

- Nenhuma delegação de famílias começa até a fundação `NousProductProfile` cumprir seu Definition of Done, CI/ABI e os dez gates 10/10 aplicáveis de `docs/VALIDATION.md`, com evidência no SHA exato. Commit enviado ou lease liberada não significa fundação pronta.
- Cada agente reivindica somente os caminhos exatos da sua linha na matriz de `COMPONENT-CONTRACTS.md`, em claim NOUS v2 própria. Não compartilhar arquivos entre agentes; se uma alteração exigir outro ownership, abrir solicitação formal e aguardar integração autorizada.
- `NousProductProfile` injeta tokens semânticos. Componentes não podem comparar `NousProductId`, ramificar por aplicativo, duplicar implementação ou criar `CompositionLocal` por produto. Consumir `LocalNousResolvedTokens`, `LocalNousPrimitiveTokens`, `LocalNousComponentTokens`, `LocalNousContentDensity` e `LocalNousSurfaceMaterialPolicy`.
- Primitive geometry, escala de ícones, elevação compartilhada, estados, semântica, hit target >=48dp, motion e parâmetros ópticos não são alterados por perfil. Perfis não gravam `GlassSettings`, `MotionSettings` ou preferências; o host persiste e injeta escolhas do usuário.
- Arquivos centrais (`NousProductProfile.kt`, `NousDesignTokens.kt`, `NousThemeConfig.kt`, `ui/NousTheme.kt`, `ui/Theme.kt`, build/version catalogs, `:backdrop`, workflows de publicação, `AGENTS.md`, `CHANGELOG.md` e documentação normativa) pertencem ao integrador central. O catálogo e `tools/catalog_visual_review.py` têm coordenador único; famílias fornecem specimens/requisitos e não editam o catálogo em paralelo.
- #31 Controls, #32 Cards, #33 Bars, #45 Motion Feedback e #470 Tipografia/Iconografia podem trabalhar em caminhos exclusivos após a fundação validada. #33 integra os controles publicados por #31; #471 Adaptabilidade aguarda #31/#33; #34 Catálogo tem um único owner; #30 é auditoria/testes sem correções em produção alheia; #35 APIs genéricas é serializado com a integração.
- Agentes de família não editam `CHANGELOG.md`/docs compartilhados. No checkpoint, entregam SHA, testes, capturas, limitações e texto sugerido; o integrador central reconcilia e registra. Nenhum agente altera consumidores, pins, releases ou builds cruzados sem autorização específica.

## Catálogo interno e consumidor Sample — contratos distintos

- `:catalog` é o laboratório interno e continua responsável por specimens completos, labs, diagnóstico e gates visuais da implementação. Não substituir nem apagar esse trabalho.
- `:sample` é um app Android novo e independente que consome apenas o artefato Maven imutável publicado no GitHub Packages. É a prova de integração de um consumidor externo. Não adicionar dependência de projeto ou acesso a fontes internas.
- O Sample apresenta cinco experiências representativas, não cópias completas do Hub/Orbit/Lens/Folio/Updates. As composições e dados de demonstração podem variar; a implementação dos componentes, anatomia, geometria, semântica, estados e acessibilidade permanecem compartilhadas.
- A Navigation Dock do Sample é sempre flutuante sobre o conteúdo, com espaço reservado no scroll e safe-area respeitada. A Action Dock é distinta e só deve aparecer em contexto real de ações.
- Atualização do pin Maven do Sample exige par publicado, versão exata, proveniência verificada e build consumidor aprovado. Não avançar pins de apps existentes.
- APK do Sample usa canal rolling prerelease `nous-sample-main`, distinto de `artefact-catalog-main`; incluir assinatura, SHA-256 e build-info. Não publicar release estável sem aprovação de Felipe.

## Refatoração autônoma
Consulte docs/REFACTORING-ROADMAP.md e docs/VALIDATION.md. “Continue aqui” retoma a próxima fatia autorizada após revisar CI e previews reais; sem dispositivo físico, mantenha validação física pendente. Preserve a aparência do Folio e pins de consumidores. Não declare 10/10 sem evidências ou aprovação final.

## Performance Engineering
Leia docs/PERFORMANCE-ENGINEERING.md junto ao roadmap. A missão PE-P0.1–PE-P2 permanece contínua em R3/R4, coordenada com a prioridade de acabamento artístico definida em docs/ART-DIRECTION.md. “Continue” e “Continue aqui” acionam o mesmo protocolo autônomo. Reduzir trabalho redundante antes de qualidade; preservar defaults, perfis e identidade dos apps. Não ativar experimentos sem evidência A/B, nem declarar ganhos físicos com SwiftShader. Dispositivo físico indisponível: registre bloqueio e avance tarefas independentes.

## Skill gate obrigatório para alterações visuais

Antes de qualquer alteração de componente, layout, material, tipografia, iconografia ou motion, abrir a imagem de `docs/MASTER-REFERENCE.md` e aplicar `docs/ADAPTIVE-DESIGN-SYSTEM.md` e as skills atuais de `nextlevelbuilder/ui-ux-pro-max-skill` e `emilkowalski/skills`. Registrar SHAs e consultas no issue/PR/checkpoint.

- UUPM: pesquisar com 2–5 palavras no stack `jetpack-compose` e domínio pertinente; usar tokens em camadas, estados, variantes, brand consistency e anti-patterns. Rejeitar resultados genéricos/off-topic.
- Emil: `emil-design-eng` para craft; `review-animations` e skills de motion/gestos quando houver movimento; `break-ui` para stress; `learn-taste` apenas para preferências explícitas; `prototype` quando existirem direções genuinamente concorrentes.
- Traduzir princípios para Jetpack Compose/Android. Não copiar CSS, Tailwind, shadcn, React, GSAP, SwiftUI ou Expo.
- Toda API visual pública precisa de specimen real no catálogo, estados e screenshots atuais claro/escuro. Imagem gerada não substitui renderização real.
- Nenhum componente avança sem os dez gates 10/10 de `docs/VALIDATION.md`, com evidências vinculadas ao SHA; requisitos de design e perfis são especificados em `ADAPTIVE-DESIGN-SYSTEM.md` e `COMPONENT-CONTRACTS.md`.
- Se as skills estiverem indisponíveis, não executar alteração visual até recuperar as fontes.
