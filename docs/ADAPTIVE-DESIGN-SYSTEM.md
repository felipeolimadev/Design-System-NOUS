# NOUS — Sistema de componentes padronizado e adaptável

**Status:** especificação normativa aprovada para orientar a próxima etapa de implementação.
**Data:** 2026-12-17
**Baseline auditada:** `Design-System-NOUS/main` em `8a99ae64144d3dbbc9bed55f56d1f41c2377aaa1` (`0.1.0-artefact.51`).
**Escopo desta rodada:** arquitetura, contratos, inventário, regras e backlog. Nenhum componente, consumidor, pin Maven ou parâmetro óptico foi alterado.

## 1. Decisão central

O NOUS terá **uma única fundação de componentes, com anatomia, comportamento, estados, semântica, acessibilidade e geometria compartilhados**. Cada produto poderá adaptar a experiência por meio de um `ProductProfile` limitado a tokens semânticos e composição; não poderá criar cópias próprias de componentes básicos.

A correção explícita de Felipe em 2026-12-17 é normativa:

> Os componentes precisam sim ser padronizados, talvez isso que esteja gerando essa falta de característica. Se por exemplo, vc tiver um botão, pode criar variações dele se for realmente necessário.

Consequências obrigatórias:

1. Um botão continua sendo o mesmo componente em Hub, Orbit, Lens, Folio e Updates.
2. Variações são permitidas quando representam uma diferença real de semântica, interação ou contexto; não para criar cinco versões de marca.
3. Cor, fonte, material ou densidade não justificam duplicar uma implementação. São tokens/configuração do perfil.
4. Um componente especializado de domínio deve ser composto a partir da fundação compartilhada. Só permanece no Design System quando houver reutilização comprovada ou valor claro como primitiva pública.
5. APIs existentes são preservadas durante a migração. Wrappers legados não serão removidos sem análise de ABI e plano de compatibilidade.

## 2. Arquitetura-alvo

```text
NOUS Foundation
  ├── Primitive tokens
  ├── Semantic tokens
  ├── Component contracts + shared state/interaction engines
  ├── Shared motion, accessibility and optical engines
  └── Canonical component catalogue
             │
             ▼
     NousProductProfile
       ├── Hub — Editorial funcional
       ├── Orbit — Spatial contextual
       ├── Lens — Tátil instrumental
       ├── Folio — Editorial imersivo
       └── Updates — Utilitário e preciso
             │
             ▼
      Product composition / screens
```

`ProductProfile` é uma configuração imutável da camada semântica, não uma cópia de tema, uma sub-biblioteca ou uma coleção de componentes próprios do aplicativo.

### 2.1 Camadas de tokens

A arquitetura segue as três camadas de Design System da UI UX Pro Max:

1. **Primitive tokens:** valores brutos com nomes de escala, sem significado de produto (`neutral.*`, `accent.*`, `space.*`, `radius.*`, `motion.*`). Não devem ser consumidos diretamente por telas.
2. **Semantic tokens:** papéis que explicam intenção (`surface.canvas`, `surface.content`, `surface.raised`, `text.primary`, `text.secondary`, `action.primary`, `status.error`, `selection.active`, `focus.ring`). O perfil do produto fornece valores para esses papéis.
3. **Component tokens:** decisões locais derivadas dos papéis semânticos (`button.container`, `button.content`, `field.outline`, `card.surface`, `navigation.indicator`). Componentes não recebem hex, fonte ou raio arbitrário em cada chamada.

Não criar uma quarta camada de tokens por produto. O perfil injeta valores na camada semântica; os componentes derivam os seus tokens a partir dela.

### 2.2 Precedência e preferências

A precedência é definida por dimensão, pois uma única ordem global confundiria overrides de cor, material, motion e geometria:

- **Cor:** parâmetro explícito do componente → override local explícito → preferência do usuário (ex.: accentId) → token semântico do perfil → fallback compartilhado.
- **Variante:** parâmetro explícito da instância → variante tipada solicitada pelo contexto → default compartilhado do perfil → default da família.
- **Material:** restrição de acessibilidade/opaque → parâmetro explícito do componente → papel semântico da superfície → fallback do renderer. `GlassSettings` ajusta qualidade óptica, não troca a identidade Paper/Mineral/Glass/Clay/Spatial.
- **Tipografia:** escala/fonte do sistema → `TextStyle` explícito → papel tipográfico injetado pelo perfil → `MaterialTheme` fallback.
- **Motion:** redução de movimento/escala do sistema → parâmetro explícito → preferência persistida em `MotionSettings` → física compartilhada. Perfil não grava `MotionSettings`.
- **Geometria:** primitivos compartilhados e semântica da família. Perfil não altera raio, altura interna, hit target ou foco.

As restrições de acessibilidade do sistema sempre prevalecem. Defaults do produto e preferências persistidas do usuário são conceitos separados. `NousProductProfile` e `ProvideNousProductProfile` são puros: não leem nem gravam armazenamento. O host continua responsável por persistir preferências e passá-las ao tema.

### 2.3 Contrato implementado de `NousProductProfile`

A implementação R2.0 introduz os seguintes contratos públicos em `ui/foundation`:

- `NousProductProfile`, `NousProductId`, `NousAppearancePolicy` e `NousAccentPolicy`;
- `NousSemanticTokens`, `NousSemanticColors`, `NousTypographyTokens`, `NousSurfaceMaterialPolicy` e `NousContentDensity`;
- `NousComponentVariantDefaults`, com defaults tipados compartilhados (Button Filled, Chip Assist, TextField Standard, Card Elevated, Navigation Dock e Overlay Sheet), sem classes ou implementações por produto;
- `NousPrimitiveTokens`, `NousComponentTokens` e `NousResolvedTokens`;
- `resolveNousTokens(profile, isDark, overrides)`, resolver puro sem `Context`, persistência ou efeitos globais;
- `ProvideNousProductProfile(profile, choice, overrides)` e overload `NousTheme(profile, ...)`.

