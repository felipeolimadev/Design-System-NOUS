# NOUS Organic Spatial — TODO mestre do redesign

## R131 · Fila ativa de integração

[Roadmap I00–I10](NOUS-INTEGRATION-ROADMAP.md) e [handoff do Sol](NOUS-ASTRA-TO-SOL-HANDOFF.md). Começar em I00. A ordem de integração substitui comandos de reinício V. Preservar as evidências V e o gate V08. V00 fechada. Não promover G32 ou alterar o candidato G27 R129 antes do retorno físico. Manter a coroa aprovada da R124. G13 barra, G14 drawer, G15 rail. R130 oferece cinco testes físicos no debug. Não confundir com cinco famílias finalizadas.

## Histórico de execução V e dependências

### Fila de validação · R61 · 12/12/2026

A ordem abaixo registra as condições de validação anteriores à R131. Ler [o guia](../NOUS-Guia-GPT-Sol.md), [receitas V01–V05 e critérios](NOUS-ACABAMENTO.md), [Sample](SPATIAL-SAMPLE.md) e a ficha [G](NOUS-M3.md) da rodada. Estado inicial de planejamento. Ao retomar, atualizar esta tabela com o SHA da prova ou pendência. Uma linha pode exigir várias rodadas coerentes.

| ID | Estado | Entrega observável e dependência |
|---|---|---|
| V00 | COMPLETED | [R70 49011204149](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49011204149) verde no API 35, SHA 80503038bd8c, artefato 16632303574. APK normal, toque no ícone real, retorno preservado e 7 checkpoints. MP4 de 131,18 s, 720 × 1600 e decodificação integral. A jornada ampliada de S3 está em V06. |
| V01 | IN_PROGRESS | G32 passou repouso/pressão/cancelamento em claro/escuro na [R65](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48994341227), com mudança exclusivamente no disco e toque de margem. Os testes de teclado em G32 e retorno de foco da Biblioteca passaram nas [APIs 29/31/35 da R68](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48994941378) e no [API 35 da R66](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48994570943), respectivamente. A [R80](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49013335543) confirmou pressão confinada e cancelamento exato, mas o gate RGB falhou no glifo Lidos. R84 isolou a composição e reproduziu o delta. R90 retirou a camada extra. R114 comprovou geometria de Lidos invariável nas APIs 29 e 35, com diferenças de rasterização de até 2 e 3 níveis RGB, respectivamente. Os gates exatos continuam ativos e a [R94](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49015808796) confirmou Tab, Enter e Espaço nas APIs 29/31/35. TalkBack, RTL, temas, redução e comparação completa com M02 continuam na fila. |
| V02 | IN_PROGRESS | Matriz [R68](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48994941378) verde, capturas Full/Balanced/Minimal, claro/escuro e fonte 200%. O acabamento muda o pigmento, mas o contorno domina a silhueta em tamanho de uso. A [R85](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49014367492) passou nas APIs 29/31/35. A borda mais fina reduz o peso visual em B/C, mas Satin e direcional seguem próximos em tamanho de uso. Limite em hardware, custo e promoção continuam pendentes. |
| V03 | IN_PROGRESS | R69 integra G07 aos editores, dá nomes de uso às variantes, reduz a ênfase do reset e recolhe detalhes técnicos. R71 isola o estado por variante e reposiciona a âncora do menu ao lado do título. R77 distingue seletor e ação por rótulo persistente e seta. R92 abaixa o plano do campo, reduz o peso de seus limites e define folga de 4 dp na origem do menu. R97 dá ao G07 inline um indicador único que liga vizinhas e salta diretamente em escolhas distantes. Os overlays R92 passaram no API35. A instrumentação [R110](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49100860443) confirmou Escape e retorno do foco à âncora. Faltam os quatro cantos e IME. |
| V04 | IN_PROGRESS | R67 concentra a leitura de Precisão no dial e usa passos explícitos. A instrumentação R110 verificou gesto no dial, canto externo, extremos e reset. Faltam teclado e RTL no dial. R82 vincula o sinal G32 ao detente físico. A pele final do slider e a prova intermediária do interruptor ainda aguardam V01/V02. |
| V05 | IN_PROGRESS | R66 abre a vitrine com quatro miniaturas estáticas, prioridade de busca por nome e alias e filetes de 1 px no eixo do texto. R74 apresenta barra contínua com encaixe e conserva a tela de cada destino. R75 aplica papel rebaixado à busca compartilhada. R83 diferencia livro, páginas, instrumento e ajustes. R93 condensa o título da ficha na barra. A [R95](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49098231566) verificou ida e retorno do título a 200% no API35. R100 mede os rótulos de navegação para manter o nome inteiro a 200%. Contraste dos estados intermediários e a nova matriz adaptativa continuam na fila. |
| V06 | IN_PROGRESS | R72 coloca a marca dentro de Leitura e a seleção de Escolha na margem com estado aplicado e desfazer. R78 traz a peça para o início do Laboratório, fundos roláveis e diagnóstico sob demanda. R81 prepara um segundo vídeo com Precisão, Frost/Optical e redução. As seis imagens R72 API 35 foram inspecionadas. R86 corrige a instrumentação nativa para verificar o caminho editorial da R78. R88 coloca a peça em contexto de leitura e recolhe qualidade/fundo num único bloco. A [R89](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49014956443) entregou os dois MP4 e os 12 checkpoints. A [R101](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49099209453) gravou a receita R96. O Optical perde as franjas visíveis da R89, mas Frost ainda transmite a forma do texto escuro. R108 limita a refração à borda. Falta medir o efeito e o contraste em movimento. |
| V07 | IN_PROGRESS | R73 compartilha rótulos de variantes entre Sample e Reference. Catálogo Figma acessível para inspeção, edição pendente pelo limite do plano Starter. Comparação de cenas, desempenho e validação Web do SHA atual continuam na fila. |
| V08 | PENDING | Completar lacunas G01–G37 pela sequência NOUS-M3. Expor só editores reais. Auditar cobertura e compatibilidade. Registrar aceites externos pendentes sem tocar nos consumidores |


### Prioridade autorizada · R119 · cinco peças emblemáticas

Concentrar o refinamento artístico, sem reabrir trabalho validado, em G32 interruptor, G02 botão, G30 slider/dial, G27 menu e G13/G14 barra/rail de navegação. A sequência V continua como dependência de prova; V08 não ganha aceite antecipado. Começar pela fatia independente de V02 (botão secundário e manipulador do slider na mesma cena A/B/C); preservar os extremos M02 enquanto V01/V04 aguardam revisão. Em seguida, provar a cavidade do interruptor, a resposta do botão sem deslocar o rótulo, o instrumento com rebaixo contínuo, o menu com origem espacial e a barra com silhueta de encaixe. Em cada peça comparar em tamanho de uso, em cinza, claro/escuro, sem óptica, pressão/interrupção e redução de movimento. Não trocar uma aprovação visual por resultados de teste nem promover defaults antes de revisão. Quando um gate microscópico de rasterização continuar aberto, preservá-lo e avançar nas propostas independentes, sem ajustar tolerância.

**R120 — IN_PROGRESS (G32):** candidato de relevo separado do M02, com comparação e contrato de contraste/movimento. R119: matriz Android e web verdes, galeria apreciada pelo proprietário; seleção de acabamento padrão ainda não explicitada. R120 aguarda a execução de Device semantics and visual capture e inspeção das imagens; manter o gate de segmentos independente.

**Passagem para V08.** Antes de multiplicar o padrão, exigir implementação funcional dos caminhos V01–V06, inspeção de claro/escuro e ausência de regressão crítica conhecida na peça reutilizada. Se uma dependência externa impedir a prova, trabalhar em testes, contratos, acessibilidade, documentação e migrações independentes. Manter bloqueio localizado e candidato isolado.

## Registros anteriores e demais obrigações compatíveis

> **R60** — Sample 163.1 publicado. Sete casos da nova interface verdes na API 35 (48981497115). Revalidar o catálogo isolado após correção de descoberta Kotlin. Nenhuma promoção visual.
> **Sample · decisão de 12/12/2026 (R59).** A nova Biblioteca é a única entrada do APK distribuído. Exibir apenas fichas com demonstrações próprias, incluindo novas famílias à medida que o editor real estiver pronto. A gravação contínua, os estudos de apps e os exemplos legados ficam fora dessa interface e do APK normal. Essa decisão substitui as rotas históricas descritas abaixo. Manter as provas antigas em build isolada de revisão.

