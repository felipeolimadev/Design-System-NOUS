# NOUS — Contratos de componentes e execução paralela

**Status:** contrato-base R2.0 para implementação após a estabilização de `NousProductProfile`.
**Fonte normativa:** [`ADAPTIVE-DESIGN-SYSTEM.md`](ADAPTIVE-DESIGN-SYSTEM.md), [`COMPONENT-INVENTORY.md`](COMPONENT-INVENTORY.md), [`MASTER-REFERENCE.md`](MASTER-REFERENCE.md) e `AGENTS.md`.
**Backlog:** Issues `nous-backlog` do Hub e TODO NOUS — Project #1, View 12. Este documento define contratos e ownership; não cria backlog paralelo.

## 1. Objetivo

Permitir que famílias diferentes sejam implementadas por agentes independentes sem divergência visual, arquitetural ou de API. Cada agente recebe uma família e um conjunto de arquivos exclusivo. Nenhum agente deve precisar inventar paleta, tipografia, geometria, material, estados, semântica ou precedência.

A execução paralela só começa depois de um commit-base validado da fundação R2.0. Até lá, todas as famílias dependem do contrato em construção e não devem antecipar APIs.

## 2. Contrato de tema e tokens

### 2.1 Entrada canônica

```kotlin
NousTheme(
    profile = NousProductProfiles.Folio,
    choice = ThemeChoice.System,
    content = { /* conteúdo do produto */ },
)
```

Para hosts que já controlam o tema externo ou o portal, use `ProvideNousProductProfile(profile, choice, overrides)`. O provider deve envolver `GlassStage` quando conteúdo de portal/overlay precisar herdar os tokens.

APIs antigas permanecem válidas: `NousTheme(choice, ...)`, `NousTheme(config, ...)` e `ProvideNousTheme(config, ...)`. `NousThemeConfig` e seus construtores/copy não devem ser expandidos para carregar a nova configuração, pois isso alteraria a ABI. `NousProductProfile` é o contrato unificado; os `CompositionLocal` existentes são bridges/adaptadores compatíveis.

### 2.2 Camadas

| Camada | API | Responsabilidade | Ownership |
|---|---|---|---|
| Primitive | `NousPrimitiveTokens`, `NousSpacingScale`, `NousRadiusScale`, `NousIconSizeScale`, `NousElevationScale` | Unidade 4dp, escala de espaçamento/raio/ícone, níveis de profundidade 0–4 e mínimo de toque 48dp | Fundação central |
| Semantic | `NousSemanticTokens`, `NousSemanticColors`, `NousTypographyTokens`, `NousSurfaceMaterialPolicy`, `NousContentDensity` | Papéis de cor, texto, material por superfície e densidade de conteúdo | Perfil do produto |
| Component | `NousComponentTokens` (`button`, `field`, `card`, `selection`, `navigation`, `ink`, `feedback`) | Derivação dos papéis que cada família consome | Resolver central; uso pelas famílias |

Não criar quarta camada de tokens por produto. `NousComponentVariantDefaults` é metadado tipado de variante, não uma camada de tokens nem implementação paralela. Baseline comum atual: Button `Filled`, Chip `Assist`, TextField `Standard`, Card `Elevated`, Navigation `Dock`, Overlay `Sheet`. Uma família pode oferecer outras variantes por semântica/uso, mas não alterar o default por produto sem evidência e decisão documentada.

### 2.3 APIs que os agentes devem consumir

