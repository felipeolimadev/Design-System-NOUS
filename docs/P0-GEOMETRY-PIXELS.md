# P0-10 — Auditoria de pixels da geometria

Evidência histórica do run full bem-sucedido [48872427368](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368), SHA 87ad5010b050ebec0e430401703f1dc4d726309e. API29 [artefato](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368/artifacts/16569731283), API35 [artefato](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368/artifacts/16570050834). 16 PNGs originais opacos de 974×653. Recorte fixo do módulo interno x=[53,921), y=[218,480). Comparação contra A no mesmo tema/API; regiões 100×100 nos cantos contam pixels exatamente iguais a Canvas, incluindo margem externa constante.

| API | Tema | Forma | Pixels Canvas nos cantos (TL, TR, BL, BR) | Diferenças internas |
|---|---|---|---|---:|
| 29 | light | content | 2266, 2266, 2266, 2266 | 0 |
| 29 | light | panel | 3176, 3176, 3176, 3176 | 0 |
| 29 | light | editorial | 3348, 2266, 2266, 3348 | 0 |
| 29 | light | superellipse | 2390, 2390, 2390, 2390 | 0 |
| 29 | dark | content | 2266, 2266, 2266, 2266 | 0 |
| 29 | dark | panel | 3176, 3176, 3176, 3176 | 0 |
| 29 | dark | editorial | 3346, 2266, 2266, 3346 | 0 |
| 29 | dark | superellipse | 2390, 2390, 2390, 2390 | 0 |
| 35 | light | content | 2270, 2270, 2270, 2270 | 0 |
| 35 | light | panel | 3190, 3190, 3190, 3190 | 0 |
| 35 | light | editorial | 3348, 2266, 2266, 3348 | 0 |
| 35 | light | superellipse | 2390, 2390, 2390, 2390 | 0 |
| 35 | dark | content | 2270, 2270, 2270, 2270 | 0 |
| 35 | dark | panel | 3186, 3184, 3186, 3186 | 0 |
| 35 | dark | editorial | 3346, 2266, 2266, 3346 | 0 |
| 35 | dark | superellipse | 2390, 2390, 2390, 2390 | 0 |

Os 12 pares A/B, A/C, A/D são idênticos no módulo interno. O painel arredondado exclui mais pixels de fundo nos cantos que a forma compacta; a assimetria diagonal é observável; a superelipse fica entre os contornos simétricos no recorte. Não inferir raio da contagem, nem ausência geral de clipping, concentricidade ou aprovação estética. RTL verificado em instrumentação no run original, não nestes PNGs LTR. Reproduzir com python3 tools/p0_geometry_pixels.py captures, apenas no layout e SHA acima; não usar como gate geral sem revisar coordenadas e proveniência. Quatro testes sintéticos passaram. Fonte ampliada, dimensões alternativas, hardware e aceite pendentes.

## P0-10 — teste de dimensões e aninhamento nativos

Acrescentada verificação instrumentada à jornada isolatedArtFactors existente (mesmo número de testes/capturas). Reutiliza os outlines reais de SpatialGeometry.content/panel/editorial/capsule e a superelipse experimental; exposta apenas como internal no módulo sample, sem API pública nova. Seis dimensões (48×32, 48×48, 120×48, 320×160, 600×120, 840×200dp), densidades 1/2,625/3 e LTR/RTL: 180 casos de limites de Path Android, presença do centro e máscara Region dentro dos limites, 120 casos de conteúdo 12dp com inset de 16dp sem protrusão. Cápsula excluída do contrato de inset fixo por raio percentual; dimensão com espaço interno nulo não é avaliada como aninhamento. Contagens calculadas do produto cartesiano, não resultados de execução. Checks usam máscaras inteiras nativas e não medem antialiasing, concentricidade perceptual, layout responsivo completo nem aceite. Nenhuma alteração de desenho de produção. A matriz [48877768501](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877768501) ainda está em instrumentação no SHA anterior; novo Kotlin/teste aguardam próxima execução. P0-10 continua REVIEW, sem maturidade.
