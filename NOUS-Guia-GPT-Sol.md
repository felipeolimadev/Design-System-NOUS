# NOUS · Guia de execução do Sol
Edição R131 · 14/12/2026 · experiment/organic-spatial

## 00 · Contrato

**Extensions of the mind.** A leitura não perde o lugar, a escolha não perde o contexto e o instrumento não perde a medida. Faça o usuário reconhecer o NOUS no contato entre uma peça e sua base. A qualidade deve sobreviver a uma captura sem marca, ao tema escuro e ao aparelho sem efeitos ópticos.

Na integração iniciar pelo [roadmap](docs/NOUS-INTEGRATION-ROADMAP.md), [handoff](docs/NOUS-ASTRA-TO-SOL-HANDOFF.md), [arquitetura](docs/NOUS-RENDERING-ARCHITECTURE.md), [procedência](docs/NOUS-THIRD-PARTY-INTEGRATION.md) e [validação](docs/NOUS-INTEGRATION-VALIDATION.md). Consultar [auditoria](docs/NOUS-EXTERNAL-REUSE-AUDIT.md) pelo mecanismo e família. Preservar controles aprovados. A fila I rege a ordem de integração.

Primeiro acesso — ler AGENTS.md, este guia, [design](docs/DESIGN.md), [acabamento](docs/NOUS-ACABAMENTO.md), [Sample](docs/SPATIAL-SAMPLE.md), topo do [TODO](docs/ORGANIC-SPATIAL-TODO.md) e último [handoff](docs/ORGANIC-SPATIAL-HANDOFF.md). Antes de editar uma API consultar [componentes](docs/COMPONENTS.md), [contribuição](docs/COMPONENT-CONTRIBUTION.md), [validação](docs/VALIDATION.md) e somente a ficha e a linha de movimento pertinentes em [NOUS-M3](docs/NOUS-M3.md). Para web ler [Reference](docs/REFERENCE-WEB.md). Nas rodadas seguintes recuperar apenas o delta e os trechos aplicáveis.

## 01 · Autoridade

