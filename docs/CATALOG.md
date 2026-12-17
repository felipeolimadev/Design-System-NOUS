# NOUS Catalog — organização

O repositório mantém duas superfícies Android com responsabilidades distintas: `:catalog` é o catálogo técnico de espécimes e laboratórios, applicationId `com.nous.catalog.artefact`, canal `artefact-catalog-main`; `:sample` é um aplicativo consumidor independente, applicationId `com.nous.sample.artefact`, distribuído no canal `nous-sample-main`. O Sample consome exclusivamente o par Maven imutável `com.nous:designsystem`/`com.nous:backdrop`, nunca `project(:designsystem)`. Ele demonstra cinco experiências representativas e uma galeria compartilhada; não reproduz os cinco aplicativos completos. Organic Spatial, o catálogo anterior e o sample de NOUS-Components são históricos. Preservar tags e código histórico Git; não reativar builds legadas.

## Navegação
O índice editorial inicial separa Controls, Cards, Bars, Style e Laboratories. As famílias de componentes têm índice de espécimes e opção All specimens para comparação. A busca utiliza nomes, descrições, famílias, aliases em português e nomes de APIs, ignora caixa e diacríticos e combina termos. O resultado abre o espécime ou laboratório; Back restaura o índice anterior e a consulta. Style concentra preferências e créditos. Laboratories dá acesso direto às 15 demonstrações existentes, em Foundation (5), Optics (7) e Motion (3).

O catálogo não altera defaults da biblioteca, pins ou identidade dos consumidores. Intents de diagnóstico existentes continuam disponíveis. Testes JVM do índice e revisão real Android em ambos os temas são necessários; a aprovação física e artística continua distinta. A fila de trabalho permanece no TODO oficial.

## Referência artística vigente

Aplicar [ART-DIRECTION.md](ART-DIRECTION.md). A auditoria física #98 da build 89.1 confirmou o índice reorganizado, mas identificou diferenças entre o tema do catálogo e os laboratórios, inconsistência de idioma e de componentes. O índice permanece; melhorar descoberta com previews nativos leves, ícones e contagens funcionais, sem remover demonstrações. As preferências de tema devem chegar às superfícies de demonstração e portais; não confundir tema do catálogo com configuração global do dispositivo. A versão instalada não comprova publicação no canal oficial.

### Tema e material compartilhados — candidato pós-89.1
O estado de ThemeChoice e aparência limpa pertence à Activity e é restaurável; CatalogTheme resolve a mesma escolha no índice, espécimes e 15 destinos de laboratório (12 implementações). Motion Feedback e Text Action inicializam o material com a escolha do host e mantêm overrides locais intencionais de A/B. Tabs Optical Lab utiliza a escolha efetiva para rotular métricas. Os intents diretos continuam iniciando com tema do sistema; nenhuma preferência global ou API da biblioteca foi alterada. O campo Input deixa de usar um painel editorial externo redundante. Testes JVM cobrem a resolução de Auto/Claro/Escuro; a verificação Android deve confirmar a seleção explícita oposta ao tema do sistema, navegação, retorno e aparência de ambos os temas. Não confundir testes JVM com evidência visual.

### Style editorial — candidato
Os seletores do próprio catálogo usam linhas selecionáveis nativas, papel/graphite e papéis de cor editoriais; tema Auto/Light/Dark e material Liquid Glass/Clean são independentes. O estado restaurável da Activity inclui o fundo Editorial ou Optical test. O campo óptico é estático, com geometria controlada, registrado no GlassStage do índice/espécimes e Motion Feedback; não muda os fundos de referência de outros labs. As opções originais de Aurora/Liquid/Gallery permanecem em Lab wallpaper para os laboratórios baseados em Aurora, com explicação de seu escopo. O Settings row de demonstração e créditos permanecem. Contagens de família excluem All specimens. Rótulos do Style principal seguem o inglês usado no índice; a interface de wallpaper legada preserva recursos localizados. Não alterar preferências dos consumidores ou substituir evidência visual por descrição. Validar tema, fundo, restauração, acessibilidade e retorno ao índice no Android.

