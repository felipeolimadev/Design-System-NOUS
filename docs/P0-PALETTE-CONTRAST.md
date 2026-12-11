# P0-06 — Paleta e contraste: auditoria candidata

> **Escopo vigente (2026-12-11):** [Design System First](DESIGN-SYSTEM-FIRST.md). Desenvolver biblioteca e fixtures neutras antes do redesign de aplicativos. Referências a telas e refinamentos de Hub/Orbit/Folio/Lens abaixo são histórico de estudos e regressões; não executar trabalho específico de produto até P8-01 e nova autorização do proprietário.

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

### Contrato candidato executável de cores — 2026-12-11

`python tools/p0_palette_audit.py` lê aliases semânticos do gerador DTCG existente e produz JSON com 47 roles M3 por tema e 64 verificações de contraste por tema (128 no total; inclui papéis distintos que resolvem a mesma cor). O contrato é candidato, não altera OrganicSpatialTheme nem os temas legados. As 12 funções Fixed/FixedDim/onFixed/onFixedVariant permanecem iguais nos dois temas: os containers claros atuais e os acentos do tema escuro são fundos candidatos; Ink claro serve como foreground em ambos. Secondary sobre FixedDim falha para texto normal (2,64–3,32:1); não herdar default M3 nem enfraquecer foreground só para diferenciar FixedVariant. Scrim e surfaceTint precisam de política de composição; Border continua decorativo. Não criar cores novas.

| Medição offline | Claro | Escuro |
|---|---:|---:|
| Pares aprovados | 64/64 | 64/64 |
| Menor contraste entre pares verificados | 4,743 | 5,836 |
| Texto desabilitado alpha .38 sobre superfícies base | 2,166–2,221 | 2,857–3,138 |
| Texto desabilitado alpha .38 sobre container alpha .12 | 2,077–2,133 | 2,451–2,772 |

Estados inativos são exceção de contraste, não um mecanismo para tornar informação essencial ilegível. Não reutilizar esse alpha para texto ativo. Testes locais de Python usaram uma fixture do resolver com os valores hex conferidos no Kotlin gerado; cinco testes (incluindo métricas de vídeo) passaram. A execução completa com o gerador real fica na CI existente de descoberta `test_*.py`; não se afirma build deste SHA. Próxima fatia: aplicar o mapeamento exclusivamente em OrganicSpatialTheme e testar contrato real de ColorScheme e estados em dispositivo. A revisão #27 estava em execução, então esta fatia não modifica arquivos que cancelariam sua coleta. P0-06 continua DOING.

### Implementação candidata do contrato Material 3

