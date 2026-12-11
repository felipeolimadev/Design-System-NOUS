# P0-11 — Gramática de composição (candidata de preparação)

P0-10 permanece REVIEW. Este contrato de estudo não inicia a promoção de uma API/política de produção nem aprova geometria. Reutiliza as classes de largura existentes (600/840dp), margens lg/xl/xxl e alvo touchTarget do DTCG, sem novos tokens gerados. Valores candidatos de medida de leitura 640dp, região principal 440dp e contextual 240–320dp devem ser avaliados no Android real.

## Três espécimes neutros para comparar

| Espécime | A: controle | B: candidato | Invariante |
|---|---|---|---|
| Leitura | Blocos de conteúdo em cartões separados | Plano editorial contínuo, hierarquia tipográfica e separação por espaço | Mesmo texto, ordem, tamanho e ações |
| Coleção | Cartões independentes para cada item | Lista agrupada por finalidade, divisórias apenas quando necessárias | Mesmos itens e estados, seleção sem depender de cor |
| Instrumento | Controles em painéis repetidos | Grupos semânticos de ajuste, valor próximo ao rótulo, ação contextual | Mesmos parâmetros, valores, alvos de 48dp e callbacks |

## Aritmética candidata em dp (100%, LTR)

| Largura | Margem | Leitura | Coleção (principal / contexto) | Instrumento (principal / contexto) |
|---:|---:|---:|---:|---:|
| 320 | 16 | 288 | 288 | 288 |
| 360 | 16 | 328 | 328 | 328 |
| 390 | 16 | 358 | 358 | 358 |
| 600 | 24 | 552 | 552 | 552 |
| 840 | 32 | 640 | 502 / 258 | 502 / 258 |

Leitura nunca divide o corpo. Coleção/instrumento só dividem região principal e contexto a partir de 840dp se houver espaço para ambos; fonte a 200% força pilha. RTL espelha posições físicas, não ordem semântica. Margens 16/24/32dp e gap 16dp vêm dos tokens existentes. Não interpretar 640dp como comprimento de linha garantido, nem valores de coluna como prova de ausência de overflow textual. Espaço de teclado, baseline, conteúdo longo, zoom de fonte e alcance físico ainda exigem Compose real.

## Evidência e próximos passos

Reproduzir: python3 tools/p0_composition_policy.py e python3 -m unittest discover -s tools -p 'test_p0_composition_policy.py'. 90 combinações de três fixtures, cinco larguras, três escalas e duas direções, cinco testes de invariantes aprovados. Após gate geométrico, implementar pranchas A/B no laboratório neutro e capturar os cinco tamanhos, verificar baseline/alinhamento, clipping, navegação por teclado/IME, temas e revisão do proprietário. Nenhum produto, componente, token, maturidade, screenshot ou build novo nesta fatia.
