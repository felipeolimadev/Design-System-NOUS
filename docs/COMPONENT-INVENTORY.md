# NOUS — Inventário e auditoria dos componentes

**Baseline:** `Design-System-NOUS/main` — `8a99ae64144d3dbbc9bed55f56d1f41c2377aaa1` (`0.1.0-artefact.51`).
**Data da inspeção:** 2026-12-17.
**Natureza:** inventário de código, contratos, aparência, comportamento, acessibilidade e cobertura do catálogo. Não é certificação de performance física.

Este arquivo é a referência de trabalho para qualquer agente que altere um componente. A arquitetura normativa está em [`ADAPTIVE-DESIGN-SYSTEM.md`](ADAPTIVE-DESIGN-SYSTEM.md). O backlog executável permanece nas Issues `nous-backlog` do Hub e no [TODO NOUS — Project #1, View 12](https://github.com/users/felipeolimadev/projects/1/views/12).

## 1. Escopo e evidências

No SHA auditado:

- `:designsystem` contém **69 arquivos Kotlin** e aproximadamente **13,4 mil linhas** na árvore `src/main/java`.
- `:designsystem/src/test` contém **25 arquivos de teste**. Há cobertura de tokens, materiais, performance, morph, beam/wave, feedback, slider e toggle; isso não equivale a cobertura visual de cada API.
- O catálogo possui **5 famílias**, **17 specimens de componentes** e **15 laboratórios** (32 entradas no total).
- Os 17 specimens agrupam várias APIs em uma mesma tela. Não representam 17 componentes individuais.
- `catalogRefinementEvidence` aponta para os runs `49916155044` (SHA `b8157168`) e `49956463717` (SHA `39c37864`). Ambos são anteriores ao HEAD auditado `8a99ae64`.
- O run `50052635194` (SHA `f954ac18`) valida o Morph Lifecycle Lab, não o catálogo completo. O run `50053811282` (SHA `8a99ae64`) é validação da fundação, não substitui uma captura visual completa.
- A captura atual do catálogo não cobre cada API, cada variante ou cada estado. A maturidade não pode ser inferida apenas pelo selo `refined` dos 17 specimens.
- `docs/API-INVENTORY.md` ainda aponta para a baseline JVM `0.1.0-artefact.14`; a biblioteca está em `.51`. O inventário e a baseline de ABI precisam ser reconciliados.

**Leitura correta da evidência:** os runs antigos comprovam que determinados specimens foram renderizados e revisados naquela revisão. Não comprovam que o código atual mantém o mesmo resultado, que todas as APIs estão cobertas, que o movimento é fluido em hardware físico ou que a biblioteca está 100% madura.

## 2. Inventário por família — visão executiva

| Família | APIs/peças existentes | Problema principal | Mudança obrigatória | Backlog |
|---|---|---|---|---|
| Tema e tokens | `NousTheme`, `ClearTheme`, `PdfcraftTheme`, `NousThemeConfig`, providers e `foundation/*` | Configuração distribuída por vários CompositionLocals e tema derivado de Clear/PDF | Um `NousProductProfile` imutável, tokens em três camadas e adaptadores compatíveis | [#469 — DS-P0-06](https://github.com/felipeolimadev/Hub-by-NOUS/issues/469) + [#35](https://github.com/felipeolimadev/Hub-by-NOUS/issues/35) |
| Botões/ações | `GlassPill`, `GlassTextAction`, `GlassCircle`, `HeaderGlassButton`, `GlassBackButton`, `BarGlyphButton`, `RoundTool`, `SheetCircleButton`, `StepButton`, `UndoMenuButton` | Anatomias, tamanhos e estados duplicados | Um núcleo Button/IconButton, variantes semânticas e wrappers compatíveis | [#31](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31) |
| Chips | `GlassChip`, `PhotoChip`, `Chip`, `CheckPill`, `SubDot`, `ColorDot` | Alturas e semânticas divergentes | Um Chip compartilhado; variantes Assist/Filter/Input/Suggestion | [#31](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31) |
| Campos | `GlassTextField`, `SearchBar`, `SubTextField`, `PdfField`, `WordFitText`, `WordWrapLabel` | Campo básico sem contrato completo de label/erro/ajuda e wrappers próprios | Um TextField com capacidades e estados completos | [#31](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31) |
| Seleção/instrumentos | `GlassToggle`, `GlassSlider`, `GlassRadio`, `GlassTick`, `FeltSlider`, `StraightenDial`, `GlassTabs`, helpers de trilha/semântica | Duplicação de slider, tabs com dois papéis, áreas de toque inconsistentes | Contratos de seleção compartilhados; dial fica como instrumento composto | [#31](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31), [#30](https://github.com/felipeolimadev/Hub-by-NOUS/issues/30) |
| Cards/superfícies | `GlassCard`, `GlassPanel`, `GlassListPanel`, `WashPanel`, `CollectionCard`, `StackCard`, `ListCard`, `NoteCard`, `VoiceCard`, `Paper`, `Waveform` | Base visual não é uniforme; conteúdo especializado altera tipografia/altura de modo ad hoc | Card base e slots; compostos de domínio sobre a mesma anatomia | [#32](https://github.com/felipeolimadev/Hub-by-NOUS/issues/32) |
| Rows/settings | `GlassRow`, `SheetRow`, `SettingRow`, `ToggleRow`, `SettingsSection`, `SettingsChoice`, `SettingsPanel`, `AppearancePicker`, `ThemePicker`, `WallpaperPicker`, `ScreenHeader` | Material 3 e vidro misturados; interações aninhadas | ListItem/SettingsRow compartilhado com um dono de clique | [#31](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31), [#35](https://github.com/felipeolimadev/Hub-by-NOUS/issues/35) |
| Navegação/barras | `GlassTopBar`, `GlassBars`, `QuickToolbar`, `DockItem`, `LabeledDockItem`, `SubToolbar`, `ToolTab`, `CreateDock`, `GlassTabs` | Item de navegação/toolbar duplicado; layout adaptativo heurístico | NavigationItem/ToolbarItem compartilhados e containers adaptativos | [#33](https://github.com/felipeolimadev/Hub-by-NOUS/issues/33), nova Issue DS-P1-11 |
| Overlays | `GlassDialog`, `GlassSheet`, `GlassMenu`, `GlassOverlay`, `GlassOverlayLayer`, `GlassStage`, `GlassHost`, `Scrim`, `GlassToast` e helpers | Host implícito, política de foco/insets e responsividade precisam de contrato único | Overlay host explícito e componentes por semântica | [#30](https://github.com/felipeolimadev/Hub-by-NOUS/issues/30), [#35](https://github.com/felipeolimadev/Hub-by-NOUS/issues/35) |
| Feedback/motion | `GlassLoader`, `NousTransientFeedback`, `NousActivityBeam`, `NousDistortionWave`, `NousReferenceWave`, `MorphButton`, `JellyPress`, haptics | Vários caminhos de animação e semântica; política de movimento desigual | Motion/feedback tokens compartilhados, lifecycle e fallback verificáveis | [#30](https://github.com/felipeolimadev/Hub-by-NOUS/issues/30), [#45](https://github.com/felipeolimadev/Hub-by-NOUS/issues/45) |
| Materiais/óptica | `GlassStyle`, `NousMaterial`, `OverlayMaterial`, `GlassStage`, `GlassLayer`, `AdaptiveInk`, `GlassPerformanceHost`, `GlassSettings` | Tokens, preferências e host de performance não estão unificados no perfil | Política de materiais por papel sem degradar parâmetros aprovados | [#41](https://github.com/felipeolimadev/Hub-by-NOUS/issues/41), [#42](https://github.com/felipeolimadev/Hub-by-NOUS/issues/42), [#43](https://github.com/felipeolimadev/Hub-by-NOUS/issues/43) |
| Ícones/tipografia | `AppIcons.kt`, `Icons.kt`, `ClearType`, `OrbitType` e temas dos consumidores | Nome Lucide não corresponde ao mapeamento principal; famílias e escalas não estão centralizadas | Um pacote de ícones e papéis tipográficos comuns | [#470 — DS-P1-10](https://github.com/felipeolimadev/Hub-by-NOUS/issues/470) |
| Adaptabilidade | `Adaptive.kt`, lógica de barras/docks/sheets | Depende de `LocalConfiguration` e limiares fixos | WindowSizeClass, split-screen, foldables e side sheet | [#471 — DS-P1-11](https://github.com/felipeolimadev/Hub-by-NOUS/issues/471) |
| Mascote/ilustração | `Mascot`, `MascotFace`, `MascotShapes`, `Paper`, `Papers` | Animação contínua e peças ilustrativas misturadas ao núcleo | Manter como módulo opcional; reduzir acoplamento e respeitar visibilidade/reduced motion | [#32](https://github.com/felipeolimadev/Hub-by-NOUS/issues/32), [#30](https://github.com/felipeolimadev/Hub-by-NOUS/issues/30) |
| Compatibilidade PDF | `PdfcraftTheme`, `PdfSheet`, `PdfDialog`, `PdfField`, `PdfSwitch` e helpers | Domínio PDF exposto no pacote genérico | Isolar/depreciar sem quebrar ABI; não criar novos `Pdf*` | [#35](https://github.com/felipeolimadev/Hub-by-NOUS/issues/35) |
| Catálogo/evidência | 17 specimens + 15 labs | Agrupamento não cobre toda API; evidência não está vinculada a SHA atual por componente | Um specimen por componente visual, variantes/estados e evidência do SHA exato | [#34](https://github.com/felipeolimadev/Hub-by-NOUS/issues/34), [#37](https://github.com/felipeolimadev/Hub-by-NOUS/issues/37) |

## 3. Inventário detalhado e mudanças por componente

## 3.1 Tema, perfil e tokens

**Arquivos principais:**

- `designsystem/src/main/java/com/nous/designsystem/ui/NousTheme.kt`
- `designsystem/src/main/java/com/nous/designsystem/ui/Theme.kt`
- `designsystem/src/main/java/com/nous/designsystem/ui/theme/ClearTheme.kt`
- `designsystem/src/main/java/com/nous/designsystem/ui/foundation/NousThemeConfig.kt`
- `designsystem/src/main/java/com/nous/designsystem/ui/foundation/NousTextRoles.kt`
- demais arquivos de `ui/foundation/*`

**Estado encontrado:** `NousTheme` combina `ClearTheme`, `PdfcraftTheme`, `MaterialTheme`, `GlassSettings`, `MotionSettings` e providers de tinta/seleção. `NousThemeConfig` concentra somente um conjunto reduzido de cores, tipografia e formas; espaçamento, feedback, seleção, slider, barras, cards, material e tipografia editorial estão em providers separados. O `FolioArtefactTheme` também sincroniza `GlassSettings`/`MotionSettings` em `LaunchedEffect`; isso precisa ser separado de defaults do perfil para não sobrescrever preferências persistidas do usuário.

**Mudanças obrigatórias:**

1. Introduzir um perfil imutável por produto com paletas light/dark e papéis semânticos.
2. Centralizar o fornecimento de tokens em uma única entrada de tema, mantendo adaptadores para os `CompositionLocal` antigos.
3. Separar default de perfil de preferência persistida. Remover qualquer caminho em que um perfil regrave `GlassSettings`/`MotionSettings` a cada entrada/composição.
4. Definir precedência de overrides e documentar cada papel.
5. Manter os tokens de conteúdo específico no consumidor.
6. Não alterar valores ópticos ou de movimento aprovados durante a criação do perfil.
7. Não forçar Dynamic Color/Material You como identidade padrão; se um perfil oferecer cor dinâmica, precisa ser escolha explícita e compatível com a direção NOUS.
8. Atualizar testes de precedência, light/dark, preferências, overrides, fallback e compatibilidade.

**Aceitação:** um mesmo specimen deve renderizar em cinco perfis sem mudar API, sem duplicar componente e sem alterar hit target, semântica ou geometria.

## 3.2 Button e IconButton

**Arquivos:** `ui/glass/Buttons.kt`, `ui/viewer/ToolbarPrimitives.kt`, `ui/editor/EditorPrimitives.kt`, `ui/Components.kt`.

**APIs atuais:** `GlassPill`, `GlassTextAction`, `GlassCircle`, `HeaderGlassButton`, `GlassBackButton`, `BarGlyphButton`, `UndoMenuButton`, `StepButton`, `RoundTool`, `SheetCircleButton` e helpers de botão internos.

**Problemas encontrados:**

- Existem múltiplas superfícies e caminhos de interação para ações equivalentes.
- Alturas/áreas de interação variam: `GlassPill` usa 48dp; `GlassTextAction` cerca de 42dp; `GlassCircle`/`HeaderGlassButton`/alguns botões de barra usam 40dp; `RoundTool` usa 42dp; `SheetCircleButton` usa 36dp; diálogos possuem ações em torno de 46dp.
- Nem todos expõem o mesmo contrato de `enabled`, `loading`, `selected`, foco, papel semântico, ícone e conteúdo.
- Estados disabled são desenhados por caminhos diferentes; wrappers de consumidor podem desenhar disabled manualmente em vez de usar o mesmo componente.

**Mudanças obrigatórias:**

1. Criar um único núcleo de interação/superfície para Button e IconButton.
2. Mapear os atuais wrappers para variantes semânticas: Filled/Primary, Tonal/Secondary, Outlined, Text e IconOnly. Não adicionar variante por produto.
3. Unificar estados idle, pressed, focused, hovered quando aplicável, disabled, loading e destructive.
4. Manter hit target mínimo 48×48dp. A arte interna pode ter 20–24dp e o círculo/pill visual pode ser menor, desde que a área clicável não seja.
5. `loading` preserva dimensões e impede duplo acionamento; `enabled=false` não pode parecer ação disponível.
6. Conteúdo de botão não pode ser reduzido arbitrariamente a uma linha sem overflow/semântica; definir wrap/ellipsis conforme variante.
7. Unificar haptics e press feedback; não duplicar `Modifier.clickable`/`pressable` em wrappers.
8. Manter as assinaturas antigas como wrappers até prova de compatibilidade.

**Specimens obrigatórios:** cada variante, pressed, focused, disabled, loading, ícone isolado, texto longo, tema claro/escuro e perfil de produto.

## 3.3 Chip e indicadores compactos

**Arquivos:** `ui/glass/Buttons.kt`, `ui/home/CardPrimitives.kt`, `ui/editor/EditorPrimitives.kt`, `ui/viewer/ToolbarPrimitives.kt`.

**APIs atuais:** `GlassChip`, `PhotoChip`, `Chip`, `CheckPill`, `SubDot`, `ColorDot` e `ToolTab` quando usado como ação compacta.

**Problemas encontrados:** alturas visuais de aproximadamente 34dp (`PhotoChip`), 38dp e 40dp (`GlassChip`/`Chip`) e 48dp em alguns caminhos. Alguns são seleção, outros ação, outros apenas indicador visual; não existe uma distinção de semântica consistente.

**Mudanças obrigatórias:**

1. Um `Chip` canônico com variantes Assist, Filter, Input e Suggestion, somente se cada papel for usado.
2. Separar `ColorDot`/`SubDot` decorativos dos elementos acionáveis; não atribuir semântica de botão a um ponto de cor não interativo.
3. Seleção usa `selected` e `selectableGroup`; ação usa `Role.Button`.
4. Hit target de 48dp; conteúdo visual pode ser compacto.
5. Não usar cor do perfil para diferenciar cada chip sem semântica.
6. `PhotoChip` deve ser um wrapper de conteúdo/thumbnail sobre a mesma anatomia, não um componente com press behavior próprio.

## 3.4 TextField e busca

**Arquivos:** `ui/glass/Controls.kt`, `ui/viewer/ToolbarPrimitives.kt`, `ui/Components.kt`.

**APIs atuais:** `GlassTextField`, `SearchBar`, `SubTextField`, `PdfField`.

**Estado encontrado:** `GlassTextField` oferece valor, callback, hint, enabled, textStyle, keyboardActions e altura mínima opcional. Não há um contrato comum visível para label persistente, supporting text, erro, leading/trailing, clear, readOnly, transformação visual, multiline, contagem e opções de teclado. `SearchBar` e `SubTextField` compõem comportamentos por conta própria.

**Mudanças obrigatórias:**

1. Um núcleo TextField com `value`/`onValueChange`, `label`, `placeholder`, `supportingText`, `error`, `leading`, `trailing`, `clear`, `readOnly`, `enabled`, `singleLine`/`maxLines`, `keyboardOptions`, `keyboardActions` e `visualTransformation` quando aplicável.
2. Search é uma variante semântica com ação de limpar e IME coerente; não um campo duplicado.
3. Erro, foco, disabled e read-only têm cor, contorno, semântica e contraste definidos.
4. Não atrasar foco/teclado sem evidência de que a transição evita um problema real; medir latência percebida.
5. Campo preserva largura/altura ao mudar entre placeholder, texto, erro e loading; evitar layout shift.
6. `PdfField` permanece wrapper legado.

**Aceitação:** TalkBack anuncia label, valor, erro e estado; teclado físico/IME funcionam; texto longo e escala 2.0 não cortam conteúdo.

## 3.5 Selection e instrumentos

**Arquivos:** `ui/glass/Controls.kt`, `GlassToggleTrack.kt`, `GlassSliderTrack.kt`, `GlassRadioVisual.kt`, `GlassTickVisual.kt`, `SliderAccessibility.kt`, `ToggleDragResolution.kt`, `ToggleKeyboardActivation.kt`, `ui/editor/EditorPrimitives.kt`, `ui/glass/Tabs.kt`.

**APIs atuais:** `GlassToggle`, `GlassSlider`, `GlassRadio`, `GlassTick`, `FeltSlider`, `StraightenDial`, `GlassTabs`.

**Problemas encontrados:**

- `GlassRadio` desenha controle visual de cerca de 36dp; `GlassToggle` possui trilha visual de cerca de 64×28dp; os wrappers nem sempre garantem 48dp de área de interação.
- `GlassSlider` possui helpers próprios de semântica, enquanto `FeltSlider` utiliza outro caminho baseado em Material 3.
- `StraightenDial` é um instrumento especializado com gesto customizado; precisa de contrato explícito de valor ajustável e alternativa sem gesto.
- `GlassTabs` mistura papel de navegação e controle segmentado, embora os dois tenham semânticas e expectativas diferentes.

**Mudanças obrigatórias:**

1. `Switch`, `Checkbox`, `Radio`, `Slider`, `RangeSlider` e `SegmentedControl` têm contratos e tokens compartilhados; cada um mantém a semântica nativa correspondente.
2. `FeltSlider` passa a ser uma configuração/adapter do slider canônico, não outra implementação de estado.
3. `StraightenDial` pode permanecer como instrumento composto, mas deve expor `setProgress`/valor, range, descrição, passos, teclado e controles alternativos.
4. Separar `SegmentedControl` de `NavigationBar`; ambos podem compartilhar indicador, animação e tokens, mas não o papel semântico.
5. Arraste precisa ser 1:1, cancelável e reversível; a soltura preserva velocidade quando apropriado.
6. Foco de teclado, acionamento por teclado, TalkBack, RTL, `enabled`, `selected`, valor e range devem ser testados.
7. Helpers visuais internos não devem virar APIs públicas independentes sem motivo.

## 3.6 Cards, surfaces e conteúdo

**Arquivos:** `ui/glass/Surfaces.kt`, `ui/home/CardPrimitives.kt`.

**APIs atuais:** `GlassCard`, `GlassPanel`, `GlassListPanel`, `WashPanel`, `CollectionCard`, `StackCard`, `ListCard`, `NoteCard`, `VoiceCard`, `PhotoChip`, `CheckPill`, `Waveform`, `LiveWave`, `Paper`, `Papers`, `EmptyHero`.

**Problemas encontrados:**

- Há mais de uma superfície/card com tokens, paddings, raio e material parcialmente independentes.
- `CardShape` usa 30dp em uma família; outras composições podem receber shapes próprios.
- `CollectionCard`, `StackCard`, `ListCard`, `NoteCard` e `VoiceCard` possuem hierarquias, alturas e estilos tipográficos diferentes sem um contrato-base claro.
- `NoteCard` condiciona conteúdo à extensão do título; conteúdo não deve desaparecer por um limiar de caracteres.
- `VoiceCard` alterna alturas fixas (por exemplo, 92/116dp) em vez de adaptar composição ao espaço real.
- `Waveform`/`LiveWave` são desenhos de dados; precisam expor estado e progresso acessíveis.
- `riseIn` aplica entrada de aproximadamente 520ms com stagger de 35ms por índice; para listas longas, a animação total cresce e pode repetir em recomposição/scroll.

**Mudanças obrigatórias:**

1. Um `Card` base com slots `leading/media`, `content`, `metadata`, `actions` e semântica opcional.
2. Variantes de superfície: Filled, Elevated, Outlined e Media; o perfil escolhe tokens, não outro código.
3. Cards de domínio continuam compostos sobre a base. Não criar `HubCard`, `FolioCard` ou `LensCard` como cópias.
4. Unificar padding, alinhamento, título, corpo, metadata e ações; usar papéis tipográficos comuns.
5. Corrigir a regra de `NoteCard`: título longo nunca deve remover corpo/ações; adaptar altura e truncamento com acesso ao conteúdo completo.
6. `VoiceCard` adapta waveform, duração e controles sem altura rígida que corte conteúdo.
7. `Waveform`/`LiveWave` anunciam playback state, posição/duração e ação acessível; não depender apenas da forma visual.
8. `Paper`/`Papers` ficam identificados como ilustração decorativa, não como superfície/card genérico.
9. Entrada de lista é uma coreografia do conjunto, não animação individual em cada scroll; aplicar `choreograph` e `find-animation-opportunities`.
10. Não adicionar blur/refração em toda superfície por padrão. Atribuir material por papel e preservar a qualidade interna do motor quando material óptico for usado.

## 3.7 Rows, settings e empty states

**Arquivos:** `ui/glass/Overlays.kt`, `ui/desk/ScreenPrimitives.kt`, `ui/desk/SettingsPrimitives.kt`, `ui/Components.kt`.

**APIs atuais:** `GlassRow`, `SheetRow`, `SettingRow`, `ToggleRow`, `SettingsSection`, `SettingsChoice`, `SettingsPanel`, `AppearancePicker`, `ThemePicker`, `WallpaperPicker`, `ScreenHeader`, `EmptyHero`.

**Problemas encontrados:**

- Há `RadioButton` Material 3 misturado com `GlassTabs` e `GlassToggle` em uma mesma área de configuração.
- Algumas linhas possuem clique no container e outro clique no controle trailing, criando risco de semântica/acionamento duplicado.
- `GlassRow` tem `minHeight` configurável, mas o default não garante claramente 48dp em todos os conteúdos.
- `ScreenHeader` e `EmptyHero` possuem composição própria, sem slots/estados completos de um contrato genérico.

**Mudanças obrigatórias:**

1. `ListItem`/`SettingsRow` com `leading`, `content`, `supporting`, `trailing` e ação única.
2. Para toggle/checkbox/radio, o row inteiro pode ser a área de toque, mas existe apenas um dono de estado e uma semântica composta; não aninhar dois controles independentes.
3. Altura mínima de interação 48dp, com padding que se adapta ao texto ampliado.
4. `SettingsSection` e `SettingsPanel` usam a mesma família Card/Surface; não criar outro material.
5. `AppearancePicker`, `ThemePicker` e `WallpaperPicker` compartilham o componente de escolha e expõem `selected`/`selectableGroup`.
6. `ScreenHeader` passa a ser slot-based, com título/subtítulo/eyebrow, navegação e ações sem sobreposição.
7. `EmptyHero` usa um contrato `EmptyState` com ilustração opcional, título, explicação e ações; não obriga a ilustração `Paper`.

## 3.8 Navigation, bars e ActionDock

**Arquivos:** `ui/viewer/ToolbarPrimitives.kt`, `ui/home/CreateDock.kt`, `ui/glass/Tabs.kt`, `Adaptive.kt`.

**APIs atuais:** `GlassTopBar`, `SearchBar`, `GlassBars`, `QuickToolbar`, `UndoMenuButton`, `DockItem`, `LabeledDockItem`, `SubToolbar`, `SubTool`, `SubTextField`, `SubDot`, `SubProperty`, `SubDivider`, `ColorDot`, `StepButton`, `CreateDock`, `GlassTabs`.

**Problemas encontrados:**

- `DockItem`, `LabeledDockItem`, `ToolTab`, `SubTool`, `RoundTool` e botões de barra repetem conceitos de item/ação.
- `GlassTabs` é reutilizado para navegação e seleção segmentada.
- `QuickToolbar` mantém estado visual `lit` por aproximadamente 420ms e o fluxo de busca pode adiar a solicitação de foco/IME em aproximadamente 180ms; revisar latência e frequência com vídeo/medição, sem encurtar ou remover motion sem A/B.
- `shouldStackBar`/`dockSlots` usam limiares de largura fixos e heurísticas; precisam responder à classe real de janela e ao conteúdo.
- `GlassTopBar` tem limite de espaço do título e ações; deve truncar de forma previsível sem empurrar ícones para fora.
- Há botões de barra com 40dp de área de toque.
- `CreateDock` tem ação expansível e cascata própria (botão principal de aproximadamente 58dp e ações da fan em torno de 54dp); deve usar a mesma Button/Action/NavigationItem base, mantendo hit target de 48dp.

**Mudanças obrigatórias:**

1. `NavigationItem` e `ToolbarItem` compartilhados; top bar, bottom bar, rail e toolbar são containers com semântica distinta.
2. `SegmentedControl` não é usado como `NavigationBar`.
3. Um único indicador selecionado e tokens de foco/pressed/selected.
4. Top bar adapta título, busca, ações e back com orçamento de largura calculado; nenhum ícone fica cortado.
5. Dock e toolbar usam alvos de 48dp e não reduzem área interativa para caber.
6. `CreateDock` vira um `ActionDock` configurável ou wrapper do mesmo; limitar quantidade/overflow e acessibilidade das ações.
7. Testar compact/medium/expanded, landscape, split-screen, RTL, fonte 2.0 e muitas ações.
8. Preservar transições espaciais aprovadas; não substituir por navegação Material genérica.

## 3.9 Overlays e superfícies contextuais

**Arquivos:** `ui/glass/Overlays.kt`, `Backdrops.kt`, `LiquidMorph.kt`, `MorphButton.kt`, `ui/Components.kt`.

**APIs atuais:** `GlassDialog`, `GlassSheet`, `GlassMenu`, `GlassMenuLayout`, `MenuCard`, `MenuSectionLabel`, `MenuRowFace`, `MenuRows`, `GlassRow`, `GlassToast`, `Scrim`, `GlassOverlay`, `GlassOverlayLayer`, `GlassStage`, `GlassHost`, além de wrappers PDF.

**Problemas encontrados:**

- `GlassOverlay` sem host retorna sem renderizar; isso pode produzir falha silenciosa. O contrato do host precisa ser explícito e verificável em preview/teste.
- `GlassSheet` é orientada a bottom sheet; em janela expandida precisa haver política de side/center sheet sem duplicar o componente.
- A alça visual do sheet tem aproximadamente 22dp de altura e não é, isoladamente, um alvo acessível; deve haver ação/semântica de dismiss acessível.
- `GlassDialog` tem largura máxima e ações próprias; ações em torno de 46dp precisam de hit area mínima 48dp.
- `GlassMenu`/`Popup` precisam validar posição ancorada, safe insets, foco, back, clique externo e mudança de janela.
- `GlassRow` dentro de menu/overlay compartilha problemas de nested click.

**Mudanças obrigatórias:**

1. Um único host por raiz de cena, declarado explicitamente; preview/testes falham com mensagem clara se overlay exigir host ausente.
2. Dialog, bottom sheet, side sheet, menu e popover permanecem componentes semânticos distintos, mas compartilham scrim, material, foco, insets, dismiss, back e motion tokens.
3. `GlassSheet` adapta posição por WindowSizeClass; não criar `OrbitSheet` ou `FolioSheet`.
4. Drag handle é affordance, não único meio de fechar; fornecer ação acessível.
5. `Dialog`/`Sheet` respeitam teclado, IME, safe area, foco inicial, retorno de foco e `BackHandler`.
6. Menu respeita anchor bounds, janela redimensionada e orientação; nenhum item é cortado sem scroll.
7. O material visual usa `NousMaterial`/`OverlayMaterial` por papel; não duplicar blur e contorno em cada overlay.

## 3.10 Feedback, progress e motion

**Arquivos:** `ui/glass/Loader.kt`, `GlassLoaderIndicator.kt`, `GlassToastContent.kt`, `NousTransientFeedback.kt`, `NousActivityBeam.kt`, `NousDistortionWave.kt`, `NousReferenceWave.kt`, `Motion.kt`, `Haptics.kt`, `Press.kt`, `MorphButton.kt`, `LiquidMorph.kt`.

**Estado encontrado:**

- `GlassLoader` usa `Animatable` para entrada e `GlassLoaderIndicator` com LoadingIndicator expressivo; fornece `contentDescription` opcional, mas não um contrato explícito completo de progresso/estado nem fallback estático demonstrado no próprio componente.
- `GlassToastContent` é somente layout; mensagem, ação e lifetime pertencem ao caller. O wrapper deve fornecer semântica de live region sem roubar foco.
- `NousTransientFeedback` possui estados e lifecycle de operação, timeout de sucesso, morph e integração óptica; deve ser o ponto canônico para feedback de operações, não um conjunto de toasts paralelos.
- `NousActivityBeam` é atividade indeterminada, não indicador percentual.
- `NousDistortionWave` é efeito de confirmação/sucesso e deve ser opt-in no contexto certo.
- `NousReferenceWave` é laboratório/referência de shader, não default de cada ação.
- `MotionStyle.Default` é `Bouncy`; existem perfis `Jelly`/`Legacy` e springs subamortecidos.
- `Modifier.pressable`, `InteractiveHighlight`, `JellyPress` e caminhos de morph possuem responsabilidades parcialmente sobrepostas.

**Mudanças obrigatórias:**

1. Um modelo de estado de feedback com operação identificável, status, mensagem, ação, timeout e política de dismiss.
2. `GlassLoader` expõe semântica `progressBar`/estado quando aplicável, label e alternativa estática para reduced motion; não usar loader global para toda espera quando progress inline/skeleton for melhor.
3. `GlassToast` usa live region apropriada e não toma foco. A duração deve respeitar a importância da mensagem e `AccessibilityManager`.
4. Beam só para atividade indeterminada com duração/contexto relevantes; nunca substitui progresso determinado.
5. Wave só em sucesso explicitamente elegível; nunca em erro, cancelamento ou estado queued.
6. Unificar a origem de press feedback, focus ring e haptics; não disparar dois haptics por um único gesto.
7. Preservar `MotionStyle.Default`, springs e qualidade física aprovados nesta rodada. Antes de qualquer retuning, executar A/B isolado, gravar frames/tempos, testar interrupção/reversão/reduced motion e obter aprovação.
8. Revisar `riseIn` dos cards (520ms + stagger por índice) para coreografia por conjunto, sem repetir em scroll e com total limitado.
9. Mascot idle motion precisa pausar fora da viewport, respeitar reduced motion e ser estático por padrão em listas.

## 3.11 Motor óptico, materiais e performance

**Arquivos:** `ui/glass/Style.kt`, `OverlayMaterial.kt`, `Backdrops.kt`, `AdaptiveGlass.kt`, `AdaptiveInk.kt`, `GlassPerformance.kt`, `NousActivityBeam.kt`, módulo `:backdrop`.

**APIs e sistemas atuais:** `GlassStyle`, `GlassSettings`, `GlassContour`, `GlassPerformanceProfile`, `GlassPerformanceHost`, `GlassDeadlinePerformanceHost`, `ObserveGlassQuality`, `GlassStage`, `GlassLayer`, `GlassHost`, `NousMaterial`, `OverlayMaterial`, `AdaptiveInk`, `rememberGlassLuminance`, `rememberAdaptiveInk`.

**Estado encontrado:** há um motor óptico reutilizado e um conjunto de perfis de performance/qualidade. Preferências de vidro/motion são persistidas em `GlassSettings`/`MotionSettings`; a migração inicial de `GlassSettings` pode selecionar `Crystal` quando ainda não existe preferência; `GlassStage` gerencia camadas e overlays; o módulo `:backdrop` é parte da fundação tecnológica.

**Mudanças obrigatórias:**

1. O `ProductProfile` escolhe papel/material por superfície, mas não reescreve valores internos de `GlassStyle`.
2. Preservar refração, blur, profundidade, iluminação, dispersão, translucidez e comportamento físico aprovados. Não reduzir parâmetros para mascarar custo.
3. Melhorar captura/reuso/invalidação, limites de raster, cache, shaders e scheduling com medição antes/depois.
4. Perfis adaptativos só mudam qualidade após frame-time, thermal pressure, resolução e custo real medidos; documentar o gatilho e o fallback.
5. Um host de performance por raiz de cena quando necessário; evitar múltiplos hosts competindo.
6. `AdaptiveInk` e luminância devem considerar o material composto e atualizar sem recomposições desnecessárias.
7. Reduced transparency é uma preferência/fallback acessível, não um downgrade silencioso do perfil padrão.
8. O motor `:backdrop` permanece dependência compartilhada; não copiar shaders/engine para apps.

## 3.12 Ícones

**Arquivos:** `ui/AppIcons.kt`, `ui/Icons.kt`.

**Estado encontrado:** o objeto público `LucideIcons` mapeia a maior parte dos símbolos para `androidx.compose.material.icons.rounded`; `Icons.kt` contém um helper de desenho Lucide e o comentário cita `LucideIconsTask`, mas a busca no source versionado não localizou `LucideSet` nem o gerador correspondente.

**Mudanças obrigatórias:**

1. Auditar a origem completa dos assets e confirmar o pacote efetivamente compilado.
2. Escolher e documentar um único sistema canônico para todos os produtos; se continuar Material Rounded, nomear corretamente; se migrar para Lucide, comparar cobertura, alinhamento, peso e licenças antes.
3. Não misturar Material Rounded, Lucide e símbolos desenhados à mão sem uma regra de exceção.
4. Padronizar grade, stroke/weight, optical size, baseline e tamanhos 16/20/24/32dp.
5. Ícones de UI herdam cor semântica global; não recebem tint exclusivo por produto.
6. Todo ícone acionável precisa de rótulo semântico; ícone decorativo usa `contentDescription = null`.

A pesquisa UUPM `--domain icons` foi executada com `icon system`, `lucide` e `icons`; todas retornaram zero resultados. Portanto, não há recomendação de pacote baseada nessa base de dados; a decisão deve vir da auditoria do asset real e da revisão de marca.

## 3.13 Tipografia

**Arquivos:** `ui/theme/ClearTheme.kt`, `ui/foundation/NousTextRoles.kt`, `ui/desk/ScreenPrimitives.kt`, temas dos consumidores.

**Estado encontrado:** `ClearType` possui papéis e famílias variadas; Hub usa Manrope/DM Sans e estilos por card; Orbit usa serif/sans; Lens usa Plus Jakarta Sans e JetBrains Mono para telemetria; Folio usa tokens e tema próprio. O Hub possui estilos de 4, 5, 7, 8, 9, 10 e 11sp em conteúdos de cards, incluindo metadados e rótulos.

**Mudanças obrigatórias:**

1. Uma escala tipográfica compartilhada com papéis semânticos claros.
2. Perfil mapeia família por papel, não por componente/card.
3. UI controls e labels usam a mesma hierarquia dentro do perfil.
4. Serif editorial e mono técnico são papéis específicos, não fontes decorativas aleatórias.
5. Texto essencial não fica abaixo de 12sp; corpo de UI usa 14sp como referência mínima e 16sp quando conteúdo exige leitura prolongada.
6. Remover dependência de redução automática de fonte para caber; permitir quebra, layout responsivo ou expansão.
7. Verificar line-height, letter spacing, tabular numbers, font scale 2.0 e traduções longas.

## 3.14 Layout adaptativo

**Arquivo:** `ui/Adaptive.kt`; lógica adicional em `ToolbarPrimitives.kt`, `Overlays.kt` e `CreateDock.kt`.

**Estado encontrado:** helpers `largeScreen`, `largeScreenColumn`, `deskColumns` e `menuMaxHeight` usam `LocalConfiguration`/limiares fixos. Há heurísticas para stacking e quantidade de slots em barras.

**Mudanças obrigatórias:**

1. Usar largura/altura efetiva da janela e `WindowSizeClass`/WindowMetrics.
2. Definir compact/medium/expanded e comportamento por componente.
3. Cobrir split-screen, landscape, foldables/hinge, janelas redimensionáveis e tablet.
4. Recalcular TopBar/Dock/Toolbar sem truncar ações essenciais.
5. Sheet adapta bottom/side/center; diálogo não assume largura de telefone.
6. Content max width e grids adaptam sem deixar linhas de leitura excessivamente largas.
7. Safe areas, status/navigation bars, IME e display cutouts entram no contrato de layout.
8. Testar tamanhos extremos, RTL, fontScale e long tokens.

## 3.15 Mascote e ilustrações

**Arquivos:** `ui/mascot/Mascot.kt`, `MascotFace.kt`, `MascotShapes.kt`, `ui/home/CardPrimitives.kt`.

**Estado encontrado:** há múltiplas formas/personagens e moods; `Mascot` inicia com movimento habilitado (`still = false`) e interação habilitada (`interactive = true`) por default, com ciclos de idle/blink/breathing e movimentos por humor.

**Mudanças obrigatórias:**

1. Mascote permanece recurso opcional de ilustração, não elemento obrigatório de todo produto.
2. Não animar por padrão em listas, placeholders frequentes ou conteúdo fora da viewport.
3. Respeitar reduced motion, lifecycle, visibilidade, economia de bateria e configuração do usuário.
4. Interatividade só quando houver ação clara; decorativo não pode parecer botão.
5. Semântica anuncia personagem/mood apenas quando informativo; caso contrário, é decorativo.
6. `Paper`/`Papers` ficam como ilustração/asset, não como alternativa de Card/Surface.

## 3.16 APIs legadas PDF/Clear

**Arquivos:** `ui/Components.kt`, `ui/Theme.kt`, `ui/theme/ClearTheme.kt`.

**APIs encontradas:** `PdfcraftTheme`, `PdfSheet`, `PdfDialog`, `PdfField`, `PdfSwitch`, `SheetSection`, `SheetRow`, `SheetCircleButton`, `SheetHeader`, `SheetBackHeader`, `SheetTitle`, `SheetDivider`, `GroupDivider`, `HintToast`, `WordWrapLabel`, `LocalSheetVisible`, `LocalSheetDismiss` e helpers de padding.

**Problemas encontrados:** nomes e contratos de um produto PDF estão no pacote geral do Design System; `SheetCircleButton` usa 36dp de tamanho visual/interativo; `WordWrapLabel`/text fitting pode reduzir texto em vez de permitir layout; `SheetRow` pode combinar clique do container e conteúdo interativo.

**Mudanças obrigatórias:**

1. Classificar como legado/compatibilidade e impedir novos usos em componentes genéricos.
2. Novos contratos genéricos usam nomes e semântica neutros.
3. Adaptar wrappers para os componentes canônicos sem quebrar ABI.
4. Marcar depreciação apenas quando houver plano de migração e consumidores conhecidos.
5. Isolar domínio PDF em namespace/módulo apropriado somente após inventário de dependências e plano de compatibilidade.

## 3.17 Catálogo e cobertura de testes

**Arquivos:** `catalog/src/main/java/com/nous/catalog/CatalogNavigation.kt`, `MainActivity.kt`, `CatalogLabGroup.kt`, `tools/catalog_visual_review.py`, `.github/workflows/catalog-visual-review.yml`.

**Catálogo atual:** Controls, Cards, Bars, Style e Laboratories. Os specimens atuais agrupam: Buttons, Selection, Input, Feedback, Rows, Instruments, Checklist, Paper card, Collection card, Layered card, Recording, Empty state, Mascot, Top bar & search, Quick toolbar, Sub toolbar e Create dock. Os 15 labs cobrem tema, feedback/selection colors, material, export/invalidation/resolução/dispersão, tabs, deadline quality, morph, reduced morph e motion feedback.

**Lacunas:**

- Não existe specimen individual para cada variante de Button/IconButton, Chip, TextField, Dialog, Sheet, Menu, Popover, Card, NavigationItem, Icon, Typography e perfil.
- Estados pressed/focused/disabled/loading/error/success e acessibilidade não aparecem sistematicamente.
- Evidência é agrupada por specimen e run antigo; não há referência completa por componente/variante/estado e SHA atual.
- O selo `refined` não equivale a aprovação de acessibilidade, performance ou release.

**Mudanças obrigatórias:**

1. Um specimen navegável por componente visual público; subvariantes aparecem no mesmo specimen quando a comparação é clara.
2. Matriz de estados com light/dark, pressed, focused, disabled, selected, loading, error/success quando aplicável.
3. Perfis Hub/Orbit/Lens/Folio/Updates renderizam a mesma anatomia do componente; não duplicar a página por produto.
4. Cada captura registra run ID, commit SHA, aparelho/emulador, densidade, fontScale, tema, estado e variante.
5. A revisão de pixel é manual e registrada; screenshot não comprova fluidez nem performance física.
6. Estender os asserts de 48dp, semantics, contraste e motion suppression para toda API relevante.
7. Testes de stress `break-ui`: texto curto/longo, zero/um/muitos itens, mídia ausente, traduções, RTL, janela compacta/expandida e fontScale 2.0.
8. Preservar o workflow atual de GitHub Actions; não introduzir Paparazzi/Roborazzi ou dependência nova sem comparação técnica e aprovação.

## 4. Mapeamento para o backlog oficial

| Issue | Família/escopo a concluir |
|---|---|
| [#30 — Acessibilidade e motion](https://github.com/felipeolimadev/Hub-by-NOUS/issues/30) | 48dp, semântica, foco, TalkBack, RTL, fonte ampliada, reduced motion/transparency e gesto em todos os componentes |
| [#31 — Controls](https://github.com/felipeolimadev/Hub-by-NOUS/issues/31) | Button/IconButton, Chip, TextField, Switch, Checkbox, Radio, Slider, SegmentedControl, Dialog/Sheet/Menu |
| [#32 — Cards](https://github.com/felipeolimadev/Hub-by-NOUS/issues/32) | Card/Surface, cards compostos, EmptyState, Waveform, Paper e Mascot |
| [#33 — Bars](https://github.com/felipeolimadev/Hub-by-NOUS/issues/33) | TopBar, NavigationBar/Rail, Toolbar, Dock, Search e adaptação |
| [#34 — Style/catalog](https://github.com/felipeolimadev/Hub-by-NOUS/issues/34) | Tema, papéis, laboratórios e catálogo por componente |
| [#35 — APIs genéricas](https://github.com/felipeolimadev/Hub-by-NOUS/issues/35) | Contratos canônicos, semântica, compatibilidade e isolamento PDF |
| [#37 — Maturidade/evidência](https://github.com/felipeolimadev/Hub-by-NOUS/issues/37) | Evidência por SHA, variantes, estados e 10 gates |
| [#41 — Qualidade adaptativa](https://github.com/felipeolimadev/Hub-by-NOUS/issues/41) | Performance medida sem downgrade óptico |
| [#42 — Renderização óptica](https://github.com/felipeolimadev/Hub-by-NOUS/issues/42) | Captura, cache, shader, resolução e qualidade |
| [#43 — Materiais/morph](https://github.com/felipeolimadev/Hub-by-NOUS/issues/43) | Materiais, transições e integração de barras |
| [#45 — Motion Feedback](https://github.com/felipeolimadev/Hub-by-NOUS/issues/45) | Lifecycle de beam/wave/transient feedback |
| [#469 — DS-P0-06](https://github.com/felipeolimadev/Hub-by-NOUS/issues/469) | Perfil de produto e arquitetura de tokens |
| [#470 — DS-P1-10](https://github.com/felipeolimadev/Hub-by-NOUS/issues/470) | Iconografia e tipografia compartilhadas |
| [#471 — DS-P1-11](https://github.com/felipeolimadev/Hub-by-NOUS/issues/471) | Layout adaptativo e navegação responsiva |

## 5. Regras para o agente que assumir um componente

Antes de editar:

1. Confirmar HEAD remoto e lease válida no protocolo NOUS v2.
2. Ler `AGENTS.md`, `ADAPTIVE-DESIGN-SYSTEM.md`, esta seção do inventário, a issue oficial e as skills aplicáveis.
3. Identificar APIs existentes e wrappers; não criar clone antes de provar que uma variante não resolve.
4. Registrar arquivos, estados, variante, perfil, material, motion, semântica e critério de aceitação.
5. Executar o skill gate UUPM + Emil.

Durante a alteração:

1. Implementar uma família por rodada, com escopo mínimo.
2. Preservar APIs existentes e não alterar consumidores/pins sem autorização.
3. Não introduzir cor, fonte, raio, espaçamento, duração ou material hardcoded na tela quando existir token semântico.
4. Não reduzir qualidade óptica/motion aprovada como atalho.
5. Manter um único dono de estado/ação; evitar nested click e flags booleanas que criem combinações inválidas.

Depois da alteração:

1. Atualizar o specimen individual e capturar a matriz relevante no GitHub Actions.
2. Inspecionar imagens/vídeos reais; corrigir antes de avançar.
3. Executar testes, semântica, acessibilidade, light/dark e stress.
4. Confirmar 10/10 gates; se faltar evidência, deixar pendente.
5. Atualizar Issue oficial, changelog, API inventory e checkpoint; liberar lease ao terminar a rodada.


## 12. Contrato R2.0 e preparação para agentes paralelos

A baseline de inventário no topo deste arquivo é histórica (`8a99ae64`). A fundação de perfis está sendo implementada sobre `main` a partir de `e45c58a`; o SHA de validação será registrado após o commit real.

**APIs da fundação:** `NousProductProfile`, `NousSemanticTokens`, `NousSemanticColors`, `NousTypographyTokens`, `NousSurfaceMaterialPolicy`, `NousPrimitiveTokens`, `NousComponentTokens`, `NousResolvedTokens`, `resolveNousTokens`, `ProvideNousProductProfile` e `NousTheme(profile, ...)`. Os perfis de referência são `Hub`, `Orbit`, `Lens`, `Folio` e `Updates`.

**Compatibilidade:** `NousThemeConfig` e seus construtores/copy permanecem; `NousTheme(choice, ...)`, `NousTheme(config, ...)`, `ProvideNousTheme(config, ...)` e os `CompositionLocal` antigos continuam como API legada/adaptadores. O perfil não persiste preferências nem altera consumidores, pins, `:backdrop` ou parâmetros ópticos.

**Paralelismo:** antes de delegar famílias, ler [`COMPONENT-CONTRACTS.md`](COMPONENT-CONTRACTS.md). Ele define ownership inicial por Issue, arquivos centrais que não podem ser editados por agentes de família, dependências, claims NOUS v2 e o agente coordenador de changelog/docs/catálogo. #31, #32, #33, #45 e #470 são candidatos a execução paralela após a fundação validada; #471 depende da estabilização de #33; #34/#37 são coordenados centralmente; #30 pode atuar como auditoria/testes sem editar produção alheia.

**Status:** não liberar delegação até build/testes, ABI, catálogo e capturas reais do mesmo specimen em cinco perfis e temas suportados no SHA exato.
