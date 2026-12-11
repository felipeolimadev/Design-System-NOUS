# Maturidade dos componentes NOUS

A maturidade mede requisitos do projeto, independentemente de WebAssembly. Fonte canônica: reference/maturity.json. Rubrica versionada em tools/reference_maturity.py, nove dimensões, dois critérios por dimensão. Cada critério aplicável tem peso igual. Percentual = 100 × verificados / aplicáveis, arredondado ao inteiro. Evidência parcial não recebe crédito. Excluir um critério exige justificativa e evidência. 100% exige aceite explícito do proprietário e todos os gates aplicáveis.

Auditoria inicial: somente API Kotlin com mapeamento no catálogo e manifesto Figma estrutural foram comprovados para os 71 componentes. O resultado inicial de 2/18 (11% arredondado) é um piso de evidência, não avaliação estética ou afirmação de que apenas 11% foi implementado. Capturas antigas de 13 componentes são evidência parcial, não aprovação nem prova do SHA atual. Não estimar notas. Revisar individualmente testes, documentação, Figma, hardware e decisões antes de elevar o percentual.

Após alteração de fonte Android, o fingerprint conservador invalida créditos anteriores até revalidação explícita. O registro guarda status, próxima ação, SHA e links. Revalidar somente critérios com evidência adequada; manter histórico de capturas. Auditar mudanças de dependência, tokens e políticas transversais. Não reexecutar bootstrap sobre o registro existente. Rubrica v1; alterações de denominador exigem revisão e justificativa.

Referências normativas: DESIGN.md, COMPONENTS.md, VALIDATION.md, COMPONENT-CONTRIBUTION.md, ORGANIC-SPATIAL-TODO.md e AGENTS.md. O portal mostra os critérios e próximos passos por componente. A aprovação de uma build web não altera o percentual.
