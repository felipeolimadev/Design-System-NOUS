# NOUS · Catálogo essencial e direção de arte

> **Sample · decisão de 12/12/2026 (R59).** A nova Biblioteca é a única entrada do APK distribuído. Exibir apenas fichas com demonstrações próprias, incluindo novas famílias à medida que o editor real estiver pronto. A gravação contínua, os estudos de apps e os exemplos legados ficam fora dessa interface e do APK normal. Essa decisão substitui as rotas históricas descritas abaixo. Manter as provas antigas em build isolada de revisão.

**Decisão de escopo de 11/12/2026 · experiment/organic-spatial · base auditada [5b496c4](https://github.com/felipeolimadev/Design-System-NOUS/commit/5b496c44a73620954aa83919ed82d4283ab2801c)**

Este plano rege a seleção de componentes, as fichas de desenho e a fila depois da R19. Substitui nessa matéria as missões e o prompt antigos do [guia](../NOUS-Guia-GPT-Sol.md). Permanecem a filosofia, o processo, os critérios de qualidade, a disciplina de evidências e a [biblioteca antes dos aplicativos](DESIGN-SYSTEM-FIRST.md). Tudo abaixo é alvo de trabalho salvo quando indicado como evidência. O plano não aprova novos visuais.

## Escopo verificável

Use como índice de funções os [36 cartões do Material 3](https://m3.material.io/components) na [versão consultada do conteúdo oficial](https://m3.material.io/_dsm/content/m3/2026-12-08_15-50-10/763ccaaf-ec58-403b-b025-a10cd080fd97.json). Compare com as [30 entradas do Compose em português](https://developer.android.com/develop/ui/compose/components?hl=pt-br). A união tem **37 entradas**. Não existe meta de 37 funções Kotlin, nem obrigação de usar uma classe Experimental sem revisão. Uma entrada pode ser uma variante descobrível ou um conjunto de APIs semanticamente distintas. Entregar todas, inclusive as ausentes.

| Grupo no Compose | IDs correspondentes |
|---|---|
| Ações | 02, 05, 06, 07 |
| Comunicação | 19, 12, 31, 36 |
| Contenção | 16, 20, 21, 24, 25, 26, 37 |
| Navegação | 18, 13, 14, 15, 33 |
| Seleção | 22, 23, 09, 27, 28, 30, 32, 10 |
| Entradas de texto | 29, 34 |
| Somente como cartão próprio no índice M3 | 01, 03, 04, 08, 11, 17, 35 |

“Ícones” em Seleção leva a [Chip](https://developer.android.com/develop/ui/compose/components/chip?hl=pt-br). “Listas e grades” remete ao mesmo guia de layout e “Recursos” é documentação auxiliar. All buttons é um índice. [Scroll fields](https://m3.material.io/components/scroll-fields/overview) tem página própria fora dos dois índices. Manter como estudo opcional de entrada numérica em G34, sem 38ª família. Se vier a entrar no índice, comparar rolagem e digitação, larguras de 1–2, 3 e 4 dígitos, limites finitos e cíclicos, passos acessíveis, unidades e restauração do valor. Atualizar o recorte com data e diferenças antes de expandi-lo.

**Linha de base.** 71 nomes no TSV, 342 variantes em 19 agrupamentos históricos. 58 nomes têm destino primário nas fichas. Os outros 13 estão classificados abaixo. O levantamento cobre o catálogo, sem presumir que tema, helpers, sobrecargas, modelos ou funções experimentais fora dele sejam componentes. O nome legado indica de onde extrair comportamento, sem garantir equivalência. Dez entradas pedem criação e 27 têm base para revisar, compor ou completar. Nenhuma recebe aceite automático.

## Revisão do Sol e primeira rodada

Intervalo [após a transferência até R19](https://github.com/felipeolimadev/Design-System-NOUS/compare/c1c2e77...5b496c4), 17 commits, 34 arquivos. A contribuição mais útil foi separar o desenho do switch, seus contextos e as provas de comportamento. O ponto fraco foi o tempo concentrado em instrumentação sem fechar o percurso completo de teclado e sem mostrar a biblioteca em composições comparáveis. Cada rodada de diagnóstico deve agora terminar com uma decisão verificável ou uma hipótese descartada e uma entrega independente quando possível.

- **R2–R6.** Preservar os testes de isolamento de pixels e os diagnósticos do gravador. Separar falha de vídeo, relógio lógico e renderização do produto. Teste sintético valida o auditor. Julgar o componente com execução nativa.
- **R8–R11.** Manter ajustes de alinhamento, IDs, foco e leitura. O estado semântico correto é necessário, mas o teste de ativação ainda falha. Não mover a solução do laboratório para o seletor público sem reproduzir a transição.
- **R12–R15.** O preview isolado protegeu a biblioteca. O auditor de interrupção registrou retorno exato nas seis restaurações, mas 217 pixels mudaram na opção intermediária em forward e a diferença de pressão B/C atingiu apenas 1/255. Não elevar tolerância para aprovar. Observar Press, Release, Cancel, escala, layout e tempo do frame separadamente. Se a diferença for imperceptível, preferir a variante mais simples após decisão visual.
- **R16–R19.** [Aceite do candidato](reviews/M02-switch-preview.md) e integração experimental válidos. A [matriz de preview](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48905070443) não valida a árvore integrada. O [candidato web R19](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48906478902) passou. A [matriz Android R19](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48906492276) falhou. Não reaplicar o apêndice D nem restaurar o workflow de patch.
- **Revisão visual.** Nas capturas settings de preview API 29 e canônicas API 31, o disco e a marca distinguem os estados sem precisar de texto adicional. Preservar esse acerto. No escuro, o estado indisponível recua muito em relação ao ligado. Medir separadamente marca, disco, trilha e legenda antes de alterar pigmentos. Em RTL 200% os blocos de preferência se aproximam e o interruptor fica distante do início da leitura. Comparar centralização atual e alinhamento ao bloco de título, testar 12–16 dp entre preferências e descrição abaixo em largura extrema. No espécime editorial API 31, duas ações de larguras diferentes empilhadas, selo solto e seletor largo disputam o mesmo painel. Conservar o espécime técnico e criar ao lado uma composição neutra com título, conteúdo, uma decisão e uma ação dominante. Não avaliar uma tela de produto por uma fixture.

### Fila vinculante

1. **G00 · Recuperar a validação canônica.** Conferir o HEAD, o handoff e resultados posteriores. Na [API 35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48906492276/job/150410629367), 2 falhas em 17 testes instrumentados. Em SwitchContractTest.keyboardSpaceTogglesEachPresentationOnce o nó standalone tinha foco, papel Switch e estado Off depois do Espaço. Em AdvancedComponentTest.expandableCardKeyboardRtlAndLongTitle houve timeout de 5 s. Reproduzir isolado e em conjunto, registrar modo de entrada, foco antes e depois, key down/up, contagem de callbacks, valor do chamador e árvore após idle. Comparar com API 31 (17/17 e três unitários). Corrigir a origem comum se comprovada. Não substituir teclado por clique semântico, aumentar timeout às cegas ou interceptar Espaço duas vezes.
2. Na [API 29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48906492276/job/150410629872) o XML tem 5 testes instrumentados e o log indica broken pipe ao desinstalar. Verificar sequência da interrupção, processo do emulador, estado adb e relatórios antes de atribuir causa. Exigir conjunto completo, inclusive casos hápticos. Validar 29/31/35 no código resultante. Separar validação física, TalkBack real e paridade Figma. Manter M01 em aberto enquanto houver divergência e indicar explicitamente o que bloqueia G07.
3. **G01–G08 · Ações.** Primeiro unificar a base de G02, G06 e G05. Depois completar grupos e segmentação e entregar as variantes G03, G04 e G08. Um objetivo coerente por rodada. Antecipar G25 como primeira lacuna independente se houver espera externa. Manter P0 transversal e preparar candidatos enquanto se aguarda aprovação.
4. **G26, G20, G22, G28, G32, G30, G23, G19.** Compor uma lista de preferências e outra de leitura. Provar uma única interação por linha, comparar densidade, remover duplicação de desenho e verificar a receita de precisão.
5. **G37, G13–G18, G33, G35.** Mesmo conjunto de destinos e ações em janelas compactas e largas. Demonstrar mudança de modo com estado preservado. **G34, G29, G27, G24, G09, G10.** Campo, busca, sobreposição e seletores partilham restauração de foco e tratamento do teclado.
6. **G11, G12, G21, G31, G36.** Fechar comunicação, mídia e movimento. Auditar todos os 37 destinos em Figma, Android e Reference. Consolidar exemplos e migrar documentação antes de propor qualquer remoção. O restante do TODO continua válido para fundações e qualidade. Reinterpretar entregas ultraespecíficas pelas fichas. Respeitar dependências P0–P8 e autorização de promoção.

## O que sai da vitrine de componentes

| APIs do catálogo | Destino e critério |
|---|---|
| NousGlassHost, NousGlassSurface, NousOpticalSurface, SpatialSurface | Infraestrutura de material. Um caminho de decisão por papel, capacidade e preferência. Manter host distinto de superfície, sem expor Haze nem amostrar a própria camada. Documentar em Fundações. |
| NousBanner, NousEmptyState, NousErrorState, NousSkeleton | Receitas de conteúdo. Título, explicação e ação em G20 ou G26. Erro persistente continua visível. Skeleton reserva geometria e respeita movimento reduzido. Não substituir erro persistente por snackbar. |
| SpatialEditorialGrid, SpatialEditorialHeader, SpatialMetadata | Layout e tipografia. Grade responsiva, título editorial e metadados em exemplo de leitura, com papéis independentes da marca do aplicativo. |
| NousStepper | Receita de G06 com valor de G34, incremento e decremento rotulados, limites desabilitados, leitura única e entrada direta. |
| SpatialPrecisionDial | Única exceção instrumental em avaliação. Manter compatibilidade. Comparar com G30 usando o mesmo intervalo, resolução, espaço e alternativa acessível. Para manter API própria demonstrar necessidade angular/cíclica real, ganho de precisão ou menos erros em tarefas repetíveis, dois usos independentes e aceite. Sem evidência, manter exemplo experimental. |

Aplicar o mesmo filtro a qualquer exceção futura. Registrar tarefa, alternativas testadas, limitações, custo de manutenção, acessibilidade e decisão do proprietário. Nenhuma exceção nova aprovada nesta rodada. Uma fachada antiga pode continuar pública enquanto a documentação recomenda a composição canônica. Não introduzir enum de 37 tipos, dezenas de flags ou uma função universal.

## Direção visual transversal

**Extensions of the mind.** A pessoa encontra primeiro o conteúdo, depois o estado e então a próxima ação. A camada editorial dá hierarquia, a espacial situa ferramentas e a tátil confirma contato. Cobrir a marca e desligar transparência deve preservar a identidade. Conferir cada ficha ao lado de duas vizinhas antes de aprovar.

- Usar tokens existentes de papel, tinta, oliva e argila. Manrope para controles e leitura funcional, Source Serif 4 para títulos e leitura editorial conforme papéis existentes. Numerais tabulares para instrumentos. Evitar converter todos os rótulos em títulos. Ajustar peso, contraste e espaço antes de adicionar cor.
- Medidas desta ficha são pontos de partida NOUS, não especificação normativa do Google. Usar token equivalente, ritmo 4/8/12/16/24/32 dp, alvo mínimo 48×48 dp sem sobreposição, altura flexível e alinhamento óptico. Conferir corpo 16/24 sp, rótulo 14/20 e apoio 12/16 com escalonamento real antes de propor ajustes globais. Evitar caps lock, pills repetidas e contorno somado a sombra sem função.
- Tema escuro requer hierarquia tonal própria. Medir no pixel composto, meta 4,5:1 para texto comum, 3:1 para texto grande e elementos funcionais ativos. Avaliar estados indisponíveis separadamente. Usar sinal além de cor. Anel de foco visível com espaço externo, inclusive sobre plano selecionado. Fotografia exige base protetora. Vidro apenas com relação espacial legível. Diálogos e menus em janelas próprias ficam sólidos.
- Projetar repouso, foco, hover aplicável, pressão, cancelamento, seleção, indisponível, erro e processamento conforme o papel. Testar interrupção e reversão. Reusar tokens de movimento existentes. Sem rebote ornamental, vibração repetida ou animação de fundo que atravessa opções. Redução de movimento preserva mudança imediata e legível. Registrar custos de composição e frames em operações contínuas.
- Comparar três cenas sintéticas com o mesmo texto e dados antes e depois. Leitura com título, lista e marcador. Escolha contextual com busca, folha e comando. Ajuste instrumental com valor, controle e confirmação. Mostrar uma única navegação e uma única ação dominante por contexto. Evitar nomenclatura e dependências de apps.

## Fichas de execução

Cada link abre a referência funcional. **Criar** inclui implementação e teste, mesmo quando a melhor API é uma variante. **Consolidar e completar** exige conferir o contrato real antes de programar. As letras G identificam trabalho e rastreabilidade, nunca nomes públicos.

### G01 · [Button groups](https://m3.material.io/components/button-groups/overview)

**Consolidar e completar** · `NousFloatingActionGroup`

- **Desenho.** Agrupar ações relacionadas em fileira solta com 8 dp ou conectada com 2 dp. Nas conectadas, arredondar os extremos pelo grupo e suavizar as junções internas. Manter altura e linha de base comuns.
- **Interação.** Separar ação momentânea de seleção persistente. Redistribuir largura só se o texto couber. Com fonte grande, quebrar o grupo solto e oferecer lista equivalente no conectado.
- **Prova.** Pressionar o centro com três rótulos desiguais. Os vizinhos não podem perder letras, alvo nem foco.

### G02 · [Buttons](https://m3.material.io/components/buttons/overview)

**Consolidar e completar** · `NousButton`, `NousActionButton`

- **Desenho.** Usar um motor tátil com intenções independentes do acabamento. Oferecer preenchido oliva, tonal, contorno, texto e elevado. Destrutivo usa papel semântico de perigo e verbo explícito. Começar em 48 dp, recuo 20 e 8 entre símbolo e texto.
- **Interação.** Reservar a largura do rótulo durante o progresso, bloquear reenvio e anunciar ocupado. Pressão reduz relevo. Cancele ao sair. Suportar conteúdo e rótulo simples na mesma base.
- **Prova.** Comparar ação curta, tradução longa, carregamento e falha. Testar toque duplo, teclado e retorno ao repouso sem salto.

### G03 · [Extended FAB](https://m3.material.io/components/extended-fab/overview)

**Criar**

- **Desenho.** Ampliar o FAB com verbo curto, ícone opcional e 12 dp de intervalo. Altura inicial 56 dp. Manter o mesmo eixo do ícone ao recolher, ancorado ao fim lógico.
- **Interação.** Expandir em repouso e recolher por rolagem somente quando houver símbolo inequívoco. Sem ícone, conservar texto. Preservar nome acessível e ação durante a transição.
- **Prova.** Inverter a rolagem no meio e abrir teclado em RTL. Não duplicar nó, perder foco ou cobrir a última linha.

### G04 · [FAB menu](https://m3.material.io/components/fab-menu/overview)

**Criar**

- **Desenho.** Usar o FAB como origem de uma coluna de ações curtas, cada qual com verbo e símbolo. Alinhar as terminações e deixar 8 dp entre alvos. Fundo local opaco quando a cena competir.
- **Interação.** Transformar o acionador em fechar. Calcular espaço acima e abaixo, usar menu rolável quando faltar altura. Voltar, Escape e toque externo fecham e devolvem foco.
- **Prova.** Testar cinco ações em paisagem. A última precisa estar alcançável. Um toque seleciona uma vez e não atravessa o fundo.

### G05 · [FAB](https://m3.material.io/components/floating-action-button/overview)

**Consolidar e completar** · `NousFloatingButton`

- **Desenho.** Ícone de peso óptico centralizado sobre corpo mineral sólido. Ensaiar tamanhos visuais 40, 56 e 96 dp com alvo mínimo preservado. Elevação curta apenas sobre conteúdo.
- **Interação.** Uma ação dominante por contexto. Considerar barras, navegação por gestos, teclado e snackbar. Usar resposta de contato do botão sem alterar o ponto de toque.
- **Prova.** Verificar ícone assimétrico, nome falado, oclusão de conteúdo ao fim da lista e contraste em fotografia.

### G06 · [Icon buttons](https://m3.material.io/components/icon-buttons/overview)

**Consolidar e completar** · `NousIconButton`

- **Desenho.** Usar glifo de 24 dp num alvo de 48. Corrigir centro óptico de setas e triângulos. Disponibilizar padrão, preenchido, tonal e contornado, com área de seleção estável.
- **Interação.** Distinguir comando e alternância. Estado persistente usa mudança de desenho e semântica. Fornecer descrição localizada e dica por foco prolongado. Espelhar apenas ícones direcionais.
- **Prova.** Testar salvar/remover com foco e seleção simultâneos. Leitor anuncia nome e estado uma vez.

### G07 · [Segmented buttons](https://m3.material.io/components/segmented-buttons/overview)

**Consolidar e completar** · `NousSegmentedControl`

- **Desenho.** Trilho contínuo, separação leve e plano ativo de contraste local. Reservar espaço de marca sem deslocar a tipografia. Nenhum reflexo atravessa opções intermediárias.
- **Interação.** Oferecer seleção única e múltipla com papéis distintos. Em largura insuficiente trocar para lista de rádio ou caixas. Preservar chaves na reordenação. Vincular o estudo M01 ao controle real antes de alegar paridade.
- **Prova.** Alternar primeira e terceira, cancelar e reverter. A opção central intocada mantém pixels e semântica. Repetir com redução de movimento.

### G08 · [Split button](https://m3.material.io/components/split-button)

**Criar**

- **Desenho.** Duas zonas contíguas de uma ação composta. Verbo na área flexível, seta numa área mínima de 48 dp, separador curto contrastante. Mesma altura e cor de base.
- **Interação.** A área principal executa. A seta abre alternativas ancoradas e anuncia expansão. Dois focos independentes. Permitir indisponibilidade de uma parte sem falsificar a outra.
- **Prova.** Em RTL e fonte 200%, abrir o menu não executa o verbo. Escape retorna à seta e o rótulo permanece completo.

### G09 · [Date pickers](https://m3.material.io/components/date-pickers/overview)

**Criar**

- **Desenho.** Construir calendário único, intervalo e entrada digitável. Cabeçalho editorial com data, dias em algarismos tabulares, hoje com contorno, seleção preenchida e faixa tonal contínua entre extremos.
- **Interação.** Respeitar localidade, primeiro dia da semana, datas indisponíveis e limites. Usar seleção provisória até confirmar. Quando sete alvos não couberem, oferecer entrada equivalente sem sobreposição e rever largura do painel.
- **Prova.** Testar 29/02, virada de ano, fim anterior ao início, fuso com mudança de dia, restauração e cancelamento sem mutar valor.

### G10 · [Time pickers](https://m3.material.io/components/time-pickers/overview)

**Criar**

- **Desenho.** Exibir horas e minutos com largura constante e separador discreto. Evidenciar unidade ativa por forma e texto. Oferecer mostrador e digitação, modo 12 ou 24 horas e período quando aplicável.
- **Interação.** Usar mecanismo temporal da plataforma quando compatível. Alternar modo sem perder a hora. Validar entradas no contexto. Disponibilizar ajuste sem arraste e confirmar apenas valor válido.
- **Prova.** Testar meia-noite, meio-dia, 23h59, minuto inválido e teclado em paisagem. Fechar sem confirmar preserva o original.

### G11 · [Loading indicator](https://m3.material.io/components/loading-indicator/overview)

**Criar**

- **Desenho.** Indicador indeterminado compacto em pigmento único. Alternar contornos minerais de massa óptica semelhante dentro de caixa fixa. Versão contida somente sobre fundo complexo.
- **Interação.** Usar quando não se conhece a fração. Não empilhar com progresso circular. Sob movimento reduzido manter marca estável e descrição de atividade. Encerrar animação ao sair de cena.
- **Prova.** Simular resposta instantânea, demora e erro. Evitar clarão, repetição de anúncio e deslocamento do texto vizinho.

### G12 · [Progress indicators](https://m3.material.io/components/progress-indicators/overview)

**Consolidar e completar** · `NousProgress`

- **Desenho.** Expandir o circular atual para linear e circular, determinados e indeterminados. Trilha tonal, progresso oliva, terminais discretos e largura previsível. Reservar espaço para percentual opcional.
- **Interação.** Representar o dado real entre zero e um. Separar desconhecido de zero. Não fabricar avanço. Expor faixa e valor. Em movimento reduzido mostrar diretamente o valor atualizado.
- **Prova.** Exercitar zero, metade, completo, reinício, pausa e troca de indeterminado para determinado. Conferir direção linear em RTL.

### G13 · [Navigation bar](https://m3.material.io/components/navigation-bar/overview)

**Consolidar e completar** · `NousNavigationBar`, `SpatialDock`

- **Desenho.** Uma faixa de destinos com ícones de 24 dp e rótulos alinhados. Ativo por forma local e peso tipográfico. Dock é apresentação flutuante da mesma navegação. Vidro só com conteúdo em movimento abaixo.
- **Interação.** Manter uma única barra de destinos, seleção por ID e descrições inequívocas. Ao faltar espaço migrar para rail ou drawer conforme área real. Nunca ocultar nomes essenciais.
- **Prova.** Testar cinco destinos longos, badge, fonte grande e gesto inferior. Seleção atual continua visível e nenhum destino duplica.

### G14 · [Navigation drawer](https://m3.material.io/components/navigation-drawer/overview)

**Criar**

- **Desenho.** Painel de início lógico com título opcional, grupos separados por respiro e linhas de 56 dp expansíveis. Seleção com faixa tonal e marcador interno. Variante modal ou persistente.
- **Interação.** Modal contém foco, tem fundo atenuado e fecha por Voltar. Persistente compartilha espaço sem bloquear conteúdo. Manter rolagem e destino ao redimensionar.
- **Prova.** Abrir pelo teclado, selecionar item distante e alternar largura. Verificar retorno de foco, espelhamento e ausência de fundo interativo no modal.

### G15 · [Navigation rail](https://m3.material.io/components/navigation-rail/overview)

**Consolidar e completar** · `NousAdaptiveNavigation`

- **Desenho.** Extrair a coluna existente. Ensaiar 80–104 dp recolhida e expansão para rótulos extensos. Alinhar ícones e marcador com a barra. Separar ação de criação do conjunto de destinos.
- **Interação.** Compartilhar modelo de destinos e estado com barra e gaveta. Trocar o maxLines rígido por adaptação que preserve nomes. Permitir rolagem vertical em janela baixa.
- **Prova.** Redimensionar ao redor de 600 dp com fonte 130% e 200%. Verificar último item, ID, foco e destino em janela dividida.

### G16 · [Bottom sheets](https://m3.material.io/components/bottom-sheets/overview)

**Consolidar e completar** · `NousSheet`, `SpatialActionSheet`, `SpatialDetentSheet`

- **Desenho.** Uma base inferior com cantos superiores de painel, pega discreta e título alinhado à lista. Suportar padrão e modal, ações por conteúdo e alturas por pontos de parada.
- **Interação.** Ancorar conforme altura útil e teclado. Coordenar arraste com rolagem interna. Oferecer expandir, recolher e fechar sem gesto. Anunciar mudança de estado e restaurar foco.
- **Prova.** Testar conteúdo curto e extenso, rotação durante expansão e Voltar com teclado. Uma intenção não pode fechar duas camadas.

### G17 · [Side sheets](https://m3.material.io/components/side-sheets/overview)

**Criar**

- **Desenho.** Painel auxiliar junto à borda lógica, com divisor interno, título, fechar e conteúdo rolável. Começar em 320–400 dp quando houver espaço. Reservar largura útil ao conteúdo principal.
- **Interação.** Compartilhar regras modais com a folha inferior. Em modo padrão manter contexto interativo. Quando a janela estreitar, converter para inferior mantendo edição, posição e seleção.
- **Prova.** Alternar de tablet para telefone com campo preenchido e teclado aberto. Conferir fechamento, foco e borda em RTL.

### G18 · [App bars](https://m3.material.io/components/app-bars/overview)

**Consolidar e completar** · `NousCollapsingHeader`, `NousFloatingTopBar`, `NousScreenHeader`

- **Desenho.** Dar ao título o eixo do conteúdo, ação de retorno no início e utilitários no fim. Oferecer compacta, média, grande e faixa inferior de ações quando pertinente. Cabeçalho de conteúdo estático fica como composição.
- **Interação.** Ao recolher, cruzar título editorial e funcional no mesmo eixo com uma só leitura assistiva. Alternar plano apenas se houver sobreposição. Preservar inset superior e ações essenciais.
- **Prova.** Rolar lentamente e inverter no meio. Testar duas linhas com recorte de câmera e fonte 200%. Título não colide com voltar nem aparece duas vezes.

### G19 · [Badges](https://m3.material.io/components/badges/overview)

**Consolidar e completar** · `NousStatusBadge`

- **Desenho.** Manter status textual como composição e acrescentar ponto e contador ancorados no canto superior lógico do ícone. Começar em 6 e 16 dp. Usar contorno de separação quando o fundo exigir.
- **Interação.** Zero pode ocultar conforme contrato. Limitar visualmente a contagem, preservar valor real para o leitor. Associar ao destino sem criar alvo próprio. Reservar espaço sem mexer na grade.
- **Prova.** Comparar 0, 1, 99 e 1000 em RTL. Nada recortado e apenas um anúncio. Cor nunca é o único sinal de urgência.

### G20 · [Cards](https://m3.material.io/components/cards/overview)

**Consolidar e completar** · `NousCard`, `NousExpandableCard`, `NousMediaCard`, `NousOptionSurface`

- **Desenho.** Base com variantes preenchida, contornada e elevada. Ensaiar raio 16 e respiro 16 dp, mídia recortada pelo mesmo contorno. Expandir, escolher e exibir mídia entram por composição. Não empilhar cartões para criar hierarquia.
- **Interação.** Separar ação global de controles internos. Título expansível com seta, estado e ações assistivas. Cabeçalho controla expansão, conteúdo recolhido sai do foco. Opção única segue rádio.
- **Prova.** Reproduzir R19 com título longo em RTL a 280 dp, Enter e Espaço. Verificar contador único, foco mantido e corpo acessível só quando aberto.

### G21 · [Carousel](https://m3.material.io/components/carousel/overview)

**Criar**

- **Desenho.** Construir vistas com vários itens, destaque, página cheia e vertical quando aplicável. Uma máscara por item, ritmo de 8–12 dp, fração seguinte visível no modo exploratório. Reservar proporção da mídia.
- **Interação.** Usar snapping coerente com o item focal, chave estável, posição restaurável e alternativa anterior/próximo. Proibir avanço automático por padrão. Evitar cortar texto essencial na máscara.
- **Prova.** Com um, dois e muitos itens, testar primeiro e último, RTL, itens removidos e teclado. Confirmar posição falada e ausência de foco em trechos ocultos.

### G22 · [Checkbox](https://m3.material.io/components/checkbox/overview)

**Consolidar e completar** · `NousCheckbox`

- **Desenho.** Quadrado com cantos controlados, marca firme, traço horizontal para estado parcial e borda neutra no vazio. Corpo 20–24 dp. Usar área da linha como alvo quando rótulo e controle forem equivalentes.
- **Interação.** Suportar binário e triestado, valor externo. Não simular grupo de rádio. Anunciar parcial, selecionado ou indisponível. A marca surge localmente sem saltar o rótulo.
- **Prova.** Alternar pai e filhos, pressionar texto, cancelar e usar Espaço. Só um evento por gesto, inclusive quando o texto quebra.

### G23 · [Chips](https://m3.material.io/components/chips/overview)

**Consolidar e completar** · `NousChip`, `SpatialContextCapsule`

- **Desenho.** Criar assistente, filtro, entrada removível e sugestão na mesma família. Altura visual inicial 32 dp com alvo externo separado. Símbolo 18 dp, rótulo curto, pigmento local e marca nos filtros.
- **Interação.** Filtro mantém seleção. Sugestão dispara ação. Remoção tem foco e nome próprios. Cápsula puramente informativa vira texto ou badge. Para muitos itens usar quebra ou rolagem acessível.
- **Prova.** Remover item central e último por teclado. Conferir próximo foco, alvos sem interseção, rótulo extenso e seleção múltipla.

### G24 · [Dialogs](https://m3.material.io/components/dialogs/overview)

**Consolidar e completar** · `NousDialog`, `NousPermissionRationale`

- **Desenho.** Painel opaco de leitura com recuo inicial de 24 dp. Título direto, consequência no corpo e ações no fim lógico. Alerta simples, conteúdo livre e tela cheia quando necessário. Explicação de permissão vira exemplo.
- **Interação.** Restaurar foco ao fechar, impedir interação de fundo, rolar o corpo e empilhar ações extensas. Evitar foco inicial destrutivo. Aplicativo decide permissões e persistência.
- **Prova.** Abrir com teclado, cancelar por Voltar e testar mensagens longas com teclado virtual. Confirmar uma vez. Verificar que a ação segura sempre é alcançável.

### G25 · [Divider](https://m3.material.io/components/divider/overview)

**Criar**

- **Desenho.** Linha horizontal ou vertical de 1 dp com pigmento de separação do tema. Opções inteira, recuada no início do texto e interna. Preferir espaço quando já houver contraste de plano.
- **Interação.** Implementar uma primitiva leve sem clique, foco, sombra ou anúncio. Usar recuos lógicos. Medir a vertical sem exigir altura ilimitada do pai.
- **Prova.** Verificar 1x e densidade fracionária em temas opostos e RTL. Não duplicar linha entre grupos nem criar traço nas extremidades da lista.

### G26 · [Lists](https://m3.material.io/components/lists/overview)

**Consolidar e completar** · `NousListItem`, `NousSettingsRow`, `NousSettingsGroup`, `NousSettingsSwitch`

- **Desenho.** Usar trilhos de início, texto e fim. Linhas de uma, duas e três linhas começam em 56, 72 e 88 dp e crescem com o conteúdo. Alinhar descrições ao título. Grupo usa título e ritmo, sem caixa obrigatória.
- **Interação.** Linha com switch usa uma ação compartilhada. Ação secundária independente mantém foco próprio. Suportar lista virtualizada por chave. Nada de dados de configuração dentro da API.
- **Prova.** Combinar imagem, título longo, descrição e interruptor a 320 dp. Se faltar largura, deslocar acessório para outra linha. Testar reordenação e rolagem.

### G27 · [Menus](https://m3.material.io/components/menus/overview)

**Consolidar e completar** · `NousDropdownMenu`, `NousSelectField`, `SpatialMorphMenu`

- **Desenho.** Alinhar à âncora, fundo sólido, coluna reservada para marca, texto e atalho opcional. Usar grupos e separadores com economia. Select é campo com menu. Transformação da âncora é acabamento opcional.
- **Interação.** Reposicionar no espaço útil antes de recortar. Limitar altura e permitir rolagem. Setas percorrem opções, Enter confirma e Escape retorna à origem. Manter seleção e destaque de foco distintos.
- **Prova.** Abrir nos quatro cantos, com teclado, RTL, janela baixa e vinte opções. A última deve estar acessível. Clique externo não ativa opção.

### G28 · [Radio button](https://m3.material.io/components/radio-button/overview)

**Consolidar e completar** · `NousRadioGroup`

- **Desenho.** Extrair controle circular de 20–24 dp e usar o grupo para organizar linhas de escolha exclusiva. Centro sólido no selecionado, aro preservado e rótulos sobre a mesma linha de base.
- **Interação.** A linha é o único alvo quando contém só o rótulo. Expor grupo e escolha única. Tocar o já selecionado não desmarca nem repete háptica. Permitir estado inicial vazio.
- **Prova.** Testar troca, repetição, opção indisponível, foco por teclado e nomes duplicados com IDs distintos.

### G29 · [Search](https://m3.material.io/components/search/overview)

**Consolidar e completar** · `NousSearchBar`, `NousSearchField`, `NousCommandPalette`

- **Desenho.** Um campo de busca com lupa no início e limpar no fim, altura inicial de 56 dp. Ao expandir, conservar eixo do texto e colocar resultados sob ele. Paleta de comandos vira exemplo de busca com ações.
- **Interação.** Separar consulta, expansão e resultados. Exibir estados inicial, pesquisando, lista vazia e erro. Tratar Voltar progressivamente. Não incluir motor de consulta ou atalhos globais na biblioteca.
- **Prova.** Usar consulta acentuada, limpar, reabrir e navegar por teclado. Resposta antiga não substitui a atual na amostra. Selecionar não dispara duas buscas.

### G30 · [Sliders](https://m3.material.io/components/sliders/overview)

**Consolidar e completar** · `NousSlider`, `NousRangeSlider`, `SpatialPrecisionSlider`

- **Desenho.** Unificar trilha, marcações e polegares para contínuo, passos, intervalo e precisão. Valor tabular e unidade fora da área do dedo. Espessura expressa estado sem mudar o eixo do valor.
- **Interação.** Valor e limites externos, formatação comum ao desenho e fala. Garantir ajuste por teclado e acessibilidade. Separar cada ponta de intervalo. Só emitir háptica em passo real quando habilitada.
- **Prova.** Testar extremos, pontas coincidentes, inversão RTL, passo decimal, cancelamento e disabled. Comparar o número exibido e o anunciado nas sobrecargas.

### G31 · [Snackbar](https://m3.material.io/components/snackbar/overview)

**Consolidar e completar** · `NousSnackbar`

- **Desenho.** Faixa opaca invertida de cantos médios acima da navegação. Mensagem curta com ação verbal em contraste. Quebrar a ação para nova linha quando necessário. Reservar distância do FAB.
- **Interação.** Fila com uma mensagem por vez, duração sensível às preferências assistivas e ação idempotente. Anunciar sem roubar foco. Persistência importante precisa de mensagem no conteúdo.
- **Prova.** Empilhar duas mensagens, acionar Desfazer e abrir o teclado. Verificar ordem, nenhum toque duplicado e ausência de sobreposição.

### G32 · [Switch](https://m3.material.io/components/switch/overview)

**Consolidar e completar** · `NousSwitch`, `SpatialTactileSwitch`

- **Desenho.** Conservar M02 aprovado. Corpo 54×32 dp, disco 26 dp, recuos lógicos 3/25 dp, alvo avulso 80×48 dp. Preservar marca, acabamento tonal de repouso e diferença entre indisponível ligado e desligado.
- **Interação.** Linha de preferências em G26 usa o mesmo mecanismo. Estado vem do chamador. Uma resposta tátil por mudança habilitada, nenhuma ao cancelar. Não desviar da interação nativa para contornar um teste.
- **Prova.** Repetir o teste de Espaço da R19 nas três apresentações. Comparar repouso ligado e desligado, custom RTL a 200%, tema escuro e acionamento físico separado.

### G33 · [Tabs](https://m3.material.io/components/tabs/overview)

**Consolidar e completar** · `NousTabBar`

- **Desenho.** Usar abas primárias e secundárias, fixas ou roláveis. Indicador curto alinhado à legenda ou linha de base ampla no segundo nível. Sem cápsula elevada para cada aba.
- **Interação.** Navegar entre painéis irmãos com ID estável. Sincronizar indicador e gesto da página apenas quando houver paginação. Manter aba atual visível. Distinguir foco de seleção.
- **Prova.** Testar seis títulos extensos, clique distante, inversão de gesto e processo restaurado. Conferir ordem e posição da aba em RTL.

### G34 · [Text fields](https://m3.material.io/components/text-fields/overview)

**Consolidar e completar** · `NousTextField`, `NousPasswordField`, `SpatialComposer`, `SpatialCompactComposer`

- **Desenho.** Base preenchida e contornada com rótulo persistente, apoio, erro e contador. Começar em 56 dp para uma linha. Prefixo, sufixo e ícones opcionais. Compositor é exemplo multilinha com ação adjacente.
- **Interação.** Preservar seleção, composição do teclado e cursor. Senha com revelação explícita e nome atualizado. Erro tem mensagem associada. Não perder edição ao alterar densidade. Campo de seleção liga a G27.
- **Prova.** Colar texto longo, acentuar, navegar por foco, revelar senha sintética e desfazer. Mensagem em duas linhas não cobre a próxima entrada. Não registrar conteúdo sensível.

### G35 · [Toolbars](https://m3.material.io/components/toolbars/overview)

**Consolidar e completar** · `NousToolbar`, `NousActionToolbar`, `NousBottomActionBar`, `NousContextualToolbar`, `NousSplitToolbar`, `SpatialSplitBar`

- **Desenho.** Trilho horizontal ou vertical de ferramentas. Variações fixa, suspensa, contextual e dividida compartilham modelo de ações, agrupamento e prioridade. Usar vidro só com fundo relevante e alternativa opaca.
- **Interação.** Manter ação prioritária visível e colocar excedentes em menu. ID estável em vez de índice no núcleo, com adaptador legado. Modo de seleção informa contagem e oferece saída. Não duplicar navegação.
- **Prova.** Reduzir largura de seis ações até duas visíveis. Executar uma pelo excedente, reordenar e sair. Conferir mesma identidade e retorno de foco.

### G36 · [Tooltips](https://m3.material.io/components/tooltips/overview)

**Consolidar e completar** · `NousTooltip`

- **Desenho.** Plano compacto sólido, ponteiro opcional alinhado à âncora. Versão simples explica o gesto e versão rica comporta título, corpo e ação. Margem útil de 8 dp nas bordas.
- **Interação.** Exibir por foco, ponteiro e pressão longa conforme dispositivo. Não substituir nome acessível. Fechar com Escape. Manter a rica acessível enquanto houver foco interno.
- **Prova.** Testar âncora na borda, fonte grande e ação interna. A dica não fica fora da tela nem dispara o comando de origem.

### G37 · [Scaffold](https://developer.android.com/develop/ui/compose/components/scaffold?hl=pt-br)

**Consolidar e completar** · `NousScaffold`, `NousAdaptiveScaffold`, `SpatialScaffold`

- **Desenho.** Estrutura invisível de conteúdo, topo, base, ferramenta flutuante, snackbar e painéis. Um cálculo de área segura, sem superfície decorativa obrigatória. Usar largura disponível, dobradiça e escala do texto.
- **Interação.** Definir quem consome cada inset. Passar padding ao conteúdo uma vez. Compartilhar estado entre composições compacta e expandida. Preservar atalhos de compatibilidade e não assumir rotas.
- **Prova.** Combinar G13, G15, G16, G18 e G31 com teclado e rotação. Verificar último item, foco, posição e ausência de espaço inferior duplicado.

## Identidade de movimento NOUS

**Contrato de direção para G01–G37, Sample e Reference.** O movimento deve revelar onde a ação começou, o que mudou e onde o usuário pode continuar. A assinatura visual é uma resposta curta no ponto de contato, seguida de uma mudança contínua de forma ou posição e um repouso preciso. Se o gesto já explica a mudança, encerrar ali. Um divisor não precisa de animação própria. Ler esta seção com a linha da ficha na matriz seguinte e com [Living Materials](LIVING-MATERIALS.md).

### Três ritmos reconhecíveis

| Perfil | Feedback / transição / expansão na base R29 | Decisão visual |
|---|---|---|
| Editorial | 120 / 220 / 320 ms | Manter o eixo da leitura. Abrir espaço a partir do título, revelar a nova linha dentro do recorte e manter a palavra que estava sob o olhar na mesma posição sempre que possível. |
| Espacial | 140 / 240 / 360 ms | Uma ferramenta nasce da própria âncora. A superfície determina a profundidade e a direção. Ao voltar, o caminho leva à mesma origem. |
| Tátil | 100 / 180 / 300 ms | A primeira resposta ocorre no contato. O valor acompanha o gesto e a peça assenta com precisão. Evitar inércia depois de atingir um número, passo ou limite. |

Base em tokens/nous.tokens.json, primitive.spatialCandidate. Consultar a resolução efetiva em SpatialRolePolicy.kt, inclusive limites por perfil. NousMotion.kt fornece os tempos gerais, NousInteraction.kt diferencia papéis e já usa mola na expansão. O mesmo controle pode usar caminhos diferentes. Registrar o caminho real antes de comparar. Os tempos da matriz seguinte são faixas de estudo por gesto. Não somar os dois conjuntos, aplicar duas curvas ao mesmo progresso ou reescrever constantes globais. Testar novas propriedades no laboratório. Quando aceitas, centralizar na cadeia de tokens existente e regenerar derivados.

### Curvas e física para comparar

Comparar A, comportamento atual, e B, candidato abaixo, na mesma cena, alterando uma variável por vez. Todos os parâmetros novos são hipóteses visuais. Preservar o candidato aprovado de G32 como controle. Manter somente mudanças que tornem a resposta ou o destino mais claros.

| Evento | Proposta B | Aplicação |
|---|---|---|
| Contato | Bézier (0,20 · 0 · 0 · 1), 90 ms | Reduzir relevo no primeiro quadro disponível. Soltar antes de terminar deve inverter a partir do valor atual. |
| Revelação | Bézier (0,16 · 0,80 · 0,24 · 1) | Entrar rápido e acomodar o fim. Usar a duração de transição ou expansão do perfil. |
| Saída autônoma | Bézier (0,40 · 0 · 0,80 · 0,40) | Remover um plano transitório sem origem visível. Havendo origem, priorizar a volta pelo caminho percorrido. |
| Gesto direto | Progresso linear medido pela posição | Aplicar ao painel, página ou polegar enquanto o dedo controla a posição. Escolher o destino no fim do gesto. |
| Assentamento preciso | Mola com massa normalizada 1, rigidez 900 e razão de amortecimento 1,0 | Comparar após soltar peças pequenas. Sem cruzar limites ou simular valor intermediário falso. |
| Painel ancorado | Mola com massa normalizada 1, rigidez 400 e razão de amortecimento 1,0 | Aproveitar velocidade da soltura no eixo do painel. Comparar com a mola de expansão atual. |
| Elasticidade local | Mola com massa normalizada 1, rigidez 700 e razão de amortecimento 0,86 | Somente no retorno da silhueta de um comando tátil. Se houver oscilação perceptível, usar amortecimento crítico ou remover o efeito. |

Na tabela, vírgulas indicam decimais e os quatro termos são x1, y1, x2, y2. No Compose passar stiffness e dampingRatio à mola. A massa 1 é referência para comparar motores. Para uma simulação própria com massa m e rigidez k, usar amortecimento c = 2 × ζ × √(k × m). Não fixar duração de mola como se fosse tween. Comparar tempo até repouso, pico, distância e velocidade. Converter a velocidade para a unidade animada. Por exemplo, ao animar progresso de 0 a 1, dividir px/s pelo percurso assinado em px, tratando distância zero como estado final. Na web comparar o traçado real, inclusive interrupção, com o Android. Evitar motor paralelo quando o runtime compartilhado já resolver a transição.

### Deformação, luz e contato

- Em G02, G05 e G06 testar primeiro apenas o relevo. Se faltar resposta, comparar compressão de até 1,5% no fundo, limitada a 1 dp por borda. Manter texto, ícone, área clicável, semântica e anel de foco estáveis. Alvos vizinhos não se movem. Retirar compressão em movimento reduzido.
- Em G30 testar pequena extensão do contorno na direção da velocidade, limitada a 1 dp. O centro funcional permanece sob o dedo. Desligar a extensão na parada, nos extremos e quando as pontas do intervalo coincidirem. G32 conserva o disco e as posições aprovadas.
- Vincular luz e sombra ao mesmo progresso da geometria. No contato, encurtar a sombra e reduzir o realce da borda superior. Na soltura, restaurar ambos na mesma fase. Papel permanece imóvel, porcelana recebe relevo local e Frost reage ao fundo elegível. Não mover luz sobre texto, criar brilho autônomo ou animar a semente do ruído. Verificar contraste durante a transição e com shaders desativados.
- Para uma ação, definir um único dono do retorno tátil. Pressão cancelada, gesto devolvido à origem e valor rejeitado pelo chamador não confirmam. Evitar pulso duplicado entre linha e controle, inclusive após recomposição. O toque confirma uma mudança real, sem aguardar o último frame.

### Coreografia e continuidade

Usar um progresso principal p de 0 a 1 por transição. As janelas abaixo são amostras para a comparação B. A semântica, o foco e a disponibilidade seguem o estado efetivo. Nenhum callback de negócio deve depender de um atraso visual.

1. **Biblioteca → detalhe no Sample.** Ancorar pelo ID do componente. Preservar posição da lista. Entre 0 e 0,35 atenuar só o contexto que sai. Entre 0 e 1 alinhar o eixo do título ao destino. Entre 0,30 e 1 revelar o exemplo já medido. Se o texto mudar de linha, trocar os dois desenhos por opacidade, mantendo um único título acessível. Nunca esticar glifos ou transportar um controle vivo duplicado. Ao voltar, restaurar item, rolagem e foco. Sem origem disponível, transição local simples.
2. **G04 e G27.** Medir a área útil antes de definir o pivô. Abrir a partir da borda mais próxima da âncora. Entre 0 e 0,65 formar o painel e entre 0,20 e 1 revelar as ações como grupo. Experimentar defasagem máxima de 40 ms no conjunto, sem multiplicá-la pelo número de itens. Em janelas distintas manter o painel sólido e usar alinhamento visual em vez de transferir a superfície.
3. **G16 e G17.** Unificar posição, scrim e recorte no progresso de abertura. Inverter o arraste ou cancelar Voltar restaura a mesma posição sem reiniciar a entrada. Mudança de largura recalcula âncoras e preserva conteúdo, seleção e foco. O teclado não pode provocar uma segunda viagem do painel.
4. **G07, G13, G28 e G33.** Tocar um destino distante atenua a marca de origem e revela a do destino localmente. Não acender vizinhos. Em páginas arrastadas o indicador pode acompanhar a fração real. Se houver mudança de direção, preservar posição e velocidade compatíveis. Não anunciar cada frame como nova seleção.
5. **G20, G26 e G34.** Ao abrir detalhes, coordenar altura e seta. Ao exibir erro, reservar a altura necessária e revelar a mensagem junto do campo. Ao remover uma linha, transferir foco para a próxima válida e animar só o espaço liberado. Manter o ponto de leitura após alterações de fonte e conteúdo.
6. **Reference.** Ao navegar entre grupos, preservar a coluna de leitura e mover somente a área relevante. Se houver carregamento de Wasm, reservar tamanho e expor o estado de carregamento. A conclusão do carregamento não deve repetir a animação de entrada. Respeitar prefers-reduced-motion inclusive dentro da demonstração.

### Prova de identidade e aceite

Usar as três cenas neutras do Sample introduzidas na R29 se ainda presentes. Em leitura observar a âncora do texto, em escolha observar a origem da ação e em precisão observar a coincidência entre dedo e valor. Priorizar validação das cenas existentes antes de construir outra galeria.

- Para cada alteração registrar ID, perfil, propriedade, disparo, condição de término, caminho de cancelamento, parâmetros A/B e sinal preservado sem movimento. Observar início, 25%, 50%, 75% e repouso. Inverter a interação no início, no meio e perto do fim. Simular toque duplo rápido, perda de foco e saída da rota. Confirmar estado final, contagem de eventos, ausência de salto e estabilidade de elementos intocados.
- Testar movimento reduzido e transparência reduzida separadamente e juntos. Em movimento reduzido ir diretamente ao estado final, mantendo nome, foco, contraste, resultado e indicação estática de atividade. Em transparência reduzida manter a resposta espacial permitida sobre base sólida.
- Comparar vídeo em velocidade real e lenta, capturas de relógio lógico e medições de frame conforme o protocolo abaixo. Registrar dispositivos, SHA e limitações. Rejeitar se a versão B piorar precisão, leitura, latência ou estabilidade, mesmo que pareça mais elaborada. Se A e B forem indistinguíveis, preservar a solução mais simples. Não promover tokens, defaults ou maturidade com base nesta especificação.

## Movimento, materiais, shaders e resposta por ficha

Estes contratos fazem parte do desenho de **cada** G. Ler a linha aplicável junto da ficha. Reutilizar NousMotion, NousInteraction, SpatialMotionPhase, política óptica e implementações existentes. Os intervalos são os estudos do guia, subordinados aos tokens e ao perfil. Pressão em 70–100 ms, soltura em 140–200, switch em 180–240, seleção em 200–260, menu em 260–340, abrir painel em 300–400, fechar em 220–300. Arraste acompanha o dedo sem interpolação adicional. Ao interromper, partir do valor atual. Não deixar animação governar o dado.

| ID | Movimento e resposta | Material, shader e limite |
|---|---|---|
| G01 | Pressão local com recuo do relevo. Conectados podem redistribuir espaço sem mover o foco. | Mesma base sólida. Evitar uma sombra por segmento. |
| G02 | Reduzir elevação e recompor no cancelamento. Progresso troca conteúdo sem mudar medida. | Pigmento sólido ou mineral opaco compartilhado no primário. Texto sem filtro. |
| G03 | Animar largura e opacidade da legenda a partir do ícone, reversível. | Mesmo acabamento de G05, sem esticar textura. |
| G04 | Abrir da âncora e ordenar ações da mais próxima à mais distante sem atrasar o toque. | Ações sólidas, fundo atenuado único, sem captura recursiva. |
| G05 | Contato curto e elevação de volta. Reposicionar com IME pela mesma coordenada da estrutura. | Mineral opaco, sombra de contato. Testar silhueta sobre imagem clara e escura. |
| G06 | Pressão no fundo, símbolo estável. Alternância por troca de preenchimento. | Sem shader individual. Usar base protetora compartilhada se estiver sobre mídia. |
| G07 | Revelar indicador no destino. Pressão e marca partilham o estado, sem animar a opção intermediária. | Trilho fosco opaco. Uma camada de seleção recortada sem blur. |
| G08 | Acionar cada metade isoladamente, girar seta apenas com expansão. | Acabamento contínuo e separação nítida. Menu sólido. |
| G09 | Transição de mês coerente com direção e gesto. Revelar intervalo só entre datas escolhidas. | Papel opaco e impressão tonal, sem textura nos números. |
| G10 | Ponteiro segue o gesto, assenta no passo e confirma com um pulso opcional. | Mostrador opaco, trilha vetorial estática. Nunca refratar algarismos. |
| G11 | Ciclo indeterminado contínuo, massa estável, pausa fora de cena. | Vetor por padrão. Não criar renderizador por instância. Fallback estático com texto de atividade. |
| G12 | Interpolar apenas fração recebida. Não animar de zero outra vez na recomposição. | Trilha e progresso vetoriais sem brilho correndo sobre dados reais. |
| G13 | Marcar destino localmente. Ao mudar barra para rail, manter seleção sem voo transversal. | Frost opcional só na faixa suspensa com contraste garantido. Base sólida quando fixa. |
| G14 | Entrar pela borda lógica e seguir gesto de voltar quando suportado. | Painel sólido. Um scrim modal, nenhum na persistente. |
| G15 | Expandir largura antes de revelar legendas. Movimentar ícone o mínimo possível. | Papel ou plano tonal sem reflexos. |
| G16 | Acompanhar arraste, decidir parada com velocidade e posição. Sem retorno elástico em cadeia. | Corpo opaco. Não capturar fundo de outra janela. |
| G17 | Deslocamento lateral com recorte, reversão e manutenção do eixo vertical. | Plano sólido, divisor na persistente e sombra somente na modal. |
| G18 | Colapso proporcional à rolagem. Só trocar título onde baselines coincidirem. | Papel no repouso. Frost opcional em app bar flutuante e legível. |
| G19 | Trocar número sem pulsar continuamente. Fixar âncora durante mudança de largura. | Pigmento semântico sólido, contorno isolante quando necessário. |
| G20 | Expandir altura desde o título e girar seta no mesmo progresso. Cancelar recompõe a origem. | Papel, textura sutil opcional em uma camada. Mídia sem refração. |
| G21 | Máscara e deslocamento seguem a mesma fração. Assentar sem rebote ou parallax gratuito. | Recorte geométrico, gradiente protetor só sob texto na mídia. |
| G22 | Desenhar traço ou marca local. Sem confirmação háptica se houver cancelamento. | Contorno vetorial e preenchimento sólido. |
| G23 | Seleção com marca reservada. Remoção recolhe espaço depois de realocar foco. | Tonal opaco. Evitar cápsula de vidro por item. |
| G24 | Entrada breve de opacidade e escala discreta centrada. Foco no conteúdo disponível. | Plano sólido e scrim único. Sem Haze entre janelas. |
| G25 | Sem animação própria. Acompanhar o conteúdo ao qual pertence. | Linha sólida alinhada à grade física. |
| G26 | Reordenar por chave, animar só elementos que mudaram. Linha não vibra se o filho já confirmou. | Fundo comum de papel. Evitar shader ou blur por célula. |
| G27 | Abrir a partir da âncora medida. Fechar antes de liberar o fundo para novos gestos. | Menu opaco, separação leve. Morfismo usa recorte vetorial. |
| G28 | Alterar raio do ponto interno apenas na saída e na entrada reais. | Aro estável, pigmento sólido. |
| G29 | Expandir preservando cursor e alinhamento. Separar chegada dos resultados da abertura. | Campo opaco, resultados em plano sólido. Evitar blur na digitação. |
| G30 | Polegar segue o dedo. Pulsos discretos por passo, sem disparos em repouso. | Trilha vetorial. Acabamento tátil opcional no polegar, nunca na leitura. |
| G31 | Entrar com pequena translação e opacidade. Respeitar duração assistiva e saída da anterior. | Ink opaco, sem reflexão ou desfoque. |
| G32 | Manter a curva por perfil da M02, movimento lógico do disco e uma confirmação. | Preservar acabamento aprovado. Não adicionar iluminação animada. |
| G33 | Indicador acompanha página arrastada. Toque distante ativa o destino sem destacar vizinhos. | Tinta ou oliva sólida em plano editorial. |
| G34 | Rótulo interpola posição sem atravessar texto. Erro abre espaço sem sacudir campo. | Fundo preenchido ou contorno simples, sem efeito no cursor, texto e seleção. |
| G35 | Revelar ferramentas contextuais no mesmo eixo. Âncora de excedentes sempre estável. | Um host Frost por barra suspensa quando elegível. Controles internos sem captura própria. |
| G36 | Espera pelo gesto de intenção, aparição curta e saída ao perder contexto. | Superfície opaca, sem malha ou blur. |
| G37 | Coordenar insets, barras, FAB e snackbar na mesma transição. Não reanimar a tela inteira. | Host óptico pode residir aqui com fontes e destinos separados. Sem aplicar shader global à árvore. |

**Implementação óptica.** Separar pigmento procedural opaco de vidro com amostragem de fundo. Ver NousOpticalPolicy.kt, SpatialReferenceOptical.kt, materiais procedurais e reference-playground/src/wasmJsMain/kotlin/WebShaderBackend.kt. Usar o caminho Android RuntimeShader/AGSL somente quando suportado, testar API 29 sem ele, 31 com capacidades reais e 35 com caminho completo se disponível. Validar capacidades e preferências separadamente. Web usa RuntimeEffect/Skia onde disponível. Não assumir paridade com Haze ou GPU física. Ausência de host, fundo desconhecido, baixo contraste, transparência reduzida ou janela separada pedem vidro substituído por sólido. Redução de transparência não obriga desligar pigmento opaco estático. Em erro de compilação, ausência de suporte ou custo excessivo usar cor base. Sem novos shaders ornamentais por controle.

Compilar programa fora do frame, reaproveitar efeito imutável, invalidar pincel por tamanho, densidade, paleta e acabamento. Atualizar uniforms sem alocar bitmaps por frame. Textura presa ao objeto, escala em dp, sRGB consistente e alfa correto. Verificar ruído cintilante, degraus de gradiente, halo, recorte de borda e leitura em repouso e rolagem. Testar qualidade Full, Balanced e Opaque, tema escuro, economia e fallback forçado. Registrar backend efetivo. Comparar tempo de frame p50/p95/p99, frames atrasados e alocações com e sem efeito na mesma cena e dispositivo. Orçamentos de referência de 16,67 ms a 60 Hz e 8,33 ms a 120 Hz. Não imputar 120 Hz a emulador sem medição.

**Prova de movimento.** Gravar repouso, toque, meio da transição, término, interrupção, segundo toque e reversão, com relógio lógico e vídeo real para mudanças de movimento. Conferir contraste entre planos em frames intermediários. Respeitar animações do sistema, redução de movimento, preferência háptica e ausência de atuador. Nenhuma vibração em foco, erro de validação passivo, mudança programática ou estado desabilitado. Teste de dispatch não valida sensação física. Rodar verificações pertinentes de tools/spatial-shader-validation.sh, test_reference_shaders.py, testes de política óptica e ProceduralMaterialShaderTest conforme ambiente e mudanças.

## S · Spatial Sample primeiro

**Diagnóstico de navegação.** O launcher no AndroidManifest.xml abre ContinuousCatalogueActivity.kt, pensado para gravar a sequência inteira. A MainActivity.kt contém uma segunda experiência com seletor de aplicativos, estudos e configurações. A primeira pede que o visitante role 342 referências. A segunda mistura navegação do laboratório com navegação de produtos. Preservar esses percursos para regressão e tornar a escolha de componente o caminho natural. Base desta avaliação é o manifesto, o código e os espécimes de CI. Validar o percurso completo em execução antes de concluir.

### S1 · Um ponto de entrada

- Abrir em **Biblioteca**. Uma barra inferior com três destinos, Biblioteca, Exemplos e Laboratório. Em largura ampla usar rail, nunca rail e barra simultâneos. Ajustes de tema e acessibilidade ficam no topo, com nome acessível. Sem onboarding obrigatório, seletor de produto, estatísticas técnicas ou botão flutuante sobre a lista.
- Criar um único dono do estado de navegação. Verificar intents, testes de jornada, scripts de gravação e manifestos debug antes de mover o filtro MAIN/LAUNCHER para a experiência navegável. Preservar as duas activities acessíveis pelos caminhos necessários, um ícone apenas. Garantir entrada explícita no modo contínuo para a automação. Atualizar e testar chamadas antigas no mesmo conjunto. Não mudar assinatura ou identidade do app.
- Em 360 dp, margens de 20 dp, título editorial “Biblioteca”, busca “Buscar componentes”, um conjunto curto de filtros por função e lista agrupada com nomes humanos. Linhas de 64–80 dp com pequena amostra estática no início, nome e utilidade de até duas linhas. Reduzir margem a 16 dp em 320. Alturas flexíveis. Evitar controles interativos dentro de linhas de navegação. Mostrar conteúdo útil já no primeiro quadro.
- Mesmos seis grupos do Compose no site e no app. Ações inclui grupos, FABs, split e ferramentas. Comunicação inclui loading. Contenção inclui folhas laterais. Demais conforme tabela. Não exibir 37 itens em um carrossel horizontal. Permitir chegar a qualquer grupo sem arrastar às cegas. Em tablet, lista e detalhe lado a lado quando ambos forem legíveis.
- Busca local sem acentos, por nome em português, inglês, classe atual, nome legado e sinônimos como chave, interruptor e switch. Uma resposta por destino com indicação discreta do apelido encontrado. Exibir limpar e “Nenhum componente encontrado” com ação de restaurar filtros. Não perder consulta ao abrir um item.

### S2 · Testar um componente

- Toque na linha abre o detalhe. Topo contém voltar, nome e ajustes. Primeiro bloco mostra o controle Android verdadeiro em escala natural sobre fundo neutro com espaço para o gesto. Abaixo, variantes úteis, estado atual e “Restaurar”. Tipos indisponíveis são identificados. Não simular sucesso com um desenho.
- Mostrar opções relevantes àquela ficha. No Switch, ligado e habilitado são independentes. No Slider, valor, passos e faixa. No Menu, âncora perto da borda e abertura real. No Shader, visualizar camada de origem, acabamento, backend e fallback dentro do laboratório. Ocultar configurações de engenharia na consulta normal.
- Usar folha de ajustes para sistema/claro/escuro, escala 100/130/200%, RTL, movimento, transparência e retorno ao sistema. Exibir alterações ativas e opção de zerar. Não aplicar simulação de fonte por cima da escala real sem calcular o resultado. Mudar tema conserva foco, valor e rota.
- Voltar fecha primeiro teclado ou sobreposição conforme contexto, depois detalhe e por fim retorna ao destino anterior. Restaurar consulta, filtro, posição e item focado. Navegação de componentes demonstrados permanece confinada ao exemplo. Para uma barra de navegação ou scaffold em tela inteira ocultar a barra do Sample enquanto durar a demonstração e manter saída inequívoca.
- Movimento lista → detalhe com continuidade do título e transição curta, sem zoom do aplicativo. O gesto de retorno deve ser reversível. A redução de movimento troca o conteúdo diretamente. Evitar animação longa de cada item ao voltar.

### S3 · Exploração, evidência e aceite

- **Exemplos** abre três cenas neutras de leitura, escolha e precisão. Cada uma cabe numa linha com miniatura e objetivo. Os estudos Hub, Orbit, Folio e Lens ficam em “Estudos anteriores”, sem edição dos apps. **Laboratório** reúne materiais e shaders, movimento e interação, acessibilidade e gravação contínua. Estudos internos e telemetria de diagnóstico obedecem ao escopo debug existente.
- Preservar gravação determinística, IDs de teste, ordem legada, acesso direto, tema e paridade do TSV. Substituir textos numéricos fixos por contagem real quando a migração for aprovada. Diferenciar prévia inline de abertura real. Não carregar todo o laboratório na primeira composição. Usar chaves estáveis, estado salvo de navegação e listas preguiçosas.
- Teste obrigatório desde instalação limpa. Localizar Switch por “chave”, abrir, alternar, mudar tema, girar, voltar à busca intacta, limpar, abrir menu no canto, retornar, iniciar e sair da gravação. Meta de até dois toques de navegação para um componente visível ou seu grupo e item, excluindo digitação e rolagem. Confirmar a mesma rota com TalkBack, teclado e Voltar. Verificar 320/360/600/840 dp, paisagem, fonte grande, interrupção pelo sistema e restauração. Registrar vídeo curto do percurso, tempo até primeira interação e capturas claro/escuro das telas alteradas.

## W · Redesign da NOUS Reference

Auditoria do [HTML publicado](https://felipeolimadev.github.io/Design-System-NOUS/index.html), marca de fonte 5b496c44a736, gerador e estilos. A abertura repete navegação, dois botões, três totais, dez atalhos e aviso técnico. O valor mais útil, experimentar um componente, fica depois de decisões demais. Preservar busca, distinção entre Wasm e Android, temas, links de origem e evidência. Conferir renderização e teclado no navegador antes e depois de implementar.

### W1 · Estrutura e primeira dobra

1. Trabalhar em tools/build_reference.py, reference/style.css, reference/site.js, reference/web-components.json e módulos do playground necessários. Nunca editar apenas o HTML gerado. Verificar alterações concorrentes de Wasm e publicação antes de tocar nesses arquivos.
2. Cabeçalho enxuto com marca, busca e tema. Navegação primária em quatro destinos, Início, Componentes, Fundamentos, Desenvolver. Materiais, movimento, estilos e acessibilidade dentro de Fundamentos. Integração, qualidade, histórico e GitHub em Desenvolver ou rodapé. Laboratório acessível dentro de Componentes e no exemplo aberto. Não apagar páginas antigas.
3. Início com um título “NOUS Design System”, uma frase curta em português sobre a função da biblioteca e uma única ação de destaque “Explorar componentes”. Ao lado, um espécime interativo leve com legenda e link para a ficha. Abaixo, seis grupos funcionais e três exemplos editoriais opcionais. Sem mural de métricas, parágrafos de build ou grade de dez cartões iguais. Um único identificador experimental discreto e link para detalhes técnicos.
4. Usar tokens de papel e tinta e tipografia autorizada do NOUS. Ensaio de largura máxima 1200 dp equivalentes em CSS px, texto de leitura até 68 caracteres, margens 16/24/40 px, ritmo 8/16/24/40/64 px. Título editorial fluido de 32–52 px, títulos de seção de 24–32 px e corpo de 16 px com entrelinha 1,5. Usar rem e clamp, zoom real e fontes locais quando disponíveis. Evitar telas vazias por herói de altura fixa, vidro decorativo, sombras em cada link e bordas aninhadas.

### W2 · Catálogo e ficha

- Catálogo com busca visível, seis seções compartilhadas com o Sample, filtros opcionais de plataforma e estado em “Filtros”. Grade de uma, duas ou três colunas conforme espaço, cada item com miniatura estática, nome e uma frase. Nomes legados entram na busca e nas URLs. Um resultado para cada destino. Ordenar por tarefa e depois alfabeticamente com locale. Não usar percentuais de maturidade como título.
- Ficha começa por “Componentes / Seleção”, “Interruptor”, uma frase de uso e o controle vivo. Primeira interação sem abrir uma aba extra. Abaixo, opções de variante e estado com restaurar, seguidas de **Uso**, **Implementação** e **Acessibilidade**. Uso inclui anatomia, medidas, comportamento, exemplos adequados e inadequados. Implementação contém exemplo Kotlin mínimo compilável e copiar. Acessibilidade descreve papéis, foco, gestos alternativos e fatos verificados. Especificações completas, Figma, fonte, SHA, provas e maturidade são acessíveis sob demanda em “Detalhes técnicos”.
- Preservar deep links de abas overview, specs, guidelines, accessibility e maturity e URLs por classe antiga. Mapear alias para a ficha e abrir a variante correta. Restaurar filtro, rolagem e foco ao voltar. Manter IDs de âncora em HTML progressivo e conteúdo essencial sem JS. Todos os textos úteis em português, nomes de API sem tradução.
- Em desktop, índice lateral único com busca, grupo atual expandido e artigo estável. Se um segundo painel for necessário, reservar largura ao lado, permitir rolagem própria e limitar altura à viewport útil. Em janela estreita, abrir um único painel modal com avanço interno, voltar e fechar visíveis, foco contido, Escape e devolução à origem. Usar 100dvh com fallback, safe areas, min-width zero e overflow vertical correto. Nunca deixar o último link fora da tela.
- Carregar o runtime Wasm sob demanda na ficha ativa, sem um iframe por miniatura. Dimensão reservada evita salto. Oferecer estado carregando, mensagem de erro, tentar novamente e abrir em tela maior. Sem WebAssembly, manter documentação e alternativa estática identificada. Não chamar uma imagem de interativa. Verificar propagação de tema, RTL, redução de movimento, foco entrando e saindo do iframe, fundo sólido alternativo e erro do compilador de shaders.

### W3 · Aprovação e regressões

Validar a navegação com 320, 390, 768, 1024 e 1440 px, inclusive baixa altura, zoom 200%, teclado, leitor, toque e retorno de histórico. Abrir a última categoria, procurar classe antiga, ativar variante, abrir detalhes, copiar e voltar. Conferir ausência de scroll horizontal do documento, foco visível, links quebrados, corte do menu, anúncios repetidos e regressões de carregamento. Comparar custo e estabilidade com a página anterior. Capturar início, índice, ficha, menu aberto e falha do runtime em claro/escuro. Manter testes de site, rotas e metadados, atualizar seletores conforme contratos funcionais. Preservar automação vigente. Agrupar mudanças coerentes antes de disparos, sem build ou redeploy manual redundante. Verificar o SHA servido antes de declarar publicado.

## Integração, migração e definição de pronto

1. Após G00 priorizar S1 e a taxonomia compartilhada, S2 com G32 como prova, W1 e W2 com a mesma ficha. Em seguida intercalar as ondas G com S3 e W3. Se G00 depender de CI ou hardware, avançar nessas partes independentes. Nenhuma rodada termina só em plano quando existe implementação autorizada.
2. Estender o inventário existente com mapeamento legível por máquina de ID, grupo, nome local, aliases, variantes, disponibilidade real, componente Android, nó Figma, URL, exemplo e status. Gerar índices de site e Sample desse contrato. Separar contagem de destinos, APIs legadas, variantes e demonstrações. Verificar colisão de alias e destino órfão. Falta de API pública não impede protótipo, mas não declarar suporte onde ele inexiste.
3. Manter inicialmente o TSV e as 71 rotas. tools/validate_figma_catalogue.py, tools/build_reference.py e tools/test_reference_site.py verificam números fixos. Migrar em conjunto com manifesto versionado, validação de IDs, variantes, nós e novos testes negativos de omissão, duplicação e quebra de link. Não trocar 71 por 37 cegamente. Preservar reference/maturity.json, evidência por revisão, denominadores e histórico. Não transferir crédito por alias. Nenhum ponto de maturidade por este plano.
4. Antes de cada pacote, conferir consumidor e API/ABI no escopo disponível. Manter parâmetros nomeados, callbacks, estado externo e sobrecargas compatíveis. Testar smoke-consumer e exemplos antes de sugerir depreciação documentada com substituto. Não remover API, mestre, URL ou marcador de teste em uso sem migração e decisão compatível. Manter motores ópticos independentes de domínio. Preferir semântica e comportamento Compose nativos compatíveis com a versão fixada.
5. Aplicar AGENTS.md, COMPONENT-CONTRIBUTION, DESIGN, VALIDATION e guia. Preparar candidato Figma com Auto Layout, slots, variantes e nomes de tokens, revisar no Sample e realimentar o mestre. Se Figma indisponível, registrar pendência e prosseguir com candidato isolado e provas independentes. Nunca publicar mestre como aprovado automaticamente. Um único integrador e um commit por rodada coerente com trailer Changelog. Atualizar TODO, handoff e maturidade afetada, sem falsificar aceite nem criar uma nova branch.
6. Entregar implementação, desenho, comportamento, movimento, caminho de renderização e alternativa, testes, exemplo, documentação, migração e provas por destino. Usar matriz aplicável de claro/escuro, enabled/disabled, toque/teclado, RTL, escala ampliada, TalkBack, movimento e transparência reduzidos. Conferir API 29/31/35, hardware e web conforme recurso. Mostrar no chat imagens reais do que mudou com estado, plataforma, SHA e links de CI. Diferenciar aprovação visual, cobertura e verificação técnica. Se não houver evidência, marcar pendente e seguir parte independente.
7. “Continue” retoma a última prova, corrige falhas e avança para a maior prioridade executável. Ler apenas o delta, a ficha e suas linhas de movimento. Não repetir trabalho validado, agendar ciclos, editar consumidores, main, assinatura ou releases. Ao fechar, indicar mudanças visíveis, testes efetivos, links, pendências e próximo ID.
