# Arquitetura de renderização e interação

14/12/2026 · R131 · base [45a9297](https://github.com/felipeolimadev/Design-System-NOUS/commit/45a9297c9b5aef7a38f32addb59df7093f030967) · proposta documental, sem implementação

[Auditoria](NOUS-EXTERNAL-REUSE-AUDIT.md) · [Arquitetura](NOUS-RENDERING-ARCHITECTURE.md) · [Procedência](NOUS-THIRD-PARTY-INTEGRATION.md) · [Fila](NOUS-INTEGRATION-ROADMAP.md) · [Execução](NOUS-ASTRA-TO-SOL-HANDOFF.md) · [Provas](NOUS-INTEGRATION-VALIDATION.md)

## Contrato de decisão

Se construído hoje, o NOUS começaria com matemática pequena e pura em Kotlin, estado e semântica no Compose, uma fonte Haze por plano elegível e adaptadores gráficos mínimos. A biblioteca existente já possui essas peças. Não criar módulos Gradle, backend genérico plugável, singleton de captura ou reescrita KMP. Esta especificação descreve a evolução interna. Os tipos novos são propostas, não APIs existentes.

| Dono | Entradas e saídas | Limite |
|---|---|---|
| Foundation | tokens, paleta, escala, tema, preferências → valores semânticos | sem captura nem estado de gesto |
| Geometry | tamanho, densidade, RTL, âncora, limites e fração → contorno e máscara | coordenadas locais em px, insets consumidos uma vez |
| Adaptive Rendering | capacidade, intenção, faixa de fundo e segurança → plano imutável | sem Haze, View ou Bitmap no contrato |
| Materials | plano, perfil, sinal e acabamento → face, tinta, borda, sombra | distinguir pigmento de transparência |
| Optical Backend | HazeInput.Sources e GlassStyle no host atual → vidro ou base segura | Haze exclusivo para óptica, nenhuma segunda lente |
| Motion | estado aceito, origem, velocidade e redução → frações visuais | não gera callback de domínio |
| Interaction | InteractionSource, posição e gesto nativo → pressão/arrasto/cancelamento | único dono do hit test |
| Haptics | transição aceita e origem → intenção deduplicada | atuador somente no adaptador Android |
| Components | estado externo e slots → ação, foco, semântica e desenho | sem API pública de backend, controles sem estado paralelo |
| Platform | Android e Skiko traduzem capacidade, relógio e recursos | nenhuma decisão de aparência exclusiva de plataforma |
| Diagnostics | observação de mudança de plano e contadores em QA | sem pixels, textos de usuário ou logs por quadro em produção |

Fluxo de leitura — componentes recebem estado → geometria e política resolvem plano → material pinta → conteúdo e foco. Fluxo de escrita — gesto nativo → proposta → estado confirmado pelo chamador → semântica e retorno único → física visual. Diagnóstico só observa. Nenhum readback do resultado alimenta o próprio efeito.

### Interfaces internas propostas

```kotlin
// Esquema de contrato. Não criar uma fachada pública.
internal data class Capabilities(val optical: Boolean, val procedural: Boolean,
    val sameHost: Boolean, val accelerated: Boolean, val lowMemory: Boolean)
internal data class BackdropRange(val minY: Float, val maxY: Float,
    val busy: Float, val generation: Long, val sampledAtMs: Long, val bounded: Boolean)
internal enum class Path { Solid, Procedural, Glass }
internal data class RenderPlan(val path: Path, val finishId: String,
    val ink: Color, val protection: Float, val reason: String)
internal fun resolvePlan(intent: SurfaceIntent, caps: Capabilities,
    background: BackdropRange?, previous: RenderPlan?): RenderPlan
```

SurfaceIntent interno agrupa material, camada, qualidade, dimensões px, palette, perfil Classic/Spatial/Reference, preferência de transparência e alto contraste. Tempos monotônicos injetados no controlador. Passar apenas amostra válida para a função pura. reason é enum interno ou string estável testada, nunca texto de UI. Manter parâmetros e nomes públicos. O adaptador clássico resolve perfis antigos. O espacial preserva SpatialFinishPolicy e SpatialOpticalPolicy. O ensaio Reference conserva seu perfil explicitamente identificado. Aplicar multiplicador de qualidade uma só vez. Manter entrada com estimatedBackdrop como compatibilidade. Estimativa isolada não é garantia para imagem variável.

### Ordem determinística

1. Ignorar área vazia antes de alocar. Verificar extremos finitos, densidade positiva e multiplicação de pixels em Long. Construir contorno uma vez. Dimensão inválida resulta em base segura, sem filtro.
2. Resolver cor, foreground, finalidade e preferências. Se papel, porcelana, grafite ou mineral, seguir o caminho opaco. Full com suporte e até 1.500.000 px preserva possibilidade do programa. Começar Balanced/Minimal com gradiente existente. Manter bitmap já existente no laboratório como diagnóstico explicitamente separado. Não ativá-lo em listas.
3. Se intenção óptica, exigir camada Navigation ou Contextual, host no mesmo plano, aceleração, suporte do backend, qualidade diferente de Opaque, transparência permitida e segurança de contraste. API Android abaixo de 33, preview, janela diferente, entrada desconhecida, alto contraste sem garantia ou falha → sólido. No Wasm usar a capacidade real de Skiko, sem fingir API Android. Não confundir Full solicitado com execução comprovada.
4. Somente o background alimenta hazeSource. A peça, sua sombra e seu conteúdo ficam no plano irmão. Não capturar um Popup nem criar árvore duplicada para produzir reflexo. Sem efeito elegível, manter aparência estável e desmontar recursos ociosos quando o último usuário sair. Não criar host por célula.
5. Desenhar sombra externa → uma face opaca ou óptica → proteção de contraste → acabamento direcional → resposta → texto/ícone opacos → foco fora da máscara. Uma sombra por superfície. Não empilhar shader opaco e Haze na mesma face. Se o backend falhar durante desenho, usar base pronta na mesma composição e reportar decisão efetiva.
6. Diagnóstico proposto — ID da peça, intenção, perfil, backend solicitado, plano resolvido, desenho observado ou desconhecido, causa, área, número de fontes/efeitos, chave de geração e transições. Razões distintas para área, hardware, sistema, usuário, host, contraste, custo e erro. Nunca inventar acesso a contadores internos Haze.

## Contraste adaptativo e proteção

**Escolha.** Nenhum [PixelCopy](https://developer.android.com/reference/android/view/PixelCopy) contínuo, captura de janela ou leitura GPU→CPU em produção. Para fundo uniforme usar a cor de origem conhecida. Para gradiente monotônico controlado usar limites analíticos conservadores. Para imagem já decodificada usar resumo do fornecedor antes de renderizar e somente se disponível sem readback. Fundo privado, vídeo genérico, falta de metadados e efeito sem limite demonstrável ficam protegidos por região opaca sob o conteúdo ou pela face sólida inteira. QA pode medir pixels compostos externamente em cenas sintéticas. Nunca guardar screenshots de conteúdo real do usuário.

1. Cada host mantém uma geração por mudança de origem, transformação, tema, densidade ou retângulo de interesse. Agregar regiões coincidentes. No máximo um trabalho por host, fila conflada. Ao sair de cena ou mudar geração cancelar/descartar respostas antigas. Intervalo mínimo proposto de 200 ms apenas se metadado mudou. Invalidação de segurança é imediata. Em repouso zero polling.
2. Amostra de estudo 12×12 em buffer reutilizável, alfa composto sobre base conhecida, rejeitar valores inválidos. Converter sRGB para linear com c/12,92 até 0,04045 e ((c+0,055)/1,055)^2,4 acima. Y = 0,2126R + 0,7152G + 0,0722B. Armazenar mínimo, máximo e médias por linha. busy = clamp((média de |ΔY| horizontal e vertical − 0,04)/0,12, 0, 1). Zero pares válidos → desconhecido. Essa grade estima complexidade. Não certifica o pior pixel. Para regiões com transparência ou pixels não cobertos, exigir faixa conservadora ou tratar como [0,1].
3. Avaliar tinta e tinta inversa autorizadas contra a faixa **depois** de tonalização, refração, proteção e luz. Se a lente pode deslocar o fundo, incluir a margem da amostra e o envelope de cor total. Sem prova do envelope usar [0,1]. Para tinta Yf, o ponto mais desfavorável é clamp(Yf,minY,maxY). Razão = (max(Yf,Yp)+0,05)/(min(Yf,Yp)+0,05). Exigir 4,5 para texto normal e 3 para grande e ícones necessários. Verificar também legenda, foco e marca. Preferir 4,8/3,3 como folga de troca, nunca reduzir o piso.
4. Tentar primeiro o par do tema. Proposta de véu adicional por degraus 0, 0,08, 0,16, 0,24, 0,32, opaco, sempre na polaridade do suporte. Calcular com o mesmo compositor e espaço de cor do desenho. Se impossível limitar, selecionar opaco. Em busy alto testar um degrau mais protetor. Trocar para alternativa apenas se segura, exceder a atual em 0,5 e vencer duas leituras válidas distintas. Sem segunda leitura manter a solução segura. Se a atual falhar, invalidar imediatamente e usar par sólido verificado, sem esperar duas leituras.
5. Nunca cruzar preto e branco com fade sobre fundo instável. Cobrir com suporte sólido seguro e trocar par atomicamente. Só animar o véu em 120 ms quando toda a trajetória for segura. Redução, captura desatualizada ou foreground externo desconhecido exigem solução estática conservadora. Testar barra sobre campo branco, xadrez, impressão, borda de foto, inversão brusca, zoom e troca de tema. Em 20 s de oscilação pequena sem perda de contraste, zero mudanças repetitivas de polaridade.

## Parâmetros e materiais

**Observado em N.** Clássico usa blur 1 + 18 × difusão, deslocamento 34 × força, aberração 0,5 × força. Reference usa 2 + 40 × difusão no Thin ou 16 × difusão no Regular, deslocamento 2,75 × força, Edge de 6/4 dp, aberração zero e scrim Frost pelo menos 0,80. Não reescrever estes controles de comparação. O shader opaco usa pigment, extent, pixelDensity, kind, preset, finish, safe. Preservar safeAlpha, limite de referência 4,55 e comparação de programa Android/SkSL.

**Proposta isolada B.** Apenas barra elegível sobre conteúdo rolando. Começar Frost com blur 14 dp, deslocamento 0,75 dp restrito a 4 dp e força 0,18. Optical fica no laboratório com 6 dp, deslocamento 1,5 dp, borda de 6 dp e força 0,28. Dispersão zero, chromaMultiplier 1,0, intensidade especular de ensaio 0,30 claro/0,22 escuro, borda 1 px físico com luz máxima de 10%/5%. Sem índice de refração fictício. Haze usa parâmetros artísticos, não simulação física com IOR calibrado. Reutilizar rugosidades DTCG de Matte, Satin e Glazed sem novos presets. Reduzir primeiro custo e área antes de tocar nos valores. Demais receitas em [Acabamento](NOUS-ACABAMENTO.md).

**Calibrar em aparelho.** Cor percebida, custo de blur, tremulação do grão, peso da sombra, resposta tátil e desvio nas bordas. Comparar no Mali com escala nativa. Nenhum destes parâmetros constitui validação. Se uma região necessária ficar opaca por segurança, manter essa solução em ambos os temas.

## Recursos e compatibilidade

- Chave estável de recurso inclui versão/hash do programa, material, preset, dimensões, densidade, tema, pigmento, foreground e secundária reais e qualidade. Reaproveitar geometria e pincel por nó. Uniform mutável pertence a uma instância. Um efeito imutável compilado pode ser compartilhado. Não manter Bitmap, Activity ou camada viva em mapa global. Em detach, liberar camada própria, cancelar coleta, abandonar trabalhos e descartar referência. Ao perder contexto Web, invalidar efeito com erro para a próxima geração, sem tentativa a cada quadro.
- Haze cuida de origem, invalidadores de estágios e efeitos internos. Não espelhar seu cache ou importar membros internos. Invalidation por posição relativa só é segura com mesma transformação, recorte, conteúdo, escala e geração. Em Haze 2.2.0, groupKey não nulo e igual em membros consecutivos pode cobrir o retângulo conjunto mesmo quando afastados. Manter nulo em abas separadas. Para resposta óptica interna usar a mesma InteractionSource, MaterialOnly e pivô Pointer somente se não houver resposta visual concorrente no NOUS. Com redução local, não enviar a fonte à lente e manter indicação tonal no controle. Nunca congelar os pixels do backdrop durante rolagem. Nenhum aquecimento global. Só ensaiar uma preparação local sob condição I02.
- `tools/prepare_reference_web.py` copia/adapta fontes canônicas para o diretório gerado de reference-playground. Compartilhar matemática pura, parâmetros, decisões, semântica e estados. Encapsular acesso a View, versão, tempo, feedback e AGSL na fronteira existente. WebShaderBackend converte o programa opaco para RuntimeEffect Skia. Não traduzir Haze em shader próprio. Testar Haze/Skiko em separado. Prever modo sólido em falha, preferências do navegador, navegação por teclado e restauração. Não editar o diretório gerado. Manter asserts de substituição única. Não alegar portabilidade de candidato debug ausente do site.
- Se uma API Haze pública não estiver disponível no artefato resolvido, manter a saída atual. Registrar verificação da versão. Para um único indicador não habilitar agrupamento. Até haver um caso aprovado de duas peças coalescentes no mesmo host, não ativar nova geometria. Se vier a existir, primeiro ensaiar a API pública de container e groupKey com duas peças e um único efeito. Rejeitar união se ponte tocar texto, interceptar foco, aumentar custo fora do orçamento ou não degradar para duas formas opacas. Nenhum fork.

## Física compartilhada e menus

`ContactFrame(press, drag, x01, y01, speedDpS, cancelled)` é leitura visual interna. Manter um InteractionSource por alvo, normalizar coordenadas para a peça medida e usar centro para teclado. pressão p atual de N tem 90 ms, Bézier (0.20,0,0,1), volta crítica 900/1, máscara até 6%. Estudo B reduz sombra por fator 1−0,55p, realce por 1−0,35p e desloca o ponto de luz até 1 dp. Em gesto direto, valor segue o dedo, deformação = min(1 dp, |v|/1200 dp/s × 1 dp). Contrair eixo ortogonal sem mudar hitbox, limitar em extremos, passos e sobreposição. Nunca escalar glifo, texto ou anel. Cancelamento, detach ou disabled zeram intenção. Redução desliga deslocamento, preserva sinal tonal e estado. Uma origem de relógio por propriedade.

G27 mantém Popup focável e retorno atual. N usa mola do corpo k=260, c=24, ações k=420, c=32. Converter com ζ=c/(2√k), aproximadamente 0,744 e 0,781. Preservar progresso do grupo limitado pelo corpo após 0,20. A elevação final do estudo atual aparece no intervalo 0,985–1. Hipótese de salto a testar, não causa comprovada. Depois da prova física e somente em variante isolada, comparar sombra curta até 60% da elevação atual, com smoothstep(0,82,1,p) apenas na silhueta verdadeira. Se o backend projetar o painel cheio antes da hora, manter sombra zero até a geometria final e comparar somente intensidade. Não acrescentar halo.

A solução A de metaballs é inadequada para atravessar janelas. Para compreender o limite, uma união suave entre distâncias d1 e d2 usa h=clamp(0,5+0,5(d2−d1)/k,0,1) e mistura menos k·h·(1−h), com min simples para k≤0. Ela arredonda até a concavidade onde a ponte pode invadir conteúdo. O objetivo R129 é um só contorno convexo. Preservar a forma medida, foco, conteúdo nítido e revelação do conjunto. Não implementar SDF adicional nessa fase.
