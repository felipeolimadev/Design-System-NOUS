# Handoff Astra → Sol · execução por contrato

14/12/2026 · R131 · base [45a9297](https://github.com/felipeolimadev/Design-System-NOUS/commit/45a9297c9b5aef7a38f32addb59df7093f030967) · proposta documental, sem implementação

[Auditoria](NOUS-EXTERNAL-REUSE-AUDIT.md) · [Arquitetura](NOUS-RENDERING-ARCHITECTURE.md) · [Procedência](NOUS-THIRD-PARTY-INTEGRATION.md) · [Fila](NOUS-INTEGRATION-ROADMAP.md) · [Execução](NOUS-ASTRA-TO-SOL-HANDOFF.md) · [Provas](NOUS-INTEGRATION-VALIDATION.md)

## Como executar

A primeira leitura inclui arquitetura, procedência e P0–P5 do plano de validação. As referências por ID são parte de cada contrato. No retorno leia delta, registro de continuidade, fila e apenas a tarefa ativa. As linhas de arquivos delimitam locais permitidos da fatia, não são uma ordem de editar todos. Respeitar os gates físicos. Os caminhos de teste são existentes salvo os marcados para criar. Não há script ou código de produção neste handoff.

**Prompt inicial**

Assuma a implementação autônoma do NOUS em felipeolimadev/Design-System-NOUS, exclusivamente na branch existente experiment/organic-spatial. Atualize o HEAD e preserve trabalho concorrente. Leia AGENTS.md, NOUS-Guia-GPT-Sol.md e docs/NOUS-INTEGRATION-ROADMAP.md. Abra docs/NOUS-ASTRA-TO-SOL-HANDOFF.md e os contratos obrigatórios de arquitetura, procedência e validação referenciados no topo. Use a auditoria e as fichas G por ID. Execute o primeiro I pendente e desbloqueado. Verifique evidências antes de repetir qualquer teste. V00 já fechou. Preserve M02, a coroa R124 sem trilha, o candidato R129 até retorno físico e a página R130. Haze 2.2.0 permanece o único backend óptico. Sem novas dependências ou cópia externa. Implemente, valide, abra as capturas, corrija falhas, atualize fila, handoff, changelog e maturidade apenas com evidência. Um commit por rodada. Não pare no planejamento ou no primeiro commit. Se faltar hardware, Figma ou aceite, registre o bloqueio e avance no próximo item independente sem perguntas. Não altere main, consumidores, assinaturas, releases estáveis ou defaults aprovados. Não crie branches ou automações. Mostre provas reais em claro/escuro, vídeo de interação e links por SHA. Continue retoma este ciclo enquanto houver trabalho autorizado.

## Tarefa I00 — Fixar as provas e reproduzir a página física

**Prioridade** P0

**Dependências** nenhuma

**Objetivo** Fixar as provas e reproduzir a página física.

**Problema que resolve** Risco de reabrir trabalho ou testar APK errado.

**Estado atual do código** R130 acrescentou PhysicalReviewPage e bridge debug. V00 já fechou. CI verde sem comprovar teste humano.

**Decisão arquitetural já tomada** KEEP.

**Justificativa da decisão** preservar controles A e separar falha de acesso, de desenho e de launcher.

**Código externo de referência** [F · SKILL.md](https://github.com/marodriguezd/material-3-frosted/blob/39cea435c49a48f285f93046b0c68172a0b7189f/skills/material-3-frosted/SKILL.md) · https://github.com/marodriguezd/material-3-frosted · `39cea435c49a48f285f93046b0c68172a0b7189f` · `skills/material-3-frosted/SKILL.md` · auditoria · marodriguezd · MIT. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `spatial-sample/src/androidTest/java/com/felipeserver/nous/spatial/sample/PhysicalReviewPageTest.kt`
- `spatial-sample/src/androidTest/java/com/felipeserver/nous/spatial/sample/LibraryAdaptiveTest.kt`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** R130 acrescentou PhysicalReviewPage e bridge debug. V00 já fechou. CI verde sem comprovar teste humano. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Nenhuma. Completar apenas a prova ausente.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** Baseline(sha, variant, viewport, theme, api, component, state, evidence). Registro de QA por caso, sem dados pessoais.

**Algoritmo** · **Sequência de execução**

1. Inventariar artefatos 49320409173 e 49320376953 e origem do APK. Registrar lacunas sem reconstruir o mesmo SHA.
2. Abrir Biblioteca → Laboratório → Teste físico no debug e comparar Padrão/Novo para cada peça. Conferir reset e mudança de tema.
3. Provar que release não expõe a ponte. Se faltar acesso, preservar teste falho antes de corrigir a navegação em rodada separada.

**Parâmetros iniciais** A e B, 5 peças, 2 temas. Manter dimensões e densidade iguais. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Nenhuma alteração visual. Registrar peso de sombra no fim de G27.

**Comportamento interativo** Alternar sem perder posição, reset sem segundo callback. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Preservar relógios de controle. Aplicar redução sem atraso.

**Shaders e materiais** Não ativar efeitos para melhorar a prova. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Conferir item físico acessível pelo Laboratório.

**Android** Abrir app debug normal, não o percurso histórico.

**WebAssembly** Conferir o candidato existente, sem inventar vitrine debug.

**Testes obrigatórios** executar comandos do plano P0 P1d · 5 peças acionáveis e retorno à Biblioteca.

**Evidências exigidas** PNG e build-info por caso, hash e log da execução. Sem prova humana manter gate externo. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** 5 peças acionáveis e retorno à Biblioteca. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Remover só instrumentação nova. Nunca apagar a referência anterior.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I01. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I01 — Resolver capacidade uma vez

**Prioridade** P0

**Dependências** I00 inventário

**Objetivo** Resolver capacidade uma vez.

**Problema que resolve** Decisões divergentes para uma superfície.

**Estado atual do código** NousGlassHost, resolveGlassMode, allowsOptics, SpatialSurfaceImpl e ReferenceSpecimen têm critérios em níveis diferentes.

**Decisão arquitetural já tomada** ADAPT.

**Justificativa da decisão** resolver uma decisão observável, mantendo calibração de cada perfil e hardware fora do núcleo.

**Código externo de referência** [H · GlassStageInvalidation.kt](https://github.com/chrisbanes/haze/blob/d90493dd38a39d32af1fc7e74c50b23cd36e5cbd/haze-glass/src/commonMain/kotlin/dev/chrisbanes/haze/glass/GlassStageInvalidation.kt) · https://github.com/chrisbanes/haze · `d90493dd38a39d32af1fc7e74c50b23cd36e5cbd` · `haze-glass/src/commonMain/kotlin/dev/chrisbanes/haze/glass/GlassStageInvalidation.kt` · calculateStageInvalidation · Chris Banes e contribuintes · Apache-2.0. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `designsystem/src/main/java/com/felipeserver/nous/designsystem/materials/NousGlass.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/materials/NousOpticalPolicy.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialFoundation.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialMaterialPolicy.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialReferenceOptical.kt`
- `spatial-sample/src/main/java/com/felipeserver/nous/spatial/sample/MaterialReferenceLab.kt`
- `designsystem/src/test/java/com/felipeserver/nous/designsystem/SpatialOpticalPolicyTest.kt`
- `tools/prepare_reference_web.py`
- `tools/test_prepare_reference_web.py`

**Arquivos a criar** `designsystem/src/main/java/com/felipeserver/nous/designsystem/materials/NousRenderPlan.kt`, `designsystem/src/test/java/com/felipeserver/nous/designsystem/materials/NousRenderPlanTest.kt`

**Implementações a preservar** NousGlassHost, resolveGlassMode, allowsOptics, SpatialSurfaceImpl e ReferenceSpecimen têm critérios em níveis diferentes. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Substituir decisões de capacidade repetidas por leitura do plano no candidato. Não eliminar presets.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** SurfaceIntent + Capabilities + BackdropRange? + previous → RenderPlan. Seguir os tipos da arquitetura. O adaptador lê ambiente e o núcleo não importa android.*.

**Algoritmo** · **Sequência de execução**

1. Congelar tabela do comportamento A com host, sem host e redução.
2. Implementar função pura no mesmo módulo. Incluir fonte no gerador, nunca expor tipo externo.
3. Ligar somente ao candidato, comparar A/B em fixture. No diagnóstico diferenciar pedido, plano e execução não observável.
4. Manter compatibilidade de estimatedBackdrop e de qualidade Balanced.

**Parâmetros iniciais** API 33+, 1.500.000 px apenas no ramo procedural existente, área em Long. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Opaco mantém pigmento, contraste e encaixe sem plano extra.

**Comportamento interativo** Recalcular ao trocar preferências e host. Invalidar geração antes de reutilizar recursos. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Aplicar política restritiva imediatamente. Não animar chegada de fallback. Aplicar redução sem atraso.

**Shaders e materiais** Ramos mutuamente exclusivos. Nenhuma captura de Popup ou autoamostragem. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Alto contraste e transparência independentes.

**Android** Ler capacidades no adaptador e preservar API 29/31 sólida.

**WebAssembly** Gerar o arquivo puro e adaptar capacidade real no bridge.

**Testes obrigatórios** executar comandos do plano P0 P1a P2 · tabela completa sem ramo duplo, incapaz → sólido.

**Evidências exigidas** Tabela dos caminhos, pares host/sem host e snapshot de programa Web. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** tabela completa sem ramo duplo, incapaz → sólido. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Desligar chamada ao resolvedor em estudo e manter adaptadores A.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I02. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I02 — Isolar recursos e comprovar custo

**Prioridade** P0

**Dependências** I01 tipos ou contrato congelado

**Objetivo** Isolar recursos e comprovar custo.

**Problema que resolve** Alocação e contaminação de uniforms.

**Estado atual do código** SpatialProceduralMaterials.create é chamado via drawWithCache. WebShaderBackend cacheia Result e MaterialReferenceLab dispõe de rota bitmap.

**Decisão arquitetural já tomada** KEEP.

**Justificativa da decisão** separar recurso imutável e uniforms privados. REJECT mapa global de shaders, throttle e prewarm incondicional.

**Código externo de referência** [A · RuntimeShaderCache.kt](https://github.com/ArtefactApp/Artefact/blob/e6367a501728683c88e4838b10f0fcf2b1ad8afa/android/backdrop/src/main/java/com/kyant/backdrop/RuntimeShaderCache.kt) · https://github.com/ArtefactApp/Artefact · `e6367a501728683c88e4838b10f0fcf2b1ad8afa` · `android/backdrop/src/main/java/com/kyant/backdrop/RuntimeShaderCache.kt` · GlassShaderWarmup.next · Chethan616 e contribuintes, base PdfCraft · MIT OR Apache-2.0 com exceções. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialProceduralMaterials.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialFoundation.kt`
- `spatial-sample/src/main/java/com/felipeserver/nous/spatial/sample/MaterialReferenceLab.kt`
- `reference-playground/src/wasmJsMain/kotlin/WebShaderBackend.kt`
- `spatial-sample/src/androidTest/java/com/felipeserver/nous/spatial/sample/ProceduralMaterialShaderTest.kt`
- `tools/test_reference_shaders.py`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** SpatialProceduralMaterials.create é chamado via drawWithCache. WebShaderBackend cacheia Result e MaterialReferenceLab dispõe de rota bitmap. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Remover somente alocação ou camada comprovadamente redundante.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** ResourceKey(programHash, preset, sizePx, density, palette, quality, generation). Escopo por nó, contador debug de criação e descarte.

**Algoritmo** · **Sequência de execução**

1. Registrar criação e primeiro desenho separadamente sem alterar o programa.
2. Alternar duas peças com uniforms diferentes. Invalidar só a peça alterada. Falha persistente faz fallback até nova geração.
3. Medir gradiente coberto no ramo opaco. Suprimir apenas quando shader válido cobre integralmente o mesmo recorte com alfa 1 e A/B idêntico.
4. Só se primeira construção repetidamente exceder um intervalo e for causa no trace, ensaiar criação de uma instância local após primeiro frame ocioso. Descartar se não melhorar primeiro uso em 4/5 pares ou piorar startup.

**Parâmetros iniciais** Zero compilação por quadro, 1 recurso mutável por dono. Sem mapa global. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Mesma textura no mesmo ponto local durante expansão e rolagem.

**Comportamento interativo** Redimensionar, reciclar célula e voltar sem textura alheia. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Luz muda sem mudar a semente ou construir programa. Aplicar redução sem atraso.

**Shaders e materiais** Manter uniforms, cor, safeAlpha e teto de área. Preservar alternativa sem GPU. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Manter leitura em fallback.

**Android** RuntimeShader somente com aceleração e API 33+.

**WebAssembly** RuntimeEffect compilado local, builder por instância e recuperação por geração.

**Testes obrigatórios** executar comandos do plano P1a P2 P4 · duas peças independentes, saída estável e custo dentro dos limites.

**Evidências exigidas** Trace, série fria/quente, contagem de criação e imagens dos dez acabamentos. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** duas peças independentes, saída estável e custo dentro dos limites. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Repor caminho de desenho original por nó. Remover warmup experimental.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I03. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I03 — Adaptar contraste sem capturar a janela

**Prioridade** P0

**Dependências** I01

**Objetivo** Adaptar contraste sem capturar a janela.

**Problema que resolve** Fundo variável sem garantia para os sinais.

**Estado atual do código** allowsOptics consulta uma cor. safeScrim já protege extremos em Spatial. O laboratório tem cenário rolável.

**Decisão arquitetural já tomada** ADAPT.

**Justificativa da decisão** resumo anterior ao efeito, com prova conservadora. Não substituir safeScrim por média nem copiar PixelCopy.

**Código externo de referência** [A · AdaptiveGlass.kt](https://github.com/ArtefactApp/Artefact/blob/e6367a501728683c88e4838b10f0fcf2b1ad8afa/android/app/src/main/java/com/chethan616/clearpdf/ui/glass/AdaptiveGlass.kt) · https://github.com/ArtefactApp/Artefact · `e6367a501728683c88e4838b10f0fcf2b1ad8afa` · `android/app/src/main/java/com/chethan616/clearpdf/ui/glass/AdaptiveGlass.kt` · backdropStats · Chethan616 e contribuintes, base PdfCraft · MIT OR Apache-2.0 com exceções. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `designsystem/src/main/java/com/felipeserver/nous/designsystem/materials/NousOpticalPolicy.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialMaterialPolicy.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialFoundation.kt`
- `spatial-sample/src/main/java/com/felipeserver/nous/spatial/sample/MaterialReferenceLab.kt`
- `designsystem/src/test/java/com/felipeserver/nous/designsystem/SpatialOpticalPolicyTest.kt`
- `tools/prepare_reference_web.py`
- `tools/test_prepare_reference_web.py`

**Arquivos a criar** `designsystem/src/main/java/com/felipeserver/nous/designsystem/materials/NousBackdropRange.kt`, `designsystem/src/test/java/com/felipeserver/nous/designsystem/materials/NousBackdropRangeTest.kt`

**Implementações a preservar** allowsOptics consulta uma cor. safeScrim já protege extremos em Spatial. O laboratório tem cenário rolável. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Na variante experimental trocar decisão por média isolada pela proteção conservadora.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** summarize(samples, valid, width, height, generation) → BackdropRange? e selectInk(range, current, nowMs) → par seguro. Apenas dados sintéticos na primeira entrega.

**Algoritmo** · **Sequência de execução**

1. Criar vetores com branco, preto, alfa inválido, gradiente, impressão, xadrez e área de um único pixel hostil.
2. Calcular Y linear, faixa e ocupação conforme arquitetura. Descartar retorno antigo e impor limite analítico acima da heurística.
3. Aplicar proteção antes de revelar texto. Testar histerese e restrição imediata. Se nenhum ganho legível sobre safeScrim, manter somente o diagnóstico.
4. Compartilhar matemática e vetores no Wasm, conferir contraste composto real.

**Parâmetros iniciais** Grade 12×12, intervalo mínimo de 200 ms entre leituras, 2 resultados válidos e vantagem de 0,5 para troca voluntária. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Manter tinta do tema enquanto segura. Em perda de garantia usar suporte sólido.

**Comportamento interativo** Rolagem, fundo congelado, troca de tema, saída da tela e movimento reduzido. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Véu até 120 ms apenas com segurança em todos os frames. Aplicar redução sem atraso.

**Shaders e materiais** Sem shader de pós-processamento adicional. Preservar limite de proteção já maior. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Verificar pior fundo sob cada rótulo.

**Android** Nada de PixelCopy de produção, nem mesmo no aparelho de teste.

**WebAssembly** Mesmo vetor linear, origem conhecida ou sólido. Sem captura do DOM.

**Testes obrigatórios** executar comandos do plano P1a P2 P3 P4 · zero leituras de janela, zero troca espúria e nenhum quadro abaixo do piso.

**Evidências exigidas** Vetor por cena, estado escolhido, pior pixel e contagem de coletas. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** zero leituras de janela, zero troca espúria e nenhum quadro abaixo do piso. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Desligar resumo. Manter safeScrim e fallback opaco para incertos.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I04. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I04 — Unificar contato e recuperação

**Prioridade** P0

**Dependências** I00, independente da óptica

**Objetivo** Unificar contato e recuperação.

**Problema que resolve** Pressão inconsistente entre peças.

**Estado atual do código** nousContactProgress e nousInstrumentContact existem. SampleContact pinta ripple local e foco. HorizontalSegmentedControl já anima a marca.

**Decisão arquitetural já tomada** ADAPT.

**Justificativa da decisão** uma fonte de pressão e relógio por peça, conservar papéis de foco e contrato público.

**Código externo de referência** [A · Press.kt](https://github.com/ArtefactApp/Artefact/blob/e6367a501728683c88e4838b10f0fcf2b1ad8afa/android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Press.kt) · https://github.com/ArtefactApp/Artefact · `e6367a501728683c88e4838b10f0fcf2b1ad8afa` · `android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Press.kt` · LiquidStretchState · Chethan616 e contribuintes, base PdfCraft · MIT OR Apache-2.0 com exceções. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousContact.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousControlStudy.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt`
- `spatial-sample/src/main/java/com/felipeserver/nous/spatial/sample/SampleContact.kt`
- `designsystem/src/androidTest/java/com/felipeserver/nous/designsystem/ControlMotionReviewTest.kt`
- `designsystem/src/androidTest/java/com/felipeserver/nous/designsystem/ButtonPressureStudyTest.kt`
- `tools/test_prepare_reference_web.py`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** nousContactProgress e nousInstrumentContact existem. SampleContact pinta ripple local e foco. HorizontalSegmentedControl já anima a marca. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Retirar resposta visual duplicada no mesmo alvo. Não apagar feedback global.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** ContactFrame conforme arquitetura dentro de NousContact. Receber origem do PressInteraction já emitido. Se não houver posição confiável usar centro.

**Algoritmo** · **Sequência de execução**

1. Congelar máscara e texto A em G02 e G07.
2. Derivar ponto local normalizado sem detector concorrente. Extrair cálculo interno puro e alimentar a face da ação secundária.
3. Cancelar na saída, scroll, perda de janela e disabled. Manter clique nativo e foco externo.
4. Comparar o comportamento do Sample. Não tornar helper internal público para atravessar módulo. Preferir a própria peça compartilhada quando semanticamente igual.

**Parâmetros iniciais** 90 ms, curva de contato existente, 900/1 na soltura, alfa máximo 6%. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Apenas face reage. Rótulo e vizinhos não transladam.

**Comportamento interativo** Testar margem, down-cancel, A→C sem acender B, segundo toque no retorno e ativação por Espaço. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Contato independente da seleção. Sem escala no conteúdo ou mola sobre valor. Aplicar redução sem atraso.

**Shaders e materiais** Atenuar relevo e realce com o mesmo p. Não somar ripple à resposta física. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Teclado não depende de coordenada do dedo.

**Android** Usar o nó Compose já responsável pelo gesto.

**WebAssembly** Mesmo progresso no Compose. Centro para teclado e redução dinâmica.

**Testes obrigatórios** executar comandos do plano P1b P2 P3 · alvo preservado, uma ativação, sem delta fora da região permitida. Manter bloqueio Lidos se falhar.

**Evidências exigidas** Máscaras e diferença RGB, log de eventos e frames interrompidos. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** alvo preservado, uma ativação, sem delta fora da região permitida. Manter bloqueio Lidos se falhar. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Voltar à pintura A preservando testes e foco.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I05. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I05 — Confirmar intenção háptica

**Prioridade** P1

**Dependências** I00, independente de I04

**Objetivo** Confirmar intenção háptica.

**Problema que resolve** Confirmação sem alteração aceita.

**Estado atual do código** NousHaptic tem Selection, Confirm e LongPress. SpatialTactileSwitch possui gancho testável. No dial uma chamada segue a proposta de valor.

**Decisão arquitetural já tomada** ADAPT.

**Justificativa da decisão** uma intenção por mudança aceita, sem exigir permissão de vibração nova.

**Código externo de referência** [A · Haptics.kt](https://github.com/ArtefactApp/Artefact/blob/e6367a501728683c88e4838b10f0fcf2b1ad8afa/android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Haptics.kt) · https://github.com/ArtefactApp/Artefact · `e6367a501728683c88e4838b10f0fcf2b1ad8afa` · `android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Haptics.kt` · Feel · Chethan616 e contribuintes, base PdfCraft · MIT OR Apache-2.0 com exceções. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `designsystem/src/main/java/com/felipeserver/nous/designsystem/motion/NousInteraction.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialControls.kt`
- `designsystem/src/androidTest/java/com/felipeserver/nous/designsystem/SwitchHapticContractTest.kt`
- `tools/prepare_reference_web.py`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** NousHaptic tem Selection, Confirm e LongPress. SpatialTactileSwitch possui gancho testável. No dial uma chamada segue a proposta de valor. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Substituir pulso antecipado pelo consumo da intenção confirmada na variante.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** PendingPulse(id, from, expected, eventTime, kind), interno e efêmero. accept(actual, enabled, now) consome uma vez. Relógio monotônico injetável.

**Algoritmo** · **Sequência de execução**

1. Guardar intenção da ação antes do callback. Confirmar só na primeira reconciliação correspondente. Se o chamador não confirmar na janela curta, expirar sem pulso.
2. Mapear seleção, confirmar e pressão longa pelas constantes atuais do View. Preservar LocalSpatialSwitchHaptic nos testes. Não suprimir ativação de acessibilidade aceita.
3. Descartar em cancelamento, resposta divergente, disabled, saída, recomposição sem gesto e restauração.
4. Para degraus rápidos limitar somente ticks. Não acumular dois limitadores ou repetir confirmação do filho no pai.

**Parâmetros iniciais** Expiração inicial 250 ms. Intervalo mínimo de 60 ms somente para passos, nunca filtrar dois toggles legítimos. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Não alterar glifo para simular vibração.

**Comportamento interativo** Gesto contínuo sem tick, degraus aceitos com limite, acionamento semântico válido uma vez. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Não aguardar término da mola. Aplicar redução sem atraso.

**Shaders e materiais** Sem efeito gráfico adicional. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Vibração é opcional e nunca o único sinal.

**Android** View.performHapticFeedback sem ignorar preferências do sistema.

**WebAssembly** Sem atuador. Manter sinal de desenho e estado.

**Testes obrigatórios** executar comandos do plano P1b P2 P4 · dois toggles válidos → dois sinais. Cancelamento, veto e disabled → zero.

**Evidências exigidas** Sequência com timestamps e preferência. Distinguir contagem de sensação no atuador. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** dois toggles válidos → dois sinais. Cancelamento, veto e disabled → zero. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Retirar roteamento candidato. Preservar interface e gancho testado.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I06. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I06 — Preservar G27 e provar a sombra

**Prioridade** P0

**Dependências** I00 para provas. Alterar R129 somente após retorno físico e liberação do proprietário

**Objetivo** Preservar G27 e provar a sombra.

**Problema que resolve** Peso final e risco de clipping ou perda de foco.

**Estado atual do código** Popup focável de R129 com origem medida. Já existem testes dos quatro cantos. Elevação cresce apenas no último 1,5% e a galeria registrou peso excessivo.

**Decisão arquitetural já tomada** KEEP.

**Justificativa da decisão** manter o menu e seu foco. ADAPT somente curva da sombra após gate. REJECT segunda lente e metaballs entre janelas.

**Código externo de referência** [A · LiquidMorph.kt](https://github.com/ArtefactApp/Artefact/blob/e6367a501728683c88e4838b10f0fcf2b1ad8afa/android/app/src/main/java/com/chethan616/clearpdf/ui/glass/LiquidMorph.kt) · https://github.com/ArtefactApp/Artefact · `e6367a501728683c88e4838b10f0fcf2b1ad8afa` · `android/app/src/main/java/com/chethan616/clearpdf/ui/glass/LiquidMorph.kt` · sdLiquid · Chethan616 e contribuintes, base PdfCraft · MIT OR Apache-2.0 com exceções. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `designsystem/src/androidTest/java/com/felipeserver/nous/designsystem/MenuOriginStudyTest.kt`
- `designsystem/src/test/java/com/felipeserver/nous/designsystem/NousMenuPlacementTest.kt`
- `spatial-sample/src/androidTest/java/com/felipeserver/nous/spatial/sample/LibraryMenuJourneyTest.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt`
- `designsystem/src/debug/java/com/felipeserver/nous/designsystem/components/NousPhysicalReviewScope.kt`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** Popup focável de R129 com origem medida. Já existem testes dos quatro cantos. Elevação cresce apenas no último 1,5% e a galeria registrou peso excessivo. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Nenhuma antes do gate físico. Depois variar somente a curva autorizada.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** ShadowEnvelope(progress, matchesOutline) → fração de elevação. Manter nousMenuPlacement, nousMenuPolishedBounds, nousMenuPolishedReady e PopupProperties.

**Algoritmo** · **Sequência de execução**

1. Primeiro registrar prova de quatro cantos com IME e RTL 200% sem mudar R129. Não refazer cenários comprovados sem mudança.
2. Após autorização criar B isolado com sombra proporcional ao contorno real. Se a sombra seguir a caixa externa, testar apenas redução final.
3. Travar geometria do conteúdo, limitar grupo ao corpo, devolver foco à âncora e garantir Escape durante a abertura.
4. Comparar vídeo real e capturas lógicas. Sem evidência superior conservar A.

**Parâmetros iniciais** 260/24 e 420/32 em k/c, limiar 0,002. B limita elevação a 60% do atual. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Uma face íntegra, texto revelado sem letras pela metade, nenhuma borda do tamanho final antes da hora.

**Comportamento interativo** Abrir acima e abaixo, toque fora, inversão durante saída, janela pequena e ação final em lista longa. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Usar o envelope da arquitetura. Manter posição/velocidade na reversão e saída imediata em redução. Aplicar redução sem atraso.

**Shaders e materiais** Porcelana sólida. Popup jamais amostra a janela de origem. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Devolver foco após Escape e testar a última ação a 200%.

**Android** Preservar a janela focável do Android.

**WebAssembly** Não copiar o Popup Android. Compartilhar limites e fallback sólido. Preservar foco e Escape na implementação efetivamente portável.

**Testes obrigatórios** executar comandos do plano P1c P2 P3 P4 · sem vazamento de clique, foco preso ou sombra prematura.

**Evidências exigidas** Capturas a 80/112/144 ms, final, saída, vídeos RTL e retorno físico documentado. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** sem vazamento de clique, foco preso ou sombra prematura. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Desativar B sem tocar nos testes R127–129. Se bloqueado, seguir I07/I08.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I07. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I07 — Consolidar G02, G30 e G32

**Prioridade** P0

**Dependências** I04, I05 para pulso. I02 somente se mudar acabamento procedural

**Objetivo** Consolidar G02, G30 e G32.

**Problema que resolve** Gesto e aparência divergentes entre variantes.

**Estado atual do código** Candidatos debug de R120–124, controles canônicos e M02 coexistem. Dial R123 rejeitado.

**Decisão arquitetural já tomada** KEEP.

**Justificativa da decisão** manter coroa e interação Compose. ADAPT somente contato, precisão e sinais comuns.

**Código externo de referência** [A · Controls.kt](https://github.com/ArtefactApp/Artefact/blob/e6367a501728683c88e4838b10f0fcf2b1ad8afa/android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Controls.kt) · https://github.com/ArtefactApp/Artefact · `e6367a501728683c88e4838b10f0fcf2b1ad8afa` · `android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Controls.kt` · GlassSlider · Chethan616 e contribuintes, base PdfCraft · MIT OR Apache-2.0 com exceções. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialControls.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt`
- `designsystem/src/debug/java/com/felipeserver/nous/designsystem/components/NousPhysicalReviewScope.kt`
- `spatial-sample/src/debug/java/com/felipeserver/nous/spatial/sample/PhysicalReviewPage.kt`
- `designsystem/src/androidTest/java/com/felipeserver/nous/designsystem/InstrumentRangeSliderTest.kt`
- `designsystem/src/test/java/com/felipeserver/nous/designsystem/SpatialDialMathTest.kt`
- `designsystem/src/androidTest/java/com/felipeserver/nous/designsystem/SwitchReliefStudyTest.kt`
- `spatial-sample/src/androidTest/java/com/felipeserver/nous/spatial/sample/LibrarySliderTest.kt`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** Candidatos debug de R120–124, controles canônicos e M02 coexistem. Dial R123 rejeitado. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Retirar somente desenho duplicado do candidato após comparação.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** Estado externo é a medida. fração=(v−min)/(max−min) com números finitos e intervalo válido. Manter funções de passo e sobrecargas.

**Algoritmo** · **Sequência de execução**

1. Uma rodada por peça. Comparar G02 Current/Direcional com a mesma frase e progresso sem reflow.
2. G30 preservar polegar, pontos extremos e o último passo incompleto. Espelhar eixo uma vez em RTL, testar faixa coincidente e teclado. Na coroa preservar o centro e o arco de interação invisível.
3. G32 comparar M02 e relevo R120, respeitando silhueta, extremo e sinal, inclusive quando pai recusa mudança.
4. Conferir controle real na página física e na ponte por componente. Não apresentar variante debug ausente como portada.

**Parâmetros iniciais** Corpo a 1 dp máximo de deformação, trilho 5–6 dp só em ensaio. Exemplo de coroa 0..1 passo 0,05. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Coroa silenciosa com índice e leitura única. Nada de restaurar a trilha visual. Botão sem movimento do texto e switch sem marca na extremidade errada.

**Comportamento interativo** Arrasto direto sem atraso, ajuste por teclado, SetProgress, ponta coincidente, saída do dedo e gesto cancelado. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Restituir relevo após soltar. Zero deformação em redução e limites. Aplicar redução sem atraso.

**Shaders e materiais** Satin no controle, papel no suporte. Manter o relevo opaco sem lente por polegar. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. SetProgress e passo acessível sem arrastar.

**Android** Manter slots Compose e estado externo.

**WebAssembly** Verificar os slices de instrumentos, seleção e ações. Respeitar as variantes expostas.

**Testes obrigatórios** executar comandos do plano P1b P1d P2 P3 · um valor real e acessível, sem salto, duplicação de callbacks ou regressão de M02.

**Evidências exigidas** Comparação por peça, valor e estado reais e paridade de entrada/saída na web. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** um valor real e acessível, sem salto, duplicação de callbacks ou regressão de M02. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Voltar flag de cada peça a Current. Nunca redefinir a coroa para a proposta rejeitada.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I08. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I08 — Navegar por um único modelo de destinos

**Prioridade** P1

**Dependências** I04, I01 e I03 apenas para ativar Frost

**Objetivo** Navegar por um único modelo de destinos.

**Problema que resolve** Duplicação de seleção e destinos.

**Estado atual do código** Barra, rail, dock e Sample possuem renderizadores distintos. G14 é drawer, G15 é rail.

**Decisão arquitetural já tomada** ADAPT.

**Justificativa da decisão** compartilhar seleção, chaves e limites. Manter semântica distinta de tab e drawer.

**Código externo de referência** [A · Tabs.kt](https://github.com/ArtefactApp/Artefact/blob/e6367a501728683c88e4838b10f0fcf2b1ad8afa/android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Tabs.kt) · https://github.com/ArtefactApp/Artefact · `e6367a501728683c88e4838b10f0fcf2b1ad8afa` · `android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Tabs.kt` · GlassTabs · Chethan616 e contribuintes, base PdfCraft · MIT OR Apache-2.0 com exceções. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousNavigation.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt`
- `designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousAdaptiveScaffold.kt`
- `spatial-sample/src/main/java/com/felipeserver/nous/spatial/sample/LibraryActivity.kt`
- `spatial-sample/src/androidTest/java/com/felipeserver/nous/spatial/sample/LibraryAdaptiveTest.kt`
- `spatial-sample/src/androidTest/java/com/felipeserver/nous/spatial/sample/LibraryKeyboardTest.kt`
- `designsystem/src/test/java/com/felipeserver/nous/designsystem/SpatialDockPolicyTest.kt`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** Barra, rail, dock e Sample possuem renderizadores distintos. G14 é drawer, G15 é rail. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Eliminar cálculo duplicado de índice. Não eliminar API de barra ou rail.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** NavSnapshot(ids, selectedId, enabledIds, layoutDirection, boundsPx). Modelo do chamador preservado. Em função interna calcular limites de marca por ID medido.

**Algoritmo** · **Sequência de execução**

1. Unir cálculo de visibilidade à política do dock sem substituir rotas ou IDs. Provar G13 compacto e G15 amplo primeiro.
2. Usar encaixe opaco para um único destino. Para gesto de pager usar fração contínua, toque distante troca local. Conferir rotação, foco e retorno.
3. G14 usar primitive Drawer de Material3 dentro do scaffold experimental, modal estreito e permanente só quando houver espaço e escolha explícita do layout. Nenhum novo destino de topo ou segunda barra.
4. Somente após prova opaca tentar Frost elegível. Manter a base quando movimento ou desempenho piorar.

**Parâmetros iniciais** Alvo 48 dp, símbolo 20–24 dp, marca de 180–220 ms. Breakpoints existentes têm precedência. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Uma superfície contínua. Seleção com peso e encaixe além da cor. Drawer em papel sólido.

**Comportamento interativo** A→C ignora B, arrasto segue dedo, Escape fecha modal e restaura foco. Nunca esconder destino selecionado. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Interpolar bordas somente entre vizinhos. Redução troca instantânea. Aplicar redução sem atraso.

**Shaders e materiais** Um host, zero blur por item. Não ativar HazeGlassContainer para um único indicador. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Apenas um destino selecionado com rótulo real.

**Android** Conservar insets, Voltar e rotação.

**WebAssembly** Mesmo índice por chave. Layout e foco nativos da plataforma.

**Testes obrigatórios** executar comandos do plano P1d P2 P3 P4 · uma árvore semântica por destino e foco após adaptação.

**Evidências exigidas** Gravações compacta/ampla e screenshot de altura reduzida com último item alcançável. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** uma árvore semântica por destino e foco após adaptação. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Conservar navegação atual, desativar apenas o renderizador experimental.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I09. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I09 — Fechar lacunas G01–G37 por ficha

**Prioridade** P1

**Dependências** I01–I08 aplicáveis e gate V08. Não esperar gate para testes independentes

**Objetivo** Fechar lacunas G01–G37 por ficha.

**Problema que resolve** Cobertura parcial e risco de criar componentes equivalentes.

**Estado atual do código** A tabela da auditoria distingue inventário legado, candidatos e lacunas. Não há equivalência automática de API, editor e ficha web.

**Decisão arquitetural já tomada** KEEP.

**Justificativa da decisão** estender por variante antes de nova API. ADAPT composição e testes sem incorporar kits.

**Código externo de referência** [A · Loader.kt](https://github.com/ArtefactApp/Artefact/blob/e6367a501728683c88e4838b10f0fcf2b1ad8afa/android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Loader.kt) · https://github.com/ArtefactApp/Artefact · `e6367a501728683c88e4838b10f0fcf2b1ad8afa` · `android/app/src/main/java/com/chethan616/clearpdf/ui/glass/Loader.kt` · GlassLoader · Chethan616 e contribuintes, base PdfCraft · MIT OR Apache-2.0 com exceções. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `spatial-sample/src/main/java/com/felipeserver/nous/spatial/sample/LibraryActivity.kt`
- `reference-playground/src/wasmJsMain/kotlin/StandardSpecimens.kt`
- `reference-playground/src/wasmJsMain/kotlin/AdvancedSpecimens.kt`
- `reference-playground/src/wasmJsMain/kotlin/SpatialSpecimens.kt`
- `tools/prepare_reference_web.py`
- `tools/validate_component_destinations.py`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** A tabela da auditoria distingue inventário legado, candidatos e lacunas. Não há equivalência automática de API, editor e ficha web. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Consolidar duplicatas por adaptadores, sem remover API pública.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** Contrato por linha da matriz e ficha G. Estado, callback, Modifier, enabled quando aplicável e slots compatíveis. Preservar URLs e nomes em adaptadores.

**Algoritmo** · **Sequência de execução**

1. Escolher primeiro ID faltante na ordem do roadmap. Conferir símbolos, exemplos, web e testes. Não alterar peça encerrada.
2. Implementar na unidade indicada pela matriz de arquivos abaixo, usar a prova específica NOUS-M3 e a de reaproveitamento. Manter novos comportamentos internos até revisão de API.
3. Acrescentar editor real, exemplo sem dependência de produto e ficha acessível. Não expor placeholder.
4. Revalidar duas vizinhas e registrar maturidade só com evidência. Repetir I09 por ID até fechar as lacunas executáveis.

**Parâmetros iniciais** Valores da ficha G e acabamento R61. Respeitar precedência de decisões posteriores. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Conteúdo, estado e ação nessa ordem. Uma face por função.

**Comportamento interativo** Estados e prova por ID em NOUS-M3 e auditoria. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Usar matriz de movimento por ID, sem curva global extra. Aplicar redução sem atraso.

**Shaders e materiais** Aplicar plano I01 e custo I02. Sem texturas animadas por célula. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Obrigatória prova da ficha G.

**Android** Testar na biblioteca e editor Android.

**WebAssembly** Usar Kotlin gerado, aliases e ficha funcional. Não representar fallback como live.

**Testes obrigatórios** executar comandos do plano P0 P1 conforme família P2 P3 · não perder aliases, semântica ou acessibilidade dos demais.

**Evidências exigidas** Prova da ficha e fixtures vizinhas nas duas plataformas com variante identificada. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** não perder aliases, semântica ou acessibilidade dos demais. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Retirar só o novo registro ou variante e restaurar rota anterior sem apagar histórico.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** I10. Se bloqueada, aplicar a ordem do roadmap.

## Tarefa I10 — Fechar evidências e transferência

**Prioridade** P0

**Dependências** cada entrega anterior para revisão incremental, todas para encerramento

**Objetivo** Fechar evidências e transferência.

**Problema que resolve** Atribuição de métricas à tela ou revisão errada.

**Estado atual do código** O benchmark atual aponta ao catálogo. Maturidade Web, física e visual são dimensões distintas.

**Decisão arquitetural já tomada** KEEP.

**Justificativa da decisão** validar exatamente a rota alterada e distinguir prova de despacho, desenho e aceitação.

**Código externo de referência** [H · GlassRenderBudget.kt](https://github.com/chrisbanes/haze/blob/d90493dd38a39d32af1fc7e74c50b23cd36e5cbd/haze-glass/src/commonMain/kotlin/dev/chrisbanes/haze/glass/GlassRenderBudget.kt) · https://github.com/chrisbanes/haze · `d90493dd38a39d32af1fc7e74c50b23cd36e5cbd` · `haze-glass/src/commonMain/kotlin/dev/chrisbanes/haze/glass/GlassRenderBudget.kt` · fitsGlassLayerBudget · Chris Banes e contribuintes · Apache-2.0. Consulta conceitual. Aplicar exceções do registro de procedência.

**Arquivos do NOUS a modificar** somente se o procedimento exigir, com revisão antes de editar.

- `tools/test_reference_shaders.py`
- `tools/test_reference_keyboard.py`
- `tools/test_reference_navigation.py`
- `tools/test_prepare_reference_web.py`

**Arquivos a criar** Nenhum obrigatório. Estender os arquivos existentes.

**Implementações a preservar** O benchmark atual aponta ao catálogo. Maturidade Web, física e visual são dimensões distintas. Manter o caso A com os símbolos da matriz.

**Implementações a substituir ou remover** Nenhuma de produção. Corrigir alegações desatualizadas.

**Dependências externas** nenhuma nova. Manter dev.chrisbanes.haze:haze e haze-glass 2.2.0, Compose e versões do registro de procedência. Nenhum import do comparador.

**Contrato técnico** Registro P5, chave única tarefa × SHA × cenário × perfil × backend. Sem promover por build.

**Algoritmo** · **Sequência de execução**

1. Reconciliar os artefatos oficiais e o SHA do diff. Verificar o APK correto e o site efetivamente servido.
2. Rodar somente matriz faltante ou afetada. Inspecionar regressões de pressão, transparência, RTL, 200%, foco e interrupção.
3. Comparar Perfetto e memória em hardware disponível. Registrar pendência específica quando ausente.
4. Conferir licenças, ABI, catálogo, changelog, links de provas e dependências. Emitir decisão por variante e próxima pendência.

**Parâmetros iniciais** Cinco pares AB/BA e limites de P4. Distinguir constantes observadas dos ensaios B conforme arquitetura.

**Direção visual** Comparar em tamanho real com e sem marca e em escala de cinza.

**Comportamento interativo** Percorrer casos reais de toque, teclado, leitor e restauração. Em repouso nenhuma animação residual. Pressão não confirma. Seleção segue estado aceito. Foco independente da máscara, disabled inerte, cancelar limpa intenção e reversão parte da posição corrente.

**Animação** Vídeo em tempo real separado do trace. Aplicar redução sem atraso.

**Shaders e materiais** Confirmar fallback de programa, host e orçamento. Usar o contrato de recursos da arquitetura.

**Acessibilidade** P3, alvos ≥48 dp, ação semântica única, foco e estado anunciados. Separar leitor humano de teste de semântica.

**Android** Usar o pacote correto de P4.

**WebAssembly** Executar P2, comparar comportamento e publicar somente pelo fluxo existente.

**Testes obrigatórios** executar comandos do plano P0–P5 aplicáveis · sem evidência fabricada, falha aberta ou promoção não autorizada.

**Evidências exigidas** Dossiê P5 e tabela de desvios com efeitos confirmados e não medidos. Identificar SHA e estado pelo registro P5.

**Critérios de aceite** sem evidência fabricada, falha aberta ou promoção não autorizada. Cumprir os limites de P3 e P4 quando aplicáveis. Sem aprovação humana inferida.

**Condições de rejeição** violação do contrato, regressão no caso A, telemetria incorreta, efeito duplicado ou falha no teste específico. Ausência de hardware deixa a prova pendente.

**Rollback** Manter último padrão aprovado. Reabrir somente o ID afetado, preservar bloqueios.

**Documentação a atualizar** docs/NOUS-INTEGRATION-ROADMAP.md, docs/ORGANIC-SPATIAL-TODO.md, docs/ORGANIC-SPATIAL-HANDOFF.md e CHANGELOG.md. Para componente alterado atualizar ficha docs/NOUS-M3.md, reference/web-components.json e reference/maturity.json nos critérios afetados segundo docs/COMPONENT-MATURITY.md.

**Próxima tarefa após validação** retomar a primeira pendência de integração ou fechar conforme AGENTS.md. Se bloqueada, aplicar a ordem do roadmap.

## I09 · Localização adicional por família

Adicionar aos caminhos de I09 os arquivos canônicos da linha abaixo, a ficha e o teste do editor afetado. Se faltar API, criar primeiramente composição interna no arquivo indicado. Não criar funções só para completar uma tabela. A coluna de prova da matriz da auditoria e a ficha G constituem o algoritmo específico de cada subrodada.

| ID | Caminhos no NOUS | Base | Resultado verificável |
|---|---|---|---|
| G01 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt` | I04 A/Buttons | Partilhar pressão local de G02, testar junção central sem deslocar vizinhos. |
| G02 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt` | I07 A/Buttons | Comparar pressão direcional e Satin no mesmo rótulo. Impedir duplo envio em espera. |
| G03 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt` | I04 A/Buttons | Compor G05 e legenda. Cortar revelação pelo eixo do ícone e testar rótulo longo. |
| G04 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt` | I06 A/MorphButton | Ancorar painel ao FAB via G27. Fechar no segundo toque e devolver foco. |
| G05 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt` | I04 A/Buttons | Ligar elevação a uma face mineral. Testar IME e snackbar sem colisão. |
| G06 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt` | I04 A/Surfaces | Separar área 48 dp e máscara, não deslocar símbolo. Cobrir hover e foco. |
| G07 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt` | I04 A/Tabs | Manter salto não adjacente da R97 e gate RGB de Lidos. Conferir pilha com 200%. |
| G08 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousActions.kt` | I06 A/Overlays | Separar duas ações na mesma face e alinhar popup pela metade correta. |
| G09 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt` | I06 A/Overlays | Usar semântica de calendário Compose, período único e seleção de faixa. Testar mudança de mês e localidade. |
| G10 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt` | I07 A/Controls | Compartilhar numerais do dial. Alternar teclado e mostrador sem perder hora 12/24. |
| G11 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousFeedback.kt` | I04 A/Loader | Usar LoadingIndicator da versão disponível apenas onde compatível. Sinal estático e anúncio em redução. |
| G12 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousFeedback.kt` | I04 A/Loader | Manter escala linear, 0 e 100% exatos. Evitar arredondar a medida por efeito. |
| G13 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousNavigation.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt` | I08 A/Tabs | Unificar encaixe do Sample e barra. Validar 1→3 sem iluminar 2. |
| G14 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt` | I08 A/Overlays | Criar drawer modal/permanente com lista de destinos única e restauração de foco. |
| G15 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt` | I08 M/GlassNavigationRail | Renderizar G13 em eixo vertical. Testar pouca altura com teclado. |
| G16 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialPatterns.kt` | I06 U/BottomSheet | Consolidar detentes. Preservar altura ao abrir teclado e cancelar arrasto. |
| G17 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt` | I06 A/Overlays | Reutilizar estado da folha lateral, inverter lado em RTL e remover scrim quando fixa. |
| G18 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt` | I08 A/Buttons | Um título acessível durante recolhimento, sem filtro no texto. |
| G19 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt` | I04 A/Surfaces | Pigmento simples. Anunciar mudança de contagem uma vez e testar 99+. |
| G20 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt` | I04 A/Surfaces | Uma face por item acionável. Expandir sem mover primeiro parágrafo. |
| G21 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt` | I08 A/Tabs | Usar pager Compose com chave estável e foco por item. Interromper arrasto sem autoplay. |
| G22 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt` | I05 A/Pages | Provar três estados incluindo indeterminado, um evento por linha. |
| G23 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt` | I04 A/Buttons | Preservar marca e remoção por teclado. Mover foco ao próximo chip válido. |
| G24 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousFeedback.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt` | I06 A/Overlays | Diálogo sólido com uma barreira e foco modal. Não duplicar decisão de permissão. |
| G25 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousDivider.kt` | I01 F/auditoria | Preservar candidato horizontal/vertical. Conferir 1 px físico, inset lógico e densidade fracionária. |
| G26 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt` | I04 A/Overlays | Linha como único alvo quando ação é única. Testar reciclagem e switches sem dois pulsos. |
| G27 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousSurfaces.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt` | I06 A/LiquidMorph | Preservar Popup R129 e menu inline. Provar sombra, cantos e foco sem transporte de janela. |
| G28 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt` | I05 A/Pages | Manter seleção exclusiva. Marcar localmente e testar setas sem clique duplicado. |
| G29 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt` | I03 A/Overlays | Busca em papel, resultados sem lente. Descartar resposta atrasada, preservar seleção IME. |
| G30 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialControls.kt` | I07 A/Controls | Manter coroa R124 sem arco. Provar passo decimal, faixa coincidente, RTL e teclado. |
| G31 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousFeedback.kt` | I06 A/Overlays | Fila opaca com desfazer idempotente. Impedir que duas mensagens roubem foco. |
| G32 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt` | I07 A/Controls | Preservar M02 versus R120, toque na margem e cancelamento. Não promover relevo. |
| G33 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousNavigation.kt` | I08 A/Tabs | Compartilhar índice lógico com pager e seta. Sublinhado segue fração direta apenas em arrasto. |
| G34 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousExtraInputs.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialControls.kt` | I03 A/Overlays | Rebaixo estático. Manter composição de texto e senha fora de toda amostragem. |
| G35 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousAdvancedNavigation.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousNavigation.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousStatusComponents.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialNavigation.kt` | I08 A/Buttons | Reusar ações, ordem e overflow. Desligar óptica se o conteúdo for incerto. |
| G36 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/components/NousMoreComponents.kt` | I06 A/Overlays | Rótulo sólido com Escape e alternativa ao long press. Não cobrir âncora. |
| G37 | `designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousAdaptiveScaffold.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt`<br>`designsystem/src/main/java/com/felipeserver/nous/designsystem/spatial/SpatialPatterns.kt` | I01 A/Backdrops | Distribuir insets e host uma vez. Testar rotação com campo aberto e painel. |