Android [#146](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48755284829) passou no SHA `2fc9637abe05127e970585799577d1bbc708bff2`. O resolver interno `spatialColorScheme` explicita os 48 roles (47 do contrato anterior mais scrim preto neutro, que não é cor de conteúdo). As 12 funções Fixed são invariantes nos temas. Apenas OrganicSpatialTheme usa o resolver; NousTheme e NousProductTheme não mudam. Sem alteração de hex dos tokens, fontes, motor óptico, geometria ou API pública. Referência: https://developer.android.com/reference/kotlin/androidx/compose/material3/ColorScheme.

Três testes Kotlin acrescentados: igualdade dos roles com os tokens existentes, 64 pares por tema (128 verificações), estabilidade dos Fixed e preservação do esquema de entrada. Python exige 48 roles e 64 pares por tema. A CI anterior não valida o novo Kotlin; execução local não realizada por ausência de Gradle/SDK. Revisar CI e pranchas claro/escuro do novo SHA. Estados inativos, pixels compostos, foco, RTL, fonte ampliada, variações minerais e parecer continuam pendentes.

### Validação #147 / #28

Android #147 e revisão #28 passaram para o SHA `4d18ce74f327ff9fb20fd537fe782d0da65137c9`. Contrato aplicado e testes de CI aprovados; nova inspeção visual dos artefatos ainda pendente. Não há aprovação humana nem medição de contraste dos pixels.

### Inspeção visual #28

Oito composições (quatro apps, claro/escuro) de cada API foram inspecionadas após aplicar o contrato. Não há regressão evidente na hierarquia ou paleta nas pranchas reduzidas. Os contornos de Orbit estão presentes; estado desabilitado é visualmente atenuado. Não inferir contraste de pixels a partir da miniatura, nem aprovar foco/estados não inspecionados. P0-06 permanece DOING.

### Espécime neutro de estados — P0, 2026-12-11

O laboratório de fatores agora inclui Estados A (padrão), B (erro), C (desabilitado). Mesmo plano Porcelain/Content, mesmo campo NousTextField e ação NousButton, conteúdo sintético e estado de texto controlado pelo caller. O erro usa supportingText e isError do componente; a indisponibilidade usa enabled=false. Nenhuma cor, geometria ou API pública nova. A jornada verifica semântica de habilitação, alvo de ação de 48dp, texto de erro e foco/edição reais no estado normal; gera três capturas por tema e conserva as 52 anteriores. O script de revisão exige 55 PNGs por tema (110 por API) e pranchas A/B/C. O teste de foco verifica semântica, não contraste visual do foco; ainda falta medir pixels, fundos compostos e estados em hardware. A CI Android #150 e a revisão #29 passaram no baseline anterior; esta implementação ainda não foi compilada/executada nesta rodada. Não fechar P0-06.

### R3.10 — foco de teclado com contorno de duas bordas

A inspeção do espécime Focused encontrou que a borda oliva simples pode perder separação sobre backdrops ópticos, imagens e gradientes. A ação focada agora usa dois traços adjacentes de 2dp (branco externo e preto interno), sem alterar geometria, cores de conteúdo, tokens ou estados não focados. Para qualquer fundo opaco uniforme, pelo menos uma das duas bordas supera 4,5:1; isso é uma propriedade de contraste do indicador, não certificação de qualquer pixel composto. CatalogueFocusTest solicita foco semântico real nos botões e campos default, exige assertIsFocused e captura os dois componentes nos temas claro/escuro. Quatro PNGs por execução; scope focus isolado, sem cancelar estados/sheets. Permanecem pendentes medição sobre conteúdo de alta frequência, inspeção visual e validação em dispositivo físico. O Figma não foi alterado; comparar as capturas com os mestres antes de aprovação. Handoff ao agente do portal: adicionar button-focused-actual e field-focused-actual como evidências de NousButton e NousTextField.

R3.10 build attempt [48844904090](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48844904090) exposed a Kotlin compile error: drawOutline was used without its drawscope import. Corrected by importing androidx.compose.ui.graphics.drawscope.drawOutline; rerun focus scope before accepting. CI run [48845188987](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48845188987) is independently blocked by the concurrent reference-web test test_reference_site expecting discover/catalogue.json before site generation; handoff to reference agent, not a focus-component failure. Do not mark R3.10 complete until the new build, JUnit and actual-focus screenshots pass.

R3.10 compile correction: Compose 1.9.0 does not expose the assumed drawOutline import. The focus indicator now builds paths from Outline.Rectangle/Rounded/Generic and renders them with DrawScope.drawPath; this keeps custom Shape support without relying on an unavailable symbol. Both the focus and unit-test workflow must validate this implementation before accepting it.

R3.10 compile correction #3: the first Path conversion left the obsolete drawOutline import in the file even though all drawing calls had been switched to drawPath. Removed that stale import; rerun the actual Gradle compile and focus tests before acceptance.

### P0-06 — escala de fonte 130% no emulador

Nova revisão dedicada com scope accessibility altera Settings.System.font_scale para 1,3 antes de recriar a Activity, verifica Configuration.fontScale, semântica e alvos mínimos de 48dp em NousButton e NousTextField, e captura claro/escuro. O teste restaura a escala original em @After e o shell valida que o valor do sistema voltou exatamente ao anterior. Capturas light/dark-button-font130.png e light/dark-field-font130.png são evidência de emulador, não aprovação física. A revisão completa inclui esse grupo; teste, captura e auditoria de clipping pendentes.

### P0-06 — limites de contraste composto no modelo sRGB

Novo auditor offline `python3 tools/p0_material_contrast.py` resolve os tokens atuais e reproduz a composição source-over e a busca de scrim de SpatialMaterialPolicy. Para os acabamentos sólidos, as extremidades preto/branco tintadas (ou base quando o guard rejeita) delimitam cada canal; para o scrim óptico, preto e branco delimitam os backdrops sRGB opacos. Se a luminância do foreground cair dentro do intervalo, o limite conservador é 1:1, não o menor contraste dos extremos. Modelo de interpolação monotônica em sRGB; não simula shader, Haze, HDR, antialiasing, cores personalizadas ou pixels reais.

| Tema | Material | Limite inferior (modelo) | Alpha scrim |
|---|---|---:|---:|
| light | paper | 13.112 | — |
| light | porcelain | 13.319 | — |
| light | graphite | 9.790 | — |
| light | mineral | 4.896 | — |
| light | frost | 13.615 | — |
| light | optical | 11.901 | — |
| dark | paper | 13.352 | — |
| dark | porcelain | 10.594 | — |
| dark | graphite | 9.790 | — |
| dark | mineral | 8.199 | — |
| dark | frost | 8.596 | — |
| dark | optical | 10.926 | — |
| light | frost (óptico) | 4.600 | 0.5757 |
| light | optical (óptico) | 4.601 | 0.5758 |
| dark | frost (óptico) | 4.600 | 0.7091 |
| dark | optical (óptico) | 4.600 | 0.7091 |

12/12 acabamentos sólidos >=4,5:1 (mínimo 4.896); 4/4 configurações ópticas >=4,6:1 (mínimo 4.600). 500 amostras de backdrops (125 por combinação) não violaram o limite analítico. 4/4 testes Python aprovados com blobs exatos de tokens/gerador/auditoria no SHA 3d34697d0c298d9e134e67417740800f97b42e61. Não atribuir crédito de contraste renderizado nem alterar paleta, materiais ou opacidades. Revisão em emulador, pixels de gradiente e fundo de alta frequência, hardware e aprovação continuam pendentes.

### P0-06 — contraste de pixels reais: campo neutro

Evidência parcial, não publicável como gate verde: [run 48868796883 / artefato API35 16567504046](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48868796883/artifacts/16567504046), SHA af9c80a775f9b0071ea2dae2ca6ce16815a9edf8. O job falhou posteriormente em ANR de vídeo; jornada e captura de estados anteriores passaram. Pranchas A/B/C claro/escuro inspecionadas. Medição em quatro PNGs originais opacos de 974×654 (420dpi), com regiões fixadas após inspeção, contagem de pixels exatos das cores semânticas e contraste entre contorno e fundo dominante dentro/fora do campo. Não usa miniaturas JPEG nem antialiasing como cor de texto; não representa todos os pixels do gradiente ou foco. Reproduzir com `python3 tools/p0_field_pixel_audit.py captures --sha af9c80a775f9b0071ea2dae2ca6ce16815a9edf8 --run 48868796883`. Três testes do auditor aprovados.

| Tema | Estado | Role contorno observado | Texto | Contorno (menor) | 3:1 funcional |
|---|---|---|---:|---:|---|
| light | Normal | border | 14.07 | 1.29 | Falha |
| light | Erro | error | 14.07 | 7.61 | Passa |
| dark | Normal | border | 11.77 | 1.61 | Falha |
| dark | Erro | error | 11.77 | 8.25 | Passa |

Causa de código confirmada em `NousInputs.kt::nousFieldColors`: `unfocusedBorderColor=if(forced)p.olive else p.border` sobrepõe outline do ColorScheme. A função também é usada por NousSearchBar; auditar demais callers antes de alterar. O contorno de erro passa. Estado desabilitado não medido pelo auditor; não usar exceção de disabled para estado ativo. Próxima correção prioritária: role funcional Secondary no repouso habilitado, preservar erro, foco e disabled; reavaliar todos os callers e registrar maturidade/paridade; nova captura real e revisão antes de aceitar. Não alterar produção nesta fatia de diagnóstico enquanto a matriz está em execução. P0-06 continua DOING.

## P0-06 — contorno funcional dos campos (candidato)

Auditoria dos callers de nousFieldColors no SHA 307ac270fc145a0dfd43b4eb0b36613d6701246f encontrou NousTextField, NousSearchBar e NousPasswordField. Alterado exclusivamente contorno habilitado em repouso: Secondary no lugar de Border decorativo; preservados foco/forced (Olive), erro semântico, disabled (Border), fundo, dimensões e API. Teste JVM do resolver e contraste 3:1 em quatro fundos opacos/tema, incluído na revisão. Catálogo usa IDs existentes para field-default, field-disabled, search-empty, search-filled em ambos os temas, mantém error e três estados de senha; escopo states passa a exigir 34 PNGs e quatro pranchas. Importador mapeia os novos arquivos e estados de senha, somente para runs aprovados. Registros de maturidade dos três componentes atualizados; sem crédito novo, invalidação conservadora por fingerprint permanece. Nenhuma alteração Figma, apps consumidores ou portal. Capturas atuais e aprovação pendentes; a matriz anterior 48872427368 continua em execução no SHA antigo. Não publicar como visualmente aprovado.

## P0-06 — evidência renderizada dos campos corrigidos

A revisão completa [48872427368](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48872427368) passou nas APIs 29/35 no SHA 87ad501; a revisão isolada [48875134858](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48875134858) passou na API35 no SHA 19a2d25003b196698bdec72c385a17d9bb60de43. 66 capturas originais do catálogo full e 34 states com manifestos sem issues; importadas nessa ordem, 74 nomes únicos arquivados, hashes SHA256 conferidos. Importador ampliado para foco real, fonte 130/200 e detentes, sem aceitar nomes desconhecidos. Pranchas reais de texto, busca e senha inspecionadas em ambos os temas. Nas regiões de borda x=0..34/y=40..129 dos PNGs originais da revisão states, a cor Secondary exata está presente em todos os cinco espécimes habilitados (normal, busca vazia/preenchida, senha oculta/visível) por tema, com contraste mínimo contra Surface e Canvas de 5,101:1 claro e 7,791:1 escuro; erro 7,093:1 / 8,249:1. Disabled preserva Border, sem aplicar seu contraste ao estado ativo. Cálculo usa cores sRGB opacas amostradas, não bordas antialias ou todas as condições. Evidência parcial: foco real e fonte ampliada do full são anteriores à correção, não atestam o novo SHA. Atualizada maturidade dos três campos com critérios parciais sem crédito integral; aprovação visual, hardware e matriz pós-correção pendentes. Nenhuma UI alterada nesta rodada. Publicação Web somente pelo candidato validado existente.

### P0-06 — exploração mineral isolada

Quatro acabamentos por tema: controle Olive; Slate (25% Secondary), Warm (20% Clay) e Moss (25% Offline), interpolados em sRGB e quantizados a RGB8. São hipóteses apenas para base Mineral, não substituições de tokens semânticos; não reutilizar para status ou seleção. Canvas/Surface de foreground e forças top/bottom permanecem as canônicas de SpatialMaterialPolicy. Verificação de contraste plano e limite conservador de gradiente antes e depois do guard 4,5:1; candidato exige passar sem fallback. Quatro testes aprovados, controle reproduz modelo original.

| Tema | Variante | Base | Texto | Contraste plano | Gradiente sem fallback | Guard | Elegível |
|---|---|---|---|---:|---:|---:|---|
| light | control | #58664C | #FBF9F4 | 5.836 | 4.896 | 4.896 | True |
| light | slate | #5B6651 | #FBF9F4 | 5.761 | 4.838 | 4.838 | True |
| light | warm | #646148 | #FBF9F4 | 5.966 | 4.991 | 4.991 | True |
| light | moss | #57674E | #FBF9F4 | 5.776 | 4.851 | 4.851 | True |
| dark | control | #B8C99F | #20231E | 9.006 | 8.199 | 8.199 | True |
| dark | slate | #BAC7A5 | #20231E | 8.936 | 8.136 | 8.136 | True |
| dark | warm | #C0C19A | #20231E | 8.584 | 7.820 | 7.820 | True |
| dark | moss | #B7CAA3 | #20231E | 9.080 | 8.265 | 8.265 | True |

Não escolher acabamento por contraste apenas: Moss pode confundir com status Offline, Warm pode aproximar Clay; inspeção visual e semântica necessárias. Próximo estudo neutro: mesmos conteúdos, iluminação e dimensões, comparação dos candidatos elegíveis nos dois temas, sem mudar default. Nenhuma mudança de Kotlin, tokens, shader, maturidade ou imagens. Matriz 48881340128 continuava em instrumentação.

### P0-06 — espécimes Android de gradiente mineral

Gerador debug deriva as oito amostras do auditor anterior, quantiza também extremos RGB8, revalida contraste mínimo 4,5:1 e exige sincronização byte a byte no preflight. MineralReviewActivity usa tipografia e geometria semântica existentes, conteúdo idêntico, três stops sólidos e pares de foreground do relatório; mostra cores semânticas canônicas separadamente. Não é o renderer procedural de SpatialSurface, não muda produção, não compara shader nem aprova variação. Teste instrumentado prepara oito PNGs/API, verifica bounds visíveis; coletor exige arquivo e sucesso da instrumentação. Quatro testes Python e check do gerador passaram, bash -n passou. Kotlin/capturas ainda pendentes. Matriz 48881340128 em instrumentação no SHA anterior; não cancelar. Sem alteração de maturidade.
