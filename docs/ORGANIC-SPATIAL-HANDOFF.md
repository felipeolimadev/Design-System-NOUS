# Organic Spatial — registro de continuidade

## R2a · M01 / recuperação M02 · 2026-12-11

Branch: `experiment/organic-spatial`. Base auditada: [80536855b6088b2c6e2373891f3998762db52b0d](https://github.com/felipeolimadev/Design-System-NOUS/commit/80536855b6088b2c6e2373891f3998762db52b0d). Identificador do changelog: `organic-guide-r2a`. Sem commits posteriores na consulta inicial. O guia anexado foi recuperado integralmente; blob Git `5f60a1195a0032f29b6565800e09b7c04b2bc80a`, igual ao arquivo original de 186946 bytes.

### M01 — IN_PROGRESS (validação técnica parcial comprovada)

| Evidência | Resultado | Pendência |
|---|---|---|
| [Web 48885122457](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48885122457) | Job candidate concluído com sucesso: bridge, Kotlin/Wasm, documentação, SkSL e fallback Chromium. Artefatos 16574343307 e 16573888723 associados à base. | Inspecionar evidência visual web; publicação Pages não confirmada. |
| [Dispositivos 48885313107](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48885313107) — API 29 | Artefato 16574713220 íntegro; XML 8/8, zero falhas/erros/skip; editorial claro/escuro 840 × 843. | Estados dedicados e interação/RTL/teclado. |
| API 31 | Artefato 16574378862 íntegro; XML 8/8, zero falhas/erros/skip; editorial claro/escuro 840 × 843. | Idem. |
| API 35 | Artefato 16573483152 íntegro; XML 8/8, zero falhas/erros/skip; editorial claro/escuro 840 × 843. | Idem. |
| [Revisão 48885292292](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48885292292) | API 29/35: APKs compilados; captura em execução na consulta, sem artefatos publicados. | Abrir PNGs dedicados, manifesto, relógio e vídeos; confirmar se ANR/gravador se repetem. Não redisparar enquanto houver execução equivalente. |

Nos três XMLs, `AdvancedComponentTest.segmentedSelectionAndExpand` e `disabledPrecisionIsOwnedByCaller` passaram, além dos seis demais testes. Não inferir foco real, RTL, anúncio assistivo ou comportamento de animação a partir desses nomes. Capturas editoriais API 35 inspecionadas: o seletor diferencia Alpha por borda/marca nos dois temas, mas a imagem única não prova estabilidade dos rótulos após alternância; aparência do indicador deve ser comparada aos estados dedicados. Não há cartão expandido, slider ISO ou clock nessas duas capturas. Gate visual e aceite permanecem pendentes. Nenhuma alteração de produção nem reclassificação de maturidade nesta rodada.

### M02 — PENDING (rascunho recuperado e revisado, não aplicado)

Os quatro blobs remotos correspondem ao apêndice D: NousAdditionalControls `e03910d`, NousInputs `9afc593`, NousPatterns `fe6f4da`, SpatialTactileSwitch `f6c4796`. Divergência de posição ligada de 24 vs 25 dp confirmada. Recuperar diff do guia, sem repetir R1. Consolidar trilha e linha; não aplicar literalmente o rascunho: ele perde proteção de contraste customizado de SpatialTactileSwitch, altera tipografia/padding e substitui spatialMotionSpec por tween apenas com duração. Preservar diferenças deliberadas, reduzir movimento, easing e pulso único. A fronteira Wasm ainda procura exatamente `@Composable\\ninternal fun NousSwitchTrack(`; arquivos AdditionalControls, Patterns e SpatialTactileSwitch são copiados canonicamente. Verificar dependências do helper e imports no Wasm, não recriar componentes web.

### Próxima execução

1. Buscar resultados da revisão visual 48885292292; confrontar SHA e artefatos com M01 (cartões, slider, seletor, clock A/B/C e falhas anteriores).
2. M02: preparar patch corrigido em checkout autorizado; comparar Figma, preservar contraste/easing, testar estados, semântica, RTL, fonte, teclado e movimento; atualizar catálogo, testes, maturidade por critérios afetados e changelog. Executar seção 08 antes de commit de código. Não promover hipótese de design como aprovação.
3. M03 e demais tarefas P0 somente conforme dependências do guia. Sem necessidade de ação do proprietário nesta etapa. Ambiente desta interação não resolve github.com para git clone e não dispõe de gh; GitHub conector permite leitura e commits, mas não compila o checkout local. Revisão visual do SHA em andamento; não alterar o gravador sem diagnóstico.
