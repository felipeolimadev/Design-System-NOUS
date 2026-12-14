# NOUS · Forma, luz e movimento

**R131.** A [arquitetura](NOUS-RENDERING-ARCHITECTURE.md) resolve divergências técnicas de ensaios antigos. Preservar M02, coroa R124 sem trilha R123 e menu R129 até teste físico. O laboratório não ativa efeitos globais. Parâmetros novos são candidatos para comparação controlada.

Direção experimental de 12/12/2026 · R61 · Android Compose, Figma e Reference

## 1. O que alguém deve perceber

**Extensions of the mind.** Leia uma frase, escolha onde guardá-la, ajuste o corpo da letra e volte ao mesmo trecho. Cada ação precisa preservar a linha de raciocínio. A pessoa acompanha o objeto que mudou e sabe desfazer. A ambição de acabamento da Apple serve para cobrar coerência entre gesto, resposta, óptica e acessibilidade. O desenho é original do NOUS.

Três regras reconhecíveis mesmo em escala de cinza, sem marca e com transparência desligada.

1. **Página.** A superfície mais extensa é contínua e silenciosa. Uma coluna de texto, títulos Source Serif 4, ações Manrope. Reservar uma margem estreita para marcas de leitura, miniaturas e sinais de seleção. Sem caixas aninhadas para indicar seções.
2. **Encaixe.** O que recebe uma peça tem uma cavidade rasa. O que se move tem uma face levemente convexa e uma linha de luz que se interrompe antes do canto inferior. Usar essa relação no interruptor, no slider, no segmento e na seleção da navegação. A peça pode mover-se, o texto permanece legível e estável.
3. **Origem.** Toda superfície temporária ganha profundidade perto de quem a chamou. Ao dispensar, devolver foco, rolagem e contexto. Separar planos por oclusão e sombra antes de recorrer a desfoque.

**Teste de direção.** Colocar Leitura, Precisão e a ficha de Interruptores lado a lado. Cobrir logotipo e substituir a captura por tons de cinza. Deve ser possível apontar, nas três, onde está o conteúdo, qual peça recebe o toque e de onde vem a luz. Se a personalidade desaparecer, corrigir silhueta, tipografia, relevo e ritmo. Repetir em tamanho de uso. Ampliação serve para caçar artefatos.

## 2. Diagnóstico que orienta a próxima implementação

Gravação do proprietário, Sample 163.1, tema claro. Usar como referência de problemas. Gerar novas provas no HEAD para medir. Não inferir latência, desempenho físico ou estado do tema escuro do vídeo.

| Tempo | Leitura | Teste de saída |
|---|---|---|
| 00:00–00:05 | Marcador para divisor, busca de formulário, taxonomia mais forte que as amostras | Reconhecer as quatro famílias antes de ler a descrição |
| 00:07–00:13 | Âncora mínima e seletores idênticos a Restaurar. Título parcialmente oculto ao rolar | Ação, valor editável e reset distinguíveis. Título transfere hierarquia à barra sem duas metades sobrepostas |
| 00:15 e 00:21,2 | Retângulo de pressão aparece em torno de controles arredondados | Comparar imagens durante pressão, depois de arrastar para fora e após cancelamento |
| 00:20–00:24 | Três interruptores e estado textual duplicado. Marca muda cedo | Uma mudança por comando, uma fonte de estado, posição e sinal coerentes |
| 00:30–00:40 | Papel e instrumento convincentes. Percentual triplicado | Preservar papel e mostrador. Uma leitura numérica visível, gestos e teclado equivalentes |
| 00:45–01:09 | Metadados dominam. Frost e Optical próximos na carta de faixas | Distinguir difusão e transmissão em texto rolando e imagem sintética com a mesma exposição |
| 01:20–01:53 | Menus repetidos cobrem a prova. Retângulo em Lidos perto de 01:39,7 | Comparar duas opções sem encobrir o objeto. Pressão recortada ao segmento |

## 3. Construção de uma superfície

Valores abaixo são **pontos de partida de ensaio**. Resolver os tokens existentes primeiro. Registrar valor efetivo e diferença proposta em cada revisão. Não espalhar literais por composables, alterar defaults aprovados ou criar um tema paralelo. Geometria em dp, texto em sp, desenho convertido uma vez em px. Traço de um pixel físico é exceção explícita. Testar densidades fracionárias.

