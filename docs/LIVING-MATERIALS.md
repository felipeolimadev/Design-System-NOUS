# NOUS Living Materials — integração experimental

**R61.** Usar [Forma, luz e movimento](NOUS-ACABAMENTO.md) para as decisões vigentes, hipóteses de calibração e testes. Os estudos abaixo fornecem contexto de engenharia. Não transpor valores históricos para os controles sem comparação e não recriar o motor.

> **Escopo vigente (2026-12-11):** [Design System First](DESIGN-SYSTEM-FIRST.md). Desenvolver biblioteca e fixtures neutras antes do redesign de aplicativos. Referências a telas e refinamentos de Hub/Orbit/Folio/Lens abaixo são histórico de estudos e regressões; não executar trabalho específico de produto até P8-01 e nova autorização do proprietário.

Estado: proposta autorizada para integração ao roadmap Organic Spatial e estudo P0, não aprovação visual definitiva. Base: `8b27f1375884de481635ff3004c2221bdd89028d`. Branch: `experiment/organic-spatial`. Fonte de verdade: [TODO mestre](ORGANIC-SPATIAL-TODO.md), [gramática de família](P0-FAMILY-IDENTITY.md) e código existente. Este documento complementa os sete princípios, não cria uma quarta direção visual, nem reabre P0-03.

## Referência e decisão