- `LocalNousResolvedTokens.current`: perfil, aparência resolvida e as três camadas. `MaterialTheme.colorScheme` e `MaterialTheme.typography` também refletem os papéis semânticos ativos.
- `LocalNousPrimitiveTokens.current`: geometria, escala e hit target. Exemplo de resolução de raio: `val radius = LocalNousPrimitiveTokens.current.radius.lg`; a família converte esse valor em `RoundedCornerShape(radius)` no componente, sem criar um valor por produto. Espaçamento de conteúdo vem de `spacing`; o mínimo de interação vem de `minimumTouchTarget` e nunca pode ser reduzido por densidade.
- `LocalNousComponentTokens.current`: papéis de cor derivados para famílias. Button lê `button`, TextField lê `field`, Card lê `card`, Selection lê `selection`, Navigation lê `navigation`, texto/ícones leem `ink` e feedback lê `feedback`. Não reconstruir essas cores a partir de `NousProductId` ou hex local.
- `LocalNousProductProfile.current`: identidade e política ativa.
- `LocalNousContentDensity.current`: apenas densidade de conteúdo/layout.
- `LocalNousSurfaceMaterialPolicy.current.forRole(role)`: intenção `Paper`, `Mineral`, `Glass`, `Clay` ou `Spatial` por superfície. O helper `Modifier.nousMaterial(role, shape)` mapeia Paper/Mineral/Clay→Editorial, Glass→Frosted e Spatial→Refractive, reutilizando o renderer atual.
- `NousProductProfile.withTypography(...)`: injeta/mescla `TextStyle`s usando famílias/fontes já pertencentes ao consumidor, preservando a escala base quando o override informa apenas a família. Ex.: Hub injeta Manrope/DM Sans; Lens injeta Plus Jakarta Sans/JetBrains Mono; Folio injeta Outfit/Fraunces; Orbit preserva seu mapeamento serif/sans. Não copiar fontes para o AAR comum. A preferência `AppFont.system` substitui as famílias de todos os papéis, inclusive mono/editorial, sem alterar tamanho/peso.
- `NousTypographyTokens.Default` fixa os papéis e a escala compartilhada; `mono` e `editorial` são papéis explícitos fora dos slots Material 3 e devem ser lidos em `LocalNousResolvedTokens.current.semantic.typography` quando aplicáveis.
- `LocalNousPrimitiveTokens` fornece spacing, radius, elevation ordinal e icon size; nunca hardcode dp/raio/ícone em uma família quando existe papel compartilhado.
- `NousThemeOverrides(accentId = ...)`: preferência de acento selecionada e persistida pelo host. A biblioteca não lê nem grava armazenamento.

Se `LocalNousResolvedTokens.current` for nulo, o componente está fora de um perfil. Deve manter fallback legado ou receber configuração explícita; não inventar cores locais. Componentes não devem comparar `NousProductId` nem criar branches/implementações por app: a diferença deve vir exclusivamente dos papéis resolvidos. Não criar novos `CompositionLocal` por produto.

### 2.4 Perfis de referência

| Perfil | Aparência | Identidade preservada | Observação de integração |
|---|---|---|---|
| `Hub` | Dark only | Grafite, mint configurável, acentos pastel; Editorial funcional | Host fornece o ID mint/lavender/blue/peach; fontes Manrope/DM Sans continuam no Hub |
| `Orbit` | Light/dark | Oliva/argila e minerais; Spatial contextual | Compartilha valores minerais com Folio, não layout nem tipografia |
| `Lens` | Light/dark | Optical Matte Carbon / Warm Baryta Paper, âmbar e papéis técnicos | Mono técnico/telemetria é fornecido pelo Lens; não globalizar cores do visor |
| `Folio` | Light/dark | Warm paper, oliva/argila; Editorial imersivo | Compartilha paleta mineral, mantém Outfit/Fraunces e tokens editoriais no Folio |
| `Updates` | Light/dark | Utilitário e preciso | Baseline atual é Material 3 padrão; não inventar uma marca/paleta antes da decisão de produto |

`NousProductProfiles` contém os perfis de referência para o catálogo e integração. Fontes, conteúdo, status de domínio, telemetria, dados de widgets e tokens ópticos específicos continuam no consumidor.

### 2.5 Precedência por dimensão

Não aplicar uma ordem global que confunda preferências distintas:

