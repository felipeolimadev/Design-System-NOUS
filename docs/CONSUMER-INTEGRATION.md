# NOUS Design System — contrato de integração dos aplicativos consumidores

**Vigência:** 15/12/2026. **Fonte normativa:** branch `main` deste repositório.

## Fonte única

- A única fonte oficial de código e decisões do NOUS Design System é `felipeolimadev/Design-System-NOUS`, branch `main`.
- A main contém a fundação Artefact Foundation. Organic Spatial foi descontinuado; sua branch foi removida e seu histórico permanece apenas na tag `archive/organic-spatial-2026-12-15`.
- `experiment/artefact-foundation` é uma branch transitória de origem/histórico, não uma fonte normativa nem um destino para novos commits de integração. Não criar branches sem autorização expressa do proprietário.
- Antes de trabalho de UI, ler o `AGENTS.md`, `README.md`, `docs/ARTEFACT-PORT.md`, `docs/ROADMAP.md` e as APIs reais de `:designsystem` e `:backdrop`. O `:catalog` é a demonstração interna de componentes e laboratórios; o `:sample` é o consumidor independente de integração Maven. Não referenciar documentos antigos inexistentes como `docs/DESIGN.md`, `COMPONENTS.md`, `INTEGRATION.md`, `COMPONENT-CONTRIBUTION.md`, `CONSUMER-AGENTS.md` ou `VALIDATION.md`.

## Distribuição e coordenadas

A biblioteca é distribuída exclusivamente como artefatos Maven imutáveis no GitHub Packages privado deste repositório:

- `com.nous:designsystem:<versão-exata>`
- `com.nous:backdrop:<mesma-versão>` (dependência transitiva da biblioteca; declarar diretamente somente se o consumidor realmente usar sua API pública).
- Maven: `https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS`.
- Versão publicada de referência na promoção: `0.1.0-artefact.13`, publicada com sucesso no run `49580875975`, a partir do commit `097158f0967d7538a4457887cf110f4d040b15c9`. A publicação ocorreu antes da promoção, na antiga branch `experiment/artefact-foundation`; o commit e o código publicado foram incorporados sem alterações nos módulos `designsystem` e `backdrop` à história oficial de `main` (promoção `065d848`). O campo de branch do run é proveniência histórica, não autorização para continuar desenvolvendo naquela branch.
- A versão .13 é uma baseline publicada e imutável, não uma promessa de que todo aplicativo já foi migrado ou de que a biblioteca está aprovada como release estável. Verificar a proveniência e os POMs de ambos os módulos antes de consumir.

## Política de pin e atualização

1. Fixar uma versão Maven exata e imutável. Nunca usar versão dinâmica, snapshot não validado, dependência direta de branch Git, checkout local, `includeBuild`, `mavenLocal()`, AAR/JAR manual ou cópia de fontes.
2. Registrar em `gradle/nous-design-system.lock.json` a versão, o SHA de origem presente em `main`, SHA do run de publicação, ID/attempt do run e proveniência da publicação. Verificar que o SHA de origem é ancestral de `main`, que a publicação terminou com sucesso e que os artefatos `designsystem` e `backdrop` têm versões/POMs correspondentes e a árvore de código esperada.
3. Atualizar o pin somente em uma tarefa explícita de integração/atualização do aplicativo, após a publicação bem-sucedida e a validação do consumidor. Não avançar pins automaticamente quando a main ou o Maven mudarem.
4. Commits somente documentais/Pages na main não exigem uma nova publicação Maven se a árvore dos módulos de código permanecer idêntica. Não republicar coordenadas Maven imutáveis.
5. Se a publicação estiver pendente, falhar ou não puder ser autenticada/verificada, bloquear o build que depende da nova versão. Não usar cache antigo ou fallback local silencioso.

## Consumidores existentes e migração

- O grupo antigo `com.felipeserver.nous:designsystem` pertence à geração anterior do Design System. Trate pins e código que ainda o utilizam como legado até uma migração explícita e testada.
- Não trocar coordenadas, imports, componentes, APIs, minSdk ou layouts de um aplicativo apenas para atualizar esta documentação. A migração é por aplicativo e por etapas, preservando IDs de pacote, assinatura, dados locais, persistência e comportamento.
- Para novas integrações e migrações aprovadas, usar `com.nous:designsystem` da main, com minSdk declarado pela biblioteca (atualmente 29). Não elevar ou reduzir o minSdk do consumidor sem avaliar seus próprios requisitos.
- Componentes e tokens genéricos pertencem ao Design System; navegação, estado de domínio, armazenamento, integrações de plataforma e composições exclusivas permanecem no aplicativo. Não recriar componentes compartilhados localmente nem portar telas de domínio do upstream para a biblioteca.