## Distribuição do Catálogo — regra solicitada por Felipe

Cada candidato concluído e revisado deve ser disponibilizado diretamente como Design-System.apk no canal rolling prerelease artefact-catalog-main em Releases, não apenas como ZIP de Actions. Durante revisões, preservar [catalog-review-only]. Depois dos gates relevantes e inspeção humana/assistida das capturas, usar o workflow Publish reviewed catalog com o run da compilação e os runs de revisão do mesmo APK. O workflow verifica main, build aprovado, SHA ancestral, digest idêntico, resultados nativos em ambos temas, assinatura oficial, versionCode monotônico, changelog e proveniência, sem recompilar. Registrar quais gates foram selecionados; isso não representa aprovação física ou release estável. Não promover um candidato com falhas não resolvidas. Confirmar release e metadados antes de informar a disponibilidade. Nenhum Maven ou pin de consumidor é alterado por essa publicação.


## Cobertura completa por componente — direção R2.0 (17/12/2026)

O catálogo atual contém 17 specimens de componentes e 15 laboratórios. Os specimens agregam várias APIs; portanto, não equivalem à cobertura completa da superfície pública. Os 17 registros de `catalogRefinementEvidence` apontam para runs anteriores ao HEAD atual e devem ser atualizados após mudanças.

A partir da próxima rodada, todo componente visual público deve ter specimen próprio (ou variante comparável no specimen-base), com:

- descrição do papel semântico e casos de uso;
- API, parâmetros e variantes permitidas;
- light/dark e perfis Hub/Orbit/Lens/Folio/Updates;
- estados idle, pressed, focused, disabled, selected, loading, error/success quando aplicável;
- limites de texto, mídia ausente, conteúdo longo, RTL e fontScale 2.0;
- hit target e semântica verificados;
- screenshot real e metadata do SHA/run/ambiente;
- vídeo/frame timing para movimento; screenshot isolado não certifica motion;
- resultado dos 10 gates de `ADAPTIVE-DESIGN-SYSTEM.md`.

Não criar um specimen duplicado por produto. O mesmo componente deve ser visualizado sob os perfis, provando adaptação sem fork. Helpers internos não visuais recebem testes/documentação, não precisam de screenshot próprio. O catálogo é uma superfície de validação, não uma galeria de marketing.

A expansão deve cobrir no mínimo Button/IconButton, Chip, TextField/Search, Switch/Checkbox/Radio/Slider/SegmentedControl, Card/Surface/ListItem, Navigation/Toolbar/ActionDock, Dialog/Sheet/Menu, Progress/Feedback, Iconography, Typography, EmptyState e materiais/optical roles.


## NOUS Sample — consumidor real da fundação

O `:sample` é intencionalmente separado do `:catalog`: valida o contrato público Maven como um app externo faria, enquanto o catálogo continua sendo o laboratório interno da implementação. Sua shell contém três destinos (Experiências, Componentes e Fundação), uma Navigation Dock flutuante sobre o conteúdo e cinco experiências concisas: Hub editorial funcional, Orbit espacial contextual, Lens tátil instrumental, Folio editorial imersivo e Updates utilitário/preciso. Não implementar fluxos completos, persistência ou serviços dos produtos; usar conteúdo fictício explicitamente demonstrativo.

O mesmo Button/Field/Chip/Row/Card/Toggle e a mesma geometria/semântica são reutilizados entre perfis. O perfil muda via `NousProductProfile`, sem ramificações de produto dentro do código da biblioteca. Hub é dark-only; os demais expõem claro/escuro. O Sample não cria novas paletas nem altera os perfis aprovados.

O app resolve `com.nous:designsystem:0.1.0-artefact.52` pelo GitHub Packages e recebe `backdrop` transitivamente. O workflow `NOUS Sample Consumer` é acionado manualmente após a publicação Maven correspondente concluir com sucesso, informando o ID do run; valida a versão e a proveniência e publica um APK experimental separado em `nous-sample-main`, com assinatura, SHA-256 e build-info. Isso não é release estável nem aprovação física.