- **Cor:** parâmetro explícito do componente → override local explícito → preferência do usuário (ex.: accentId) → token semântico do perfil → fallback compartilhado.
- **Variante:** parâmetro explícito da instância → variante tipada solicitada pelo contexto → default compartilhado do perfil → default da família.
- **Material:** restrição de acessibilidade/opaque → parâmetro explícito do componente → papel semântico da superfície → fallback do renderer. `GlassSettings` ajusta qualidade óptica, não troca a identidade Paper/Mineral/Glass/Clay/Spatial.
- **Tipografia:** escala/fonte do sistema → `TextStyle` explícito → papel tipográfico injetado pelo perfil → `MaterialTheme` fallback.
- **Motion:** redução de movimento/escala do sistema → parâmetro explícito → preferência persistida em `MotionSettings` → física compartilhada. Perfil não grava `MotionSettings`.
- **Geometria:** primitivos compartilhados e semântica da família. Perfil não altera raio, altura interna, hit target ou foco.

As restrições de acessibilidade do sistema sempre prevalecem. Os adapters `LocalNous*` preservam overrides legados; preferir providers explicitamente aninhados dentro de `ProvideNousProductProfile` quando um componente precisar de exceção local.

## 3. Invariantes obrigatórios de toda família

1. Uma implementação por semântica, não uma cópia por produto.
2. API controlada e previsível; um único dono de estado e de ação.
3. Área interativa mínima de 48×48dp, mesmo se o desenho visível for menor.
4. Estados aplicáveis: idle, pressed, focused, hovered, selected, disabled, loading, error, success e empty.
5. Semântica Compose explícita: role, label, state, selected, progress/range, actions e live region quando aplicável.
6. Foco visível, teclado/IME, navegação direcional, Back, RTL e fonte ampliada até 2.0.
7. Light/dark; contraste medido sobre o material composto, não apenas no hex de origem.
8. `reduceMotion`, `reduceTransparency`, alto contraste e fonte do sistema não podem ser anulados por decoração.
9. Layout adaptável à janela real; nunca esconder overflow ou comprimir hit target.
10. Preservar motor óptico, shaders, parâmetros e física aprovados. Otimização exige medição A/B e equivalência visual.
11. Nenhum estado, callback, dado ou navegação de domínio deve ser movido para o Design System.
12. Toda variante deve ter motivo semântico/funcional e specimen; cor/fonte/material sozinhos não justificam variante.

## 4. Matriz de execução paralela

As reservas abaixo são ownership inicial de arquivos. O agente deve conferir o HEAD e a árvore atual antes de reivindicar. A claim NOUS v2 reserva caminhos exatos; se uma alteração exigir arquivo de outra família, abrir solicitação de dependência em vez de editar fora do escopo.