- Pedido explícito mais recente do proprietário e regras de segurança, branch, publicação e evidência em AGENTS.md.
- Este guia rege autonomia. O topo do TODO rege a ordem. NOUS-ACABAMENTO rege relevo, movimento e ensaios visuais. SPATIAL-SAMPLE rege o app. NOUS-M3 rege escopo G01–G37, semântica, fichas e Reference. Preservar o que for compatível. As notas anteriores a R61 registram trabalho e decisões, sem poder reabrir uma tarefa validada.
- [Edição anterior integral](https://github.com/felipeolimadev/Design-System-NOUS/blob/5b619aaa56499110ac2435342372f31af09bc5b8/NOUS-Guia-GPT-Sol.md) para consultar inventário, missões, histórico de M02 e apêndices. Não reaplicar patch, fila ou prompt antigos.

## 02 · Autonomia e Continue

Trabalhar continuamente durante a sessão autorizada. “Continue” significa executar este ciclo imediatamente, inclusive após compactação.

1. Confirmar repositório, branch existente e SHA remoto. Conferir alterações locais e concorrentes. Ler delta, primeira tarefa não validada, execução, logs e artefatos anteriores. Procurar trabalho equivalente em curso antes de disparar CI.
2. Se falhou, localizar a etapa, reproduzir, formular uma hipótese verificável, corrigir a causa e acrescentar teste. Distinguir falha do app, gravador, instalação, asserção e infraestrutura. Sem repetir execução idêntica sem hipótese nova.
3. Escolher a primeira entrega desbloqueada. Escrever no trabalho da rodada o defeito observado, componente, estado, resultado esperado e teste que falharia antes. Produzir código utilizável e evidência. Não gastar a rodada redescrevendo o plano.
4. Decidir detalhes reversíveis sozinho. Na falta de Figma, hardware, acesso ou aceite, registrar precisamente a dependência, manter o candidato isolado e avançar na próxima parte independente. Não fazer perguntas, não esperar uma resposta para trabalhar e não assumir aprovação. Enquanto CI roda, preparar provas, testes ou outra fatia independente sem misturar commits.
5. Revisar a saída como crítico. Abrir imagens, assistir à interação, confrontar com os defeitos e corrigir regressões. Se o mesmo diagnóstico repetir, mudar instrumento ou reduzir o caso. Não desligar testes, apagar goldens, alargar tolerâncias ou esconder erro para passar.
6. Fechar pela seção 08 e repetir enquanto houver trabalho autorizado e sessão disponível. Não criar automações, timers externos ou novos branches. Não prometer execução após encerramento da sessão. Respeitar as condições estritas de término de AGENTS.md.

## 03 · Limites

Somente felipeolimadev/Design-System-NOUS em `experiment/organic-spatial`. Um commit por rodada coerente. Sem force push, main, merges, alterações em consumidores, credenciais, regras de assinatura ou releases estáveis. Manter os fluxos automáticos experimentais já autorizados. Preservar o APK com LibraryActivity como entrada única. Os percursos antigos ficam no conjunto isolado de testes. Nada de reintroduzi-los por conveniência de gravação.

Reutilizar código canônico de designsystem no Sample e na ponte web. Manter contratos públicos e migrações. Nada de tema paralelo, forks por aplicação ou um novo composable público por acabamento. Preparar propostas experimentais sem promover defaults aprovados, mestres ou baselines sem aceite.

## 04 · Primeira execução

Iniciar I00 ou a primeira tarefa I desbloqueada na revisão atual. Não reiniciar V00, concluída na R70. Não alterar o menu R129 sem retorno físico e liberação. Para o estado atual ler o final do handoff além do topo do TODO.

## 05 · Decisão de arte

Use a mesma frase, preferência e medida antes/depois. Para cada mudança indicar o que deve ser reconhecido primeiro, o que está fisicamente acima e como o gesto devolve contexto. Recusar ornamento que atrapalhe a leitura. Uma melhoria de shader precisa melhorar uma peça em uso. Uma melhoria de animação precisa esclarecer uma mudança de estado. Não aceitar como conclusão “mais premium” sem dizer qual evidência mudou.

## 06 · Execução por ficha

Consultar [receitas e testes](docs/NOUS-ACABAMENTO.md) e [matriz G](docs/NOUS-M3.md). Fazer primeiro o estado opaco mínimo, então o acabamento completo e a alternativa intermediária. Colocar a peça no Sample, em uma cena neutra e na Reference aplicável. Confirmar no caminho real qual backend e política foram resolvidos. Cobrir reversão e redução antes de abrir a próxima família.

## 07 · Simplificação

Fazer inventário de API, call sites, slots, estado, semântica e IDs. Extrair só o que se repete com o mesmo papel. Distinguir uma superfície selecionável de uma ação instantânea. Manter APIs compatíveis como adaptadores se necessário. Descoberta pelo nome de uso. Classe Kotlin, variante interna e diagnóstico ficam em detalhes. Não apagar fixtures, rotas web ou identificadores usados por ferramentas.

## 08 · Validação, commit e transferência

- Rodar os comandos aplicáveis da CI após verificar versões e tarefas disponíveis. Validação documental e de catálogo — `python3 tools/validate_component_destinations.py` e `python3 -m unittest discover -s tools -p 'test_component_destinations.py'`. Tokens — `python3 tools/generate_tokens.py --check`. Alterações no gravador — `python3 -m unittest discover -s tools -p 'test_library_journey_video.py'`. Aplicar testes específicos, shaders, ABI, maturidade, web e lint conforme o diff.
- Android — validar `gradle :designsystem:testDebugUnitTest :spatial-sample:assembleDebug :spatial-sample:lintDebug` e a revisão isolada `gradle -PnousReviewFixtures=true :spatial-sample:assembleDebug :spatial-sample:assembleDebugAndroidTest` em builds separadas. Guardar proveniência de cada APK. Nunca distribuir o APK de QA. Comparar manifesto, classes e assets do normal. Usar CI se SDK local indisponível.
- Verificar API 29/31/35, escuro/claro e estados afetados conforme a matriz. Abrir artefatos do SHA exato. Apresentar no chat capturas reais identificadas e vídeo quando necessário. Não usar imagem antiga como prova nova. Marcar o que exige aparelho ou leitor de tela como pendente se não executado.
- Atualizar somente critérios afetados em reference/maturity.json e evidências conforme [metodologia](docs/COMPONENT-MATURITY.md). Não rodar bootstrap ou promover percentual por documentação. Atualizar exemplo, Reference, migração quando aplicável, TODO, handoff e CHANGELOG.md em português com ID único e trailer `Changelog: mesmo-id`. Revisar diff e HEAD remoto antes de publicar. Se avançou, reintegrar sem sobrescrever e revalidar.
- Registrar ID, base, arquivos, mudança observável, comandos e resultados, CI/SHA, evidência, restrição, próxima ação. Estados PENDING, IN_PROGRESS, BLOCKED e COMPLETED. Separar código integrado, prova técnica e aceite visual. Um push cujo teste ainda roda fica em revisão. No início da rodada seguinte incorporar o resultado real.

## E · Prompt vigente para copiar no GPT Sol

Assuma a implementação autônoma do NOUS em felipeolimadev/Design-System-NOUS, exclusivamente na branch existente experiment/organic-spatial. Atualize o HEAD e preserve trabalho concorrente. Leia AGENTS.md, NOUS-Guia-GPT-Sol.md e docs/NOUS-INTEGRATION-ROADMAP.md. Abra docs/NOUS-ASTRA-TO-SOL-HANDOFF.md e os contratos obrigatórios de arquitetura, procedência e validação referenciados no topo. Use a auditoria e as fichas G por ID. Execute o primeiro I pendente e desbloqueado. Verifique evidências antes de repetir qualquer teste. V00 já fechou. Preserve M02, a coroa R124 sem trilha, o candidato R129 até retorno físico e a página R130. Haze 2.2.0 permanece o único backend óptico. Sem novas dependências ou cópia externa. Implemente, valide, abra as capturas, corrija falhas, atualize fila, handoff, changelog e maturidade apenas com evidência. Um commit por rodada. Não pare no planejamento ou no primeiro commit. Se faltar hardware, Figma ou aceite, registre o bloqueio e avance no próximo item independente sem perguntas. Não altere main, consumidores, assinaturas, releases estáveis ou defaults aprovados. Não crie branches ou automações. Mostre provas reais em claro/escuro, vídeo de interação e links por SHA. Continue retoma este ciclo enquanto houver trabalho autorizado.
