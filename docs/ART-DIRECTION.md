# NOUS — direção artística normativa

**Vigência:** 16/12/2026. Direção aprovada por Felipe após auditoria física do catálogo 89.1. Aplicável à main Artefact Foundation. Este contrato orienta as tarefas do TODO oficial; não constitui backlog paralelo.

## Objetivo e evidência

Transformar a fundação tecnológica Artefact em uma família visual reconhecível como NOUS: editorial, espacial, tátil, premium, contextual e orientada ao conteúdo. A prioridade desta etapa é o acabamento dos componentes existentes, não aumentar o inventário. Preservar engenharia, licenças, APIs, comportamento, acessibilidade, desempenho e os temas dos consumidores.

Baseline física: catálogo 89.1 (89001), build 49851883327, SHA 62b803814133947c6d9b08df829049fdeef2b2d1, auditoria #98 da central. Índice e Controls inspecionados em claro/escuro; Cards, Bars, Style e Motion Feedback em estados selecionados. Achados abaixo são observações visuais, não medições quantitativas. Confirmação do feedback removeu o cartão; fluidez/duração da onda, FPS, todos os estados e contraste medido não foram comprovados. HEAD posterior 3518de7 inclui candidato R6 de Motion Feedback; não atribuir automaticamente a ele os resultados da 89.1.

## Gramática visual compartilhada

- Editorial: tipografia legível e hierárquica; superfícies de conteúdo predominantemente sólidas. Uma família tipográfica de interface coerente, pesos e escalas por papel; fontes expressivas apenas em contexto editorial intencional, não arbitrariamente por componente.
- Spatial: vidro em controles flutuantes, navegação contextual e overlays quando a profundidade é útil. Evitar plástico preto uniforme, branco estourado, reflexos gratuitos, contornos duplicados e blur indiscriminado.
- Tátil: instrumentos com precisão, pista/indicador distinguíveis, estados claros, iluminação direcional sutil, resposta de pressão e háptica existente. Não confundir profundidade com sombras pesadas.
- Motion: transições com continuidade geométrica, interrupção e reversão previsíveis; feedback luminoso localizado. Beam e Wave comunicam atividade e resultado, não decoração permanente. Reduced motion e reduced transparency são caminhos de primeira classe.
- Semântica: cor, shape, espaçamento, material, tipografia e seleção devem resolver papéis configuráveis; parâmetros explícitos prevalecem. Reutilizar os contratos Foundation já existentes e estendê-los genericamente onde faltarem. Não criar um motor novo, segunda arquitetura ou cópias locais por aplicativo. Componentes compostos de domínio só permanecem na fundação quando houver reutilização/valor claro e devem ser construídos sobre as mesmas primitivas.
- Referência editorial inicial do catálogo: canvas claro #F0EEE9, superfície #FAF9F6, tinta #233039, acento #3D6577, canvas escuro #1B2228. Usar os papéis existentes de CatalogEditorialPalette e complementar estados necessários. Não converter todos os produtos para essa paleta; cor expressiva, por exemplo em conteúdo, pode permanecer quando houver propósito e contraste. Não alterar defaults legados silenciosamente.
- Layout: ritmo consistente, agrupamentos funcionais, zonas de toque adequadas, raios proporcionais à geometria e escala adaptável ao conteúdo. Evitar caixas aninhadas e excesso de cápsulas. Ícones coerentes e semanticamente identificáveis.

## Contratos de acabamento por família