> **Movimento transversal** — aplicar [Identidade de movimento NOUS](NOUS-M3.md#identidade-de-movimento-nous) na próxima alteração de interação de cada ficha G, Sample e Reference. Usar as cenas neutras como prova. Manter a prioridade da fila vigente e os resultados já validados.

> **Execução noturna** — aplicar seção 02 do guia. Sem perguntas ou pausas entre rodadas executáveis. Registrar dependências sem assumir aceite e continuar em paralelo às esperas externas com tarefas independentes.

> **G00 · R22 — REVALIDATED.** Matriz 48909924960 em d697bf8 verde nas APIs 29/31/35; comparação de goldens e instrumentação passaram. Sem afirmar causa raiz isolada. Preservar gates e acabamento.

> **W3 · R39 — FUNCTIONAL REVIEW.** CI 48920604072 verde (Space, live region e preferência dinâmica), leitor de tela humano não certificado. Auditoria Chromium confirma Space no G32, AX apresenta botões sem checked; live region somente leitura e preferência real de movimento; nova CI pendente, leitor de tela humano não certificado.

> **W3 · R37 — FUNCTIONAL REVIEW.** CI 48919291314 verde com zoom nativo e oito capturas; leitor de tela/teclado Compose ainda pendentes. QA com zoom nativo de aba Chromium 200%, reflow e foco nos dois temas; CI pendente.

> **W3 · R30 — CANDIDATE.** Shell de runtime diferencia falha, timeout e carregamento; retry acessível e teste de recuperação real. Validação do novo Wasm pendente.

> **W3 · R25 — CANDIDATE.** Chromium estático e CI 48913365698 com Wasm e shaders passaram nas cinco larguras. Regressão Chromium da navegação funcional em cinco larguras, foco modal, aliases, histórico, último item e overflow. Ver handoff R25. Runtime, zoom real, leitor, revisão visual e publicação ainda pendentes.

> **W2 · R33/R35 — FUNCTIONAL REVIEW.** CI 48917726372 e 48918318725 verdes: três variantes G32 em 390/880 px, persistência, disabled e reset. Sem aceite visual, teclado/leitor de tela ou promoção de maturidade. Evidência R31 mostra UI ligada após toque, atributo desatualizado. Leitura de snapshot em composição e verificação de sessionStorage; CI pendente. Shaders 10/10 por tema e fallback passaram.

> **W2 · R31 — HISTÓRICO.** CI db6c607 compilou Wasm, falhou no primeiro toque G32. Diagnóstico de hit-test, frame e coordenadas; preservação de distribuição mesmo em falha. Nova prova pendente.

> **W2 · R27 — HISTÓRICO.** Editor G32 real no runtime Compose, com controles independentes, RTL, movimento, persistência e reset; gate de cliques reais e capturas pendente da CI. R27 falhou na resolução de KMP 2.4.21 antes de compilar.

> **W1/W2 · R23 — CANDIDATE.** Quatro destinos primários, início editorial, catálogo de 37 destinos e fichas funcionais derivadas do contrato; preservadas rotas legadas, maturidade e runtime. Validação Chromium, revisão visual, controles G32 especializados e W3 pendentes.

> **S1/S3 · R35 — CANDIDATE.** Preparação de foco do gravador e diagnóstico de janela/power/input, sem retry e com ambos os gates. Revalidar após R32.

> **S3 · R45 — FUNCTIONAL REVIEW.** CI 48924321019 verde, vídeo 113s e seis checkpoints; entrada explícita, sem leitor humano nem análise visual de frames. Vídeo nativo com dados limpos, checkpoints XML, tempo até busca, menu e gravador; entrada explícita, CI pendente. Rotação continua gate separado.

> **S3 · R55 — CANDIDATE.** R51 instalou APK, mas Python recusou prefixo Performing Streamed Install. Corrigida leitura de sucesso final, sem aceitar falha. Home/retorno ainda pendentes.

> **S3 · R51 — HISTÓRICO.** Instalação real sem -r e prova de interrupção Home/retorno, launcher legado confirmado pelo package manager. CI pendente.

> **S3 · R53 — CANDIDATE.** R52 não chegou ao Android: apt HTTP403 em fonte Microsoft não relacionada. FFmpeg restrito aos scopes de vídeo e fonte Ubuntu assinada; reexecutar AX.

> **S3 · R52 — CANDIDATE.** R50 matriz 7/7, foco AX recusado na primeira ação. Solicita exploração por toque na sessão temporária, exige configuração efetiva e restaura flags; nova CI necessária.

> **S3 · R50 — HISTÓRICO.** Ações e foco do provedor nativo de acessibilidade, quatro PNGs/árvores exigidos. CI pendente; TalkBack humano separado.

> **S1/S2 · R49 — FUNCTIONAL REVIEW.** CI 48926838408 verde, G02 claro/escuro, G30 revalidado; ganho de startup não medido. Leitura do TSV legado fora da abertura e somente sob demanda, loading/erro/retorno; teste real e duas capturas pendentes.

> **S2 · R48 — FUNCTIONAL REVIEW.** CI 48926109953 verde, G30 1/1 e seis PNGs íntegros. R47 falhou somente na comparação Float 120.00001; delta .0005, contagem e faixa/steps/texto exigidos. Nova CI necessária.

> **S2 · R47 — HISTÓRICO.** G30 três variantes reais, faixa, valor, intervalo e passos da precisão; seis capturas e teste pendentes.

> **S2 · R46 — FUNCTIONAL REVIEW.** CI 48924528519 verde, teclado real e retorno de foco, três PNGs inspecionados. Foco por ID no retorno por teclado e gate nativo Tab/Enter/Space/Back; CI pendente.

> **S2 · R44 — FUNCTIONAL REVIEW.** R44 states 48923537711 verde, rotação real e consulta preservadas, três PNGs íntegros. R41 perdeu estado do switch ao girar para split; estado do editor hoisted por destino na raiz e Saver explícito, gate intacto. Nova CI necessária.

> **S2/S3 · R43 — FUNCTIONAL REVIEW.** G27 1/1 verde e quatro PNGs; execução geral falhou no gate rotação antes de R44. G27 popup real na borda, seleção/tema/reset e Back nativo; quatro capturas exigidas, CI pendente.

> **S1/S2 · R42 — FUNCTIONAL REVIEW.** CI 48922406240 verde, matriz 7/7, restauração e capturas completas. R40 matriz 6/7; orientação correta, divergência de expectativa de split em 840dp. Corrige expectativa conforme regra vigente e aguarda entrega efetiva de font_scale nos testes legados; nova CI necessária.

> **S1/S2 · R41 — HISTÓRICO.** Contrato do launcher passou, rotação perdeu estado do G32; corrigir na R44. Auditoria de intents/manifestos e teste real de orientação durante detalhe; gate de launcher único e rotas explícitas. CI pendente; launcher ainda legado.

> **S1/S2 · R40 — HISTÓRICO.** R38 4/7, falhas IME 320 e orientação. Display largo natural por último, aguarda configuração da activity, fecha IME pelo controlador. CI pendente; não equivale a rotação durante uso.

> **S1/S2 · R38 — HISTÓRICO.** R36 states verde e matriz 5/7; corrige estabilização da orientação e espaço de busca/IME em altura curta, sem relaxar gates. Nova CI necessária.

> **S1/S2 · R36 — HISTÓRICO.** R34/R35 bloqueadas por chamada inexistente onNodeWith; corrigida para onNode, reexecutar ambos os scopes.

> **S1/S2 · R34 — CANDIDATE.** Matriz real de sete configurações com 28 capturas, busca/tema/estado/retorno, alvos não cortados e restauração obrigatória de configurações. CI pendente; launcher preservado.

> **S1/S2 · R28 — HISTÓRICO.** R26 LibraryJourneyTest verde, quatro PNGs completos; recorder falha em busca de texto apesar de nó visível na árvore. DFS nativa e evidência de entrada/retorno obrigatória; CI pendente.

> **S1/S2 · R26 — HISTÓRICO.** R24 falhou na abertura da gravação; captura escura cortada pelo IME. Teste nativo separado do relógio Compose, diagnóstico real e gate de altura de bitmap. Nova CI necessária; launcher preservado.

> **S1/S2 · R24 — HISTÓRICO.** R22 compilou e percorreu busca, alternância, tema, recriação e retorno; falhou ao consultar a raiz Compose da activity anterior depois de abrir a gravação. Quatro PNGs recuperados; detalhe claro com IME ainda visível. R24 fecha teclado na navegação, elimina título duplicado e testa a gravação por lifecycle e árvore de acessibilidade reais. Nova CI necessária; launcher legado preservado.

> **S3 · R32 — FUNCTIONAL REVIEW.** SampleLaboratoryTest verde, 8 PNGs completos inspecionados; falha geral R32 pelo foco inicial do gravador, a corrigir. Índice de laboratório, materiais reais, estudos A/B/C e acessibilidade sob demanda; oito novas capturas e percurso pendentes.

> **S3 · R29 — FUNCTIONAL REVIEW.** CI 48915650013 verde, 8 PNGs completos inspecionados; sem aceite visual/adaptativo. Três cenas neutras interativas, navegação e estados preservados; oito capturas exigidas pela instrumentação. Laboratório dedicado e validação visual/adaptativa pendentes.

> **G25 · R56 — CANDIDATE.** Gate de seis capturas, pigmento e espessura real, recuos RTL/LTR, vertical e ausência de ação/foco. CI pendente, 1x separado/Wasm/Figma/aceite pendentes.

> **G25 · R54 — CANDIDATE.** Divisores Android, ficha Sample e Reference explícita; pendem instrumentação, capturas, RTL, densidades, Wasm, Figma e aceite.

> **Fila vigente pós-R19 · [NOUS-M3](NOUS-M3.md)** — G00 revalidado em d697bf8 (causa raiz ainda não isolada). Em seguida S1–S3 e W1–W3 com G32 como percurso de prova e ondas G01–G37. Criar os dez destinos ausentes, completar os demais e aplicar a matriz de movimento e materiais. A fila é transversal às tarefas históricas. As 165 tarefas abaixo são a linha de base original, sem recontagem automática. Nenhuma entrega deste plano está marcada como concluída.

> **Documento de execução, não uma declaração de conclusão.** Este é o backlog oficial proposto para a branch `experiment/organic-spatial`. Nenhuma tarefa de refinamento é considerada concluída só porque existe um protótipo. A aprovação do conceito autoriza explorar o redesign, não alterar a main, publicar uma versão estável ou migrar os aplicativos automaticamente.

| Controle | Valor |
|---|---|
| Branch de trabalho | `experiment/organic-spatial` |
| Baseline da auditoria | [`5e84105728b6`](https://github.com/felipeolimadev/Design-System-NOUS/commit/5e84105728b6b8aaa7a777273a28564a9d2e48cc) |
| APK de referência | [Spatial Sample experimental #68.1](https://github.com/felipeolimadev/Design-System-NOUS/releases/tag/spatial-sample-ci-68-1) |
| Build de origem do APK | [Android validation #68](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48454679351) |
| Publicação da amostra | [Workflow aprovado](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48455701746) |
| Figma | [NOUS Design System — Foundations 2.0](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX) |
| Total de tarefas abertas | **165** |
| Alvo | Android API 29+, Compose, Maven privado existente |
| Política | Opt-in, preservar defaults, APIs e funcionalidades; review humano antes de release/migração |

> **Direção e continuidade:** [Guia mestre NOUS](../NOUS-Guia-GPT-Sol.md) · [Registro de continuidade M01/M02](ORGANIC-SPATIAL-HANDOFF.md). Consulte os critérios e dependências do guia antes de alterar tarefas; este TODO preserva os estados históricos e atuais por ID.

**M02 — integração experimental (R19):** [aceite visual explícito do candidato 0d86053](reviews/M02-switch-preview.md), Android 29/31/35 (51 casos instrumentados e nove unitários), 27 capturas e Wasm aprovado. Patch exato incorporado à biblioteca experimental; validação canônica, Figma, movimento real e dispositivo físico pendentes. M01 permanece em revisão independente. Nenhum ID fechado por inferência.

## 0.0 — Design System First (decisão vigente, 2026-12-11)

[Política de execução independente da biblioteca](DESIGN-SYSTEM-FIRST.md). Concluir e obter aprovação do Design System antes de redesenhar Hub, Orbit, Folio, Lens ou outros apps. As referências de produto abaixo são históricas; demos existentes ficam congeladas como fixtures de regressão. Trabalhar com exemplos neutros e reutilizáveis. Não refinar telas ou mockups de produto durante P0–P7.

**Tarefas adiadas, sem marcar DONE:** P4-13–17, P5-02, P5-09–12, P6-05 (11 tarefas). Retomar somente depois de P8-01 e autorização expressa para design de produto. IDs, implementações propostas e evidências anteriores são preservados. Gates e dependências da biblioteca foram desacoplados desses itens; padrões genéricos e cobertura de testes não foram removidos. O total de IDs do backlog permanece inalterado. A política P0-first permanece.

## 0.1 — Visão, escopo e referências visuais

**Organic Spatial** une Editorial Design (hierarquia editorial e tipografia), Neo-skeuomorphism (materialidade e manipulação física), Spatial UI (profundidade com significado), Floating UI, Deconstructed Toolbars, Content-first UI, Contextual UI e Morphing UI. Não é um clone do iOS, Material You, ChatGPT, Gemini ou Muse. A identidade surge da consistência, não de efeitos acumulados. O conteúdo é o protagonista; os controles se agrupam conforme a tarefa; o movimento informa continuidade. A biblioteca oferece ferramentas, não impõe a mesma shell a todos os apps.

![Gramática da identidade, materiais e geometria](organic-spatial-assets/01-identity.svg)

![Arquitetura em camadas e comparação de layouts](organic-spatial-assets/02-architecture.svg)

![Controles modernos e continuidade de movimento](organic-spatial-assets/03-components-motion.svg)

**Sobre as imagens:** as ilustrações SVG anexadas são esquemas conceituais originais, recriados a partir dos estudos apresentados na conversa; não são capturas Android nem reprodução das imagens de terceiros pesquisadas anteriormente. As imagens externas exatas dos painéis de inspiração não estavam disponíveis como arquivos com origem e licença verificáveis. Não anexar assets de terceiros sem rastreabilidade. O Figma contém os mockups editáveis já criados; usar links abaixo, corrigir clipping antes de exportar screenshots para referências aprovadas.

| App | Light | Dark | Identidade |
|---|---|---|---|
| NOUS Hub | [Frame](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=3-42) | [Frame](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=3-293) | Intelligence — editorial, workspace, dados técnicos |
| Orbit | [Frame](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=3-106) | [Frame](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=3-357) | Exploration — conteúdo, toolbar, composer e navegação |
| Folio | [Frame](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=3-165) | [Frame](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=3-416) | Knowledge — biblioteca editorial, leitura e seleção |
| Lens | [Frame](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=3-243) | [Frame](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=3-494) | Precision — visor e controles físicos |

### Regras invioláveis

- Não alterar lógica de negócio, permissões, dados do usuário, pipeline de câmera, IA, browser ou importação como parte de uma mudança visual. O sample usa dados sintéticos e não solicita acesso à câmera ou serviços externos.
- Legacy `NousTheme` e `NousProductTheme` continuam compatíveis; novas APIs são opt-in. Não expor tipos Haze nas assinaturas públicas. Preferir primitivas M3/Compose para semântica, foco, toque e comportamento; aparência deve ser NOUS.
- Não aumentar minSdk 29, trocar coordenada Maven ou introduzir dependência local nos consumidores. Usar package remoto exato e sincronizar antes de build; sample dentro da biblioteca pode usar project(":designsystem").
- Não usar cores, shapes, spacing, motion ou fontes arbitrárias nos consumidores. Tokens são a fonte de verdade. Não duplicar componente existente só para mudar a estética.
- Vidro pertence à camada de interação. Texto e conteúdo opacos, menus/modais separados sólidos; fallback opaco quando sem host, sem suporte, preferência de transparência reduzida ou contraste desconhecido. Não amostrar a própria superfície.
- Não usar gesto secreto, cor ou animação como única forma de comunicar estado/ação. Touch targets >=48dp, labels localizados, contraste, TalkBack, fonte ampliada e back previsível.
- Não prometer efeito óptico idêntico em Figma e Android; não chamar frame clock de GPU time. Compile/assemble não significa teste em dispositivo. Não aprovar visual em nome do proprietário.
- Não publicar fora dos escopos autorizados; private prerelease do sample é distinta de versão estável e de Maven. Não mexer em credenciais, signing de consumidores ou visibilidade do repo.
- Verificar SHA e atualizações concorrentes antes de cada mudança; commits por fatia revisável, sem force push ou overwrite de trabalho alheio. Não remover gates para obter verde.

### Living Materials — evolução transversal aprovada para estudo

[Especificação de integração e mapeamento ao backlog](LIVING-MATERIALS.md). Incorporar comportamento físico, indicador contínuo, expansão ancorada, agrupamento, busca contextual e validação ao Organic Spatial sem uma quarta direção, nova biblioteca ou mudança de defaults. A primeira fatia é um estudo P0 no sample; as demais seguem os IDs existentes de P1–P7 **somente após o gate P0**. Nenhuma tarefa adicional é marcada concluída, e as quatro direções aprovadas permanecem intactas.

## 0.2 — Situação inicial verificada

| Área | Evidência presente | Limite conhecido / próximo trabalho |
|---|---|---|
| Fundamentos | OrganicSpatialTheme, SpatialDirection, SpatialGeometry, SpatialMaterial, SpatialLayer, SpatialEditorialHeader e SpatialMetadata | Directions são inicialmente contextuais, pouco diferenciadas; tokens e linguagem precisam refinamento |
| Material | SpatialSurface, NousGlassHost, Haze, política Full/Balanced/Opaque | Paper/Porcelain/Graphite/Mineral principalmente cores/contornos; estimativa de backdrop não é contraste GPU real |
| Navegação | SpatialSplitBar, SpatialDock, SpatialContextCapsule, SpatialScaffold, SpatialDetentSheet | Overflow, âncora real, scroll, adaptação e foco ainda precisam revisão |
| Interação | SpatialMorphMenu, animateContentSize, motion specs, haptics, SpatialPrecisionDial/Slider | Não é motor completo de shared bounds/morph; detents, gestos e states precisam testes |
| Conteúdo | SpatialEditorialGrid, componentes legados de input, status e lista | Famílias modernas e padrão completo de telas pendentes |
| Sample | spatial-sample, 5 ambientes de demo, build #68 aprovada, release privada #68.1 publicada | Interação simulada, revisão física e versão 2.0 pendentes |
| Figma | 8 mockups, 3 coleções de variáveis, 6 componentes principais | Títulos/alturas e bottom controls com clipping na revisão inicial; tentativa de correção bloqueada pelo limite de chamadas Starter |
| Quality | CI, testes de dial, guard/lint, infraestrutura de device validation, benchmark opt-in | Última CI verde não prova acessibilidade, real GPU ou regressão visual do novo sistema |
| Apps | Nenhum consumidor migrado para Organic Spatial | Não realizar mudanças nos quatro repos sem autorização de migração |

Referências internas: [AGENTS](../AGENTS.md), [Design](DESIGN.md), [Componentes](COMPONENTS.md), [Organic Spatial inicial](ORGANIC-SPATIAL.md), [Sample](SPATIAL-SAMPLE.md), [Roadmap 2.0](ROADMAP-2.0.md), [Validação](VALIDATION.md), [CI cache](CI-CACHE.md). O backlog complementa esses documentos, não revoga as regras de aprovação. O documento inicial que dizia "no release" foi escrito antes da pré-release experimental #68.1; a exceção autorizada foi só a entrega privada do sample, não publicação de library.

## 0.3 — Como executar este TODO

**Prioridade:** A = crítica/necessária para avanço ou aprovação; B = importante; C = refinamento que pode ser adiado mediante decisão registrada. **Situação inicial:** B = existe uma base/protótipo (não concluído); D = desenvolver; X = bloqueio externo conhecido. Todas as caixas abaixo começam abertas porque são tarefas de evolução. Ao trabalhar, usar estados `TODO`, `DOING`, `BLOCKED`, `REVIEW`, `DONE` no registro, marcando a checkbox exclusivamente quando a definição de pronto é atendida.

Para cada ID, agente registra: branch/SHA de base, owner/agent, arquivos previstos, dependências, decisão de API, mudanças realizadas, testes executados e resultado, links dos runs/fixtures/mockups, revisão visual, risco/rollback e pendências. Se falhar, coletar logs, buscar causa, corrigir, testar novamente e só escalar bloqueio que realmente exige acesso/decisão humana. Não parar na primeira falha. Não marcar tarefa completa se a etapa obrigatória estiver bloqueada.

### Definition of done universal

1. Leu AGENTS e contribuição; inventariou API existente; não criou duplicata ou lógica de produto na biblioteca.
2. Implementação/artefato corresponde ao escopo e está versionado na branch correta, com API e estado documentados.
3. Testes específicos e CI relevantes executados com sucesso no SHA declarado; falhas não foram desabilitadas ou ignoradas.
4. Exemplo em catálogo/sample, visual light/dark e estados relevantes; acessibilidade, fonte ampliada, RTL e fallback contemplados quando aplicáveis.
5. Evidência anexada (link real, screenshot própria, trace, relatório); limitação explícita; revisão/aceite humano onde requerido.
6. Changelog/guia de migração atualizado quando necessário; sem merge, release estável ou migração não autorizados.

### Ordem, paralelismo e dependências

As fases são agrupamentos de trabalho, não uma cadeia estritamente serial. Dependências por ID abaixo governam a ordem. Gates finais podem depender de trabalho posterior (por exemplo, materiais dependem de benchmarks P7; iniciar P7-07 quando fixtures estiverem disponíveis). Não usar o gate final de uma fase como dependência de todos os itens da fase seguinte; evitar deadlock. Investigações e especificações podem ocorrer em paralelo; integração de alterações concorrentes no mesmo arquivo deve ser serializada. Verificar ciclos de dependências e desdobrar tarefas em investigação, fixture e validação quando necessário.

| Frente de trabalho | Pode avançar em paralelo | Sincronização |
|---|---|---|
| Design/foundations | P0 e auditoria P5-01/P5-02, inventário P4 | P0-07/P0-10 antes de componentes finais |
| Material/motion | P1 resolver/fixtures, P3 tokens/acessibilidade | Revisar P1/P3 juntos nos controles |
| Componentes | Famílias P2 por arquivos/API owners | P2-01 e APIs compartilhadas primeiro |
| Arquitetura | P4 scaffold, insets, layout, protótipos | Navegação/overlays antes de telas |
| Figma | P5 foundations, correção, mockups | Usar tokens/decisões aprováveis; não bloquear código por rate limit |
| Sample/QA | P6 refactor, P7 testes, fixtures e perf | Executar continuamente; review final por SHA |
| Migração | Só P8 planejamento autorizado, sem alterações reais | Gates humanos + CI + dispositivos antes de merge |

### Resumo por fase

| Fase | Tarefas | Meta |
|---|---:|---|
| [P0 — Refinamento artístico e fundações](#p0) | 16 | Transformar a direção conceitual em regras mensuráveis, uma identidade reconhecível e tokens de produção, sem trocar a paleta aprovada por acidente. |
| [P1 — Material Engine](#p1) | 17 | Criar uma linguagem sensorial com seis materiais verdadeiramente distintos, previsíveis e performáticos, incluindo fallback opaco. |
| [P2 — Component Library](#p2) | 40 | Completar e redesenhar todos os elementos visuais reutilizáveis, com APIs previsíveis, variantes, estados e semântica. |
| [P3 — Motion Engine e feedback tátil](#p3) | 13 | Fazer o movimento comunicar continuidade, transformação e mudança de contexto, sem atraso artificial ou dependência de animação. |
| [P4 — Screen Architecture e experiência dos apps](#p4) | 18 | Definir padrões completos de telas, adaptação e fluxos sem substituir a lógica dos aplicativos. |
| [P5 — Figma Library, mockups e documentação visual](#p5) | 15 | Construir fonte visual editável, consistente com tokens e APIs, e corrigir os mockups existentes sem confundir representação estática com resultado real. |
| [P6 — NOUS Spatial Sample 2.0 e ferramentas de revisão](#p6) | 14 | Fazer do sample um laboratório utilizável, realista, reproduzível e fácil de instalar, sem acesso a dados/serviços reais. |
| [P7 — Quality Assurance, acessibilidade, desempenho e governança](#p7) | 18 | Validar o design system como software e como experiência, com evidência reproduzível e gates de qualidade. |
| [P8 — Integração, publicação e migração gradual](#p8) | 14 | Somente depois da aprovação, liberar o novo visual por etapas, com rollback e preservação de funcionalidade. |

## 0.4 — Registro de progresso

**Decisão do proprietário (2026-12-10):** concluir P0 antes de avançar em novas funcionalidades de P1–P8. Preservar as implementações antecipadas já validadas; corrigir apenas regressões e executar QA necessário ao P0. Publicar o APK original do Spatial Sample após artefato e build bem-sucedidos como pré-release experimental com checksum, assinatura e proveniência; manter a proteção de visibilidade (repo público exige opt-in explícito `NOUS_SPATIAL_ALLOW_PUBLIC_RELEASES=true`). Ver [política do sample](SPATIAL-SAMPLE.md). Não confundir distribuição para testes com aprovação visual ou publicação estável.

**Revisão P0:** 8 tarefas parcialmente desenvolvidas (P0-01, 04, 06, 07, 08, 09, 10, 13), 7 pendentes (02, 03, 05, 11, 12, 14, 15), gate final P0-16 pendente. Nenhuma caixa marcada sem evidência completa. Próxima ordem: concluir inventário/auditoria; matriz comparável de direções em emulador; identidade e tokens; tipografia/geometria/composição/densidade; iconografia e conteúdo; aprovação final. P0-07 tem infraestrutura DTCG legada, mas os novos tokens espaciais não estão integralmente migrados.


| ID | Estado | Responsável | Commit / PR | CI / teste / imagem | Pendência / aprovação |
|---|---|---|---|---|---|
| P0-01 | TODO | — | — | — | Fixar e documentar baseline |
| P5-02 | BLOCKED inicial | — | — | [Figma](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX) | Verificar disponibilidade de chamadas Starter; corrigir clipping |

| P0-03 | DONE (estudo e seleção experimental) | Proprietário + agente | 18c7652 (evidência) | [192 capturas e matriz](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48661368950), [rubrica e decisão](P0-ART-DIRECTION-RESEARCH.md) | 2026-12-10: Hub editorial funcional; Orbit Spatial contextual Link Sheet; Folio editorial imersivo; Lens tátil instrumental; combinar por função. Reduzir semelhança com Material You. |

| P0-04 | DOING (validação) | Agente | Política por camada/perfil + Living Materials | [#29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48763472454) concluída com sucesso no SHA fbccbf954c0b; Android [#150](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48765183778) aprovado no baseline de governança | Comparar host e conteúdo dos clipes quando necessário; validação determinística, acessibilidade e hardware pendentes. Priorizar espécimes neutros. |

| P0-05 | REVIEW | Agente | [Gramática de família](P0-FAMILY-IDENTITY.md) | Estudos históricos preservados; primeiro espécime neutro de estados de entrada/ação integrado ao laboratório P0 | Revisar pranchas novas e invariantes, ampliar exemplos e obter parecer. Refinamentos de produtos adiados. |

| P0-06 | DOING | Agente | [Auditoria de contraste](P0-PALETTE-CONTRAST.md) | Contrato de 48 roles existente; acrescentadas três variantes neutras de entrada/ação e teste instrumentado de foco, edição e habilitação | Nova CI e inspeção de pixels, foco visual, fallback, variações minerais e aprovação pendentes. |

Adicionar registros conforme execução. O registro é evidência, não substitui a checkbox. Não inventar porcentagens de progresso: contar tarefas realmente concluídas / total e gates aprovados, sempre separado de maturidade visual.


<a id="p0"></a>

## P0 — Refinamento artístico e fundações

**Objetivo:** Transformar a direção conceitual em regras mensuráveis, uma identidade reconhecível e tokens de produção, sem trocar a paleta aprovada por acidente.

**Living Materials (integração de pesquisa e estudo):** referência registrada em [LIVING-MATERIALS.md](LIVING-MATERIALS.md); novo fator de interação A/B/C no laboratório P0, com teste de seleção e captura por variante. Evidência da revisão nova pendente. A execução avançada fica mapeada aos IDs existentes; P0-04/P0-05 não foram encerradas.

**Evidência P0-01/02:** [auditoria, inventário e protocolo de estudos](P0-FOUNDATIONS-AUDIT.md). Os quatro repositórios foram lidos em SHAs fixos; nenhuma alteração nos consumidores. P0-03 concluída como estudo e escolha experimental (não aprovação final visual), P0-04/P0-05 em refinamento; demais gates permanecem abertos.

**Gate de aceite:** Três direções comparáveis, em claro/escuro; tokens gerados e testados; aprovação explícita do proprietário sobre composições, paleta e tipografia.

- [x] **P0-01 · Inventariar a linha de base** — Prioridade A · Base: protótipo/refinamento · Depende de: —
  - **Implementar:** Fixar o SHA base, extrair inventário de APIs e telas do sample #68.1, comparar Organic Editorial 2.0 com Organic Spatial. Registrar capturas e builds com SHA, aparelho, tema, densidade e versão; não reutilizar screenshots como golden aprovado.
  - **Aceite e evidência:** Mapa API → arquivo → tela → cobertura → lacuna; evidência do SHA; registro dos workflows e pré-release.
- [x] **P0-02 · Auditoria dos quatro apps** — Prioridade A · Base: a desenvolver · Depende de: P0-01
  - **Implementar:** Ler os repositórios dos consumidores em SHAs explícitos, levantar rotas, ações principais, ações raras, hierarquia, estados de rede/erro e áreas imersivas. Distinguir componentes compartilháveis de lógica de negócio. Não editar consumidores.
  - **Aceite e evidência:** Inventário por fluxo, com captura ou referência ao código, problemas observados e prioridade; sem inventar recursos.
- [x] **P0-03 · Criar três estudos equivalentes** — Prioridade A · Base: a desenvolver · Depende de: P0-01
  - **Implementar:** Produzir Editorial dominante, Spatial dominante e Tactile dominante para o mesmo conteúdo e largura, em claro e escuro. Controlar variáveis: primeiro materiais, depois formas, tipografia e densidade; não trocar tudo de uma vez.
  - **Aceite e evidência:** Comparação lado a lado de 4 apps + galeria, rubricada por identidade, clareza, conforto e velocidade percebida; usuário escolhe equilíbrio.
- [ ] **P0-04 · Tornar SpatialDirection funcional** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-03
  - **Implementar:** Hoje Editorial/Spatial/Tactile entram em LocalSpatialDirection, mas não mudam substancialmente a interface. Criar perfil imutável resolvido por direção + perfil do produto; variar espaçamento, tratamento de títulos, elevação, material recomendado e parâmetros de movimento, sem sacrificar legibilidade.
  - **Aceite e evidência:** Snapshots demonstram diferenças reais em cada direção; teste unitário de resolução de todos os pares; mudar direção mantém dados e navegação.
- [ ] **P0-05 · Definir identidade de família** — Prioridade A · Base: a desenvolver · Depende de: P0-03
  - **Implementar:** Especificar os sete princípios Calm Technology, Content First, Intentional Depth, Physical Intuition, Contextual Simplicity, Visual Continuity, Family Identity como invariantes universais da biblioteca, com liberdade de composição por função. Preservar estudos de família anteriores como referência histórica.
  - **Aceite e evidência:** Guia com exemplos neutros do que fazer e evitar, comparações sem logo em fixtures reutilizáveis; critérios verificáveis e parecer humano. Não exige redesenhar os quatro apps.
- [ ] **P0-06 · Paleta e contraste** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-03
  - **Implementar:** Manter paper/ink/olive/clay atuais como controle. Explorar variações minerais sem alterar defaults; especificar roles de canvas/surface/muted/ink/secondary/border/selection, on-colors, semantic statuses, scrims e inversos; mapear M3 sem herdar cores não definidas.
  - **Aceite e evidência:** Todos os pares relevantes claros/escuros medidos; texto normal >=4.5:1, grande >=3:1 quando aplicável, limites e ícones funcionais >=3:1; exceções documentadas.
- [ ] **P0-07 · Tokens DTCG e geração** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-06
  - **Implementar:** Estender tokens/nous.tokens.json com namespaces experimentais (primitive, semantic, component), referências por alias, material/motion/geometry/density roles; preservar gerador e saída anterior. Usar tipagem e unidades explícitas; não duplicar hex nos consumidores.
  - **Aceite e evidência:** generate_tokens.py --check verde; testes de aliases, ciclos e tipos; diff de tokens legível; Kotlin e Figma mapeáveis.
- [ ] **P0-08 · Tipografia editorial** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-03
  - **Implementar:** Ajustar escala Source Serif 4/Manrope, peso, tracking, line-height, headline/display, deck, leitura, legenda e metadados; evitar serifas em controles pequenos. Não forçar caixa alta ou tracking em idiomas sem sentido. Manter licenças OFL e fallback de glifos.
  - **Aceite e evidência:** Catálogo tipográfico claro/escuro com PT-BR/EN, numerais e textos longos; teste 100–200% e fonte do sistema; nenhum corte.
- [ ] **P0-09 · Tipografia técnica** — Prioridade B · Base: protótipo/refinamento · Depende de: P0-08
  - **Implementar:** Manter monoespaçada atual como baseline; comparar fonte licenciada (p.ex. Roboto Mono, só após verificar licença) com fonte do sistema, alinhamento decimal/tabular e sinais; definir quando NÃO usar mono.
  - **Aceite e evidência:** ISO, EV, tempo, armazenamento, percentuais e valores negativos alinhados; licenças/proveniência; não ampliar o APK sem medir.
- [ ] **P0-10 · Geometria semântica** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-03
  - **Implementar:** Refinar SpatialGeometry: conteúdo compacto, painéis, cápsulas, cantos assimétricos seletivos, curvas contínuas quando viáveis, relações de raios aninhados; considerar RTL e tamanho variável. Não impor squircle em todos os elementos.
  - **Aceite e evidência:** Prancha de formas em tamanhos reais; testes de clipping/outline/RTL; geometria usada por roles e não magic numbers.
- [ ] **P0-11 · Gramática de composição** — Prioridade B · Base: a desenvolver · Depende de: P0-10
  - **Implementar:** Definir margens, alinhamento de texto, baseline, espaçamento interno/externo e proporções de módulos; adotar listas com divisórias e espaços quando cards não agregarem. Evitar bento por decoração.
  - **Aceite e evidência:** Três páginas antes/depois com ritmo consistente; layouts em 320/360/390/600/840dp sem overflow.
- [ ] **P0-12 · Densidade e ergonomia** — Prioridade B · Base: a desenvolver · Depende de: P0-11
  - **Implementar:** Criar densidades confortável, compacta e imersiva como políticas, não escala global; manter alvos >=48dp e áreas alcançáveis; títulos e ações primárias respeitam espaço do teclado.
  - **Aceite e evidência:** Testes de densidade e fonte ampliada; compacta não reduz alvo; modo imersivo sempre tem saída.
- [ ] **P0-13 · Gramática de ícones** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-10
  - **Implementar:** Auditar NousSymbols e NousIcons; definir grid 24dp, stroke, terminais, preenchimento de seleção, peso óptico e alinhamento. Priorizar navegação, comandos, câmera, biblioteca e estados; usar símbolos originais, sem cópia de marca.
  - **Aceite e evidência:** Catálogo com nomes, tamanho, pares selecionado/não selecionado e previews em 16/20/24/32dp; licenças para qualquer asset externo.
- [ ] **P0-14 · Expandir iconografia** — Prioridade B · Base: a desenvolver · Depende de: P0-13
  - **Implementar:** Desenhar conjunto inicial coerente: voltar/avançar, menu, mais, pesquisa, favoritos, link, compartilhar, editar, importar, apagar, câmera, foco, flash, configurações, info, warning, erro, sucesso, sincronizar. Considerar auto-mirror apenas quando direção semântica exige.
  - **Aceite e evidência:** SVG ou ImageVector versionado e testes de dimensões; labels fornecidos por caller; aliases antigos permanecem funcionando.
- [ ] **P0-15 · Direção de arte para conteúdo** — Prioridade B · Base: a desenvolver · Depende de: P0-03
  - **Implementar:** Definir tratamento de ilustrações, thumbnails, placeholders, empty states, mídia real e crops; preferir imagens com propósito, não stock genérico; definir licenças e política de armazenamento.
  - **Aceite e evidência:** Kit de exemplos genéricos por tipo de conteúdo, com fonte e licença; placeholder não parece dado real; leitura não depende de imagem. Não criar kit por app nesta etapa.
- [ ] **P0-16 · Gate de aprovação visual** — Prioridade A · Base: a desenvolver · Depende de: P0-03,P0-04,P0-05,P0-06,P0-07,P0-08,P0-09,P0-10,P0-11,P0-12,P0-13,P0-14,P0-15
  - **Implementar:** Apresentar comparação das três dimensões em espécimes neutros; registrar paleta, tipografia, geometria, iconografia e regras de composição escolhidas, justificativas e itens rejeitados. Não aprovar em nome do usuário. As direções por app anteriores permanecem referência de migração futura.
  - **Aceite e evidência:** Arquivo de decisão com data, links, SHA e confirmação explícita; sem merge de defaults antes do aceite.

<a id="p1"></a>

## P1 — Material Engine

**Objetivo:** Criar uma linguagem sensorial com seis materiais verdadeiramente distintos, previsíveis e performáticos, incluindo fallback opaco.

**Gate de aceite:** Materiais visualmente distintos, política de contraste testada, fallback API29 seguro, revisão real no Poco X8 Pro e um aparelho de menor desempenho.

- [ ] **P1-01 · Modelo de materiais** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-06,P0-07
  - **Implementar:** Evoluir SpatialMaterial/SpatialSurface e NousOpticalProfile sem quebrar APIs. Definir resolver puro por material, camada, direção, tema, estado, qualidade, iluminação e backdrop; separar decoração, contentColor, elevação e optical settings.
  - **Aceite e evidência:** Tabela de combinações e teste unitário de resolução; API não expõe Haze; nenhum material depende de cor hardcoded fora de tokens.
- [ ] **P1-02 · Paper** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-01
  - **Implementar:** Diferenciar Paper de Porcelain: canvas opaco com leitura longa, baixa reflexão, zero elevação padrão e grão opcional extremamente discreto. Evitar textura sob texto que diminua contraste.
  - **Aceite e evidência:** Leitor e fundo em ambos os temas; captura com textura off/on; contraste e desempenho comparados.
- [ ] **P1-03 · Porcelain** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-01
  - **Implementar:** Criar superfície fosca de controles e painéis, borde suave, relevo sutil e estados pressed/focused/disabled; distinguir da superfície de conteúdo. Testar sombra direcional sem efeito plástico exagerado.
  - **Aceite e evidência:** Controles lado a lado com Paper/Graphite; estados claros/escuros e foco reconhecível; sem recortes.
- [ ] **P1-04 · Frost** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-01
  - **Implementar:** Calibrar desfoque, véu, tint, rim, saturação e difusão para navegação; expor somente presets semânticos. Comparar Haze Quality/Balanced e fallback; evitar blur de regiões de texto desnecessárias.
  - **Aceite e evidência:** Scroll de texto, foto clara/escura, fundo animado e gradiente; teste em API33+ real, sem sampling recursivo.
- [ ] **P1-05 · Optical** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-01
  - **Implementar:** Ajustar perfil transparente para visor/mídia: refração e borda controladas, legibilidade garantida; unknown backdrop → opaco. Definir quando Frost é preferível.
  - **Aceite e evidência:** Vídeo/preview sintético e foto com fundos extremos; opt-out de transparência funciona; sem prometer efeito sobre SurfaceView não amostrado.
- [ ] **P1-06 · Graphite** — Prioridade B · Base: protótipo/refinamento · Depende de: P1-01
  - **Implementar:** Criar tratamento técnico opaco para instrumentos, escala e botão, com contrastes em claro/escuro; evitar usar a paleta global de texto clara sobre fundo escuro inadvertidamente.
  - **Aceite e evidência:** Lens e controles técnicos legíveis; tests de LocalContentColor e estados disabled; sem mudança da paleta global.
- [ ] **P1-07 · Mineral** — Prioridade B · Base: protótipo/refinamento · Depende de: P1-01
  - **Implementar:** Criar destaque sólido com oliva, toque físico e brilho moderado; contraste de on-primary e texto secundário testado; não utilizar em vários cards competindo.
  - **Aceite e evidência:** CTA principal distinguível, estado pressionado e selecionado, pares cromáticos válidos.
- [ ] **P1-08 · Iluminação consistente** — Prioridade A · Base: a desenvolver · Depende de: P1-01
  - **Implementar:** Definir vetor de luz virtual, intensidade/raio de rim, sombra ambiente e relevo por estado. Preferir drawWithCache/gradientes estáticos; não criar animação permanente, não alterar brilho do dispositivo.
  - **Aceite e evidência:** Prancha com direção da luz consistente entre materiais; medição de draw pass; fallback sem sombra sofisticada.
- [ ] **P1-09 · Textura e acabamento** — Prioridade B · Base: a desenvolver · Depende de: P1-02,P1-03
  - **Implementar:** Experimentar grão procedural ou asset pequeno com licença e repetição discreta; comparar escalas em densidades variadas. Garantir que textura não cause moiré, banding ou ruído em texto.
  - **Aceite e evidência:** Capturas ampliadas e a escala 1x, memória e APK delta; desabilitável globalmente; fallback sem textura.
- [ ] **P1-10 · Hierarquia de profundidade** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-01
  - **Implementar:** Mapear Canvas/Content/Navigation/Contextual/Transient para material, z-order e elevação. Vidro apenas em navegação/contexto com autorização; menus/janelas separadas sólidos; limitar sombras sobre sombras.
  - **Aceite e evidência:** Camadas e valores semânticos em tokens; testes de ordem visual e toque; diagrama de uso/não uso.
- [ ] **P1-11 · Contraste em fundos variáveis** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-04,P1-05
  - **Implementar:** Corrigir falsa segurança de estimatedBackdrop=Canvas quando conteúdo real pode divergir. Exigir estimativa confiável ou scrim opaco; não chamar estimativa de medição GPU. Explorar amostragem autorizada com orçamento, só se técnica e privacidade forem adequadas.
  - **Aceite e evidência:** Cenários adversariais claros/escuros, texto branco/preto, vídeo/scroll; fallback conservador; sem pixels privados em logs.
- [ ] **P1-12 · Política de qualidade adaptativa** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-01
  - **Implementar:** Resolver Full/Balanced/Opaque conforme capacidade, API, bateria/temperatura quando disponíveis por API pública e preferência. Histerese para evitar alternância frequente; permitir override do usuário; não prometer detecção infalível da GPU.
  - **Aceite e evidência:** Matriz de qualidade reproduzível; testes de transição e restrições; valores medidos em hardware real.
- [ ] **P1-13 · Acessibilidade de material** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-12
  - **Implementar:** Integrar preferência de reduzir transparência/alto contraste quando APIs públicas permitirem; manter preferência local explícita. API29–32, preview, software renderer, host ausente ou risco de contraste → sólido.
  - **Aceite e evidência:** Teste em cada fallback; nenhuma função desaparece, foco/seleção mantidos, sem reflection/hidden APIs.
- [ ] **P1-14 · Host óptico eficiente** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-04
  - **Implementar:** Revisar NousGlassHost: uma fonte por host quando possível, controlar composição aninhada e não amostrar próprio controle. Avaliar API de agrupamento do Haze compatível com 2.2.0 só após confirmar documentação e licença.
  - **Aceite e evidência:** Trace com N controles independentes vs agrupados; escolha baseada em números; não adicionar dependência sem necessidade.
- [ ] **P1-15 · Limite de efeitos** — Prioridade B · Base: a desenvolver · Depende de: P1-04,P1-05
  - **Implementar:** Definir orçamento inicial de superfícies ópticas simultâneas e área em tela; reduzir qualidade quando exceder política; desligar efeitos fora de viewport e em animações de alta carga quando apropriado.
  - **Aceite e evidência:** Stress 1/3/6 superfícies em scroll; métricas e limite justificado por hardware, não número arbitrário.
- [ ] **P1-16 · Material Lab 2.0** — Prioridade A · Base: a desenvolver · Depende de: P1-02,P1-03,P1-04,P1-05,P1-06,P1-07,P1-11
  - **Implementar:** Montar comparação real dos seis materiais no mesmo cenário; switches de fundo, tema, qualidade, iluminação, transparência, pressed/focus e movimento; mostrar fallback e motivo sem dados privados.
  - **Aceite e evidência:** APK contém testes interativos e captura reproduzível; cada material comparável à mesma referência; Figma usa aproximações explicitamente marcadas.
- [ ] **P1-17 · Gate Material Engine** — Prioridade A · Base: a desenvolver · Depende de: P1-16,P7-07
  - **Implementar:** Coletar aprovação do acabamento e métricas de hardware; registrar regressões aceitáveis e rejeitadas. Se qualidade Full falhar, manter Balanced/opaque padrão.
  - **Aceite e evidência:** Evidência de screenshots e trace, política de fallback, nenhuma pendência crítica de contraste ou crash.

<a id="p2"></a>

## P2 — Component Library

**Objetivo:** Completar e redesenhar todos os elementos visuais reutilizáveis, com APIs previsíveis, variantes, estados e semântica.

**Gate de aceite:** Cada componente crítico tem API pública revisada, fixture de catálogo, testes de comportamento/semântica, exemplos em claro/escuro e aprovação visual.

- [ ] **P2-01 · Contrato comum** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-07,P0-10
  - **Implementar:** Catalogar componentes atuais e variantes espaciais; decidir extensão vs substituição opt-in. Padronizar Modifier, state hoisting, stable IDs, enabled/loading, labels, slots, callbacks e documentação de ownership.
  - **Aceite e evidência:** Tabela de API antiga → nova, sem quebra de binário/assinatura; nenhuma lógica dos apps entra na biblioteca.
- [ ] **P2-02 · Floating Dock 2.0** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-10,P2-01
  - **Implementar:** Evoluir SpatialDock: indicador de seleção animado, destinos reordenáveis/persistidos pelo app, compactação com ação explícita, política de overflow por largura real, labels visíveis em modo acessível, destino selecionado nunca perdido.
  - **Aceite e evidência:** Testes 1/2/3/4/6+ destinos, 320dp, 200%, RTL, overflow, seleção preservada, sem ação escondida.
- [ ] **P2-03 · Recolhimento por scroll** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-02,P4-02
  - **Implementar:** Separar política de scroll de controle visual; usar nested scroll/direção e limiar com histerese, respeitar toque, seleção, foco, IME e TalkBack; oferecer opção fixa.
  - **Aceite e evidência:** Dock recolhe/retorna previsivelmente; não oculta ações quando usuário interage; teste reversão rápida e lista no topo/fim.
- [ ] **P2-04 · Deconstructed Toolbar 2.0** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-01
  - **Implementar:** Refinar SpatialSplitBar com leading, título integrado/externo, context selector, trailing agrupado, overflow estável e ações primárias destacadas. Medir largura disponível e evitar grupos vazios.
  - **Aceite e evidência:** Variantes editorial, navegador, câmera e workspace; RTL, fonte 200%, labels longos; nenhuma colisão.
- [ ] **P2-05 · Floating Tab Bar** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-04
  - **Implementar:** Criar tabs compactas com indicador contínuo, scroll de abas longas, variante textual/ícone+texto e estado selecionado acessível; não confundir tabs com destinos.
  - **Aceite e evidência:** Semântica Role.Tab, seleção e navegação por teclado; teste texto longo, overflow e restore.
- [ ] **P2-06 · Adaptive Sidebar** — Prioridade A · Base: a desenvolver · Depende de: P2-02,P4-03
  - **Implementar:** Navegação lateral expandível e rail compacto com rótulos, grupos e área de conteúdo flexível; considerar hinge e largura de janela, não tipo de aparelho.
  - **Aceite e evidência:** 600/840/1200dp, split screen e dobrável; troca de layout preserva rota e scroll; alvos e foco corretos.
- [ ] **P2-07 · Collapsing Editorial Header** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-04
  - **Implementar:** Evoluir NousCollapsingHeader: título editorial no conteúdo, transformação gradual em título funcional de barra, subtítulo/índice, animação interruptível; manter leitura em fonte grande.
  - **Aceite e evidência:** Scroll em ambas as direções; título acessível uma única vez, sem salto de layout; fallback reduz movimento.
- [ ] **P2-08 · Universal Composer 2.0** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-01,P1-03
  - **Implementar:** SpatialComposer com slots para texto, anexos, seletor de modo, voz e submit; min/max linhas, expansão, erro, loading, cancelamento, input IME e keyboard action. Não acoplar envio a IA ou browser.
  - **Aceite e evidência:** Testes de vazio, multiline, busy, erro, submit único, disabled, teclado e 200%; exemplos Hub/Orbit/Folio.
- [ ] **P2-09 · Smart Search** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-08
  - **Implementar:** Evoluir NousSearchField/CommandPalette: suggestions, recente, resultados agrupados, empty/loading/error, destaque textual, clear, ação de teclado, debounce no caller.
  - **Aceite e evidência:** Local search fixture filtrável e acessível; sem requisição real; preserva query/foco ao fechar overlay.
- [ ] **P2-10 · Command Palette** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-09
  - **Implementar:** Separar pesquisa de execução, agrupar comandos por categoria, stable IDs, action hint, atalho quando hardware presente e resultado acessível; oferecer acesso por toque.
  - **Aceite e evidência:** Comando disabled não executa; nenhum resultado não encontrado dispara ação; keyboard/TalkBack completos.
- [ ] **P2-11 · Expandable FAB / Morph Menu** — Prioridade A · Base: protótipo/refinamento · Depende de: P3-03,P2-01
  - **Implementar:** Evoluir SpatialMorphMenu para expansão da própria origem, forma e estado interpolados, âncora e posicionamento, close, click outside, back, foco e overflow.
  - **Aceite e evidência:** Abertura/fechamento repetidos e interrompidos; ação única; menu não extrapola safe area; reduz movimento.
- [ ] **P2-12 · Detent Sheet** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-01,P4-01
  - **Implementar:** Evoluir SpatialDetentSheet para alturas compacta/média/expandida quando compatível com APIs, handle, estado e callback controlados, nested scroll, dismiss por back/gesto/botão.
  - **Aceite e evidência:** IME, landscape, 200%, short/long content, drag e cancelamento; conteúdo não corta; janela sólida.
- [ ] **P2-13 · Floating Panel** — Prioridade A · Base: a desenvolver · Depende de: P2-12
  - **Implementar:** Painel não modal ancorado em área segura com conteúdo e ações; ajuste de posição quando janela muda; política de foco para não roubar edição; opcional movable apenas com alternativa acessível.
  - **Aceite e evidência:** Clique fora e foco previsíveis; não cobre CTA/teclado; painel se reposiciona em resize; teste de toque.
- [ ] **P2-14 · Stacked Panels** — Prioridade B · Base: a desenvolver · Depende de: P2-12,P3-04
  - **Implementar:** Modelar stack por IDs e estado; exibir anterior parcialmente sem deixar elementos atrás interativos; limitar profundidade, back fecha topo, persistir foco/restaurar.
  - **Aceite e evidência:** Push/pop rápido, cancelamento, foco e escape; pilha não cresce infinitamente, sem consumo excessivo.
- [ ] **P2-15 · Anchored Popover** — Prioridade A · Base: a desenvolver · Depende de: P2-01
  - **Implementar:** Posicionamento por anchor bounds, safe insets e espaço acima/abaixo; fallback para sheet quando estreito/IME; menu sólido, arrow opcional não indispensável.
  - **Aceite e evidência:** Quatro bordas, RTL, resize, rolagem do anchor, anchor removido; foco devolvido ao acionador.
- [ ] **P2-16 · Anchored Context Menu** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-15,P4-01
  - **Implementar:** Evoluir SpatialContextCapsule de barra genérica para âncora de texto/objeto real fornecida pelo app, ações copy/share/highlight sem interceptar seleção do sistema indevidamente.
  - **Aceite e evidência:** Seleção múltipla, seleção removida, scroll, teclado, TalkBack; ações descobríveis também por menu.
- [ ] **P2-17 · Quick / Inline Actions** — Prioridade B · Base: a desenvolver · Depende de: P2-16
  - **Implementar:** Criar grupo de ações inline e de seleção múltipla com contagem, overflow e ação destrutiva confirmada; long press opcional não exclusivo.
  - **Aceite e evidência:** Testes de disabled, seleção zero/um/muitos, foco, undo quando permitido pelo app.
- [ ] **P2-18 · Precision Dial 2.0** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-06,P2-01
  - **Implementar:** Evoluir SpatialPrecisionDial e SpatialDialMath: detents, giro, zona morta, wrap/clamp explícito, snapping estável, gesto inicial no ponto de toque e acessibilidade com setProgress/±. Corrigir snapping com limites não divisíveis e NaN/Infinity.
  - **Aceite e evidência:** Testes limites, passos fracionários, eixo invertido, dead zone, interrupção; sem salto inesperado na costura; validação tátil.
- [ ] **P2-19 · Option Wheel** — Prioridade B · Base: a desenvolver · Depende de: P2-18
  - **Implementar:** Seletor de opções enumeradas por ID, scroll snap/rotativo, center selection, disabled e label; alternativa lista quando 200% ou TalkBack; haptics com rate limit.
  - **Aceite e evidência:** Teste de wrap/clamp, opção removida, seleção restaurada, teclado e acessibilidade.
- [ ] **P2-20 · Jog Wheel** — Prioridade B · Base: a desenvolver · Depende de: P2-18
  - **Implementar:** Controle relativo incremental para zoom/seek/ajustes finos, velocidade limitada, escala e direção declaradas; não misturar valor absoluto com delta; sem disparar haptics a cada frame.
  - **Aceite e evidência:** Gestos curtos/longos, bordas, cancelamento, atualização externa, ± acessíveis.
- [ ] **P2-21 · Tactile / Precision Slider** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-18
  - **Implementar:** Refinar SpatialPrecisionSlider, range e stepper com trilho, marcações de escala, thumb físico, valor e unidade, precisão grossa/fina, RTL e steps não divisíveis; usar primitiva acessível.
  - **Aceite e evidência:** SetProgress e teclado, min/max, passos, valores fracionários, modo disabled; sem depender de cor.
- [ ] **P2-22 · Botões autorais** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-03,P2-01
  - **Implementar:** Revisar NousButton/ActionButton/IconButton/FloatingButton: primário, tonal, text, outlined, destructive, icon-only, loading, disabled, pressed e focus; relevo só onde útil.
  - **Aceite e evidência:** Matriz de estados e tamanhos; alvo >=48dp; callbacks não duplicados; texto longo expande.
- [ ] **P2-23 · Switch físico** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-22
  - **Implementar:** Evoluir NousSwitch/NousSettingsSwitch com trilho/knob, seleção por forma + posição, pressão e haptic opcional; uma única semantics node no row.
  - **Aceite e evidência:** TalkBack anuncia checked/disabled; clicar texto ou switch uma vez; não duplicar toggle; contraste do track.
- [ ] **P2-24 · Checkbox e radio** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-22
  - **Implementar:** Criar checked, unchecked, indeterminate e disabled com símbolo claro; grupos radio role e seleção única, foco visível; manter M3 semântica.
  - **Aceite e evidência:** Testes tri-state e single-selection; 200%, RTL, clique na linha; sem mudança só por cor.
- [ ] **P2-25 · Text field e password** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-08
  - **Implementar:** Redesenhar campo/erro/helper/leading/trailing/clear/reveal, foco, read-only/disabled, suporte a IME e seleção; password nunca vaza em logs/test snapshots.
  - **Aceite e evidência:** Testes autofill/teclado, clear/reveal, validação externa, hint em campo vazio, scroll; privacidade do texto.
- [ ] **P2-26 · Segmented Control e Filter Capsule** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-24
  - **Implementar:** Refinar NousSegmentedControl e NousChip: seleção única/múltipla, count, opção removível, animated indicator, wrap/overflow adaptativo; evitar deslocar texto ao selecionar.
  - **Aceite e evidência:** Grupos com 2/4/8 opções, long labels, 200%, teclas; semântico selecionado e remoção acessível.
- [ ] **P2-27 · Select e Multi-select** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-25
  - **Implementar:** Evoluir NousSelectField e menus com IDs, filtro, vazio, desabilitado, confirmação quando múltiplo, cancelamento sem mutar seleção confirmada.
  - **Aceite e evidência:** Teste de 100 opções, mudança de lista, seleção parcial, restore, teclado e TalkBack.
- [ ] **P2-28 · Editorial Header e Feature Card** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-01,P0-11
  - **Implementar:** Refinar SpatialEditorialHeader/Metadata, criar deck, section index, featured surface assimétrica e ação opcional; manter leitura contínua e titles wrap.
  - **Aceite e evidência:** Hierarquia tipográfica aprovada em Hub/Folio; headline sem corte e sem card obrigatório.
- [ ] **P2-29 · Reading Surface** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-28
  - **Implementar:** Área de leitura com coluna de largura confortável, line height, controle de tamanho/tema local, margens adaptativas, links/seleção, progress sem barra intrusiva. Conteúdo e parsing pertencem ao app.
  - **Aceite e evidência:** Texto longo, idioma RTL, fontes 200%, seleção e scroll restore; nenhum HTML remoto executado no sample.
- [ ] **P2-30 · List e Media Card** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-28
  - **Implementar:** Refinar NousListItem/MediaCard com variantes editorial, compacta, técnica, thumbnail e metadata strip; ações por row/overflow; thumbnails preservam aspect ratio.
  - **Aceite e evidência:** Listas longas com chaves estáveis; truncamento intencional/documentado; clique e acessibilidade; placeholder correto.
- [ ] **P2-31 · Bento Grid 2.0** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-28
  - **Implementar:** Evoluir SpatialEditorialGrid para módulos por prioridade com spans/tamanhos adaptativos, conteúdo não cortado, fallback em coluna para fontes grandes; não usar alturas fixas frágeis.
  - **Aceite e evidência:** Testes com itens heterogêneos, missing media, 320/600/840dp, reorder e leitura lógica.
- [ ] **P2-32 · Masonry Grid** — Prioridade C · Base: a desenvolver · Depende de: P2-31
  - **Implementar:** Grid irregular para conteúdo visual onde realmente agrega; usar lazy layout compatível, chaves estáveis e ordem semântica coerente; fallback lista.
  - **Aceite e evidência:** Teste com imagens de diferentes proporções, scroll e TalkBack; sem layout shift desnecessário.
- [ ] **P2-33 · Media Canvas** — Prioridade B · Base: a desenvolver · Depende de: P2-30
  - **Implementar:** Padrão de superfície de mídia com zoom/pan opcionais e tools overlay; respeitar gesture conflicts, placeholder, orientação e área segura; não implementar câmera/decoder.
  - **Aceite e evidência:** Imagem sintética e erro; pinch + botões acessíveis, reset zoom, controles não cobrem região focal.
- [ ] **P2-34 · Feedback e status** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-01
  - **Implementar:** Redesenhar NousStatusBadge/Banner/ErrorState/Progress: semântica live region moderada, ícone+texto, inline progress e determinate/indeterminate; nunca inventar progresso.
  - **Aceite e evidência:** Estados info/success/warning/error/loading, atualização sem anúncios repetitivos, contraste e tema.
- [ ] **P2-35 · Floating Toast / Snackbar / Undo** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-34
  - **Implementar:** Superfície transitória que não cobre dock/IME; fila/coalescing, timeout acessível, ação undo e dismiss; app controla reversão.
  - **Aceite e evidência:** Testes com mensagens consecutivas, ação expirada, teclado, TalkBack; não usar toast para erros críticos.
- [ ] **P2-36 · Skeleton e empty states** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-34
  - **Implementar:** Skeleton sem shimmer excessivo e estático com movimento reduzido; empty/error/offline distinguíveis, ação útil; sem layout shift grande.
  - **Aceite e evidência:** Fixtures primeira carga, conteúdo vazio e falha; sem simular dados reais; tela utilizável em 200%.
- [ ] **P2-37 · Dialogs e confirmação** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-12,P2-22
  - **Implementar:** Revisar NousDialog/PermissionRationale: copy localizada, ação destrutiva explícita, foco inicial/retorno, largura adaptativa e CTA não cortado; permissões só no app.
  - **Aceite e evidência:** Back/outside click conforme política, cancelamento sem side effect; TalkBack e teclado.
- [ ] **P2-38 · Tooltip e discovery** — Prioridade B · Base: protótipo/refinamento · Depende de: P2-15
  - **Implementar:** Refinar NousTooltip e hints: hover/foco/long-press, timeout, alternativa textual acessível, nenhuma função essencial depende de tooltip.
  - **Aceite e evidência:** Sem sobrepor menu/IME; fecha no back; labels consistentes com ação.
- [ ] **P2-39 · Component QA matrix** — Prioridade A · Base: a desenvolver · Depende de: P2-02,P2-04,P2-08,P2-12,P2-18,P2-22,P2-25,P2-34
  - **Implementar:** Cada componente possui estado default/pressed/focused/selected/disabled/loading/error quando aplicável, exemplos composables e testes. Usar N/A com motivo; não duplicar estado inexistente.
  - **Aceite e evidência:** Tabela com links para código, teste, fixture e visual; sem componente prioritário sem cobertura.
- [ ] **P2-40 · Gate de componentes** — Prioridade A · Base: a desenvolver · Depende de: P2-39,P0-16
  - **Implementar:** Revisar API e experiência por família. Provar que biblioteca antiga continua funcionando e novos componentes podem ser usados opt-in; capturar todos em sample.
  - **Aceite e evidência:** CI verde, reviews visuais por família, incompatibilidades documentadas, aprovação do proprietário.

<a id="p3"></a>

## P3 — Motion Engine e feedback tátil

**Objetivo:** Fazer o movimento comunicar continuidade, transformação e mudança de contexto, sem atraso artificial ou dependência de animação.

**Gate de aceite:** Movimentos interruptíveis, acessíveis e medidos, com origem e destino claros; transições sem crash, click-through, duplicação semântica ou regressão grave.

- [ ] **P3-01 · Tokens de movimento** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-07
  - **Implementar:** Definir tempos, easing, springs e amplitudes semânticas para Press/Selection/Expand/Reveal/Navigation/Settle/Focus. Usar hipóteses 100–160/180–260/300–450ms, ajustar por testes, não valores absolutos obrigatórios.
  - **Aceite e evidência:** Tokens gerados e catálogo de movimento; tempo reduzido vira snap/fade curta; nenhum hardcode disperso.
- [ ] **P3-02 · Política de acessibilidade** — Prioridade A · Base: protótipo/refinamento · Depende de: P3-01
  - **Implementar:** Combinar LocalReduceMotion, escala de animação do sistema via API suportada, preferência de app e mudança durante execução. Não forçar animação se escala zero; respeitar haptics do sistema.
  - **Aceite e evidência:** Testar escala zero e mudança de preferência, eventos não dependem da conclusão visual; fallback de M3 documentado.
- [ ] **P3-03 · Morph geometry** — Prioridade A · Base: protótipo/refinamento · Depende de: P3-01,P3-02,P0-10
  - **Implementar:** Substituir somente animateContentSize quando necessário por transição coordenada de bounds, shape/radius, cor, elevação e conteúdo. Preservar origem, stable ID, foco, clipping e touch region; preferir APIs Compose suportadas pela BOM.
  - **Aceite e evidência:** FAB→menu→FAB, search→composer, reversão no meio, rotação/resize; não duplicar semantics ou disparar ação oculta.
- [ ] **P3-04 · Merge e Separate** — Prioridade B · Base: a desenvolver · Depende de: P3-03
  - **Implementar:** Modelar grupos com identidade estável e estado explícito; animação de separação/encaixe sem colapsar touch targets; efeito de união óptica opcional e só se suportado/medido pelo renderer.
  - **Aceite e evidência:** Dois grupos→um e volta, múltiplas interrupções; fallback opaco e movimento reduzido; resultado funcional sem efeito.
- [ ] **P3-05 · Dock transitions** — Prioridade A · Base: a desenvolver · Depende de: P3-03,P2-02
  - **Implementar:** Animar indicador selecionado, label reveal, compact/expanded e passagem rail↔dock; manter item selecionado visível e posição previsível, evitar recomposição por frame.
  - **Aceite e evidência:** Teste troca rápida de tab, scroll em curso, overflow/resize; no jank significativo e sem perda de seleção.
- [ ] **P3-06 · Reveal e Focus** — Prioridade B · Base: a desenvolver · Depende de: P3-03
  - **Implementar:** Definir entrada/saída de conteúdo e dimming hierárquico para painéis/modais; não esconder texto antes de foco transferido; evitar blur generalizado.
  - **Aceite e evidência:** Testes abertura, foco e retorno, back e reduz movimento; contraste da superfície ativa preservado.
- [ ] **P3-07 · Press e Settle** — Prioridade A · Base: protótipo/refinamento · Depende de: P3-01,P1-03
  - **Implementar:** Resposta tátil visual discreta: compressão/elevação/contorno com indication ou InteractionSource, retorno previsível; desabilitado não reage, pressão cancelada restaura estado.
  - **Aceite e evidência:** Press longo, cancel drag, enabled toggled, teclado; hit area permanece >=48dp.
- [ ] **P3-08 · Shared Element / Shared Bounds** — Prioridade A · Base: a desenvolver · Depende de: P3-03
  - **Implementar:** Prototipar em escopo Compose compatível, IDs estáveis por conteúdo/rota, transição de card→detalhe e preview→editorial; fallback sem correspondência, não reimplementar navigation business.
  - **Aceite e evidência:** Teste navigate/back, elemento fora de viewport/removido, cancelamento e processo restaurado; labels acessíveis.
- [ ] **P3-09 · Máquina de estados** — Prioridade A · Base: a desenvolver · Depende de: P3-03,P4-01
  - **Implementar:** Definir estados e eventos Idle/Opening/Open/Closing/Interrupted por componente; fonte de verdade do caller e animação derivada; cancelamento não perde evento nem confirma operação.
  - **Aceite e evidência:** Testes determinísticos com relógio Compose, cliques rápidos e mudança de configuração; sem coroutines órfãs.
- [ ] **P3-10 · Haptic engine** — Prioridade B · Base: protótipo/refinamento · Depende de: P3-02
  - **Implementar:** Evoluir rememberNousHaptics: seleção, confirmação, long press, detent e limite de taxa; API29 fallback, respeitar configuração e preferência, nenhuma vibração incessante.
  - **Aceite e evidência:** Testes com spy/callback e aparelho real; feedback apenas no step/ação efetiva, sem permissão extra desnecessária.
- [ ] **P3-11 · Gestos e predictive back** — Prioridade A · Base: a desenvolver · Depende de: P3-03,P3-09
  - **Implementar:** Investigar integração com back/predictive back e interações de drag/scroll; usar APIs públicas, commit/cancel bem definidos e opção de fechar explícita.
  - **Aceite e evidência:** Back fecha camada superior, cancel não altera state; teste gesto de sistema, teclado e acessibilidade.
- [ ] **P3-12 · Motion Lab 2.0** — Prioridade B · Base: a desenvolver · Depende de: P3-03,P3-04,P3-05,P3-08
  - **Implementar:** Criar galeria com origem/destino, slow preview, controles reduce motion, restart/reverse, duração e haptic; exibir valores reais do engine.
  - **Aceite e evidência:** Todas as transições reproduzíveis no sample; nenhuma animação decorativa contínua; visual e logs de teste.
- [ ] **P3-13 · Gate Motion Engine** — Prioridade A · Base: a desenvolver · Depende de: P3-12,P7-07
  - **Implementar:** Medir frame timing de cada família no aparelho alvo e referência modesta; comparar fallback e baseline; revisar timing por fluxo.
  - **Aceite e evidência:** Resultados com P50/P90/P95/P99, jank e condições de teste; usuário aprova fluidez, não apenas GIF.

<a id="p4"></a>

## P4 — Screen Architecture e experiência dos apps

**Objetivo:** Definir padrões completos de telas, adaptação e fluxos sem substituir a lógica dos aplicativos.

**Gate de aceite:** Padrões genéricos de arquitetura e navegação, preservação de IME/insets, estado, foco e acessibilidade em todas as larguras. Fluxos completos de produtos são adiados.

- [ ] **P4-01 · Scaffold de cinco camadas** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-10
  - **Implementar:** Evoluir SpatialScaffold/NousAdaptiveScaffold com slots Canvas, Content, Navigation, Contextual e Transient; medir top/bottom/side e fornecer padding uma única vez. Evitar tocar conteúdo coberto por overlays e medir loop.
  - **Aceite e evidência:** Fixture com conteúdo scrollável, dock, sheet e seleção; sem double insets, colisão ou click-through.
- [ ] **P4-02 · Insets, IME e edge-to-edge** — Prioridade A · Base: protótipo/refinamento · Depende de: P4-01
  - **Implementar:** Revisar safeDrawingPadding + imePadding e propagação/consumo de WindowInsets, gesture navigation/3 botões, landscape/cutout e teclado. Tratar altura reduzida com prioridade para input e ações essenciais.
  - **Aceite e evidência:** Testes abertura/fechamento teclado, paisagem, tela pequena, scroll final visível; sem espaço duplo ou elementos sob system bars.
- [ ] **P4-03 · Adaptive layout policy** — Prioridade A · Base: protótipo/refinamento · Depende de: P4-01
  - **Implementar:** Derivar layout de janela disponível, font scale e posture; compact <600, medium 600–839, expanded >=840 como baseline, verificar limites por conteúdo; adaptar sidebar, pane e dock; considerar hinge real.
  - **Aceite e evidência:** Resize e multitarefa preservam rota/scroll/foco; teste 320/360/390/600/840/1200dp, portrait/landscape/RTL.
- [ ] **P4-04 · List-detail / Supporting pane** — Prioridade A · Base: a desenvolver · Depende de: P4-03
  - **Implementar:** Criar padrões master/detail e painel auxiliar em telas amplas, fallback empilhado no compacto; escolha e history no caller, sem duplicar rota ao redimensionar.
  - **Aceite e evidência:** Abrir item, resize, voltar, deep link e restauração; nenhum conteúdo inacessível.
- [ ] **P4-05 · Orquestração de overlays** — Prioridade A · Base: a desenvolver · Depende de: P4-01,P2-02,P2-04
  - **Implementar:** Definir política de prioridade modal > contextual > navegação > conteúdo, back stack, foco e scrim; impedir dois menus competindo; manter estado do conteúdo.
  - **Aceite e evidência:** Testar composer + menu + seleção + sheet, back e cancelamento; ação modal bloqueia atrás quando apropriado.
- [ ] **P4-06 · Content-first e imersão** — Prioridade A · Base: a desenvolver · Depende de: P4-01,P2-02
  - **Implementar:** Definir recolhimento por scroll/gesto explícito, modo leitura/visor com acesso óbvio a controles, saída sempre visível/descobrível, ações essenciais não somem com TalkBack.
  - **Aceite e evidência:** Scroll, leitura e câmera sintética; voltar e revelar toolbars, orientação e gesto; foco não some.
- [ ] **P4-07 · Padrão Settings** — Prioridade B · Base: a desenvolver · Depende de: P4-03
  - **Implementar:** Seções editoriais, rows alinhadas, busca, toggles, divisórias, detalhes, confirmação, estado indisponível e link para políticas; evitar card para cada configuração.
  - **Aceite e evidência:** Tela sample completa, 200%, RTL e 600dp; toggle claro, sem lógica real de permissão.
- [ ] **P4-08 · Padrão Search** — Prioridade A · Base: a desenvolver · Depende de: P4-05,P2-08,P2-09
  - **Implementar:** Composer/search→sugestões→resultados→detalhe/empty/error; preservar query, voltar ao estado anterior e foco; nenhuma pesquisa real obrigatória no sample.
  - **Aceite e evidência:** Fluxo funcional com dados locais, seleção por teclado/TalkBack e clear/close acessíveis.
- [ ] **P4-09 · Padrão Onboarding** — Prioridade B · Base: a desenvolver · Depende de: P4-03,P2-22
  - **Implementar:** Fluxo curto, narrativa editorial, progresso real, continuar/pular quando permitido, estado salvo, explicações de permissão só quando necessárias.
  - **Aceite e evidência:** Demo 3 etapas, rotação/restore, 200%, nenhuma coleta nem permissão no sample.
- [ ] **P4-10 · Padrão Reading** — Prioridade B · Base: a desenvolver · Depende de: P4-06,P2-29
  - **Implementar:** Cabeçalho, progresso, área de leitura, seleção e tools, ajustes tipográficos, modo focado; respeitar scroll e back. O app possui documento/parse/anotação.
  - **Aceite e evidência:** Folio reader simulado com parágrafos longos, rotação e posição preservada; CTA de sair acessível.
- [ ] **P4-11 · Padrão Immersive** — Prioridade B · Base: a desenvolver · Depende de: P4-06,P2-33
  - **Implementar:** Visor/media canvas dominante, barras flutuantes, controles essenciais e avançados gradualmente revelados; não colocar labels sobre regiões contrastantes sem scrim.
  - **Aceite e evidência:** Lens e Orbit fixtures, zoom/scroll e overlays; 200%, landscape e toque seguro.
- [ ] **P4-12 · Padrão Workspace** — Prioridade A · Base: a desenvolver · Depende de: P4-03,P2-31
  - **Implementar:** Dashboard editorial/bento com prioridade, listas e estados de loading/erro, composição por slots, adaptação list-detail. Evitar card repetido para todos os dados.
  - **Aceite e evidência:** Hub com estados empty/loading/content/error e 4 tamanhos de janela; módulos sem largura fixa.
- [ ] **P4-13 · Hub — mapa de fluxo** — Prioridade A · Base: a desenvolver · Depende de: P0-02,P4-12,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Usar funções reais auditadas: dashboard de modelos/recursos, detalhe, ação de execução, configurações e estados download/erro conforme o app. Mockups não prometem novo runtime ou chat.
  - **Aceite e evidência:** Mapa rota→componente→estado→evidência de fonte; tela inicial, detalhe e estado degradado aprovados.
- [ ] **P4-14 · Orbit — mapa de fluxo** — Prioridade A · Base: a desenvolver · Depende de: P0-02,P4-06,P2-08,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Revisar browser/custom tabs/ações que existem; barra de endereço/composer, abas, voltar/avançar, ações contextuais, configurações e erros; preservar navegação e segurança de URLs.
  - **Aceite e evidência:** Mockups de start, página, tabs, menu e erro; lógica de navegação real permanece no Orbit.
- [ ] **P4-15 · Folio — mapa de fluxo** — Prioridade A · Base: a desenvolver · Depende de: P0-02,P4-10,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Revisar biblioteca, importação, leitura, busca e seleção/anotação conforme features reais; hierarquia editorial, continue reading, lista sem card excessivo e conteúdo offline.
  - **Aceite e evidência:** Mockups de biblioteca, leitor, seleção e empty/offline; dados e posição do leitor preservados.
- [ ] **P4-16 · Lens — mapa de fluxo** — Prioridade A · Base: a desenvolver · Depende de: P0-02,P4-11,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Auditar visor, captura, ajustes, modos e processamento existentes; controles primários acessíveis, dial/slider técnico, avançado recolhível, feedback de captura e falha.
  - **Aceite e evidência:** Mockups de visor normal, controles Pro, revisão e processamento; nenhum novo acesso à câmera no sample.
- [ ] **P4-17 · Padrões de navegação por produto** — Prioridade B · Base: a desenvolver · Depende de: P4-13,P4-14,P4-15,P4-16,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Mapear quais telas usam dock, toolbar decomposta, sidebar, sheet, composer e modo imersivo; diferenciar app shell de conteúdo; proibir imposição de mesma barra a todos.
  - **Aceite e evidência:** Matriz de padrões e rationale por tela; funções frequentes acessíveis em 1–2 ações sem regra rígida universal.
- [ ] **P4-18 · Gate arquitetura** — Prioridade A · Base: a desenvolver · Depende de: P4-01,P4-02,P4-03,P4-04,P4-05,P4-06,P4-07,P4-08,P4-09,P4-10,P4-11,P4-12
  - **Implementar:** Executar tarefas genéricas nos protótipos de arquitetura: navegar entre destinos fictícios, editar um campo, selecionar item em lista/detalhe, abrir/fechar overlay, buscar, ajustar parâmetro sintético e restaurar estado. Verificar IME, insets, foco e adaptação.
  - **Aceite e evidência:** Roteiro e evidência de padrões genéricos, issues de usabilidade classificadas e aprovação do proprietário. Fluxos de produtos adiados.

<a id="p5"></a>

## P5 — Figma Library, mockups e documentação visual

**Objetivo:** Construir fonte visual editável, consistente com tokens e APIs, e corrigir os mockups existentes sem confundir representação estática com resultado real.

**Gate de aceite:** Figma library organizada e revisada, componentes críticos com estados/variantes, padrões genéricos editáveis sem overflow e decisão de direção registrada. Mockups de produtos são adiados.

- [ ] **P5-01 · Inventário do Figma** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-01
  - **Implementar:** Verificar arquivo UVlibwJxWnsyEQydpeU5RX e IDs dos oito frames; conferir coleções, variáveis, instâncias, fontes e layers; não criar duplicatas; registrar limite Starter se persistir.
  - **Aceite e evidência:** Relatório de IDs e contagem, screenshot atual de cada app; sem inventar sucesso de mutação.
- [ ] **P5-02 · Corrigir mockups existentes** — Prioridade A · Base: bloqueio conhecido · Depende de: P5-01,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Ajustar auto-layout/hug em Content row/Dock/Action, quebra de títulos, bottom controls acima da área de gesto e espaçamento entre blocos; revisar Hub, Orbit e Folio, onde alturas anteriores transbordavam. Reutilizar instâncias e tokens.
  - **Aceite e evidência:** Screenshots dos 8 frames 390×844 sem clipping/overlap; bounds conferidos; screenshot do Folio pós-fix. Bloqueio anterior: limite de chamadas Figma Starter.
- [ ] **P5-03 · Sincronizar tokens** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-07,P5-01
  - **Implementar:** Evoluir coleções primitivas/semânticas/geometria existentes; aliases, claro/escuro por modos se plano suportar, senão tema explícito e documentado. Usar mapeamento Android code syntax; export/reconcile DTCG.
  - **Aceite e evidência:** Diff semântico entre Kotlin/JSON/Figma; nenhuma cor arbitrária nos componentes salvo ilustração documentada; não publicar library sem aprovação.
- [ ] **P5-04 · Foundations board** — Prioridade A · Base: a desenvolver · Depende de: P0-08,P0-10,P0-13
  - **Implementar:** Prancha de paleta, tipografia, geometria, spacing, profundidade, densidade e glyphs; exemplos contrastados; originais com nome e role.
  - **Aceite e evidência:** Auto-layout editável, texto real, variáveis ligadas; capturas em escala normal e dark.
- [ ] **P5-05 · Materials board** — Prioridade A · Base: a desenvolver · Depende de: P1-16,P5-03
  - **Implementar:** Representar Paper/Porcelain/Frost/Optical/Graphite/Mineral com backdrop claro/escuro e estados; nomear aproximação de Figma, não afirmar refração real equivalente a Haze.
  - **Aceite e evidência:** Seis materiais com usos e proibições; links para sample/device screenshot e tokens.
- [ ] **P5-06 · Component sets** — Prioridade A · Base: a desenvolver · Depende de: P2-39,P5-03
  - **Implementar:** Criar component sets e propriedades de estado/tamanho/tema/material conforme necessário: actions, dock, toolbar, composer, contextual, panels, dial, inputs, status, list/card. Evitar explosão combinatória.
  - **Aceite e evidência:** Instâncias reutilizáveis, props de texto e estado, aliases vinculados; documentação de N/A e variantes.
- [ ] **P5-07 · Protótipos de movimento** — Prioridade B · Base: a desenvolver · Depende de: P3-12,P5-06
  - **Implementar:** Conectar fluxos de Morph/Merge/Separate/Dock/Reveal/Shared Element via prototyping/Smart Animate quando possível; nome/identidade consistente, alternativa estática anotada.
  - **Aceite e evidência:** Links start/end, duração e easing aproximados, interações testadas no protótipo; ressalva de diferença com Compose.
- [ ] **P5-08 · Comparação de direção** — Prioridade A · Base: a desenvolver · Depende de: P0-03,P5-04
  - **Implementar:** Montar painéis Editorial/Spatial/Tactile sobre as mesmas fixtures neutras e conteúdo, claro/escuro; comparar propriedades e estados, não telas de produtos.
  - **Aceite e evidência:** Matriz de direções e temas com conteúdo equivalente e tabela de decisão; não exige mockups de apps.
- [ ] **P5-09 · Mockups Hub** — Prioridade A · Base: a desenvolver · Depende de: P4-13,P5-06,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Criar dashboard, lista/detalhe, ações, estados de espera/erro e configurações com dados mock identificados; reusar tokens/instâncias.
  - **Aceite e evidência:** Claro/escuro e expanded relevante; componentes editáveis, sem raster da UI inteira.
- [ ] **P5-10 · Mockups Orbit** — Prioridade A · Base: a desenvolver · Depende de: P4-14,P5-06,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Criar start, conteúdo, barra flutuante, seleção/ações, abas/painel e página de erro; mock URL segura e conteúdo não enganoso.
  - **Aceite e evidência:** Claro/escuro, compact/expanded, sem ações sobrepostas; barra adaptada ao teclado e leitura.
- [ ] **P5-11 · Mockups Folio** — Prioridade A · Base: a desenvolver · Depende de: P4-15,P5-06,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Criar biblioteca, leitor, seleção contextual, importar, busca, offline/vazio e settings; validar comprimento real de títulos.
  - **Aceite e evidência:** Claro/escuro e leitura 200% como estudo; sem corte; texto editável.
- [ ] **P5-12 · Mockups Lens** — Prioridade A · Base: a desenvolver · Depende de: P4-16,P5-06,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Criar visor, Pro controls, dial, zoom, painel avançado, captura/processamento e revisão; viewport com mídia própria/sintética; escuro operacional e claro onde adequado.
  - **Aceite e evidência:** Visor com overlay legível, botões acessíveis, landscape estudado, sem screenshot achatada.
- [ ] **P5-13 · Padrões secundários** — Prioridade B · Base: a desenvolver · Depende de: P4-07,P4-08,P4-09,P4-10,P4-11,P4-12,P5-06
  - **Implementar:** Criar exemplos genéricos Settings/Search/Onboarding/Immersive/Reading/Workspace, variantes de erro, empty, permission e loading; mostrar teclado sem depender de fluxos de produto.
  - **Aceite e evidência:** Links e frames nomeados; comparação clara, layout adaptativo e conteúdo realista mas fictício.
- [ ] **P5-14 · Mapeamento código ↔ design** — Prioridade A · Base: a desenvolver · Depende de: P5-06
  - **Implementar:** Criar tabela Figma component ID/variant ↔ Kotlin API ↔ tokens ↔ fixture ↔ testes. Avaliar Code Connect somente se ambiente/plano permitir; não inventar mappings publicados.
  - **Aceite e evidência:** Mapa versionado sem links quebrados; divergências e fallback visuais identificados.
- [ ] **P5-15 · Gate de design** — Prioridade A · Base: a desenvolver · Depende de: P5-03,P5-04,P5-05,P5-06,P5-07,P5-08,P5-13,P5-14
  - **Implementar:** Revisar em escala 1x, fonte grande, temas, overflow e layer editável; solicitar aprovação explícita. Exportar PNG de referência própria com SHA/IDs se acesso permitir, manter original editável.
  - **Aceite e evidência:** Checklist visual da biblioteca e padrões genéricos assinado; correções de clipping em componentes e exemplos neutros; sem aprovação automática por compilação. Mockups de produtos não são condição.

<a id="p6"></a>

## P6 — NOUS Spatial Sample 2.0 e ferramentas de revisão

**Objetivo:** Fazer do sample um laboratório utilizável, realista, reproduzível e fácil de instalar, sem acesso a dados/serviços reais.

**Gate de aceite:** APK de laboratório independente, componentes e padrões genéricos demonstráveis, regressões históricas preservadas, artefato raw assinado, validação CI e dispositivo; pré-release experimental conforme política de visibilidade.

- [ ] **P6-01 · Organização do sample** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-01
  - **Implementar:** Refatorar MainActivity grande em arquivos por demo/lab, state holders simples e rotas estáveis; manter applicationId, minSdk29, label e isolamento do catálogo original.
  - **Aceite e evidência:** Estrutura e testes de estado; build/install independente; não migrar apps reais.
- [ ] **P6-02 · Galeria de componentes** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-39
  - **Implementar:** Criar índice pesquisável por família, preview interativo e seletor de estado, code reference e descrição de uso; mostrar variantes e comportamento, não só lista de cards.
  - **Aceite e evidência:** Todas APIs P2 com fixture identificável e interação útil; estados desabilitados/busy e fallback.
- [ ] **P6-03 · Material playground** — Prioridade A · Base: protótipo/refinamento · Depende de: P1-16
  - **Implementar:** Incluir material lab 2.0, fundos sintéticos, grade de qualidade e controle de motion/transparent, rótulo do renderer/fallback e medição observacional.
  - **Aceite e evidência:** Comparação reproduzível em screenshot; sem alegar medição GPU real por frame-clock.
- [ ] **P6-04 · Motion playground** — Prioridade A · Base: protótipo/refinamento · Depende de: P3-12
  - **Implementar:** Mostrar todas as transições, reverse, interrupt, reduz movimento, haptic e tempos, com interação acessível; evitar render contínuo em segundo plano.
  - **Aceite e evidência:** Teste cada transição, fecha ao sair da tela e não gera loop; evidencia estado.
- [ ] **P6-05 · Product demos completas** — Prioridade A · Base: protótipo/refinamento · Depende de: P4-13,P4-14,P4-15,P4-16,P8-01
  - **Status de escopo:** ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
  - **Implementar:** Construir Hub/Orbit/Folio/Lens com múltiplas telas e estados; dados locais fictícios, nenhum acesso câmera, URL ou IA de verdade, callbacks simulados claramente marcados.
  - **Aceite e evidência:** Fluxos navegáveis e testáveis, botões úteis, back consistente, estados loading/erro simulados.
- [ ] **P6-06 · Painel de preferências** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-04,P3-02
  - **Implementar:** Garantir que Editorial/Spatial/Tactile realmente mudem tratamento; tema system/light/dark, escala, RTL, densidade, qualidade, reduzir motion/transparência e reset; persistir preferências de teste sem alterar sistema.
  - **Aceite e evidência:** Comparação imediata e restore após restart; labels localizados e sem opção falsa.
- [ ] **P6-07 · Modo revisão comparativa** — Prioridade B · Base: a desenvolver · Depende de: P6-02,P6-03,P6-04
  - **Implementar:** Exibir antes/depois e três direções no mesmo conteúdo, screenshots acionáveis, fixture ID e SHA na tela de diagnóstico, export consentido sem PII.
  - **Aceite e evidência:** Comparação sem trocar dados; informações de versão conferidas; não exportar automaticamente.
- [ ] **P6-08 · Acessibilidade lab** — Prioridade B · Base: a desenvolver · Depende de: P6-02
  - **Implementar:** Fixtures de fonte 100/130/150/200%, RTL, estados e navegação, contraste e teclado; instruções TalkBack real, diferenciar simulação de teste do sistema.
  - **Aceite e evidência:** Cenários reproduzíveis; sem override permanente de system settings.
- [ ] **P6-09 · Performance lab** — Prioridade B · Base: a desenvolver · Depende de: P6-03,P6-04
  - **Implementar:** Incluir scroll longo, múltiplas superfícies, animações rápidas e CPU/GPU trace guiado; medir frame-clock como observação, Macrobenchmark separado; botão parar e reset.
  - **Aceite e evidência:** Nenhum loop fora da tela; export de métricas com contexto, sem confundir frame clock e GPU.
- [ ] **P6-10 · Testes do sample** — Prioridade A · Base: a desenvolver · Depende de: P6-02,P6-03,P6-04,P6-06
  - **Implementar:** Instrumentação de estados e ações de componentes/fixtures neutras, navegação, back, restore, seleção, IME, tema e fonte; preservar regressões existentes das demos históricas sem exigir novas demos de produtos.
  - **Aceite e evidência:** Testes automatizados em API29/35 e relatórios com screenshot; sem crash ou estado órfão.
- [ ] **P6-11 · Workflow e artefato** — Prioridade A · Base: protótipo/refinamento · Depende de: P6-10
  - **Implementar:** Preservar Android validation na branch, build+lint :spatial-sample, assinatura debug e raw APK sem ZIP. Separar publicação de artefato e release, não disparar stable/Maven, evitar ref main.
  - **Aceite e evidência:** APK identificado por run/attempt/SHA, checksum e apksigner válidos, CI verde; publicação privada somente após sucesso.
- [ ] **P6-12 · Préreleases experimentais futuras** — Prioridade A · Base: protótipo/refinamento · Depende de: P6-11
  - **Implementar:** Workflow de release #68 usa IDs fixos do artefato aprovado; transformar para política de futuras builds de sample quando autorizado, validar run sucesso, head branch, digest, repo privado e tag única; sem sobrescrever #68.
  - **Aceite e evidência:** Prérelease com APK/checksum/signing/build-info, target exato, latest=false e tag não v*; sem conteúdo público.
- [ ] **P6-13 · Assinatura de debug e upgrade** — Prioridade B · Base: a desenvolver · Depende de: P6-11
  - **Implementar:** Documentar que keystore debug de runners pode variar e exigir desinstalação; avaliar assinatura experimental estável apenas com autorização e secrets protegidos, não tocar keys dos consumidores.
  - **Aceite e evidência:** Procedimento seguro de upgrade/desinstalação e package ID; nenhuma credencial no repo/artifact.
- [ ] **P6-14 · Gate sample** — Prioridade A · Base: a desenvolver · Depende de: P6-10,P6-11,P7-04
  - **Implementar:** Entregar novo APK com link verificável, guia de instalação e lista de cenários a avaliar; coletar feedback do proprietário com modelo de aparelho e tema.
  - **Aceite e evidência:** Run e release reais, teste de instalação, issue list e decisão de aprovação, sem claim de produção.

<a id="p7"></a>

## P7 — Quality Assurance, acessibilidade, desempenho e governança

**Objetivo:** Validar o design system como software e como experiência, com evidência reproduzível e gates de qualidade.

**Gate de aceite:** CI, instrumentação, acessibilidade, revisão visual e benchmark real atendem critérios acordados; pendências críticas zeradas, regressões não mascaradas.

- [ ] **P7-01 · Testes unitários e invariantes** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-07,P2-01
  - **Implementar:** Cobrir tokens, resolução de direção/material, contraste, geometry, IDs/overflow, dial math, estados de motion e seleção. Usar dados extremos e erros intencionais.
  - **Aceite e evidência:** Todos testes passam; invariantes negativos cobertos; snapshots de lógica não dependem do dispositivo.
- [ ] **P7-02 · Semântica Compose** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-39
  - **Implementar:** Testes de role, selected/checked/stateDescription, contentDescription, click/disabled e setProgress; verificar foco único em rows e ausência de nós interativos escondidos.
  - **Aceite e evidência:** Testes reais de cada controle crítico; labels não duplicados, valores dinâmicos anunciados.
- [ ] **P7-03 · Matriz de layout** — Prioridade A · Base: protótipo/refinamento · Depende de: P4-02,P4-03
  - **Implementar:** Testar 320/360/390/600/840/1200dp, portrait/landscape, multi-window/hinge, IME, RTL e fonte até 200%; testar combinações críticas, não produto cartesiano inviável.
  - **Aceite e evidência:** Relatório por cenário e screenshot; sem clipping, overlap, conteúdo bloqueado; falhas reproduzíveis.
- [ ] **P7-04 · Matriz de APIs** — Prioridade A · Base: protótipo/refinamento · Depende de: P6-10
  - **Implementar:** Executar instrumentação API29/31/35 e API33+ óptica; adicionar API37 quando imagem disponível/estável. Distinguir assemble de run; manter testes e coleta antes de AGP remover package.
  - **Aceite e evidência:** Resultados por API com logs; fallback sólido API29–32; nenhum aumento de minSdk.
- [ ] **P7-05 · TalkBack e input alternativo** — Prioridade A · Base: a desenvolver · Depende de: P7-02,P7-03
  - **Implementar:** Testar leitura e ordem de foco, navegação por switch/teclado/D-pad, teclado, gesto de retorno e ações não dependentes de arrastar/long press. Testar hardware real.
  - **Aceite e evidência:** Roteiro de tarefas e resultado, focus restoration e anúncios; nenhuma ação crítica inacessível.
- [ ] **P7-06 · Revisão de contraste** — Prioridade A · Base: a desenvolver · Depende de: P1-11,P0-06
  - **Implementar:** Medir pares sólidos e pixels reais nos cenários ópticos, inclusive foto brilhante/escura, estados focus/selected/disabled; WCAG como referência, verificar não textual e não só cor.
  - **Aceite e evidência:** Relatório de contrast ratios, screenshots e fallback; não aceitar efeito bonito que prejudica texto.
- [ ] **P7-07 · Benchmark hardware** — Prioridade A · Base: protótipo/refinamento · Depende de: P6-03,P6-04,P6-09
  - **Implementar:** Usar Poco X8 Pro do proprietário e aparelho de menor capacidade; Macrobenchmark/Perfetto em build adequada, não debug como medida final. Fixar refresh/temperatura, condições, datasets e repetições; registrar jank, P50/P90/P95/P99, frame overrun, startup e RAM.
  - **Aceite e evidência:** Relatório comparativo baseline vs candidate com raw traces, meta 16,67ms @60Hz / 8,33ms @120Hz como orçamento, não garantia; emulador não substitui hardware.
- [ ] **P7-08 · Orçamento de desempenho** — Prioridade A · Base: a desenvolver · Depende de: P7-07
  - **Implementar:** Definir thresholds a partir do baseline real: tolerância de jank, frame time, memory/allocations, startup e bateria/temperatura; política de downgrade de óptica por risco; separar cold/warm.
  - **Aceite e evidência:** Tabela com limites aprovados e motivo, sem porcentagens inventadas; regressão crítica bloqueia merge.
- [ ] **P7-09 · Testes de stress** — Prioridade B · Base: a desenvolver · Depende de: P7-07
  - **Implementar:** Long scroll, 1/3/6 superfícies ópticas, rápida troca de tabs, open/close 50x, teclado e background/foreground, rotação e memory pressure; medir retenção e crashes.
  - **Aceite e evidência:** Sem leak perceptível ou crescimento ilimitado, jank registrado; reduzir efeito se necessário.
- [ ] **P7-10 · Macrobenchmark e Baseline Profile** — Prioridade B · Base: protótipo/refinamento · Depende de: P7-07
  - **Implementar:** Revisar módulo nous-benchmark opt-in, garantir que compila e roda, adicionar journeys do sample/catálogo, comparar perf e tamanho com profile; não distribuir profile não validado.
  - **Aceite e evidência:** Logs e traces do dispositivo, startup/frame metrics, relatório do impacto; compatibilidade com AGP/Kotlin.
- [ ] **P7-11 · Screenshot fixtures e goldens** — Prioridade A · Base: protótipo/refinamento · Depende de: P5-15,P7-03
  - **Implementar:** Capturar fixtures determinísticas claro/escuro, dimensões, estado, fonte e densidade; aprovar golden manualmente, não promover falhas como referência. Separar óptica dependente de GPU e tolerância calibrada.
  - **Aceite e evidência:** Versionar manifest de golden com aprovação, SHA e device; visual_diff detecta regressões reais sem flaky masking.
- [ ] **P7-12 · CI visual regression** — Prioridade A · Base: protótipo/refinamento · Depende de: P7-11
  - **Implementar:** Rodar matrix com snapshots limpos, salvar screenshots antes de uninstall, upload diffs e logs; separar render nondeterminístico, threshold justificado, não atualizar goldens automaticamente.
  - **Aceite e evidência:** Falha deliberada em mudança visual detectada; workflow verde após aprovação, raw evidence disponível.
- [ ] **P7-13 · ABI/API compatibility** — Prioridade A · Base: protótipo/refinamento · Depende de: P2-01
  - **Implementar:** Evoluir abi_check.py além de javap superficial quando possível, analisar classes/Kotlin signatures/default args e recursos, comparar artefatos remotos baseline; preservar legacy APIs e coordenadas.
  - **Aceite e evidência:** Relatório de compatibilidade e migration notes; sem quebra silenciosa, deprecation com alternativa.
- [ ] **P7-14 · NOUS Guard / lint** — Prioridade A · Base: protótipo/refinamento · Depende de: P0-07,P2-01
  - **Implementar:** Estender lint e nous-check para impedir Haze público, cor/shape hardcoded fora de tokens, dependências locais em apps, labels faltando detectáveis e APIs proibidas; heurísticas advisory, determinísticas error.
  - **Aceite e evidência:** Fixtures positivos/negativos, report claro, nenhum falso positivo crítico; validação do consumidor independente.
- [ ] **P7-15 · Modularização gradual** — Prioridade B · Base: protótipo/refinamento · Depende de: P7-13
  - **Implementar:** Avaliar separar foundations/materials/motion/components/patterns/icons/testing/lint sem quebrar facade com.felipeserver.nous:designsystem; mapear grafo, evitar ciclos e módulos demais.
  - **Aceite e evidência:** ADR com antes/depois e métricas de build; teste de ABI e smoke consumer; migração incremental, não big bang.
- [ ] **P7-16 · Dependências e supply chain** — Prioridade A · Base: protótipo/refinamento · Depende de: P7-13
  - **Implementar:** Validar licenças, dependências transitivas, checksum verification candidate, versão Gradle/AGP/Kotlin/BOM/Haze; não atualizar tudo sem necessidade. Credenciais de package read-only em consumer, secrets nunca cacheados.
  - **Aceite e evidência:** Relatório de licenças/checksums aprovados, CI e smoke remotos, nenhum segredo em logs/artifacts.
- [ ] **P7-17 · Cache e reproducibilidade** — Prioridade B · Base: protótipo/refinamento · Depende de: P7-16
  - **Implementar:** Preservar Gradle Build Cache, snapshots limpos, no configuration-cache em consumidores até provar freshness check; medir cold/warm CI, cache read-only branch; evitar cache de signing keys.
  - **Aceite e evidência:** Builds equivalentes produzem comportamento equivalente; FROM-CACHE e timing registrados; validação de sync sempre executa.
- [ ] **P7-18 · Gate QA** — Prioridade A · Base: a desenvolver · Depende de: P7-01,P7-02,P7-04,P7-05,P7-06,P7-08,P7-11,P7-13
  - **Implementar:** Consolidar evidências por fase, severidade e dono; bug visual que impede ação, crash, inacessibilidade e regressão grave bloqueiam. Problema não resolvido fica marcado e com reprodução.
  - **Aceite e evidência:** Checklist assinado, links run/trace/screenshots, zero bloqueador; aprovação humana da qualidade real.

<a id="p8"></a>

## P8 — Integração, publicação e migração gradual

**Objetivo:** Somente depois da aprovação, liberar o novo visual por etapas, com rollback e preservação de funcionalidade.

**Gate de aceite:** Todos os apps usam versão remota verificada, fluxos originais intactos, desempenho e visual aprovados, release estável somente sob autorização explícita.

- [ ] **P8-01 · Decisão go/no-go** — Prioridade A · Base: a desenvolver · Depende de: P0-16,P1-17,P2-40,P3-13,P4-18,P5-15,P6-14,P7-18
  - **Implementar:** Avaliar prontidão da biblioteca independente, revisar gates e evidências dos componentes/padrões genéricos e solicitar aceite explícito. Não depende de redesign de consumidores; só após aprovação e nova autorização retomar tarefas adiadas de design de produto.
  - **Aceite e evidência:** Decisão explícita do proprietário com SHA, evidências, versão/escopo e pendências; não implica autorização de merge, publicação ou migração.
- [ ] **P8-02 · Estratégia de API e versão** — Prioridade A · Base: a desenvolver · Depende de: P8-01,P7-13
  - **Implementar:** Decidir opt-in experimental → API estável, marcar deprecations sem remoção, manter coordenada Maven e pin exato, definir release notes e política de compatibilidade.
  - **Aceite e evidência:** Migration guide por componente, ABI report, sem alteração default não aprovada; nenhum v* tag automático.
- [ ] **P8-03 · Reconciliação com main** — Prioridade A · Base: a desenvolver · Depende de: P8-02
  - **Implementar:** Rebase/merge controlado após autorização, conferir commits concorrentes, workflows e contratos de release; branch protection/checks preservados, não usar force push.
  - **Aceite e evidência:** Diff revisado e conflitos resolvidos, CI completa, nenhum asset experimental publicado acidentalmente.
- [ ] **P8-04 · Publicação remota e smoke** — Prioridade A · Base: a desenvolver · Depende de: P8-03
  - **Implementar:** Publicar dev version da main somente após aprovação para merge; confirmar run, Maven POM nous.source.sha, metadata e AAR; smoke consumer standalone com refresh e API29.
  - **Aceite e evidência:** Artifact remoto autenticado, versão imutável, SHA corresponde, sem local fallback; smoke passa.
- [ ] **P8-05 · Plano de migração por app** — Prioridade A · Base: a desenvolver · Depende de: P8-04,P0-02
  - **Implementar:** Ler AGENTS.md e requisitos do produto, inventário de versões e componentes; branch por app, pin lock, registrar before/after e equivalência funcional; definir sequência conforme risco.
  - **Aceite e evidência:** 4 planos com telas, componentes, blockers, CI e rollback; sem alterar app sem autorização específica.
- [ ] **P8-06 · Folio — piloto editorial** — Prioridade A · Base: a desenvolver · Depende de: P8-05
  - **Implementar:** Começar por biblioteca ou leitor de menor risco, integrar shared header/list/material/dock, manter importação, dados e posição de leitura; depois contexto e settings.
  - **Aceite e evidência:** Comparativo visual, build remote-only, teste de fluxo real e usuário aprova antes de avançar.
- [ ] **P8-07 · Orbit — piloto content-first** — Prioridade A · Base: a desenvolver · Depende de: P8-05
  - **Implementar:** Migrar toolbar/composer e navegação por etapas, preservar custom tabs, sessão, links, ações, routing, back e segurança. Testar teclado, modo imersivo e painel de abas.
  - **Aceite e evidência:** Build com lock Maven verificado, teste links/abas/ações existentes e screenshots; sem regressão de navegação.
- [ ] **P8-08 · Lens — piloto tátil** — Prioridade A · Base: a desenvolver · Depende de: P8-05
  - **Implementar:** Migrar controles por camada (não engine câmera), manter capture pipeline, parâmetros, processamento e permissões. Validar visibilidade no preview real e latência; fallback óptico se SurfaceView não amostrado.
  - **Aceite e evidência:** Captura e parâmetros equivalentes, real device, perfil de performance, build remoto; nenhuma alteração de imagem sem pedido.
- [ ] **P8-09 · Hub — piloto workspace** — Prioridade A · Base: a desenvolver · Depende de: P8-05
  - **Implementar:** Preservar minSdk29, identidade atual dark-only enquanto necessário, runtime local MNN/ONNX e compatibilidade AGP/Kotlin/Compose; migrar cards, dados e shell sem tocar lógica de modelo.
  - **Aceite e evidência:** Build remote-only, teste de runtime e workflows do Hub, sem forçar upgrade de SDK/dependência sem motivo.
- [ ] **P8-10 · Revisão cruzada de família** — Prioridade A · Base: a desenvolver · Depende de: P8-06,P8-07,P8-08,P8-09
  - **Implementar:** Comparar apps juntos: paleta, tipografia, materiais, símbolos, interação e densidade, sem exigir mesma arquitetura. Conferir estado claro/escuro suportado por cada app.
  - **Aceite e evidência:** Prancha de telas reais, QA de tarefas, revisão do proprietário; divergências intencionais documentadas.
- [ ] **P8-11 · Sincronização obrigatória** — Prioridade A · Base: protótipo/refinamento · Depende de: P8-04
  - **Implementar:** Preservar tools/consumer/sync_design_system.py, lock exato, verificação de main SHA/POM/run e --refresh-dependencies; configurar secrets no ambiente, não inserir em source.
  - **Aceite e evidência:** Todos consumidores com lock verificado antes de build, sem composite/mavenLocal/AAR local; CI falha se versão obsoleta.
- [ ] **P8-12 · Rollback e rollout** — Prioridade A · Base: a desenvolver · Depende de: P8-10,P8-11
  - **Implementar:** Manter feature opt-in e possibilidade de voltar para artefato/layout anterior via processo explícito compatível com política de freshness; preservar migrações de dados e assinatura, rollback não destrutivo.
  - **Aceite e evidência:** Teste rollback em branch, versão de referência, instruções e responsável; dados do usuário intactos.
- [ ] **P8-13 · Publicação estável** — Prioridade A · Base: a desenvolver · Depende de: P8-12
  - **Implementar:** Somente após autorização: versão/CHANGELOG, tag v* explícita, workflow Maven e smoke, releases privados de APKs com checksum e signing. Nunca marcar experimental como latest estável.
  - **Aceite e evidência:** Tag e artefato verificáveis, apps compilados, publicação aprovada; nenhuma credencial ou release público.
- [ ] **P8-14 · Manutenção pós-migração** — Prioridade B · Base: a desenvolver · Depende de: P8-13
  - **Implementar:** Criar política de contribuição e review visual, ownership, regressões, métricas e changelog, calendário de reavaliação conforme demanda. Evitar novos componentes duplicados.
  - **Aceite e evidência:** AGENTS atualizado após aprovação, issue/PR template com evidência e docs; backlog residual e decisões registradas.

## Apêndice A — Matriz mínima de verificação

| Cenário | Cobertura mínima | Evidência |
|---|---|---|
| Paleta | Light/dark, cada material, texto e on-colors, fundos extremos | Relatório de contraste + captures |
| Estado | default, pressed, focused, selected, disabled, loading/error quando aplicável | Teste Compose + fixture |
| Navegação | 1–6+ destinos, overflow, compact, rail, reordenação e seleção | Instrumentação + back test |
| Janela | 320/360/390/600/840/1200dp, paisagem, resize/hinge | Capturas e semântica |
| Acessibilidade | 100/130/150/200%, RTL, TalkBack, teclado, touch targets | Roteiro real + relatório |
| Motion | open/close, interrupt/reverse, reduce motion, press cancel | Relógio determinístico e traces |
| Optical | API29/31 fallback, API33+ hardware, missing host, blur scroll, reduce transparency | Device traces + screenshots |
| Desempenho | baseline/candidate, 60/120Hz onde suportado, cold/warm, memória/jank | Macrobenchmark/Perfetto raw results |
| Release | SHA, artifact digest, signing, smoke Maven remoto, lock consumer | CI links, build-info, checksum |

## Apêndice B — Convenções de arquivos e evidências

- Código novo: `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/`, dividir por responsabilidade; manter wrappers existentes. `tokens/nous.tokens.json` + gerador existente, não criar segunda fonte conflitante.
- Catálogo: `catalog/` e `spatial-sample/`; não substituir a Studio original. Testes: `designsystem/src/test/`, `designsystem/src/androidTest/`, `spatial-sample/src/androidTest/` quando criado. `nous-benchmark/` opt-in.
- ADRs propostos: `docs/adr/organic-spatial-*.md`; decisões de material, API, motion, layout, Figma e release. Evidência visual própria: `docs/organic-spatial-assets/review/<fixture>/<sha>/` ou link de artefato; evitar binários grandes no Git, usar Actions/Release privado quando necessário.
- Template de issue/PR: ID do TODO, problema, hipótese, alteração, alternativa, dependências, screenshot before/after, teste e comando, commit SHA, CI link, risco, rollback, aprovado por. Não incluir tokens de acesso, logs sensíveis ou fotos pessoais.
- Comandos de referência (verificar versões e workflows atuais antes de executar): `python3 tools/generate_tokens.py --check`, `python3 -m unittest discover -s tools -p 'test_*.py'`, `gradle :nous-lint:test :designsystem:assembleRelease :designsystem:testDebugUnitTest :designsystem:lintDebug :catalog:assembleDebug :spatial-sample:assembleDebug :spatial-sample:lintDebug :designsystem:assembleDebugAndroidTest --stacktrace`. Para instrumentação, emulador/dispositivo conectado e workflow existente; benchmark com módulo opt-in e hardware adequado. Nunca usar --offline para contornar verificação de versão remota dos consumidores.

## Apêndice C — Critérios de revisão humana

Avaliar em escala real e com tarefa concreta (não apenas zoom de mockup): hierarquia, ritmo, conforto, contraste, originalidade, facilidade de descobrir controles, alcance, continuidade, resposta tátil, clareza de estados e consistência de família. Comparar mesma informação e dispositivo. Registrar opções rejeitadas e razão. Preferir uma composição simples e previsível a efeitos gratuitos. Para cada feedback, criar ID/subtarefa e reproduzir, em vez de aplicar mudança global indiscriminada.

## Apêndice D — Referências técnicas e artísticas

Links de consulta, não especificações copiadas nem autorização para importar assets. Conferir APIs na versão efetivamente travada no repositório.

- [Apple HIG — Materials](https://developer.apple.com/design/human-interface-guidelines/materials) · [Toolbars](https://developer.apple.com/design/human-interface-guidelines/toolbars) · [Motion](https://developer.apple.com/design/human-interface-guidelines/motion) · [Adopting Liquid Glass](https://developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass): separação de conteúdo/controles, agrupamentos, materiais e movimento acessível. Adaptar princípios, não copiar identidade.
- [Android — Adaptive apps](https://developer.android.com/develop/adaptive-apps) · [Adaptive do's and don'ts](https://developer.android.com/develop/adaptive-apps/guides/adaptive-dos-and-donts) · [Scalable content](https://developer.android.com/develop/ui/compose/accessibility/scalable-content): layout por janela, fontes e acessibilidade.
- [Compose — Shared element transitions](https://developer.android.com/develop/ui/compose/animation/shared-elements/customize) · [Compose phases and performance](https://developer.android.com/develop/ui/compose/performance/phases) · [Performance codelab](https://developer.android.com/codelabs/jetpack-compose-performance): movimento coordenado, evitar recomposição excessiva e medir em hardware real.
- [Haze — Performance](https://chrisbanes.github.io/haze/latest/glass/performance/) · [Core concepts](https://chrisbanes.github.io/haze/latest/core-concepts/) · [Changelog](https://chrisbanes.github.io/haze/latest/changelog/): perfis de qualidade, composição óptica e compatibilidade. Não extrapolar benchmarks de outro hardware.
- Referências artísticas a estudar no app real: ChatGPT, Gemini e Muse (floating groups, composer, contextual UI); Linear (navegação e precisão); Arc Search (conteúdo primeiro); Things (gestos e ações); Cosmos (curadoria); (Not Boring) Camera (controles táteis). Registrar capturas próprias ou links de origem com permissão/licença, data e versão do app; sem copiar telas ou assets proprietários.

---

**Próxima ação recomendada (Design System First):** concluir P0-04/05/06 em exemplos neutros e avançar demais fundações conforme dependências e gate P0. Depois motores, componentes, padrões genéricos, catálogo e QA. Somente após P8-01 e autorização explícita retomar design de produtos.

## P0-08 evidence preparation — editorial typography (2026-12-11)

The P0 sample-only typography factor now presents all 15 existing Material typography roles, PT-BR and English copy, long-form reading text and tabular technical numerals. Its three controlled comparisons are mixed Source Serif 4/Manrope, Manrope normal headings and Manrope semibold headings. No shared typography values, defaults or component APIs are changed. A dedicated instrumentation test uses the actual Android system font setting at 100%, 130% and 200%, checks all 15 roles plus numeric sample for clipping/visibility, restores the original setting, and captures each scale in light/dark. P0-08 remains REVIEW/PENDING until the real API29/35 captures are inspected; passing layout assertions do not replace editorial owner approval. Do not mark P0-08 complete or migrate defaults based on this specimen alone.

## P0-08 typography font audit — 2026-12-11

Both bundled variable TTFs were inspected from repository revision 904f185. Manrope has wght 200–800 (default 400); Source Serif 4 has wght 200–900 (default 400) and opsz 8–60 (default 20). Both directly cover the 33 required PT-BR/EN, accented, punctuation, currency, minus and numeric specimen characters. Their SIL OFL 1.1 license texts exist under designsystem/src/main/assets/licenses. Compose BOM 2026.09.00 resolves ui/ui-text 1.12.1, which supports FontVariation.opticalSizing (added 1.10.0). Current shared font loader only sets wght. Next: compare current default opsz against per-style opticalSizing in the isolated specimen; do not alter shared typography until the Android captures and visual review are complete. This audit does not prove glyph coverage for all Unicode scripts or AAR packaging of the license files.


## P0-10 geometry verification — 2026-12-11

Added focused JVM outline tests for logical start/end mirroring in RTL, nested content/panel radii, percentage capsule behavior at two aspect ratios, and direction/product radius constraints. The tests use actual Compose Shape outlines and generated DTCG roles. They do not change shapes, tokens, components or defaults. Remaining P0-10 work: replace remaining production/sample radius literals only where the design role is explicit, create a visual comparison for circular vs continuous corners, inspect clipping at compact sizes and review actual emulator captures. No continuous/squircle default is approved.


## P0-10 — forma contínua em estudo (2026-12-11)

The geometry P0 lab now compares four actual Compose outlines: content 12dp, panel 28dp, logical asymmetric editorial corners, and a sample-only exponent-4 superellipse using the existing panel radius. Every outer specimen contains the same 12dp inner content role with a 16dp inset. No shared component, theme default or production shape changed. SpatialJourneyTest captures all four variants in light/dark and verifies the nested content node. The visual board now expects four geometry captures; API29/35 run pending. This is an exploration, not approval to make superellipse the default.


## P0-08 Android font-scale restoration fix — 2026-12-11

API29's editorial scale test body passed all 16 roles at 100/130/200%, but its @After check failed because `settings get system font_scale` returns effective default `1.0` after deleting an originally absent key. Both instrumentation suites and the shell guard now compare the exact stored `font_scale=` entry, preserving absent-vs-explicit-default state. This is a harness correction, not a layout regression. Re-run API29/35 and verify no key remains when initially absent.

P0-06: focused API35 accessibility review 48856686205 validated 130/200% default button/field specimens in both themes; P0-06 remains DOING. P0-08: full review 48859003081 API35 passed, API29 restoration assertion failed; existing correction requires rerun. P0-10: corrected sample superellipse corner symmetry and four-column geometry evidence board; real review pending.

## P0-10 — separação JVM / Android para geometria assimétrica

A revisão [48864546982](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48864546982) falhou nas APIs 29 e 35 antes da instrumentação: `SpatialGeometryTest.editorialCornersMirrorLogicalStartAndEndInRtl` lançou RuntimeException na criação do outline (linha 18). O log não inclui a mensagem interna da exceção; o caso assimétrico pode exigir Path nativo Android, indisponível no JVM local. As etapas posteriores de captura também falharam por falta de imagens. As verificações dos quatro cantos lógicos contra os tokens continuam no JVM; o teste do outline real e do espelhamento RTL foi transferido para a jornada instrumentada existente `isolatedArtFactors`, executada em Android. Nenhum teste foi ignorado, nenhuma forma ou componente público mudou. Commits: [85ec2a8](https://github.com/felipeolimadev/Design-System-NOUS/commit/85ec2a8b1b82b480a384caa076cdec72492d48d8), [5c59c50](https://github.com/felipeolimadev/Design-System-NOUS/commit/5c59c50c956494fbbe91e524002937d8f7984984). Estado: WAITING_FOR_EXTERNAL_RESULT — recompilar e executar JVM + revisão API29/35; conferir espelhamento e quatro capturas geométricas em ambos os temas. P0-08 também continua pendente de revisão após a correção anterior de restauração de fonte. Sem alteração de maturidade ou aprovação visual antecipada.

## P0-07 — tipagem das dimensões dos perfis

Migrados 20 papéis (18 dimensões dos três perfis e dois limites de espaçamento) para DTCG dimension/px em primitive, semantic e component, preservando valores e aliases. Auditoria independente comparou 539 folhas e as 20 constantes Kotlin existentes; nenhuma diferença de valor. Novos testes exigem tipo, tamanho positivo integral e line-height compatível. Nenhuma fonte Kotlin, componente, API, Figma ou default visual alterado. A maturidade não recebe créditos novos; não há alteração do fingerprint Android. Estado: WAITING_FOR_EXTERNAL_RESULT para execução real do gerador/testes e CI; não fechar P0-07. Revisão de geometria ainda sem nova execução Android observada no SHA da correção; não inferir sucesso.

## P0-13 — inventário e guard geométrico de símbolos

Auditoria preparatória documentada em [P0-ICONOGRAPHY.md](P0-ICONOGRAPHY.md): 11 vetores originais, 13 aliases Material, 8 nomes coincidentes e limites de traço de todos os originais dentro da grade 24×24, calculados incluindo extremos cúbicos. Adicionado teste estático de geometria, inventário e compatibilidade Back. Identificada divergência horizontal/vertical de More, cinco aliases sem símbolo original e ausência de pares selecionados. Estado: REVIEW / preparação; P0-10 ainda aguarda revisão Android, então não alterar desenho nem avançar P0-14. Prancha real e aceite pendentes. Sem crédito de maturidade. A revisão web 48866189608 ainda estava em execução; nova execução Android corrigida não observada.

## P0-07 / P0-15 — evidência web e kit de conteúdo

A candidata web [48866189608](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48866189608) passou para 1f4ec47, incluindo bridge, referência estática, compilação Kotlin e gate Chromium de materiais SkSL/fallback. O log observado não confirma execução da suíte Python completa de tokens nem revisão Android; manter P0-07 em validação. A revisão de iconografia web 48866820864 está enfileirada. P0-15: criado [kit neutro](P0-CONTENT-ART-DIRECTION.md) com seis fixtures bilíngues, dois SVGs originais sintéticos, proveniência, alternativas textuais, estados sem mídia e quatro janelas cover que preservam a região protegida (auditoria matemática independente passou). Testes Python adicionados, ainda sem execução CI confirmada. Estado REVIEW: renderização Android, mídia real autorizada e parecer visual pendentes. Nenhum componente ou aparência de produção alterado; sem crédito de maturidade. A revisão Android de P0-10 continua sem nova execução observada.

## P0-07 / P0-13 / P0-15 — execução estática confirmada

Na revisão [33af92e2](https://github.com/felipeolimadev/Design-System-NOUS/commit/33af92e270d9bc21fc9754a1d06a32620786bd9a), 11 blobs Git foram copiados para diretório temporário e seus SHA-1 Git conferidos antes da execução Python via SentinelX (sem instalar projetos ou alterar configuração da VM). Resultado real: generate_tokens.py --check passou; test_spatial_tokens.py 25/25, test_iconography_geometry.py 4/4, test_content_kit.py 4/4, total 33/33. As três suítes e o check do gerador passam a integrar a etapa existente de validação da revisão Android, sem alteração de triggers ou da matriz. A candidata web [48866820864](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48866820864) passou em 404a512; a candidata 48867483151 ainda estava em execução. Revisão Android completa [48868025931](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868025931), scope full, APIs 29/35, disparada na revisão 33af92e2, confirmada queued; cobre a correção JVM/RTL e restauração de fonte. Não é ainda evidência de renderização, aprovação visual ou execução do novo preflight no GitHub. P0-07 permanece REVIEW (handoff Figma e revisão), P0-13 e P0-15 REVIEW (evidência visual pendente), P0-08/P0-10 WAITING_FOR_EXTERNAL_RESULT. Nenhum componente ou valor mudou; não alterar maturidade.

## P0-10 — correção de fronteira entre módulos

A revisão [48868025931](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868025931), SHA 33af92e2, passou pela etapa de testes JVM de geometria/foco nas APIs 29 e 35. Ambas falharam posteriormente em :spatial-sample:compileDebugKotlin, P0StudyLab.kt:89: NousGeneratedTokens é internal na biblioteca. O espécime de superelipse agora recebe CornerSize de SpatialGeometry.panel.topStart, API pública, e resolve o raio no tamanho/densidade efetivos. Mantém o raio de 28dp, o clamp existente e as mesmas equações; não expõe tokens internos nem altera a biblioteca. Sem capturas válidas dessa execução. P0-10/P0-08 aguardam nova revisão Android no SHA corrigido; nenhum crédito de maturidade.

## P0-10 — prevenção de regressão de fronteira Kotlin

Revisão completa [48868796883](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868796883) disparada em af9c80a775f9b0071ea2dae2ca6ce16815a9edf8, scope full, em execução. Novo guard estático verifica referências diretas/imports de NousGeneratedTokens em quatro módulos Android consumidores (catalog, spatial-sample, smoke-consumer, nous-benchmark), sem expor tokens internos; bridge Wasm fora desse contrato por compilar fontes canônicas no mesmo módulo. Teste executado na VM temporária: todos os 19 arquivos Kotlin consumidores conferidos por hash Git, 2/2 testes aprovados. Guard específico, não substitui compilador nem análise geral de APIs internas. Incluído no preflight futuro, sem mudança de trigger; execução já disparada usa SHA anterior e não contém o novo guard. P0-08/P0-10 aguardam resultados e capturas. Nenhuma alteração visual ou de maturidade.

## P0-08 — variante de tamanho óptico (estudo)

Revisão [48868796883](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868796883) no SHA af9c80a passou pelos builds nas APIs 29/35 e está executando instrumentação. Preservada sem cancelamento. Novo espécime D usa a mesma Source Serif 4 embarcada e FontVariation.opticalSizing(style.fontSize) nas seis funções display/headline, preservando pesos, métricas, família das demais funções e fonte técnica; sem tocar NousFonts, tokens ou defaults. Referência API: https://developer.android.com/reference/kotlin/androidx/compose/ui/text/font/FontVariation#opticalSizing(androidx.compose.ui.unit.TextUnit). O tamanho óptico efetivamente resolvido e o efeito no Android ainda precisam ser verificados (a fonte contém eixo opsz 8–60; não assumir resultado fora dessa faixa). Jornada e testes de escala agora incluem D; capturas separadas 100/130/200% para A e D em ambos os temas e prancha de quatro variantes. A nova instrumentação precisa de compilação e captura real no novo SHA; nenhuma aprovação, evidência antiga reutilizada ou alteração da maturidade. O laboratório mudou apenas para comparação controlada; screenshots pendentes.

## P0-07 — mapeamento verificável para Figma

Gerador de handoff independente, não mutante, mapeia 539 folhas DTCG em 499 variáveis candidatas, 6 coleções e 346 entradas alias. Preserva Light/Dark, Default, RGBA e unidades semânticas; testa destino/mode de alias, cobertura e determinismo. Executado via VM temporária sobre os blobs exatos do gerador e tokens no SHA e1fd7f02814016577995ce3a1aa01a29f9c4058e: 4/4 testes aprovados. Integrado ao preflight Android existente. Não é payload REST nem comprovação de paridade no arquivo Figma; IDs, escopos, text styles e revisão dos mestres ainda pendentes. P0-07 permanece REVIEW. A revisão Android [48868796883](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868796883) estava em instrumentação em ambas APIs; mantida sem cancelamento. Nenhuma UI/tokens Kotlin alterados ou crédito de maturidade.

## P0-05 — protocolo de revisão neutra e proveniência

Atualizada [gramática de família](P0-FAMILY-IDENTITY.md) para avaliar sete princípios em fixtures reutilizáveis, sem exigir redesign de produto. Novo inventário de capturas por SHA/run/API/schema, com hash SHA256 e igualdade de pixels. 4/4 testes Python e execução real sobre artefato histórico API35 de 48859003081: 36/36 capturas neutras, sem problemas de qualidade registrados, 6 pares de interação idênticos em repouso. Evidência preservada no SHA original; não comprova variantes atuais. Integração à revisão full; nenhuma mudança de componente, nota de maturidade ou aceite. Revisão 48868796883 continuava em instrumentação; não cancelada. P0-05 permanece REVIEW.

## P0-08 — restauração efetiva da escala de fonte (API29)

Revisão [48868796883](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868796883), SHA af9c80a: build e JVM passaram; job API29 falhou no @After de EditorialTypographyScaleTest com "font_scale key should remain absent", após a execução da verificação de escala. API35 ainda em andamento na consulta. A tentativa anterior de deletar a chave antes de recriar Activity não preservou ausência no Android29. Consolidado helper de instrumentação para os testes editorial e catálogo: registra valor armazenado e escala efetiva antes de alterações; restaura primeiro a escala original via put, recria e verifica configuração efetiva; mantém valor explícito original, ou tenta delete e recria quando originalmente ausente. Se a chave for materializada pelo framework, aceita somente o mesmo valor numérico original (tolerância 0,0001), registra a diferença de representação no log; qualquer escala efetiva incorreta ou valor inesperado continua falhando. Não prova que o framework foi a causa; esta é a hipótese a verificar no próximo run. Não afrouxa os checks de clipping, alvo ou 100/130/200%. Não altera app de produção, UI ou maturidade. A nova revisão precisa confirmar a hipótese e a variante óptica; não cancelar API35 em andamento.

## P0-04 / P0-10 — evidência parcial e diagnóstico de ANR

Revisão [48868796883](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868796883), SHA af9c80a775f9b0071ea2dae2ca6ce16815a9edf8. API35: builds e testes JVM passaram; 6 testes de jornada e 1 de escala por tema passaram. O gate full falhou posteriormente na gravação real-time, antes do primeiro clipe: find("Criar") não encontrou o controle; last-hierarchy.xml mostra diálogo Android "NOUS Spatial Sample isn't responding", last-window/last-activity confirmam ANR. Não tratar como simples erro de locator. Causa raiz do ANR não comprovada. Artefato [API35 16567504046](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868796883/artifacts/16567504046): capture-quality.json vazio, oito PNGs de geometria, pranchas reais claro/escuro inspecionadas; quatro formas aparecem sem corte evidente do conteúdo interno, distinção de curvas sutil. Evidência parcial de geometria/RTL no SHA original; não importar para portal de run falho nem declarar P0 concluído. API29 falhou na restauração de fonte, corrigida em aa38b84, reteste pendente. O recorder agora reconhece diálogo ANR do sistema, interrompe busca imediatamente sem tocar, rolar ou dispensar o diálogo e preserva logs am_anr e dumpsys activity lastanr; busca normal de Criar aceita as duas direções de scroll. 7/7 testes do recorder passaram localmente na VM temporária. Não é correção comprovada da causa do ANR, que requer novas evidências. Sem alteração de UI ou maturidade; revisão óptica ainda não executada.

## P0-08 — sincronização do contrato de capturas ópticas

Auditoria pré-dispatch no SHA 17bd1a4 detectou contagem antiga de 59 PNGs/tema. A nova variante D acrescenta uma captura de fator e três escalas (100/130/200), total esperado 63/tema, 126/API, excluindo catálogo. Atualizado coletor e teste de pranchas: quatro colunas para geometria e tipografia, existência das pranchas ópticas, falha para escala original/óptica ausente e variante D ausente. 4/4 testes Python aprovados e bash -n passou via VM temporária. Adicionada suíte de pranchas à etapa full existente antes da montagem; não altera gatilhos, UI, critérios ou maturidade. A compilação Android do estudo óptico e a restauração corrigida seguem pendentes; causa raiz do ANR não comprovada.

## P0-08 — paridade da restauração entre Kotlin e shell

Revisão [48872427368](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368) no SHA 87ad501 estava em build nas duas APIs. Identificada verificação externa antiga em spatial-catalogue-validation.sh que exigia ausência literal do font_scale mesmo após o helper instrumentado verificar escala efetiva e possível materialização do default. Novo check de armazenamento aceita ausência ou 1.0 somente quando a chave originalmente não existia; valor explicitamente armazenado exige igualdade exata, entradas inválidas e escalas residuais são rejeitadas. O sucesso de instrumentação continua obrigatório e uma recuperação após falha não transforma a execução em sucesso. 4/4 testes Python e bash -n aprovados via VM temporária, incluídos no preflight. Não cancelar revisão em andamento, que não contém esta mudança; reteste necessário se a verificação externa falhar. Nenhuma alteração de UI, paleta ou maturidade.

## P0-06 — limite conservador de contraste composto

Novo auditor de materiais lê tokens existentes: 12/12 casos sólidos >=4,5:1 (mínimo 4.896), 4/4 casos ópticos >=4,6:1 (mínimo 4.600), 500 amostras sRGB e 4/4 testes aprovados. Incluído no preflight Android. Modelo offline não mede pixels ou shaders e não altera UI, tokens, maturidade nem fecha P0-06. Revisão [48872427368](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368) compilou nas APIs 29/35 e executava instrumentação; mantida sem cancelamento.

## P0-06 — desvio de contraste renderizado

Auditor de pixels de campo neutro executado em quatro PNGs API35 históricos do SHA af9c80a (run 48868796883), três testes do auditor passaram. Texto medido passa, contorno normal falha 3:1 nos dois temas, erro passa. Causa confirmada em nousFieldColors: Border decorativo sobrescreve outline funcional. Ver [medições e reprodução](P0-PALETTE-CONTRAST.md). Correção de campo/search e evidência atual são próxima ação; nenhum componente alterado ou crédito de maturidade nesta rodada. Revisão 48872427368 permanece em execução.

## P0-06 — contorno funcional dos campos (candidato)

Auditoria dos callers de nousFieldColors no SHA 307ac270fc145a0dfd43b4eb0b36613d6701246f encontrou NousTextField, NousSearchBar e NousPasswordField. Alterado exclusivamente contorno habilitado em repouso: Secondary no lugar de Border decorativo; preservados foco/forced (Olive), erro semântico, disabled (Border), fundo, dimensões e API. Teste JVM do resolver e contraste 3:1 em quatro fundos opacos/tema, incluído na revisão. Catálogo usa IDs existentes para field-default, field-disabled, search-empty, search-filled em ambos os temas, mantém error e três estados de senha; escopo states passa a exigir 34 PNGs e quatro pranchas. Importador mapeia os novos arquivos e estados de senha, somente para runs aprovados. Registros de maturidade dos três componentes atualizados; sem crédito novo, invalidação conservadora por fingerprint permanece. Nenhuma alteração Figma, apps consumidores ou portal. Capturas atuais e aprovação pendentes; a matriz anterior 48872427368 continua em execução no SHA antigo. Não publicar como visualmente aprovado.

## P0-08 / P0-10 — API29 aprovada, evidência óptica focalizada

[48872427368 / API29 16569731283](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368/artifacts/16569731283), SHA 87ad5010b050ebec0e430401703f1dc4d726309e: job success, 40/40 fatores neutros sem issues, capture-quality vazio, 12 testes de jornada + 2 de escala aprovados, 10 MP4, configuração font_scale ausente antes/depois. API35 ainda em andamento na consulta. Comparação direta dos PNGs A/D, ambos temas, pranchas factor e 100/130/200%: dimensões 974×1809 e 0,0% de pixels com diferença >8 por canal em todos os oito pares. Inspeção mostra que viewport da escala omite o início (display/headline) onde ocorre o ajuste; não concluir que opsz não funciona nem que existe diferença. Captura agora dois papéis afetados (displayLarge, headlineLarge) por nó, depois da verificação de visibilidade/clipping existente em cada escala/variante; 24 PNGs adicionais por API em subdiretório typography-roles, 12 pares e quatro pranchas, sem alterar contrato de 63 capturas/tema. Igualdade exata é diagnóstico, não aprovação; falta compilar e coletar evidências do novo teste. 5/5 testes Python de pranchas e bash -n passaram. Nenhuma UI alterada nem crédito de maturidade. Nova revisão isolada states [48875134858](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48875134858) disparada no SHA 19a2d25003b196698bdec72c385a17d9bb60de43 para os três campos; não cancelar full. Não importar run full antes de conclusão global bem-sucedida.

## P0-04 — comparação por relógio lógico Compose

[48872427368 / API29 16569731283](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368/artifacts/16569731283), SHA 87ad501: inspecionados arquivos e metadados de oito clipes screenrecord (cinco jornadas congeladas e três Living Selection). Os clipes de seleção registram Salvos (hold 300ms), Lidos e Todos, 720×1600, duração 11,26–12,38s, erro null. Dois MP4 de qualidade adicionais. Não houve decodificação de vídeo nesta rodada (VM sem ffmpeg); cadência do arquivo não prova fluidez. API35 full e states 48875134858 permaneciam em instrumentação na consulta. Implementado teste LivingSelectionClockTest sobre Activity debug e espécime real, sem mudar UI: clique semântico Todos→Salvos, relógio Compose congelado, amostras antes e após avanços de 32/80/400ms, seleção semântica e alvo 48dp verificados no teste, tempos lógicos efetivos registrados. 12 PNGs + 12 timestamps por API, separados; auditor valida presença, dimensões, monotonicidade e mudança de seleção, registra igualdade intermediária/final sem inferir aceite. 4/4 testes Python sintéticos e bash -n passaram na VM temporária após corrigir geração do patch shell. Kotlin e capturas não executados. Não cobre deformação durante toque, reduced motion, tema escuro ou fluidez física. Nenhum componente visual/maturidade alterado; não cancelar runs existentes.

## P0-06 — evidência renderizada dos campos corrigidos

A revisão completa [48872427368](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368) passou nas APIs 29/35 no SHA 87ad501; a revisão isolada [48875134858](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48875134858) passou na API35 no SHA 19a2d25003b196698bdec72c385a17d9bb60de43. 66 capturas originais do catálogo full e 34 states com manifestos sem issues; importadas nessa ordem, 74 nomes únicos arquivados, hashes SHA256 conferidos. Importador ampliado para foco real, fonte 130/200 e detentes, sem aceitar nomes desconhecidos. Pranchas reais de texto, busca e senha inspecionadas em ambos os temas. Nas regiões de borda x=0..34/y=40..129 dos PNGs originais da revisão states, a cor Secondary exata está presente em todos os cinco espécimes habilitados (normal, busca vazia/preenchida, senha oculta/visível) por tema, com contraste mínimo contra Surface e Canvas de 5,101:1 claro e 7,791:1 escuro; erro 7,093:1 / 8,249:1. Disabled preserva Border, sem aplicar seu contraste ao estado ativo. Cálculo usa cores sRGB opacas amostradas, não bordas antialias ou todas as condições. Evidência parcial: foco real e fonte ampliada do full são anteriores à correção, não atestam o novo SHA. Atualizada maturidade dos três campos com critérios parciais sem crédito integral; aprovação visual, hardware e matriz pós-correção pendentes. Nenhuma UI alterada nesta rodada. Publicação Web somente pelo candidato validado existente.

## P0 — correções de integração da evidência e bridge

Candidatas web [48874838758](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48874838758) e [48877192162](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877192162) falharam respectivamente na compilação do bridge (helper nousUnfocusedFieldBorder entrou no cabeçalho comum de três slices) e na referência estática (regex rejeitava dark-button-font130.png). Corrigido limite de origem canônica do slice de campos, teste compara o trecho completo e impede duplicação nos slices de seleção/instrumentos; validador aceita dígitos nos nomes mantendo verificação de hash. Corrigido também glob do coletor full que duplicaria os novos crops tipográficos na raiz e quebraria contagem 63. Testes bridge 2/2, bash -n e referência estática com 74 evidências/16 componentes/71 páginas passaram na VM temporária. Nenhuma mudança UI, shaders, layout, gatilhos ou maturidade. Compilação Wasm/Chromium e publicação Pages continuam dependentes da candidata automática. Matriz Android pós-correção pendente.

## P0-15 — espécimes neutros Android

Kit original traduzido em dois VectorDrawables debug a partir dos SVGs canônicos, com hash da origem e check de regeneração; conversor limitado aos elementos e atributos do kit, falha em elementos desconhecidos. Activity debug ContentKitReviewActivity usa NousMediaCard, NousSkeleton, NousEmptyState, NousButton e Image nativo com Fit/Crop; nove fixtures (ilustração, quatro recortes, contain, loading, empty, indisponível). Sem rede, fotos reais, dados pessoais ou componentes de produção alterados. Teste instrumentado prevê 18 PNGs por API em pasta separada, conteúdo alternativo informativo, estados sem imagem, ações de exemplo e alvo 48dp; claro/escuro e transparência/movimento reduzidos. Gate full coleta e verifica PNGs; não muda contagem dos espécimes anteriores. Executados generator, --check, quatro testes estáticos do manifesto e bash -n; Kotlin e capturas ainda não executados. A matriz [48877768501](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877768501) está no SHA anterior, não cancelar. Fonte ampliada, comparação visual de crops, mídia real licenciada e aceite permanecem pendentes. Não alterar maturidade.

## P0-13 — prancha Android neutra (preparação)

Evidência anterior P0-10: matriz full 48872427368 aprovada em ambas APIs no SHA 87ad501, incluindo geometria/RTL; aceite final e revisão pós-correção permanecem abertos. Preparado catálogo debug dos onze NousSymbols em 16/20/24/32dp, três famílias e temas claro/escuro; comparação de Back legado auto-mirrored com Search original em LTR/RTL, seleção com check e semântica de radio sem depender apenas de cor. Não são novos pares de glifos preenchidos; nenhum vetor/API de produção alterado, P0-14 não iniciado. Teste instrumentado prevê verificar 88 tamanhos nominais (44/tema), visibilidade, alvos 48dp e seleção, capturar 18 PNGs/API separados. Auditor de evidência confere presença, dimensões, SHA256, diferença de seleção e registra igualdade/espelhamento exatos como diagnóstico, não aprovação óptica. 4/4 testes geométricos originais e 3/3 testes sintéticos do auditor passaram; bash -n passou; Kotlin e captura real pendentes. Candidata web 48877769060 passou, Pages 48878588780 em andamento na consulta; full Android 48877768501 em instrumentação, não cancelar. P0-10/P0-13 continuam abertos, sem crédito de maturidade.

## P0-15 — fidelidade da conversão de vetores

Auditoria independente do gerador debug: adicionados testes de sincronização exata dos dois VectorDrawables com os SVGs por hash, quantidade/ordem de elementos, viewport, herança de cor, traço, transparência, arcos e dimensões ímpares. Conversor agora rejeita paint não suportado, caps inválidos, geometrias negativas/não finitas e viewport degenerado; mantém subset explícito, não é sanitizador geral de SVG. Os dois recursos existentes permanecem byte a byte iguais (generator --check passou). 4/4 testes novos e 4/4 do kit original passaram na VM temporária; adicionada suíte ao preflight. A matriz 48877768501 continuava em instrumentação; não cancelar. Sem alteração visual, novos PNGs ou maturidade; Android, crops renderizados, fonte ampliada e aprovação pendentes. Candidata web 48877769060 passou, publicação 48878588780 ainda não confirmada.

## P0-10 — geometria renderizada: invariância interna

[Auditoria de pixels](P0-GEOMETRY-PIXELS.md) em 16 PNGs reais do SHA 87ad501, APIs 29/35 e ambos temas: 12/12 comparações internas idênticas, contornos distinguíveis. 4/4 testes do auditor aprovados. Evidência histórica de layout específico; P0-10 segue REVIEW, não prova clipping geral nem aceite. Nenhuma UI, maturidade ou CI alterada. Pages 48878588780 concluído com sucesso; matriz Android 48877768501 em instrumentação na consulta.

## P0-10 — teste de dimensões e aninhamento nativos

Acrescentada verificação instrumentada à jornada isolatedArtFactors existente (mesmo número de testes/capturas). Reutiliza os outlines reais de SpatialGeometry.content/panel/editorial/capsule e a superelipse experimental; exposta apenas como internal no módulo sample, sem API pública nova. Seis dimensões (48×32, 48×48, 120×48, 320×160, 600×120, 840×200dp), densidades 1/2,625/3 e LTR/RTL: 180 casos de limites de Path Android, presença do centro e máscara Region dentro dos limites, 120 casos de conteúdo 12dp com inset de 16dp sem protrusão. Cápsula excluída do contrato de inset fixo por raio percentual; dimensão com espaço interno nulo não é avaliada como aninhamento. Contagens calculadas do produto cartesiano, não resultados de execução. Checks usam máscaras inteiras nativas e não medem antialiasing, concentricidade perceptual, layout responsivo completo nem aceite. Nenhuma alteração de desenho de produção. A matriz [48877768501](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877768501) ainda está em instrumentação no SHA anterior; novo Kotlin/teste aguardam próxima execução. P0-10 continua REVIEW, sem maturidade.

## P0-08 / P0-04 — evidência API29 de óptica e relógio lógico

[48877768501 / API29 16572256079](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877768501/artifacts/16572256079), SHA b3ffdac6220bf5bd0c3afdb3cdab450bcfac0d2d: job success; capture-quality vazio, 40/40 fatores neutros sem issues. Revisão API35 ainda em execução na consulta; não importar como matriz full aprovada até conclusão global. Optical-role-review.json registra 12/12 pares A/D diferentes em ambos temas e 100/130/200%; pranchas displayLarge claro e headlineLarge escuro inspecionadas. DisplayLarge A/D: 468/436px de largura (100/130%, redução 6,84%) e 512/475px (200%, redução 7,23%), alturas iguais por escala (173/173/194px). HeadlineLarge conserva dimensões de cada par (868×227/228/279px) mas difere em pixels. Isso demonstra alteração renderizada, não comprova escolha óptica ideal ou valor de eixo efetivo. Não confundir igualdade de dimensões entre 100/130% com erro de escala: requer revisão específica da configuração e escala não linear. Clock-motion-review.json: 3/3 variantes sem issues; timestamps reais 0/48/128/528ms. A igual ao estado final aos 48 e 128ms; B/C diferem do final nesses dois pontos. Prancha de capturas temporais inspecionada. Não mede FPS, deformação física ou preferência entre B/C. Nenhuma promoção de defaults, aprovação visual, crédito de maturidade ou nova captura neste commit. P0-04/P0-08 continuam REVIEW. Nova revisão full necessária para conteúdo, iconografia e matriz geométrica posteriores a b3ffdac.

## P0-04 — isolamento de gravação

Run [48877768501](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877768501), SHA b3ffdac6220bf5bd0c3afdb3cdab450bcfac0d2d: API29 success, API35 failure após instrumentação. Logs am_anr e lastanr confirmaram timeout de 5004ms em FocusEvent(hasFocus=true) da MainActivity após launch; causa interna ainda não determinada. Revisão full passa a usar dois boots separados no mesmo job/API/APK: instrumentação primeiro e movimento em emulador sem snapshot, com instalação e arquivo motion-device.txt próprios. Não repetir ou esconder ANR: falha do primeiro gate impede segundo; falha do vídeo continua fatal; diagnósticos incluem DropBox data_app_anr, CPU/memória do emulador descartável. Timeout do job 45min para acomodar segundo boot. Sem mudanças de trigger, app ou política de aceite. 16 testes do dispatcher e 7 do recorder passaram na VM temporária; novo fluxo real ainda não validado. Evidências ópticas e de relógio registradas no commit anterior 9735ef1, preservadas. Sem mudança visual ou de maturidade.

## P0-11 — preparação de contrato de composição

[Gramática candidata](P0-COMPOSITION-GRAMMAR.md): três estudos A/B neutros e política aritmética com tokens existentes, cinco larguras, três escalas e LTR/RTL; 90 combinações verificadas e 5/5 testes passaram. P0-10 ainda REVIEW, sem promoção de API/tokens e sem implementar telas de apps. Capturas e comparação A/B reais dependem do gate geométrico. Matriz Android 48881340128 estava em testes JVM na consulta.

## P0-09 — preparação de numerais técnicos

[Auditoria de fontes incorporadas](P0-TECHNICAL-TYPOGRAPHY.md): Manrope/Source Serif 4 possuem GSUB tnum e todos os sinais técnicos amostrados; hashes e OFL existentes confirmados. Manrope padrão tem avanços proporcionais. Adicionado diagnóstico nativo de nove configurações à jornada tipográfica existente; execução Android pendente. Sem fonte nova ou alteração de produção, visual e maturidade. P0-08 ainda REVIEW; não promover política técnica. Matriz 48881340128 em instrumentação na consulta.

## P0-06 — variações minerais candidatas

[Exploração mineral](P0-PALETTE-CONTRAST.md): 8 combinações de quatro acabamentos e dois temas; cálculo com tokens e guard existentes, 4/4 testes passaram. Sem alteração de defaults, cores semânticas ou produção. Renderização/aceite pendentes.

### P0-06 — espécimes Android de gradiente mineral

Gerador debug deriva as oito amostras do auditor anterior, quantiza também extremos RGB8, revalida contraste mínimo 4,5:1 e exige sincronização byte a byte no preflight. MineralReviewActivity usa tipografia e geometria semântica existentes, conteúdo idêntico, três stops sólidos e pares de foreground do relatório; mostra cores semânticas canônicas separadamente. Não é o renderer procedural de SpatialSurface, não muda produção, não compara shader nem aprova variação. Teste instrumentado prepara oito PNGs/API, verifica bounds visíveis; coletor exige arquivo e sucesso da instrumentação. Quatro testes Python e check do gerador passaram, bash -n passou. Kotlin/capturas ainda pendentes. Matriz 48881340128 em instrumentação no SHA anterior; não cancelar. Sem alteração de maturidade.

## P0-05 · Revisão visual 01

[Escolha, detalhe e precisão](P0-ORGANIC-REVIEW.md). Candidatos em revisão. Capturas e validação no Android pendentes.


**R122 (G02) — IN_PROGRESS:** R121 passou matriz e web e teve aceite visual na galeria; validação física G32 pendente. R122 propõe pressão de botão direcional com teste e comparação nativa; aguardar provas antes de promover. G30, G27 e G13/G14 continuam na fila.


**R123 (G30) — IN_PROGRESS:** R122 com matriz Android e Web aprovadas, proprietário autorizou próxima etapa. Estudo de instrumentos separado dos defaults; seis provas de gesto, extremo, restauração e RTL/200% aguardam CI e avaliação visual. Haptic do dial existente; feedback discreto no slider por degrau e avaliação física continuam pendentes.


**R124 (G30 dial) — IN_PROGRESS:** rejeição explícita da trilha R123; substituir somente proposta do dial por coroa silenciosa, mantendo R123 para A/B e slider intacto. Aguardar provas de contraste, gesto e galeria; não considerar G30 aprovado como conjunto.


**R125 (G27) — IN_PROGRESS:** R124 matriz Android/Web verde e direção visual da coroa aprovada pelo proprietário. Menu candidato de origem sem promoção, quatro testes de janela e captura e unidade de posicionamento; aguardar CI, prova visual, teclado/IME/foco e dispositivo físico. G13/G14 navegação em seguida.


**R126 (G27) — IN_PROGRESS:** R125 verde, prova visual da abertura insuficiente; refinamento D3 Motion Pro autorizado. Mola, outline arredondado real e testes de quadros intermediários; aguardar CI e avaliação. Sem promoção de padrão ou maturidade.


**R127 (G27) — IN_PROGRESS:** R126 API29/31 verdes, API35 prova intermediária intermitente e Web falha de resolução Kotlin. Correção da sincronização da captura real e amostragem limitada; manter prova de diferença e dimensão, não rebaixar gates. Revalidar matriz e Web antes da galeria.


**R128 (G27) — IN_PROGRESS:** R127 Web/API31 verdes; API29/35 dependências UTP indisponíveis e API29 comparação visual excedeu heap Java. Corrigir alocação para O(largura), mantendo comparação integral e limiar; reexecutar CI sem mudar versões/gates. Avaliação visual pendente.


**R129 (G27) — IN_PROGRESS:** R128 matriz Android verde, problemas visuais confirmados; refinamento de contorno único, origem medida e revelação integral autorizado. Aguardar CI e galeria. Não promover defaults.


**R130 (Sample físico) — IN_PROGRESS:** página debug de teste físico dos cinco candidatos, build manual assinado autorizado. Aguardar APK/assinatura e avaliação física; não promover defaults. G27 sombra e captura RTL pendentes, G13/G14 após revisão.


**R132 · I00 — IN_PROGRESS:** inventário R130 confirmado, escopo físico de QA normal isolado, prova A/B claro/escuro de cinco componentes e isolamento AAR. Aguardar execução/capturas; I01 liberada pelo inventário. Nenhum default alterado.


**R133 · I01a — IN_PROGRESS:** núcleo puro de decisão com tabela de capacidades, limite Long, envelope e fallback, geração Wasm canônica, testes unitários; A intacta. I00 49335104169 pendente. Próximo I01b (adaptador e fixture real A/B); I02 pode usar contrato congelado. Sem maturidade ou paridade inferida.


**R134 · I00/I01b — IN_PROGRESS:** matriz I00 verde, artefatos reais com discrepância de apresentação de alguns estados claros; preservar e corrigir prova sem mexer candidatos. I01 B ligado ao Reference real, capacidade Android e fallback seguro, Web B conservador até prova Skiko; testes A/B pendentes. A e R129 intactas.


## R135 · I01c/I04a/I05a: SpatialSurfaceImpl candidato consome plano e acabamento resolvido (A preservada); Web B conserva fallback sem prova de Skiko. Classic e I01 P1a completos ainda pendentes. ContactFrame observa InteractionSource existente, normaliza origem, centro para teclado, sem detector concorrente, sem inferir velocidade; mesma animação 90 ms/900, candidato físico G02 sem deslocar texto, sombra 1−0,55p, opt-in somente bridge debug. I05 intenção efêmera monotônica, 250 ms, ticks de passo 60 ms, sem throttle em toggle; liga dial e SpatialTactileSwitch sob flag, preserva M02 e gancho. Testes de origem/expiração/veto e confirmação; não equivale a atuador físico. I04/G02 e I05/G30 parcialmente implementados, integração das demais peças e prova RGB pendentes; I07 depende desses gates. I02/I03/I06/I08/I09 permanecem abertos. R133 Web 49335619281 e R134 Web 49337260062 success, matriz Android R134 49337348196 ainda em andamento na leitura. Sem alteração de menu R129, Haze, programa, maturidade ou padrões. Compilar apenas ao final do lote.


## R136 · I01d/I02a/I03a/I06a: Classic candidato resolve plano, conserva presets próprios, estimatedBackdrop, proteção conservadora e caminho A. Skiko B permanece conservador. I02 preserva shader canônico e acrescenta teste de objetos independentes e tempo de construção em ns (não mede compilação de driver/draw/jank, nenhum resultado alegado); medições P4, isolamento rasterizado e contagem de recursos por nó pendentes. I03 núcleo puro de diagnóstico 12×12, Y linear, busy, alfa sobre base, envelope do fornecedor obrigatório, geração/tempo, segurança e histerese; sem readback e sem ativação visual antes de I01. Não reduzir safeScrim, nenhuma prova pixel composta inferida. I06 conserva R129 integralmente e retém todos os PNGs fixos 80/112/144, com limiar original intacto; IME/RTL e foco pendentes, alteração de sombra bloqueada. Haptics e contato ainda exigem validação real I04/I05; I07–I09 não promovidos nem fechados por implementação parcial. Compilação do lote apenas após atualização final da branch. Sem alteração em dependências, assinatura ou maturidade.


## R137 · revisão de integração antes de compilar: Classic B lê estilo e decisão do plano único; histerese I03 exige duas leituras válidas distintas espaçadas 200ms na mesma geração, sem reutilizar voto anterior; dial invalida gesto ao trocar gate. I04 prova real extra de botão compartilhado em claro/escuro, dimensões e posição de rótulo constantes, cancelamento e restauração exata, 12 PNGs adicionais por API. I02 execução do teste de construtor no escopo físico manual, log de ns sem alegar GPU. R134 Android APIs 29/31 concluídas verdes, API35 ainda em andamento na leitura; Web R134 verde. I07/I08 aguardam prova de contato e intenção; I09 gate V08 e aceitações pendentes. I10 atualiza registro por rodada, não altera maturidade. Encerra lote executável desta sessão e inicia build/validações no SHA final. R129, M02, R124, R130, Haze e shaders preservados.
