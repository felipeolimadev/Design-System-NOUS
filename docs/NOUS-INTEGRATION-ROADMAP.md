# Roadmap incremental · R131

14/12/2026 · R131 · base [45a9297](https://github.com/felipeolimadev/Design-System-NOUS/commit/45a9297c9b5aef7a38f32addb59df7093f030967) · proposta documental, sem implementação

[Auditoria](NOUS-EXTERNAL-REUSE-AUDIT.md) · [Arquitetura](NOUS-RENDERING-ARCHITECTURE.md) · [Procedência](NOUS-THIRD-PARTY-INTEGRATION.md) · [Fila](NOUS-INTEGRATION-ROADMAP.md) · [Execução](NOUS-ASTRA-TO-SOL-HANDOFF.md) · [Provas](NOUS-INTEGRATION-VALIDATION.md)

V permanece como registro de evidências e pré-condições. A fila I ordena a integração tecnológica e substitui comandos antigos de reinício. Primeira passagem I00, depois I01. Cada linha admite rodadas pequenas com entrega verificável. I10 é aplicado a cada entrega e ao fechamento. Estado inicial de planejamento, sem alegar implementação.

| ID | Prioridade | Estado | Entrega | Pré-condição |
|---|---|---|---|---|
| I00 | P0 | IN_PROGRESS (matriz técnica verde; revisão de apresentação e P1d restante) | Fixar as provas e reproduzir a página física | nenhuma |
| I01 | P0 | IN_PROGRESS (Classic/Spatial/Reference B ligados; prova real Skiko pendente) | Resolver capacidade uma vez | I00 inventário |
| I02 | P0 | IN_PROGRESS (isolamento do construtor; draw/trace pendentes) | Isolar recursos e comprovar custo | I01 tipos ou contrato congelado |
| I03 | P0 | IN_PROGRESS (vetores puros; ativação aguarda I01 e prova de contraste) | Adaptar contraste sem capturar a janela | I01 |
| I04 | P0 | IN_PROGRESS (contato comum G02; provas pendentes) | Unificar contato e recuperação | I00, independente da óptica |
| I05 | P1 | IN_PROGRESS (intenção e reconciliação; provas pendentes) | Confirmar intenção háptica | I00, independente de I04 |
| I06 | P0 | IN_PROGRESS (capturas integrais; mudança visual bloqueada) | Preservar G27 e provar a sombra | I00 para provas. Alterar R129 somente após retorno físico e liberação do proprietário |
| I07 | P0 | PENDING | Consolidar G02, G30 e G32 | I04, I05 para pulso. I02 somente se mudar acabamento procedural |
| I08 | P1 | PENDING | Navegar por um único modelo de destinos | I04, I01 e I03 apenas para ativar Frost |
| I09 | P1 | PENDING | Fechar lacunas G01–G37 por ficha | I01–I08 aplicáveis e gate V08. Não esperar gate para testes independentes |
| I10 | P0 | PENDING | Fechar evidências e transferência | cada entrega anterior para revisão incremental, todas para encerramento |

## Ordem e exceções

1. Fixar a evidência I00. Não repetir V00, a jornada R70 ou testes válidos só porque o plano mudou. Se não houver hardware conservar prova técnica e seguir.
2. I01 é fundação, depois I02 e I03 independentes entre si. I04 e I05 independem de GPU e podem ocupar esperas externas. Um commit por fatia. Manter R129 íntegra. I06 começa pelos testes faltantes, a intervenção visual aguarda o retorno do proprietário.
3. I07 em três fatias G02, G30 e G32. I08 primeiro opaco, depois óptica sob contrato. Drawer G14 é distinto do rail G15. Não ampliar interface principal com rotas artificiais.
4. I09 só depois do gate V08. Ordem de lacunas G02/06/05/01/07/03/04/08 → G26/25/20/22/28/32/30/23/19 → G37/13/14/15/18/33/35 → G34/29/27/16/17/24/09/10 → G11/12/21/31/36. Cada código aponta a uma linha da auditoria e uma ficha em NOUS-M3. Saltar o já validado. I10 em cada rodada e ao final.
5. Autonomia para nomes internos, testes e alternativas locais reversíveis descritas. Exigir nova decisão para motor, nova dependência, licença, cópia, quebra de API, exceção ao catálogo, alteração de identidade aprovada ou relaxamento de gate. Aceite de defaults, mestres, goldens, retorno físico de G27, migração e publicação estável pertencem ao proprietário. Registrar BLOCKED apenas no trecho afetado e seguir sem perguntas.

Em cada registro indicar tarefa/subtarefa, SHA, evidência, alteração observável, conclusão, bloqueio e próximo ID. Uma suíte verde sem revisão visual mantém a decisão estética aberta.


### R132 · I00 inventário e execução
R130 APK [run 49320409173](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49320409173), build e publicação verdes, artifact 16774730052, SHA256 c6b05f5fdb16edc30fe8e00302a736703d905e1ea39b37601c06eecc227add15, base 45a9297. [Web 49320376953](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49320376953) verde. Não reconstruir o binário R130. Escopo manual physical gera APK normal local não distribuído, inspeciona launcher e ausência de bridge no AAR release, prova cinco peças A/B e dois temas, desabilitação/reset/retorno à Biblioteca; 20 PNGs por API e SHA por captura. Gravação enviada pelo proprietário mostra página acessível, mas não substitui aceites/medição física; sem nova avaliação G27. I01 desbloqueada pelo inventário; manter pendentes P1d matriz, revisão de capturas, teclado/rotação/escala conforme lacunas e prova física.


### R133 · I01a contrato puro
Após inventário I00 R132 7365abae, matriz física [49335104169](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49335104169) em andamento. Congelamento A: clássico resolve perfil/qualidade, allowsOptics exige estimatedBackdrop e 4,5; Dense/Solid, API<33, preview, sem aceleração/host → sólido. Spatial somente Navigation/Contextual + host + contraste + safeScrim; Full procedural em hardware/API33 e área até 1.500.000, Balanced/Opaque sólido. Reference aplica mínimo Frost 0,80 e usa perfil distinto; mantém diagnóstico de plano, não desenho observado. Web usa LocalWebOpticalExperiment e LocalWebProceduralEnabled separadamente, não simula API33. Novo núcleo interno NousRenderPlan.kt implementa tabela Solid/Procedural/Glass com Long, envelope válido, capacidade, preferência e razões estáveis; reutiliza calibração SpatialOpticalPolicy sem reduzir scrim. previous não habilita efeito nem implementa histerese (I03). A preservada, ligação B/adaptadores e prova real pendentes em I01b; fonte Web idêntica com assert. Nenhum recurso, shader ou API nova. I02 contrato congelado, instrumentação independente possível após revisar testes; I03 requer I01. I04/I05 independentes de prova física.


### R134 · I01b ligação Reference e prova
I00 [49335104169](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49335104169) verde APIs29/31/35; artifacts 16778933955/16779378863/16781677377. APK QA normal, launcher/ausência bridge AAR e 2 testes por API, 20 PNGs/API. Revisão real API29/35 claro/escuro confirma página e variantes; alguns frames claros de dial/switch mostram o estado anterior apesar da asserção semântica, manter prova de apresentação pendente e registrar, não apagar capturas; R129 sombra pesada confirmada, nenhuma intervenção. I01b opt-in desligado no componente real SpatialReferenceOpticalSurface, dimensão medida, capacidade Android API33/aceleração/memória/identidade de View e envelope conhecido, um plano memorized para mesmos inputs, calibração transportada no próprio plano. HazeSurface consome decisão sem novo gate de qualidade; mantém guarda da fonte. A intacta. Web copia matemática e Reference; adaptador B conservador sem alegar suporte Skiko (toggle não é prova de capacidade), A Web intacta, B Web real pendente. Teste A/B hosted/unknown/nohost/reduced claro/escuro com modo/plano separados de execução desconhecida; Android matriz e Web pendentes. I01 ainda aberta para SpatialSurfaceImpl/Classic e capacidade real Wasm; I02/I04 podem avançar independentes.


## R135 · I01c/I04a/I05a: SpatialSurfaceImpl candidato consome plano e acabamento resolvido (A preservada); Web B conserva fallback sem prova de Skiko. Classic e I01 P1a completos ainda pendentes. ContactFrame observa InteractionSource existente, normaliza origem, centro para teclado, sem detector concorrente, sem inferir velocidade; mesma animação 90 ms/900, candidato físico G02 sem deslocar texto, sombra 1−0,55p, opt-in somente bridge debug. I05 intenção efêmera monotônica, 250 ms, ticks de passo 60 ms, sem throttle em toggle; liga dial e SpatialTactileSwitch sob flag, preserva M02 e gancho. Testes de origem/expiração/veto e confirmação; não equivale a atuador físico. I04/G02 e I05/G30 parcialmente implementados, integração das demais peças e prova RGB pendentes; I07 depende desses gates. I02/I03/I06/I08/I09 permanecem abertos. R133 Web 49335619281 e R134 Web 49337260062 success, matriz Android R134 49337348196 ainda em andamento na leitura. Sem alteração de menu R129, Haze, programa, maturidade ou padrões. Compilar apenas ao final do lote.


## R136 · I01d/I02a/I03a/I06a: Classic candidato resolve plano, conserva presets próprios, estimatedBackdrop, proteção conservadora e caminho A. Skiko B permanece conservador. I02 preserva shader canônico e acrescenta teste de objetos independentes e tempo de construção em ns (não mede compilação de driver/draw/jank, nenhum resultado alegado); medições P4, isolamento rasterizado e contagem de recursos por nó pendentes. I03 núcleo puro de diagnóstico 12×12, Y linear, busy, alfa sobre base, envelope do fornecedor obrigatório, geração/tempo, segurança e histerese; sem readback e sem ativação visual antes de I01. Não reduzir safeScrim, nenhuma prova pixel composta inferida. I06 conserva R129 integralmente e retém todos os PNGs fixos 80/112/144, com limiar original intacto; IME/RTL e foco pendentes, alteração de sombra bloqueada. Haptics e contato ainda exigem validação real I04/I05; I07–I09 não promovidos nem fechados por implementação parcial. Compilação do lote apenas após atualização final da branch. Sem alteração em dependências, assinatura ou maturidade.


## R137 · revisão de integração antes de compilar: Classic B lê estilo e decisão do plano único; histerese I03 exige duas leituras válidas distintas espaçadas 200ms na mesma geração, sem reutilizar voto anterior; dial invalida gesto ao trocar gate. I04 prova real extra de botão compartilhado em claro/escuro, dimensões e posição de rótulo constantes, cancelamento e restauração exata, 12 PNGs adicionais por API. I02 execução do teste de construtor no escopo físico manual, log de ns sem alegar GPU. R134 Android APIs 29/31 concluídas verdes, API35 ainda em andamento na leitura; Web R134 verde. I07/I08 aguardam prova de contato e intenção; I09 gate V08 e aceitações pendentes. I10 atualiza registro por rodada, não altera maturidade. Encerra lote executável desta sessão e inicia build/validações no SHA final. R129, M02, R124, R130, Haze e shaders preservados.
