#!/usr/bin/env python3
"""Build the static public reference from the checked-in inventory and real evidence."""
import argparse, csv, hashlib, html, json, re, shutil, subprocess
from collections import defaultdict
from pathlib import Path
import markdown

ROOT=Path(__file__).resolve().parents[1]
REPO="https://github.com/felipeolimadev/Design-System-NOUS"
FIGMA="https://www.figma.com/design/UVlibwJxWnsyEQydpeU5RX?node-id="
BRANCH="experiment/organic-spatial"
ESC=lambda x: html.escape(str(x),quote=True)
LIVE_COMPONENTS=("NousButton","NousIconButton","NousFloatingButton","NousSwitch","NousCheckbox","NousSlider","NousGlassHost","NousGlassSurface")
SECTIONS=[
 ("index","Visão geral",[]),
 ("foundations","Fundamentos",["DESIGN.md","TOKENS.md","P0-FOUNDATIONS-AUDIT.md","P0-PALETTE-CONTRAST.md"]),
 ("materials","Materiais",["LIVING-MATERIALS.md","ORGANIC-SPATIAL.md","R3.4-DEVICE-FEEDBACK.md"]),
 ("components","Componentes",[]),
 ("playground","Laboratório web",["REFERENCE-WEB.md"]),
 ("motion","Movimento",["LIVING-MATERIALS.md","PERFORMANCE.md"]),
 ("patterns","Padrões",["ORGANIC-SPATIAL.md","COMPONENTS.md"]),
 ("accessibility","Acessibilidade",["VALIDATION.md","P0-PALETTE-CONTRAST.md"]),
 ("develop","Desenvolvimento",["INTEGRATION.md","COMPONENT-CONTRIBUTION.md","GUARD.md"]),
 ("quality","Qualidade",["RECORDING-CATALOGUE.md","SPATIAL-EMULATOR-REVIEW.md"]),
 ("whats-new","Novidades",[]),
]
PURPOSE={
"NousButton":"Ação principal, secundária ou textual.","NousIconButton":"Ação compacta identificada por ícone.","NousFloatingButton":"Ação destacada sobre o conteúdo.","NousFloatingActionGroup":"Grupo de ações flutuantes.","NousSettingsRow":"Linha de preferência com conteúdo e ação.","NousRadioGroup":"Escolha exclusiva entre alternativas.","NousActionToolbar":"Barra de ações reutilizáveis.","NousFloatingTopBar":"Barra superior flutuante.","NousSplitToolbar":"Barra de ferramentas em grupos separados.","NousSegmentedControl":"Seleção exclusiva de opções adjacentes.","NousAdaptiveNavigation":"Navegação adaptada ao espaço disponível.","NousCommandPalette":"Seleção e busca de comandos.","NousContextualToolbar":"Ações relacionadas ao contexto atual.","NousChip":"Filtro ou opção compacta.","NousSelectField":"Campo com seleção por menu.","NousStepper":"Ajuste discreto de valores.","NousPasswordField":"Entrada protegida com alternância de visibilidade.","NousDialog":"Confirmação ou cancelamento modal.","NousSnackbar":"Mensagem temporária de feedback.","NousProgress":"Indicação de progresso.","NousTextField":"Entrada de texto com suporte a erros.","NousSearchBar":"Entrada de busca.","NousSwitch":"Alternância binária de preferência.","NousCheckbox":"Seleção binária.","NousSlider":"Ajuste contínuo de um valor.","NousRangeSlider":"Seleção de um intervalo com dois manipuladores.","NousSearchField":"Busca com sugestões e estados.","NousListItem":"Item reutilizável de lista.","NousMediaCard":"Cartão para conteúdo visual e metadados.","NousTooltip":"Explicação contextual breve.","NousPermissionRationale":"Explica por que uma permissão seria útil, sem solicitá-la diretamente.","NousCollapsingHeader":"Cabeçalho que acompanha a rolagem.","NousActionButton":"Ação com estados de execução.","NousNavigationBar":"Navegação principal entre destinos.","NousToolbar":"Ações de uma área de conteúdo.","NousTabBar":"Alternância entre abas.","NousStatusBadge":"Estado semântico compacto.","NousBanner":"Mensagem persistente contextual.","NousErrorState":"Estado de erro com ação de recuperação.","NousSkeleton":"Representação de conteúdo em carregamento.","NousExpandableCard":"Cartão com conteúdo expansível.","NousBottomActionBar":"Ações ancoradas na parte inferior.","NousCard":"Superfície sólida de conteúdo.","NousOptionSurface":"Superfície para escolha de uma opção.","NousDropdownMenu":"Menu contextual de opções.","NousSheet":"Painel modal inferior.","SpatialPrecisionDial":"Ajuste instrumental rotativo.","SpatialComposer":"Composição contextual de entrada e ações.","SpatialCompactComposer":"Composição compacta de entrada.","SpatialPrecisionSlider":"Controle graduado com leitura de valor.","SpatialSurface":"Superfície espacial com material e camada.","SpatialEditorialHeader":"Cabeçalho editorial.","SpatialMetadata":"Metadados com hierarquia tipográfica.","SpatialSplitBar":"Barra contextual de grupos separados.","SpatialDock":"Navegação e ações espaciais.","SpatialMorphMenu":"Menu espacial com transição.","SpatialContextCapsule":"Cápsula de ações contextuais.","SpatialScaffold":"Estrutura espacial com camadas medidas.","SpatialDetentSheet":"Painel exploratório com detents nativos quando disponíveis.","SpatialActionSheet":"Painel modal com ação de confirmação.","SpatialEditorialGrid":"Grade editorial adaptativa.","SpatialTactileSwitch":"Alternância com linguagem tátil.","NousGlassHost":"Host para captura do fundo óptico.","NousGlassSurface":"Superfície óptica com fallback.","NousOpticalSurface":"Superfície óptica com política de qualidade.","NousScreenHeader":"Cabeçalho de tela.","NousSettingsGroup":"Agrupamento de preferências.","NousSettingsSwitch":"Preferência binária em uma linha.","NousEmptyState":"Estado de conteúdo vazio.","NousScaffold":"Estrutura de tela reutilizável.","NousAdaptiveScaffold":"Estrutura adaptativa de tela e navegação.",
}
def href(path,sha): return REPO+"/blob/"+sha+"/"+path
def load_inventory():
    data=defaultdict(list)
    with (ROOT/"spatial-sample/src/main/assets/figma-catalogue.tsv").open() as f:
        for family,name,node,axes in csv.reader(f,delimiter="\t"):
            if not re.fullmatch(r"\d+:\d+",node): raise ValueError(node)
            data[name].append((family,node,axes))
    if len(data)!=71 or sum(map(len,data.values()))!=342 or len({x[1] for rows in data.values() for x in rows})!=342:
        raise ValueError("Pinned catalogue contract changed: review count explicitly")
    if set(data)!=set(PURPOSE): raise ValueError("Missing component descriptions")
    return data
