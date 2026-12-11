# NOUS Organic Spatial — P0-05: gramática de família (candidata)

> **Escopo vigente (2026-12-11):** [Design System First](DESIGN-SYSTEM-FIRST.md). Desenvolver biblioteca e fixtures neutras antes do redesign de aplicativos. Referências a telas e refinamentos de Hub/Orbit/Folio/Lens abaixo são histórico de estudos e regressões; não executar trabalho específico de produto até P8-01 e nova autorização do proprietário.
    
Estado: REVIEW de especificação, não aprovação visual. Base: 0f194a077ff55291756b722cc3bdbc886a2b8760. Decisões do proprietário: [P0-03](P0-ART-DIRECTION-RESEARCH.md). A validação P0-04 continua separada. Este guia não altera tokens, APIs, apps ou defaults.

## Sete princípios verificáveis

| Princípio | Regra de composição | Evitar | Evidência de revisão |
|---|---|---|---|
| Calm Technology | Um foco primário por região; feedback local e estados explícitos. | Badges, brilho e animação simultâneos competindo pela atenção. | Identificar ação e estado em uma tela sem explicação. |
| Content First | Conteúdo ocupa o plano principal; controles seguem a tarefa, não o contorno de um card. | Card em cada linha, barras repetidas, hierarquia por containers. | Comparar o mesmo conteúdo e largura, registrando cortes e ordem de leitura. |
| Intentional Depth | Canvas e conteúdo opacos; vidro apenas sobre backdrop conhecido em camada de interação; sheets sólidos. | Vidro sobre vidro, sombras ornamentais, blur em texto. | Comparar API29/API35 e preferência de transparência reduzida. |
| Physical Intuition | Controles táteis para manipulação contínua e precisão; texto/ícone e estado acessíveis. | Dar aparência de botão a conteúdo estático, gesto secreto obrigatório. | Ajustar ISO, cancelar ou confirmar, ler valor e foco. |
| Contextual Simplicity | Mostrar ações relacionadas no local da tarefa; ações raras em contexto explícito. | Dock universal com destinos artificiais, ação primária escondida. | Abrir e fechar Link Sheet, verificar destino e retorno. |
| Visual Continuity | Animação explica origem, destino ou feedback; respeitar redução de movimento e preservar estado. | Atraso decorativo, animação de entrada em toda recomposição. | Vídeo de abertura/fechamento, retorno, interrupção e teste de estado. |
| Family Identity | Paleta paper/ink/olive/clay e tipografia editorial/técnica compartilhadas; geometria e material por papel. | Aplicar a mesma shell a todos os apps ou trocar fonte/paleta para parecer original. | Comparação cega sem logos, em claro e escuro, das quatro composições. |

## Assinatura comum e liberdade por produto

| Produto | Composição dominante | Ação característica | O que não deve ser imposto |
|---|---|---|---|
| Hub / Workspace | Plano editorial de trabalho; títulos, dados e divisórias, agrupamento pela tarefa. | Comando de tinta, feedback inline e contexto de ação. | Vidro em cards de dados, navegação de browser. |
| Orbit / Utility | Conteúdo primeiro, endereço legível, ação de encaminhamento contextual. | Link Sheet com destino, modo e confirmação explícitos. | Dock persistente quando a tarefa é apenas encaminhar; vidro no conteúdo. |
| Folio / Editorial | Biblioteca e leitura como superfícies distintas; tipografia e ritmo de leitura. | Abrir leitura, voltar à biblioteca preservando posição e seleção. | Controles instrumentais permanentes, cartões decorativos em cada linha. |
| Lens / Immersive | Visor dominante e interface instrumental; valores técnicos e estados explícitos. | Ajustar parâmetros, confirmar, capturar; controles opacos sobre backdrop imprevisível. | Glass obrigatório, serifas em valores técnicos, ações sobre o visor sem contraste. |