**Controls e overlays (#31):** thumb não pode desaparecer no tema claro; distinguir pista ativa/inativa, foco, pressionado, desabilitado e erro. Refinar botões neutros/primários, chips, toggle, radio, tick, abas e instrumentos com a mesma gramática. Campo de texto com uma superfície coerente, sem moldura redundante. Diálogos, sheets e toasts herdam tema/material/ação do escopo; eliminar roxo/azul upstream involuntário. Preservar gesto, callbacks e contratos; testar fonte ampliada e interação.

**Cards (#32):** substituir a mistura arbitrária de fontes pixel/serif/sans e cores saturadas do checklist, notas, coleção, stack e voz por papéis consistentes. Conteúdo é protagonista; geometria, profundidade, tipografia, contraste e estados devem compartilhar linguagem, não necessariamente cor idêntica. Usar a diversidade funcional dos cards como identidade, não decoração. Preservar ilustração quando intencional, dados, seleção e ações. Não importar domínio PDF.

**Bars (#33):** corrigir truncamento de títulos curtos (Sample observado), distribuição e priorização de ações; avaliar largura reduzida, texto ampliado e RTL. Preservar Floating UI, dock e morph; corrigir contraste de busca/ícones/seleção e evitar azul upstream involuntário. Refinar geometria, iluminação, densidade, overflow e continuidade; não reduzir área de toque para acomodar ações.

**Catálogo/Style (#34):** `:catalog` permanece como único catálogo interno de espécimes e laboratórios; `:sample` é o consumidor Maven independente, não um segundo catálogo. Índice pesquisável, famílias, espécimes isolados, All specimens e laboratórios separados. Propagar tema e preferências relevantes para todos os labs/portais, inclusive retorno e restauração. Corrigir inconsistência de idiomas e configurações de fundo que não têm efeito na demonstração; oferecer fundo controlado para observar refração. Ícones semânticos, contagens que excluem ações de navegação, pequenos previews nativos com propósito e busca identificável. Não substituir o índice por um mosaico confuso ou renderizações falsas; manter intents de diagnóstico.

**Foundation (#35):** fechar lacunas semânticas de tema/estado/material para sustentar todas as famílias; duas fixtures visuais distintas comprovam personalização real. Preservar ABI, parâmetros explícitos, comportamento sem opt-in e identidade dos apps. Não importar cores ou estilos de domínio para a biblioteca.

**Óptica e motion (#30/#42/#43/#45):** preservar os experimentos e gates existentes. Refinar feixe, onda, sombras/iluminação e morph de acordo com papel e fundo; confirmar continuidade, fallback e consumo. Não considerar R6 aprovado pela observação da build 89.1. Não promover qualidade/perfis experimentais sem evidência física.

## Ordem de execução e gate de qualidade

A fila oficial é exclusivamente GitHub Projects. Prioridade imediata: defeitos visuais de legibilidade, truncamento e propagação de tema (#31/#33/#34), junto aos P0 de acessibilidade, desempenho e confiabilidade existentes. Sem rebaixar segurança ou gates técnicos. Resolver lacunas Foundation conforme necessidade de cada fatia; depois consolidar Cards e acabamento das demais famílias. Expansão de inventário e Reference Web não devem desviar o foco da coesão; avançar trabalho independente quando bloqueado.

Para cada fatia: identificar baseline e APIs reais; registrar proposta e escopo; implementar opt-in no catálogo/fixture primeiro; testar estados e compatibilidade legada; compilar; capturar e inspecionar Android real claro/escuro antes de publicar candidato como catálogo oficial; corrigir defeitos observados antes de ampliar. Validar fundos sólido/complexo, foco, erro, desabilitado, seleção, teclado, toque, RTL, fonte ampliada e reduced motion/transparency conforme aplicabilidade. Contraste de texto normal >=4.5:1, grande >=3:1 e elementos não textuais necessários >=3:1 nos estados aplicáveis; medir superfícies compostas, não apenas tokens. Alvo de toque recomendado >=48dp. Não confundir screenshots com testes de interação ou desempenho.

Evidência por família: SHA, versão, ambiente, capturas comparáveis antes/depois, resultados de testes, estado visual e limitações. Hardware necessário para desempenho e movimento real; emulador não comprova FPS físico. Não regravar goldens para ocultar regressão. Não atribuir nota global ou maturidade sem matriz de critérios. Aceite artístico final e release estável cabem a Felipe.

Sem mudança automática de pin, builds cruzados, assinaturas, dados ou aparência dos consumidores. As decisões artísticas aprovadas devem ser introduzidas por APIs genéricas e migrações deliberadas por aplicativo, preservando suas identidades.

## Marcação de acabamento no Sample — solicitação de Felipe

Cada espécime cujo acabamento visual foi concluído e revisado em capturas reais claro/escuro deve receber a marca discreta "Refined" (check + texto), no índice da família, resultados de busca, página individual e All specimens. A fonte única é catalogRefinementEvidence em CatalogNavigation.kt, por ID estável e run de evidência. Não herdar marca por família, não marcar itens pendentes ou com regressão observada. Atualizar ou retirar a marca na mesma rodada que concluir a revisão ou identificar regressão. A marca indica conclusão da fatia de acabamento visual demonstrada, não certificação integral de todos os estados, acessibilidade, desempenho físico, maturidade ou aprovação final de Felipe. Manter a legenda no índice e os nomes de navegação intactos.

## Direção motion — revisão solicitada por Felipe

Prioridade artística explícita: abandonar a sensação cartunesca de elástico, gelatina, squash/stretch excessivo, pop e oscilações ornamentais. Preservar Spatial/Floating/Morphing UI, continuidade da superfície, origem/destino e resposta física sob o gesto. A animação deve tornar uma mudança de estado compreensível, não competir com o conteúdo. Em superfícies funcionais, usar assentamento crítico ou curvas monotônicas com chegada precisa; elasticidade somente sutil, localizada e justificada. Nunca animar alpha com overshoot. Preferir transições breves com desaceleração natural, sem pausas artificiais nem texto duplicado, sem atrasar a ação além do necessário. Reduced motion, interrupção, reversão, cancelamento, toque/teclado e lifecycle têm precedência.

Referência funcional de produto: cartão de salvamento do Folio (ShareOverlayActivity.kt, main d3e77c3): feedback External, card→cápsula ancorada em BottomCenter, morph de 320ms, slots vinculados ao estado de origem, confirmação após assentamento, fila distinguível de sucesso e restauração sem replay. Não copiar cores ou domínio do Folio para a biblioteca. Beam comunica trabalho, não enfeite contínuo; Wave confirma resultado, não impede a leitura. A referência é funcional e direção artística, não aprovação integral da óptica atual. Preservar a possibilidade de identidade distinta de Hub, Orbit, Lens e Folio.

Validar A/B com Legacy e Precise em menus morphing, ambos temas, material óptico/sólido, abertura, seleção, Back, interrupção, reversão e redução de movimento. Capturas temporais ou vídeo físico devem demonstrar ausência de oscilações perceptíveis, continuidade, legibilidade e fluidez; parâmetros de mola não bastam como prova. Não migrar defaults/pins de consumidores sem evidência e decisão deliberada. Marcar Refined somente após inspeção real.

## Padronização e adaptação por produto — decisão de 17/12/2026

Felipe determinou explicitamente que os componentes sejam padronizados e que variações sejam criadas somente quando realmente necessárias. Esta regra complementa a gramática visual aprovada acima e passa a ser obrigatória:

- Uma única implementação/contrato para Button, Chip, TextField, Selection, Card, Row, Navigation, Surface, Overlay e Feedback em todos os produtos.
- A anatomia, geometria, estados, semântica, acessibilidade, área de toque, comportamento e motion tokens são compartilhados.
- Variantes representam diferenças semânticas/interativas reais; não são cópias para Hub, Orbit, Lens, Folio ou Updates. Cor, fonte e material são resolvidos por tokens/perfil.
- Cada produto adapta a experiência com `NousProductProfile` e composição, preservando as identidades aprovadas: Hub editorial funcional; Orbit spatial contextual; Lens tátil instrumental; Folio editorial imersivo; Updates utilitário e preciso.
- Não alterar a família de ícones, geometria compartilhada ou contratos básicos por produto. Papéis tipográficos podem mapear famílias aprovadas, sem criar estilos arbitrários por card.
- Preservar a qualidade óptica aprovada. Não reduzir refração, blur, profundidade, iluminação, dispersão cromática, translucidez ou comportamento físico para mascarar performance; otimizar o motor e comprovar mudanças com medição/A-B.
- A direção de motion aprovada é precisa e não cartunesca: comparar Legacy/Bouncy com Precise, preservar continuidade e física do gesto, e promover defaults somente após evidência temporal/visual e aprovação.

A especificação técnica e o inventário de cada componente estão em [ADAPTIVE-DESIGN-SYSTEM.md](ADAPTIVE-DESIGN-SYSTEM.md) e [COMPONENT-INVENTORY.md](COMPONENT-INVENTORY.md).


## Master Visual Reference v2.0 — decisão de 17/12/2026

A prancha `docs/assets/nous-master-reference-v2.png`, especificada em [`MASTER-REFERENCE.md`](MASTER-REFERENCE.md), passa a ser a referência visual mestra do NOUS. Todos os elementos implementados devem seguir sua gramática visual: família de componentes padronizada, hierarquia editorial, materiais diferenciados, geometria disciplinada, estados completos, temas claro/escuro e adaptação responsiva. A imagem orienta acabamento e composição, mas não substitui tokens, dimensões, requisitos de acessibilidade ou provas de execução.

**Regra não negociável de navegação:** a Navigation Dock/tabbar principal permanece flutuante sobre o conteúdo em todos os layouts; nunca fica presa à borda inferior como barra full-width. A Navigation Dock contém destinos; a Action Dock contém ações contextuais e é separada.

**Materiais:** Paper para leitura/conteúdo; Mineral para estrutura e cards; Glass para dock e overlays/contextos; Clay para controles e apoio tátil; Spatial para profundidade/iluminação. Usar cada material com propósito, sem vidro universal.

O asset binário original está incluído e verificado em `docs/assets/nous-master-reference-v2.png` (1536 × 1024 px; 1.675.970 bytes; SHA-256 `879a14212fc5b58cdae23202123f7639def652a78f879752ddf4331f929c976d`). `docs/MASTER-REFERENCE.md` mantém o caminho e hash canônicos. Não reimportar, renomear ou substituir a prancha por thumbnail/captura derivada.
