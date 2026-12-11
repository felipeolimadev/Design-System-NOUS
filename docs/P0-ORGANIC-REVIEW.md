# P0 · Revisão visual 01 — escolha, detalhe e precisão

Candidata experimental a partir de dfbdb503a3f8503b59a7dd55dea577a3d04f6de2.
Não promove tokens, aplicativos nem aceite. O objetivo é dar prioridade à ação e preservar a estabilidade do texto.

| Referência candidata | Decisão para o Spatial Sample | Verificação pendente |
|---|---|---|
| [NousSegmentedControl](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-897) | Um trilho Muted, seleção Surface com marca oliva e reserva de largura. A confirmação mantém o preenchimento mais forte em SpatialActionSheet. | Alternar opções curtas e longas, comparar alinhamento e quebra a 200%, RTL e foco. |
| [NousExpandableCard](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3233) | Título no início, seta na extremidade e divisor apenas aberto. A seta propõe uma alternativa ao sinal de fechar do mestre. | Abrir e recolher por toque e ações assistivas. Conferir título de duas linhas e foco. |
| [SpatialPrecisionSlider](https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id=10-3943) | O chamador pode passar enabled por nome. A assinatura anterior permanece disponível. O valor anunciado acompanha a formatação visual. | Verificar gesto bloqueado, leitura de ISO e compatibilidade de chamadas antigas. |

No laboratório P0, a transição de Todos a Salvos passa a crescer no destino. A área central de Lidos deve ficar imóvel nos quatro quadros. O teste em tools/p0_clock_motion.py compara a faixa central de 20% dessa cena específica. Reproduziu a falha em B e C no quadro intermediário da [execução anterior](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48877768501). Esse teste não mede fluidez.

Próxima validação no SHA da rodada: revisão completa API 29/35, testes instrumentados da biblioteca, capturas claras e escuras dos três componentes e do painel, inspeção do movimento, TalkBack e revisão do mestre. Sem equivalência visual presumida.
