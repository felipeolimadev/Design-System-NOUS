#!/usr/bin/env python3
import json,sys
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlsplit,unquote,parse_qs
root=Path(sys.argv[1]).resolve()
meta=json.loads((root/"catalogue.json").read_text())
assert meta["components"]==71 and meta["variants"]==342
pages=list((root/"components").glob("*.html"))
assert len(pages)==71
assert set(meta["maturity"])=={p.stem for p in pages}
destination_index=json.loads((root/"component-destinations.json").read_text(encoding="utf-8"))
assert destination_index["sha"]==meta["sha"]
assert destination_index["counts"]=={"destinations":37,"legacy_apis":71,"figma_variants":342,"primary_apis":58,"auxiliary_apis":13,"missing_destinations":9,"candidate_destinations":1}
specimens=[s for d in destination_index["destinations"] for s in d["specimens"]]+[a["specimen"] for a in destination_index["auxiliary"]]
assert len(specimens)==71 and {s["api"] for s in specimens}=={p.stem for p in pages}
assert len({v["node"] for s in specimens for v in s["figma_variants"]})==342
assert all((root/s["route"]).is_file() for s in specimens)
assert {s["api"] for s in specimens if s["web_available"]}==set(meta["live_components"])
assert all((root/a["documentation"]).is_file() for a in destination_index["auxiliary"])
destinations=list((root/"destinations").glob("*.html"))
assert {p.stem for p in destinations}=={d["id"] for d in destination_index["destinations"]}
catalogue=(root/"components.html").read_text()
assert catalogue.count('data-destination="')==37
assert catalogue.count('data-destination-group')==6
home=(root/"index.html").read_text()
assert '<h1>NOUS Design System</h1>' in home and 'class="metric"' not in home
assert home.count('class="functional-group"')==6
assert home.count('class="rail-link"')==4
for d in destination_index["destinations"]:
    source=(root/"destinations"/(d["id"]+".html")).read_text()
    assert 'id="details"' in source and 'id="accessibility"' in source
    assert ('id="destination-preview"' in source)==(d["example"] in meta["live_components"])
    for s in d["specimens"]:
        assert "../"+s["route"] in source
assert 'NousSettingsSwitch' in (root/"destinations/G32.html").read_text()
assert all(0<=v["percent"]<=100 and v["verified"]<=v["applicable"] for v in meta["maturity"].values())
class Links(HTMLParser):
    def __init__(self): super().__init__(); self.links=[]; self.frames=[]; self.images=[]; self.tabs=set(); self.maturity=[]
    def handle_starttag(self,tag,attrs):
        attrs=dict(attrs)
        for key in ("href","src"):
            if attrs.get(key): self.links.append(attrs[key])
        if tag=="iframe": self.frames.append(attrs)
        if tag=="img": self.images.append(attrs)
        if "data-doc-tab" in attrs: self.tabs.add(attrs["data-doc-tab"])
        if tag=="a" and "maturity-inline" in attrs.get("class","").split(): self.maturity.append(attrs)
for page in root.rglob("*.html"):
    parser=Links();parser.feed(page.read_text())
    for url in parser.links:
        u=urlsplit(url)
        if not u.scheme and not u.netloc and u.path:
            p=(page.parent/unquote(u.path)).resolve()
            assert p.is_relative_to(root) and p.exists(),(page,url)
    if page in pages:
        assert parser.tabs=={"overview","specs","guidelines","accessibility","maturity"},page
        score=meta["maturity"][page.stem]
        assert len(parser.maturity)==1,page
        assert parser.maturity[0]["href"]=="#maturity",page
        assert parser.maturity[0]["aria-label"]==f'Maturidade NOUS: {score["percent"]}%, {score["verified"]} de {score["applicable"]} critérios comprovados',page
        assert not parser.images,page
        supported=page.stem in meta["live_components"]
        assert len(parser.frames)==int(supported),page
        if supported:
            assert parse_qs(urlsplit(parser.frames[0]["src"]).query)["component"]==[page.stem]
assert not list((root/"evidence").glob("*.png"))
print("PASS: 71 pages, 342 variants, five documentation tabs, native preview routing, local links, no public PNG captures")
