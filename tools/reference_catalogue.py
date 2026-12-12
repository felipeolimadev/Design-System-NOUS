"""Functional index and presentation, using the shared migration contract."""
from html import escape
from urllib.parse import urlencode
from validate_component_destinations import normalized

def e(value):
    return escape(str(value), quote=True)

MARKS = {"actions": "↗", "communication": "·", "containment": "▤",
         "navigation": "↔", "selection": "✓", "text": "Aa"}

def group_entries(index, group):
    return sorted((d for d in index["destinations"] if d["group"] == group),
                  key=lambda d: normalized(d["name"]))

def route(item, prefix=""):
    return prefix + "destinations/" + item["id"] + ".html"

def variants(index, item):
    result = list(item["specimens"])
    result += [a["specimen"] for a in index["auxiliary"] if a["destination"] == item["id"]]
    if item["id"] == "G32":
        result += [s for d in index["destinations"] for s in d["specimens"] if s["api"] == "NousSettingsSwitch"]
    return result

def tree(index, selected, prefix):
    current = next((d["id"] for d in index["destinations"]
                    if selected == d["id"] or selected in d["legacy"]), None)
    result = '<div class="component-tree"><div class="eyebrow">Por finalidade</div>'
    for g in index["groups"]:
        items = group_entries(index, g["id"])
        result += '<details' + (' open' if current in {d["id"] for d in items} else '') + '><summary>' + e(g["name"]) + '</summary>'
        for d in items:
            active = ' aria-current="page"' if selected == d["id"] else ''
            result += f'<a{active} href="{e(route(d,prefix))}">{e(d["name"])}</a>'
        result += '</details>'
    result += '<details><summary>APIs e padrões auxiliares</summary>'
    for a in index["auxiliary"]:
        s = a["specimen"]
        result += f'<a href="{e(prefix+s["route"])}">{e(s["api"])}</a>'
    return result + '</details></div>'

def runtime(api, prefix=""):
    return prefix + "runtime/index.html?" + urlencode({"component":api})

def home(index, live):
    switch = next(d for d in index["destinations"] if d["id"] == "G32")
    result = '<section class="reference-hero"><div><p class="eyebrow">Extensions of the mind</p><h1>NOUS Design System</h1><p class="intro">Uma biblioteca Android que aproxima conteúdo, materiais e interação da intenção de quem usa.</p><a class="button" href="components.html">Explorar componentes</a><p class="edition-note">Organic Spatial · experimental</p></div>'
    if live and any(s["api"] == "NousSwitch" and s["web_available"] for s in switch["specimens"]):
        result += f'<figure class="hero-specimen"><iframe class="component-preview" title="Interruptores interativos" data-preview="NousSwitch" src="{e(runtime("NousSwitch"))}" height="340" loading="lazy"></iframe><figcaption><a href="{route(switch)}">Interruptores · consultar ficha</a><span>Compose / WebAssembly</span></figcaption></figure>'
    else:
        result += f'<div class="hero-note"><p class="eyebrow">Um exemplo de escolha</p><h2>Interruptores</h2><p>Alterne uma preferência sem perder o contexto.</p><a href="{route(switch)}">Consultar ficha</a><p class="meta">Demonstração Web não incluída nesta compilação.</p></div>'
    result += '</section><section><h2>Encontre pela finalidade</h2><div class="functional-grid">'
    for g in index["groups"]:
        examples = " · ".join(d["name"] for d in group_entries(index, g["id"])[:3])
        result += f'<a class="functional-group" href="components.html#group-{g["id"]}"><span aria-hidden="true" class="group-mark">{MARKS[g["id"]]}</span><span><strong>{e(g["name"])}</strong><small>{e(examples)}</small></span></a>'
    return result + '</div></section><section class="editorial-links"><h2>Aprenda a construir</h2><p><a href="foundations.html">Fundamentos</a> · <a href="playground.html">Laboratório Compose</a> · <a href="develop.html">Integração</a></p></section>'

