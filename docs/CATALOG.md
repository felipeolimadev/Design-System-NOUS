# NOUS Catalog — organização

O único sample ativo é o módulo Android :catalog, applicationId com.nous.catalog.artefact, canal artefact-catalog-main. Organic Spatial, o catálogo anterior e o sample de NOUS-Components são históricos. Preservar tags e código histórico Git; não reativar builds legadas.

## Navegação
O índice editorial inicial separa Controls, Cards, Bars, Style e Laboratories. As famílias de componentes têm índice de espécimes e opção All specimens para comparação. A busca utiliza nomes, descrições, famílias, aliases em português e nomes de APIs, ignora caixa e diacríticos e combina termos. O resultado abre o espécime ou laboratório; Back restaura o índice anterior e a consulta. Style concentra preferências e créditos. Laboratories dá acesso direto às 15 demonstrações existentes, em Foundation (5), Optics (7) e Motion (3).

O catálogo não altera defaults da biblioteca, pins ou identidade dos consumidores. Intents de diagnóstico existentes continuam disponíveis. Testes JVM do índice e revisão real Android em ambos os temas são necessários; a aprovação física e artística continua distinta. A fila de trabalho permanece no TODO oficial.

## Referência artística vigente

Aplicar [ART-DIRECTION.md](ART-DIRECTION.md). A auditoria física #98 da build 89.1 confirmou o índice reorganizado, mas identificou diferenças entre o tema do catálogo e os laboratórios, inconsistência de idioma e de componentes. O índice permanece; melhorar descoberta com previews nativos leves, ícones e contagens funcionais, sem remover demonstrações. As preferências de tema devem chegar às superfícies de demonstração e portais; não confundir tema do catálogo com configuração global do dispositivo. A versão instalada não comprova publicação no canal oficial.

### Tema e material compartilhados — candidato pós-89.1
O estado de ThemeChoice e aparência limpa pertence à Activity e é restaurável; CatalogTheme resolve a mesma escolha no índice, espécimes e 15 destinos de laboratório (12 implementações). Motion Feedback e Text Action inicializam o material com a escolha do host e mantêm overrides locais intencionais de A/B. Tabs Optical Lab utiliza a escolha efetiva para rotular métricas. Os intents diretos continuam iniciando com tema do sistema; nenhuma preferência global ou API da biblioteca foi alterada. O campo Input deixa de usar um painel editorial externo redundante. Testes JVM cobrem a resolução de Auto/Claro/Escuro; a verificação Android deve confirmar a seleção explícita oposta ao tema do sistema, navegação, retorno e aparência de ambos os temas. Não confundir testes JVM com evidência visual.
