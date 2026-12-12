"""Exercise the actual G32 Compose/Wasm specimen, never HTML substitutes."""
import functools
import http.server
import json
import sys
import threading
from pathlib import Path
from playwright.sync_api import sync_playwright, expect

root, out = map(lambda s: Path(s).resolve(), sys.argv[1:3])
out.mkdir(parents=True, exist_ok=True)
server = http.server.ThreadingHTTPServer(("127.0.0.1", 0),
    functools.partial(http.server.SimpleHTTPRequestHandler, directory=str(root)))
threading.Thread(target=server.serve_forever, daemon=True).start()
base = f"http://127.0.0.1:{server.server_port}"
report = {}
try:
    with sync_playwright() as p:
        browser = p.chromium.launch(args=["--use-angle=swiftshader","--enable-unsafe-swiftshader"])
        try:
            for width,height in ((390,720),(880,780)):
                page = browser.new_page(viewport={"width":width,"height":height},device_scale_factor=1)
                errors = []
                page.on("pageerror",lambda e: errors.append(str(e)))
                try:
                    def load(variant,theme):
                        page.goto(base+"/runtime/index.html?lab=g32&component="+variant+"&theme="+theme,
                                  wait_until="domcontentloaded")
                        expect(page.locator("#fallback")).to_have_count(0,timeout=60000)
                        expect(page.locator("html")).to_have_attribute("data-nous-g32-variant",variant,timeout=30000)
                    def state(value):
                        expect(page.locator("html")).to_have_attribute("data-nous-g32-state",value,timeout=10000)
                    def tap(name):
                        attr = "data-nous-g32-"+name
                        page.wait_for_function("(a)=>document.documentElement.hasAttribute(a)",arg=attr)
                        x,y,w,h = map(float,page.locator("html").get_attribute(attr).split(","))
                        assert w>0 and h>0
                        canvas = page.locator("canvas").first.bounding_box()
                        assert canvas and x+w/2<canvas["width"] and y+h/2<canvas["height"], (name,x,y,w,h,canvas)
                        page.mouse.click(canvas["x"]+x+w/2,canvas["y"]+y+h/2)
                    for variant in ("NousSwitch","NousSettingsSwitch","SpatialTactileSwitch"):
                        load(variant,"light")
                        state("false,true,false,false")
                        tap("specimen"); state("true,true,false,false")
                        tap("enabled"); state("true,false,false,false")
                        tap("specimen"); page.wait_for_timeout(350); state("true,false,false,false")
                        tap("value"); state("false,false,false,false")
                        tap("rtl"); state("false,false,true,false")
                        tap("motion"); state("false,false,true,true")
                        load(variant,"dark")
                        state("false,false,true,true")
                        page.screenshot(path=str(out/f"{width}-{variant}-dark-rtl-disabled.png"))
                        tap("reset"); state("false,true,false,false")
                        tap("specimen"); state("true,true,false,false")
                        page.screenshot(path=str(out/f"{width}-{variant}-dark-on.png"))
                        tap("reset"); state("false,true,false,false")
                    assert not errors, errors
                    report[str(width)]={"variants":3,"disabled_ignores_touch":True,"persist_on_theme_reload":True,"reset":True}
                finally:
                    page.close()
        finally:
            browser.close()
finally:
    server.shutdown()
    (out/"report.json").write_text(json.dumps(report,indent=2)+"\n")
print("PASS: G32 real Wasm pointer interaction, disabled state, independent state editing, RTL, reduced motion, reload and reset")