| Peça | Forma e profundidade iniciais | Repouso → contato |
|---|---|---|
| Página | Papel contínuo sem moldura, margem 20 compacta ou token 16/24 mais próximo | Permanece imóvel |
| Rebaixo | Raio 12, sombra interna superior de 1 dp com tinta a 6%, filete claro inferior | Escurecer localmente até 2 pontos percentuais se necessário |
| Peça pequena | Raio coerente com trilho. Face em porcelana, filete superior de até 1 px, contato a 1 dp | Encurtar sombra, reduzir reflexo sem trocar pigmento |
| Ação | Raio 12–14, conteúdo 16 dp das laterais, alvo mínimo 48 dp, altura expansível | Abaixar a face até 1 dp, manter o texto no mesmo eixo |
| Menu | Raio 16–18, margem de tela ≥ 12, distância da âncora 4–8 | Aparecer pela borda próxima, manter sombra externa integral |
| Folha | Raio externo 24–28 nas bordas livres, plano interno simples | Relevo acompanha o progresso do gesto |

### Receituário de desenho

1. Definir um único contorno a partir de Shape, tamanho, densidade e direção. Reaproveitar em fundo, máscara interna, resposta, conteúdo e verificação. Não recortar sombra externa ou anel de foco. Arredondar a posição de divisores ao pixel físico. Nunca desenhar detalhe negativo em tamanho zero.
2. Luz difusa fixa no alto à esquerda da tela. Usar vetor normalizado aproximado (−0,45, −0,89) no plano da tela. RTL inverte navegação e valores direcionais, a luz permanece. Usar uma só fonte por cena. Proibido simular inclinação permanente pelo giroscópio.
3. Desenhar de trás para frente. Sombra ambiente, contato, base opaca ou captura do fundo autorizado, acabamento, luz de borda, resposta de estado, conteúdo nítido e foco externo. Uma única implementação de sombra por papel. Desativar elevação duplicada do host se o desenho próprio já fornece sombra.
4. Ensaiar peça com contato (deslocamento vertical 1 dp, suavidade 2 dp, tinta 10%) e ambiente (3 dp, 8 dp, 5%). Menu elevado começa em (1, 3, 10%) e (6, 16, 8%). Interpretar suavidade como extensão visual alvo, calibrar para o motor real. Se a sombra for percebida antes da peça, reduzir opacidade. Evitar dois halos concêntricos. Usar sombra nativa simples onde o custo não compensar.
5. Para uma borda direcional, normal externa n e luz L, intensidade = max(0, n·L)². Usar máscara estreita suavizada no interior da forma. Limitar branco a 12% na porcelana clara e iniciar com metade no escuro. Permitir energia zero no lado oposto. Um gradiente recortado fornece a versão barata. Rebaixo inverte o lado do realce. Sem moldura branca contínua.
6. Escuro começa em papel de tinta quente. Elevar o valor da face antes de aumentar sombras. Manter grafite distinto do fundo. Diminuir granulação clara, evitar bordas neon. Calibrar as duas polaridades independentemente. Comparar texto, ícone, limite necessário e foco contra pixels compostos.
7. Tipografia por função. Título principal 34/40, título de leitura 24/30, item 16/22, leitura 16/24, apoio 14/20, metadado 12/17. Usar o token equivalente. Numerais tabulares para valores. Evitar legenda funcional abaixo de 14 sp. Com fonte ampliada permitir quebra e crescimento. Alinhar pela primeira linha de texto, inclusive com miniaturas. Começar em 8 dp entre rótulo e controle, 16 entre escolhas, 24–32 entre seções.

## 4. Motor e texturas

### Antes de alterar

Localizar em designsystem/src/main os arquivos `SpatialMaterialPolicy.kt`, `SpatialRolePolicy.kt`, `SpatialFoundation.kt`, `SpatialProceduralMaterials.kt`, `SpatialReferenceOptical.kt` e o ponto de desenho do controle. Rastrear do chamador até o pixel. Anotar no relatório material resolvido, preset, qualidade solicitada/efetiva, host, backend e motivo de degradação. Uma etiqueta “Haze solicitado” não prova o caminho efetivo.

- Alterar primeiro uma cena neutra com os materiais existentes aplicados às peças reais. Se o problema for uma superfície opaca sobre o material, corrigir a camada antes de retocar a função de ruído.
- Preservar `tokens/nous.tokens.json` e geradores como cadeia canônica. Se necessário, prototipar parâmetros privados, documentar unidade, intervalo, polaridade, fallback e proprietário de cada um. Regenerar derivados ao promover tokens pelo fluxo existente.
- O motor opaco atual seleciona Paper, Porcelain, Graphite e Mineral. Preservar as entradas `pigment`, `extent`, `pixelDensity`, `kind`, `preset`, `finish`, `safe` e a correspondência Android/Web. Frost e Optical têm caminho óptico separado. Não atribuir a um shader opaco a leitura de pixels externos.
- Na implementação atual, converter coordenada local para dp uma vez, manter extent na unidade esperada e ancorar a textura ao objeto. Aplicar variação assinada ao pigmento conforme o programa canônico, limitada a [−safe.x, safe.y]. Manter cor opaca nesse estágio. Não misturar alfa pré-multiplicado duas vezes. Preservar o modelo sRGB de `safeAlpha`. Mudança de espaço de cor exige atualizar e testar o limite e a ponte juntos.
- O limite calculado com título e legenda protege apenas as hipóteses desse cálculo. Medir também ícones, seleção, texto em movimento e camada óptica final. Se o limite zerar o relevo, preservar legibilidade e resolver separação com geometria. Nunca elevar o teto para forçar textura.

