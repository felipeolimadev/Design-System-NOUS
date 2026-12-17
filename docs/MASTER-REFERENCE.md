# NOUS — Master Visual Reference v2.0

**Status do asset:** incluído e verificado no repositório. Original PNG de 1536 × 1024 px, 1.675.970 bytes. SHA-256: `879a14212fc5b58cdae23202123f7639def652a78f879752ddf4331f929c976d`.

![NOUS Master Visual Reference v2.0 — prancha visual canônica](assets/nous-master-reference-v2.png)

## Autoridade e uso obrigatório

Esta prancha é a referência visual canônica aprovada por Felipe para a próxima evolução do NOUS Design System. Todo agente que alterar componentes, temas, tokens, materiais, tipografia, iconografia, navegação, composição ou catálogo deve abrir a imagem original antes de editar e comparar previews reais depois da alteração. A referência deve ser consultada junto com `ART-DIRECTION.md`, `ADAPTIVE-DESIGN-SYSTEM.md` e `COMPONENT-INVENTORY.md`; ela não os substitui.

A imagem define direção de acabamento, hierarquia, linguagem de materiais, geometria relativa, densidade, composição e relação entre famílias. Não é uma especificação pixel-perfect nem substitui medidas verificáveis, contratos públicos, semântica, acessibilidade, responsividade, segurança, desempenho ou requisitos de plataforma. Quando uma representação visual conflitar com um requisito técnico ou acessível, preservar o requisito e registrar a diferença com justificativa.

## Regras visuais obrigatórias

1. **Uma família padronizada:** Button, IconButton, Chip, TextField, Selection, Card, Row, Navigation, Overlay e Feedback mantêm anatomia, geometria, tipografia por papel, estados, semântica, acessibilidade e interação compartilhados. Variantes só podem representar diferenças funcionais/semânticas reais. Não criar versões independentes por produto.
2. **Navigation Dock flutuante obrigatória:** a tabbar principal é sempre uma dock flutuante sobre o conteúdo, nunca uma barra full-width presa à borda inferior. Deve ter superfície, elevação e separação perceptíveis do conteúdo, respeitar safe areas e reservar espaço para que nada fique encoberto. A dock adapta dimensões e posicionamento ao viewport, mas não perde sua natureza flutuante.
3. **Navigation Dock ≠ Action Dock:** Navigation Dock contém destinos principais persistentes e indicador de seleção. Action Dock reúne ações contextuais e pode aparecer separadamente quando houver necessidade. Não misturar destinos e ações na mesma barra nem usar Action Dock como substituta da tabbar.
4. **Materiais com papéis distintos:** Paper privilegia leitura e conteúdo; Mineral estrutura cards e superfícies; Glass aparece em navegação flutuante e overlays/contextos; Clay apoia controles táteis; Spatial comunica profundidade e iluminação. Não aplicar vidro a tudo nem transformar a imagem numa licença para efeitos decorativos.
5. **Tokens e geometria coerentes:** usar escalas compartilhadas de raio, altura, padding, espaçamento, elevação, contorno, tipografia e motion. Não inferir valores numéricos apenas dos pixels da imagem; consultar os tokens e contratos normativos.
6. **Tipografia por papel:** Display editorial é reservado a destaques intencionais; títulos, corpo, labels e dados seguem papéis e escalas comuns. Não misturar famílias arbitrariamente por componente ou card.
7. **Estados completos:** specimens devem demonstrar estados default, hover quando aplicável, pressed, focused, selected, disabled, loading, error e success conforme a semântica de cada componente. Campos exibem label persistente, helper/error text e estados de foco/edição.
8. **Temas e adaptação:** validar claro e escuro, telefone, tablet e desktop/foldable. A identidade mantém-se; layout e densidade adaptam-se. A dock continua flutuante sempre que houver tabbar.
9. **Conteúdo legível:** superfícies de leitura predominantemente sólidas; contraste, font scale, RTL, TalkBack, alvos de toque e reduced transparency/motion devem ser comprovados.
10. **Sem atalhos por imagem:** uma imagem gerada é referência artística, nunca prova de implementação. Só previews Android reais, testes e inspeção das capturas podem demonstrar conformidade.

## Processo de comparação

- Antes: registrar a família, a seção da prancha usada como referência, os SHAs atuais das skills UI UX Pro Max e Emil Kowalski, consultas UUPM e regras aplicáveis.
- Durante: alterar uma família por rodada; preservar APIs, contratos e trabalho concorrente; documentar variantes e exceções.
- Depois: gerar previews reais em claro/escuro e viewports relevantes; comparar lado a lado com a prancha; testar estados, fonte ampliada, RTL, acessibilidade, reduced motion/transparency e fallbacks; registrar diferenças e evidências no checkpoint.
- Se o asset canônico estiver ausente, solicitar restauração do arquivo e marcar o gate visual como bloqueado. Não substituir por captura antiga, thumbnail, link temporário ou descrição textual como se fosse a imagem aprovada.

## Localização canônica

`docs/assets/nous-master-reference-v2.png` — 1536 × 1024 px, 1.675.970 bytes; SHA-256 `879a14212fc5b58cdae23202123f7639def652a78f879752ddf4331f929c976d`.