| Issue | Família | Ownership inicial sugerido | Pode iniciar em paralelo após o SHA-base? |
|---|---|---|---|
| [#31 Controls](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31) | Button/IconButton, Chip, TextField, Selection, SegmentedControl e acabamento visual de Dialog/Sheet/Toast | `ui/glass/Buttons.kt`, `Controls.kt`, `GlassSliderTrack.kt`, `GlassToggleTrack.kt`, `GlassRadioVisual.kt`, `GlassTickVisual.kt`, `SliderAccessibility.kt`, `ToggleDragResolution.kt`, `ToggleKeyboardActivation.kt`, `ui/viewer/ToolbarPrimitives.kt`, `ui/glass/Tabs.kt`, `ui/glass/Overlays.kt`, `ui/glass/GlassToastContent.kt` e testes correspondentes | Sim. Controls publica Button/Field/Chip/SegmentedControl e os wrappers legados; #33 consome esses contratos. #471 só recebe `Overlays.kt` após #31 concluir |
| [#32 Cards](https://github.com/felipeolimadev/Hub-by-NOUS/issues/32) | Card, Surface, conteúdo e compostos | `ui/home/CardPrimitives.kt`, `ui/glass/Surfaces.kt` e testes específicos | Sim. Não alterar tokens/tema; `Surfaces.kt` pertence integralmente a Cards, inclusive Rows, para evitar conflitos |
| [#33 Bars](https://github.com/felipeolimadev/Hub-by-NOUS/issues/33) | TopBar, NavigationBar, Toolbar, Dock e indicadores | `ui/home/CreateDock.kt`, `ui/glass/GlassTabContent.kt`, novo `ui/glass/NavigationBars.kt` e testes específicos | Sim, em arquivos próprios. Consome os controles/SegmentedControl publicados por #31; não editar `ToolbarPrimitives.kt`, `Tabs.kt`, `Adaptive.kt` ou `AdaptiveGlass.kt` |
| [#45 Motion Feedback](https://github.com/felipeolimadev/Hub-by-NOUS/issues/45) | Lifecycle, Beam e Wave; feedback controlado externamente | `ui/glass/NousTransientFeedback.kt`, `NousActivityBeam.kt`, `NousDistortionWave.kt`, `NousReferenceWave.kt` e testes correspondentes | Sim. #31 é dono do conteúdo visual Toast; #45 consome essa API, não edita `GlassToastContent.kt`/`Overlays.kt` e comunica integração via #27 sem alterar Folio |
| [#470 Iconografia/Tipografia](https://github.com/felipeolimadev/Hub-by-NOUS/issues/470) | Origem dos ícones e mapeamento de papéis tipográficos | `ui/AppIcons.kt`, `ui/Icons.kt`, `ui/theme/ClearTheme.kt`, `ui/foundation/NousTextRoles.kt`, assets/fontes comuns e testes correspondentes | Sim, desde que não altere `NousProductProfile.kt`, `NousDesignTokens.kt`, `NousThemeConfig.kt` ou `ui/NousTheme.kt` |
| [#30 Acessibilidade/Motion QA](https://github.com/felipeolimadev/Hub-by-NOUS/issues/30) | Validação transversal | Testes/harness novos em paths exclusivos, relatórios e fixtures de teste; sem edição de produção pertencente às famílias | Sim como auditoria/testes. Correções de produção viram requests/claims das famílias donas |
| [#471 Adaptabilidade](https://github.com/felipeolimadev/Hub-by-NOUS/issues/471) | WindowSizeClass, layout e overlays adaptativos | `ui/Adaptive.kt`, `ui/glass/AdaptiveGlass.kt`, `ui/glass/Overlays.kt` e testes específicos | **Depois de #31 e #33 estabilizarem**; recebe `Overlays.kt` após #31 e adapta sheets/bars sem reimplementar seus contratos |
| [#34 Catálogo](https://github.com/felipeolimadev/Hub-by-NOUS/issues/34) | Specimens, labs e navegação do catálogo | `catalog/src/main/java/com/nous/catalog/**`, `tools/catalog_visual_review.py`, workflow de review e testes de harness | Um único agente coordenador. Famílias entregam contratos/specimens desejados; não editam catálogo compartilhado em paralelo |
| [#35 APIs genéricas](https://github.com/felipeolimadev/Hub-by-NOUS/issues/35) | Compatibilidade, wrappers e API pública | `ui/Components.kt`, wrappers legados e baseline/API tooling | Serializado com integração das famílias |
| [#37 Evidência/maturidade](https://github.com/felipeolimadev/Hub-by-NOUS/issues/37) | Gates, maturidade e proveniência | Docs/relatórios e harness central; sem editar componentes em andamento | Coordenador após cada rodada; não é uma implementação concorrente |

### 4.1 Arquivos centrais — sem edição pelos agentes de família

Até autorização/claim própria do integrador, os agentes de família não editam:

- `designsystem/src/main/java/com/nous/designsystem/ui/foundation/NousProductProfile.kt`
- `designsystem/src/main/java/com/nous/designsystem/ui/foundation/NousDesignTokens.kt`
- `designsystem/src/main/java/com/nous/designsystem/ui/foundation/NousThemeConfig.kt`
- `designsystem/src/main/java/com/nous/designsystem/ui/NousTheme.kt`
- `designsystem/src/main/java/com/nous/designsystem/ui/Theme.kt`
- `designsystem/build.gradle.kts`, `backdrop/**`, version catalogs, workflows de publicação e pins Maven
- `AGENTS.md`, `CHANGELOG.md`, `FOUNDATION.md`, `ADAPTIVE-DESIGN-SYSTEM.md`, `COMPONENT-INVENTORY.md`, este contrato e baselines de ABI.

O integrador central é o único dono desses arquivos compartilhados durante as rodadas paralelas. Cada agente entrega no checkpoint o texto de changelog, docs que precisariam mudar, evidência, SHA e dependências; o integrador incorpora as atualizações compartilhadas após reconciliar commits. Isso evita conflito em `CHANGELOG.md` e documentação central sem perder o registro de cada contribuição.

### 4.2 Regras de sincronização

- #31 e #33 podem iniciar em paralelo em seus arquivos exclusivos: #31 publica Button/Field/Chip/SegmentedControl e wrappers de toolbar; #33 desenvolve Navigation/Dock em arquivos próprios e integra os contratos de #31 após sua primeira entrega estável. Não compartilhar `ToolbarPrimitives.kt` ou `Tabs.kt`.
- Todas as tarefas continuam na branch autorizada `main`; não criar branches sem autorização expressa.
- Cada agente usa sessão persistente própria e claim NOUS v2 de escopo mínimo, com SHA base, arquivos e recursos.
- Claims de famílias distintas não podem compartilhar caminhos. Arquivos mistos pertencem integralmente a uma família, como indicado acima.
- Antes de editar, commit, push, build ou publicação: validar lease, conflitos e HEAD remoto novamente.
- Se o push concorrente avançar main, reconciliar com fetch e integrar sem reset destrutivo/force push. Nunca sobrescrever trabalho alheio.
- `active` com lease válida é o único bloqueio; issues abertas sem lease viva não são motivo para aguardar.
- Ao pausar/aguardar validação, registrar checkpoint e liberar a lease. Claim não substitui revisão de concorrência.
- Não alterar consumidores, pins ou disparar builds cruzados automaticamente.
- Não publicar Maven/APK estável sem gates e aprovação; pacote imutável nunca é sobrescrito.

## 5. Entrega obrigatória de cada agente

1. SHA base e SHA final, arquivos alterados e issue vinculada.
2. Decisão de API e variante; nenhuma implementação duplicada por produto.
3. Testes JVM/semânticos relevantes e resultado real.
4. Specimen no catálogo coordenado e instrução de captura, se aplicável.
5. Evidência light/dark do SHA exato, estados relevantes e dispositivo/emulador.
6. Contraste composto, foco/teclado/TalkBack, RTL, fonte ampliada e reduced motion/transparency conforme aplicável.
7. Skill gate UUPM + Emil e sugestões rejeitadas com motivo.
8. Riscos, compatibilidade ABI, limitações e gates ainda pendentes.
9. Texto de changelog e atualização documental sugeridos ao integrador.
10. Checkpoint NOUS v2 e liberação da lease ao encerrar a rodada.

## 6. Definition of Done da fundação para delegação

A delegação paralela só é liberada quando:

- `NousProductProfile` e os cinco perfis compilam e passam testes;
- `NousTheme(profile)` e `ProvideNousProductProfile` funcionam em claro/escuro, respeitando Hub dark-only;
- adapters antigos preservam assinaturas e precedência;
- `primitive → semantic → component` está demonstrado no código e no catálogo;
- geometria e hit target são iguais entre os cinco perfis;
- o mesmo specimen foi capturado nos cinco perfis, nos temas suportados;
- preferências de Glass/Motion permanecem propriedade do usuário/host, sem escrita do perfil;
- API/ABI foi comparada; nenhum consumidor/pin/build cruzado foi alterado;
- docs e changelog refletem o SHA real e todos os gates pendentes estão explícitos;
- os dez gates de `VALIDATION.md` estão comprovados 10/10 no espécime de fundação e no SHA exato.

Até cumprir todos os itens, o estado é **fundação em validação**, não pronta para delegação.
