# P0-09 — Preparação da tipografia técnica

P0-08 segue em revisão; não promove escolha visual nem altera NousFonts.Technical (FontFamily.Monospace). Auditoria dos arquivos binários no SHA 6afa9a25583ad26630511c5884803cd4c6239bf0 por leitura direta de cmap Unicode, hhea/hmtx e lista de features GSUB. Verificados hashes SHA256 e arquivos OFL existentes em assets/licenses.

| Fonte incorporada | Bytes | SHA256 | Numerais padrão (0–9, unidades de fonte) | GSUB tnum |
|---|---:|---|---|---|
| Manrope | 164700 | 3ae11c49db0455a3cc33e37d380f20fdb8c7f8b41dc07625c177e3d87a9d6ae6 | 1156, 716, 1106, 1068, 1154, 1144, 1240, 962, 1118, 1240 | Presente |
| Source Serif 4 | 1209508 | 97b2d4da6e3cb494b5a1e66ae176914d852ccabef49e0c02c0df25f3e39aca0b | 500 em todos | Presente |

Ambos os cmap inspecionados contêm − + . , / % ° × µ ₀ ₂. Presença de feature não prova substituição efetiva ou alinhamento de sinais e separadores; hmtx padrão não representa todas as instâncias variáveis. Não usar serifas em controles pequenos por este motivo isolado. Nenhum arquivo de fonte novo, incremento de bytes de fonte zero; tamanho final do APK não medido.

## Contrato candidato

Manter mono para valores que precisam de comparação estável de todas as posições, edição técnica e dados estruturados. Comparar Manrope com tnum explicitamente ativado para métricas compactas, sem trocar rótulos e texto corrido por mono; tnum iguala avanços de dígitos, não garante alinhamento de vírgula/ponto, unidade ou sinal. Usar o separador local e preservar o sinal menos Unicode; alinhar campos inteiros pela posição decimal por layout, não por preenchimento arbitrário de espaços. ISO, EV, obturador, armazenamento, porcentagens, temperatura e unidades devem permanecer legíveis a 200%.

Adicionado TechnicalNumeralChecks à jornada de escala existente, sem aumentar contagem de testes/screenshots: Paint nativo Android mede os dez dígitos de Manrope 400/500/600/700 com e sem tnum e Typeface.MONOSPACE, exige avanços positivos e igualdade dos dígitos tabulares dentro de 0,15px; registra larguras e verifica amostras com números/sinais/unidades. Diagnóstico em 48px nativos, não prova que Compose usa mesma fonte/feature nem mede alinhamento decimal completo. Kotlin e medições ainda não executados. Próximo passo após P0-08: espécime neutro Compose comparando variantes em claro/escuro, PT-BR/EN, 100/130/200%, posições decimais reais e acessibilidade, sem trocar defaults. Não adicionar Roboto Mono sem justificar custo/licença. P0-09 continua preparação.