### Ensaios por material

Separar intensidade de textura, cor e relevo. Nos estudos abaixo, amplitudes em pontos percentuais representam mistura local em direção à tinta ou à luz, sempre abaixo do limite seguro. Avaliar primeiro o preset existente. Não empilhar esta receita sobre acabamento equivalente.

| Acabamento | Procedimento de calibração | Rejeitar se aparecer |
|---|---|---|
| Paper Smooth | Base de leitura longa. Começar com ruído centrado de baixa amplitude, até ±0,6 ponto, sem fibra identificável. Uma página por plano | Pontos pretos, granulado de câmera, grade entre células |
| Fine Grain | Misturar duas escalas estáveis, aproximadamente 1 e 3 dp, pesos 0,7 e 0,3. Começar em ±1,2 ponto. Atenuar quando a menor escala se aproxima de 2 px por ciclo | Cintilação durante rolagem, “areia” atrás de letras |
| Fiber | Alongar o campo secundário em uma direção com pequenas variações lentas. Fibras raras de 6–14 dp integradas ao grão | Riscos retos recorrentes ou efeito madeira |
| Laid | Vergê com espaçamento de teste 3–5 dp, intensidade menor que o grão, pequena irregularidade determinística. Reservar para leitura curta ou folha especial | Moiré, linhas confundidas com pauta |
| Pressed | Variação larga de pressão com transição suave. Concentrar relevo perto das bordas externas, manter centro calmo | Manchas, aspecto sujo ou vinheta pesada |
| Porcelain Matte | Cor compacta, apenas gradiente amplo e pouca borda. Botões de baixa ênfase | Plástico cinza uniforme |
| Satin | Face convexa com luz ampla no terço superior, queda discreta no inferior. Ensaio de mistura +3/−2 pontos. Controles móveis e secundários | Faixa separando duas cores ou cápsula cromada |
| Glazed | Reflexo mais estreito que Satin, restrito ao ombro superior. Deslocar o reflexo até 1 dp com pressão. Usar em uma peça focal | Reflexo passando pelo rótulo ou brilho automático |
| Graphite | Base profunda, variação lamelar direcional estável. Comparar escalas 2 × 12 dp e 3 × 18 dp. No dial, luz fica na tela enquanto o índice gira | Metal escovado excessivo, riscos brancos ou mostrador girando inteiro |
| Mineral | Pigmento oliva ou argila com variação ampla de 18–36 dp modulada por grão fino. Reserva para ação principal e seleção | Camuflagem, mármore, saturação que prejudica texto |
| Frost | Difusão forte, detalhe fino do fundo desaparece, massas de cor persistem. Testar blur equivalente a 12–18 dp, deslocamento mínimo | Segundo texto legível atrás da legenda |
| Optical | Maior transmissão e menos difusão, ensaio 4–8 dp. Se o backend permitir, limitar desvio à faixa interna de 4–8 dp da borda, pico inicial 1–2 dp decaindo a zero no centro | Duplicação de letras, franja RGB, refração sobre conteúdo próprio ou vazamento de borda |

O ensaio R96 em `SpatialReferenceOpticalSurface` usa 16 dp de difusão no Frost e 6 dp no Optical em Full. Balanced usa 12,8 dp e 5,2 dp, respectivamente. O deslocamento informado ao backend fica abaixo de 1,8 dp com o preset Optical e o ensaio desliga a dispersão RGB. A R108 configura o perfil Edge do Haze 2.2 com faixa nominal de 4 dp no Frost e 6 dp no Optical, caindo a zero para o centro. A R111 ensaia véu Frost de pelo menos 80% no espécime, sem empilhar outro acabamento. Conferir a queda em pixels, a continuidade das massas e o resíduo de texto antes de aprovar.

### Execução e custo

