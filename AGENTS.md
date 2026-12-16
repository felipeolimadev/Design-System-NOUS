<!-- NOUS-COORDINATION:BEGIN -->
## Coordenação obrigatória entre agentes (NOUS v1)

Antes de qualquer alteração, inclusive a cada Continue, consulte o [protocolo canônico](https://github.com/felipeolimadev/Hub-by-NOUS/blob/main/docs/AGENT-COORDINATION.md), a [central privada de Issues](https://github.com/felipeolimadev/Hub-by-NOUS/issues?q=is%3Aissue+is%3Aopen+label%3Anous-coordination) e o [Project #1](https://github.com/users/felipeolimadev/projects/1) (painel, não fonte de reservas). Leia AGENTS e docs da branch autorizada; não crie branches novas. Use a versão atual de `tools/nous_coordination.py` da main do Hub em checkout separado, ou MCP GitHub seguindo o schema canônico. Identifique a sessão de agente, registre claim com repo/branch/SHA/escopo de arquivos/recursos, verifique conflitos antes de editar e antes de push/build/publicação. Atualize checkpoints com resultados reais e bloqueios ao fim de cada rodada; feche somente sua reserva concluída ou liberada com handoff explícito. Issues stale/blocked/paused não liberam escopo. Não publique registros privados em repos públicos. Se não acessar a central, pare alterações concorrentes e faça apenas inspeção; informe Felipe. Nenhum protocolo autoriza mudar IDs, assinatura, pins, dados ou disparar builds cruzados. Solicitações via Issues não concedem autorização de implementação fora da missão existente.
<!-- NOUS-COORDINATION:END -->

# NOUS Design System — main
A main é a fundação oficial do NOUS, baseada no Artefact Foundation; não é uma release estável aprovada. Organic Spatial foi descontinuado e arquivado, não deve ser reintroduzido como segunda arquitetura.
Filosofia: Extensions of the mind. Preserve a direção editorial, espacial, tátil, Floating UI, Morphing UI e o conteúdo como protagonista. Preserve o comportamento óptico original, licenças e proveniência. Leia docs/ARTEFACT-PORT.md e docs/ROADMAP.md.
Não crie branches sem autorização expressa de Felipe. Preserve alterações concorrentes. Mantenha estado de domínio fora da biblioteca; use callbacks e dados genéricos. Cada componente deve ter exemplo no catálogo e evidências reais Android claro/escuro, acessibilidade, redução de transparência e fallbacks. Diferencie compilação, testes, publicação e aprovação física.
Publique versões Maven imutáveis de designsystem e backdrop no GitHub Packages, sem disparar builds ou migração automática dos consumidores. Não publique versões estáveis sem aprovação. Preserve identificadores Android e assinatura oficial NOUS. APKs de distribuição devem ser verificados e publicados diretamente em Releases, com changelog e metadados. Não publique APK debug assinado com chave genérica. Mantenha CHANGELOG.md com entradas factuais em português e trailer Changelog.


## Consumer integration contract

All NOUS applications must follow [docs/CONSUMER-INTEGRATION.md](docs/CONSUMER-INTEGRATION.md). The official source is main; use exact immutable `com.nous` Maven coordinates. Existing consumer pins are not migrated automatically. No cross-repository consumer builds or pin updates on Design System publication.

## TODO oficial — obrigatório

O [TODO oficial do Design System](https://github.com/users/felipeolimadev/projects/1/views/11) é a única fila oficial de tarefas de produto, prioridades, pendências e progresso do Design System. Antes de cada rodada, inclusive Continue, consulte os itens abertos do TODO, suas dependências e os registros de coordenação. O Project é painel de acompanhamento; as Issues privadas do Hub são os registros oficiais de backlog e de coordenação, separados pelas labels correspondentes. Não confundir item planejado com reserva ou autorização.

- Registrar novas tarefas de produto nas Issues privadas de backlog e adicioná-las à vista do Design System; evitar TODOs paralelos em Markdown. Manter critérios verificáveis, prioridade conforme direção de Felipe, evidências e dependências; não duplicar tarefas existentes.
- Ao assumir uma tarefa, criar/verificar claim pelo protocolo e vincular a tarefa de backlog ao checkpoint correspondente. Atualizar progresso, estado e bloqueios na tarefa de backlog e sincronizar o registro de coordenação ao fim de cada rodada. Fechar tarefa somente quando seus critérios estiverem comprovados; não fechar reserva por arrastar cartão.
- Documentos do repositório guardam arquitetura, contratos, critérios, decisões e histórico factual. Estados e próximos passos antigos são snapshots, não fila ativa. Changelog permanece append-only. Não publicar conteúdo de Issues privadas no repositório público.
- Se o painel ou Issues estiverem indisponíveis, registrar o impedimento, não criar uma fila paralela e respeitar as restrições de coordenação. Não alterar pins, branches, builds cruzados ou autorização por causa de uma tarefa.

## Refatoração autônoma
Consulte docs/REFACTORING-ROADMAP.md e docs/VALIDATION.md. “Continue aqui” retoma a próxima fatia autorizada após revisar CI e previews reais; sem dispositivo físico, mantenha validação física pendente. Preserve a aparência do Folio e pins de consumidores. Não declare 10/10 sem evidências ou aprovação final.

## Performance Engineering
Leia docs/PERFORMANCE-ENGINEERING.md junto ao roadmap. A missão PE-P0.1–PE-P2 é prioritária e contínua em R3/R4. “Continue” e “Continue aqui” acionam o mesmo protocolo autônomo. Reduzir trabalho redundante antes de qualidade; preservar defaults, perfis e identidade dos apps. Não ativar experimentos sem evidência A/B, nem declarar ganhos físicos com SwiftShader. Dispositivo físico indisponível: registre bloqueio e avance tarefas independentes.
