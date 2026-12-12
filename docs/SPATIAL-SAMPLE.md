# NOUS Spatial Sample · especificação R61

Aplicativo Android independente `com.felipeserver.nous.spatial.sample`, mínimo API 29. Distribuição com `LibraryActivity` como único launcher. Na base de referência, quatro editores públicos no Sample, G25, G27, G30 e G32. Os 37 destinos são o plano do catálogo. Não publicar placeholders, antigas rotas de gravação, cartões sem interação ou seletor de apps. Manter as fixtures históricas fora do APK normal. Preservar as regras de assinatura abaixo.

## S1 · Encontrar

**Biblioteca, Exemplos, Laboratório** são os três destinos. Começar na Biblioteca. Em compacto usar barra contínua, em amplo rail. Ajustes de tema e acessibilidade ficam no topo, com nome acessível. Um só acesso por tela a cada ação. Usar [receita V05](NOUS-ACABAMENTO.md) em LibraryActivity.kt.

- Primeira dobra em ordem de leitura. Marca pequena, ajustes, título Biblioteca, busca e primeiras amostras. Margem horizontal 20 dp como ensaio. Um único eixo de texto, 24 dp entre blocos. Sem slogan, versão, contagem de APIs ou cartão de apresentação.
- Com as quatro famílias iniciais usar lista direta. A candidata R66 apresenta miniaturas estáticas e deixa os nomes de API pesquisáveis. Os filetes entre itens usam um pixel físico e acompanham o recuo de texto em RTL. Quando houver grupos substanciais, restaurar seções pelo índice canônico. Na pesquisa priorizar correspondência exata, depois prefixos e aliases. Dados técnicos são pesquisáveis sem aparecer no título. Manter teste de normalização, vazio, plural conforme suporte e consulta sem acentos.
- Miniaturas em espaço de 48 dp, conteúdo de 32–40 dp. Divisores mostram linhas com recuo, menu mostra três traços com um realçado, slider mostra trilho e peça, interruptor mostra seu encaixe. Reutilizar desenho canônico onde possível e corpo ilustrativo estático sem semântica filha. Nunca embutir controles clicáveis concorrentes ou shaders animados por linha.
- Nome e descrição curta a 12 dp da miniatura, alinhados à primeira linha. Começar com “Divisores — Separe partes de uma lista”, “Menus — Mostre ações junto ao item”, “Controles deslizantes — Ajuste um valor ou intervalo”, “Interruptores — Ative uma preferência”. Ocultar descrição redundante se o nome bastar. Altura flexível e mínima de 64 dp. Testar largura estreita sem reticências destrutivas.
- Um toque abre a ficha. Preservar consulta e posição por destino. Voltar fecha primeiro o elemento transitório, depois a ficha, devolve foco à origem e preserva a busca. Com teclado aberto respeitar o fechamento do IME. Restaurar na rotação e após recriação. Sem reempilhar o mesmo destino ao tocar novamente.

## S2 · Experimentar

Ordem vertical — seta de retorno com rótulo acessível e nome da seção, título editorial, exemplo vivo, ajustes pertinentes e detalhes técnicos recolhidos. O título se condensa no topo ao rolar. Em janela larga dispor demonstração e ajustes lado a lado se couberem. Garantir rolagem quando a fonte crescer. Nunca manter barra fixa sobre a última ação.

1. O primeiro controle manipulável da ficha é a própria peça. Começar em cena plausível sobre uma superfície calma. Evitar cartão dentro de cartão. Mostrar apenas uma instrução quando o gesto for pouco evidente.
2. Variantes usam linguagem humana e preservam IDs internos. Divisor Horizontal/Vertical com composição adequada. Menu com nota e ação na mesma linha. Slider Simples/Intervalo/Precisão. Interruptor Simples/Em lista/Tátil. Rótulos da API só em detalhes. A candidata R69 usa segmentos G07 quando há largura suficiente e campo com seta nas demais configurações.
3. Editar estado no exemplo. Eliminar o segundo controle Ligado e a frase de estado duplicada. Disponibilidade como ajuste independente. Exibir limites como propriedades distintas e identificadas. Em faixa não perder limites ao alternar variantes. Guardar estado por chave estável. Restaurar apenas a variante que está sendo testada e manter foco em nó válido.
4. Em “Detalhes técnicos” colocar assinatura, nome Kotlin, tokens, versão, material efetivo e referência aplicável. Ocultar mensagens de revisão interna da interface primária. Manter acesso aos dados de diagnóstico sem exigir leitura técnica para usar a peça.
5. Preservar marcadores e automação quando semanticamente equivalentes. Se um nó redundante desaparecer, migrar teste para a ação verdadeira na mesma rodada. Nunca usar nó invisível para satisfazer teste.