- Para grão, usar função determinística em coordenadas locais com semente constante. Interpolar amostras vizinhas suavemente. Começar com duas escalas no máximo. Manter frequência física independente da largura. Quando o objeto crescer, revelar mais textura em vez de esticar o bitmap. Testar mesma região antes/depois da mudança de largura.
- Cachear objetos de desenho com `drawWithCache` ou mecanismo existente por tamanho, densidade, acabamento, tema e demais entradas estáveis. Separar objetos mutáveis por instância. Evitar criar shader, Path, Brush, array ou bitmap a cada quadro. Não compartilhar uniforms mutáveis de dois controles. Ler progresso no desenho, manter o grão estático e mover somente máscara, luz ou peça. Medir antes e depois.
- Em repouso, zero relógios decorativos, varreduras e repintura induzida por tempo. Pausar trabalho fora da tela e em background. Recortar a região afetada. Uma fonte Haze por host, com conteúdo separado do efeito. Evitar capturar elemento em sua própria fonte, repetir blur por linha ou aplicar blur ao texto.
- API 33+ acelerada e compatível admite programa opaco e, separadamente, óptica quando disponível. Para API 29/31, preview, host ausente ou falha do backend, respeitar a política de cada capacidade. Substituir óptica por base opaca, gradiente e borda. Falta de host de vidro não obriga desligar textura opaca suportada. Transparência reduzida elimina amostragem. Movimento reduzido elimina deslocamento decorativo. Testar as preferências independentemente.
- Janelas independentes de menus, diálogos e folhas usam superfície sólida. Não simular captura com screenshot. Full usa receita validada, Balanced simplifica detalhe e amostras, Minimal conserva cor, encaixe, sinal, foco e contraste sem depender de shader. Documentar o que de fato muda. Não oferecer seletor sem efeito.
- No Wasm, validar texto, uniforms, cálculo de segurança, fallback, densidade e recorte no `WebShaderBackend`. Conferir dez acabamentos procedurais em ambos os temas e óptica à parte. Não declarar equivalência por screenshot estático. Inspecionar perda de contexto e fallback, sem nova implementação dos componentes em HTML.