`NousThemeConfig` permanece com construtores/copy e assinatura anteriores. O provider de perfil adapta os papéis para os `CompositionLocal` existentes (`NousSpacing`, feedback, seleção, slider, barras/cards, tipografia editorial e `GlassComponentAppearance`). Providers explicitamente aninhados continuam sendo overrides locais. Os overloads antigos `NousTheme(choice, ...)`, `NousTheme(config, ...)` e `ProvideNousTheme(config, ...)` permanecem disponíveis.

`NousProductProfiles` fornece os cinco perfis de referência. Hub é dark-only e mantém os quatro acentos configuráveis já existentes; Orbit/Folio compartilham a paleta mineral sem compartilhar composição ou tipografia; Lens preserva Carbon/Baryta e âmbar; Updates usa Material 3 padrão como baseline, sem identidade inventada. A escala de papéis é compartilhada em `NousTypographyTokens.Default`; famílias tipográficas continuam assets do consumidor e são mescladas por `withTypography`, preservando tamanho/peso quando o override informa apenas a família. Não são copiadas para o pacote comum. `mono` e `editorial` permanecem papéis explícitos em `LocalNousResolvedTokens`, fora dos slots Material 3.

O perfil injeta somente tokens semânticos. `NousComponentTokens` deriva os papéis de Button, Field, Card, Selection, Navigation, Ink e Feedback. O perfil não fornece implementações, callbacks, cores ad hoc de componente, parâmetros ópticos nem preferências persistidas.

Tokens de conteúdo específico — por exemplo, cores de clima, calendário, áudio ou telemetria — permanecem no produto consumidor. O Design System possui os papéis compartilhados da interface, não precisa absorver todos os dados visuais de cada tela.

## 3. Componentes: contrato compartilhado e variantes limitadas

### 3.1 Regra para criar variantes

Uma variante só pode existir quando a diferença é observável e justificada por pelo menos um destes motivos:

- semântica distinta (ação principal, filtro selecionável, item de navegação);
- interação distinta (clique, seleção, arraste, ajuste contínuo);
- contexto estrutural distinto (barra superior, navegação inferior, painel lateral);
- conteúdo que exige composição própria, mas ainda reutiliza a anatomia e os tokens da família.

Não criar variantes apenas por cor, fonte, aplicativo, nome de tela ou preferência isolada de um agente. Tamanho, cor e material devem ser propriedades/token roles quando não mudarem a semântica do componente.

Toda variante deve documentar: propósito, casos de uso, parâmetros, estados, semântica, diferenças de geometria, tema claro/escuro, comportamento adaptativo, movimento, acessibilidade e specimen no catálogo.

### 3.2 Famílias canônicas

| Família | Contrato compartilhado | Variações permitidas (não exaustivas) | Implementações atuais a consolidar |
|---|---|---|---|
| Button / IconButton | Uma anatomia, feedback, foco, estado disabled/loading e semântica | Filled, Tonal, Outlined, Text; IconButton como componente semântico próprio; tamanhos visuais | `GlassPill`, `GlassTextAction`, `GlassCircle`, `HeaderGlassButton`, `GlassBackButton`, `BarGlyphButton`, `RoundTool`, `SheetCircleButton`, `StepButton`, `UndoMenuButton` |
| Chip | Uma anatomia de seleção/ação compacta | Assist, Filter, Input, Suggestion | `GlassChip`, `PhotoChip`, `Chip`, `CheckPill`, `SubDot`, `ColorDot` |
| TextField | Um contrato de entrada e decoração | Standard, Search, Multiline; password/clear/leading/trailing como capacidades | `GlassTextField`, `SearchBar`, `SubTextField`, `PdfField` |
| Selection | Estados e semântica compartilhados; interação apropriada por tipo | Switch, Checkbox, Radio, Slider, RangeSlider, SegmentedControl | `GlassToggle`, `GlassSlider`, `GlassRadio`, `GlassTick`, `FeltSlider`, `StraightenDial`, `GlassTabs` |
| Card | Uma anatomia de conteúdo, hierarquia, padding, ações e superfície | Filled, Elevated, Outlined, Media; slots para conteúdo/ações | `GlassCard`, `GlassPanel`, `GlassListPanel`, `WashPanel`, `CollectionCard`, `StackCard`, `ListCard`, `NoteCard`, `VoiceCard` |
| ListItem / SettingsRow | Uma estrutura leading/content/trailing com um único dono de interação | Standard, Selectable, Toggle, Action | `GlassRow`, `SheetRow`, `SettingRow`, `ToggleRow`, `SettingsChoice` |
| Navigation / Toolbar | Itens, seleção, foco, ações e indicador compartilhados | TopBar, BottomBar, Rail, ContextualToolbar, ActionDock | `GlassTopBar`, `GlassBars`, `QuickToolbar`, `SubToolbar`, `DockItem`, `LabeledDockItem`, `ToolTab`, `CreateDock`, `GlassTabs` |
| Surface | Política comum de superfície, contorno, elevação e material | Solid, Elevated, StaticTranslucent, Frosted, Refractive | `GlassCard`, `GlassPanel`, `GlassListPanel`, `WashPanel`, `GlassLayer`, `OverlayMaterial`, `NousMaterial` |
| Overlay | Host, insets, foco, back, dismiss e transições compartilhados | Dialog, BottomSheet, SideSheet, Menu, Popover, Tooltip | `GlassDialog`, `GlassSheet`, `GlassMenu`, `GlassOverlay`, `GlassOverlayLayer`, `GlassStage`, `GlassHost`, `PdfDialog`, `PdfSheet` |
| Feedback | Estado, duração, ação, semântica e lifecycle compartilhados | Progress, Activity, Success, Error, Queued, Toast/Snackbar | `GlassLoader`, `GlassToast`, `NousTransientFeedback`, `NousActivityBeam`, `NousDistortionWave`, `NousReferenceWave`, `HintToast` |
| EmptyState | Conteúdo, ilustração opcional, explicação e ação | Empty, Error, Permission, Offline | `EmptyHero` |
| Instrument | Interação tátil e acessibilidade compartilhadas | Dial, range, precision control | `StraightenDial`, `FeltSlider`, controles do editor |