As quatro composições compartilham fontes, cores semânticas, símbolos, níveis de interação, foco e alvo mínimo de 48dp. Material 3 pode continuar como implementação de semântica e interação; não deve determinar automaticamente a aparência final. Não há nova paleta, fonte, raio ou duração aprovada por este documento. As políticas candidatas em SpatialArtPolicy e SpatialRolePolicy permanecem como implementação de referência, não como especificação final dos tokens.

## Living Materials — comportamento transversal

Aplicar a [especificação candidata](LIVING-MATERIALS.md) como extensão de Physical Intuition, Visual Continuity, Intentional Depth e Calm Technology. Não adicionar uma quarta direção, nem transformar toda superfície em vidro. Uma seleção contínua deve continuar legível em repouso e com movimento reduzido; expansão deve preservar origem quando possível e manter o painel sólido em outra janela. Lens mantém acabamento instrumental opaco sobre visor imprevisível. A revisão compara comportamento isolado no laboratório P0, sem aprovar estética ou física final.

## Protocolo de comparação P0-05

1. Fixar SHA, API, densidade, largura, tema, direção e conteúdo sintético. Usar as mesmas condições para cada comparação.
2. Revisar Hub, Orbit, Folio e Lens em claro/escuro, cada um na direção aprovada. Incluir estados de seleção, feedback, ação contextual e fallback quando aplicável.
3. Ocultar marcas somente na apresentação de revisão (não remover identificação acessível do app); avaliar se a composição continua coerente como família.
4. Avaliar cada princípio como Conforme / Parcial / Não conforme / Não avaliado. Anexar fixture ou vídeo, motivo e ação corretiva por produto. Não calcular média para mascarar um bloqueador.
5. Qualquer clipping de ação essencial, contraste inadequado, perda de estado, alvo inacessível ou gesto sem alternativa bloqueia a aprovação daquela composição.
6. Repetir com fonte ampliada, RTL, teclado e redução de transparência/movimento conforme aplicável. Verificar hardware real antes de afirmar desempenho ou qualidade óptica.
7. Registrar parecer do proprietário; escolhas de direção da P0-03 não equivalem a aceite final da família.

### Matriz de evidências (preencher somente após inspeção)

| Produto | Claro | Escuro | Sem logo | Jornada | Parecer |
|---|---|---|---|---|---|
| Hub | Não avaliado | Não avaliado | Não avaliado | Não avaliado | Pendente |
| Orbit | Não avaliado | Não avaliado | Não avaliado | Não avaliado | Pendente |
| Folio | Não avaliado | Não avaliado | Não avaliado | Não avaliado | Pendente |
| Lens | Não avaliado | Não avaliado | Não avaliado | Não avaliado | Pendente |