def source_index(inventory):
    result={}
    for p in sorted((ROOT/"designsystem/src/main/java").rglob("*.kt")):
        s=p.read_text()
        for name in inventory:
            matches=list(re.finditer(r"(?m)^fun\s+"+re.escape(name)+r"\s*\(",s))
            for m in matches:
                start=m.end()-1; depth=0; string=False; escape=False
                for i in range(start,len(s)):
                    ch=s[i]
                    if string:
                        if escape: escape=False
                        elif ch=="\\": escape=True
                        elif ch=='"': string=False
                    elif ch=='"': string=True
                    elif ch=="(": depth+=1
                    elif ch==")":
                        depth-=1
                        if depth==0:
                            result.setdefault(name,[]).append((str(p.relative_to(ROOT)),s.count("\n",0,m.start())+1,s[m.start():i+1]))
                            break
    if set(result)!=set(inventory): raise ValueError("Missing Kotlin sources: "+str(set(inventory)-set(result)))
    return result
def build(out,sha,playground=None):
    data=load_inventory(); sources=source_index(data); evdir=ROOT/"reference/evidence"
    evid=json.loads((evdir/"index.json").read_text()) if (evdir/"index.json").exists() else {}
    by=defaultdict(list)
    out.mkdir(parents=True,exist_ok=True); (out/"assets").mkdir(exist_ok=True)
    for f in ("style.css","site.js"): shutil.copyfile(ROOT/"reference"/f,out/"assets"/f)
    # Android evidence remains in the repository; no public PNG gallery.
    for name,item in sorted(evid.items()):
        if not re.fullmatch(r"(light|dark)-[a-z-]+\.png",name) or item["component"] not in data: raise ValueError(name)
        p=evdir/name
        if hashlib.sha256(p.read_bytes()).hexdigest()!=item["sha256"]: raise ValueError("Evidence hash mismatch "+name)
        by[item["component"]].append((name,item))
    live = playground is not None
    if live:
        if not (playground/"index.html").is_file() or not any(playground.rglob("*.wasm")):
            raise ValueError("Expected compiled WebAssembly distribution")
        shutil.copytree(playground,out/"runtime",dirs_exist_ok=True)
    groups = [("Começar",("index","foundations")),("Biblioteca",("materials","components","playground","motion","patterns")),("Construir",("accessibility","develop","quality","whats-new"))]
    labels = {slug:label for slug,label,_ in SECTIONS}
    families=defaultdict(list)
    for name,rows in data.items(): families[rows[0][0]].append(name)
    def page(key,title,body,prefix="",section=None):
        nav="".join('<div class="nav-group"><div class="eyebrow">'+ESC(group)+'</div>'+''.join('<a '+('aria-current="page" ' if slug==(section or key) else '')+'href="'+prefix+slug+'.html">'+ESC(labels[slug])+'</a>' for slug in slugs)+'</div>' for group,slugs in groups)
        if section=="components" or key=="components":
            selected=key.split("/")[-1]
            nav+='<div class="nav-group component-tree"><div class="eyebrow">Catálogo</div>'+''.join('<details '+('open' if selected in names else '')+'><summary>'+ESC(family.split(" — ",1)[-1])+'</summary>'+''.join('<a '+('aria-current="page" ' if name==selected else '')+'href="'+prefix+'components/'+name+'.html">'+ESC(name)+'</a>' for name in names)+'</details>' for family,names in sorted(families.items()))+'</div>'
        doc='<!doctype html><html lang="pt-BR"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>'+ESC(title)+' · NOUS Reference</title><link rel="stylesheet" href="'+prefix+'assets/style.css"><script defer src="'+prefix+'assets/site.js"></script></head><body><a class="skip" href="#content">Pular para conteúdo</a><header><a class="brand" href="'+prefix+'index.html">NOUS <small>DESIGN SYSTEM</small></a><div><button id="menu" class="mobile" aria-expanded="false" aria-controls="navigation">Menu</button><button id="theme" aria-pressed="false">Tema</button><a href="'+REPO+'">GitHub</a></div></header><div class="shell"><nav id="navigation" aria-label="Navegação principal"><div class="eyebrow">Reference · experimental</div>'+nav+'</nav><main id="content">'+body+'<footer>NOUS Organic Spatial · referência experimental, não aprovação de release estável. <a href="'+REPO+'/commit/'+sha+'">Fonte '+sha[:12]+'</a></footer></main></div></body></html>'
        path=out/(key+".html");path.parent.mkdir(parents=True,exist_ok=True);path.write_text(doc,encoding="utf-8")
    stats=f'<div class="grid"><div class="tile"><div class="metric">{len(data)}</div>Componentes</div><div class="tile"><div class="metric">{sum(map(len,data.values()))}</div>Variantes Figma</div><div class="tile"><div class="metric">{len(LIVE_COMPONENTS) if live else 0}</div>Demonstrações Web</div></div>'
    page("index","Visão geral",'<section class="hero"><div class="eyebrow">Organic Spatial · Design reference</div><h1>Conteúdo em primeiro plano. Interação com presença.</h1><p class="intro">Um sistema Android editorial, tátil e espacial. Materiais intencionais, controles precisos e composição adaptativa.</p><div class="hero-actions"><a class="button" href="components.html">Explorar componentes</a><a class="button secondary-button" href="playground.html">Laboratório web</a></div></section>'+stats+'<h2>Explore o sistema</h2><div class="grid">'+''.join('<a class="tile" href="'+k+'.html"><h3>'+ESC(t)+'</h3></a>' for k,t,_ in SECTIONS[1:])+'</div><p class="notice">Todos os componentes são candidatos experimentais. As demonstrações usam Kotlin compilado para WebAssembly. Evidências Android permanecem no repositório e CI. Componentes não portados são identificados.</p>')
    families=defaultdict(list)
    for name,rows in data.items(): families[rows[0][0]].append(name)
    blocks=[]
    for family,names in sorted(families.items()):
        tiles=[]
        for name in names:
            count=len(by[name])
            tiles.append(f'<a class="tile" data-component="{ESC(name+" "+family+" "+PURPOSE[name])}" data-live="{int(live and name in LIVE_COMPONENTS)}" href="components/{name}.html"><h3>{ESC(name)}</h3><p>{ESC(PURPOSE[name])}</p><p class="meta">{len(data[name])} variantes · {"Web interativo" if live and name in LIVE_COMPONENTS else "Web pendente"}</p></a>')
        blocks.append(f'<section data-family><h2>{ESC(family)}</h2><div class="grid">{"".join(tiles)}</div></section>')
    page("components","Componentes",'<div class="eyebrow">Biblioteca de componentes</div><h1>Componentes</h1><p class="intro">Controles, superfícies e padrões reutilizáveis, organizados por finalidade.</p><label for="search">Buscar por nome, uso ou família</label><input id="search" type="search" placeholder="Ex.: slider, painel, navegação"><p id="result-count" class="meta" aria-live="polite"></p><label class="filter-label"><input id="live-only" type="checkbox"> Somente demonstrações interativas</label>'+"".join(blocks))
    for name,rows in data.items():
        family=rows[0][0]
        available=live and name in LIVE_COMPONENTS
        guidance={
          "NousButton": "Reserve a ação principal para a decisão mais importante; use a secundária para alternativas e a textual para menor ênfase.",
          "NousIconButton": "Use para ações reconhecíveis em espaços compactos, com rótulo contextual.",
          "NousFloatingButton": "Reserve para uma ação primária contextual.",
          "NousSwitch": "Use para alternar uma preferência binária com efeito imediato.",
          "NousCheckbox": "Use para seleção binária independente.",
          "NousSlider": "Use para ajustar um valor contínuo dentro de limites conhecidos.",
          "NousGlassHost": "Coloque o conteúdo amostrado no fundo e controles flutuantes fora da fonte.",
          "NousGlassSurface": "Reserve a óptica para controles flutuantes; preserve superfícies sólidas para conteúdo."
        }.get(name,"Diretrizes específicas em revisão; consulte a API canônica e a política de contribuição.")
        geometry={
          "NousButton":"Área mínima de 48 dp; forma control; conteúdo fornecido pelo chamador.",
          "NousIconButton":"Área mínima de 48 dp; glifo de 24 dp; forma menu.",
          "NousFloatingButton":"Área mínima de 56 dp; glifo de 24 dp; forma card.",
          "NousSwitch":"Trilho 54 × 32 dp, polegar 26 dp; área mínima 80 × 48 dp.",
          "NousCheckbox":"Indicador 22 dp; área mínima 48 dp.",
          "NousSlider":"Trilho 6 dp, polegar 20 dp, área mínima 48 dp; desabilitado com opacidade 48%.",
          "NousGlassHost":"Fonte Haze; fallback sólido sem capacidade óptica.",
          "NousGlassSurface":"Regular e Thin podem usar óptica; Dense e Solid são opacos."
        }.get(name,"Medidas específicas ainda em revisão; consulte as variantes e a API abaixo.")
        intro=f'<div class="component-hero"><div class="breadcrumb"><a href="../components.html">Componentes</a> / {ESC(family.split(" — ",1)[-1])}</div><h1>{ESC(name)}</h1><p class="intro">{ESC(PURPOSE[name])}</p><div class="resource-row"><span class="status-pill">Experimental</span><a href="{FIGMA+rows[0][1].replace(":","-")}">Figma</a><a href="{href(sources[name][0][0],sha)}">Kotlin</a><a href="../quality.html">Validação</a></div></div>'
        tabs=[("overview","Visão geral"),("specs","Especificações"),("guidelines","Diretrizes"),("accessibility","Acessibilidade")]
        content=intro+'<nav class="component-tabs" aria-label="Documentação do componente">'+''.join(f'<a data-doc-tab="{key}" href="#{key}">{label}</a>' for key,label in tabs)+'</nav><div class="article-layout"><div class="article-body">'
        content+='<section data-doc-panel="overview" id="overview"><h2 id="demo">Demonstração</h2>'
        if available:
            height=360 if name in ("NousGlassHost","NousGlassSurface","NousButton") else 272 if name=="NousSlider" else 216
            kind="glass" if name in ("NousGlassHost","NousGlassSurface") else "buttons" if name=="NousButton" else "slider" if name=="NousSlider" else "pair" if name=="NousFloatingButton" else "selection"
            captions={
                "NousButton":"Três estilos de ação, com exemplos desabilitado, focado e pressionado.",
                "NousIconButton":"Ações por ícone, incluindo o estado desabilitado.",
                "NousFloatingButton":"Ações flutuantes com ícones distintos.",
                "NousSwitch":"Estados ligado e desligado, disponíveis e desabilitados.",
                "NousCheckbox":"Seleção marcada e desmarcada, disponível e desabilitada.",
                "NousSlider":"Ajuste contínuo e estado desabilitado.",
                "NousGlassHost":"Camadas de conteúdo e superfícies ópticas sobre um fundo compartilhado.",
                "NousGlassSurface":"Materiais Regular, Thin e Dense; teste a óptica no controle abaixo."
            }
            content+=f'<figure class="native-figure"><div class="native-stage {kind}"><iframe class="component-preview" title="Demonstração de {ESC(name)}" data-preview="{ESC(name)}" src="../runtime/index.html?component={ESC(name)}" height="{height}" loading="lazy"></iframe></div><figcaption><span>{ESC(captions[name])}</span><span class="native-mark">Compose · interativo</span></figcaption></figure>'
        else:
            content+='<div class="pending-preview"><strong>Demonstração em preparação</strong><p>Portabilidade WebAssembly pendente. Não usamos PNG nem réplicas HTML.</p></div>'
        content+=f'<h2 id="purpose">Quando usar</h2><p>{ESC(guidance)}</p><h2 id="resources">Disponibilidade e recursos</h2><div class="table-wrap"><table><thead><tr><th>Plataforma</th><th>Estado</th></tr></thead><tbody><tr><td>Android / Compose</td><td>API experimental</td></tr><tr><td>WebAssembly</td><td>{"Demonstração disponível" if available else "Portabilidade pendente"}</td></tr><tr><td>Figma</td><td>{len(rows)} variantes registradas</td></tr></tbody></table></div></section>'
        content+=f'<section data-doc-panel="specs" id="specs"><h2 id="geometry">Geometria e estados</h2><p>{ESC(geometry)}</p><h2 id="variants">Variantes Figma</h2><div class="table-wrap"><table><thead><tr><th>Propriedades</th><th>Mestre</th></tr></thead><tbody>'+''.join(f'<tr><td>{ESC(axes)}</td><td><a href="{FIGMA+node.replace(":","-")}">{ESC(node)}</a></td></tr>' for _,node,axes in rows)+'</tbody></table></div><h2 id="api">API Kotlin</h2>'
        for path,line,signature in sources[name]:
            content+=f'<pre><code>{ESC(signature)}</code></pre><p><a href="{href(path,sha)}#L{line}">Código-fonte</a></p>'
        content+='</section>'
        content+=f'<section data-doc-panel="guidelines" id="guidelines"><h2 id="usage">Uso recomendado</h2><p>{ESC(guidance)}</p><h2 id="implementation">Implementação</h2><p>Use a API compartilhada, tokens NOUS e estado controlado pelo chamador quando aplicável. Não reproduza componentes por conta própria.</p><p><a href="../develop.html">Guia de desenvolvimento</a> · <a href="../foundations.html">Fundamentos</a></p></section>'
        content+='<section data-doc-panel="accessibility" id="accessibility"><h2 id="interaction">Interação e leitura</h2><p>Valide foco, rótulos, estados desabilitados, RTL, fontes ampliadas e tecnologias assistivas. Não declare aprovação sem evidência específica.</p><h2 id="validation">Validação</h2><p><a href="../accessibility.html">Requisitos de acessibilidade</a> · <a href="../quality.html">Evidências e testes</a></p></section>'
        content+='</div><aside class="article-toc" aria-label="Nesta página"><div class="eyebrow">Nesta página</div><div id="article-links"></div></aside></div>'
        page("components/"+name,name,content,"../","components")
    def render_doc(path):
        p=ROOT/path; text=p.read_text()
        # Concept diagrams remain linked to their repository source, never shown as screenshots.
        text=re.sub(r"!\[([^\]]*)\]\(([^)]+)\)",lambda m:"["+m[1]+" (referência no repositório)]("+href(str((p.parent/m[2]).resolve().relative_to(ROOT)),sha)+")" if not re.match(r"https?://",m[2]) and (p.parent/m[2]).resolve().is_relative_to(ROOT) else "["+m[1]+"]("+m[2]+")",text)
        text=re.sub(r"(?<!!)\[([^\]]+)\]\(([^)]+)\)",lambda m:m[0] if re.match(r"(https?://|#|mailto:)",m[2]) else "["+m[1]+"]("+href(str((p.parent/m[2].split('#')[0]).resolve().relative_to(ROOT)),sha)+("#"+m[2].split("#",1)[1] if "#" in m[2] else "")+")" if (p.parent/m[2].split('#')[0]).resolve().is_relative_to(ROOT) else m[0],text)
        return markdown.markdown(text,extensions=["tables","fenced_code","sane_lists"])
    for key,title,docs in SECTIONS:
        if key in ("index","components"): continue
        body=f'<div class="eyebrow">NOUS Design Reference</div><h1>{ESC(title)}</h1>'
        if key=="playground":
            body+='<p class="intro">Componentes compilados a partir do código Kotlin do Android. A renderização web não substitui evidências Android.</p>'
            body+=('<a class="button" href="runtime/index.html">Abrir laboratório Compose</a>' if live else '<p class="notice">Runtime ainda não incluído nesta publicação; consulte a prova de conceito abaixo.</p>')
            body+='<h2>Primeira fatia</h2><div class="grid">'+''.join('<a class="tile" href="components/'+name+'.html"><h3>'+name+'</h3><p>Escopo experimental</p></a>' for name in LIVE_COMPONENTS)+'</div>'
        if key=="quality":
            body+=stats+'<h2>Estado da evidência</h2><div class="table-wrap"><table><tr><th>Componente</th><th>Capturas</th><th>Estado</th></tr>'+''.join(f'<tr><td><a href="components/{name}.html">{name}</a></td><td>{len(by[name])}</td><td>{"Evidência de emulador; candidato" if by[name] else "Captura pendente"}</td></tr>' for name in data)+'</table></div>'
        if key=="whats-new": docs=["../CHANGELOG.md"]
        for d in docs:
            path=str(Path("docs")/d)
            body+='<section class="doc"><p class="meta"><a href="'+href(str((ROOT/path).resolve().relative_to(ROOT)),sha)+'">Documento de origem · '+ESC(d)+'</a></p>'+render_doc(path)+'</section>'
        page(key,title,body)
    (out/".nojekyll").touch()
    (out/"catalogue.json").write_text(json.dumps({"sha":sha,"components":len(data),"variants":sum(map(len,data.values())),"captured_components":len([k for k,v in by.items() if v]),"captures":len(evid),"live_components":list(LIVE_COMPONENTS) if live else []},indent=2))
    print("Generated",len(data),"component pages;",len(evid),"actual captures")
if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("--out",type=Path,default=ROOT/"_reference");p.add_argument("--sha",required=True);p.add_argument("--playground",type=Path)
    a=p.parse_args();build(a.out,a.sha,a.playground)