Os nomes acima descrevem contratos-alvo; não autorizam adicionar todos como novas classes imediatamente. Primeiro consolidar as APIs existentes, evitar expansão de superfície pública e preservar ABI.

### 3.3 Geometria e densidade

- `NousPrimitiveTokens.Default` é compartilhado: unidade de espaçamento 4dp; escala 4/8/12/16/24/32dp; raios 4/8/12/16/24dp e pill; ícones 16/20/24/32dp; níveis ordinais de elevação 0–4 (base/subtle/card/floating/overlay); hit target mínimo 48dp. O construtor rejeita escalas fora da grade 4dp, sequências não crescentes e hit targets menores.
- O perfil do produto não redefine os raios de botão, chip, campo, card, menu, sheet ou diálogo.
- Exceções geométricas são parte da semântica do componente (por exemplo, IconButton circular) ou do conteúdo (moldura de fotografia), não uma skin do aplicativo.
- `NousContentDensity` altera apenas a densidade de conteúdo/layout (gaps e quantidade de informação). Não altera padding interno de controles, escala geométrica, fonte mínima, foco ou hit target.
- `ProvideNousProductProfile` adapta `NousSpacing` para a mesma grade em todos os perfis, com row/field minHeight de pelo menos 48dp.
- A grade usa múltiplos coerentes da unidade-base de 4dp. Valores intermediários precisam de razão de renderização documentada, não podem aparecer por acaso em cada tela.

## 4. Perfis de produto — identidade preservada, componentes compartilhados

As identidades abaixo já foram aprovadas. O perfil futuro deve mapear os tokens existentes; não deve inventar uma nova marca ou substituir o design dos consumidores.

| Produto | Direção aprovada | Dados de identidade já existentes | O que o perfil deve configurar | O que permanece compartilhado |
|---|---|---|---|---|
| Hub | Editorial funcional | Tema escuro atual, acento configurável, neutros grafite e acentos pastel; Manrope/DM Sans em conteúdo existente | Papéis de cor do shell, acento configurável, papéis tipográficos e densidade editorial | Botões, campos, cards-base, navegação, ícones, geometria, estados e toque |
| Orbit | Spatial contextual | Tokens minerais oliva/argila, headlines serifadas e corpo sans; overlays contextuais | Papéis de material para chrome contextual, paleta e papéis tipográficos | Mesma anatomia de controles, botões, chips, rows, overlays e indicadores |
| Lens | Tátil instrumental | Optical Matte Carbon / Warm Baryta Paper, âmbar, Plus Jakarta Sans e JetBrains Mono para telemetria | Paletas clara/escura, papéis instrumentais e mono apenas para dados técnicos | Controles, estados, acessibilidade, botões, campos e escala geométrica |
| Folio | Editorial imersivo | Warm paper, oliva/clay, tokens originais claro/escuro, Outfit/Fraunces em papéis de conteúdo | Paleta, papéis editoriais e política de material por superfície | Componentes, formas compartilhadas, estados, semântica e motor óptico |
| Updates | Utilitário e preciso | Atualmente sem perfil visual próprio; Material 3 padrão e cartões convencionais | Perfil inicial com hierarquia de status, versão, integridade, progresso e semântica de atualização | Toda a fundação e todos os contratos de componente |

**Baseline de consumidores consultada (somente leitura):** Hub `a4f1e684`; Orbit `78f5bf53`; Lens `b2859901`; Folio `9387fb08`; Updates `6092ad7f`.

**Perfis de referência implementados:** `NousProductProfiles.Hub`, `.Orbit`, `.Lens`, `.Folio` e `.Updates`. Os perfis armazenam papéis semânticos; os assets de fonte e tokens de domínio continuam nos consumidores. O catálogo deve renderizar o mesmo specimen em todos os perfis e comprovar geometria/hit target idênticos.

Restrições adicionais:

- Não migrar pins Maven nem alterar consumidores nesta rodada.
- Orbit e Folio compartilham parte dos valores minerais, mas não devem compartilhar composição de tela ou identidade editorial.
- O perfil Hub não deve absorver todas as cores de widgets específicos. Cores de clima, música, calendário e conteúdo permanecem tokens do Hub.
- O perfil Lens não transforma telemetria, visor ou molduras fotográficas em estilos globais de todos os produtos.
- O perfil Folio mantém seus valores ópticos aprovados; não substituir refração por uma versão simplificada para obter economia aparente.
- O perfil Updates deve usar estados semânticos (`updateAvailable`, `verified`, `warning`, `blocked`) em vez de cores ad hoc.

## 5. Identidade compartilhada

### 5.1 Tipografia

