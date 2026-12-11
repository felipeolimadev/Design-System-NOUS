# P0-06 — Paleta e contraste: auditoria candidata

Estado: DOING. Base auditada: `58df87c5490d22165a4aabcbd529a397f0f10cf2`. Cores existentes em NousGeneratedTokens, sem alterar tokens ou defaults legados. Método: luminância relativa sRGB linearizada e razão (Lmais clara + 0,05)/(Lmais escura + 0,05); números arredondados a 2 casas apenas para apresentação. Limites: 4,5:1 para texto normal, 3:1 para informação gráfica funcional e texto grande quando aplicável. Não tratar cálculo de tokens como medição de pixels ópticos.

| Par | Claro | Escuro |
|---|---:|---:|
| Ink / Canvas | 13,11 | 13,35 |
| Ink / Surface | 14,07 | 11,77 |
| Ink / Muted | 12,19 | 10,23 |
| Ink / OliveSoft | 11,89 | 8,35 |
| Secondary / Canvas | 5,10 | 8,84 |
| Secondary / Surface | 5,47 | 7,79 |
| Secondary / Muted | 4,74 | 6,77 |
| Secondary / OliveSoft | 4,62 | 5,53 |
| Tertiary / Canvas | 5,83 | 6,44 |
| Tertiary / Surface | 6,26 | 5,68 |
| Tertiary / Muted | 5,42 | 4,94 |
| Tertiary / OliveSoft | 5,29 | **4,03 (não usar para texto normal)** |
| Olive / Canvas | 5,44 | 9,01 |
| Olive / Surface | 5,84 | 7,94 |
| Olive / Muted | 5,06 | 6,90 |
| Olive / OliveSoft | 4,93 | 5,63 |
| Clay / Canvas | 5,47 | 7,28 |
| Clay / Surface | 5,86 | 6,42 |
| Clay / Muted | 5,08 | 5,58 |
| Clay / OliveSoft | 4,95 | 4,55 |
| Offline / Canvas | 5,17 | 9,18 |
| Offline / Surface | 5,55 | 8,10 |
| Offline / Muted | 4,81 | 7,04 |
| Offline / OliveSoft | 4,69 | 5,74 |
| Border / Canvas | 1,21 | 1,83 |
| Border / Surface | 1,29 | 1,61 |
| Border / Muted | 1,12 | 1,40 |
| Border / OliveSoft | 1,09 | 1,15 |
| OnPrimary / Olive | 5,84 | 8,38 |
| OnSecondary / Clay | 5,86 | 6,77 |
| OnTertiary / Offline | 5,55 | 8,55 |
| Offline / OfflineSoft | 4,81 | 6,10 |
| Warning / WarningSoft | 6,67 | 8,21 |
| Error / ErrorSoft | 6,55 | 7,40 |
| Info / InfoSoft | 6,46 | 7,37 |
| Error / Canvas | 7,09 | 9,35 |
| Error / Surface | 7,61 | 8,25 |
| Error / Muted | 6,59 | 7,17 |
| Error / OliveSoft | 6,43 | 5,85 |
| InverseOnSurface / InverseSurface | 11,77 | 14,07 |

## Decisão candidata e implementação

- Border é divisória decorativa, não limite funcional isolado. Apenas OrganicSpatialTheme mapeia outline a Secondary; outlineVariant mantém Border. Assim campos OutlinedTextField reutilizam M3 e NousTextField sem criar API ou motor paralelo. Não alterar NousTheme/NousProductTheme. Focus, seleção e erro continuam com papéis próprios. Verificar antes/depois, inclusive campos em repouso e focados.
- Em OliveSoft usar Ink/Secondary para texto normal; Tertiary escuro não passa e não integra os pares permitidos. Clay escuro sobre OliveSoft passa por margem pequena (4,55); não aplicar alpha sem medir novamente.
- Status semânticos são pares específicos, não Clay como erro universal. Ações de tinta mantêm Canvas sobre Ink. Não usar Border isolado para foco, controle ou estado.
- Teste NousContrastTest cobre superfícies opacas, seleção, contorno funcional, ações e status. SpatialFinishPolicyTest e SpatialOpticalPolicyTest existentes cobrem modelo de acabamento/estimativa; não substituem leitura real da superfície, nem certificam alpha, HDR ou outros foregrounds.
- Pendências: mapear todos os roles Material 3 ainda herdados (incluindo estados desabilitados, scrims e inversos), revisar contraste sobre gradientes e conteúdo em movimento, verificar fonte, foco, RTL, translucidez e fallback em dispositivo, comparar variações minerais sem alterar padrão. Validação CI e parecer sobre a alteração candidata pendentes. Não fechar P0-06.


### Revisão #25

Android #143 passou; pranchas API29/35 mostram o contorno Orbit mais legível em claro/escuro. Não equivale a medição de pixels, foco ou aprovação da alteração. P0-06 permanece DOING.