## S3 · Entender e comparar

- **Leitura.** Papel Fine Grain ou Laid sob o trecho, hierarquia editorial, ajuste de tamanho e ação discreta de marcar. Aumentar fonte preserva a frase em leitura. Sinalizar marca no próprio texto e oferecer desfazer sem repetir o estado em rodapé.
- **Escolha.** Manter três opções de aviso. Integrar indicador de seleção à margem, fundo mineral leve e uma única ação Aplicar. Diferenciar valor em edição do já aplicado. Confirmar sem cartão extra. Testar trocar, desfazer e voltar.
- **Precisão.** Um número no dial, duas maneiras de ajustar a mesma medida, ajuste fino acessível e reset discreto. Seguir V04. Mostrar textura sem brilho viajando com o ponteiro.
- **Laboratório.** Em SampleLaboratory.kt, MaterialReferenceLab.kt e P0StudyLab.kt priorizar a demonstração. Deixar o objeto no primeiro plano, controles de comparação abaixo e diagnóstico recolhido. Substituir mensagens internas por tarefas como “Toque em outra opção antes de terminar”. Usar nomes em português. Rótulos A/B/C podem acompanhar o nome descritivo em modo de comparação.
- **Materiais.** Trocar família e depois acabamento sem perder tema, cena, escala e posição. Doze acabamentos acessíveis. Comparar lado a lado em largura suficiente ou alternar A/B no mesmo retângulo. Fundos de leitura em movimento, imagem sintética, claro e escuro. Faixas, quadriculado, links Figma, IDs e dimensões em diagnóstico. Qualidade Completa/Equilibrada/Mínima mapeia para Full/Balanced/Minimal. Informar backend efetivo, inclusive bitmap ou opaco. Descartar resultados assíncronos antigos após troca rápida.
- **Movimento.** Oferecer Imediato, Contínuo e Tátil com o mesmo objeto e conteúdo. Controles acessíveis para repetir, interromper, inverter e reduzir. Evitar menus empilhados cobrindo o exemplo. Separar estudos de forma, tipo, densidade e estados do ensaio de gesto. Não adicionar quarto destino.
- **Prova de uso.** Instalação limpa → Biblioteca → buscar “interruptores” → pressionar, cancelar, alternar, mudar variante → voltar à consulta → limpar → Precisão → mudar valor → Laboratório → comparar Frost/Optical → reduzir movimento → voltar. Repetir em escuro e com rotação. Abrir última opção via teclado. Verificar ausência do legado também dentro do APK distribuído. Capturar a jornada sem exigir aprovação a cada parada.

Trusted CI builds of both the Catalog and Spatial Sample use the same NOUS PKCS12 signing configuration fetched from Bitwarden. CI verifies each APK against the registered universal SHA-256 certificate before uploading artifacts. Local builds and untrusted pull-request/emulator-only builds without signing credentials use the Android debug keystore and are not distributed as NOUS-signed releases. Older APKs signed with a different certificate cannot update in place; preserve app data before any migration.

Use the library project directly only inside this monorepo's sample. Consumer apps continue to use verified GitHub Packages artifacts.

## Automatic experimental APK distribution

After the build job passes and the raw APK is uploaded, Android validation's publish-spatial-sample job checks the artifact ID, source run/SHA, digest, signature and repository visibility. It publishes the original APK with SHA256SUMS.txt, signing.txt and build-info.json under the experimental tag resolved by the current branch workflow, with prerelease=true and latest=false. A successful release is a test delivery, not an owner-approved design or a guarantee of device tests. The old #68 pinned workflow is historical; do not rerun to publish new builds.

Public repository safety: previous distribution was private. If the repository is public, the owner must explicitly enable public sample distribution in Settings → Secrets and variables → Actions → Variables using NOUS_SPATIAL_ALLOW_PUBLIC_RELEASES=true. Until then the job reports the visibility blocker and retains the APK artifact; no public release is made. Repository visibility is never changed by this workflow. No production secrets or assets are bundled.

## Signing and update compatibility

The experimental Catalog's Gradle configuration matches main (source: 14a727f), including versionCode = GitHub workflow run number × 1000 + attempt and the CI versionName. Spatial Sample retains its independent application ID and experimental versionName. Trusted branch builds verify both APKs against the same registered signing certificate before artifact upload; incomplete signing credentials fail rather than silently falling back. The Catalog is not published as an experimental GitHub Release; the sample release rules and update.json remain unchanged. Matching signatures and higher version codes permit updates within the same Android application ID; older differently signed builds remain incompatible. Do not merge visual branches or change shared credentials to achieve signing compatibility.
