#!/usr/bin/env python3
import json,sys
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlsplit,unquote
root=Path(sys.argv[1]).resolve()
meta=json.loads((root/"catalogue.json").read_text())
assert meta["components"]==71 and meta["variants"]==342
assert len(list((root/"components").glob("*.html")))==71
class Links(HTMLParser):
    def __init__(self): super().__init__(); self.links=[]
    def handle_starttag(self,tag,attrs):
        for key,value in attrs:
            if key in ("href","src") and value: self.links.append(value)
for page in root.rglob("*.html"):
    parser=Links();parser.feed(page.read_text())
    for url in parser.links:
        u=urlsplit(url)
        if not u.scheme and not u.netloc and u.path:
            p=(page.parent/unquote(u.path)).resolve()
            assert p.is_relative_to(root) and p.exists(),(page,url)
assert len(list((root/"evidence").glob("*.png")))==meta["captures"]
print("PASS: 71 component pages, 342 variants, local links and evidence inventory")
