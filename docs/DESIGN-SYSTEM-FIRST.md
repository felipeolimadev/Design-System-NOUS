# Design System First — decisão do proprietário, 2026-12-11

## Escopo vigente

Concluir o NOUS Design System como biblioteca independente, validada e aprovada, antes de redesenhar ou migrar Hub, Orbit, Folio, Lens ou qualquer outro consumidor. Esta decisão substitui sugestões anteriores de evolução de telas de produtos durante P0–P7, mas preserva a pesquisa, os protótipos, as direções escolhidas e os requisitos técnicos já aprovados. Não constitui aprovação visual final, autorização de release estável ou autorização de migração.

### Dentro do escopo

- **Fundações:** tokens semânticos e DTCG, cor, contraste, tipografia, geometria, spacing, elevação, iconografia, densidade, conteúdo e acessibilidade.
- **Motores:** materiais, acabamento, óptica, fallback, movimento, seleção contínua e feedback tátil; Living Materials transversal; Haze e abstrações existentes.
- **Biblioteca:** componentes primitivos e compostos genéricos, slots, estado controlado, variantes por função e testes de API/ABI.
- **Padrões:** navegação, overlays, composição, list-detail, workspace, leitura, busca, configuração e imersão, com dados sintéticos e sem requisitos de um aplicativo específico.
- **Documentação e laboratório:** catálogo Android, Spatial Sample como playground de componentes, Figma library, exemplos independentes de marca de produto, testes e evidências reproduzíveis.

### Fora do escopo até o gate de prontidão da biblioteca

- Redesign de qualquer tela, fluxo, composer, dock ou shell específico de Hub/Orbit/Folio/Lens; mockups de produtos completos; decisões de navegação, comportamento e lógica de negócio dos consumidores.
- Migrar, editar, disparar builds ou publicar aplicativos consumidores.
- Transformar um layout de demonstração existente em API pública só porque um produto o usa.

Os estudos de produto existentes ficam congelados como fixtures históricas e de regressão. Executar os testes existentes e preservar suas capturas. Correções estritamente necessárias para compatibilidade, acessibilidade ou regressão causada pela biblioteca são permitidas; não usar isso para redesenhar as demos. Os perfis Workspace/Utility/Editorial/Immersive e as dimensões Editorial/Spatial/Tactile são vocabulário da biblioteca, não quatro temas de aplicativos.

## Fases e gates

1. **P0:** finalizar fundações e gramática universal; P0-16 exige aprovação humana. Não avançar features P1–P8 antes de P0; QA necessário a P0 é permitido.
2. **P1–P3:** materiais, componentes e motion reutilizáveis. P4-01–12: arquitetura e padrões genéricos. P5: biblioteca visual editável. P6: playground neutro e mecanismos de validação. P7: QA, compatibilidade e dispositivos.
3. **P8-01 — prontidão do sistema:** gates P0-16, P1-17, P2-40, P3-13, P4-18, P5-15, P6-14, P7-18 e aprovação explícita do proprietário. Nenhuma tarefa de UI específica de produto é pré-requisito desses gates. A conclusão de um gate não autoriza merge/publicação/migração.
4. **Depois de P8-01 e nova autorização do proprietário:** retomar P4-13–17, P5-02, P5-09–12 e P6-05, agora como trabalho de design de produto posterior ao sistema; avaliar necessidade de reaproveitar os estudos, não duplicá-los. P8-02–04 (versão, reconciliação e publicação) mantêm suas autorizações próprias; P8-05–14 continuam migração posterior, separada e incremental.

## Contrato de laboratório

Cada nova fixture deve demonstrar um comportamento reutilizável, usando conteúdo genérico e caller-owned state, sem marca/fluxo de produto. Exemplos: grupos de botões, campo de texto com foco/erro, seleção A/B/C, barra de navegação de destinos fictícios, overlay ancorado, painel ajustável, lista/detalhe, superfície sobre fundo claro/escuro. Comparar mesmo conteúdo em light/dark, tamanhos 320–1200dp quando aplicável, RTL, fonte ampliada, reduced motion/transparency, pressed/focused/selected/disabled/loading/error, toque e fallback. Usar screenshots reais, vídeos e traces conforme necessidade. Captura determinística é evidência artística, não FPS de GPU; não gastar rodadas perseguindo FPS de arquivo sem ganho de validação.

Não há obrigação de refazer agora a navegação do Spatial Sample inteira. Construir uma galeria neutra incremental por famílias, reaproveitar código existente e manter regressões das demos antigas cobertas. Nenhum gate de produto novo.

## Próxima fatia

P0-04: validar perfis, geometria e movimento com espécimes neutros e os testes existentes; revisar #29 quando disponível, corrigir erros de gravação comprovados sem bloquear trabalho independente. P0-05: definir invariantes universais e exemplos neutros de identidade (não refinar telas Hub/Folio). P0-06: foco, contraste composto, fallback e variações minerais propostas. P0-07 e P0-08/10/13 por dependências: tokens, tipografia, geometria, iconografia. Não marcar itens completos sem evidência e aprovação aplicável.

Esta política deve ser lida no início de cada rodada, inclusive a execução autônoma autorizada pelo proprietário. O roadmap mestre mantém os IDs e o histórico.