- Um conjunto compartilhado de papéis e escalas: `Display`, `Headline`, `Title`, `Body`, `BodyStrong`, `Label`, `Caption`, `Mono` e `Editorial` quando necessário.
- O perfil pode mapear família tipográfica para um papel; não pode criar estilos arbitrários por card ou componente.
- Controles, navegação, campos e estados usam os mesmos papéis de UI dentro de cada perfil.
- Serif editorial é reservada a conteúdo/editorial e mono a telemetria/valores técnicos. Não alternar fontes apenas para diferenciar cada card.
- Corpo e instruções essenciais não podem depender de microtexto. Usar 14sp como referência mínima para corpo de UI e 12sp para metadados secundários; qualquer exceção abaixo disso precisa ser não essencial, documentada e legível no dispositivo. Não reduzir texto para caber em largura fixa.
- Valores que mudam numericamente usam algarismos tabulares quando a comparação/alinhamento for relevante.

### 5.2 Iconografia

- Um único sistema de ícones NOUS para todos os produtos, com família, grade, alinhamento, espessura e tamanhos consistentes.
- Cor de ícone vem de papéis semânticos compartilhados; não criar uma paleta de ícones diferente por aplicativo.
- Não usar emoji como substituto de ícone de interface.
- A API `LucideIcons` atual precisa ser auditada: o arquivo `AppIcons.kt` mapeia a maior parte dos símbolos para Material Icons Rounded, embora o nome/documentação sugira Lucide. Confirmar o gerador/fonte real antes de escolher uma migração; não trocar o pacote sem comparação e aprovação.

### 5.3 Materiais e óptica

- Conteúdo, leitura e dados permanecem em superfícies que priorizam legibilidade.
- Vidro, refração, profundidade, dispersão, iluminação e morphing são materiais/efeitos compartilhados aplicados por papel semântico, não skins diferentes por aplicativo.
- **Preservar a qualidade óptica aprovada.** Não reduzir refração, blur, profundidade, iluminação, dispersão cromática, translucidez ou comportamento físico como atalho de performance. Otimizar captura, invalidação, cache, shaders, área de rasterização e agendamento; qualquer adaptação de qualidade precisa de medição A/B, equivalência visual e aprovação.
- `Solid`, `StaticTranslucent`, `Frosted` e `Refractive` são papéis do mesmo sistema de materiais. A seleção do papel não altera os parâmetros internos do motor sem evidência.
- Não empilhar capturas/transparências sem necessidade. Se houver camadas ópticas, validar contraste e custo da composição inteira.
- Fallback de transparência reduzida é uma resposta a preferência/acessibilidade do sistema ou do usuário, não o default imposto a todos.

### 5.4 Movimento e toque

- Um único sistema de tokens de movimento e física alimenta controles, navegação, morph, feedback e gestos.
- Preservar a qualidade física e a continuidade dos perfis aprovados; não eliminar springs, reduzir duração ou enfraquecer feedback como atalho de performance.
- A direção artística vigente exige remover a sensação cartunesca/oscilações ornamentais. `MotionStyle.Default = Bouncy` e os caminhos `Jelly/Legacy` são baseline a comparar com `NousMorphCharacter.Precise`, não a identidade final aprovada.
- Fazer A/B isolado Legacy/Precise em abertura, seleção, fechamento, Back, interrupção, reversão e reduced motion. Só promover `Precise` após evidência temporal/visual suficiente e aprovação; esta rodada documental não altera defaults.
- Novas animações devem ter propósito, frequência de uso, easing, duração, distância, origem, interrupção, reversão, custo e fallback de movimento reduzido documentados.
- Gestos seguem o dedo em relação 1:1 enquanto ativos, preservam velocidade ao soltar quando apropriado, são interrompíveis e não bloqueiam navegação do sistema.
- Não animar repetidamente cada item de uma lista em scroll. Stagger só quando a entrada do conjunto for significativa, limitado e mensurado.
- Beam e wave são feedbacks contextuais, não ornamentos universais. A wave de sucesso não aparece em erro/fila; o beam representa atividade indeterminada, nunca progresso percentual.

## 6. Acessibilidade, responsividade e qualidade

### 6.1 Requisitos não negociáveis

- Área interativa mínima de **48 × 48dp**. O desenho visível pode ser menor; a caixa de interação continua com 48dp.
- Contraste de texto normal de pelo menos **4.5:1**; texto grande e componentes gráficos seguem os critérios aplicáveis de contraste. Medir sobre o material composto, não apenas sobre a cor base.
- Semântica Compose explícita para papel, estado, seleção, progresso, valor ajustável, rótulo e ações personalizadas.
- TalkBack, teclado/foco visível, navegação direcional, RTL e fonte ampliada.
- Suporte a `fontScale` 1.0, 1.3, 1.5 e 2.0; nenhuma informação essencial pode desaparecer por `maxLines`, `autoSize` ou largura fixa.
- `reduceMotion` e `reduceTransparency` respeitam preferências do sistema/usuário e mantêm a informação final disponível.
- Estados mínimos por componente: idle, pressed, focused, hovered quando aplicável, selected, disabled, loading, error, success e empty quando fizer sentido.

### 6.2 Layout adaptativo

- Adaptar pela largura/altura real da janela, não apenas pelo modelo do dispositivo ou `LocalConfiguration` global.
- Usar classes `Compact`, `Medium` e `Expanded` (ou `WindowSizeClass` equivalente), com comportamento explícito para split-screen, landscape, tablets, janelas redimensionáveis e foldables.
- Considerar postura/hinge quando houver dispositivo dobrável; não colocar conteúdo interativo atravessando a dobradiça.
- Top bar, dock, sheet, diálogo, listas e cards precisam de comportamento definido por classe de janela.
- Sheet pode ser bottom sheet em janela compacta e side/center sheet em janela expandida, desde que a mesma semântica e o mesmo contrato sejam mantidos.
- Reservar espaço para conteúdo assíncrono e evitar layout shift; não usar medidas fixas para esconder overflow.

