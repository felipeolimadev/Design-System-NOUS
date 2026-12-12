# NOUS · Direção de design e execução para agentes GPT Sol

> **Direção vigente após R19.** Leia [NOUS-M3](docs/NOUS-M3.md) para o escopo dos 37 destinos, fila G00, fichas, materiais, movimento, navegação do Sample e redesign da Reference. Substitui as instruções conflitantes de sequência e de arquitetura desta edição. As seções 01, 04 e os apêndices A–D preservam o contexto histórico. O patch D já foi integrado. Use o prompt atualizado em E.

**Edição de transferência · 11 de dezembro de 2026 · Felipe Oliveira Lima**  
Biblioteca Organic Spatial · Android Compose, Figma e NOUS Reference · Versão de referência [8053685](https://github.com/felipeolimadev/Design-System-NOUS/commit/80536855b6088b2c6e2373891f3998762db52b0d)

> O objetivo é que cada interface pareça uma extensão natural da mente de quem usa. O leitor percebe o texto primeiro. Quem ajusta um instrumento vê a medida e consegue corrigi-la. Quem escolhe uma ação sabe o que acontecerá e como voltar. A identidade NOUS deve sobreviver à ausência da marca, à transparência reduzida e ao aumento da fonte.

## 00 · Como utilizar sem gastar o contexto inteiro

Felipe pode anexar este Markdown, copiar o prompt final e dizer apenas “Continue” nas rodadas seguintes. Se houver mais de um agente, distribua missões distintas pelo identificador. O responsável pela integração precisa conhecer a área de cada agente. Uma pessoa ou sessão integra as mudanças de uma rodada.

**Primeiro acesso.** Leia 00 a 03, depois o pacote da missão, a ficha da família e a seção 08. Os apêndices são consulta sob demanda. Use a busca pelo identificador exato, como `P0-11 ·`, `C10 ·` ou `M02 ·`. Com terminal, procure o título com `rg -n` e leia um intervalo com `sed -n`. Não recarregue todas as variantes nem o histórico inteiro para corrigir um botão.

Índice por linhas na edição entregue. Use os títulos caso o editor altere a numeração.

- Linha 8 · 00 · Como utilizar sem gastar o contexto inteiro
- Linha 34 · 01 · Estado de transferência e primeira ação
- Linha 51 · 02 · Protocolo de autonomia e de economia
- Linha 66 · 03 · Limites de produto, papéis e arquivos
- Linha 90 · 04 · Missões prontas para delegar
- Linha 141 · 05 · Direção de arte e critérios de decisão
- Linha 191 · 06 · Materiais, óptica e movimento
- Linha 218 · 07 · Simplificar sem perder comportamento
- Linha 239 · 08 · Validação, commit e transferência
- Linha 318 · 09 · Distribuição entre chats
- Linha 329 · A · Backlog operacional completo, organizado por dependência
- Linha 1527 · B · Fichas das 19 famílias e mapa das 71 APIs
- Linha 2162 · C · Formulário de repasse entre agentes
- Linha 2181 · D · Rascunho recuperável da M02
- Linha 2371 · E · Prompt inicial para copiar no GPT Sol

**Ordem de autoridade.** As instruções atuais de Felipe orientam a execução. Confira o contrato atual em `AGENTS.md`, as decisões datadas, o arquivo de trabalho e os resultados do SHA relevante. Este documento organiza as decisões e propõe uma direção. A tabela histórica do apêndice preserva as tarefas, inclusive itens adiados. Ela não substitui decisões posteriores, nem autoriza publicação estável. Em conflito real, isole o item e avance em trabalho independente.

## 01 · Estado de transferência histórico (R1)

- Repositório [felipeolimadev/Design-System-NOUS](https://github.com/felipeolimadev/Design-System-NOUS/tree/experiment/organic-spatial). Usar a branch existente `experiment/organic-spatial`. Não criar outra, forçar push, alterar main, apagar branches, tags ou trabalho concorrente.
- [Catálogo no Space](https://chatgpt.com/space/page_137e2e573f908191bad1de768622b20d) e [Component Library — Candidates no Figma](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=7-158). O Figma orienta a arte. O Sample experimental permite testar a proposta no Android antes da aprovação. Resultado melhor no Android deve voltar ao mestre para decisão explícita.
- A rodada R1 terminou em um commit de 12 arquivos, `80536855b6088b2c6e2373891f3998762db52b0d`. O pai é `dfbdb503a3f8503b59a7dd55dea577a3d04f6de2`. Verificar se já há novos commits. Não reaplicar R1 nem reverter mudanças posteriores.
- A R1 reuniu opções em um trilho com marca de largura reservada, alinhou o cartão expansível ao início com seta e ações assistivas, acrescentou sobrecarga com `enabled` ao slider de precisão, anunciou a leitura formatada e substituiu no estudo P0 a viagem do fundo pela expansão local na opção escolhida. O seletor público e o estudo de movimento são implementações distintas. O estudo não comprova animação de produção.
- Evidência local da R1. 174 testes Python passaram, a validação estática cobriu 71 páginas, 342 variantes e 19 famílias, e 43 arquivos Kotlin passaram por análise sintática. A resolução local do plugin Kotlin Multiplatform 2.4.21 falhou por conectividade. A análise de sintaxe não substitui compilação. As 74 imagens do acervo estático eram históricas.
- Na última consulta, o candidato web e os três jobs de dispositivos (29, 31 e 35) terminaram com sucesso. Os dois jobs de revisão visual (29 e 35) ainda estavam em andamento. A inspeção dos artefatos cabe à M01. Verifique também se existe execução mais recente com o mesmo SHA e escopo. O arquivo anexado não atualiza seu estado sozinho.

| Execução R1 | Inspecionar | Saída exigida |
|---|---|---|
| [Web 48885122457](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48885122457) | Kotlin/Wasm, Chromium, shaders, documentação | Identificar etapa, SHA, conclusão e relação com Pages. Candidato bem-sucedido e publicação concluída são eventos distintos. |
| [Revisão 48885292292](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48885292292) | API 29 e 35, montagem, testes, capturas, relógio e vídeo | Abrir os artefatos mesmo se uma etapa posterior falhar. Registrar falha separadamente. |
| [Dispositivos 48885313107](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48885313107) | API 29, 31 e 35 | Confirmar no XML os testes de expansão, seleção e slider desabilitado. Procurar os PNGs editorial-light e editorial-dark. |

**R2 interrompida por pedido do proprietário.** Há quatro arquivos modificados em uma cópia local da R1. Nenhuma mudança da R2 foi publicada por esta sessão. O apêndice D contém o diff integral, para que outro ambiente possa recuperá-lo. O rascunho não foi compilado nem aprovado. Se o conteúdo já estiver presente, não aplicar novamente.

## 02 · Protocolo de autonomia e de economia

Modo noturno autônomo. Durante toda a sessão não me faça perguntas, não solicite confirmação e não aguarde outra mensagem entre rodadas. Decida sozinho dentro do escopo reversível autorizado. Ao terminar uma rodada, inicie a próxima imediatamente enquanto houver trabalho executável. Se precisar de decisão reservada, credencial, hardware ou acesso, preserve o estado aprovado, avance com candidato isolado quando permitido, registre a pendência uma vez e siga outro item. Nenhum silêncio equivale a aprovação. Não contorne permissões. Não encerre para apresentar apenas um plano ou relatório intermediário.

Este modo substitui pedidos de confirmação e perguntas dos roteiros antigos. Assim que receber a missão ou “Continue”, execute o ciclo abaixo. Ao aguardar CI, use o tempo em itens independentes. Se uma falha se repetir, mude a hipótese, examine a causa e evite repetições sem evidência nova. Se não houver mais trabalho independente e ainda houver CI relevante em curso, acompanhe-a com intervalos razoáveis dentro da sessão. Não crie loops externos nem automações agendadas.

Registre no handoff de cada rodada o identificador, base, alterações, testes realmente executados, CI a verificar, dependências e próxima ação concreta. Na retomada confira a árvore e os resultados antes de executar. Quando restarem apenas bloqueios externos, deixe um balanço declarativo sem perguntas e sem alegar conclusão. Só sinalize conclusão integral quando toda a fila aplicável estiver comprovada.

1. Localize o último marcador de continuidade, a branch e o SHA remoto. Use `git status --short`, `git log -4 --oneline` e `git fetch origin experiment/organic-spatial`. Separe alterações próprias de trabalho de terceiros. Nunca faça reset destrutivo, descarte edições ou guarde mudanças alheias sem autorização.
2. Confira os resultados pendentes do SHA anterior. Leia primeiro a etapa que falhou e o trecho ao redor do primeiro erro causal. Se houve falha, resolva a causa, crie uma regressão e valide o reparo. Distinguir falha de código, indisponibilidade de infraestrutura e problema de captura.
3. Marque como concluído apenas o critério com evidência compatível. Se faltar aprovação, hardware ou permissão, registre a dependência uma vez, deixe um registro declarativo sem perguntar e continue nos itens independentes. Tempo decorrido nunca significa aprovação.
4. Selecione a maior prioridade executável dentro da fase. P0 primeiro. Antes de codificar, declare em uma frase o problema visível, a alteração e o resultado observável. Reutilize componentes existentes. Use uma composição neutra e dados sintéticos estáveis.
5. Compare o mesmo estado antes/depois. Faça correções da própria rodada antes de fechar. Uma rodada pode incluir código, teste, documentação, Figma e registros necessários para um objetivo coerente. Evite commits separados para cada arquivo e commits vazios.
6. Depois das verificações prévias, faça **um commit por rodada**. Execute a CI que exige SHA remoto uma vez para esse conjunto. Uma falha descoberta após publicar vira a prioridade da rodada corretiva. Não reescrever o histórico. Não redisparar builds por impaciência.
7. Continue na próxima tarefa independente quando houver autorização e trabalho útil. Evite monitoramento em loop apertado. Não agende automações. Quando não for possível avançar, deixe o próximo passo executável e a dependência concreta.
8. Informe só o necessário. Prefixe uma captura por tema, estado, API e SHA. No fechamento, entregue links diretos, fatos, pendências e próximo ID. Não reproduza logs inteiros. Não conceda aceite em nome do proprietário.

**Registro durável.** Use o TODO oficial e o mecanismo de maturidade existente. Se o projeto já tiver uma ficha de handoff, atualize-a no mesmo commit. Caso contrário, acrescente uma entrada curta à seção da tarefa. Para evitar autorreferência, o commit em preparação pode citar seu pai e o identificador do changelog. Registre o SHA final no chat e na próxima atualização de evidência. Nunca atribua ao pai os resultados do filho.

## 03 · Limites de produto, papéis e arquivos

P0–P7 tratam da biblioteca. Os estudos do Hub, Orbit, Folio e Lens servem de regressão. Redesenhar consumidores, migrar apps, publicar versão estável ou integrar à main exige decisão própria posterior. Preservar assinatura, segredos, versão, configuração de runners e política de disparo. Não tocar em ambientes externos sem necessidade e autorização.

| Responsável sugerido | Entrega | Pode preparar em paralelo |
|---|---|---|
| Integração | Baseline, fila, revisão de diffs, um commit, testes e registro de aceite | Coordena. Único responsável por integrar arquivos compartilhados. |
| Direção de arte | Comparação A/B, hierarquia, geometria, cor e mestres | Estudos visuais sem editar o mesmo mestre em duas sessões. |
| Compose | Primitivas, estados, acessibilidade, composição | Mudanças em famílias disjuntas. Comunicar qualquer contrato compartilhado. |
| Materiais e movimento | Perfis, contraste renderizado, resposta a gesto, fallbacks | Experimentos isolados respeitando o gate P0. |
| Evidência | Testes, captura, diagnóstico de regressões e auditoria independente | Revisão somente leitura enquanto outra sessão edita. |
| Referência web | Ponte canônica, documentação, Wasm e Chromium | Testar fonte sincronizada. Não reimplementar o componente em HTML. |

Esses papéis podem ser executados sequencialmente por um único GPT Sol. Se Felipe usar chats separados, cada um recebe uma missão, escopo de arquivos e SHA de partida. Retornar um diff ao integrador quando a autorização de escrita compartilhada não estiver clara. Evitar editar simultaneamente `reference/maturity.json`, `CHANGELOG.md`, o manifesto e o TODO. Ao detectar avanço remoto, comparar diffs, reaplicar apenas as mudanças próprias sobre a base atual e repetir os testes afetados.

### Mapa de fontes

- Biblioteca em `designsystem/src/main/java/com/felipeserver/nous/designsystem/`. Subpastas `foundation`, `components`, `spatial`, `patterns`, `iconography`, `motion`, `materials`. O apêndice B fornece a definição de cada API no SHA de referência.
- Laboratório em `spatial-sample/src/main/java/com/felipeserver/nous/spatial/sample/`. Comece por `P0StudyLab.kt`, `ContinuousCatalogueActivity.kt` e pelo teste correspondente em `spatial-sample/src/androidTest`. Consulte `src/debug` para pranchas isoladas. Não promover experimentos a padrão por acidente.
- Inventário em `spatial-sample/src/main/assets/figma-catalogue.tsv`. Cada registro identifica família, API, nó e eixos. Manter eixo, tema, ordem e origem rastreáveis. Verificar no Figma se o ID ainda corresponde ao mestre.
- Diretrizes em `docs/DESIGN.md`, `docs/COMPONENTS.md`, `docs/COMPONENT-CONTRIBUTION.md`, `docs/VALIDATION.md`, `docs/DESIGN-SYSTEM-FIRST.md`, `docs/ORGANIC-SPATIAL-TODO.md`. Ver também `docs/P0-ORGANIC-REVIEW.md` para R1.
- Tokens em `tokens/` e `tools/generate_tokens.py`. Editar origem canônica, regenerar, revisar diff e validar referências. Evitar alterações manuais em Kotlin gerado.
- Referência em `reference/`, `reference-playground/`, `tools/prepare_reference_web.py`, `tools/build_reference.py` e `tools/reference_maturity.py`. O extrator depende de trechos exatos de Kotlin. Sempre revisar o código gerado após mover funções ou imports.

## 04 · Missões prontas para delegar

### M01 · Encerrar R1 e separar falhas visuais de falhas do gravador

**Entrada:** SHA e três execuções da seção 01. **Saída:** tabela de resultados por API, PNGs identificados e uma decisão por critério.

- Baixar especificamente os artefatos do SHA. Conferir manifesto, nome, dimensões, integridade e tema. Não misturar APK de outra build. Comparar `catalogue/*card-collapsed*`, `*card-expanded*`, `*precision-slider-*`, `*overlay-action-sheet*` e estados do seletor. Se faltar uma imagem, registrar o estado ausente e acrescentar captura ao teste dedicado antes da próxima rodada pertinente.
- Tocar em Detalhes, abrir com teclado, recolher por ação semântica e conferir posição do foco. O título e o conteúdo começam no mesmo eixo. A seta aponta corretamente e não vira um segundo alvo de leitura. Testar títulos de duas linhas e RTL.
- Para ISO, conferir se o valor exibido e o anunciado coincidem, se a unidade está clara, se o controle desabilitado continua visível e se toque ou gesto não dispara callback. Compilar as assinaturas nova e antiga.
- No seletor, medir a posição de cada rótulo antes e depois. Verificar se o espaço reservado para a marca não desloca visualmente todas as legendas para a direita. Comparar com marca sobreposta em coluna reservada e margens equilibradas. Se houver quebra, adaptar a disposição sem reduzir o alvo.
- No relógio, abrir os quatro PNGs de cada variante A/B/C. Na passagem Todos → Salvos, Lidos permanece sem realce. A pode mudar imediatamente. B e C precisam ser avaliadas também ao pressionar, cancelar e inverter. A comparação da faixa central é específica da cena de três células. Se mudar o layout, derivar a região dos limites reais. Não remover o teste para obter verde.
- Histórico de falhas anterior à R1. A execução 48877768501 registrou ANR ao iniciar a atividade na API 35. A 48881340128 registrou falha de encerramento de screenrecord em gallery-morph na API 29. Conferir se a falha se repete antes de alterar o gravador. Inspecionar PID, retorno do sinal, saída do processo, timestamps, duração e legibilidade do arquivo. Não matar processos alheios, ignorar erros ou alongar prazos sem diagnóstico.

### M02 · Concluir simplificação dos interruptores

**Entrada:** apêndice D ou quatro mudanças locais. **Prioridade:** depois de defeitos bloqueadores de M01 e dentro da revisão P0 de estados e consistência. Se políticas posteriores limitarem produção, validar primeiro no laboratório.

1. Leia `NousInputs.kt`, `NousAdditionalControls.kt`, `NousPatterns.kt`, `SpatialTactileSwitch.kt`. Compare a árvore remota com a base da R1. O código anterior posicionava o botão ligado em 24 ou 25 dp, apesar da mesma caixa 54 × 32 dp e do mesmo disco de 26 dp.
2. Centralize uma trilha. O recuo é (32 − 26) / 2 = 3 dp. Posição ligada em LTR é 54 − 26 − 3 = 25 dp. Em RTL, usar início lógico e deslocamento espelhado uma única vez. Testar densidades fracionárias e tolerância de um pixel de arredondamento.
3. Mantenha uma linha de preferências com título, descrição opcional e área final. A linha interativa deve expor um único switch. O desenho da trilha é decorativo dentro dela. No switch avulso, preservar alvo, semântica e dimensões públicas. Evitar switch clicável dentro de outra linha clicável.
4. A versão tátil conserva duração por perfil, preferência de movimento reduzido e um pulso háptico por mudança válida. O rascunho altera estilo da legenda, desativado ligado e acabamento. Comparar com o mestre antes de aceitar. Verificar se a curva de easing e o contraste continuam corretos. Preservar a proteção de contraste da implementação espacial quando a paleta for personalizada. Centralizar o valor de duração padrão repetido no rascunho.
5. Acrescente testes de semântica e de interação. Cobrir ligado, desligado, desligado indisponível, ligado indisponível, texto longo, toque na legenda, toque no disco, tecla Espaço, cancelamento e movimento reduzido. Conferir que há exatamente uma alteração de valor por gesto. Verificar o papel de switch e leitura da descrição.
6. A ponte web extrai a fatia a partir de `@Composable` seguido de `internal fun NousSwitchTrack(`. Ao mover a função, ajustar as fronteiras e seus testes. Conferir ausência de imports duplicados, símbolos inacessíveis e dependências Android em Wasm.
7. Atualizar registros de `NousSwitch`, `NousSettingsRow`, `NousSettingsSwitch`, `SpatialTactileSwitch` e exemplos afetados de `NousSettingsGroup`. Revisar o acervo anterior, manter o SHA histórico e marcar nova revisão pendente. Atualizar testes, changelog e TODO no mesmo conjunto.
8. Aceitar quando as três apresentações compartilharem um desenho, os perfis preservarem diferenças intencionais e as capturas em claro e escuro confirmarem alinhamento. O patch sozinho é insuficiente.

### M03 · Comparar composições e remover ruído

Usar `docs/P0-COMPOSITION-GRAMMAR.md` e `tools/p0_composition_policy.py`. Verificar P0-10 antes de promover P0-11. As combinações aritméticas já calculadas não substituem capturas reais. Criar estudos neutros no laboratório. Alterar uma variável principal por comparação.

- Leitura A com cartões e B contínua. Mesmo artigo de seis parágrafos, subtítulo, autoria, progresso e duas ações. Incluir título de três linhas com acento e cedilha. Medir quantidade de texto útil visível, alinhamento da primeira linha, ausência de corte e posição após voltar.
- Coleção A com um cartão por item e B com lista agrupada. Usar oito itens, dois títulos longos, um sem imagem, dois selecionáveis e busca preenchida. Selecionar dois, conferir contagem, cancelar e restaurar consulta, posição e foco. Evitar barra contextual sobre busca sobre dock.
- Instrumento A com painéis repetidos e B com visor dominante. Fixar ISO, tempo e compensação. Ajustar, cancelar e confirmar. Os valores devem ficar próximos aos rótulos, permanecer estáveis ao mudar de dígitos e nunca cobrir a área central de interesse.
- Em cada comparação perguntar qual é a primeira coisa percebida, qual ação domina e o que pode desaparecer. Classificar cada diferença em corrigir, preservar, experimentar ou depender de Felipe. Se B falhar, não promover por preferência estética.

### M04 · Refinar fundações antes de multiplicar variantes

Execute os cartões P0 do apêndice A em ordem de dependência. Partir dos estudos existentes. Em cor e tipografia, medir o efeito renderizado antes de criar tokens. Em geometria, testar contornos, transições de raio e caixas aninhadas. Em ícones, comparar o mesmo símbolo em diferentes fundos. Na direção de conteúdo, variar imagens e densidade sem ajustar o recorte manualmente para uma única foto. A seção 05 define propostas e casos-limite.

### M05 · Materiais e movimento

Durante P0, limitar-se a validações necessárias à identidade e aos estudos autorizados. Depois do gate, executar P1 e P3 conforme dependências. Usar a matriz da seção 06. Não adicionar outra biblioteca de blur ou shaders sem demonstrar lacuna, custo e licença. Rever duplicação de efeitos em Android e Web antes de criar novos.

### M06 · Consolidar a biblioteca e as composições

Depois de satisfeitas as dependências, percorrer C01–C19 e P2. Trabalhar uma família coerente por vez. Começar pela família que mais bloqueia uma composição. Para cada entrada, mapear usos, comparar Figma e Android, decidir manter ou compartilhar a implementação e preparar testes. Em P4 e P5, substituir exemplos de produto por conteúdo neutro onde a política permitir. Respeitar itens adiados.

### M07 · Evidência e entrega

Verificar P6 e P7 continuamente onde dão suporte à fase atual. Após os gates anteriores, montar uma apresentação curta por família com antes/depois e problemas restantes. P8 é uma decisão posterior. Antes de liberar qualquer integração, Felipe precisa conhecer regressões, exceções, custo de migração e evidências ausentes.

## 05 · Direção de arte e critérios de decisão

**Identidade desejada.** Orgânica, editorial, precisa, serena, geométrica e durável. O domínio do texto, o comportamento previsível e a qualidade dos detalhes precisam sustentar a identidade mesmo em superfícies opacas. Preservar o vocabulário comum sem impor um cabeçalho e um dock idênticos a toda composição.

Os números desta seção são pontos de partida para estudos. Quando divergirem dos tokens existentes, comparar primeiro, documentar o resultado e obter a decisão exigida antes de promover. Não substituir a paleta nem as fontes aprovadas por iniciativa isolada.

| Papel | Claro | Escuro | Uso e restrição |
|---|---|---|---|
| Papel | #F4F1E9 | #20231E | Plano de leitura e espaço entre grupos |
| Superfície | #FBF9F4 | #292D26 | Agrupamento útil e controles |
| Tinta | #252922 | #F0EBDD | Conteúdo principal e ações fortes |
| Oliva | #58664C | #B8C99F | Seleção, foco e ação relevante, sem preencher toda a tela |
| Argila | #944E37 | #E2A087 | Acento editorial pontual, separado do erro |
| Suporte | #64675F | #C1C2B7 | Informações auxiliares, medir no fundo final |

- No estudo escuro do Folio, a versão com bloco verde claro grande tinha aproximadamente 26,7% dos pixels acima de luminância 0,4. A composição por tarefa ficou em 7,5%. Esses valores descrevem duas imagens específicas. Não converter em quota de luminosidade. Avaliar peso de áreas claras em contexto.
- No Hub experimental havia busca e favoritos repetidos. Na composição neutra, faça a seleção assumir o espaço de uma ferramenta anterior e preserve uma ação explícita de saída. Evitar elementos estáticos com borda de campo editável.
- No estudo de encaminhamento, separar a escolha do destino da confirmação. O identificador legível do endereço é prioridade. No visor instrumental, usar superfícies opacas onde o fundo imprevisível ameaçar o contraste.
- Direção da família para uso futuro. Hub editorial funcional, Orbit espacial contextual, Folio editorial imersivo, Lens tátil instrumental. Esses exemplos não liberam redesenho dos apps.

### Tipografia e ritmo

Testar Source Serif 4 para leitura e títulos editoriais, Manrope para controles e decisões imediatas, fonte técnica/tabular para medidas. Preferir rótulos descritivos em frase normal. Uma categoria em caixa alta, um título e um subtítulo em cada seção cansam a leitura. Remover o que repete a informação.

| Papel | Estudo de tamanho/entrelinha em sp | Conferência |
|---|---|---|
| Abertura | 36/42 | Peso e largura óptica com 1–3 linhas |
| Título principal | 30/36 | Palavra longa, acentos e ausência de linha isolada |
| Seção | 22/28 | Separação do corpo sem criar outro cartão |
| Funcional | 18/24 | Clareza em diálogos, ajustes e painéis |
| Interface | 16/24 | Legibilidade em 320 dp |
| Leitura | 18/29 | Parágrafos longos, ritmo e margem óptica |
| Ação | 14/20 | Peso próximo a 600, legível sem caixa alta |
| Apoio / metadado | 13/18 e 12/16 | Nunca encolher texto essencial para caber |

Comparar pesos que a fonte realmente disponibiliza. Conferir “Atenção.”, “Configurações de sincronização”, “0,6×”, “1/125 s”, “ISO 100”, “ISO 1600”, “−0,3 EV”. Evitar separar número da unidade e interpretar a barra de uma fração como divisor entre controles. Não inferir erro de escala apenas por dois recortes com altura semelhante.

### Composição, ergonomia e geometria

- Margens experimentais de 16 dp em largura compacta, 24 em 600 e 32 em 840. Em 840, testar leitura centralizada até 640 dp. Conferir o comprimento real da linha. Em coleção, experimentar 502 + 16 + 258 dp na área útil de 776 dp. Voltar à pilha se faltar espaço ou a fonte exigir.
- Passos de espaço 4, 8, 12, 16, 24, 32 e 48 dp. Menor distância entre título e apoio do que entre dois grupos. Revisar alinhamento óptico de ícones, margem de títulos e começo do corpo. Manter alvos de pelo menos 48 dp inclusive no modo compacto.
- Em estudos isolados, comparar campos 12–16 dp, ações 14–16, cartões 18–22 e painéis 28–32 de raio. Para cantos circulares concêntricos, começar por raio externo menos recuo. Exemplo de 28 externo, 12 de recuo e 16 interno. Reavaliar em superelipses, cápsulas e formas assimétricas.
- Separar quatro profundidades. Conteúdo sem sombra, controle com contato discreto, ferramenta elevada com sombra ambiente, painel temporário com separação clara. Retirar gradiente, sombra ou borda redundante um de cada vez. Não remover limite necessário à percepção de um campo.
- Ícones em grade 24 × 24, traço candidato de 1,8, terminações e junções arredondadas. Comparar em 16/20/24/32 dp. Ajustar peso percebido por desenho. Espelhar símbolos direcionais em RTL, mantendo a orientação de marcas. Reservar reticências para mais ações, seta para expansão, olho para visibilidade e marcador para salvar.
- Texto de interface deve explicar ação ou recuperação. Exemplos condicionais: “Use até 40 caracteres” somente quando esse limite existir, “Não foi possível carregar os artigos” quando o carregamento tiver falhado, “Tentar novamente” onde houver nova tentativa real. Não afirmar permissões ou benefícios que a aplicação não garante.

### Testes de identidade

Ocultar a marca apenas na prancha de análise, comparar em cinza, desligar transparência, reduzir movimento e substituir conteúdo curto por casos reais autorizados. Para cada condição, anotar tarefa principal, estado percebido, caminho de volta e problemas. Uma área sem textura pode ser deliberadamente a melhor solução. O acabamento premium exige consistência também em erro, carregamento, texto longo e dispositivo lento.

## 06 · Materiais, óptica e movimento

Consultar [Identidade de movimento NOUS](docs/NOUS-M3.md#identidade-de-movimento-nous) junto da matriz G01–G37. Aplicar os três ritmos, as regras de continuidade, contato, luz e interrupção ao Sample, à Reference e aos componentes. Curvas, deformações e molas novas são estudos A/B, sem aprovação automática.

| Material | Comportamento proposto | Reprovar se |
|---|---|---|
| Paper | Superfície opaca, fibra discreta, escala física uniforme | Mancha atrás de letras, repetição aparente, textura esticada ao redimensionar |
| Porcelain | Corpo sólido, reflexo acetinado, luz suave nas bordas | Parecer plástico, ter brilho que rouba atenção ou sugerir botão em texto estático |
| Graphite | Acabamento fosco e direcional, apoio a instrumentos | Faixas, ruído nas bordas, mudança de cor que afete avaliação de foto |
| Mineral | Pigmento de destaque com variação discreta | Texto perder contraste em qualquer extremo do gradiente ou dominar a tela escura |
| Frost | Difusão predominante para separar planos | Texto do fundo ainda competir, mudança abrupta ou baixa legibilidade |
| Optical | Centro legível, transmissão e refração periférica controladas | Distorcer texto do próprio controle, refletir a si mesmo ou reproduzir Frost sem benefício |

Para cada estudo, congelar fundo, texto, tamanho e posição. Comparar papel claro, tinta escura, foto saturada, texto rolando, listras de alto contraste e fundo quase uniforme. Capturar repouso, toque, rolagem e redução de transparência. Observar halos, tremor, repetição, linhas de emenda, saltos de escala e bordas serrilhadas. Medir cores compostas nas áreas críticas. Aplicar os limites do projeto de 4,5:1 para texto comum e 3:1 para informações gráficas funcionais e texto grande aplicável. Separar desabilitado e decorativo. Não usar o contraste de dois tokens opacos como aprovação do vidro.

Manter o conteúdo fora da amostra de suas próprias ferramentas flutuantes. Fallback opaco para ausência de suporte, host inválido e preferência de redução. Confirmar política de capacidade na revisão atual. Testar API 29 e 35, incluindo 31 na matriz de acessibilidade. Verificar dispositivo real antes de aprovar consumo e física. Evitar novos efeitos animados em áreas grandes sem medição. Conferir que a ponte Wasm mantém fonte dos shaders, parâmetros, alpha seguro, cache e limites de desenho.

| Evento | Intervalo inicial para ensaio | Critério durante interrupção |
|---|---|---|
| Pressão | 70–100 ms | Cancelar restaura a forma e não aciona a ação |
| Soltura | 140–200 ms | Sem rebote residual ao tocar duas vezes |
| Switch | 180–240 ms | Estado lógico único e sincronizado, sem pulso duplicado |
| Seleção | 200–260 ms | Opção intermediária nunca parece ativa |
| Menu | 260–340 ms | Origem preservada e foco devolvido ao fechar |
| Abrir painel | 300–400 ms | Acompanhar gesto e permitir reversão |
| Fechar painel | 220–300 ms | Retornar ao mesmo contexto sem recriar a tela |

Usar os tokens de movimento existentes antes de testar novos valores. Os intervalos acima não autorizam substituir tempos globalmente. Com redução ativa, conservar informação por texto, posição ou símbolo em estado estável. Uma captura em relógio lógico não mede fluidez. Vídeo permite inspecionar continuidade, e desempenho requer instrumentação específica.

## 07 · Simplificar sem perder comportamento

Antes de excluir ou unificar, liste assinaturas, chamadores, papel acessível, estados, responsividade, navegação por teclado, retorno háptico e efeitos. Compare o custo de manter duas implementações com o de introduzir uma API cheia de condicionais. Centralize primeiro o mecanismo comum e deixe os nomes públicos antigos delegarem. Remoção pública exige decisão de versão, inventário de uso e migração compatível.

| Candidatos | Decisão inicial | Como provar |
|---|---|---|
| SearchBar / SearchField | A base já é compartilhada. Manter a composição de sugestões | Digitar, limpar, carregar, selecionar e esvaziar sem perder foco |
| Switch / SettingsSwitch / SpatialTactileSwitch | Uma trilha, uma linha para títulos e dois comportamentos | M02 e um único nó de alternância por preferência |
| SettingsRow / SettingsSwitch | Compartilhar coluna, espaços e área final | Texto longo se adapta sem encobrir a trilha |
| Button / ActionButton | Compartilhar pressão, foco e hierarquia. Manter carregamento e destrutivo explícitos | Não duplicar envio, preservar largura e nome durante carregamento |
| Toolbar / ActionToolbar / SplitToolbar / SplitBar | Compartilhar cálculo de capacidade, seleção de ações e overflow | Nenhuma ação desaparece em 320 dp, RTL e fonte grande |
| NavigationBar / AdaptiveNavigation / Dock | Compartilhar modelo e seleção persistente. Renderizações distintas por espaço | Item ativo permanece identificável quando o destino vai para Mais |
| TabBar / SegmentedControl / Chip | Compartilhar acabamento onde útil. Preservar aba, escolha exclusiva e filtro independente | Leitor de tela anuncia o papel correto em cada caso |
| Sheet / DetentSheet / ActionSheet | Compartilhar superfície sólida, insets e rolagem. Preservar finalidade de cada painel | Rodapé visível com teclado e gesto de retorno funcional |
| Slider / RangeSlider / PrecisionSlider / Dial | Compartilhar trilho, formatação e regras de passo quando compatíveis | Um dedo não move as duas extremidades. Alternativa sem arrastar |
| Composer / CompactComposer | Uma lógica de submissão. Preservar multiline e compactação adaptativa | Enter, botão e teclado executam uma ação. Conteúdo sobrevive à mudança de layout |
| Scaffold / AdaptiveScaffold / SpatialScaffold | Compartilhar medição de áreas ocupadas sem impor shell universal | Sem dupla margem, sobreposição ou último item inalcançável |
| EmptyState / ErrorState | Compartilhar estrutura. Diferenciar primeira utilização de recuperação | Uma ação específica, mensagem verdadeira e retorno previsível |

Evite criar um componente universal com dezenas de flags. Se o parâmetro muda o papel assistivo, ciclo de vida, gesto essencial ou contrato de estado, prefira composição ou função dedicada. Documente o motivo de manter duas opções quando a diferença for legítima.

## 08 · Validação, commit e transferência

### Verificações executáveis

Executar na raiz do repositório em ambiente apropriado. Ajustar comandos ao checkout atual, sem mudar versões para mascarar falhas. Confirmar JDK, SDK e Gradle nos workflows. No SHA inicial não há gradlew na raiz. A referência usa JDK 21 e Gradle 9.6.0.

```bash
git status --short
git log -3 --oneline
git diff --check
python3 tools/validate_figma_catalogue.py
python3 tools/test_prepare_reference_web.py
python3 -m unittest discover -s tools -p 'test_p0_clock_motion.py'
python3 -m unittest discover -s tools -p 'test_p0_composition_policy.py'
python3 tools/generate_tokens.py --help
```

Para a bateria Python do snapshot, os dois programas de validação do site são executáveis que esperam argumentos. Separá-los dos testes de unidade evita que o nome “discover” seja tratado como pasta. A lista pode evoluir. Conferir dependências utilizadas pela CI, inclusive Pillow e Markdown.

```bash
PYTHONPATH=tools python3 - <<'PY'
import pathlib, unittest
names = [p.stem for p in sorted(pathlib.Path('tools').glob('test_*.py'))
         if p.stem not in {'test_reference_site', 'test_reference_shaders'}]
suite = unittest.defaultTestLoader.loadTestsFromNames(names)
result = unittest.TextTestRunner().run(suite)
raise SystemExit(not result.wasSuccessful())
PY
out=$(mktemp -d)
python3 tools/build_reference.py --sha "$(git rev-parse HEAD)" --out "$out"
python3 tools/test_reference_site.py "$out"
gradle -p reference-playground wasmJsBrowserDistribution --stacktrace
gradle :designsystem:testDebugUnitTest :designsystem:lintDebug
gradle :designsystem:assembleDebugAndroidTest :spatial-sample:assembleDebug :spatial-sample:assembleDebugAndroidTest
```

Se houver mudanças não commitadas, a geração local com HEAD é um ensaio. A evidência oficial usa o checkout limpo do SHA publicado. Para Chromium, seguir os passos de `.github/workflows/reference-web.yml`, incluindo compilação e execução de `tools/test_reference_shaders.py` com site e diretório de evidência. Não publicar capturas Android nas páginas públicas. O catálogo público apresenta os espécimes canônicos em Wasm.

### Gates de revisão

| Gate | Mínimo para avançar |
|---|---|
| Funcional | Estado controlado, ação única, cancelamento, retorno e tratamento de indisponibilidade |
| Visual | Mesmo tema, largura, texto e estado, antes/depois, sem corte, alinhamento ou peso incoerente |
| Acessibilidade | Foco real visível, teclado, leitor de tela quando disponível, 48 dp, escala 100/130/200%, RTL, contraste medido |
| Responsivo | 320, 360, 390, 600 e 840 dp em cenários relevantes. Verificar paisagem, teclado e insets |
| Movimento | Repouso, início, meio, fim, interrupção e redução. Medir frames e hardware separadamente |
| Paridade | ID Figma correto, captura Android e renderização Wasm quando disponível. Justificar diferenças deliberadas |
| Manutenção | Changelog, documentação, checklist, API antiga, testes, ponte e impacto direto e indireto |
| Aceite | Felipe aprova visualmente as decisões que exigem proprietário. Registrar as pendências separadamente |

**Antes do commit.** Verificar escopo do diff. Incluir só arquivos deliberados. Atualizar `reference/maturity.json` por componente, evidência histórica e próximo passo. O fingerprint global pode invalidar crédito de outros componentes. Não rodar bootstrap sobre registros existentes, recarimbar evidências antigas ou ajustar o denominador para manter percentual. Conferir as nove dimensões e o resultado gerado. Preservar históricos e usar `partial` ou `pending` quando faltar prova.

Adicionar uma entrada em português abaixo do marcador NOUS-CHANGELOG-ENTRIES conforme contrato atual. Usar um ID novo por rodada, branch exata e categoria permitida. Revisar o diff em stage com `git diff --cached --stat` e `git diff --cached --check`. Conferir o SHA remoto imediatamente antes de publicar. Se houver avanço, integrar sem sobrescrever nem forçar. Um commit inclui implementação, testes e registros. Pelo conector GitHub, criar blobs, árvore com base correta, commit com pai atualizado e atualização fast-forward. Não publicar um commit por arquivo.

**Depois do commit.** Primeiro procurar execução existente para o mesmo SHA. A referência web tem disparo automático por alterações pertinentes. A revisão Android é manual. A matriz completa pode cancelar outra revisão em andamento na mesma branch, então aguarde ou coordene antes de repetir. Consultar a configuração atual e usar apenas os escopos necessários.

```bash
repo=felipeolimadev/Design-System-NOUS
branch=experiment/organic-spatial
gh run list --repo "$repo" --branch "$branch" --limit 8
# Usar só quando necessário e sem execução equivalente em curso.
gh workflow run spatial-visual-review.yml --repo "$repo" --ref "$branch" -f scope=full
gh workflow run device-validation.yml --repo "$repo" --ref "$branch"
```

O workflow geral de build Android pode entregar APK experimental conforme política própria. Não disparar publicação estável para testar UI. Mostrar capturas reais em claro/escuro dos estados alterados, identificando SHA, API e origem. Para Figma, indicar página, conjunto, nó e camada trabalhados. Se o conector estiver limitado, preservar a fila de revisão e não declarar alteração ou paridade. Não substituir uma captura indisponível por mockup.

### Modelo curto de fechamento

```text
Rodada / tarefa / branch / SHA e link
O que mudou para quem usa
Evidência atual e o que ela demonstra
Falhas ou itens sem verificação
Decisões pendentes do Felipe ou do aparelho
Próximo ID e primeiro comando ou arquivo
```

## 09 · Distribuição entre chats

- **Agente de continuidade.** Recebe 00–03, M01, 08 e o registro anterior. Revalida R1 e devolve somente falhas, provas e tarefas liberadas.
- **Agente de componentes.** Recebe M02, seção 07, C02/C06/C15/C18 e apêndice D. Confere a base e fecha a simplificação. Se receber um patch existente, não refaz do zero.
- **Agente de composição.** Recebe M03, P0-10 a P0-12, seção 05 e os arquivos neutros. Não edita consumidores. Trabalha apenas após dependências ou prepara comparação isolada.
- **Agente de arte.** Recebe M04, pendências P0, seção 05 e nós correspondentes. Trabalha em uma família de cada vez. Se faltar Figma, continua em evidência, critérios e comparação de capturas.
- **Agente de materiais.** Recebe M05, seção 06 e tarefas liberadas. Compara contra fundo controlado e valida fallback.
- **Agente de integração e QA.** Recebe 08, IDs alterados e diffs. Confere escopo, aplica sem conflito, valida, publica uma vez e prepara o handoff.

Se um único GPT Sol executar tudo, siga a mesma sequência sem criar sessões extras. Com múltiplos chats, nenhum pode supor que outro já verificou uma alteração sem link, SHA e resultado.

## A · Backlog operacional completo, organizado por dependência

Transcrição estruturada do TODO mestre no SHA de referência. Cada tarefa é uma especificação histórica a conferir com o código atual. Expressões temporais como “hoje” se referem à redação original. Não refaça implementações já existentes. Os 11 itens de produto adiados e as decisões de P8 ficam reservados. Texto de tarefa antiga não altera o escopo da seção 03.


### P0 — Refinamento artístico e fundações


#### P0-01 · Inventariar a linha de base

Marcada concluída na base. Prioridade A · Base: protótipo/refinamento · Depende de: —

- **Trabalho** — Fixar o SHA base, extrair inventário de APIs e telas do sample #68.1, comparar Organic Editorial 2.0 com Organic Spatial. Registrar capturas e builds com SHA, aparelho, tema, densidade e versão; não reutilizar screenshots como golden aprovado.
- **Comprovação** — Mapa API → arquivo → tela → cobertura → lacuna; evidência do SHA; registro dos workflows e pré-release.

#### P0-02 · Auditoria dos quatro apps

Marcada concluída na base. Prioridade A · Base: a desenvolver · Depende de: P0-01

- **Trabalho** — Ler os repositórios dos consumidores em SHAs explícitos, levantar rotas, ações principais, ações raras, hierarquia, estados de rede/erro e áreas imersivas. Distinguir componentes compartilháveis de lógica de negócio. Não editar consumidores.
- **Comprovação** — Inventário por fluxo, com captura ou referência ao código, problemas observados e prioridade; sem inventar recursos.

#### P0-03 · Criar três estudos equivalentes

Marcada concluída na base. Prioridade A · Base: a desenvolver · Depende de: P0-01

- **Trabalho** — Produzir Editorial dominante, Spatial dominante e Tactile dominante para o mesmo conteúdo e largura, em claro e escuro. Controlar variáveis: primeiro materiais, depois formas, tipografia e densidade; não trocar tudo de uma vez.
- **Comprovação** — Comparação lado a lado de 4 apps + galeria, rubricada por identidade, clareza, conforto e velocidade percebida; usuário escolhe equilíbrio.

#### P0-04 · Tornar SpatialDirection funcional

Prioridade A · Base: protótipo/refinamento · Depende de: P0-03

- **Trabalho** — Hoje Editorial/Spatial/Tactile entram em LocalSpatialDirection, mas não mudam substancialmente a interface. Criar perfil imutável resolvido por direção + perfil do produto; variar espaçamento, tratamento de títulos, elevação, material recomendado e parâmetros de movimento, sem sacrificar legibilidade.
- **Comprovação** — Snapshots demonstram diferenças reais em cada direção; teste unitário de resolução de todos os pares; mudar direção mantém dados e navegação.

#### P0-05 · Definir identidade de família

Prioridade A · Base: a desenvolver · Depende de: P0-03

- **Trabalho** — Especificar os sete princípios Calm Technology, Content First, Intentional Depth, Physical Intuition, Contextual Simplicity, Visual Continuity, Family Identity como invariantes universais da biblioteca, com liberdade de composição por função. Preservar estudos de família anteriores como referência histórica.
- **Comprovação** — Guia com exemplos neutros do que fazer e evitar, comparações sem logo em fixtures reutilizáveis; critérios verificáveis e parecer humano. Não exige redesenhar os quatro apps.

#### P0-06 · Paleta e contraste

Prioridade A · Base: protótipo/refinamento · Depende de: P0-03

- **Trabalho** — Manter paper/ink/olive/clay atuais como controle. Explorar variações minerais sem alterar defaults; especificar roles de canvas/surface/muted/ink/secondary/border/selection, on-colors, semantic statuses, scrims e inversos; mapear M3 sem herdar cores não definidas.
- **Comprovação** — Todos os pares relevantes claros/escuros medidos; texto normal >=4.5:1, grande >=3:1 quando aplicável, limites e ícones funcionais >=3:1; exceções documentadas.

#### P0-07 · Tokens DTCG e geração

Prioridade A · Base: protótipo/refinamento · Depende de: P0-06

- **Trabalho** — Estender tokens/nous.tokens.json com namespaces experimentais (primitive, semantic, component), referências por alias, material/motion/geometry/density roles; preservar gerador e saída anterior. Usar tipagem e unidades explícitas; não duplicar hex nos consumidores.
- **Comprovação** — generate_tokens.py --check verde; testes de aliases, ciclos e tipos; diff de tokens legível; Kotlin e Figma mapeáveis.

#### P0-08 · Tipografia editorial

Prioridade A · Base: protótipo/refinamento · Depende de: P0-03

- **Trabalho** — Ajustar escala Source Serif 4/Manrope, peso, tracking, line-height, headline/display, deck, leitura, legenda e metadados; evitar serifas em controles pequenos. Não forçar caixa alta ou tracking em idiomas sem sentido. Manter licenças OFL e fallback de glifos.
- **Comprovação** — Catálogo tipográfico claro/escuro com PT-BR/EN, numerais e textos longos; teste 100–200% e fonte do sistema; nenhum corte.

#### P0-09 · Tipografia técnica

Prioridade B · Base: protótipo/refinamento · Depende de: P0-08

- **Trabalho** — Manter monoespaçada atual como baseline; comparar fonte licenciada (p.ex. Roboto Mono, só após verificar licença) com fonte do sistema, alinhamento decimal/tabular e sinais; definir quando NÃO usar mono.
- **Comprovação** — ISO, EV, tempo, armazenamento, percentuais e valores negativos alinhados; licenças/proveniência; não ampliar o APK sem medir.

#### P0-10 · Geometria semântica

Prioridade A · Base: protótipo/refinamento · Depende de: P0-03

- **Trabalho** — Refinar SpatialGeometry: conteúdo compacto, painéis, cápsulas, cantos assimétricos seletivos, curvas contínuas quando viáveis, relações de raios aninhados; considerar RTL e tamanho variável. Não impor squircle em todos os elementos.
- **Comprovação** — Prancha de formas em tamanhos reais; testes de clipping/outline/RTL; geometria usada por roles e não magic numbers.

#### P0-11 · Gramática de composição

Prioridade B · Base: a desenvolver · Depende de: P0-10

- **Trabalho** — Definir margens, alinhamento de texto, baseline, espaçamento interno/externo e proporções de módulos; adotar listas com divisórias e espaços quando cards não agregarem. Evitar bento por decoração.
- **Comprovação** — Três páginas antes/depois com ritmo consistente; layouts em 320/360/390/600/840dp sem overflow.

#### P0-12 · Densidade e ergonomia

Prioridade B · Base: a desenvolver · Depende de: P0-11

- **Trabalho** — Criar densidades confortável, compacta e imersiva como políticas, não escala global; manter alvos >=48dp e áreas alcançáveis; títulos e ações primárias respeitam espaço do teclado.
- **Comprovação** — Testes de densidade e fonte ampliada; compacta não reduz alvo; modo imersivo sempre tem saída.

#### P0-13 · Gramática de ícones

Prioridade A · Base: protótipo/refinamento · Depende de: P0-10

- **Trabalho** — Auditar NousSymbols e NousIcons; definir grid 24dp, stroke, terminais, preenchimento de seleção, peso óptico e alinhamento. Priorizar navegação, comandos, câmera, biblioteca e estados; usar símbolos originais, sem cópia de marca.
- **Comprovação** — Catálogo com nomes, tamanho, pares selecionado/não selecionado e previews em 16/20/24/32dp; licenças para qualquer asset externo.

#### P0-14 · Expandir iconografia

Prioridade B · Base: a desenvolver · Depende de: P0-13

- **Trabalho** — Desenhar conjunto inicial coerente: voltar/avançar, menu, mais, pesquisa, favoritos, link, compartilhar, editar, importar, apagar, câmera, foco, flash, configurações, info, warning, erro, sucesso, sincronizar. Considerar auto-mirror apenas quando direção semântica exige.
- **Comprovação** — SVG ou ImageVector versionado e testes de dimensões; labels fornecidos por caller; aliases antigos permanecem funcionando.

#### P0-15 · Direção de arte para conteúdo

Prioridade B · Base: a desenvolver · Depende de: P0-03

- **Trabalho** — Definir tratamento de ilustrações, thumbnails, placeholders, empty states, mídia real e crops; preferir imagens com propósito, não stock genérico; definir licenças e política de armazenamento.
- **Comprovação** — Kit de exemplos genéricos por tipo de conteúdo, com fonte e licença; placeholder não parece dado real; leitura não depende de imagem. Não criar kit por app nesta etapa.

#### P0-16 · Gate de aprovação visual

Prioridade A · Base: a desenvolver · Depende de: P0-03,P0-04,P0-05,P0-06,P0-07,P0-08,P0-09,P0-10,P0-11,P0-12,P0-13,P0-14,P0-15

- **Trabalho** — Apresentar comparação das três dimensões em espécimes neutros; registrar paleta, tipografia, geometria, iconografia e regras de composição escolhidas, justificativas e itens rejeitados. Não aprovar em nome do usuário. As direções por app anteriores permanecem referência de migração futura.
- **Comprovação** — Arquivo de decisão com data, links, SHA e confirmação explícita; sem merge de defaults antes do aceite.

### P1 — Material Engine


#### P1-01 · Modelo de materiais

Prioridade A · Base: protótipo/refinamento · Depende de: P0-06,P0-07

- **Trabalho** — Evoluir SpatialMaterial/SpatialSurface e NousOpticalProfile sem quebrar APIs. Definir resolver puro por material, camada, direção, tema, estado, qualidade, iluminação e backdrop; separar decoração, contentColor, elevação e optical settings.
- **Comprovação** — Tabela de combinações e teste unitário de resolução; API não expõe Haze; nenhum material depende de cor hardcoded fora de tokens.

#### P1-02 · Paper

Prioridade A · Base: protótipo/refinamento · Depende de: P1-01

- **Trabalho** — Diferenciar Paper de Porcelain: canvas opaco com leitura longa, baixa reflexão, zero elevação padrão e grão opcional extremamente discreto. Evitar textura sob texto que diminua contraste.
- **Comprovação** — Leitor e fundo em ambos os temas; captura com textura off/on; contraste e desempenho comparados.

#### P1-03 · Porcelain

Prioridade A · Base: protótipo/refinamento · Depende de: P1-01

- **Trabalho** — Criar superfície fosca de controles e painéis, borde suave, relevo sutil e estados pressed/focused/disabled; distinguir da superfície de conteúdo. Testar sombra direcional sem efeito plástico exagerado.
- **Comprovação** — Controles lado a lado com Paper/Graphite; estados claros/escuros e foco reconhecível; sem recortes.

#### P1-04 · Frost

Prioridade A · Base: protótipo/refinamento · Depende de: P1-01

- **Trabalho** — Calibrar desfoque, véu, tint, rim, saturação e difusão para navegação; expor somente presets semânticos. Comparar Haze Quality/Balanced e fallback; evitar blur de regiões de texto desnecessárias.
- **Comprovação** — Scroll de texto, foto clara/escura, fundo animado e gradiente; teste em API33+ real, sem sampling recursivo.

#### P1-05 · Optical

Prioridade A · Base: protótipo/refinamento · Depende de: P1-01

- **Trabalho** — Ajustar perfil transparente para visor/mídia: refração e borda controladas, legibilidade garantida; unknown backdrop → opaco. Definir quando Frost é preferível.
- **Comprovação** — Vídeo/preview sintético e foto com fundos extremos; opt-out de transparência funciona; sem prometer efeito sobre SurfaceView não amostrado.

#### P1-06 · Graphite

Prioridade B · Base: protótipo/refinamento · Depende de: P1-01

- **Trabalho** — Criar tratamento técnico opaco para instrumentos, escala e botão, com contrastes em claro/escuro; evitar usar a paleta global de texto clara sobre fundo escuro inadvertidamente.
- **Comprovação** — Lens e controles técnicos legíveis; tests de LocalContentColor e estados disabled; sem mudança da paleta global.

#### P1-07 · Mineral

Prioridade B · Base: protótipo/refinamento · Depende de: P1-01

- **Trabalho** — Criar destaque sólido com oliva, toque físico e brilho moderado; contraste de on-primary e texto secundário testado; não utilizar em vários cards competindo.
- **Comprovação** — CTA principal distinguível, estado pressionado e selecionado, pares cromáticos válidos.

#### P1-08 · Iluminação consistente

Prioridade A · Base: a desenvolver · Depende de: P1-01

- **Trabalho** — Definir vetor de luz virtual, intensidade/raio de rim, sombra ambiente e relevo por estado. Preferir drawWithCache/gradientes estáticos; não criar animação permanente, não alterar brilho do dispositivo.
- **Comprovação** — Prancha com direção da luz consistente entre materiais; medição de draw pass; fallback sem sombra sofisticada.

#### P1-09 · Textura e acabamento

Prioridade B · Base: a desenvolver · Depende de: P1-02,P1-03

- **Trabalho** — Experimentar grão procedural ou asset pequeno com licença e repetição discreta; comparar escalas em densidades variadas. Garantir que textura não cause moiré, banding ou ruído em texto.
- **Comprovação** — Capturas ampliadas e a escala 1x, memória e APK delta; desabilitável globalmente; fallback sem textura.

#### P1-10 · Hierarquia de profundidade

Prioridade A · Base: protótipo/refinamento · Depende de: P1-01

- **Trabalho** — Mapear Canvas/Content/Navigation/Contextual/Transient para material, z-order e elevação. Vidro apenas em navegação/contexto com autorização; menus/janelas separadas sólidos; limitar sombras sobre sombras.
- **Comprovação** — Camadas e valores semânticos em tokens; testes de ordem visual e toque; diagrama de uso/não uso.

#### P1-11 · Contraste em fundos variáveis

Prioridade A · Base: protótipo/refinamento · Depende de: P1-04,P1-05

- **Trabalho** — Corrigir falsa segurança de estimatedBackdrop=Canvas quando conteúdo real pode divergir. Exigir estimativa confiável ou scrim opaco; não chamar estimativa de medição GPU. Explorar amostragem autorizada com orçamento, só se técnica e privacidade forem adequadas.
- **Comprovação** — Cenários adversariais claros/escuros, texto branco/preto, vídeo/scroll; fallback conservador; sem pixels privados em logs.

#### P1-12 · Política de qualidade adaptativa

Prioridade A · Base: protótipo/refinamento · Depende de: P1-01

- **Trabalho** — Resolver Full/Balanced/Opaque conforme capacidade, API, bateria/temperatura quando disponíveis por API pública e preferência. Histerese para evitar alternância frequente; permitir override do usuário; não prometer detecção infalível da GPU.
- **Comprovação** — Matriz de qualidade reproduzível; testes de transição e restrições; valores medidos em hardware real.

#### P1-13 · Acessibilidade de material

Prioridade A · Base: protótipo/refinamento · Depende de: P1-12

- **Trabalho** — Integrar preferência de reduzir transparência/alto contraste quando APIs públicas permitirem; manter preferência local explícita. API29–32, preview, software renderer, host ausente ou risco de contraste → sólido.
- **Comprovação** — Teste em cada fallback; nenhuma função desaparece, foco/seleção mantidos, sem reflection/hidden APIs.

#### P1-14 · Host óptico eficiente

Prioridade A · Base: protótipo/refinamento · Depende de: P1-04

- **Trabalho** — Revisar NousGlassHost: uma fonte por host quando possível, controlar composição aninhada e não amostrar próprio controle. Avaliar API de agrupamento do Haze compatível com 2.2.0 só após confirmar documentação e licença.
- **Comprovação** — Trace com N controles independentes vs agrupados; escolha baseada em números; não adicionar dependência sem necessidade.

#### P1-15 · Limite de efeitos

Prioridade B · Base: a desenvolver · Depende de: P1-04,P1-05

- **Trabalho** — Definir orçamento inicial de superfícies ópticas simultâneas e área em tela; reduzir qualidade quando exceder política; desligar efeitos fora de viewport e em animações de alta carga quando apropriado.
- **Comprovação** — Stress 1/3/6 superfícies em scroll; métricas e limite justificado por hardware, não número arbitrário.

#### P1-16 · Material Lab 2.0

Prioridade A · Base: a desenvolver · Depende de: P1-02,P1-03,P1-04,P1-05,P1-06,P1-07,P1-11

- **Trabalho** — Montar comparação real dos seis materiais no mesmo cenário; switches de fundo, tema, qualidade, iluminação, transparência, pressed/focus e movimento; mostrar fallback e motivo sem dados privados.
- **Comprovação** — APK contém testes interativos e captura reproduzível; cada material comparável à mesma referência; Figma usa aproximações explicitamente marcadas.

#### P1-17 · Gate Material Engine

Prioridade A · Base: a desenvolver · Depende de: P1-16,P7-07

- **Trabalho** — Coletar aprovação do acabamento e métricas de hardware; registrar regressões aceitáveis e rejeitadas. Se qualidade Full falhar, manter Balanced/opaque padrão.
- **Comprovação** — Evidência de screenshots e trace, política de fallback, nenhuma pendência crítica de contraste ou crash.

### P2 — Component Library


#### P2-01 · Contrato comum

Prioridade A · Base: protótipo/refinamento · Depende de: P0-07,P0-10

- **Trabalho** — Catalogar componentes atuais e variantes espaciais; decidir extensão vs substituição opt-in. Padronizar Modifier, state hoisting, stable IDs, enabled/loading, labels, slots, callbacks e documentação de ownership.
- **Comprovação** — Tabela de API antiga → nova, sem quebra de binário/assinatura; nenhuma lógica dos apps entra na biblioteca.

#### P2-02 · Floating Dock 2.0

Prioridade A · Base: protótipo/refinamento · Depende de: P1-10,P2-01

- **Trabalho** — Evoluir SpatialDock: indicador de seleção animado, destinos reordenáveis/persistidos pelo app, compactação com ação explícita, política de overflow por largura real, labels visíveis em modo acessível, destino selecionado nunca perdido.
- **Comprovação** — Testes 1/2/3/4/6+ destinos, 320dp, 200%, RTL, overflow, seleção preservada, sem ação escondida.

#### P2-03 · Recolhimento por scroll

Prioridade A · Base: protótipo/refinamento · Depende de: P2-02,P4-02

- **Trabalho** — Separar política de scroll de controle visual; usar nested scroll/direção e limiar com histerese, respeitar toque, seleção, foco, IME e TalkBack; oferecer opção fixa.
- **Comprovação** — Dock recolhe/retorna previsivelmente; não oculta ações quando usuário interage; teste reversão rápida e lista no topo/fim.

#### P2-04 · Deconstructed Toolbar 2.0

Prioridade A · Base: protótipo/refinamento · Depende de: P2-01

- **Trabalho** — Refinar SpatialSplitBar com leading, título integrado/externo, context selector, trailing agrupado, overflow estável e ações primárias destacadas. Medir largura disponível e evitar grupos vazios.
- **Comprovação** — Variantes editorial, navegador, câmera e workspace; RTL, fonte 200%, labels longos; nenhuma colisão.

#### P2-05 · Floating Tab Bar

Prioridade B · Base: protótipo/refinamento · Depende de: P2-04

- **Trabalho** — Criar tabs compactas com indicador contínuo, scroll de abas longas, variante textual/ícone+texto e estado selecionado acessível; não confundir tabs com destinos.
- **Comprovação** — Semântica Role.Tab, seleção e navegação por teclado; teste texto longo, overflow e restore.

#### P2-06 · Adaptive Sidebar

Prioridade A · Base: a desenvolver · Depende de: P2-02,P4-03

- **Trabalho** — Navegação lateral expandível e rail compacto com rótulos, grupos e área de conteúdo flexível; considerar hinge e largura de janela, não tipo de aparelho.
- **Comprovação** — 600/840/1200dp, split screen e dobrável; troca de layout preserva rota e scroll; alvos e foco corretos.

#### P2-07 · Collapsing Editorial Header

Prioridade A · Base: protótipo/refinamento · Depende de: P2-04

- **Trabalho** — Evoluir NousCollapsingHeader: título editorial no conteúdo, transformação gradual em título funcional de barra, subtítulo/índice, animação interruptível; manter leitura em fonte grande.
- **Comprovação** — Scroll em ambas as direções; título acessível uma única vez, sem salto de layout; fallback reduz movimento.

#### P2-08 · Universal Composer 2.0

Prioridade A · Base: protótipo/refinamento · Depende de: P2-01,P1-03

- **Trabalho** — SpatialComposer com slots para texto, anexos, seletor de modo, voz e submit; min/max linhas, expansão, erro, loading, cancelamento, input IME e keyboard action. Não acoplar envio a IA ou browser.
- **Comprovação** — Testes de vazio, multiline, busy, erro, submit único, disabled, teclado e 200%; exemplos Hub/Orbit/Folio.

#### P2-09 · Smart Search

Prioridade A · Base: protótipo/refinamento · Depende de: P2-08

- **Trabalho** — Evoluir NousSearchField/CommandPalette: suggestions, recente, resultados agrupados, empty/loading/error, destaque textual, clear, ação de teclado, debounce no caller.
- **Comprovação** — Local search fixture filtrável e acessível; sem requisição real; preserva query/foco ao fechar overlay.

#### P2-10 · Command Palette

Prioridade B · Base: protótipo/refinamento · Depende de: P2-09

- **Trabalho** — Separar pesquisa de execução, agrupar comandos por categoria, stable IDs, action hint, atalho quando hardware presente e resultado acessível; oferecer acesso por toque.
- **Comprovação** — Comando disabled não executa; nenhum resultado não encontrado dispara ação; keyboard/TalkBack completos.

#### P2-11 · Expandable FAB / Morph Menu

Prioridade A · Base: protótipo/refinamento · Depende de: P3-03,P2-01

- **Trabalho** — Evoluir SpatialMorphMenu para expansão da própria origem, forma e estado interpolados, âncora e posicionamento, close, click outside, back, foco e overflow.
- **Comprovação** — Abertura/fechamento repetidos e interrompidos; ação única; menu não extrapola safe area; reduz movimento.

#### P2-12 · Detent Sheet

Prioridade A · Base: protótipo/refinamento · Depende de: P2-01,P4-01

- **Trabalho** — Evoluir SpatialDetentSheet para alturas compacta/média/expandida quando compatível com APIs, handle, estado e callback controlados, nested scroll, dismiss por back/gesto/botão.
- **Comprovação** — IME, landscape, 200%, short/long content, drag e cancelamento; conteúdo não corta; janela sólida.

#### P2-13 · Floating Panel

Prioridade A · Base: a desenvolver · Depende de: P2-12

- **Trabalho** — Painel não modal ancorado em área segura com conteúdo e ações; ajuste de posição quando janela muda; política de foco para não roubar edição; opcional movable apenas com alternativa acessível.
- **Comprovação** — Clique fora e foco previsíveis; não cobre CTA/teclado; painel se reposiciona em resize; teste de toque.

#### P2-14 · Stacked Panels

Prioridade B · Base: a desenvolver · Depende de: P2-12,P3-04

- **Trabalho** — Modelar stack por IDs e estado; exibir anterior parcialmente sem deixar elementos atrás interativos; limitar profundidade, back fecha topo, persistir foco/restaurar.
- **Comprovação** — Push/pop rápido, cancelamento, foco e escape; pilha não cresce infinitamente, sem consumo excessivo.

#### P2-15 · Anchored Popover

Prioridade A · Base: a desenvolver · Depende de: P2-01

- **Trabalho** — Posicionamento por anchor bounds, safe insets e espaço acima/abaixo; fallback para sheet quando estreito/IME; menu sólido, arrow opcional não indispensável.
- **Comprovação** — Quatro bordas, RTL, resize, rolagem do anchor, anchor removido; foco devolvido ao acionador.

#### P2-16 · Anchored Context Menu

Prioridade A · Base: protótipo/refinamento · Depende de: P2-15,P4-01

- **Trabalho** — Evoluir SpatialContextCapsule de barra genérica para âncora de texto/objeto real fornecida pelo app, ações copy/share/highlight sem interceptar seleção do sistema indevidamente.
- **Comprovação** — Seleção múltipla, seleção removida, scroll, teclado, TalkBack; ações descobríveis também por menu.

#### P2-17 · Quick / Inline Actions

Prioridade B · Base: a desenvolver · Depende de: P2-16

- **Trabalho** — Criar grupo de ações inline e de seleção múltipla com contagem, overflow e ação destrutiva confirmada; long press opcional não exclusivo.
- **Comprovação** — Testes de disabled, seleção zero/um/muitos, foco, undo quando permitido pelo app.

#### P2-18 · Precision Dial 2.0

Prioridade A · Base: protótipo/refinamento · Depende de: P1-06,P2-01

- **Trabalho** — Evoluir SpatialPrecisionDial e SpatialDialMath: detents, giro, zona morta, wrap/clamp explícito, snapping estável, gesto inicial no ponto de toque e acessibilidade com setProgress/±. Corrigir snapping com limites não divisíveis e NaN/Infinity.
- **Comprovação** — Testes limites, passos fracionários, eixo invertido, dead zone, interrupção; sem salto inesperado na costura; validação tátil.

#### P2-19 · Option Wheel

Prioridade B · Base: a desenvolver · Depende de: P2-18

- **Trabalho** — Seletor de opções enumeradas por ID, scroll snap/rotativo, center selection, disabled e label; alternativa lista quando 200% ou TalkBack; haptics com rate limit.
- **Comprovação** — Teste de wrap/clamp, opção removida, seleção restaurada, teclado e acessibilidade.

#### P2-20 · Jog Wheel

Prioridade B · Base: a desenvolver · Depende de: P2-18

- **Trabalho** — Controle relativo incremental para zoom/seek/ajustes finos, velocidade limitada, escala e direção declaradas; não misturar valor absoluto com delta; sem disparar haptics a cada frame.
- **Comprovação** — Gestos curtos/longos, bordas, cancelamento, atualização externa, ± acessíveis.

#### P2-21 · Tactile / Precision Slider

Prioridade A · Base: protótipo/refinamento · Depende de: P2-18

- **Trabalho** — Refinar SpatialPrecisionSlider, range e stepper com trilho, marcações de escala, thumb físico, valor e unidade, precisão grossa/fina, RTL e steps não divisíveis; usar primitiva acessível.
- **Comprovação** — SetProgress e teclado, min/max, passos, valores fracionários, modo disabled; sem depender de cor.

#### P2-22 · Botões autorais

Prioridade A · Base: protótipo/refinamento · Depende de: P1-03,P2-01

- **Trabalho** — Revisar NousButton/ActionButton/IconButton/FloatingButton: primário, tonal, text, outlined, destructive, icon-only, loading, disabled, pressed e focus; relevo só onde útil.
- **Comprovação** — Matriz de estados e tamanhos; alvo >=48dp; callbacks não duplicados; texto longo expande.

#### P2-23 · Switch físico

Prioridade A · Base: protótipo/refinamento · Depende de: P2-22

- **Trabalho** — Evoluir NousSwitch/NousSettingsSwitch com trilho/knob, seleção por forma + posição, pressão e haptic opcional; uma única semantics node no row.
- **Comprovação** — TalkBack anuncia checked/disabled; clicar texto ou switch uma vez; não duplicar toggle; contraste do track.

#### P2-24 · Checkbox e radio

Prioridade B · Base: protótipo/refinamento · Depende de: P2-22

- **Trabalho** — Criar checked, unchecked, indeterminate e disabled com símbolo claro; grupos radio role e seleção única, foco visível; manter M3 semântica.
- **Comprovação** — Testes tri-state e single-selection; 200%, RTL, clique na linha; sem mudança só por cor.

#### P2-25 · Text field e password

Prioridade A · Base: protótipo/refinamento · Depende de: P2-08

- **Trabalho** — Redesenhar campo/erro/helper/leading/trailing/clear/reveal, foco, read-only/disabled, suporte a IME e seleção; password nunca vaza em logs/test snapshots.
- **Comprovação** — Testes autofill/teclado, clear/reveal, validação externa, hint em campo vazio, scroll; privacidade do texto.

#### P2-26 · Segmented Control e Filter Capsule

Prioridade B · Base: protótipo/refinamento · Depende de: P2-24

- **Trabalho** — Refinar NousSegmentedControl e NousChip: seleção única/múltipla, count, opção removível, animated indicator, wrap/overflow adaptativo; evitar deslocar texto ao selecionar.
- **Comprovação** — Grupos com 2/4/8 opções, long labels, 200%, teclas; semântico selecionado e remoção acessível.

#### P2-27 · Select e Multi-select

Prioridade B · Base: protótipo/refinamento · Depende de: P2-25

- **Trabalho** — Evoluir NousSelectField e menus com IDs, filtro, vazio, desabilitado, confirmação quando múltiplo, cancelamento sem mutar seleção confirmada.
- **Comprovação** — Teste de 100 opções, mudança de lista, seleção parcial, restore, teclado e TalkBack.

#### P2-28 · Editorial Header e Feature Card

Prioridade B · Base: protótipo/refinamento · Depende de: P2-01,P0-11

- **Trabalho** — Refinar SpatialEditorialHeader/Metadata, criar deck, section index, featured surface assimétrica e ação opcional; manter leitura contínua e titles wrap.
- **Comprovação** — Hierarquia tipográfica aprovada em Hub/Folio; headline sem corte e sem card obrigatório.

#### P2-29 · Reading Surface

Prioridade A · Base: protótipo/refinamento · Depende de: P2-28

- **Trabalho** — Área de leitura com coluna de largura confortável, line height, controle de tamanho/tema local, margens adaptativas, links/seleção, progress sem barra intrusiva. Conteúdo e parsing pertencem ao app.
- **Comprovação** — Texto longo, idioma RTL, fontes 200%, seleção e scroll restore; nenhum HTML remoto executado no sample.

#### P2-30 · List e Media Card

Prioridade B · Base: protótipo/refinamento · Depende de: P2-28

- **Trabalho** — Refinar NousListItem/MediaCard com variantes editorial, compacta, técnica, thumbnail e metadata strip; ações por row/overflow; thumbnails preservam aspect ratio.
- **Comprovação** — Listas longas com chaves estáveis; truncamento intencional/documentado; clique e acessibilidade; placeholder correto.

#### P2-31 · Bento Grid 2.0

Prioridade B · Base: protótipo/refinamento · Depende de: P2-28

- **Trabalho** — Evoluir SpatialEditorialGrid para módulos por prioridade com spans/tamanhos adaptativos, conteúdo não cortado, fallback em coluna para fontes grandes; não usar alturas fixas frágeis.
- **Comprovação** — Testes com itens heterogêneos, missing media, 320/600/840dp, reorder e leitura lógica.

#### P2-32 · Masonry Grid

Prioridade C · Base: a desenvolver · Depende de: P2-31

- **Trabalho** — Grid irregular para conteúdo visual onde realmente agrega; usar lazy layout compatível, chaves estáveis e ordem semântica coerente; fallback lista.
- **Comprovação** — Teste com imagens de diferentes proporções, scroll e TalkBack; sem layout shift desnecessário.

#### P2-33 · Media Canvas

Prioridade B · Base: a desenvolver · Depende de: P2-30

- **Trabalho** — Padrão de superfície de mídia com zoom/pan opcionais e tools overlay; respeitar gesture conflicts, placeholder, orientação e área segura; não implementar câmera/decoder.
- **Comprovação** — Imagem sintética e erro; pinch + botões acessíveis, reset zoom, controles não cobrem região focal.

#### P2-34 · Feedback e status

Prioridade A · Base: protótipo/refinamento · Depende de: P2-01

- **Trabalho** — Redesenhar NousStatusBadge/Banner/ErrorState/Progress: semântica live region moderada, ícone+texto, inline progress e determinate/indeterminate; nunca inventar progresso.
- **Comprovação** — Estados info/success/warning/error/loading, atualização sem anúncios repetitivos, contraste e tema.

#### P2-35 · Floating Toast / Snackbar / Undo

Prioridade B · Base: protótipo/refinamento · Depende de: P2-34

- **Trabalho** — Superfície transitória que não cobre dock/IME; fila/coalescing, timeout acessível, ação undo e dismiss; app controla reversão.
- **Comprovação** — Testes com mensagens consecutivas, ação expirada, teclado, TalkBack; não usar toast para erros críticos.

#### P2-36 · Skeleton e empty states

Prioridade B · Base: protótipo/refinamento · Depende de: P2-34

- **Trabalho** — Skeleton sem shimmer excessivo e estático com movimento reduzido; empty/error/offline distinguíveis, ação útil; sem layout shift grande.
- **Comprovação** — Fixtures primeira carga, conteúdo vazio e falha; sem simular dados reais; tela utilizável em 200%.

#### P2-37 · Dialogs e confirmação

Prioridade A · Base: protótipo/refinamento · Depende de: P2-12,P2-22

- **Trabalho** — Revisar NousDialog/PermissionRationale: copy localizada, ação destrutiva explícita, foco inicial/retorno, largura adaptativa e CTA não cortado; permissões só no app.
- **Comprovação** — Back/outside click conforme política, cancelamento sem side effect; TalkBack e teclado.

#### P2-38 · Tooltip e discovery

Prioridade B · Base: protótipo/refinamento · Depende de: P2-15

- **Trabalho** — Refinar NousTooltip e hints: hover/foco/long-press, timeout, alternativa textual acessível, nenhuma função essencial depende de tooltip.
- **Comprovação** — Sem sobrepor menu/IME; fecha no back; labels consistentes com ação.

#### P2-39 · Component QA matrix

Prioridade A · Base: a desenvolver · Depende de: P2-02,P2-04,P2-08,P2-12,P2-18,P2-22,P2-25,P2-34

- **Trabalho** — Cada componente possui estado default/pressed/focused/selected/disabled/loading/error quando aplicável, exemplos composables e testes. Usar N/A com motivo; não duplicar estado inexistente.
- **Comprovação** — Tabela com links para código, teste, fixture e visual; sem componente prioritário sem cobertura.

#### P2-40 · Gate de componentes

Prioridade A · Base: a desenvolver · Depende de: P2-39,P0-16

- **Trabalho** — Revisar API e experiência por família. Provar que biblioteca antiga continua funcionando e novos componentes podem ser usados opt-in; capturar todos em sample.
- **Comprovação** — CI verde, reviews visuais por família, incompatibilidades documentadas, aprovação do proprietário.

### P3 — Motion Engine e feedback tátil


#### P3-01 · Tokens de movimento

Prioridade A · Base: protótipo/refinamento · Depende de: P0-07

- **Trabalho** — Definir tempos, easing, springs e amplitudes semânticas para Press/Selection/Expand/Reveal/Navigation/Settle/Focus. Usar hipóteses 100–160/180–260/300–450ms, ajustar por testes, não valores absolutos obrigatórios.
- **Comprovação** — Tokens gerados e catálogo de movimento; tempo reduzido vira snap/fade curta; nenhum hardcode disperso.

#### P3-02 · Política de acessibilidade

Prioridade A · Base: protótipo/refinamento · Depende de: P3-01

- **Trabalho** — Combinar LocalReduceMotion, escala de animação do sistema via API suportada, preferência de app e mudança durante execução. Não forçar animação se escala zero; respeitar haptics do sistema.
- **Comprovação** — Testar escala zero e mudança de preferência, eventos não dependem da conclusão visual; fallback de M3 documentado.

#### P3-03 · Morph geometry

Prioridade A · Base: protótipo/refinamento · Depende de: P3-01,P3-02,P0-10

- **Trabalho** — Substituir somente animateContentSize quando necessário por transição coordenada de bounds, shape/radius, cor, elevação e conteúdo. Preservar origem, stable ID, foco, clipping e touch region; preferir APIs Compose suportadas pela BOM.
- **Comprovação** — FAB→menu→FAB, search→composer, reversão no meio, rotação/resize; não duplicar semantics ou disparar ação oculta.

#### P3-04 · Merge e Separate

Prioridade B · Base: a desenvolver · Depende de: P3-03

- **Trabalho** — Modelar grupos com identidade estável e estado explícito; animação de separação/encaixe sem colapsar touch targets; efeito de união óptica opcional e só se suportado/medido pelo renderer.
- **Comprovação** — Dois grupos→um e volta, múltiplas interrupções; fallback opaco e movimento reduzido; resultado funcional sem efeito.

#### P3-05 · Dock transitions

Prioridade A · Base: a desenvolver · Depende de: P3-03,P2-02

- **Trabalho** — Animar indicador selecionado, label reveal, compact/expanded e passagem rail↔dock; manter item selecionado visível e posição previsível, evitar recomposição por frame.
- **Comprovação** — Teste troca rápida de tab, scroll em curso, overflow/resize; no jank significativo e sem perda de seleção.

#### P3-06 · Reveal e Focus

Prioridade B · Base: a desenvolver · Depende de: P3-03

- **Trabalho** — Definir entrada/saída de conteúdo e dimming hierárquico para painéis/modais; não esconder texto antes de foco transferido; evitar blur generalizado.
- **Comprovação** — Testes abertura, foco e retorno, back e reduz movimento; contraste da superfície ativa preservado.

#### P3-07 · Press e Settle

Prioridade A · Base: protótipo/refinamento · Depende de: P3-01,P1-03

- **Trabalho** — Resposta tátil visual discreta: compressão/elevação/contorno com indication ou InteractionSource, retorno previsível; desabilitado não reage, pressão cancelada restaura estado.
- **Comprovação** — Press longo, cancel drag, enabled toggled, teclado; hit area permanece >=48dp.

#### P3-08 · Shared Element / Shared Bounds

Prioridade A · Base: a desenvolver · Depende de: P3-03

- **Trabalho** — Prototipar em escopo Compose compatível, IDs estáveis por conteúdo/rota, transição de card→detalhe e preview→editorial; fallback sem correspondência, não reimplementar navigation business.
- **Comprovação** — Teste navigate/back, elemento fora de viewport/removido, cancelamento e processo restaurado; labels acessíveis.

#### P3-09 · Máquina de estados

Prioridade A · Base: a desenvolver · Depende de: P3-03,P4-01

- **Trabalho** — Definir estados e eventos Idle/Opening/Open/Closing/Interrupted por componente; fonte de verdade do caller e animação derivada; cancelamento não perde evento nem confirma operação.
- **Comprovação** — Testes determinísticos com relógio Compose, cliques rápidos e mudança de configuração; sem coroutines órfãs.

#### P3-10 · Haptic engine

Prioridade B · Base: protótipo/refinamento · Depende de: P3-02

- **Trabalho** — Evoluir rememberNousHaptics: seleção, confirmação, long press, detent e limite de taxa; API29 fallback, respeitar configuração e preferência, nenhuma vibração incessante.
- **Comprovação** — Testes com spy/callback e aparelho real; feedback apenas no step/ação efetiva, sem permissão extra desnecessária.

#### P3-11 · Gestos e predictive back

Prioridade A · Base: a desenvolver · Depende de: P3-03,P3-09

- **Trabalho** — Investigar integração com back/predictive back e interações de drag/scroll; usar APIs públicas, commit/cancel bem definidos e opção de fechar explícita.
- **Comprovação** — Back fecha camada superior, cancel não altera state; teste gesto de sistema, teclado e acessibilidade.

#### P3-12 · Motion Lab 2.0

Prioridade B · Base: a desenvolver · Depende de: P3-03,P3-04,P3-05,P3-08

- **Trabalho** — Criar galeria com origem/destino, slow preview, controles reduce motion, restart/reverse, duração e haptic; exibir valores reais do engine.
- **Comprovação** — Todas as transições reproduzíveis no sample; nenhuma animação decorativa contínua; visual e logs de teste.

#### P3-13 · Gate Motion Engine

Prioridade A · Base: a desenvolver · Depende de: P3-12,P7-07

- **Trabalho** — Medir frame timing de cada família no aparelho alvo e referência modesta; comparar fallback e baseline; revisar timing por fluxo.
- **Comprovação** — Resultados com P50/P90/P95/P99, jank e condições de teste; usuário aprova fluidez, não apenas GIF.

### P4 — Screen Architecture e experiência dos apps


#### P4-01 · Scaffold de cinco camadas

Prioridade A · Base: protótipo/refinamento · Depende de: P1-10

- **Trabalho** — Evoluir SpatialScaffold/NousAdaptiveScaffold com slots Canvas, Content, Navigation, Contextual e Transient; medir top/bottom/side e fornecer padding uma única vez. Evitar tocar conteúdo coberto por overlays e medir loop.
- **Comprovação** — Fixture com conteúdo scrollável, dock, sheet e seleção; sem double insets, colisão ou click-through.

#### P4-02 · Insets, IME e edge-to-edge

Prioridade A · Base: protótipo/refinamento · Depende de: P4-01

- **Trabalho** — Revisar safeDrawingPadding + imePadding e propagação/consumo de WindowInsets, gesture navigation/3 botões, landscape/cutout e teclado. Tratar altura reduzida com prioridade para input e ações essenciais.
- **Comprovação** — Testes abertura/fechamento teclado, paisagem, tela pequena, scroll final visível; sem espaço duplo ou elementos sob system bars.

#### P4-03 · Adaptive layout policy

Prioridade A · Base: protótipo/refinamento · Depende de: P4-01

- **Trabalho** — Derivar layout de janela disponível, font scale e posture; compact <600, medium 600–839, expanded >=840 como baseline, verificar limites por conteúdo; adaptar sidebar, pane e dock; considerar hinge real.
- **Comprovação** — Resize e multitarefa preservam rota/scroll/foco; teste 320/360/390/600/840/1200dp, portrait/landscape/RTL.

#### P4-04 · List-detail / Supporting pane

Prioridade A · Base: a desenvolver · Depende de: P4-03

- **Trabalho** — Criar padrões master/detail e painel auxiliar em telas amplas, fallback empilhado no compacto; escolha e history no caller, sem duplicar rota ao redimensionar.
- **Comprovação** — Abrir item, resize, voltar, deep link e restauração; nenhum conteúdo inacessível.

#### P4-05 · Orquestração de overlays

Prioridade A · Base: a desenvolver · Depende de: P4-01,P2-02,P2-04

- **Trabalho** — Definir política de prioridade modal > contextual > navegação > conteúdo, back stack, foco e scrim; impedir dois menus competindo; manter estado do conteúdo.
- **Comprovação** — Testar composer + menu + seleção + sheet, back e cancelamento; ação modal bloqueia atrás quando apropriado.

#### P4-06 · Content-first e imersão

Prioridade A · Base: a desenvolver · Depende de: P4-01,P2-02

- **Trabalho** — Definir recolhimento por scroll/gesto explícito, modo leitura/visor com acesso óbvio a controles, saída sempre visível/descobrível, ações essenciais não somem com TalkBack.
- **Comprovação** — Scroll, leitura e câmera sintética; voltar e revelar toolbars, orientação e gesto; foco não some.

#### P4-07 · Padrão Settings

Prioridade B · Base: a desenvolver · Depende de: P4-03

- **Trabalho** — Seções editoriais, rows alinhadas, busca, toggles, divisórias, detalhes, confirmação, estado indisponível e link para políticas; evitar card para cada configuração.
- **Comprovação** — Tela sample completa, 200%, RTL e 600dp; toggle claro, sem lógica real de permissão.

#### P4-08 · Padrão Search

Prioridade A · Base: a desenvolver · Depende de: P4-05,P2-08,P2-09

- **Trabalho** — Composer/search→sugestões→resultados→detalhe/empty/error; preservar query, voltar ao estado anterior e foco; nenhuma pesquisa real obrigatória no sample.
- **Comprovação** — Fluxo funcional com dados locais, seleção por teclado/TalkBack e clear/close acessíveis.

#### P4-09 · Padrão Onboarding

Prioridade B · Base: a desenvolver · Depende de: P4-03,P2-22

- **Trabalho** — Fluxo curto, narrativa editorial, progresso real, continuar/pular quando permitido, estado salvo, explicações de permissão só quando necessárias.
- **Comprovação** — Demo 3 etapas, rotação/restore, 200%, nenhuma coleta nem permissão no sample.

#### P4-10 · Padrão Reading

Prioridade B · Base: a desenvolver · Depende de: P4-06,P2-29

- **Trabalho** — Cabeçalho, progresso, área de leitura, seleção e tools, ajustes tipográficos, modo focado; respeitar scroll e back. O app possui documento/parse/anotação.
- **Comprovação** — Folio reader simulado com parágrafos longos, rotação e posição preservada; CTA de sair acessível.

#### P4-11 · Padrão Immersive

Prioridade B · Base: a desenvolver · Depende de: P4-06,P2-33

- **Trabalho** — Visor/media canvas dominante, barras flutuantes, controles essenciais e avançados gradualmente revelados; não colocar labels sobre regiões contrastantes sem scrim.
- **Comprovação** — Lens e Orbit fixtures, zoom/scroll e overlays; 200%, landscape e toque seguro.

#### P4-12 · Padrão Workspace

Prioridade A · Base: a desenvolver · Depende de: P4-03,P2-31

- **Trabalho** — Dashboard editorial/bento com prioridade, listas e estados de loading/erro, composição por slots, adaptação list-detail. Evitar card repetido para todos os dados.
- **Comprovação** — Hub com estados empty/loading/content/error e 4 tamanhos de janela; módulos sem largura fixa.

#### P4-13 · Hub — mapa de fluxo

Prioridade A · Base: a desenvolver · Depende de: P0-02,P4-12,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Usar funções reais auditadas: dashboard de modelos/recursos, detalhe, ação de execução, configurações e estados download/erro conforme o app. Mockups não prometem novo runtime ou chat.
- **Comprovação** — Mapa rota→componente→estado→evidência de fonte; tela inicial, detalhe e estado degradado aprovados.

#### P4-14 · Orbit — mapa de fluxo

Prioridade A · Base: a desenvolver · Depende de: P0-02,P4-06,P2-08,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Revisar browser/custom tabs/ações que existem; barra de endereço/composer, abas, voltar/avançar, ações contextuais, configurações e erros; preservar navegação e segurança de URLs.
- **Comprovação** — Mockups de start, página, tabs, menu e erro; lógica de navegação real permanece no Orbit.

#### P4-15 · Folio — mapa de fluxo

Prioridade A · Base: a desenvolver · Depende de: P0-02,P4-10,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Revisar biblioteca, importação, leitura, busca e seleção/anotação conforme features reais; hierarquia editorial, continue reading, lista sem card excessivo e conteúdo offline.
- **Comprovação** — Mockups de biblioteca, leitor, seleção e empty/offline; dados e posição do leitor preservados.

#### P4-16 · Lens — mapa de fluxo

Prioridade A · Base: a desenvolver · Depende de: P0-02,P4-11,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Auditar visor, captura, ajustes, modos e processamento existentes; controles primários acessíveis, dial/slider técnico, avançado recolhível, feedback de captura e falha.
- **Comprovação** — Mockups de visor normal, controles Pro, revisão e processamento; nenhum novo acesso à câmera no sample.

#### P4-17 · Padrões de navegação por produto

Prioridade B · Base: a desenvolver · Depende de: P4-13,P4-14,P4-15,P4-16,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Mapear quais telas usam dock, toolbar decomposta, sidebar, sheet, composer e modo imersivo; diferenciar app shell de conteúdo; proibir imposição de mesma barra a todos.
- **Comprovação** — Matriz de padrões e rationale por tela; funções frequentes acessíveis em 1–2 ações sem regra rígida universal.

#### P4-18 · Gate arquitetura

Prioridade A · Base: a desenvolver · Depende de: P4-01,P4-02,P4-03,P4-04,P4-05,P4-06,P4-07,P4-08,P4-09,P4-10,P4-11,P4-12

- **Trabalho** — Executar tarefas genéricas nos protótipos de arquitetura: navegar entre destinos fictícios, editar um campo, selecionar item em lista/detalhe, abrir/fechar overlay, buscar, ajustar parâmetro sintético e restaurar estado. Verificar IME, insets, foco e adaptação.
- **Comprovação** — Roteiro e evidência de padrões genéricos, issues de usabilidade classificadas e aprovação do proprietário. Fluxos de produtos adiados.

### P5 — Figma Library, mockups e documentação visual


#### P5-01 · Inventário do Figma

Prioridade A · Base: protótipo/refinamento · Depende de: P0-01

- **Trabalho** — Verificar arquivo UVlibwJxWnsyEQydpeU5RX e IDs dos oito frames; conferir coleções, variáveis, instâncias, fontes e layers; não criar duplicatas; registrar limite Starter se persistir.
- **Comprovação** — Relatório de IDs e contagem, screenshot atual de cada app; sem inventar sucesso de mutação.

#### P5-02 · Corrigir mockups existentes

Prioridade A · Base: bloqueio conhecido · Depende de: P5-01,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Ajustar auto-layout/hug em Content row/Dock/Action, quebra de títulos, bottom controls acima da área de gesto e espaçamento entre blocos; revisar Hub, Orbit e Folio, onde alturas anteriores transbordavam. Reutilizar instâncias e tokens.
- **Comprovação** — Screenshots dos 8 frames 390×844 sem clipping/overlap; bounds conferidos; screenshot do Folio pós-fix. Bloqueio anterior: limite de chamadas Figma Starter.

#### P5-03 · Sincronizar tokens

Prioridade A · Base: protótipo/refinamento · Depende de: P0-07,P5-01

- **Trabalho** — Evoluir coleções primitivas/semânticas/geometria existentes; aliases, claro/escuro por modos se plano suportar, senão tema explícito e documentado. Usar mapeamento Android code syntax; export/reconcile DTCG.
- **Comprovação** — Diff semântico entre Kotlin/JSON/Figma; nenhuma cor arbitrária nos componentes salvo ilustração documentada; não publicar library sem aprovação.

#### P5-04 · Foundations board

Prioridade A · Base: a desenvolver · Depende de: P0-08,P0-10,P0-13

- **Trabalho** — Prancha de paleta, tipografia, geometria, spacing, profundidade, densidade e glyphs; exemplos contrastados; originais com nome e role.
- **Comprovação** — Auto-layout editável, texto real, variáveis ligadas; capturas em escala normal e dark.

#### P5-05 · Materials board

Prioridade A · Base: a desenvolver · Depende de: P1-16,P5-03

- **Trabalho** — Representar Paper/Porcelain/Frost/Optical/Graphite/Mineral com backdrop claro/escuro e estados; nomear aproximação de Figma, não afirmar refração real equivalente a Haze.
- **Comprovação** — Seis materiais com usos e proibições; links para sample/device screenshot e tokens.

#### P5-06 · Component sets

Prioridade A · Base: a desenvolver · Depende de: P2-39,P5-03

- **Trabalho** — Criar component sets e propriedades de estado/tamanho/tema/material conforme necessário: actions, dock, toolbar, composer, contextual, panels, dial, inputs, status, list/card. Evitar explosão combinatória.
- **Comprovação** — Instâncias reutilizáveis, props de texto e estado, aliases vinculados; documentação de N/A e variantes.

#### P5-07 · Protótipos de movimento

Prioridade B · Base: a desenvolver · Depende de: P3-12,P5-06

- **Trabalho** — Conectar fluxos de Morph/Merge/Separate/Dock/Reveal/Shared Element via prototyping/Smart Animate quando possível; nome/identidade consistente, alternativa estática anotada.
- **Comprovação** — Links start/end, duração e easing aproximados, interações testadas no protótipo; ressalva de diferença com Compose.

#### P5-08 · Comparação de direção

Prioridade A · Base: a desenvolver · Depende de: P0-03,P5-04

- **Trabalho** — Montar painéis Editorial/Spatial/Tactile sobre as mesmas fixtures neutras e conteúdo, claro/escuro; comparar propriedades e estados, não telas de produtos.
- **Comprovação** — Matriz de direções e temas com conteúdo equivalente e tabela de decisão; não exige mockups de apps.

#### P5-09 · Mockups Hub

Prioridade A · Base: a desenvolver · Depende de: P4-13,P5-06,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Criar dashboard, lista/detalhe, ações, estados de espera/erro e configurações com dados mock identificados; reusar tokens/instâncias.
- **Comprovação** — Claro/escuro e expanded relevante; componentes editáveis, sem raster da UI inteira.

#### P5-10 · Mockups Orbit

Prioridade A · Base: a desenvolver · Depende de: P4-14,P5-06,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Criar start, conteúdo, barra flutuante, seleção/ações, abas/painel e página de erro; mock URL segura e conteúdo não enganoso.
- **Comprovação** — Claro/escuro, compact/expanded, sem ações sobrepostas; barra adaptada ao teclado e leitura.

#### P5-11 · Mockups Folio

Prioridade A · Base: a desenvolver · Depende de: P4-15,P5-06,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Criar biblioteca, leitor, seleção contextual, importar, busca, offline/vazio e settings; validar comprimento real de títulos.
- **Comprovação** — Claro/escuro e leitura 200% como estudo; sem corte; texto editável.

#### P5-12 · Mockups Lens

Prioridade A · Base: a desenvolver · Depende de: P4-16,P5-06,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Criar visor, Pro controls, dial, zoom, painel avançado, captura/processamento e revisão; viewport com mídia própria/sintética; escuro operacional e claro onde adequado.
- **Comprovação** — Visor com overlay legível, botões acessíveis, landscape estudado, sem screenshot achatada.

#### P5-13 · Padrões secundários

Prioridade B · Base: a desenvolver · Depende de: P4-07,P4-08,P4-09,P4-10,P4-11,P4-12,P5-06

- **Trabalho** — Criar exemplos genéricos Settings/Search/Onboarding/Immersive/Reading/Workspace, variantes de erro, empty, permission e loading; mostrar teclado sem depender de fluxos de produto.
- **Comprovação** — Links e frames nomeados; comparação clara, layout adaptativo e conteúdo realista mas fictício.

#### P5-14 · Mapeamento código ↔ design

Prioridade A · Base: a desenvolver · Depende de: P5-06

- **Trabalho** — Criar tabela Figma component ID/variant ↔ Kotlin API ↔ tokens ↔ fixture ↔ testes. Avaliar Code Connect somente se ambiente/plano permitir; não inventar mappings publicados.
- **Comprovação** — Mapa versionado sem links quebrados; divergências e fallback visuais identificados.

#### P5-15 · Gate de design

Prioridade A · Base: a desenvolver · Depende de: P5-03,P5-04,P5-05,P5-06,P5-07,P5-08,P5-13,P5-14

- **Trabalho** — Revisar em escala 1x, fonte grande, temas, overflow e layer editável; solicitar aprovação explícita. Exportar PNG de referência própria com SHA/IDs se acesso permitir, manter original editável.
- **Comprovação** — Checklist visual da biblioteca e padrões genéricos assinado; correções de clipping em componentes e exemplos neutros; sem aprovação automática por compilação. Mockups de produtos não são condição.

### P6 — NOUS Spatial Sample 2.0 e ferramentas de revisão


#### P6-01 · Organização do sample

Prioridade A · Base: protótipo/refinamento · Depende de: P0-01

- **Trabalho** — Refatorar MainActivity grande em arquivos por demo/lab, state holders simples e rotas estáveis; manter applicationId, minSdk29, label e isolamento do catálogo original.
- **Comprovação** — Estrutura e testes de estado; build/install independente; não migrar apps reais.

#### P6-02 · Galeria de componentes

Prioridade A · Base: protótipo/refinamento · Depende de: P2-39

- **Trabalho** — Criar índice pesquisável por família, preview interativo e seletor de estado, code reference e descrição de uso; mostrar variantes e comportamento, não só lista de cards.
- **Comprovação** — Todas APIs P2 com fixture identificável e interação útil; estados desabilitados/busy e fallback.

#### P6-03 · Material playground

Prioridade A · Base: protótipo/refinamento · Depende de: P1-16

- **Trabalho** — Incluir material lab 2.0, fundos sintéticos, grade de qualidade e controle de motion/transparent, rótulo do renderer/fallback e medição observacional.
- **Comprovação** — Comparação reproduzível em screenshot; sem alegar medição GPU real por frame-clock.

#### P6-04 · Motion playground

Prioridade A · Base: protótipo/refinamento · Depende de: P3-12

- **Trabalho** — Mostrar todas as transições, reverse, interrupt, reduz movimento, haptic e tempos, com interação acessível; evitar render contínuo em segundo plano.
- **Comprovação** — Teste cada transição, fecha ao sair da tela e não gera loop; evidencia estado.

#### P6-05 · Product demos completas

Prioridade A · Base: protótipo/refinamento · Depende de: P4-13,P4-14,P4-15,P4-16,P8-01

- **Restrição vigente** — ADIADA — design específico de produto somente após prontidão da biblioteca (P8-01) e nova autorização do proprietário.
- **Trabalho** — Construir Hub/Orbit/Folio/Lens com múltiplas telas e estados; dados locais fictícios, nenhum acesso câmera, URL ou IA de verdade, callbacks simulados claramente marcados.
- **Comprovação** — Fluxos navegáveis e testáveis, botões úteis, back consistente, estados loading/erro simulados.

#### P6-06 · Painel de preferências

Prioridade A · Base: protótipo/refinamento · Depende de: P0-04,P3-02

- **Trabalho** — Garantir que Editorial/Spatial/Tactile realmente mudem tratamento; tema system/light/dark, escala, RTL, densidade, qualidade, reduzir motion/transparência e reset; persistir preferências de teste sem alterar sistema.
- **Comprovação** — Comparação imediata e restore após restart; labels localizados e sem opção falsa.

#### P6-07 · Modo revisão comparativa

Prioridade B · Base: a desenvolver · Depende de: P6-02,P6-03,P6-04

- **Trabalho** — Exibir antes/depois e três direções no mesmo conteúdo, screenshots acionáveis, fixture ID e SHA na tela de diagnóstico, export consentido sem PII.
- **Comprovação** — Comparação sem trocar dados; informações de versão conferidas; não exportar automaticamente.

#### P6-08 · Acessibilidade lab

Prioridade B · Base: a desenvolver · Depende de: P6-02

- **Trabalho** — Fixtures de fonte 100/130/150/200%, RTL, estados e navegação, contraste e teclado; instruções TalkBack real, diferenciar simulação de teste do sistema.
- **Comprovação** — Cenários reproduzíveis; sem override permanente de system settings.

#### P6-09 · Performance lab

Prioridade B · Base: a desenvolver · Depende de: P6-03,P6-04

- **Trabalho** — Incluir scroll longo, múltiplas superfícies, animações rápidas e CPU/GPU trace guiado; medir frame-clock como observação, Macrobenchmark separado; botão parar e reset.
- **Comprovação** — Nenhum loop fora da tela; export de métricas com contexto, sem confundir frame clock e GPU.

#### P6-10 · Testes do sample

Prioridade A · Base: a desenvolver · Depende de: P6-02,P6-03,P6-04,P6-06

- **Trabalho** — Instrumentação de estados e ações de componentes/fixtures neutras, navegação, back, restore, seleção, IME, tema e fonte; preservar regressões existentes das demos históricas sem exigir novas demos de produtos.
- **Comprovação** — Testes automatizados em API29/35 e relatórios com screenshot; sem crash ou estado órfão.

#### P6-11 · Workflow e artefato

Prioridade A · Base: protótipo/refinamento · Depende de: P6-10

- **Trabalho** — Preservar Android validation na branch, build+lint :spatial-sample, assinatura debug e raw APK sem ZIP. Separar publicação de artefato e release, não disparar stable/Maven, evitar ref main.
- **Comprovação** — APK identificado por run/attempt/SHA, checksum e apksigner válidos, CI verde; publicação privada somente após sucesso.

#### P6-12 · Préreleases experimentais futuras

Prioridade A · Base: protótipo/refinamento · Depende de: P6-11

- **Trabalho** — Workflow de release #68 usa IDs fixos do artefato aprovado; transformar para política de futuras builds de sample quando autorizado, validar run sucesso, head branch, digest, repo privado e tag única; sem sobrescrever #68.
- **Comprovação** — Prérelease com APK/checksum/signing/build-info, target exato, latest=false e tag não v*; sem conteúdo público.

#### P6-13 · Assinatura de debug e upgrade

Prioridade B · Base: a desenvolver · Depende de: P6-11

- **Trabalho** — Documentar que keystore debug de runners pode variar e exigir desinstalação; avaliar assinatura experimental estável apenas com autorização e secrets protegidos, não tocar keys dos consumidores.
- **Comprovação** — Procedimento seguro de upgrade/desinstalação e package ID; nenhuma credencial no repo/artifact.

#### P6-14 · Gate sample

Prioridade A · Base: a desenvolver · Depende de: P6-10,P6-11,P7-04

- **Trabalho** — Entregar novo APK com link verificável, guia de instalação e lista de cenários a avaliar; coletar feedback do proprietário com modelo de aparelho e tema.
- **Comprovação** — Run e release reais, teste de instalação, issue list e decisão de aprovação, sem claim de produção.

### P7 — Quality Assurance, acessibilidade, desempenho e governança


#### P7-01 · Testes unitários e invariantes

Prioridade A · Base: protótipo/refinamento · Depende de: P0-07,P2-01

- **Trabalho** — Cobrir tokens, resolução de direção/material, contraste, geometry, IDs/overflow, dial math, estados de motion e seleção. Usar dados extremos e erros intencionais.
- **Comprovação** — Todos testes passam; invariantes negativos cobertos; snapshots de lógica não dependem do dispositivo.

#### P7-02 · Semântica Compose

Prioridade A · Base: protótipo/refinamento · Depende de: P2-39

- **Trabalho** — Testes de role, selected/checked/stateDescription, contentDescription, click/disabled e setProgress; verificar foco único em rows e ausência de nós interativos escondidos.
- **Comprovação** — Testes reais de cada controle crítico; labels não duplicados, valores dinâmicos anunciados.

#### P7-03 · Matriz de layout

Prioridade A · Base: protótipo/refinamento · Depende de: P4-02,P4-03

- **Trabalho** — Testar 320/360/390/600/840/1200dp, portrait/landscape, multi-window/hinge, IME, RTL e fonte até 200%; testar combinações críticas, não produto cartesiano inviável.
- **Comprovação** — Relatório por cenário e screenshot; sem clipping, overlap, conteúdo bloqueado; falhas reproduzíveis.

#### P7-04 · Matriz de APIs

Prioridade A · Base: protótipo/refinamento · Depende de: P6-10

- **Trabalho** — Executar instrumentação API29/31/35 e API33+ óptica; adicionar API37 quando imagem disponível/estável. Distinguir assemble de run; manter testes e coleta antes de AGP remover package.
- **Comprovação** — Resultados por API com logs; fallback sólido API29–32; nenhum aumento de minSdk.

#### P7-05 · TalkBack e input alternativo

Prioridade A · Base: a desenvolver · Depende de: P7-02,P7-03

- **Trabalho** — Testar leitura e ordem de foco, navegação por switch/teclado/D-pad, teclado, gesto de retorno e ações não dependentes de arrastar/long press. Testar hardware real.
- **Comprovação** — Roteiro de tarefas e resultado, focus restoration e anúncios; nenhuma ação crítica inacessível.

#### P7-06 · Revisão de contraste

Prioridade A · Base: a desenvolver · Depende de: P1-11,P0-06

- **Trabalho** — Medir pares sólidos e pixels reais nos cenários ópticos, inclusive foto brilhante/escura, estados focus/selected/disabled; WCAG como referência, verificar não textual e não só cor.
- **Comprovação** — Relatório de contrast ratios, screenshots e fallback; não aceitar efeito bonito que prejudica texto.

#### P7-07 · Benchmark hardware

Prioridade A · Base: protótipo/refinamento · Depende de: P6-03,P6-04,P6-09

- **Trabalho** — Usar Poco X8 Pro do proprietário e aparelho de menor capacidade; Macrobenchmark/Perfetto em build adequada, não debug como medida final. Fixar refresh/temperatura, condições, datasets e repetições; registrar jank, P50/P90/P95/P99, frame overrun, startup e RAM.
- **Comprovação** — Relatório comparativo baseline vs candidate com raw traces, meta 16,67ms @60Hz / 8,33ms @120Hz como orçamento, não garantia; emulador não substitui hardware.

#### P7-08 · Orçamento de desempenho

Prioridade A · Base: a desenvolver · Depende de: P7-07

- **Trabalho** — Definir thresholds a partir do baseline real: tolerância de jank, frame time, memory/allocations, startup e bateria/temperatura; política de downgrade de óptica por risco; separar cold/warm.
- **Comprovação** — Tabela com limites aprovados e motivo, sem porcentagens inventadas; regressão crítica bloqueia merge.

#### P7-09 · Testes de stress

Prioridade B · Base: a desenvolver · Depende de: P7-07

- **Trabalho** — Long scroll, 1/3/6 superfícies ópticas, rápida troca de tabs, open/close 50x, teclado e background/foreground, rotação e memory pressure; medir retenção e crashes.
- **Comprovação** — Sem leak perceptível ou crescimento ilimitado, jank registrado; reduzir efeito se necessário.

#### P7-10 · Macrobenchmark e Baseline Profile

Prioridade B · Base: protótipo/refinamento · Depende de: P7-07

- **Trabalho** — Revisar módulo nous-benchmark opt-in, garantir que compila e roda, adicionar journeys do sample/catálogo, comparar perf e tamanho com profile; não distribuir profile não validado.
- **Comprovação** — Logs e traces do dispositivo, startup/frame metrics, relatório do impacto; compatibilidade com AGP/Kotlin.

#### P7-11 · Screenshot fixtures e goldens

Prioridade A · Base: protótipo/refinamento · Depende de: P5-15,P7-03

- **Trabalho** — Capturar fixtures determinísticas claro/escuro, dimensões, estado, fonte e densidade; aprovar golden manualmente, não promover falhas como referência. Separar óptica dependente de GPU e tolerância calibrada.
- **Comprovação** — Versionar manifest de golden com aprovação, SHA e device; visual_diff detecta regressões reais sem flaky masking.

#### P7-12 · CI visual regression

Prioridade A · Base: protótipo/refinamento · Depende de: P7-11

- **Trabalho** — Rodar matrix com snapshots limpos, salvar screenshots antes de uninstall, upload diffs e logs; separar render nondeterminístico, threshold justificado, não atualizar goldens automaticamente.
- **Comprovação** — Falha deliberada em mudança visual detectada; workflow verde após aprovação, raw evidence disponível.

#### P7-13 · ABI/API compatibility

Prioridade A · Base: protótipo/refinamento · Depende de: P2-01

- **Trabalho** — Evoluir abi_check.py além de javap superficial quando possível, analisar classes/Kotlin signatures/default args e recursos, comparar artefatos remotos baseline; preservar legacy APIs e coordenadas.
- **Comprovação** — Relatório de compatibilidade e migration notes; sem quebra silenciosa, deprecation com alternativa.

#### P7-14 · NOUS Guard / lint

Prioridade A · Base: protótipo/refinamento · Depende de: P0-07,P2-01

- **Trabalho** — Estender lint e nous-check para impedir Haze público, cor/shape hardcoded fora de tokens, dependências locais em apps, labels faltando detectáveis e APIs proibidas; heurísticas advisory, determinísticas error.
- **Comprovação** — Fixtures positivos/negativos, report claro, nenhum falso positivo crítico; validação do consumidor independente.

#### P7-15 · Modularização gradual

Prioridade B · Base: protótipo/refinamento · Depende de: P7-13

- **Trabalho** — Avaliar separar foundations/materials/motion/components/patterns/icons/testing/lint sem quebrar facade com.felipeserver.nous:designsystem; mapear grafo, evitar ciclos e módulos demais.
- **Comprovação** — ADR com antes/depois e métricas de build; teste de ABI e smoke consumer; migração incremental, não big bang.

#### P7-16 · Dependências e supply chain

Prioridade A · Base: protótipo/refinamento · Depende de: P7-13

- **Trabalho** — Validar licenças, dependências transitivas, checksum verification candidate, versão Gradle/AGP/Kotlin/BOM/Haze; não atualizar tudo sem necessidade. Credenciais de package read-only em consumer, secrets nunca cacheados.
- **Comprovação** — Relatório de licenças/checksums aprovados, CI e smoke remotos, nenhum segredo em logs/artifacts.

#### P7-17 · Cache e reproducibilidade

Prioridade B · Base: protótipo/refinamento · Depende de: P7-16

- **Trabalho** — Preservar Gradle Build Cache, snapshots limpos, no configuration-cache em consumidores até provar freshness check; medir cold/warm CI, cache read-only branch; evitar cache de signing keys.
- **Comprovação** — Builds equivalentes produzem comportamento equivalente; FROM-CACHE e timing registrados; validação de sync sempre executa.

#### P7-18 · Gate QA

Prioridade A · Base: a desenvolver · Depende de: P7-01,P7-02,P7-04,P7-05,P7-06,P7-08,P7-11,P7-13

- **Trabalho** — Consolidar evidências por fase, severidade e dono; bug visual que impede ação, crash, inacessibilidade e regressão grave bloqueiam. Problema não resolvido fica marcado e com reprodução.
- **Comprovação** — Checklist assinado, links run/trace/screenshots, zero bloqueador; aprovação humana da qualidade real.

### P8 — Integração, publicação e migração gradual


#### P8-01 · Decisão go/no-go

Prioridade A · Base: a desenvolver · Depende de: P0-16,P1-17,P2-40,P3-13,P4-18,P5-15,P6-14,P7-18

- **Trabalho** — Avaliar prontidão da biblioteca independente, revisar gates e evidências dos componentes/padrões genéricos e solicitar aceite explícito. Não depende de redesign de consumidores; só após aprovação e nova autorização retomar tarefas adiadas de design de produto.
- **Comprovação** — Decisão explícita do proprietário com SHA, evidências, versão/escopo e pendências; não implica autorização de merge, publicação ou migração.

#### P8-02 · Estratégia de API e versão

Prioridade A · Base: a desenvolver · Depende de: P8-01,P7-13

- **Trabalho** — Decidir opt-in experimental → API estável, marcar deprecations sem remoção, manter coordenada Maven e pin exato, definir release notes e política de compatibilidade.
- **Comprovação** — Migration guide por componente, ABI report, sem alteração default não aprovada; nenhum v* tag automático.

#### P8-03 · Reconciliação com main

Prioridade A · Base: a desenvolver · Depende de: P8-02

- **Trabalho** — Rebase/merge controlado após autorização, conferir commits concorrentes, workflows e contratos de release; branch protection/checks preservados, não usar force push.
- **Comprovação** — Diff revisado e conflitos resolvidos, CI completa, nenhum asset experimental publicado acidentalmente.

#### P8-04 · Publicação remota e smoke

Prioridade A · Base: a desenvolver · Depende de: P8-03

- **Trabalho** — Publicar dev version da main somente após aprovação para merge; confirmar run, Maven POM nous.source.sha, metadata e AAR; smoke consumer standalone com refresh e API29.
- **Comprovação** — Artifact remoto autenticado, versão imutável, SHA corresponde, sem local fallback; smoke passa.

#### P8-05 · Plano de migração por app

Prioridade A · Base: a desenvolver · Depende de: P8-04,P0-02

- **Trabalho** — Ler AGENTS.md e requisitos do produto, inventário de versões e componentes; branch por app, pin lock, registrar before/after e equivalência funcional; definir sequência conforme risco.
- **Comprovação** — 4 planos com telas, componentes, blockers, CI e rollback; sem alterar app sem autorização específica.

#### P8-06 · Folio — piloto editorial

Prioridade A · Base: a desenvolver · Depende de: P8-05

- **Trabalho** — Começar por biblioteca ou leitor de menor risco, integrar shared header/list/material/dock, manter importação, dados e posição de leitura; depois contexto e settings.
- **Comprovação** — Comparativo visual, build remote-only, teste de fluxo real e usuário aprova antes de avançar.

#### P8-07 · Orbit — piloto content-first

Prioridade A · Base: a desenvolver · Depende de: P8-05

- **Trabalho** — Migrar toolbar/composer e navegação por etapas, preservar custom tabs, sessão, links, ações, routing, back e segurança. Testar teclado, modo imersivo e painel de abas.
- **Comprovação** — Build com lock Maven verificado, teste links/abas/ações existentes e screenshots; sem regressão de navegação.

#### P8-08 · Lens — piloto tátil

Prioridade A · Base: a desenvolver · Depende de: P8-05

- **Trabalho** — Migrar controles por camada (não engine câmera), manter capture pipeline, parâmetros, processamento e permissões. Validar visibilidade no preview real e latência; fallback óptico se SurfaceView não amostrado.
- **Comprovação** — Captura e parâmetros equivalentes, real device, perfil de performance, build remoto; nenhuma alteração de imagem sem pedido.

#### P8-09 · Hub — piloto workspace

Prioridade A · Base: a desenvolver · Depende de: P8-05

- **Trabalho** — Preservar minSdk29, identidade atual dark-only enquanto necessário, runtime local MNN/ONNX e compatibilidade AGP/Kotlin/Compose; migrar cards, dados e shell sem tocar lógica de modelo.
- **Comprovação** — Build remote-only, teste de runtime e workflows do Hub, sem forçar upgrade de SDK/dependência sem motivo.

#### P8-10 · Revisão cruzada de família

Prioridade A · Base: a desenvolver · Depende de: P8-06,P8-07,P8-08,P8-09

- **Trabalho** — Comparar apps juntos: paleta, tipografia, materiais, símbolos, interação e densidade, sem exigir mesma arquitetura. Conferir estado claro/escuro suportado por cada app.
- **Comprovação** — Prancha de telas reais, QA de tarefas, revisão do proprietário; divergências intencionais documentadas.

#### P8-11 · Sincronização obrigatória

Prioridade A · Base: protótipo/refinamento · Depende de: P8-04

- **Trabalho** — Preservar tools/consumer/sync_design_system.py, lock exato, verificação de main SHA/POM/run e --refresh-dependencies; configurar secrets no ambiente, não inserir em source.
- **Comprovação** — Todos consumidores com lock verificado antes de build, sem composite/mavenLocal/AAR local; CI falha se versão obsoleta.

#### P8-12 · Rollback e rollout

Prioridade A · Base: a desenvolver · Depende de: P8-10,P8-11

- **Trabalho** — Manter feature opt-in e possibilidade de voltar para artefato/layout anterior via processo explícito compatível com política de freshness; preservar migrações de dados e assinatura, rollback não destrutivo.
- **Comprovação** — Teste rollback em branch, versão de referência, instruções e responsável; dados do usuário intactos.

#### P8-13 · Publicação estável

Prioridade A · Base: a desenvolver · Depende de: P8-12

- **Trabalho** — Somente após autorização: versão/CHANGELOG, tag v* explícita, workflow Maven e smoke, releases privados de APKs com checksum e signing. Nunca marcar experimental como latest estável.
- **Comprovação** — Tag e artefato verificáveis, apps compilados, publicação aprovada; nenhuma credencial ou release público.

#### P8-14 · Manutenção pós-migração

Prioridade B · Base: a desenvolver · Depende de: P8-13

- **Trabalho** — Criar política de contribuição e review visual, ownership, regressões, métricas e changelog, calendário de reavaliação conforme demanda. Evitar novos componentes duplicados.
- **Comprovação** — AGENTS atualizado após aprovação, issue/PR template com evidência e docs; backlog residual e decisões registradas.

## B · Fichas das 19 famílias e mapa das 71 APIs

Cada linha traz o arquivo e a linha do SHA de referência. Cada link numérico abre um nó Figma do manifesto fixado. L indica tema claro e D indica escuro. Os nomes dos eixos seguem o manifesto. Confirmar nós ao vivo antes de editar. As fichas propõem ensaios e não declaram defeitos em variantes sem inspeção.

### C01 · Ações

Hierarquia primária única. Pressionar, soltar fora, disparar duas vezes e observar largura, foco e estado de envio. Comparar primário, secundário e texto.

**NousButton** · [NousActions.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt#L110) · 24 variantes

- [10:127](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-127) L, Style=Primary, State=Default
- [10:133](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-133) L, Style=Primary, State=Pressed
- [10:139](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-139) L, Style=Primary, State=Focused
- [10:145](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-145) L, Style=Primary, State=Disabled
- [10:151](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-151) L, Style=Secondary, State=Default
- [10:157](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-157) L, Style=Secondary, State=Pressed
- [10:163](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-163) L, Style=Secondary, State=Focused
- [10:169](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-169) L, Style=Secondary, State=Disabled
- [10:175](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-175) L, Style=Text, State=Default
- [10:181](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-181) L, Style=Text, State=Pressed
- [10:187](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-187) L, Style=Text, State=Focused
- [10:193](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-193) L, Style=Text, State=Disabled
- [10:130](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-130) D, Style=Primary, State=Default
- [10:136](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-136) D, Style=Primary, State=Pressed
- [10:142](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-142) D, Style=Primary, State=Focused
- [10:148](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-148) D, Style=Primary, State=Disabled
- [10:154](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-154) D, Style=Secondary, State=Default
- [10:160](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-160) D, Style=Secondary, State=Pressed
- [10:166](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-166) D, Style=Secondary, State=Focused
- [10:172](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-172) D, Style=Secondary, State=Disabled
- [10:178](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-178) D, Style=Text, State=Default
- [10:184](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-184) D, Style=Text, State=Pressed
- [10:190](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-190) D, Style=Text, State=Focused
- [10:196](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-196) D, Style=Text, State=Disabled

**NousIconButton** · [NousActions.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt#L119) · 8 variantes

- [10:223](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-223) L, State=Default
- [10:231](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-231) L, State=Pressed
- [10:239](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-239) L, State=Focused
- [10:247](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-247) L, State=Disabled
- [10:227](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-227) D, State=Default
- [10:235](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-235) D, State=Pressed
- [10:243](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-243) D, State=Focused
- [10:251](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-251) D, State=Disabled

**NousFloatingButton** · [NousActions.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt#L127) · 4 variantes

- [10:283](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-283) L, State=Default
- [10:291](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-291) L, State=Pressed
- [10:287](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-287) D, State=Default
- [10:295](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-295) D, State=Pressed

### C02 · Controles adicionais

Reutilizar a linha em preferências. Usar radio para escolha única e agrupar ações relacionadas. Testar legenda longa e área final sem sobreposição.

**NousFloatingActionGroup** · [NousAdditionalControls.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt#L19) · 2 variantes

- [10:330](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-330) L
- [10:341](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-341) D

**NousSettingsRow** · [NousAdditionalControls.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt#L26) · 4 variantes

- [10:384](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-384) L, State=Default
- [10:398](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-398) L, State=Disabled
- [10:391](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-391) D, State=Default
- [10:405](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-405) D, State=Disabled

**NousRadioGroup** · [NousAdditionalControls.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt#L47) · 6 variantes

- [10:452](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-452) L, Selection=None
- [10:480](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-480) L, Selection=First
- [10:510](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-510) L, Selection=Second
- [10:466](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-466) D, Selection=None
- [10:495](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-495) D, Selection=First
- [10:525](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-525) D, Selection=Second

### C03 · Navegação avançada

Medir a capacidade incluindo overflow. No seletor estabilizar rótulos. Na paleta de comandos diferenciar criar de salvar. Selecionar, cancelar e recuperar foco.

**NousActionToolbar** · [NousAdvancedNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt#L23) · 4 variantes

- [10:613](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-613) L, State=Default
- [10:635](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-635) L, State=Disabled
- [10:624](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-624) D, State=Default
- [10:646](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-646) D, State=Disabled

**NousFloatingTopBar** · [NousAdvancedNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt#L51) · 2 variantes

- [10:713](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-713) L
- [10:722](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-722) D

**NousSplitToolbar** · [NousAdvancedNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt#L61) · 2 variantes

- [10:759](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-759) L
- [10:776](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-776) D

**NousSegmentedControl** · [NousAdvancedNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt#L70) · 6 variantes

- [10:837](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-837) L, Selection=First
- [10:857](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-857) L, Selection=Second
- [10:877](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-877) L, Selection=Third
- [10:847](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-847) D, Selection=First
- [10:867](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-867) D, Selection=Second
- [10:887](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-887) D, Selection=Third

**NousAdaptiveNavigation** · [NousAdvancedNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt#L115) · 4 variantes

- [10:949](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-949) L, Layout=Horizontal
- [10:977](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-977) L, Layout=Vertical
- [10:963](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-963) D, Layout=Horizontal
- [10:991](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-991) D, Layout=Vertical

**NousCommandPalette** · [NousAdvancedNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt#L150) · 4 variantes

- [10:1073](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1073) L, State=Empty
- [10:1127](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1127) L, State=Filtered
- [10:1100](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1100) D, State=Empty
- [10:1147](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1147) D, State=Filtered

**NousContextualToolbar** · [NousAdvancedNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt#L167) · 2 variantes

- [10:1273](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1273) L
- [10:1285](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1285) D

### C04 · Entradas adicionais

Rever o X de senha visível, substituir reticências de seleção por indicador de abertura. Stepper simétrico com valor de largura estável. Testar mínimo, máximo e indisponibilidade.

**NousChip** · [NousExtraInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt#L15) · 6 variantes

- [10:1334](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1334) L, State=Unselected
- [10:1340](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1340) L, State=Selected
- [10:1350](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1350) L, State=Disabled
- [10:1337](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1337) D, State=Unselected
- [10:1345](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1345) D, State=Selected
- [10:1353](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1353) D, State=Disabled

**NousSelectField** · [NousExtraInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt#L19) · 6 variantes

- [10:1380](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1380) L, State=Default
- [10:1396](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1396) L, State=Open
- [10:1430](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1430) L, State=Disabled
- [10:1388](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1388) D, State=Default
- [10:1413](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1413) D, State=Open
- [10:1439](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1439) D, State=Disabled

**NousStepper** · [NousExtraInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt#L33) · 6 variantes

- [10:1494](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1494) L, State=Default
- [10:1510](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1510) L, State=Minimum
- [10:1526](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1526) L, State=Maximum
- [10:1502](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1502) D, State=Default
- [10:1518](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1518) D, State=Minimum
- [10:1534](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1534) D, State=Maximum

**NousPasswordField** · [NousExtraInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt#L44) · 6 variantes

- [10:1586](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1586) L, State=Hidden
- [10:1602](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1602) L, State=Visible
- [10:1618](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1618) L, State=Disabled
- [10:1594](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1594) D, State=Hidden
- [10:1610](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1610) D, State=Visible
- [10:1627](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1627) D, State=Disabled

### C05 · Feedback

Título funcional e consequência específica. Testar desfazer, perda de foco, ação longa e carregamento em claro e escuro sem salto.

**NousDialog** · [NousFeedback.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousFeedback.kt#L9) · 2 variantes

- [10:1685](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1685) L
- [10:1694](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1694) D

**NousSnackbar** · [NousFeedback.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousFeedback.kt#L17) · 2 variantes

- [10:1731](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1731) L
- [10:1735](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1735) D

**NousProgress** · [NousFeedback.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousFeedback.kt#L23) · 2 variantes

- [10:1757](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1757) L
- [10:1761](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1761) D

### C06 · Entradas básicas

Rótulo persistente, limite funcional contínuo, mensagem de erro acionável. Verificar texto colado, limpar, foco, senha, seleção sem cor, gesto desabilitado.

**NousTextField** · [NousInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt#L51) · 8 variantes

- [10:1786](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1786) L, State=Default
- [10:1800](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1800) L, State=Focused
- [10:1812](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1812) L, State=Error
- [10:1826](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1826) L, State=Disabled
- [10:1793](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1793) D, State=Default
- [10:1806](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1806) D, State=Focused
- [10:1819](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1819) D, State=Error
- [10:1833](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1833) D, State=Disabled

**NousSearchBar** · [NousInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt#L59) · 4 variantes

- [10:1880](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1880) L, State=Empty
- [10:1896](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1896) L, State=Filled
- [10:1888](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1888) D, State=Empty
- [10:1906](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1906) D, State=Filled

**NousSwitch** · [NousInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt#L96) · 6 variantes

- [10:1964](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1964) L, State=Off
- [10:1972](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1972) L, State=On
- [10:1980](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1980) L, State=Disabled
- [10:1968](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1968) D, State=Off
- [10:1976](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1976) D, State=On
- [10:1984](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-1984) D, State=Disabled

**NousCheckbox** · [NousInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt#L101) · 6 variantes

- [10:2016](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2016) L, State=Unchecked
- [10:2022](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2022) L, State=Checked
- [10:2032](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2032) L, State=Disabled
- [10:2019](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2019) D, State=Unchecked
- [10:2027](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2027) D, State=Checked
- [10:2035](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2035) D, State=Disabled

**NousSlider** · [NousInputs.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt#L159) · 4 variantes

- [10:2062](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2062) L, State=Default
- [10:2072](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2072) L, State=Disabled
- [10:2067](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2067) D, State=Default
- [10:2077](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2077) D, State=Disabled

### C07 · Conteúdo e controles especializados

Testar extremos do intervalo, busca vazia e resultados, imagens reais e sem imagem. Na permissão explicar benefício e adiamento. Confirmar cabeçalho recolhido sem corte.

**NousRangeSlider** · [NousMoreComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt#L14) · 4 variantes

- [10:2117](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2117) L, State=Default
- [10:2129](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2129) L, State=Disabled
- [10:2123](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2123) D, State=Default
- [10:2135](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2135) D, State=Disabled

**NousSearchField** · [NousMoreComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt#L42) · 6 variantes

- [10:2177](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2177) L, State=Empty
- [10:2195](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2195) L, State=Filled
- [10:2215](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2215) L, State=Loading
- [10:2186](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2186) D, State=Empty
- [10:2205](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2205) D, State=Filled
- [10:2226](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2226) D, State=Loading

**NousListItem** · [NousMoreComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt#L58) · 4 variantes

- [10:2289](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2289) L, State=Default
- [10:2309](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2309) L, State=Disabled
- [10:2299](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2299) D, State=Default
- [10:2319](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2319) D, State=Disabled

**NousMediaCard** · [NousMoreComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt#L77) · 2 variantes

- [10:2381](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2381) L
- [10:2388](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2388) D

**NousTooltip** · [NousMoreComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt#L89) · 2 variantes

- [10:2419](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2419) L, State=Visible
- [10:2426](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2426) D, State=Visible

**NousPermissionRationale** · [NousMoreComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt#L95) · 2 variantes

- [10:2457](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2457) L
- [10:2467](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2467) D

**NousCollapsingHeader** · [NousMoreComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt#L101) · 4 variantes

- [10:2507](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2507) L, State=Expanded
- [10:2517](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2517) L, State=Collapsed
- [10:2512](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2512) D, State=Expanded
- [10:2521](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2521) D, State=Collapsed

**NousActionButton** · [NousMoreComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt#L115) · 18 variantes

- [10:2555](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2555) L, Style=Primary, State=Default
- [10:2561](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2561) L, Style=Primary, State=Loading
- [10:2569](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2569) L, Style=Primary, State=Disabled
- [10:2575](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2575) L, Style=Tonal, State=Default
- [10:2581](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2581) L, Style=Tonal, State=Loading
- [10:2589](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2589) L, Style=Tonal, State=Disabled
- [10:2595](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2595) L, Style=Destructive, State=Default
- [10:2601](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2601) L, Style=Destructive, State=Loading
- [10:2609](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2609) L, Style=Destructive, State=Disabled
- [10:2558](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2558) D, Style=Primary, State=Default
- [10:2565](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2565) D, Style=Primary, State=Loading
- [10:2572](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2572) D, Style=Primary, State=Disabled
- [10:2578](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2578) D, Style=Tonal, State=Default
- [10:2585](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2585) D, Style=Tonal, State=Loading
- [10:2592](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2592) D, Style=Tonal, State=Disabled
- [10:2598](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2598) D, Style=Destructive, State=Default
- [10:2605](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2605) D, Style=Destructive, State=Loading
- [10:2612](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2612) D, Style=Destructive, State=Disabled

### C08 · Navegação básica

Indicar destino por forma e texto. Abas com linha e peso em estudo, distintas de opção exclusiva. Garantir acesso ao último destino com texto grande.

**NousNavigationBar** · [NousNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousNavigation.kt#L30) · 6 variantes

- [10:2642](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2642) L, Selection=First
- [10:2670](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2670) L, Selection=Second
- [10:2698](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2698) L, Selection=Third
- [10:2656](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2656) D, Selection=First
- [10:2684](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2684) D, Selection=Second
- [10:2712](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2712) D, Selection=Third

**NousToolbar** · [NousNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousNavigation.kt#L52) · 2 variantes

- [10:2794](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2794) L
- [10:2805](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2805) D

**NousTabBar** · [NousNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousNavigation.kt#L63) · 6 variantes

- [10:2848](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2848) L, Selection=First
- [10:2870](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2870) L, Selection=Second
- [10:2892](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2892) L, Selection=Third
- [10:2859](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2859) D, Selection=First
- [10:2881](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2881) D, Selection=Second
- [10:2903](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2903) D, Selection=Third

### C09 · Estados semânticos

Ajustar iconografia de aviso e informação. Skeleton segue anatomia final. Detalhes alinhados com seta e ações semânticas. Não tratar X como expansão.

**NousStatusBadge** · [NousStatusComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt#L23) · 8 variantes

- [10:2973](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2973) L, Status=Success
- [10:2981](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2981) L, Status=Warning
- [10:2989](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2989) L, Status=Error
- [10:2997](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2997) L, Status=Info
- [10:2977](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2977) D, Status=Success
- [10:2985](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2985) D, Status=Warning
- [10:2993](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-2993) D, Status=Error
- [10:3001](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3001) D, Status=Info

**NousBanner** · [NousStatusComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt#L32) · 8 variantes

- [10:3033](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3033) L, Status=Info
- [10:3047](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3047) L, Status=Success
- [10:3061](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3061) L, Status=Warning
- [10:3075](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3075) L, Status=Error
- [10:3040](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3040) D, Status=Info
- [10:3054](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3054) D, Status=Success
- [10:3068](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3068) D, Status=Warning
- [10:3082](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3082) D, Status=Error

**NousErrorState** · [NousStatusComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt#L45) · 2 variantes

- [10:3129](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3129) L
- [10:3137](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3137) D

**NousSkeleton** · [NousStatusComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt#L50) · 2 variantes

- [10:3171](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3171) L
- [10:3177](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3177) D

**NousExpandableCard** · [NousStatusComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt#L55) · 4 variantes

- [10:3205](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3205) L, State=Collapsed
- [10:3217](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3217) L, State=Expanded
- [10:3211](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3211) D, State=Collapsed
- [10:3225](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3225) D, State=Expanded

**NousBottomActionBar** · [NousStatusComponents.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt#L86) · 2 variantes

- [10:3273](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3273) L
- [10:3279](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3279) D

### C10 · Superfícies e painéis

Eliminar cartões por linha quando o espaço basta. Menus ancorados ao acionador, fechamento previsível. Testar IME, última opção, seleção, fundo sólido e rolagem.

**NousCard** · [NousSurfaces.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt#L15) · 2 variantes

- [10:3310](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3310) L
- [10:3314](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3314) D

**NousOptionSurface** · [NousSurfaces.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt#L21) · 6 variantes

- [10:3336](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3336) L, State=Unselected
- [10:3346](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3346) L, State=Selected
- [10:3358](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3358) L, State=Disabled
- [10:3341](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3341) D, State=Unselected
- [10:3352](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3352) D, State=Selected
- [10:3363](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3363) D, State=Disabled

**NousDropdownMenu** · [NousSurfaces.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt#L33) · 2 variantes

- [10:3400](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3400) L
- [10:3414](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3414) D

**NousSheet** · [NousSurfaces.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt#L41) · 2 variantes

- [10:3466](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3466) L
- [10:3479](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3479) D

### C11 · Instrumentos e entrada Spatial

Precisão por gesto e botões, valor tabular anunciado, unidade e passos corretos. Compositor mantém texto, envio, sugestões e foco na mudança de largura.

**SpatialPrecisionDial** · [SpatialControls.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialControls.kt#L64) · 6 variantes

- [10:3531](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3531) L, State=Default
- [10:3559](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3559) L, State=Minimum
- [10:3587](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3587) L, State=Maximum
- [10:3545](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3545) D, State=Default
- [10:3573](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3573) D, State=Minimum
- [10:3601](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3601) D, State=Maximum

**SpatialComposer** · [SpatialControls.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialControls.kt#L141) · 4 variantes

- [10:3683](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3683) L, State=Empty
- [10:3709](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3709) L, State=Filled
- [10:3696](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3696) D, State=Empty
- [10:3722](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3722) D, State=Filled

**SpatialCompactComposer** · [SpatialControls.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialControls.kt#L164) · 4 variantes

- [10:3799](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3799) L, State=Empty
- [10:3817](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3817) L, State=Filled
- [10:3808](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3808) D, State=Empty
- [10:3826](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3826) D, State=Filled

**SpatialPrecisionSlider** · [SpatialControls.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialControls.kt#L213) · 4 variantes

- [10:3883](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3883) L, State=Default
- [10:3913](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3913) L, State=Disabled
- [10:3898](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3898) D, State=Default
- [10:3928](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3928) D, State=Disabled

### C12 · Fundações Spatial

Comparar perfis sobre o mesmo conteúdo. Papel mantém escala física, metadados não competem com título. Medir contraste da textura, gradiente e estado pressionado.

**SpatialSurface** · [SpatialFoundation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialFoundation.kt#L116) · 24 variantes

- [10:4018](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4018) L, Material=Paper, Finish=Smooth
- [10:4036](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4036) L, Material=Porcelain, Finish=Satin
- [10:4054](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4054) L, Material=Frost, Finish=Default
- [10:4072](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4072) L, Material=Optical, Finish=Default
- [10:4090](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4090) L, Material=Graphite, Finish=Default
- [10:4108](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4108) L, Material=Mineral, Finish=Default
- [38:2166](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=38-2166) L, Material=Paper, Finish=FineGrain
- [38:2175](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=38-2175) L, Material=Paper, Finish=Fiber
- [38:2184](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=38-2184) L, Material=Porcelain, Finish=Matte
- [38:2193](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=38-2193) L, Material=Porcelain, Finish=Glazed
- [46:2296](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=46-2296) L, Material=Paper, Finish=Laid
- [46:2306](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=46-2306) L, Material=Paper, Finish=Pressed
- [10:4027](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4027) D, Material=Paper, Finish=Smooth
- [10:4045](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4045) D, Material=Porcelain, Finish=Satin
- [10:4063](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4063) D, Material=Frost, Finish=Default
- [10:4081](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4081) D, Material=Optical, Finish=Default
- [10:4099](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4099) D, Material=Graphite, Finish=Default
- [10:4117](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4117) D, Material=Mineral, Finish=Default
- [38:2202](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=38-2202) D, Material=Paper, Finish=FineGrain
- [38:2211](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=38-2211) D, Material=Paper, Finish=Fiber
- [38:2220](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=38-2220) D, Material=Porcelain, Finish=Matte
- [38:2229](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=38-2229) D, Material=Porcelain, Finish=Glazed
- [46:2316](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=46-2316) D, Material=Paper, Finish=Laid
- [46:2326](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=46-2326) D, Material=Paper, Finish=Pressed

**SpatialEditorialHeader** · [SpatialFoundation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialFoundation.kt#L180) · 2 variantes

- [10:4174](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4174) L
- [10:4179](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4179) D

**SpatialMetadata** · [SpatialFoundation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialFoundation.kt#L188) · 2 variantes

- [10:4204](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4204) L
- [10:4208](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4208) D

### C13 · Navegação Spatial

Remover aparência de campo em título estático. No dock, preservar nomes quando couberem. Menu expande na origem e devolve foco. A seleção substitui comandos que perderam relevância.

**SpatialSplitBar** · [SpatialNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt#L32) · 2 variantes

- [10:4233](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4233) L
- [10:4250](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4250) D

**SpatialDock** · [SpatialNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt#L71) · 6 variantes

- [10:4311](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4311) L, Layout=Expanded
- [10:4339](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4339) L, Layout=Compact
- [10:4355](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4355) L, Layout=Vertical
- [10:4325](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4325) D, Layout=Expanded
- [10:4347](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4347) D, Layout=Compact
- [10:4369](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4369) D, Layout=Vertical

**SpatialMorphMenu** · [SpatialNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt#L136) · 4 variantes

- [10:4451](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4451) L, State=Collapsed
- [10:4465](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4465) L, State=Expanded
- [10:4458](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4458) D, State=Collapsed
- [10:4485](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4485) D, State=Expanded

**SpatialContextCapsule** · [SpatialNavigation.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt#L187) · 2 variantes

- [10:4571](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4571) L
- [10:4583](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4583) D

### C14 · Padrões Spatial

Respeitar insets uma vez, medir rodapé, reservar saída do painel. Conferir detentes curtos e longos, confirmação fixa e grade assimétrica com títulos reais.

**SpatialScaffold** · [SpatialPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialPatterns.kt#L22) · 2 variantes

- [10:4632](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4632) L
- [10:4660](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4660) D

**SpatialDetentSheet** · [SpatialPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialPatterns.kt#L44) · 4 variantes

- [10:4754](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4754) L, Detent=Partial
- [10:4784](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4784) L, Detent=Expanded
- [10:4769](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4769) D, Detent=Partial
- [10:4808](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4808) D, Detent=Expanded

**SpatialActionSheet** · [SpatialPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialPatterns.kt#L81) · 2 variantes

- [10:4922](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4922) L
- [10:4937](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4937) D

**SpatialEditorialGrid** · [SpatialPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialPatterns.kt#L100) · 4 variantes

- [10:4992](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-4992) L, Layout=SideBySide
- [10:5014](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5014) L, Layout=Stacked
- [10:5003](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5003) D, Layout=SideBySide
- [10:5025](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5025) D, Layout=Stacked

### C15 · Controle tátil

Executar M02. Verificar recuo igual nos extremos, símbolo ligado, contraste, área clicável única, vibração e redução de movimento.

**SpatialTactileSwitch** · [SpatialTactileSwitch.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt#L11) · 6 variantes

- [10:5095](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5095) L, State=Off
- [10:5111](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5111) L, State=On
- [10:5129](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5129) L, State=Disabled
- [10:5103](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5103) D, State=Off
- [10:5120](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5120) D, State=On
- [10:5137](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5137) D, State=Disabled

### C16 · Materiais

Verificar fonte de amostragem única, ausência de autorreferência, rolamento sobre fotos e texto, transparência reduzida, host ausente e hardware incompatível.

**NousGlassHost** · [NousGlass.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/materials/NousGlass.kt#L56) · 4 variantes

- [10:5192](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5192) L, Quality=Optical
- [10:5210](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5210) L, Quality=Opaque
- [10:5201](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5201) D, Quality=Optical
- [10:5219](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5219) D, Quality=Opaque

**NousGlassSurface** · [NousGlass.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/materials/NousGlass.kt#L100) · 8 variantes

- [10:5276](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5276) L, Material=Solid
- [10:5294](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5294) L, Material=Regular
- [10:5312](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5312) L, Material=Thin
- [10:5330](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5330) L, Material=Dense
- [10:5285](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5285) D, Material=Solid
- [10:5303](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5303) D, Material=Regular
- [10:5321](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5321) D, Material=Thin
- [10:5339](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5339) D, Material=Dense

### C17 · Óptica

Comparar Frost e Optical em movimento com geometria idêntica. Medir bordas e centro. Se não houver vantagem perceptível, documentar o custo e propor redução de variantes.

**NousOpticalSurface** · [NousOpticalPolicy.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/materials/NousOpticalPolicy.kt#L38) · 10 variantes

- [10:5399](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5399) L, Profile=Paper
- [10:5417](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5417) L, Profile=Frost
- [10:5435](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5435) L, Profile=Clear
- [10:5453](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5453) L, Profile=Dense
- [10:5471](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5471) L, Profile=Ink
- [10:5408](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5408) D, Profile=Paper
- [10:5426](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5426) D, Profile=Frost
- [10:5444](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5444) D, Profile=Clear
- [10:5462](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5462) D, Profile=Dense
- [10:5480](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5480) D, Profile=Ink

### C18 · Padrões básicos

Reutilizar linha de preferências. Estados vazios com saída relevante. Títulos longos não empurram ações. Evitar cabeçalho cerimonial em telas simples.

**NousScreenHeader** · [NousPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt#L16) · 2 variantes

- [10:5540](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5540) L
- [10:5544](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5544) D

**NousSettingsGroup** · [NousPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt#L26) · 2 variantes

- [10:5566](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5566) L
- [10:5582](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5582) D

**NousSettingsSwitch** · [NousPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt#L33) · 6 variantes

- [10:5640](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5640) L, State=Off
- [10:5654](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5654) L, State=On
- [10:5668](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5668) L, State=Disabled
- [10:5647](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5647) D, State=Off
- [10:5661](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5661) D, State=On
- [10:5675](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5675) D, State=Disabled

**NousEmptyState** · [NousPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt#L48) · 2 variantes

- [10:5722](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5722) L
- [10:5731](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5731) D

**NousScaffold** · [NousPatterns.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt#L59) · 2 variantes

- [10:5768](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5768) L
- [10:5796](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5796) D

### C19 · Layout adaptativo

Conferir largura real e margem em cinco dimensões, RTL e 200%. Testar detalhe aberto, teclado, rotação, restauração de seleção e acesso ao último item.

**NousAdaptiveScaffold** · [NousAdaptiveScaffold.kt](https://github.com/felipeolimadev/Design-System-NOUS/blob/80536855b6088b2c6e2373891f3998762db52b0d/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousAdaptiveScaffold.kt#L16) · 4 variantes

- [10:5893](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5893) L, Layout=Compact
- [10:5949](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5949) L, Layout=Expanded
- [10:5921](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5921) D, Layout=Compact
- [10:5973](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-5973) D, Layout=Expanded

## C · Formulário de repasse entre agentes

Copiar somente o bloco. Cada campo deve caber em uma ou duas linhas.

```text
Missão e ID oficial
SHA de partida e remoto conferido
Arquivos ou nós sob responsabilidade
Problema observável e hipótese
Alteração executada e justificativa
Teste que reproduzia o problema
Teste posterior e resultado por plataforma
Artefato, tema, estado e SHA
Critérios verificados e pendentes
Risco residual ou decisão de Felipe
Commit ou diff entregue ao integrador
Primeiro passo independente na retomada
```

## D · Histórico M02 já integrado na R19 — não reaplicar

A base deste diff é 80536855b6088b2c6e2373891f3998762db52b0d. Não executar o Markdown como script. Em um checkout limpo e compatível, extrair apenas o bloco diff a um arquivo temporário e usar `git apply --check` primeiro. Se o teste inverso `git apply --reverse --check` passar, a alteração pode já existir. Não usar a operação inversa para desfazer trabalho. Se houver divergência, adaptar manualmente por função. A aplicação não encerra a missão. Faltam os testes e as revisões descritos na M02.

```diff
diff --git a/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt b/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt
index e03910d..62681ad 100644
--- a/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt
+++ b/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt
@@ -25,11 +25,18 @@ fun NousFloatingActionGroup(modifier: Modifier = Modifier, content: @Composable
 @Composable
 fun NousSettingsRow(title: String, modifier: Modifier = Modifier, description: String? = null,
                     trailing: @Composable () -> Unit = {}) {
+    SettingsLine(title, description, modifier, LocalNousSpecimenState.current != "Disabled", trailing)
+}
+
+@Composable
+internal fun SettingsLine(title: String, description: String?, modifier: Modifier, enabled: Boolean,
+    trailing: @Composable () -> Unit) {
     Row(modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget),
         verticalAlignment = Alignment.CenterVertically,
         horizontalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
-        Column(Modifier.weight(1f)) {
-            Text(title, style = MaterialTheme.typography.titleMedium, color=if(LocalNousSpecimenState.current=="Disabled")NousColors.Secondary else NousColors.Ink)
+        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(NousSpacing.xs)) {
+            Text(title, style = MaterialTheme.typography.titleMedium,
+                color = if (enabled) NousColors.Ink else NousColors.Secondary)
             description?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary) }
         }
         trailing()
diff --git a/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt b/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt
index 9afc593..a37b97d 100644
--- a/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt
+++ b/designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt
@@ -64,22 +64,30 @@ fun NousSearchBar(query: String, onQueryChange: (String) -> Unit, label: String,
         trailingIcon = clear,singleLine = true, shape = NousShapes.control,colors=nousFieldColors())
 }
 @Composable
-internal fun NousSwitchTrack(checked:Boolean, enabled:Boolean) {
-    val p=NousColors.current
-    val reduced=LocalReduceMotion.current
-    val track by animateColorAsState(if(!enabled)p.muted else if(checked)p.olive else p.muted,
-        animationSpec=if(reduced)snap() else tween(180),label="NOUS switch pigment")
-    val position by animateDpAsState(if(checked)25.dp else 3.dp,
-        animationSpec=if(reduced)snap() else tween(180),label="NOUS switch thumb")
-    Box(Modifier.size(54.dp,32.dp).background(Brush.verticalGradient(listOf(
-        Color.Black.copy(alpha=.065f).compositeOver(track),track)),CircleShape)
-        .border(1.dp,if(enabled)p.secondary else p.border,CircleShape)) {
-        Surface(Modifier.align(Alignment.CenterStart).offset(x=position).size(26.dp),
-            shape=CircleShape,color=if(checked)p.canvas else p.surface,
-            contentColor=p.ink,shadowElevation=if(enabled)2.dp else 0.dp) {
-            Box(contentAlignment=Alignment.Center) {
-                if(checked) Icon(NousSymbols.Check,null,Modifier.size(16.dp))
-                else Box(Modifier.size(8.dp).border(1.dp,p.secondary,CircleShape))
+internal fun NousSwitchTrack(checked: Boolean, enabled: Boolean, durationMillis: Int = 180) {
+    val p = NousColors.current
+    val instant = LocalReduceMotion.current || durationMillis == 0
+    val track by animateColorAsState(
+        if (enabled && checked) p.olive else p.muted,
+        animationSpec = if (instant) snap() else tween(durationMillis), label = "NOUS switch pigment")
+    val width = 54.dp
+    val height = 32.dp
+    val thumb = 26.dp
+    val inset = (height - thumb) / 2
+    val position by animateDpAsState(
+        if (checked) width - thumb - inset else inset,
+        animationSpec = if (instant) snap() else tween(durationMillis), label = "NOUS switch thumb")
+    val top = Color.Black.copy(alpha = .065f).compositeOver(track)
+    Box(Modifier.size(width, height)
+        .background(Brush.verticalGradient(listOf(top, track)), CircleShape)
+        .border(1.dp, if (enabled) p.secondary else p.border, CircleShape)) {
+        Surface(Modifier.align(Alignment.CenterStart).offset(x = position).size(thumb),
+            shape = CircleShape, color = if (checked) p.canvas else p.surface,
+            contentColor = if (enabled) p.ink else p.secondary,
+            shadowElevation = if (enabled) 2.dp else 0.dp) {
+            Box(contentAlignment = Alignment.Center) {
+                if (checked) Icon(NousSymbols.Check, null, Modifier.size(16.dp))
+                else Box(Modifier.size(8.dp).border(1.dp, p.secondary, CircleShape))
             }
         }
     }
diff --git a/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt b/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt
index fe6f4da..818d3e8 100644
--- a/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt
+++ b/designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt
@@ -32,16 +32,18 @@ fun NousSettingsGroup(title: String, modifier: Modifier = Modifier, content: @Co
 @Composable
 fun NousSettingsSwitch(title: String, description: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit,
                        modifier: Modifier = Modifier, enabled: Boolean = true) {
-    Row(modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget)
-        .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
-        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
-        Column(Modifier.weight(1f)) {
-            Text(title, style = MaterialTheme.typography.titleMedium)
-            description?.let { Text(it, color = NousColors.Secondary, style = MaterialTheme.typography.bodySmall) }
-        }
-        NousSwitchTrack(checked, enabled)
+    SettingsToggle(title, description, checked, onCheckedChange, modifier, enabled)
+}
+
+@Composable
+internal fun SettingsToggle(title: String, description: String?, checked: Boolean,
+    onCheckedChange: (Boolean) -> Unit, modifier: Modifier, enabled: Boolean, durationMillis: Int = 180) {
+    val row = modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
+    SettingsLine(title, description, row, enabled) {
+        NousSwitchTrack(checked, enabled, durationMillis)
     }
 }
+
 @Composable
 fun NousEmptyState(icon: ImageVector, title: String, message: String, modifier: Modifier = Modifier,
                    actionLabel: String? = null, onAction: (() -> Unit)? = null) {
diff --git a/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt b/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt
index f6c4796..250a9e0 100644
--- a/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt
+++ b/designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt
@@ -1,63 +1,18 @@
 package com.felipeserver.nous.designsystem.spatial
 
-import androidx.compose.animation.animateColorAsState
-import androidx.compose.animation.core.animateDpAsState
-import androidx.compose.foundation.background
-import androidx.compose.foundation.border
-import androidx.compose.foundation.layout.*
-import androidx.compose.foundation.selection.toggleable
-import androidx.compose.material3.Icon
-import androidx.compose.material3.MaterialTheme
-import androidx.compose.material3.Surface
-import androidx.compose.material3.Text
 import androidx.compose.runtime.Composable
-import androidx.compose.runtime.getValue
-import androidx.compose.ui.Alignment
 import androidx.compose.ui.Modifier
-import androidx.compose.ui.graphics.Brush
-import androidx.compose.ui.graphics.Color
-import androidx.compose.ui.graphics.compositeOver
-import androidx.compose.ui.semantics.Role
-import androidx.compose.ui.unit.dp
-import com.felipeserver.nous.designsystem.foundation.NousColors
-import com.felipeserver.nous.designsystem.iconography.NousSymbols
-import com.felipeserver.nous.designsystem.motion.*
+import com.felipeserver.nous.designsystem.motion.NousHaptic
+import com.felipeserver.nous.designsystem.motion.rememberNousHaptics
+import com.felipeserver.nous.designsystem.patterns.SettingsToggle
 
-/** Single toggleable row with a physical track/thumb and a non-color state cue.
- * Caller owns checked state. Existing NousSettingsSwitch remains unchanged. */
+/** Same geometry and semantics as settings, with spatial timing and selection haptics. */
 @Composable
 fun SpatialTactileSwitch(label: String, subtitle: String?, checked: Boolean,
     onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
-    val p = NousColors.current
     val haptic = rememberNousHaptics()
-    val track by animateColorAsState(if (checked) p.olive else p.muted,
-        animationSpec = spatialMotionSpec(SpatialMotionPhase.Feedback), label = "Spatial switch track")
-    val position by animateDpAsState(if (checked) 24.dp else 3.dp,
-        animationSpec = spatialMotionSpec(SpatialMotionPhase.Feedback), label = "Spatial switch detent")
-    val thumb = if (checked && SpatialFinishPolicy.contrast(p.canvas, p.olive) >= 3f) p.canvas else p.surface
-    val glyph = if (SpatialFinishPolicy.contrast(p.ink, thumb) >= 3f) p.ink else p.canvas
-    Row(modifier.fillMaxWidth().heightIn(min = 48.dp)
-        .toggleable(value = checked, enabled = enabled, role = Role.Switch,
-            onValueChange = { haptic(NousHaptic.Selection); onCheckedChange(it) })
-        .padding(vertical = 6.dp),
-        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
-        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
-            Text(label, style = MaterialTheme.typography.bodyMedium,
-                color = if (enabled) p.ink else p.secondary)
-            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = p.secondary) }
-        }
-        Box(Modifier.size(54.dp, 32.dp)
-            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .10f).compositeOver(track), track)),
-                SpatialGeometry.capsule)
-            .border(1.dp, if (enabled) p.secondary else p.border, SpatialGeometry.capsule)) {
-            Surface(Modifier.align(Alignment.CenterStart).offset(x = position).size(26.dp),
-                shape = SpatialGeometry.capsule, color = thumb,
-                contentColor = glyph, shadowElevation = if (enabled) 2.dp else 0.dp) {
-                Box(contentAlignment = Alignment.Center) {
-                    if (checked) Icon(NousSymbols.Check, null, Modifier.size(16.dp))
-                    else Box(Modifier.size(9.dp).border(1.dp, glyph, SpatialGeometry.capsule))
-                }
-            }
-        }
-    }
+    SettingsToggle(label, subtitle, checked, {
+        haptic(NousHaptic.Selection)
+        onCheckedChange(it)
+    }, modifier, enabled, LocalSpatialRoleProfile.current.duration(SpatialMotionPhase.Feedback))
 }
```

## E · Prompt vigente para copiar no GPT Sol

```text
Modo noturno autônomo. Durante toda a sessão não me faça perguntas, não solicite confirmação e não aguarde outra mensagem entre rodadas. Decida sozinho dentro do escopo reversível autorizado. Ao terminar uma rodada, inicie a próxima imediatamente enquanto houver trabalho executável. Se precisar de decisão reservada, credencial, hardware ou acesso, preserve o estado aprovado, avance com candidato isolado quando permitido, registre a pendência uma vez e siga outro item. Nenhum silêncio equivale a aprovação. Não contorne permissões. Não encerre para apresentar apenas um plano ou relatório intermediário.

Assuma o NOUS Design System em experiment/organic-spatial. Leia AGENTS.md, docs/NOUS-M3.md, o último handoff e o TODO atual. No guia mestre leia 00–03 e 08 uma vez. O plano NOUS-M3 substitui o prompt antigo, a ordem de missões e os destinos conflitantes. Confira HEAD e trabalho concorrente. O candidato M02 aprovado já foi integrado em 5b496c4. Não reaplique o apêndice D.

Execute agora G00 se ainda pendente, verificando os resultados mais recentes, teclado do switch e cartão na API 35 e execução incompleta na 29. Preserve o visual aprovado. Priorize a navegação S1–S3 do Sample e W1–W3 da Reference com uma taxonomia compartilhada. Mostre cedo um percurso completo de busca, teste e retorno ao mesmo ponto. Preserve gravação, rotas legadas e Wasm.

Entregue todos os G01–G37 por ondas. Crie G03, G04, G08, G09, G10, G11, G14, G17, G21 e G25 onde ainda ausentes e complete os demais. Para cada um siga a ficha e a linha de movimento, material, shader, fallback e resposta tátil. Aplique Organic Spatial, tokens NOUS, acessibilidade e redução de efeitos. Consolide por função, preserve API/ABI e trate especializações como receitas. Exija prova antes de manter exceções.

Para cada alteração interativa, leia “Identidade de movimento NOUS” em docs/NOUS-M3.md e a linha G correspondente. Compare o comportamento atual e o candidato nas cenas neutras. Verifique gesto interrompido, movimento reduzido, luz, resposta tátil e retorno ao contexto. Registre a decisão com vídeo, medidas e evidência disponível. Preserve os valores aprovados até validar os candidatos.

Continue significa rever a última evidência, corrigir, validar e avançar autonomamente sem repetir trabalho. Se houver dependência externa, registre-a e siga a próxima frente independente. Implemente, teste, atualize documentação, TODO, handoff, maturidade comprovada e changelog. Um commit por rodada coerente. Mostre capturas reais em claro e escuro, vídeos para movimento, SHA, CI, pendências e próximo ID. Não crie branch, não altere main, consumidores ou releases e não declare aprovação sem evidência.
```
