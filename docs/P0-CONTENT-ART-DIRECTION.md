# P0-15 — Direção de arte de conteúdo (candidata)

Estado: REVIEW. Kit neutro, independente de produto. Não confundir conteúdo de exemplo com screenshot de componente, evidência de emulador ou dados de usuário.

## Princípios

O conteúdo lidera; a imagem serve à compreensão, não preenche espaço por padrão. Manter leitura e ações possíveis sem mídia. Usar plano opaco e hierarquia tipográfica; reservar profundidade óptica para controles contextuais. Não inserir texto essencial em imagens. Não aplicar filtro temático automático que altere mídia real: adapte moldura, fundo e contraste dos controles, não o conteúdo.

| Papel | Tratamento candidato | Comportamento |
|---|---|---|
| Ilustração | Composição original, contida, com poucos elementos | `contain`, legenda ou alternativa textual quando informativa |
| Thumbnail | Recorte pela intenção e foco semântico | 1:1, 4:3, 16:9, 3:4; preservar região protegida ou usar contain |
| Placeholder | Reserva de aspecto e texto de carregamento | Não simular título, métrica ou fotografia real; reduzir movimento conforme política |
| Empty state | Mensagem específica e ação possível | Sem ilustração obrigatória, sem inventar itens; usar componente existente |
| Indisponível | Erro localizado, legenda e retry quando permitido | Não confundir com empty/loading; preservar leitura |
| Mídia real | Preservar proporção, cor e informação significativa | Contain para diagramas e texto; cover somente quando recorte seguro |

## Kit de referência

[Manifesto](organic-spatial-assets/content-kit/manifest.json) com seis fixtures PT-BR/EN, dois SVGs originais sintéticos e metadados explícitos de origem, direitos, crop e acessibilidade.

- [Ilustração geométrica](organic-spatial-assets/content-kit/editorial-illustration.svg): conteúdo editorial sintético, proporção 4:3. Não é screenshot.
- [Cena de estresse de crop](organic-spatial-assets/content-kit/crop-stress.svg): alvo protegido central e marcadores de borda para comparar recortes. Não é uma fotografia. O teste geométrico calcula janela cover normalizada e exige que a região protegida permaneça visível nas quatro proporções.
- Loading, empty e erro são fixtures textuais, sem imagens ou dados fictícios apresentados como reais. Mídia real de teste ainda precisa de fonte/licença aprovada e evidência.

## Proveniência e armazenamento

O kit contém apenas geometria sintética original, sem imagens, fontes ou logos externos. O repositório não apresentou arquivo LICENSE na raiz da revisão auditada; não inferir licença aberta nem conceder redistribuição em nome do proprietário. Identificar fonte, autor, direitos, atribuição, data e transformações para mídia externa; não versionar material sem permissão verificável. Proibir fotos pessoais, EXIF/GPS, dados identificáveis e capturas de consumidores com dados reais em fixtures. Guardar os originais de QA por SHA no fluxo existente de evidência, nunca como galeria PNG pública. Não incorporar SVG externo não sanitizado.

## Validação

Executar `python3 -m unittest discover -s tools -p 'test_content_kit.py'`: estrutura SVG e proveniência, textos localizados, fallback, preservação matemática do alvo e foco nos limites. A validação estática não mede contraste de pixels, renderização ou qualidade visual. Próximo passo: usar as fixtures em catálogo neutro com componentes existentes, em tema claro/escuro e fonte ampliada, verificar leitura sem imagem, contraste, crops reais e acessibilidade. Revisão Android e mídia real licenciada pendentes; não fechar P0-15 ou alterar maturidade.

## P0-15 — espécimes neutros Android

Kit original traduzido em dois VectorDrawables debug a partir dos SVGs canônicos, com hash da origem e check de regeneração; conversor limitado aos elementos e atributos do kit, falha em elementos desconhecidos. Activity debug ContentKitReviewActivity usa NousMediaCard, NousSkeleton, NousEmptyState, NousButton e Image nativo com Fit/Crop; nove fixtures (ilustração, quatro recortes, contain, loading, empty, indisponível). Sem rede, fotos reais, dados pessoais ou componentes de produção alterados. Teste instrumentado prevê 18 PNGs por API em pasta separada, conteúdo alternativo informativo, estados sem imagem, ações de exemplo e alvo 48dp; claro/escuro e transparência/movimento reduzidos. Gate full coleta e verifica PNGs; não muda contagem dos espécimes anteriores. Executados generator, --check, quatro testes estáticos do manifesto e bash -n; Kotlin e capturas ainda não executados. A matriz [48877768501](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877768501) está no SHA anterior, não cancelar. Fonte ampliada, comparação visual de crops, mídia real licenciada e aceite permanecem pendentes. Não alterar maturidade.

## P0-15 — fidelidade da conversão de vetores

Auditoria independente do gerador debug: adicionados testes de sincronização exata dos dois VectorDrawables com os SVGs por hash, quantidade/ordem de elementos, viewport, herança de cor, traço, transparência, arcos e dimensões ímpares. Conversor agora rejeita paint não suportado, caps inválidos, geometrias negativas/não finitas e viewport degenerado; mantém subset explícito, não é sanitizador geral de SVG. Os dois recursos existentes permanecem byte a byte iguais (generator --check passou). 4/4 testes novos e 4/4 do kit original passaram na VM temporária; adicionada suíte ao preflight. A matriz 48877768501 continuava em instrumentação; não cancelar. Sem alteração visual, novos PNGs ou maturidade; Android, crops renderizados, fonte ampliada e aprovação pendentes. Candidata web 48877769060 passou, publicação 48878588780 ainda não confirmada.