def catalogue(index):
    result = '<h1>Componentes</h1><p class="intro">Encontre controles e superfícies por finalidade.</p><label for="search">Buscar componentes</label><input id="search" type="search" placeholder="Ex.: chave, slider, painel" autocomplete="off"><details class="catalogue-filters"><summary>Filtros</summary><label class="filter-label"><input id="live-only" type="checkbox"> Somente demonstrações Web</label><label for="availability-filter">Disponibilidade Android</label><select id="availability-filter"><option value="">Todas</option><option value="legacy_catalogued">API existente</option><option value="candidate_android">Candidato Android</option><option value="missing">Em preparação</option></select></details><p id="result-count" class="meta" aria-live="polite"></p><p id="empty-results" hidden>Nenhum componente encontrado. <button id="reset-search" type="button">Restaurar filtros</button></p>'
    for g in index["groups"]:
        result += f'<section id="group-{g["id"]}" data-destination-group><h2>{e(g["name"])}</h2><div class="destination-grid">'
        for d in group_entries(index,g["id"]):
            vv = variants(index,d)
            available = any(s["web_available"] for s in vv)
            terms = d["search_terms"] + [normalized(d["purpose"]), normalized(g["name"]),d["id"].lower()]
            # A legacy settings switch belongs to G26 in search, but is also a G32 example.
            aliases = [s["api"] for s in vv if normalized(s["api"]) in d["search_terms"]]
            status = "Em preparação" if d["android_status"] == "missing" else "Candidato Android · Web pendente" if d["android_status"] == "candidate_android" else "Demonstração Web" if available else "Android · Web pendente"
            result += f'<a class="destination-card" data-destination="{d["id"]}" data-terms="{e("|".join(terms))}" data-variants="{e("|".join(aliases))}" data-live="{int(available)}" data-status="{d["android_status"]}" href="{route(d)}"><span class="group-mark" aria-hidden="true">{MARKS[g["id"]]}</span><span><h3>{e(d["name"])}</h3><p>{e(d["purpose"])}</p><small>{status}</small></span></a>'
        result += '</div></section>'
    result += '<section id="auxiliary"><h2>Fundamentos e padrões</h2><ul class="auxiliary-list">'
    for a in index["auxiliary"]:
        if a["destination"] is None:
            s = a["specimen"]
            result += f'<li data-auxiliary="{e(s["api"])}"><a href="{e(s["route"])}">{e(s["api"])}</a></li>'
    return result + '</ul></section>'