## CI dos consumidores

- A publicação do Design System nunca deve disparar builds, migrações ou atualização de pins nos aplicativos.
- Pins são atualizados manualmente, de forma deliberada, em cada consumidor. Builds do aplicativo continuam seguindo seus próprios gatilhos de alterações relevantes e/ou `workflow_dispatch`, conforme a política já aprovada para aquele repositório.
- Para CI, fornecer credenciais de leitura autorizadas do repositório privado e de GitHub Packages por secrets; nunca registrar tokens. Usar `NOUS_PACKAGES_USER` e `NOUS_PACKAGES_TOKEN` quando exigidos pelo consumidor. Nunca usar ou expor credenciais de escrita para simples consumo.
- Preservar os contratos próprios de assinatura, publicação, IDs, armazenamento e dados de cada app. Distinguir sincronização do pin, compilação, testes, APK publicado, instalação e validação física.

## Checklist de integração

- [ ] Ler o código e catálogo da main, não uma branch experimental.
- [ ] Conferir versão exata, run de publicação, SHA ancestral e POMs pareados.
- [ ] Fixar/registrar o pin; nunca usar dependência dinâmica ou local.
- [ ] Confirmar credenciais privadas de leitura no ambiente de build.
- [ ] Migrar uma tela/família por vez, mantendo estado e lógica de produto.
- [ ] Executar testes, lint, build e validações visuais/device aplicáveis.
- [ ] Não criar gatilho de build cruzado nem avançar pins automaticamente.
- [ ] Registrar evidências e pendências sem declarar aprovação física não realizada.

## Aparência opcional dos componentes contextuais (.14)

`GlassComponentAppearance` permite que um consumidor forneça estilos tipográficos (body, bodyStrong, headline, title, label, eyebrow), shape de campo e ações de diálogo, scrim e limite de linhas via `LocalGlassComponentAppearance`. Cada propriedade é opcional (null = comportamento anterior). Forneça acima de `GlassStage` para que os overlays portados herdem os valores. Continue usando `LocalClearColors`, `LocalPdfColors`, `LocalOverlayMaterial`, `MaterialTheme` e os parâmetros explícitos de cor. Não copie o renderer. Exemplo interativo no catálogo, Controls > Consumer appearance override. Validação visual e aprovação física permanecem distintas dos testes JVM/publicação. Nenhum consumidor é atualizado automaticamente.

## Performance Engineering
A frente R3/R4 está especificada em [PERFORMANCE-ENGINEERING.md](PERFORMANCE-ENGINEERING.md). Telemetria adicional é opt-in, mantém schema 2; não trocar pins, perfis, defaults ou identidade por iniciativa do DS. Após validação, handoff deve especificar compatibilidade, uso, métricas, limitações e requisitos de migração. Nenhum build cruzado.


## Consumidor de referência independente — :sample

A partir de 17/12/2026, `:sample` é o consumidor de integração de referência do repositório. Ele é um módulo Android separado de `:catalog` e resolve exclusivamente a coordenada Maven imutável `com.nous:designsystem:0.1.0-artefact.52` do GitHub Packages; `com.nous:backdrop:0.1.0-artefact.52` é transitivo e pareado. O módulo não pode usar `project(":designsystem")`, `project(":backdrop")`, `includeBuild`, fontes internas, `mavenLocal` ou dependências dinâmicas. A versão deve permanecer exata até uma rodada deliberada de atualização do consumidor, após novo par Maven publicado e verificado.

O workflow `NOUS Sample Consumer` é acionado por `workflow_dispatch` após `NOUS Library Package` concluir com sucesso na main; o operador informa o ID exato do run publicado. O gate verifica que o run informado pertence ao workflow de publicação, concluiu com sucesso e veio da main. Em seguida, faz checkout da main atual com histórico completo e exige que o SHA que publicou o par Maven seja ancestral do SHA usado para compilar o Sample. Assim, correções exclusivas do consumidor podem ser validadas sem republicar coordenadas Maven imutáveis, enquanto a proveniência da biblioteca continua verificável. O workflow resolve o Maven com credencial de leitura, compila/testa o consumidor, assina com a chave unificada e publica um prerelease separado. A proveniência registra separadamente a versão Maven, run/SHA de publicação do pacote, SHA de código do Sample, run de build, assinatura e digest do APK. A publicação não altera pins dos aplicativos reais, não dispara builds cruzados e não representa aprovação estável.
