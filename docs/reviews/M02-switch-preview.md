# M02 — proposta de aceite visual (candidato, não publicado)

**Base canônica:** 0d86053d4f1665cc6015195ac79307504e71fb33. Patch isolado, SHA256 d386678369590f6b5a51da0f33c910f8a792384ac00d8e4db84e68fdde3f211b, tree 6ae3bf7ee4975b50d16b9d81ebaebe43edc1d1e6. O checkout do preview não é a implementação canônica.

## Decisão proposta

Consolidar desenho e linha de preferências sem fundir APIs públicas. Preservar alvo 80×48dp do avulso, trilha 54×32dp, disco 26dp, recuos lógicos 3/25dp, ação única da linha. Preservar tipografia e espaçamento táteis, easing por perfil e redução de movimento. Estados ativos usam pigmento e marca; indisponíveis perdem pigmento ativo, mas não o significado ligado/desligado. Legenda indisponível Secondary nas duas apresentações de linha. OFF ativo usa tom calculado com contraste de repouso >=3,2 nas paletas opacas ensaiadas, evitando contorno extra. Contorno excepcional permanece fallback.

## Evidência

- [Matriz Android](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48905070443): três APIs verdes, 51 execuções de casos instrumentados e nove execuções unitárias. 27 PNGs com manifesto [de hashes](M02-switch-preview-0d86053.json).
- Inspeção visual direta API29 em claro/escuro e RTL/200%, 320dp, paleta adversa. Capturas dos três grupos exibidas ao proprietário no chat; arquivos originais nos artefatos, não republicados como mestres. Sem corte visível, disco espelhado e títulos legíveis. O texto avulso é rótulo externo da fixture, não parte do NousSwitch; seu estilo não é imposto pela API.
- [Wasm tonal anterior](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48903991021) verde. [Wasm do candidato atual](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48905073544) ainda em curso na revisão.
- Paleta adversa exercita superfície/trilha/olive próximos; não demonstra toda paleta arbitrária, contraste dinâmico, leitor de tela real nem vibração física. Os testes contam chamadas ao seam háptico, não o atuador.
- Paridade de mestres e exemplos agrupados, movimento renderizado, revisão física e aceite explícito permanecem pendentes. Não promover enquanto houver bloqueador aplicável; M01 permanece aberta separadamente. Nenhuma alteração de main, consumidores ou publicação estável.

## Próxima decisão

Aceitar esta direção visual para integração experimental após gates pertinentes, ou solicitar ajuste específico. A integração requer aplicar patch no SHA atualizado, remover/arquivar draft conforme contrato, revalidar árvore canônica, exemplos, documentação, maturidade e capturas. O aceite não autoriza release estável ou mudança de defaults fora da branch.

## Decisão registrada — 2026-12-11

Felipe: “Aprovo visualmente o candidato M02 0d86053. Integre-o após cumprir os gates aplicáveis e continue.”

[Wasm atual](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48905073544) concluído com sucesso, artefatos 16586846442 e 16586621856. Matriz Android aprovada; o patch exato, sem mudanças de acabamento, foi incorporado à branch experimental. [Patch histórico aprovado](https://github.com/felipeolimadev/Design-System-NOUS/blob/0d86053d4f1665cc6015195ac79307504e71fb33/docs/drafts/M02-switch-consolidation.patch). Aceite visual explícito, não aceite final do sistema. Gates M01 de isolamento do seletor e gravador, paridade Figma, movimento real/contraste durante transição, revisão física e validação pós-integração continuam abertos. Nenhum gate foi removido. A CI normal deve comprovar o SHA canônico antes de promover maturidade.