## 7. Compatibilidade e migração

1. A fundação atual `:designsystem` e o módulo `:backdrop` permanecem a base. Não reintroduzir Organic Spatial como motor paralelo nem copiar o motor óptico para consumidores.
2. Novos contratos canônicos devem envolver/refatorar as implementações existentes, não duplicá-las.
3. Manter overloads, nomes, defaults, CompositionLocals e assinaturas existentes até existir prova de ABI e plano de migração.
4. Wrappers legados `Pdf*`, `Clear*` e APIs antigas devem ser isolados e documentados; não criar novos componentes de domínio PDF na fundação.
5. Atualizar a baseline de API/JVM somente após inventário real e comparação de compatibilidade; a documentação atual ainda aponta para a baseline .14 enquanto a biblioteca está em .51.
6. Consumidores só migram por solicitação formal, um produto por vez, com pin Maven imutável compatível. Não atualizar pins nem disparar builds cruzados automaticamente.
7. `NousTheme(profile, ...)` é o novo entrypoint; overloads antigos permanecem. `NousThemeConfig` não ganha novos parâmetros de construtor/copy. Os `CompositionLocal` legados são adaptadores de compatibilidade e overrides explicitamente aninhados continuam válidos.
8. O perfil não escreve `GlassSettings`, `MotionSettings` ou preferências de acento. O host persiste e injeta escolhas do usuário. O carregamento/migração preexistente dessas preferências não é confundido com escrita de perfil.
9. Famílias novas consomem `LocalNousResolvedTokens`, `LocalNousPrimitiveTokens`, `LocalNousComponentTokens`, `LocalNousContentDensity` e `LocalNousSurfaceMaterialPolicy`; não adicionam hex/fonte/raio local nem editam arquivos centrais sem claim/coordenação.

## 8. Skill gate obrigatório para cada alteração visual

As duas coleções de skills não são moodboards nem autoridade para substituir as decisões aprovadas. São checklists obrigatórios de pesquisa, implementação e revisão. Aplicar os princípios relevantes em toda alteração visual; registrar a revisão no issue/PR/checkpoint.

### 8.1 Fontes auditadas nesta rodada

- UI UX Pro Max: `nextlevelbuilder/ui-ux-pro-max-skill`, SHA `b8120d26abb98dd435d8fdc47f780e44475b357b`.
- Emil Kowalski Skills: `emilkowalski/skills`, SHA `ea0f5d899893ac08b4ca2e6d7742366844f86882`.

### 8.2 UI UX Pro Max — aplicação

- Antes de uma alteração, pesquisar o componente/padrão com consultas de 2–5 palavras usando `--stack jetpack-compose` e o domínio relevante (`ux`, `style`, `typography`, `icons`, `color`).
- Ao reconciliar Git, consultar o SHA de `refs/heads/main` explicitamente. Este repositório possui também uma tag `refs/tags/main` apontando para `dfc85ea9`; `git fetch origin main` pode resolver a tag e levar a um snapshot antigo. Preferir `git ls-remote origin refs/heads/main` e `git fetch --no-tags origin refs/heads/main:refs/remotes/origin/main`; comparar com a API do GitHub antes de editar/push. Nunca resetar ou force-push para resolver a ambiguidade.
- Usar `design-system` para tokens em camadas, estados, variantes e contratos; `brand` para consistência de identidade; `ui-ux-pro-max` para heurísticas e anti-patterns.
- Validar se o resultado realmente corresponde ao problema. Se for genérico ou incompatível, registrar e rejeitar; não persistir automaticamente.
- A pesquisa `mobile productivity system` gerou uma proposta Flat Design/teal/Roboto. Ela foi rejeitada por conflitar com a direção aprovada do NOUS.
- A pesquisa `spatial glass` encontrou Spatial UI/VisionOS e Liquid Glass. Foram aproveitados apenas princípios de profundidade, separação conteúdo/chrome e uso contextual de materiais; valores CSS, blur, opacidade e recomendações específicas de SwiftUI não são parâmetros para o motor Compose do NOUS.
- A pesquisa `editorial typography` trouxe pilhas serif/sans/mono diversas. Não copiar combinações indiscriminadamente; manter os papéis tipográficos aprovados por produto e a escala comum.
- A pesquisa `editorial productivity mobile` em cores sugeriu paletas teal/orange genéricas; rejeitada por não corresponder às identidades aprovadas. `button variants` e `adaptive layout` retornaram heurísticas web genéricas; aproveitar somente princípios de estados/overflow e traduzir breakpoints para WindowSizeClass Android.
- `material hierarchy` trouxe Material 3 Expressive, Liquid Glass e layering. Não adotar Material 3 Expressive como identidade visual; usar somente consistência de material/elevação e separação conteúdo/chrome. O NOUS mantém direção autoral sobre Artefact Foundation.
- `icon system`, `lucide` e `icons` não encontraram resultados na base de ícones do Pro Max após retry; não inferir pacote recomendado.
- `ui-styling` é centrada em React/Tailwind/shadcn: aplicar apenas princípios transferíveis de acessibilidade, responsividade e tokens. Não introduzir Tailwind, shadcn ou código web no Android.
- `design` foi revisada; sua geração de assets/ícones não é acionada nesta rodada, pois não foi solicitada uma nova imagem ou marca e as evidências de componentes precisam vir do Compose real.
- `slides` e `banner-design` são fluxos de apresentação/campanha; não se aplicam a componentes Android.