def detail(index, item, plan_href):
    vv = variants(index,item)
    primary = next((s for s in vv if s["api"] == item["example"]),None)
    group = next(g for g in index["groups"] if g["id"] == item["group"])
    result = f'<article class="functional-detail"><div class="breadcrumb"><a href="../components.html">Componentes</a> / <a href="../components.html#group-{group["id"]}">{e(group["name"])}</a></div><h1>{e(item["name"])}</h1><p class="intro">{e(item["purpose"])}</p>'
    available = [s for s in vv if s["web_available"]]
    if primary and primary["web_available"]:
        switch_lab = item["id"] == "G32" and {"NousSwitch", "NousSettingsSwitch", "SpatialTactileSwitch"}.issubset({s["api"] for s in available})
        url = runtime(primary["api"],"../") + ("&lab=g32" if switch_lab else "")
        result += f'<section id="overview"><figure class="native-figure"><div class="native-stage functional-stage"><iframe id="destination-preview" class="component-preview" title="Demonstração de {e(item["name"])}" data-preview="{e(primary["api"])}" src="{e(url)}" height="{580 if switch_lab else 420}" loading="lazy"></iframe></div><figcaption><span>Compose · exemplo interativo</span><a id="open-preview" href="{e(url)}">Abrir em tela maior</a></figcaption></figure><div class="demo-options"><label for="destination-variant">Variante</label><select id="destination-variant">'
        for s in available:
            api = s["api"]
            label = item.get("variant_labels", {}).get(api, api)
            result += f'<option value="{e(api)}"{" selected" if api==primary["api"] else ""}>{e(label)}</option>'
        result += '</select><button id="reset-preview" type="button">Restaurar</button></div><p class="meta">' + ('Alterne a preferência e experimente o controle em outra direção ou com movimento reduzido. O valor acompanha a variante escolhida nesta prévia.' if switch_lab else 'Espécimes legados em revisão. Trocar a variante reinicia o exemplo.') + '</p></section>'
    else:
        result += '<section id="overview" class="pending-preview"><strong>Demonstração indisponível</strong><p>' + ('API Android candidata em validação. WebAssembly ainda não disponível.' if item.get('candidate_apis') else 'Componente em preparação.' if not primary else 'WebAssembly não incluído nesta compilação.') + ' Nenhuma interação é simulada.</p></section>'
    if item["id"] == "G32":
        snippet = """import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch

@Composable
fun NotificationPreference() {
    var checked by rememberSaveable { mutableStateOf(false) }
    NousSettingsSwitch(
        title = "Notificações",
        description = "Receber avisos",
        checked = checked,
        onCheckedChange = { checked = it }
    )
}"""
        result += '<section id="usage"><h2>Uso</h2><p>Use para alternar uma preferência binária com efeito imediato. Mantenha o rótulo junto ao controle; não dependa apenas da cor.</p><p>Evite para executar comandos, escolher várias opções ou confirmar formulários.</p><p>O contato aparece no disco. O trilho mede 54 × 32 dp, o disco mede 26 dp e o alvo isolado tem pelo menos 80 × 48 dp. O sinal acompanha a posição do disco. Com movimento reduzido, disco e sinal trocam juntos.</p></section><section id="implementation"><h2>Implementação</h2><p>O estado pertence ao chamador.</p><pre><code id="switch-code">' + e(snippet) + '</code></pre><button type="button" data-copy="switch-code">Copiar Kotlin</button> <span id="copy-status" class="meta" role="status"></span></section><section id="accessibility"><h2>Acessibilidade</h2><p>Preserve papel de switch, estado binário, indisponibilidade e rótulo. O foco por teclado aparece ao redor do trilho. O <a href="https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48994941378">contrato Android da R68</a> passou nas APIs 29, 31 e 35. A paridade de teclado e leitor de tela Web ainda está em revisão. A confirmação háptica depende do Android.</p></section>'
    elif item["id"] == "G27":
        result += (
            '<section id="usage"><h2>Uso</h2><p>Use o menu para ações próximas à âncora. '
            'Para um valor persistente, use o campo com rótulo, valor atual e seta.</p></section>'
            '<section id="implementation"><h2>Implementação</h2><p>A janela opaca mantém uma folga '
            'de 4 dp em relação à âncora. O campo e o menu compartilham a mesma janela e os mesmos itens de escolha.</p></section>'
            '<section id="accessibility"><h2>Acessibilidade</h2><p>Preserve o rótulo da âncora e deixe o conteúdo '
            'rolar quando necessário. Teste o fechamento por Escape e a volta de foco à origem.</p></section>'
        )
    elif item["id"] == "G30":
        result += (
            '<section id="usage"><h2>Uso</h2><p>Ajuste um valor, um intervalo ou uma medida por passos. '
            'Mantenha os limites e a unidade explícitos quando forem relevantes.</p></section>'
            '<section id="implementation"><h2>Implementação</h2><p>O estado pertence ao chamador. '
            'O ensaio acetinado compara o mesmo botão e o mesmo disco em três níveis de qualidade. '
            'O disco da demonstração mantém o acabamento de referência. '
            '<a href="https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/49014367492">'
            'Comparação Android da R85</a>.</p></section>'
            '<section id="accessibility"><h2>Acessibilidade</h2><p>Exponha um valor por peça. '
            'Declare o valor atual e os limites na escala que o usuário reconhece. Confira a navegação '
            'por teclado e o sentido lógico em RTL.</p></section>'
        )
    elif item["id"] == "G25" and item.get("candidate_apis"):
        result += '<section id="usage"><h2>Uso</h2><p>Separe grupos no mesmo plano. Prefira espaço se o contraste entre planos já for suficiente. Linha de 1 dp, recuos lógicos; sem sombra ou movimento.</p></section><section id="implementation"><h2>Implementação candidata</h2><pre><code>NousDivider(startInset = 24.dp)\nNousVerticalDivider(length = 48.dp)</code></pre><p>API Android em revisão; sem evidência Figma nem demonstração Web atribuída.</p></section><section id="accessibility"><h2>Acessibilidade</h2><p>Separador decorativo: não cria alvo de toque, foco ou anúncio. Validação específica pendente.</p></section>'
    else:
        result += f'<section id="usage"><h2>Uso</h2><p>{e(item["purpose"])}</p><p>Ficha consolidada em revisão.</p></section><section id="implementation"><h2>Implementação</h2><p>Consulte as APIs existentes abaixo.</p></section><section id="accessibility"><h2>Acessibilidade</h2><p>Validação específica em preparação. Consulte os <a href="../accessibility.html">requisitos</a>.</p></section>'
    result += '<details class="technical-details" id="details"><summary>Detalhes técnicos</summary><p><a href="' + e(plan_href) + '">Ficha normativa NOUS-M3</a> · <a href="../quality.html">Qualidade e evidências</a></p><ul class="legacy-links">'
    for s in vv:
        url = "../" + s["route"]
        result += f'<li><a href="{e(url)}">{e(s["api"])}</a> · <a href="{e(url)}#specs">Especificações</a> · <a href="{e(url)}#maturity">Maturidade</a></li>'
    return result + '</ul></details></article>'