Referências técnicas para implementação — [AGSL](https://developer.android.com/develop/ui/views/graphics/agsl/agsl-quick-reference), [desenho Compose](https://developer.android.com/develop/ui/compose/graphics/draw/modifiers), [animação Compose](https://developer.android.com/develop/ui/compose/animation/customize). Usar as APIs da versão fixada no projeto.

## 5. Movimento ligado ao gesto

### Caminho obrigatório

Rastrear `NousMotion.kt`, `NousInteraction.kt`, `SpatialRolePolicy.kt` e overrides locais. Reutilizar as [curvas e o relógio da ficha](NOUS-M3.md#identidade-de-movimento-nous). Uma única fração dirige posição, borda e sombra de cada evento. Um contato e uma seleção são eventos distintos. Valor aceito pelo chamador é a fonte semântica. O desenho pode alcançá-lo por animação. Nunca adiar callback até o final.

1. Manter `MutableInteractionSource` lembrada por identidade estável no nó que já possui `clickable`, `selectable` ou `toggleable`. Observar pressão, foco, hover e arrasto conforme o papel. Tratar Release, Cancel, saída, perda de janela, remoção e desabilitação. Nenhum segundo detector disparando a mesma ação.
2. Localizar o dono da indicação retangular isolando pai e filho por vez. Quando houver indicação própria equivalente, suprimir somente a indicação padrão daquele nó com a sobrecarga compatível e desenhar resposta na máscara da face. Manter o alvo externo ≥48 × 48 dp e foco externo independente. Proibido remover indicação globalmente ou reduzir o alvo à peça.
3. Ao pressionar, ensaiar 90 ms com Bézier (0.20, 0, 0, 1). Para p entre 0 e 1 testar sombra de contato multiplicada por (1 − 0,55p), luz por (1 − 0,35p). Só introduzir compressão se insuficiente, até 1 dp por borda. Não escalar texto ou recortar foco. Soltar antes do fim parte do quadro atual.
4. Soltura tátil em 180 ms ou mola crítica de rigidez 900 e amortecimento 1, uma opção por propriedade. Gesto direto sem tween. Para painel usar referência de mola 400/1. Conservar velocidade quando a API e a unidade permitirem. Em inversão cancelar o destino anterior e partir da posição atual. Não enfileirar animações ou criar corrotina por pixel.
5. Entrada espacial em 240 ms com Bézier (0.16, 0.80, 0.24, 1). Expansão de página em 320 ms. Saída curta em 160–180 ms se a origem sumiu. Usar janelas de progresso da ficha. Ocluir só o que de fato ficou atrás. Sem zoom generalizado, cascata item por item ou quique no repouso.
6. Preferência local reduzida ou duração do sistema zero leva diretamente ao estado final, sem deslocamento, atraso, deformação ou atraso de foco. Usar no máximo troca tonal imediata. Na web reagir a mudanças de preferência enquanto a página está aberta. Uma confirmação háptica por mudança válida e intencional, respeitando preferência e disponibilidade. Sem pulso em cancelamento, recomposição, restauração automática ou valor contínuo.
7. Provar A→B→A e A→B→C, mudança externa durante o gesto, interrupção a 25/50/75%, toques rápidos, inversão RTL, cancelamento ao rolar, perda de foco e rotação. Para molas medir tempo até repouso. Capturar relógio pausado no início, meio e fim e vídeo em tempo real com animações ligadas. Não usar duração fixa como única verificação.

## 6. Ordem de implementação e peças de referência

Cada item exige integração no caminho utilizado pelo Sample. Atualizar a ficha G, a linha de movimento e a prova neutra juntas quando o comportamento mudar. Comparar A e B com uma mudança por ensaio. Remover alternativas experimentais sem valor depois de decidir.

### V01 · Limpar o contato

Investigar `NousInputs.kt / NousSwitch` e `NousSwitchTrack`. A caixa externa 80 × 48 da base R60 recebe toggleable. Não a reduzir. Reproduzir a pressão primeiro. No seletor do vídeo investigar **P0StudyLab.kt**, inclusive opção A imediata e os outros caminhos. Conferir separadamente `NousAdvancedNavigation.kt / NousSegmentOption` e `LibraryActivity.kt / SampleNavItem`. A tela de estudos tem código próprio. Corrigir o caminho realmente executado. Inspecionar também o estado pressionado de linhas inteiras.

Registrar duas máscaras nos testes. A primeira contém a peça e sombra autorizada, a segunda cobre o restante do alvo. Comparar repouso e pressão no mesmo quadro estático sem indicador de toque do gravador. Fora da primeira máscara não deve surgir preenchimento retangular. Testar foco em captura separada. Confirmar que toque na margem ainda aciona uma vez, arrastar para fora cancela e controle desabilitado ignora toque. Preservar G32/M02 como controle de regressão.

### V02 · Um objeto, uma luz

Aplicar primeiro em uma ação secundária e no manipulador do slider dentro da mesma cena. Desenhar A com base atual, B com borda direcional e contato, C acrescentando acabamento Satin. Comparar claro, escuro, Minimal, texto 200% e custo. Escolher a solução mais simples que preserve profundidade. Extrair para implementação interna compartilhada apenas após comparar os dois usos. Manter separadas semântica, geometria e pintura. Não criar uma classe pública por material.

A R64 mantém os defaults e usa um estudo interno dos controles reais. Em B, o ensaio usa uma borda interna de 1 px de luz no alto à esquerda e elevação nativa de 1 dp. Em C, Full acrescenta o shader Satin canônico quando elegível, Balanced usa um gradiente (+3/−2 pontos no claro e +1,5/−2 no escuro), e Minimal usa a cor base com a borda e o contato. Full sem backend cai no gradiente. As três condições são opacas. O alvo, o rótulo, o estado e a fonte de luz permanecem comparáveis. Na R85, B e C testam um contorno de 1 px, com piso de 0,5 dp em alta densidade. A borda de luz acompanha o novo recuo, conservando a cor de limite, a sombra e o mesmo shader. A base A conserva 1 dp. Comparar em tamanho de uso e verificar se o limite continua legível antes de selecionar.

A R119 acrescenta somente à face B (Directional, Full/Balanced) um gradiente amplo em luz fixa de tela: +6/−5 pontos no claro, +5/−4 no escuro; meio neutro a 43%. Cada extremo retorna à base se não preservar contraste de 4,5:1 e a polaridade da tinta. O limite funcional, geometria, sombra e acabamento C ficam intactos; Minimal e A não mudam. O objetivo é separar percepção de volume do filete de borda. Comparar a 1× com R85 usando as mesmas capturas do botão e thumb; se o gradiente parecer plástico ou competir com o texto, rejeitar ou recalibrar. Nenhum default promovido.

### V03 · Ações e escolhas

- **G02/G06** em `NousActions.kt`. Primário mineral opaco de alta legibilidade. Secundário acetinado com sombra curta. Terciário em tinta. Uma ação dominante por contexto. Usar largura de conteúdo quando possível. Reservar tamanho em processamento e bloquear repetição. Ícone 20–24 dp em alvo 48. O texto nunca encolhe ao pressionar.
- **G07** em `NousAdvancedNavigation.kt`. Trilho único rebaixado, recuo 3–4 dp. Seleção em porcelana acetinada e marca com espaço reservado. Sem moldura por opção. Para vizinhas, interpolar limites medidos do indicador em 180–220 ms. A R97 ensaia mola crítica para preservar velocidade ao inverter e mede o tempo real antes de calibrar. Ao saltar uma opção, transferir a iluminação diretamente ao destino e revelá-la localmente. Em fonte grande ou pouco espaço, usar lista de escolha única. Preservar semântica e ordem.
- **Seleção de variante** em `NousExtraInputs.kt` e nos editores. Duas ou três escolhas curtas usam G07 se couberem. Demais usam campo com rótulo persistente, valor alinhado ao início e indicador de expansão no fim. Reset discreto disponível quando algo mudou, com descrição localizada. Não mudar a altura do exemplo ao restaurar.
- **G27** em `NousSurfaces.kt`. Alinhar âncora ao título da nota, alvo confortável. Menu opaco de porcelana em janela separada, alinhado à borda lógica da âncora. Calcular limites úteis antes de abrir. Revelar superfície 96→100% em 180–220 ms sem distorcer texto, pivô na borda mais próxima. Se não couber, inverter direção e permitir rolagem interna. Testar quatro cantos, IME, teclado, Escape, Voltar e retorno de foco.

### V04 · Instrumentos

- **G30** em `NousInputs.kt`, `SpatialControls.kt`. Manter o mecanismo de gestos e acessibilidade Compose. Testar trilho 5–6 dp, rebaixo contínuo, preenchimento mineral sem lacuna, disco Satin 20–22 dp. Ao arrastar elevar apenas a peça e aumentar a face até 2 dp. Centro matemático acompanha valor até os extremos. Verificar mínimo, máximo, degraus, faixa sem inversão, sobreposição, RTL, teclado e SetProgress. Expor um valor por peça aos serviços de acessibilidade. Feedback discreto por passo significativo, sem pulsos contínuos.
- **G32** em `NousInputs.kt` e `SpatialTactileSwitch.kt`. Preservar disco, silhueta e posições M02. Vincular pigmento, sombra e símbolo à mesma fração. Na proposta de teste reduzir símbolo antigo entre 0,25 e 0,48, revelar o novo entre 0,52 e 0,75. Evitar check completo quando o disco ainda está no extremo desligado. A proposta R107 liga a cor do disco e do trilho à posição. Um contorno local sustenta a silhueta quando os pigmentos se aproximam. Com redução, trocar imediatamente. Comparar com aprovado sem substituir referência até aceite.
- **G32 · R120 (proposta isolada)**. Mantém o M02 como padrão, sem promover mestre ou baseline. No candidato, a cavidade escurece no alto até 18% e recebe luz inferior até 10%; disco com gradiente radial fixo na tela (+14/−12%), sombra de contato 2→1 dp. Extremos retornam à cor base se comprometerem a polaridade ou contraste; quando o contorno funcional é necessário, conserva a pintura M02. A geometria, o alvo, a semântica e os sinais continuam os mesmos. Capturar A/B lado a lado em claro e escuro: repouso, pressão, cancelamento, meio da transição, ligado, retorno e restaurado. Provar a 1× e em escala de cinza antes de escolher. Medir custo do gradiente em aparelho; sem novo shader ou háptica nesta fatia.

- **Precisão** em `SampleScenes.kt`. Preservar o mostrador, as divisões e a textura. Uma leitura central com numerais tabulares. Ponteiro e trilho compartilham o mesmo estado. Não repetir percentual acima e abaixo. Oferecer ajuste fino com menos/mais de 48 dp e descrições do passo. Testar retorno de 95 para 50, limites, dedos fora do arco e mudança de orientação. Sem giro da iluminação.

Na R67, a cena Precisão mostra o valor apenas no mostrador. O ajuste linear continua acessível, e os botões informam o passo de cinco pontos e se acomodam em mais de uma linha. O candidato conserva o disco e as divisões da referência.

### V05 · Busca, página e navegação

- **G29/G34** em `NousInputs.kt`. Fundo rebaixado de papel com luz inferior. Lupa alinhada ao texto. Ao focar, reforçar contraste e anel externo, mostrar limpar se houver valor. Preservar edição, seleção, IME, atalhos e foco. Testar consulta sem acento, vazio, nenhum resultado, limpar e Voltar. Erro possui mensagem e sinal além de cor.
- **G13/G15/G18/G37**. Conferir `NousNavigation.kt` e o renderizador local `SampleNavItem`. Compor uma barra contínua no limite inferior, sem cápsula flutuante adicional. Plano sólido em repouso. Quando conteúdo rolar atrás e existir host elegível, testar Frost contido com filete superior. Manter opacidade se o efeito não ajudar. Deduzir inset uma vez. Em largura ampla, converter para rail com seleção e foco preservados.
- Indicador ativo por pequeno encaixe sob o ícone e traço curto de tinta junto à legenda. Ensaiar primeiro só o encaixe. Descartar o traço se redundante. Legendas sempre presentes. Diferenciar destino por peso e silhueta. Usar livro aberto, composição de páginas e instrumento de laboratório. Preferências têm símbolo distinto. Desenhar no grid de ícones existente, testar a 20/24 dp e conferir reconhecimento sem legenda.
- **G25/G26**. Separador de 1 px físico no caso fino. Recuo acompanha coluna do texto. Remover linha se margem já comunica grupo. Miniatura herda acabamento do controle, sem foco filho. Preservar leitura de lista e ativação por teclado. Ao rolar, condensar título para a barra entre limites medidos, sem duplicar anúncio ou cortar glifos.

## 7. Portão de qualidade

| Prova | Como julgar |
|---|---|
| Legibilidade | Medir pior caso composto em ambos os temas, texto comum ≥4,5:1, texto grande e sinais funcionais necessários ≥3:1. Testar extremos do fundo e quadros intermediários. Sem inferir contraste pela captura comprimida |
| Ergonomia | Alvos ≥48 dp, foco visível, uma ação por gesto, rótulo e estado lidos uma vez. Verificar teclado, TalkBack, RTL e fonte 100/130/200%. Sem dependência exclusiva de cor, vibração ou som |
| Arte | Comparar começo e fim a 1×. Procurar halo duplo, serrilhado, banding, moiré, ruído que muda parado, texto borrado, foco cortado, realce errante e cor instável |
| Adaptação | Compacto 320/360 dp, intermediário 600 dp e amplo 840 dp, paisagem, janela redimensionada, teclado aberto, bordas de sistema. Registrar dimensões obtidas |
| Desempenho | Fixar dispositivo, build, carga, taxa real e temperatura semelhante. Aquecer. Executar pelo menos cinco repetições comparáveis A/B sem gravador, rolar e ajustar por 10 s cada. Usar infraestrutura nous-benchmark ou trace disponível, relatar p50/p95/p99, atrasados e alocações. Comparar também quadro frio e repouso |
| Custo aceitável | Referência de tela 16,67/11,11/8,33 ms a 60/90/120 Hz. Investigar regressão repetível superior a 5% no p95 ou aumento de atrasos. Repetir se ruidoso. Se persistir, limitar área, reduzir camadas ou escolher acabamento mais barato. Contagem de quadros de vídeo não mede GPU |
| Entrega | PNGs reais antes/depois, vídeo com movimento, roteiro, SHA, tema, API, backend efetivo e links. Se hardware indisponível, deixar desempenho, óptica e sensação física pendentes. Não promover baselines automaticamente |

**Critério final.** Conferir ao lado de duas peças vizinhas. Se a superfície chamar atenção antes da palavra, reduzir textura. Se o toque parecer uma mancha, corrigir máscara. Se o estado depender do último quadro, corrigir semântica. Se o desenho só funcionar em Full, aperfeiçoar Minimal primeiro.


## R122 · Contato G02
Candidato interno para botão secundário direcional Full/Balanced: perímetro reservado de 1 dp, deslocamento vertical de até 1 dp sem escalar nem medir novamente o conteúdo, sombra 1→0 dp, cruzamento de duas luzes opacas com polaridade e contraste guardados, reflexo de borda atenuado. Entrada 90 ms e retorno criticamente amortecido; redução de movimento usa snap. Confirmação háptica única na ação aceita via adapter existente, nenhuma no cancelamento, desabilitado ou loading. Não promover default, Satin, Minimal, outros botões ou consumers. Comparar pixels reais e tamanhos de rótulo/alvo em claro, escuro e 200% com redução de movimento. Medir háptica e GPU em aparelho antes de promover.


## R123 · Instrumentos G30
Candidato isolado: slider simples com cavidade decorativa de 8 dp, sinal ativo original de 6 dp, thumb convexo de 20 dp e luz fixa; contato por press/drag do Material3 reduz brilho e sombra 2→1 dp, sem reescalar, mudar hit target ou interpolar valor. Dial preserva raio, escala, ponteiro e gesto, mas ganha cavidade e coroa radial com luz de tela e resposta ao arraste. Tons decorativos conservam polaridade e piso de contraste. Haptic Selection já existente no dial continua; nenhum pulso novo no slider contínuo. Range slider, defaults, API de dial e consumidores intactos. Teste de comparação nativo em claro, escuro e RTL/200%/redução de movimento: arraste real, extremos, restauração exata, dimensões estáveis. Validar GPU e háptica física antes de promover.


## R124 · Coroa silenciosa G30
O proprietário rejeitou a trilha periférica do dial R123. Candidato independente: retirar ambos os arcos, as 25 divisões e a cápsula do valor; manter dial de 148 dp, disco neutro opaco com raio 85,5%, cavidade estreita, nove marcas separadas do disco, índice curto e leitura técnica central sem placa. Oliva no índice quando contraste permite, fallback funcional. Luz fixa, atenuação durante contato, sem textura giratória. Não alterar slider, matemática, alcance, botões, semântica, háptica, R123 de comparação ou defaults. Comparar R123 × R124 em claro, escuro e RTL/200%, arraste, limites e retorno. Aceite e desempenho físico pendentes.


## R125 · G27 menu de origem
Candidato LocalNousMenuOriginStudy separado da API/default nativo. Popup focusable opaco, posicionamento lógico a partir da âncora, inversão/clamp na janela, rolagem interna e largura limitada. Superfície revela extensão 96→100% em 200 ms, grupo de ações em 160 ms com atraso de 40 ms; sem escala de texto, fade de contraste ou transferência entre janelas. Fechamento 140 ms com bloqueio de gestos/teclas durante saída; Escape e dismiss encaminhados ao proprietário. Redução de movimento snap. Porcelana opaca com gradiente limitado pelo contraste. Manter provas nativas existentes e adicionar unidade de geometria, quatro testes de menu, 18 capturas por API. Teclado/IME, retorno físico de foco e vídeo ainda requerem verificação específica do candidato.


## R126 · G27 morfismo físico (D3 Motion Pro)
Fonte fornecida pelo proprietário: d3motion-pro/SKILL.md, references/motion-engine.md (soft 260/24, fade 420/32), references/interactions.md (Morph Island, Morph Tooltip), references/design-tokens.md (raios concêntricos) e ui-patterns.md (evitar layout jitter, respeitar redução de movimento). Adaptar mola de massa 1 para Compose com ζ=c/(2√k); preservar tokens e paleta NOUS. Proposta LocalNousMenuMorphStudy separada da R125: superfície opaca real, outline arredondado nasce em 38%×22%, cresce pela borda medida da âncora e retorna ao raio de menu 16 dp (interpolação 24→16 limitada à metade da menor dimensão). A mola soft controla geometria, fade controla revelação do grupo, limitada ao progresso do painel com defasagem de fase; conteúdo não escala nem perde contraste por alpha. Recorte em vez de reflow; preservar popup, âncora, scroll, redução de movimento e fechamento. Sem efeitos SVG goo, dependência JS ou transferência falsa entre janelas. Capturas reais devem provar diferença de pixels nos quadros intermediários de abertura/fechamento, com tamanho do alvo invariável. Manter R125 e M3 para regressão e comparação. Vídeo contínuo, teclado/IME, TalkBack e GPU física pendentes.


R127 · Captura G27: sincronizar relógio lógico e apresentação real de janela com três callbacks de Choreographer, timeout explícito. Amostrar três instantes fixos de abertura e fechamento (80/112/144 ms), exigir diferença material dos dois extremos e tamanho de ação invariável em todas as amostras de abertura; sem relaxar o limiar RGB. Não confundir sincronização de captura com medição de fluidez ou desempenho físico.


R128 · A comparação de pixels G27 deve utilizar dois buffers de uma linha, sem redução de resolução. Preservar exatamente o recorte, comparação ARGB e limiar >200 pixels; não alocar arrays de tela inteira em emuladores com heap Java limitado.


## R129 · G27 acabamento de continuidade
Proprietário autorizou refino artístico da R128: borda da superfície inteira prematura, glifos parcialmente recortados e relação fraca com âncora. Candidato LocalNousMenuPolishedStudy separado: fundo de porcelana e contorno interno desenhados pelo mesmo RoundRect; não usar borda padrão Surface neste candidato, sombra de painel completo somente após geometria completa. Dimensões iniciais e centro horizontal vêm da âncora medida, gap candidato 2 dp, crescimento até dimensão final no mesmo popup. Mantém molas D3/Compose. Ações medidas durante toda transição, grupo inteiro revelado quando corpo >=98,5% e ações >=96%, sem fade de contraste ou recorte de glifo; ocultar de acessibilidade e bloquear entrada enquanto invisível, Escape permanece. Redução de movimento preservada. R128 e R125 continuam comparações. Teste geométrico e quatro provas adicionais, 18 novos PNGs por API. Revisar o grupo em movimento real antes de promover; não confundir presença de quadro intermediário com fluidez física.
