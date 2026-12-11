# P0-13 — Gramática de iconografia (auditoria inicial)

Estado: preparação / REVIEW, dependente do P0-10. Não implica aprovação visual ou substituição de ícones legados.

## Inventário e geometria de referência

Base: [NousSymbols.kt](../designsystem/src/main/java/com/felipeserver/nous/designsystem/iconography/NousSymbols.kt) (blob 9fe18e7adcd964ce165b3b8069b95c9da35f9601) e [NousIcons.kt](../designsystem/src/main/java/com/felipeserver/nous/designsystem/iconography/NousIcons.kt) (blob f072385bd23efb80cf1d59b0c9921d7e310f3ee2), revisão 1f4ec47fa4062786358944cda551b40bfda9c68e. Onze vetores originais, treze aliases Material, oito nomes coincidentes e dezesseis nomes distintos. Não confundir inventário nominal com equivalência visual ou semântica.

Os vetores originais usam viewport 24×24, tamanho nominal 24dp, traço 1,8 unidades, terminais e junções redondos. A auditoria calculou extremos reais de Bézier cúbicas, acrescidos conservadoramente de metade do traço. Coordenadas abaixo em unidades do viewport; nenhuma caixa extrapola o grid.

| Símbolo | Limites x/y mínimos e máximos | Material homônimo |
|---|---|---|
| Home | 2.10, 2.60 → 21.90, 20.90 | Home |
| Search | 2.10, 2.10 → 21.90, 21.90 | Search |
| Bookmark | 5.10, 3.10 → 18.90, 20.90 | BookmarkBorder |
| Add | 3.10, 3.10 → 20.90, 20.90 | Add |
| Close | 4.60, 4.60 → 19.40, 19.40 | Close |
| Check | 3.10, 6.10 → 20.90, 18.40 | Check |
| Lens | 2.10, 2.10 → 21.90, 21.90 | — |
| Orbit | 2.10, 3.10 → 22.272, 20.90 | — |
| More | 4.10, 11.10 → 20.00, 12.90 | MoreVert (orientação diferente) |
| Adjust | 3.10, 3.10 → 20.90, 20.90 | — |
| Link | 1.60, 2.60 → 22.40, 21.40 | Link |

Somente legado: Settings, Archive, Browser, Camera e Back. Back usa AutoMirrored. More é horizontal em NousSymbols e vertical em NousIcons: não trocar mecanicamente. Lens/Orbit não substituem automaticamente Camera/Browser. Não alterar aliases existentes ou nomes públicos. Não há pares selecionado/não selecionado na fonte original atual.

## Gramática candidata, sem alteração de produção

- Manter a grade de 24 unidades, traço nominal 1,8 e cap/join redondos como baseline. Auditar correções ópticas por glifo, não impor margem ou caixa idêntica a todos. Manter comandos e navegação reconhecíveis em 16/20/24/32dp. Ajustes de peso exigem comparação no tamanho efetivo.
- Ícone de 24dp não é alvo de toque de 24dp. Controles acionáveis preservam mínimo de 48dp e semântica localizada fornecida pelo caller; ícones decorativos não duplicam descrições.
- Usar cor semântica de conteúdo, não cores independentes; estado selecionado não pode depender somente de cor. Propor pares outline/filled apenas onde a diferença de estado é relevante e verificável; preservar estado semântico.
- Espelhar somente símbolos de direção lógica (voltar/avançar), nunca símbolos independentes de direção como busca, close ou mais. Não inferir política RTL a partir do nome.
- Glifos originais são separados de marcas e logotipos. Preservar licença/proveniência de dependências Material e exigir origem/licença de qualquer novo asset. Esta auditoria não certifica licença de cada distribuição ou semelhança visual com marcas.

## Verificação e próximos passos

`python3 -m unittest discover -s tools -p 'test_iconography_geometry.py'` valida o subconjunto atual de PathBuilder com extremos reais de curvas, limites do traço, inventário e preservação de Back. Extensão do conjunto deve atualizar o guard quando houver nova gramática de comandos, não desabilitá-lo. Auditoria geométrica independente executada para os onze vetores, todos dentro do viewport. Não prova peso óptico, alinhamento perceptual, rasterização, contraste, seleção, toque ou RTL em dispositivo.

Após a validação P0-10, preparar prancha neutra real em Android com as quatro escalas, temas, estados, nomes e amostras RTL; preservar o catálogo canônico e evidências por SHA. Auditar legibilidade e pares selecionados antes de expandir P0-14. Não publicar novos desenhos como aprovados. Nenhuma alteração em Kotlin de produção, portal ou maturidade; não há novas imagens de emulador nesta etapa.

## P0-13 — prancha Android neutra (preparação)

Evidência anterior P0-10: matriz full 48872427368 aprovada em ambas APIs no SHA 87ad501, incluindo geometria/RTL; aceite final e revisão pós-correção permanecem abertos. Preparado catálogo debug dos onze NousSymbols em 16/20/24/32dp, três famílias e temas claro/escuro; comparação de Back legado auto-mirrored com Search original em LTR/RTL, seleção com check e semântica de radio sem depender apenas de cor. Não são novos pares de glifos preenchidos; nenhum vetor/API de produção alterado, P0-14 não iniciado. Teste instrumentado prevê verificar 88 tamanhos nominais (44/tema), visibilidade, alvos 48dp e seleção, capturar 18 PNGs/API separados. Auditor de evidência confere presença, dimensões, SHA256, diferença de seleção e registra igualdade/espelhamento exatos como diagnóstico, não aprovação óptica. 4/4 testes geométricos originais e 3/3 testes sintéticos do auditor passaram; bash -n passou; Kotlin e captura real pendentes. Candidata web 48877769060 passou, Pages 48878588780 em andamento na consulta; full Android 48877768501 em instrumentação, não cancelar. P0-10/P0-13 continuam abertos, sem crédito de maturidade.