Referência externa: [Liquid Glass UI](https://liquidglass.onemorethink.dev/docs), [Tabs](https://liquidglass.onemorethink.dev/docs/tabs/), [Slider](https://liquidglass.onemorethink.dev/docs/slider/), [Changelog](https://liquidglass.onemorethink.dev/changelog), consultados em 2026-12-10. O projeto web separa renderização óptica de semântica/gestos e explora indicador contínuo, elasticidade em controles, união de formas, expansão ancorada e suspensão de renderização em repouso. A documentação identifica licença MIT; antes de copiar qualquer código, verificar LICENSE e SHA de origem e preservar os avisos exigidos. Nenhum código, shader, asset ou constante externa é copiado neste commit; os estudos são implementações originais em Compose.

Living Materials é uma **gramática de comportamento transversal**, não novo tema nem segunda biblioteca: o material reage quando isso explica estado, manipulação ou continuidade. Paper e Porcelain podem ter comportamento físico sem transparência; vidro não é obrigatório. Preservar Paper/Porcelain/Frost/Optical/Graphite/Mineral e o legado Paper/Ink/Frost/Clear/Dense, sem substituir tokens. Não importar React, WebGL, UI SDK ou três.js para Android. Não depender de NOUS-Components.

## Encaixe na arquitetura existente

| Responsabilidade | Base atual | Direção |
|---|---|---|
| Identidade e papéis | SpatialArtPolicy, SpatialRolePolicy, LocalSpatialRoleProfile | Decidir intensidade por função e perfil; usar tempos/raios existentes durante P0. |
| Óptica | NousGlassHost, NousGlassSurface, SpatialOpticalPolicy, SpatialSurface | Reutilizar Haze e política de contraste/fallback; investigar AGSL apenas se necessário após P0. Não prometer refração real em uma ilustração. |
| Física e estados | spatialMotionSpec, NousMotion, NousHaptics | Evoluir para press/drag/settle, elasticidade e amortecimento por função em P3. Sem loop próprio em repouso. |
| Geometria e continuidade | SpatialMorphMenu, SpatialSplitBar, SpatialDock, SpatialDetentSheet | Bounds reais, estado único, retorno à origem quando âncora existe, cancelamento e back; se janela diferente, transição sólida contextual. |
| Componentes | SpatialPrecisionSlider, SpatialPrecisionDial, SpatialTactileSwitch, NousSegmentedControl, NousFloatingActionGroup, NousSearchField, NousCommandPalette | Evoluir variantes/APIs existentes; inventário e contrato antes de criar novos nomes. |
| Laboratório | P0StudyLab, SpatialLab, Studio, spatial-sample, revisão API29/API35 | Comparações isoladas, captura e vídeo, parâmetros candidatos; depois unificar playground de materiais e motion. |

Manter papéis, parâmetros e dependências internos; tipos de Haze e shader não escapam para a API pública. Evitar motores paralelos e dependências novas sem benchmark. Não mudar minSdk, defaults, coordenadas Maven, assinaturas, publicação ou código dos consumidores.

## Intensidade por tarefa (candidata, não token aprovado)

| Produto | Adoção | Limite |
|---|---|---|
| Hub editorial funcional | Indicador contínuo discreto onde a seleção é central, comando ancorado, busca contextual, agrupamento. | Manter dados, cards e navegação predominante sólidos; sem física ornamental. |
| Orbit spatial contextual / Link Sheet | Ações agrupadas, continuidade local, expansão ancorada, seleção clara de destino; Frost/Optical somente quando policy permite. | Não prometer morph entre Activity/Custom Tab; manter sheet de outra janela sólida; back e retorno ao contexto são requisitos funcionais. |
| Folio editorial imersivo | Ferramentas de leitura que se recolhem, ajustes tipográficos locais, seleção moderada. | Texto e página opacos; preservar posição de leitura. |
| Lens tátil instrumental | Resposta física de slider, dial e switch, detents e haptics; comportamento sem vidro também é válido. | Visor imprevisível: controles Porcelain/Graphite com contraste, sem custo gráfico competindo com câmera/IA. |

## Regras verificáveis

- Uma seleção = um estado controlado; indicador compartilhado não substitui rótulo, semântica, foco, clique, teclado ou TalkBack. Arraste é opcional; cancelar não confirma ações. Evitar criar gestos obrigatórios.
- Press/drag/settle devem distinguir toque, manipulação contínua e cancelamento; não atrasar callback ou navegação até animação terminar. Movimento reduzido usa estado final imediato. Haptics apenas em eventos/detents relevantes.
- Refração, difusão, dispersão, iluminação de borda, ampliação, elasticidade, damping, stiffness, velocity stretch, surface tension e morph progress são **candidatos a propriedades de estudo**, não parâmetros aprovados nem todos implementados. Centralizar após evidência em P0-07/P1/P3; não copiar constantes de outro motor.
- Material óptico somente com host válido e política de contraste; sem vidro sobre vidro, sem amostrar a própria superfície, menus/modais entre janelas sólidos. API29–32, transparência reduzida e ausência de suporte preservam a tarefa via fallback opaco. Reduced motion e reduced transparency são independentes.
- Full/Balanced/Opaque permanecem os níveis existentes. Um nível Efficient separado é hipótese a medir em P1-12/P7; não introduzir enum ou default agora. Limitar superfícies concorrentes; nenhuma animação infinita, nenhum render loop próprio por decoração. Não afirmar zero trabalho de GPU apenas pela ausência de loop.
- Touch targets >=48dp, texto ampliado, RTL, foco, estado não só por cor, contraste e acessibilidade. Comparar frames reais; medir frame pacing, jank, CPU/GPU e consumo em hardware (especialmente Lens). Sem nota de desempenho baseada só em emulador.
- Não aplicar animação de badge, vidro de conteúdo, sweep de navegação indiscriminado ou reprodução literal da estética iOS.

## Fatias no backlog existente (sem duplicar IDs)

| Proposta | IDs existentes | Critério adicional |
|---|---|---|
| Living Materials / Optics & Physics | P0-04/05/07, P1-01/04/05/08/11/12/14/15, P3-01/02/07 | Política por papel, invariantes, contraste e fallback; motor incremental. |
| Optical Selection Lens | P2-05/26, P3-03/07/08 | Um indicador, seleção estável, toque/teclado/RTL/fonte; óptica só se permitida. |
| Spatial Morphing | P2-11/12/15/16, P3-03/04/08/09/11, P4-05 | Bounds e retorno, interruptibilidade e dismiss/back sem perda de contexto. |
| Tactile Controls | P2-18/21/23/24, P3-07/10 | Ajustes precisos, detents, alternativa acessível, sem comprometer visor. |
| Unified Glass Groups | P2-02/04/05, P1-10/14/15 | Agrupamento sem fontes ópticas redundantes; overflow/foco. |
| Layered Search | P2-08/09/10/25/27, P3-06 | Busca expansível no contexto, teclado, resultados estáveis; sem lógica de busca na biblioteca. |
| Living Materials Lab | P1-16, P3-12, P6-03/04/07/08/09 | Comparações controladas, parâmetros, evidência por SHA, sem uso de dados reais. |
| Motion & Performance Validation | P7-01/02/03/04/05/06/07/08/09/10/11/12/13 | Testar semântica, fallback, estado, performance e regressão de API. |

Slide to confirm, date reel e sweep ficam como referências de baixa prioridade, não novas tarefas obrigatórias; avaliar demanda e alternativas em P2-19/20/37 ou P3 após gates.

## Entrega P0 deste commit

No laboratório de fatores do sample, acrescentar estudo de seleção com três variantes: A indicador imediato, B deslocamento único contínuo, C deslocamento com pequena deformação durante press. Mesmos dados, geometria, cores e semântica; apenas o comportamento muda. Usar o tempo do perfil P0, estado salvo, seleção textual, clique e alvo mínimo; snap sob redução de movimento, alternativa vertical com fonte ampliada/largura estreita. Estudo **opaco**, sem refração, sem shader novo e sem alterar os componentes estáveis. Capturar cada variante em claro/escuro, exercitar mudança de seleção e manter a evidência identificada como candidata. A implementação não é a futura lente óptica.

P0-04 continua DOING; P0-05 continua REVIEW. P0-06 é o próximo refinamento depois das evidências e parecer. Não iniciar P1–P8 antes do gate P0 conforme AGENTS. As propostas aprovadas estão integradas ao TODO, mas não são entregas concluídas. Esta integração não autoriza merge, release estável, Maven ou migração de consumidores. A amostra experimental continua sob os gates de entrega já definidos.

## Evidência e pendências

- Android validation #139 no SHA 8b27f1375884 passou: https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48693009501.
- Emulator review #22 no SHA 0f194a077ff5: API29 passou, API35 falhou na execução/captura: https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48691950794. Investigar logs/artefatos antes de marcar P0-04 concluída. Não confundir compile verde com vídeo aprovado.
- A nova fixture, instrumentação e análise de evidência precisam ser executadas neste novo SHA. Nenhuma aprovação visual, medição de GPU ou compatibilidade final foi inferida. Hardware real, RTL, fonte 200%, redução de movimento/transparência e parecer continuam gates.

### Continuação da validação P0

- Android #140 passou no SHA df11fedacda27cf31f714ca50d58a0b8fd01dee1. Na revisão #22, API35 executou 6 testes instrumentados no segundo tema, mas não encontrou o título da galeria no início do vídeo. A causa exata da janela não estava registrada; não assumir defeito do motor óptico. API29 passou. Prévia real API29 da #22 mostra paleta coerente, mas as demos originais ainda compartilham uma shell e cápsulas genéricas; não equivale a revisão das composições por tarefa.
- Corrigido gate de capturas: 52 por tema (49 anteriores + 3 variantes). Preservar falhas e adicionar diagnóstico de janela/atividade/XML no vídeo; incluir jornada Hub e prancha das composições por tarefa. A seleção mantém estado ao mudar variante; usar easing compartilhado e press de qualquer opção. Tudo permanece sample-only, opaco e candidato.
- A revisão #23 estava em andamento sem artefatos ao consultar. Não encerrar P0-04/P0-05 nem inferir sucesso da nova execução; inspecionar evidências da revisão corrigida. P0-06 continua pendente.

### Revisão #24 e continuação

API29/35 passaram (208 capturas, 24 testes, 10 clipes), ver [run #24](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48697197586). Adicionadas jornadas de vídeo isoladas A/B/C após as jornadas de produto, com toque prolongado real, e teste de press cancelado. Não equivalem a teste de GPU; novo SHA ainda não validado. A aprovação visual e os gates de acessibilidade continuam pendentes.


### Revisão #25 — diagnóstico e correção candidata

SHA `35aab463e00b0f59d8bf7cc10feb57cf0d963e20`: [Android #143](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48700399009) passou. [Emulator #25](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48700398922): API29 passou com oito clipes; API35 executou os 12 testes e cinco clipes de produto, mas falhou ao localizar `Abrir laboratório P0` na árvore de acessibilidade. Ambos geraram 104 capturas. A causa de navegação exata não foi comprovada pelo XML; a busca anterior era unidirecional. O script agora confirma o retorno à galeria e busca em ambas as direções com tentativas limitadas. Não altera a UI nem suprime falhas. Validar em novo SHA. Pranchas de ambos os temas e APIs inspecionadas; vídeos A/B/C registrados no API29, frames ainda não inspecionados nesta rodada.

### Revisão #26 — causas verificadas e isolamento

Base `3f3caba1373a0b12717c0bfd377c980482df7a21`. [Android #144](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48723725498) passou. [Revisão #26](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48723725428): API29 completou 6 testes claros e falhou com `failed to clear the 'main' log` antes do tema escuro; a falha das pranchas é consequência das capturas ausentes. API35 completou 12 testes, 104 capturas e cinco clipes; `uiautomator dump` excedeu 20s ao localizar o laboratório. O artefato [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48723725428/artifacts/16492845502) mostra MainActivity como topResumedActivity, XML vazio e ausência de texto de crash no diagnóstico final. Não há evidência suficiente para atribuir o timeout a Haze ou a ANR.

Correção candidata: eliminar limpeza destrutiva de logcat, usar cursor de hora do dispositivo por tema e leituras com três tentativas; falha no diagnóstico continua bloqueando a revisão, sem impedir captura do outro tema. O gravador A/B/C inicia cada variante em processo novo numa Activity exclusiva de debug, reutilizando P0StudyLab com o mesmo perfil Editorial e seleção inicial. A navegação da galeria continua testada pela instrumentação. Verificar o título, a variante e o estado após cada toque real, sem coordenadas fixas nem relógio Compose de teste. Os cinco clipes anteriores continuam obrigatórios. Testes Python de regressão executados na preparação da CI. Nenhum motor óptico, componente estável, assinatura ou consumidor alterado.

Inspeção dos três MP4 da [#25 API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48700398922/artifacts/16480503718): frames amostrados mostram Todos → Salvos → Lidos → Todos nas três variantes, e os rótulos A/B/C corretos. Metadados: duração ~20,7–21,6s, frequência média ~8,5–9,8 fps. A amostragem confirma estados, não permite certificar deformação, cancelamento ou fluidez. P0-04 permanece aberta; nova CI e vídeos isolados pendentes.

### Experimento de qualidade temporal — 2026-12-11

[Android #145](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48753112998) passou no SHA `2b2ce94e7d28431cfedf48a41bc06e8033b6fd83`; [emulator #27](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48753112977) ainda em execução na preparação da rodada. Não substituir ou cancelar essa evidência. FFprobe aplicado aos três MP4 originais de [#25 API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48700398922/artifacts/16480503718), medindo PTS de todos os frames decodificados:

| Variante | Frames | FPS por PTS | P95 entre frames (ms) | Maior intervalo (ms) |
|---|---:|---:|---:|---:|
| A | 176 | 8,47 | 266,8 | 461,9 |
| B | 199 | 9,23 | 277,3 | 436,1 |
| C | 202 | 9,78 | 217,2 | 415,0 |

`tools/p0_motion_quality.py` oferece análise offline e experimento opt-in em emulador descartável com o mesmo laboratório debug e inputs reais. Ambos os perfis usam a mesma busca de alvos: reutilizar a hierarquia atual para verificar seleção e localizar próximo alvo, sem coordenadas fixas. Baseline: 720x1600 a 4 Mbps; candidato lighter: 540x1200 a 2,5 Mbps, 43,75% menos pixels a codificar, mesma proporção. Nenhuma interpolação, alteração de velocidade ou FPS forçado; screenrecord não garante taxa fixa. Comparar em cada API e variante, repetir ambos os perfis no mesmo dispositivo/configuração, verificar legibilidade e integridade dos inputs e preferir menor P95/maior FPS medido. Vídeo não substitui benchmark GPU ou capturas de alta resolução.

Exemplo após instalar o APK debug em um emulador dedicado:

```sh
python tools/p0_motion_quality.py capture --profile baseline --variant 1 captures/quality/a-baseline.mp4
python tools/p0_motion_quality.py capture --profile lighter --variant 1 captures/quality/a-lighter.mp4
python tools/p0_motion_quality.py analyze captures/quality/a-baseline.mp4 captures/quality/a-lighter.mp4
```

Análise offline executada com MP4 reais; caminho de captura ADB novo ainda não executado por falta de emulador local. Não promover o perfil ao gravador obrigatório antes de concluir #27 e executar comparação. P0-04 segue aberta.

### Revisão #27 aprovada — qualidade temporal

[Emulator #27](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48753112977), SHA `2b2ce94e7d28431cfedf48a41bc06e8033b6fd83`, passou nos dois APIs, 104 capturas e 8 clipes em cada. Frames dos seis clipes A/B/C inspecionados localmente: Todos, Salvos, Lidos, Todos visíveis. Artefatos [API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48753112977/artifacts/16504728606) e [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48753112977/artifacts/16507530409).

| API | Variante | Frames | FPS por PTS | P95 (ms) | Máximo (ms) |
|---|---|---:|---:|---:|---:|
| 29 | A | 34 | 2,82 | 1044,5 | 1330,1 |
| 29 | B | 39 | 3,16 | 1086,6 | 1327,2 |
| 29 | C | 36 | 2,97 | 1031,0 | 1331,0 |
| 35 | A | 90 | 5,57 | 1034,0 | 1335,1 |
| 35 | B | 94 | 5,84 | 1024,9 | 1357,9 |
| 35 | C | 84 | 5,22 | 1043,1 | 1355,3 |

FFprobe sobre MP4 originais; média de clipe inclui períodos estáticos e não representa taxa de renderização. O isolamento resolveu navegação, não a amostragem temporal. Após as oito jornadas obrigatórias, a próxima revisão executará comparação opcional da variante C, mesma sequência de inputs em processos novos, 720x1600/4 Mbps versus 540x1200/2,5 Mbps. `captures/quality/comparison.json` registra resultados ou erros dos dois perfis, sem declarar vencedor automático. A falha experimental não oculta falhas obrigatórias, nem certifica movimento. Não promover perfil antes de verificar legibilidade e ganho real. Objetivo: reduzir lacunas durante interação e aproximar-se de 30 FPS reais quando houver movimento. Novo teste de emulador pendente.

### Revisão #28 e terceiro perfil de gravação — host

[Android #147](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48758249813) e [emulator #28](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48758249820) passaram no SHA `4d18ce74f327ff9fb20fd537fe782d0da65137c9`. Nos logs da comparação C:

| API | ADB baseline FPS | ADB lighter FPS | P95 baseline/lighter (ms) |
|---|---:|---:|---:|
| 29 | 4,42 | 5,76 | 1003,7 / 1013,3 |
| 35 | 6,77 | 7,08 | 1006,9 / 946,1 |

Menor resolução não resolve os intervalos longos. Novo terceiro perfil `host` usa `adb emu screenrecord start --time-limit 90 <path.webm>` e `adb emu screenrecord stop`, gravando em arquivo local do runner. Documentação: https://developer.android.com/studio/run/emulator-record-screen e https://developer.android.com/studio/run/emulator-console. Sem assumir suporte de flags de tamanho/FPS no console. Preservar resolução/codec medidos, timestamps, duração e três inputs verificados; erros KO e arquivo ausente/incompleto não contam como sucesso. Mesmo laboratório e mesma sequência que os outros perfis; controle MP4 obrigatório intacto. Não há conversão/interpolação. Comparação inclui os três perfis na próxima revisão, mantendo erros opcionais separados. Testes unitários novos simulam o console; execução real do host ainda pendente e depende do suporte headless da versão instalada. FPS codificado não comprova frames distintos, nem desempenho de renderização. A captura determinística Compose e Perfetto permanecem frentes separadas; não implementadas neste commit. Não fechar P0-04.

### Análise de conteúdo decodificado — revisão #28

[Android #148](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48763472951) passou no SHA `fbccbf954c0b3863d1f14edd357fe554b9346450`. [Revisão #29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48763472454) em execução no momento desta rodada; preservar sem cancelamento. Os MP4 originais da comparação C da #28 foram extraídos dos artefatos [API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48758249820/artifacts/16510046731) e [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48758249820/artifacts/16511241795). Inspecionados frames amostrados dos quatro vídeos; estados e mudanças intermediárias visíveis, não prova de fluidez ou deformação.

Nova ferramenta independente `tools/p0_decoded_motion.py` (Python 3.11+, FFmpeg/FFprobe): pareia PTS de frames decodificados com RGB24 reamostrado para 180×400, preservando proporção. Sem inserir frames. Conta repetições consecutivas exatas nessa resolução e mudanças acima de limiar configurável (diferença de pelo menos 8 níveis em qualquer canal de pelo menos 0,1% dos pixels); mantém timestamp de cada mudança e SHA256 do original. Não mede FPS da GPU, nem separa atividade/repouso ou ruído de codec. Resultados medidos localmente:

| API | Perfil | Frames | FPS decodificado | Repetições exatas | Mudanças | Mudanças/s |
|---|---|---:|---:|---:|---:|---:|
| 29 | baseline | 34 | 4,424 | 3 | 16 | 2,145 |
| 29 | lighter | 43 | 5,755 | 2 | 17 | 2,330 |
| 35 | baseline | 70 | 6,768 | 18 | 12 | 1,177 |
| 35 | lighter | 72 | 7,084 | 0 | 14 | 1,397 |

Cinco testes locais de Python aprovados (repetições, limiares, taxa, timestamps e contagem divergente). Exemplo: `python tools/p0_decoded_motion.py captures/quality/baseline.mp4 captures/quality/lighter.mp4 captures/quality/host.webm --output decoded.json` quando os três arquivos existirem. Nova ferramenta fora dos paths da revisão emulador para não cancelar #29; CI Android já descobre test_*.py. Ainda não se sabe se a captura host funciona nem se melhora as mudanças visíveis. Captura determinística Compose (clock controlado, screenshots com estados intermediários e tempos lógicos, não benchmark), e Perfetto continuam pendentes. Na inspeção do gravador experimental neste HEAD, o comando de PID aparece como `echo $` em vez de `echo $$`; verificar nos logs #29 e corrigir se confirmado assim que a revisão terminar, sem mascarar erro dos controles ADB. Não alterar o gravador em uso nesta rodada.

### P0-04 — correção do PID do screenrecord guest

A revisão #29 (SHA fbccbf954c0b3863d1f14edd357fe554b9346450; APIs 29 e 35) foi concluída. O fluxo de captura baseline/lighter no código tinha `echo $`, que não imprime PID; a shell precisava de `echo $$` antes de `exec screenrecord`, para que SIGINT encerrasse o processo correto. Extraído em `guest_record_command` e coberto por teste de regressão. O perfil host falhou separadamente ao finalizar WebM (`Recorder did not stop cleanly`) em ambos os APIs; permanece experimental/WAITING_FOR_EXTERNAL_RESULT até identificar suporte do console headless. A falha do host é opcional e não invalida a revisão obrigatória. Próximo passo: executar comparação P0 em API29/35 após corrigir PID e inspecionar JSON/MP4 originais; não inferir FPS de GPU.

O primeiro teste local da correção de PID encontrou um falso positivo no próprio matcher: a substring `echo $;` também ocorre dentro de `echo $$;`. A verificação foi ajustada para comparar o prefixo exato, sem alterar a implementação corrigida. Reexecutar a suíte antes da revisão completa.

P0-04 PID correction follow-up: the initial attempted replacement still produced a single dollar in the generated Python source. The command builder now constructs the shell expansion with chr(36) * 2 and the regression test compares the exact first command token. This avoids accidental loss of one dollar in generated patch text; rerun the test suite and full capture.

### Correção retrospectiva da revisão #29 — resultado do host

A inspeção dos JSONs originais nos artefatos [API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48763472454/artifacts/16511897308) e [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48763472454/artifacts/16513825611) corrige a interpretação anterior: o perfil `host` **passou** nas duas APIs; quem falhou foram `baseline` e `lighter`, ambos com `Recorder did not stop cleanly`, consequência do comando de PID `echo $` que não emitia o PID. Resultados host (WebM VP9, 1080×2400): API29 218 frames, 23,05 fps de gravação, mediana 41 ms, P95 62 ms, máximo 79 ms, zero lacunas acima de 100 ms, duração 9,456 s; API35 269 frames, 23,40 fps, mediana 41 ms, P95 51 ms, máximo 100 ms, zero lacunas acima de 100 ms, duração 11,528 s. Os três inputs foram verificados. Esses valores são cadência do encoder/arquivo, não FPS da GPU, nem garantia de que cada frame representa conteúdo visual distinto. O backend host não está bloqueado; o PID dos perfis guest foi corrigido em `p0_motion_quality.py`, e a revisão completa seguinte reavalia os três perfis. P0-04 continua aberto até captura decodificada, testes de motion e validação real de fluidez.

### Frames realmente diferentes — perfil host da revisão #29

Aplicado `tools/p0_decoded_motion.py` aos WebM host originais, com FFmpeg/FFprobe, RGB24 reamostrado para 180×400, delta por canal ≥8 e fração alterada ≥0,1%:

| API | Frames decodificados | Repetições adjacentes exatas | Mudanças materiais | Mudanças/s | Fração de transições com mudança |
|---|---:|---:|---:|---:|---:|
| 29 | 218 | 0 | 21 | 2,231 | 9,68% |
| 35 | 269 | 0 | 13 | 1,135 | 4,85% |

Isso confirma mudanças de pixels durante os três inputs; não comprova fluidez contínua. O restante do vídeo é majoritariamente repouso e o encoder pode produzir ruído/movimento aparente. Não interpretar `decodedFps` como FPS de GPU, nem `materialChanges/s` como frequência de animação. O script registra SHA256 e timestamps individuais. Os perfis guest baseline/lighter falharam na #29 por PID inválido; correção aplicada em `p0_motion_quality.py`, comparação nova em execução.

### Automação da análise de frames decodificados

A revisão completa agora chama p0_decoded_motion.py sobre cada MP4/WebM que realmente exista em captures/quality após a comparação, e arquiva decoded-motion.json junto dos vídeos. A etapa é opcional e não mascara falha do gravador: erros de ffmpeg/ffprobe geram warning, mantendo os vídeos originais. O preflight executa py_compile e test_p0_decoded_motion.py; os testes de dispatcher verificam que o decoder roda depois do comparador e que falhas opcionais não interrompem a revisão. Isso mede conteúdo decodificado e repetições, não FPS da GPU.

A primeira suíte local do dispatcher com decoded-motion encontrou erro no próprio fixture: o script de teste gravava sequências literais \\n em vez de quebras de linha, fazendo os stubs Python falharem antes de testar o fluxo. O fixture foi reescrito com strings newline corretas; reexecutar os 11 casos antes da próxima revisão.

## P0-04 — comparação por relógio lógico Compose

[48872427368 / API29 16569731283](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368/artifacts/16569731283), SHA 87ad501: inspecionados arquivos e metadados de oito clipes screenrecord (cinco jornadas congeladas e três Living Selection). Os clipes de seleção registram Salvos (hold 300ms), Lidos e Todos, 720×1600, duração 11,26–12,38s, erro null. Dois MP4 de qualidade adicionais. Não houve decodificação de vídeo nesta rodada (VM sem ffmpeg); cadência do arquivo não prova fluidez. API35 full e states 48875134858 permaneciam em instrumentação na consulta. Implementado teste LivingSelectionClockTest sobre Activity debug e espécime real, sem mudar UI: clique semântico Todos→Salvos, relógio Compose congelado, amostras antes e após avanços de 32/80/400ms, seleção semântica e alvo 48dp verificados no teste, tempos lógicos efetivos registrados. 12 PNGs + 12 timestamps por API, separados; auditor valida presença, dimensões, monotonicidade e mudança de seleção, registra igualdade intermediária/final sem inferir aceite. 4/4 testes Python sintéticos e bash -n passaram na VM temporária após corrigir geração do patch shell. Kotlin e capturas não executados. Não cobre deformação durante toque, reduced motion, tema escuro ou fluidez física. Nenhum componente visual/maturidade alterado; não cancelar runs existentes.

## P0-08 / P0-04 — evidência API29 de óptica e relógio lógico

[48877768501 / API29 16572256079](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877768501/artifacts/16572256079), SHA b3ffdac6220bf5bd0c3afdb3cdab450bcfac0d2d: job success; capture-quality vazio, 40/40 fatores neutros sem issues. Revisão API35 ainda em execução na consulta; não importar como matriz full aprovada até conclusão global. Optical-role-review.json registra 12/12 pares A/D diferentes em ambos temas e 100/130/200%; pranchas displayLarge claro e headlineLarge escuro inspecionadas. DisplayLarge A/D: 468/436px de largura (100/130%, redução 6,84%) e 512/475px (200%, redução 7,23%), alturas iguais por escala (173/173/194px). HeadlineLarge conserva dimensões de cada par (868×227/228/279px) mas difere em pixels. Isso demonstra alteração renderizada, não comprova escolha óptica ideal ou valor de eixo efetivo. Não confundir igualdade de dimensões entre 100/130% com erro de escala: requer revisão específica da configuração e escala não linear. Clock-motion-review.json: 3/3 variantes sem issues; timestamps reais 0/48/128/528ms. A igual ao estado final aos 48 e 128ms; B/C diferem do final nesses dois pontos. Prancha de capturas temporais inspecionada. Não mede FPS, deformação física ou preferência entre B/C. Nenhuma promoção de defaults, aprovação visual, crédito de maturidade ou nova captura neste commit. P0-04/P0-08 continuam REVIEW. Nova revisão full necessária para conteúdo, iconografia e matriz geométrica posteriores a b3ffdac.