Evidência de base: [Android validation #138](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48691951089) concluída com sucesso; [emulator review #22](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48691950794) estava em execução durante a preparação. Não inferir qualidade visual de um build verde. Vídeo do emulador não é medição de GPU nem substitui avaliação em dispositivo físico.

## Continuação

- P0-04: inspecionar capturas e vídeos do SHA de origem; verificar diferenças dos perfis e a jornada de preservação de estado. Corrigir defeitos com evidência antes de fechar.
- P0-05: preencher matriz e revisar com o proprietário. Estado REVIEW de especificação até que as quatro composições tenham evidência e parecer.
- P0-06: trabalhar paleta e contraste sem mudar defaults; P0-07: centralizar tokens candidatos somente após evidência dos papéis semânticos.
- Não avançar em P1–P8, migrar consumidores, alterar main ou publicar stable/Maven com este guia.

## Revisão parcial #24 — API29 (2026-12-10)

SHA de origem: `6a4b06e6dfa9e84bad61a534ad96e55cf7b6c4f4`. [Android #141](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48697197566) passou. [Artefato API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48697197586/artifacts/16478669592): 104 capturas, 12 testes (6 por tema), 5 clipes reais. API35 ainda em execução no momento da consulta. A revisão #23 foi cancelada ao ser substituída pela #24. Não cancelar a #24 com outra alteração de código antes de coletar o resultado do API35.

Ferramenta de revisão offline: `python tools/p0-family-review.py captures /tmp/p0-family --header-px 245` (245 px inspecionados apenas para a captura 1080×2400 deste artefato; verificar novamente em outro dispositivo). Executada localmente sobre o ZIP original: 38 entradas com SHA256, 30 pares de direção; diferenças médias RGB entre 4,316 e 31,817 em escala 0–255. Nenhum par idêntico. Não é uma métrica perceptual, contraste ou golden. Pranchas removem o cabeçalho da apresentação, sem alterar capturas ou acessibilidade do aplicativo; nomes no conteúdo podem permanecer.

| Produto | Parecer preliminar claro/escuro e sem cabeçalho | Evidência comportamental e pendências |
|---|---|---|
| Hub | Editorial funcional coerente, hierarquia de dados e plano contínuo. | Seleção e limpeza da cápsula visíveis no vídeo; texto da nota continua histórico de seleção. Composer genérico, refinar hierarquia e foco. |
| Orbit | Sem dock persistente, ação contextual e seleção por regra/check; campo ainda convencional e contorno discreto. | Vídeo confirma escolha de destino, confirmação e retorno ao endereço. Sheet sólida, não morph ancorado. |
| Folio | Ritmo editorial, página e filtros reconhecíveis; dock ainda genérico. | Vídeo confirma leitura/retorno. Auditoria de código: filtro dentro do ramo biblioteca e chave de composição inclui reading; estado do filtro e scroll podem ser descartados na transição. Corrigir no sample e testar retorno. |
| Lens | Visor dominante, valores técnicos e obturador de geometria própria. | Vídeo confirma mudança ISO 100→110 e captura; painel ainda genérico, não inferir desempenho de GPU. |

As três variantes de seleção em repouso apresentam o mesmo desenho nas capturas, conforme experimento; faltam clipes específicos de A/B/C, incluindo press/cancel e movimento reduzido. Não confundir teste de seleção com validação temporal. Os vídeos existentes têm baixa frequência média de frames; não avaliam fluidez de hardware. P0-04 continua DOING até API35 e inspeção completa; P0-05 permanece REVIEW, parecer do proprietário e acessibilidade pendentes. P0-06 ainda TODO; nenhuma cor alterada.

## Complemento #24 — API35

A [revisão #24](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48697197586) passou nos dois APIs; [artefato API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48697197586/artifacts/16480925181) contém 104 capturas, 12 testes e 5 clipes. Pranchas claro/escuro inspecionadas: Hub mantém plano editorial; Orbit mantém foco no encaminhamento; Folio mantém hierarquia de leitura; Lens mantém visor e obturador. Não houve novo aceite do proprietário. O contorno do campo Orbit é pouco perceptível no claro: candidato de contraste em [P0-PALETTE-CONTRAST.md](P0-PALETTE-CONTRAST.md). Corrigida no sample a propriedade do filtro e dos estados de scroll independentes de biblioteca/leitura; testes exercitam o filtro após retorno e mudança de direção. A restauração exata de scroll ainda requer teste específico em viewport que permita rolagem. P0-05 permanece REVIEW até validação das mudanças, revisão de acessibilidade e parecer.


### Revisão #25

Os 24 testes instrumentados passaram, incluindo retorno do filtro Folio e troca de direção. Pranchas de ambos os APIs e temas inspecionadas: contorno Orbit mais visível, composição de família preservada. Scroll exato e aprovação humana ainda pendentes. Falha de gravação API35 descrita em LIVING-MATERIALS.md.

### Revisão #27 — continuidade

Pranchas claro/escuro de [API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48753112977/artifacts/16504728606) e [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48753112977/artifacts/16507530409) inspecionadas localmente. Hub mantém hierarquia de modelo/dados, mas composer inferior ainda genérico; Orbit mantém Link Sheet contextual sem dock permanente e contorno funcional; Folio mantém leitura/seleção editorial, porém dock convencional; Lens mantém visor/obturador instrumental. Sem regressão evidente nas pranchas reduzidas. Priorizar candidatos de Hub/Folio e testes de scroll exato e acessibilidade. Nenhum novo aceite humano.

### Revisão visual #28 — contrato de cor aplicado

Pranchas de quatro apps em claro/escuro dos artefatos [API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48758249820/artifacts/16510046731) e [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48758249820/artifacts/16511241795) montadas e inspecionadas localmente. Hub preserva plano de dados/editorial, composer permanece genérico; Orbit mantém campo funcional e ausência de dock; Folio mantém leitura/editorial, dock ainda convencional; Lens mantém visor/controle instrumental. Nenhuma regressão evidente nas pranchas reduzidas, sem certificação pixel a pixel. P0-05 permanece REVIEW. Não há novo aceite humano.

### Primeira extensão neutra do laboratório

O eixo Estados compara entrada, erro e indisponibilidade no mesmo plano de conteúdo, sem fluxo de produto. Content First: uma ação primária e um campo com rótulo; Calm Technology: mensagem local de erro; Intentional Depth: Porcelain/Content, sem óptica ornamental; Contextual Simplicity: confirmação habilitada só quando pertinente ao estado. Os mesmos componentes públicos são reutilizados. As três capturas por tema são candidatas à avaliação; não há novo aceite visual nem comparação de renderização executada. Continuar com outros espécimes de fundações, não com redesenho de apps.

## Protocolo vigente — fixtures neutras (Design System First)

As tabelas de produto anteriores são históricas, não requisitos de P0. A revisão agora usa o mesmo laboratório sem marcas, conteúdo sintético e estado controlado. Para cada princípio, registrar uma avaliação separada e anexar a evidência do SHA, API, tema, largura, escala e estado; ausência de uma evidência significa Não avaliado.

| Princípio | Espécime neutro existente | Verificação humana e funcional |
|---|---|---|
| Calm Technology | Estados de entrada/ação | Uma ação dominante, erro explícito, disabled reconhecível; sem competição de feedback |
| Content First | Escala editorial + densidade | Ordem de leitura, espaço útil e ação acessível sem cortar conteúdo |
| Intentional Depth | Materiais A/B/C | Fundo conhecido, fallback opaco, contraste e transparência reduzida |
| Physical Intuition | Seleção A/B/C | Toque 48dp, press/cancel, alternativa acessível |
| Contextual Simplicity | Estados + seleção | Ação contextual compreensível e estado preservado |
| Visual Continuity | Seleção A/B/C e clipes | Transições, interrupção, reduced motion; quadro estático não demonstra movimento |
| Family Identity | Geometria, tipografia e densidade | Coerência sem logo, sem exigir a mesma shell para funções diferentes |

Ferramenta: `python3 tools/p0_neutral_review.py captures review.json --sha <SHA-40> --run <RUN> --api 35 --schema optical-four`. Exige PNGs decodificáveis e relatório capture-quality vazio; registra SHA256, dimensões, pixel hashes, pares idênticos e ausências. Os esquemas baseline (36), geometry-four (38) e optical-four (40) são explícitos para não atribuir capturas antigas a uma variante nova. Igualdade em repouso das variantes de interação é esperada e não mede fluidez. O relatório não atribui notas de qualidade nem aceite. Integrado ao fluxo full após o gate de captura.

Evidência histórica verificada nesta rodada: [48859003081, API35, artefato 16563242996](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48859003081/artifacts/16563242996), SHA fbc8d421191599b3e8f09b848e7f63331c729e8b. 36/36 PNGs neutros decodificados, capture-quality vazio, 6 pares idênticos (somente variantes de interação em repouso), 12 testes de jornada e 2 de escala nos logs. Resolução 1080×2400, densidade 420, escala inicial 1.0. Não usar como prova da geometria superelipse ou da tipografia óptica atuais. P0-05 REVIEW; parecer visual neutro e revisão do SHA atual ainda necessários.