### 8.3 Emil Kowalski — aplicação

- **emil-design-eng:** revisar hierarquia, tipografia, espaçamento, composição, estados, foco, contraste, origem e qualidade de interação em cada alteração visual.
- **review-animations:** auditar movimento real, não inferir fluidez por screenshot; revisar duração, easing, origem, interrupção, reversão, estabilidade e reduced motion.
- **improve-animations:** usar em uma rodada explicitamente dedicada a redesenhar uma animação; manter auditoria e implementação separadas. A direção Precise já está aprovada como candidata pelo contrato artístico, mas ainda depende de A/B e evidência temporal antes de promover defaults.
- **animate:** seus exemplos são CSS/web; aproveitar apenas o processo de decisão (propósito, frequência, propriedades, easing, duração, interrupção e acessibilidade), traduzindo-o para Compose.
- **animation-performance:** medir antes de otimizar; mapear princípios de compositing para APIs Compose (`graphicsLayer`, draw/cache e ferramentas Android), não copiar CSS.
- **choreograph / find-animation-opportunities / remove-animations:** animar somente quando a frequência e o propósito justificarem; uma entrada coordenada por conjunto; não animar tudo.
- **gestures / interrupt-ui:** manter gesto 1:1, cancelar/retomar corretamente, preservar velocidade e não sequestrar gestos do sistema.
- **fix-layout-shift:** aplicar o princípio de reservar espaço e preservar geometria; traduzir para layout Compose.
- **break-ui:** usar fixtures plausíveis com texto longo/curto, campos ausentes, zero/um/muitos itens, contagens extremas, mídia ausente, traduções, RTL e fonte ampliada.
- **prototype:** quando houver mais de uma direção visual legítima, construir variantes divergentes em superfície isolada; nunca experimentar diretamente em produção. Só integrar a variante escolhida.
- **learn-taste:** registrar apenas correções/decisões explícitas do usuário. Não inventar justificativas; qualquer nova preferência inferida é proposta e aguarda confirmação. A regra de componentes padronizados registrada acima foi expressamente solicitada pelo usuário nesta conversa.
- **ui-research:** usar quando surgir uma pergunta nova de padrão/interação que exija referências reais; medir/documentar fontes e recomendar uma direção, não criar moodboard genérico. Não foi necessário para este inventário de código.
- **pick-ui-library:** usar somente se houver uma decisão real de dependência. Esta rodada não adiciona biblioteca; manter Compose/Artefact/Backdrop existentes.
- **animation-vocabulary:** usar quando for necessário nomear/classificar um efeito novo; não é pré-requisito para refatoração comum.
- **apple-design:** aproveitar princípios de materiais, acessibilidade, continuidade e interação; não copiar APIs SwiftUI nem parâmetros Apple diretamente.
- **mobile-native:** específico para web/PWA e CSS de navegador; não aplicável diretamente ao app Compose. Reaproveitar apenas a preocupação geral com safe areas, gestos e hardware quando houver equivalência Android.
- **animate-expo:** específico de React Native/Expo; não aplicável à implementação Compose.
- **write-swift:** específico de Swift/SwiftUI; não aplicável à implementação Compose.
- **ask-emil / ask-sonner:** fluxos externos/específicos que não são necessários nesta rodada.

### 8.4 Procedimento antes de cada PR/commit visual

1. Ler `AGENTS.md`, `ART-DIRECTION.md`, este documento e a seção pertinente de `COMPONENT-INVENTORY.md`.
2. Atualizar/identificar os SHAs das duas coleções de skills e registrar os SHAs utilizados.
3. Rodar buscas UUPM focadas (2–5 palavras) no stack Compose; validar pertinência e registrar sugestões rejeitadas.
4. Ler as skills Emil acionadas pelo tipo de mudança. Aplicar `learn-taste` somente para gosto do usuário; usar `prototype` se houver divergência real; usar `break-ui` para dados/estados; usar skills de motion para qualquer alteração temporal/gestual.
5. Traduzir os princípios para Jetpack Compose e Android. Não colar CSS, GSAP, React, SwiftUI ou Expo no projeto.
6. Atualizar o specimen do componente no catálogo; produzir capturas Compose/Android reais, claro/escuro, variantes e estados relevantes. Imagem gerada por IA não substitui evidência de implementação.
7. Executar testes unitários/semânticos, captura visual via GitHub Actions e inspeção das imagens/vídeos do SHA exato.
8. Registrar o que foi medido, o que foi apenas observado e o que continua pendente. Emulador/software GPU não comprova desempenho físico.

Se as fontes das skills estiverem indisponíveis, não fazer alteração visual até recuperar a versão e os princípios necessários.

## 9. Definition of Done — padrão profissional 10/10

Um componente só pode ser marcado como concluído quando todos os dez gates forem comprovados. Não usar média para esconder uma falha crítica.

1. **Identidade:** parece parte do NOUS e mantém a personalidade do perfil sem duplicar o componente.
2. **Anatomia:** geometria, alinhamento, espaçamento e hierarquia consistentes com a família.
3. **Tipografia/cor:** papéis corretos, contraste medido e legibilidade em conteúdo real.
4. **Variantes/estados:** todas as variantes justificadas e todos os estados aplicáveis cobertos.
5. **Interação:** feedback, foco, gesto, teclado, cancelamento, reversão e back corretos.
6. **Acessibilidade:** 48dp, TalkBack, semântica, RTL, fonte ampliada, reduced motion/transparency.
7. **Adaptação:** janela compacta/média/expandida, orientação, split-screen e conteúdo extremo.
8. **Movimento:** propósito, duração, easing, origem, interrupção, custo e fallback comprovados.
9. **Materiais/performance:** qualidade visual preservada, composição legível e custo medido nos cenários aplicáveis.
10. **Evidência/compatibilidade:** screenshot real por variante/estado, light/dark, testes verdes, ABI preservada e SHA exato registrado.

