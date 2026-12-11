# NOUS Reference — WebAssembly experimental

W0/W1 IN_PROGRESS. Prova de conceito isolada, sem alterações nas APIs Android ou consumidores. Alvo: NousButton, NousSlider e NousGlassHost/NousGlassSurface. Não declarar preview disponível antes de build e execução reais.

## Fonte única
tools/prepare_reference_web.py gera a fatia a partir dos arquivos Kotlin canônicos no mesmo checkout. Não há cópia mantida manualmente dos componentes. A fronteira de NousInputs preserva o corpo do slider. O adaptador temporário de NousGlass substitui a checagem Android por opt-in de capacidade; fallback sólido default e fallback interno Haze. Se as âncoras mudarem, a geração falha. Extrair commonMain e expect/actual após verificar API/ABI Android.

Kotlin 2.4.21; CMP 1.12.2; Material3 1.12.0-alpha03 (base Jetpack 1.5.0-alpha22, diferente do 1.5.0 Android); Haze 2.2.0. Compatibilidade SliderState e óptica real pendentes. WasmGC e WebGL2 necessários; Canvas não é HTML DOM nativo.

## Executar
- `gradle -p reference-playground wasmJsBrowserDistribution --stacktrace`
- `gradle -p reference-playground wasmJsBrowserDevelopmentRun`
- `python3 tools/build_reference.py --sha <SHA> --playground reference-playground/build/dist/wasmJs/productionExecutable`
- `python3 tools/test_reference_site.py _reference`

A CI web gera candidata estática com runtime, sem publicar Pages. Sem --playground, a referência mantém docs e capturas Android e indica laboratório pendente. Nenhuma alteração no workflow manual de publicação.

## Backlog
- W0/W1: compilação verde, execução Chromium, clique, slider, temas, RTL, reduced motion, fallback e screenshots reais.
- W2: commonMain com adaptadores expect/actual e compatibilidade Android.
- W3: demais famílias e manifesto de 342 variantes.
- W4: materiais AGSL/SkSL e avaliação GPU.
- W5: playground por componente, carregamento sob demanda.
- W6: paridade Playwright + Android e acessibilidade.
- W7: integração Pages após validação, SHA e proveniência.

## Organização
Navegação agrupada, laboratório e evidências Android separados, filtro de capturas e atalhos de seção por componente. P0 permanece prioritária, esta fatia é documentação/infraestrutura de validação. Não migrar consumidores nem substituir evidências Android por renderização web.