Se algum gate não foi executado, o status é `parcial` ou `pendente`, nunca 10/10 ou maturidade integral.

## 10. Próxima sequência autorizada pelo escopo atual

1. Consolidar `NousProductProfile` e tokens semânticos sem mudar consumidores — [DS-P0-06 / #469](https://github.com/felipeolimadev/Hub-by-NOUS/issues/469).
2. Unificar Button/IconButton, Chip, TextField e Selection — [#31](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31).
3. Unificar Card, Surface, ListItem e Settings — [#32](https://github.com/felipeolimadev/Hub-by-NOUS/issues/32).
4. Unificar Navigation/Toolbar/ActionDock e adaptação por janela — [#33](https://github.com/felipeolimadev/Hub-by-NOUS/issues/33) e [DS-P1-11 / #471](https://github.com/felipeolimadev/Hub-by-NOUS/issues/471).
5. Consolidar Overlays, Feedback, Motion e Haptics sem degradar a qualidade óptica aprovada — [#30](https://github.com/felipeolimadev/Hub-by-NOUS/issues/30) e [#45](https://github.com/felipeolimadev/Hub-by-NOUS/issues/45).
6. Corrigir iconografia e papéis tipográficos, após decisão de fonte canônica quando necessário — [DS-P1-10 / #470](https://github.com/felipeolimadev/Hub-by-NOUS/issues/470).
7. Expandir catálogo para cada componente visual, variante e estado; refresh de evidências pelo SHA atual — [#34](https://github.com/felipeolimadev/Hub-by-NOUS/issues/34) e [#37](https://github.com/felipeolimadev/Hub-by-NOUS/issues/37).
8. Validar API/ABI e só então preparar integração deliberada de um consumidor por vez — [#35](https://github.com/felipeolimadev/Hub-by-NOUS/issues/35).

O inventário detalhado, os problemas encontrados e o mapeamento de cada componente para o backlog oficial estão em [`COMPONENT-INVENTORY.md`](COMPONENT-INVENTORY.md). O backlog oficial permanece no [TODO geral NOUS — Project #1, View 12](https://github.com/users/felipeolimadev/projects/1/views/12) e nas Issues `nous-backlog`; este documento não cria um backlog paralelo.

## 11. Revisão final cruzada das skills — 17/12/2026

A revisão final foi feita novamente depois de consolidar o inventário e o backlog. O objetivo não é afirmar que cada skill deve ser executada literalmente em qualquer plataforma; é aplicar todas as regras pertinentes e registrar por que fluxos específicos não se aplicam ao Jetpack Compose.

| Coleção | Skill | Resultado da revisão | Aplicação no NOUS |
|---|---|---|---|
| UI UX Pro Max | `ui-ux-pro-max` | Aplicada | Busca focada, heurísticas, anti-patterns e validação de pertinência. |
| UI UX Pro Max | `design-system` | Aplicada | Tokens primitive/semantic/component, contratos, estados e variantes. |
| UI UX Pro Max | `brand` | Aplicada | Consistência de identidade, paleta semântica e papéis tipográficos sem uniformizar a personalidade dos produtos. |
| UI UX Pro Max | `design` | Revisada; geração não acionada | Nenhum novo asset/ícone foi solicitado; imagens de catálogo devem ser renderizações reais do Compose. |
| UI UX Pro Max | `ui-styling` | Princípios transferíveis | Acessibilidade, tokens e responsividade; não copiar React/Tailwind/shadcn. |
| UI UX Pro Max | `slides`, `banner-design` | Não aplicáveis | São fluxos de apresentação/campanha, não contratos de componentes Android. |
| Emil | `emil-design-eng` | Aplicada | Craft visual, tipografia, alinhamento, densidade, hierarquia e estados. |
| Emil | `review-animations` | Aplicada | Auditoria de motion com duração, easing, origem, interrupção, reversão e evidência temporal. |
| Emil | `animation-performance` | Aplicada como critério | Medir antes de otimizar; traduzir para RenderThread/GPU/Compose sem copiar CSS. |
| Emil | `choreograph` | Aplicada | Coreografia por conjunto, não animação indiscriminada por item. |
| Emil | `find-animation-opportunities` | Aplicada | Avaliar frequência, propósito e benefício antes de adicionar motion. |
| Emil | `remove-animations` | Aplicada | Remover movimento redundante/frequente sem retirar feedback essencial. |
| Emil | `gestures`, `interrupt-ui` | Aplicadas | Gesto 1:1, interrupção, cancelamento, reversão e respeito aos gestos do sistema. |
| Emil | `fix-layout-shift` | Princípios traduzidos | Reservar espaço e preservar geometria em Compose; sem copiar implementação web. |
| Emil | `break-ui` | Aplicada como gate | Dados extremos, texto longo, vazio, mídia ausente, RTL, fonte ampliada e janelas diversas. |
| Emil | `learn-taste` | Aplicada | A única nova regra de gosto registrada nesta rodada é a padronização de componentes explicitamente solicitada por Felipe; não foram inventadas novas preferências estéticas. |
| Emil | `prototype` | Gate futuro | Acionar se houver duas ou mais direções visuais legítimas; não criar variantes de produção sem decisão. |
| Emil | `ui-research` | Não acionada nesta rodada | O trabalho foi inventário de source e contrato existente; acionar ao pesquisar um novo padrão/interação. |
| Emil | `pick-ui-library` | Não acionada | Nenhuma dependência nova está sendo escolhida. |
| Emil | `improve-animations` | Parcial/documental | Findings e A/B foram registrados; nenhuma animação foi implementada/retunada nesta rodada. |
| Emil | `animation-vocabulary` | Não necessária | Nenhum novo efeito precisou de nomenclatura. |
| Emil | `animate` | Princípios apenas | Processo de decisão de motion; CSS/GSAP não são aplicados ao Android. |
| Emil | `apple-design` | Princípios apenas | Materiais, continuidade e acessibilidade; sem copiar SwiftUI ou valores ópticos Apple. |
| Emil | `mobile-native` | Não aplicável diretamente | O skill é orientado a web/PWA; safe areas e gestos são traduzidos para APIs Android quando pertinentes. |
| Emil | `animate-expo`, `write-swift` | Não aplicáveis | React Native/Expo e SwiftUI não são a stack do NOUS Android. |
| Emil | `ask-emil`, `ask-sonner` | Não acionadas | Fluxos externos/específicos desnecessários para este inventário. |

### Resultado das buscas UUPM e decisões de não adoção

- `mobile productivity system` com `--design-system` sugeriu Flat Design/teal/Roboto. Rejeitado por incompatibilidade com a identidade aprovada.
- `spatial glass` encontrou Spatial UI/VisionOS e Liquid Glass. Aproveitados apenas profundidade, material por papel e separação conteúdo/chrome; valores de CSS/SwiftUI não foram importados.
- `Compose accessibility` reforçou content descriptions, semantics, estado e preview nativo; aplicado ao contrato Android.
- `editorial typography` trouxe várias combinações serif/sans/mono. Não copiar stacks indiscriminadamente; manter papéis por produto e escala comum.
- `editorial productivity mobile` sugeriu paletas teal/orange genéricas. Rejeitadas.
- `button variants` e `adaptive layout` retornaram heurísticas web genéricas; usados apenas como alerta para estados, overflow e largura, traduzidos para WindowSizeClass.
- `material hierarchy` trouxe Material 3 Expressive, Liquid Glass e layering. Não adotar Material 3 Expressive como identidade visual do NOUS.
- `icon system`, `lucide` e `icons` retornaram zero resultados mesmo após retry; a escolha do pacote deve vir da auditoria dos assets reais e da revisão de marca.

### Decisões que permanecem deliberadamente abertas

1. Qual pacote será a fonte canônica de ícones: manter Material Rounded com nome correto ou migrar para Lucide. A Issue [#470](https://github.com/felipeolimadev/Hub-by-NOUS/issues/470) exige comparação antes de decidir.
2. Quando promover o perfil `Precise` como default de motion após A/B contra `Bouncy/Legacy`. Nenhum default foi alterado nesta rodada.
3. Mapeamento final de tokens/famílias por perfil e migração de cada consumidor. A Issue [#469](https://github.com/felipeolimadev/Hub-by-NOUS/issues/469) cria a fundação; consumidores não foram alterados.
4. Breakpoints/composição final por janela e componente. A Issue [#471](https://github.com/felipeolimadev/Hub-by-NOUS/issues/471) exige evidência antes de fixar o comportamento.

**Conclusão da revisão:** não foi encontrada razão para substituir a direção artística aprovada por uma receita genérica. A mudança estrutural necessária é padronizar os componentes e deixar os perfis adaptarem tokens/composição, mantendo a identidade de cada produto. A próxima rodada é de implementação incremental, uma família por vez, com os dez gates 10/10.


## 12. Referência visual mestra e conformidade — 17/12/2026

`docs/MASTER-REFERENCE.md` e o asset `docs/assets/nous-master-reference-v2.png` definem a referência visual canônica aprovada por Felipe. Todo agente deve abrir a imagem antes de alterar qualquer elemento visual e comparar previews Android reais depois da alteração. A prancha não é uma tela de produto literal nem uma fonte de dimensões exatas; tokens, APIs, critérios de acessibilidade e regras responsivas continuam sendo a especificação executável.

A Navigation Dock/tabbar é sempre flutuante sobre o conteúdo, nunca anexada à borda inferior. A Action Dock é uma família distinta para ações contextuais. Todos os produtos consomem os mesmos contratos de componente e tokens semânticos; perfis adaptam aparência e composição, não duplicam implementação.

A referência estabelece a linguagem de materiais: Paper (conteúdo), Mineral (estrutura), Glass (dock/overlays/contexto), Clay (controles) e Spatial (profundidade/iluminação). A aplicação deve ser intencional, com conteúdo legível e sem glassmorphism universal.

Se o asset estiver ausente, a validação visual fica bloqueada: não usar imagens temporárias, capturas antigas ou geração nova como substituto. O gate só pode ser liberado após incluir o original e registrar SHA-256.


## 13. Implementação R2.0 — contrato para delegação

A primeira fatia do perfil foi implementada em `NousProductProfile.kt`, `NousDesignTokens.kt`, `NousThemeConfig.kt` e `ui/NousTheme.kt`. O contrato operacional para agentes de família, precedência, ownership de arquivos e sequência de paralelização está em [`COMPONENT-CONTRACTS.md`](COMPONENT-CONTRACTS.md).

**Estado desta rodada:** implementação candidata. A presença das APIs e dos testes não equivale a validação; a delegação permanece bloqueada até compilação, testes JVM, ABI, specimen e capturas dos cinco perfis no SHA exato.
