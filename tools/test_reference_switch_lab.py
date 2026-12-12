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
                errors, interactions = [], []
                page.on("pageerror",lambda e: errors.append(str(e)))
                try:
                    def load(variant,theme):
                        page.goto(base+"/runtime/index.html?lab=g32&component="+variant+"&theme="+theme,
                                  wait_until="domcontentloaded")
                        expect(page.locator("#fallback")).to_have_count(0,timeout=60000)
                        expect(page.locator("html")).to_have_attribute("data-nous-g32-variant",variant,timeout=30000)
                        expect(page.locator("canvas").first).to_be_visible(timeout=30000)
                        # Composition and the first browser frame are separate events.
                        page.evaluate("new Promise(resolve=>requestAnimationFrame(()=>requestAnimationFrame(resolve)))")
                        page.screenshot(path=str(out/f"{width}-{variant}-{theme}-initial.png"))
                    def state(value):
                        expect(page.locator("html")).to_have_attribute("data-nous-g32-state",value,timeout=10000)
                        assert page.evaluate("sessionStorage.getItem('nous-g32-switch-lab')") == value, "Persisted state diverges from Compose"
                    def tap(name):
                        attr = "data-nous-g32-"+name
                        page.wait_for_function("(a)=>document.documentElement.hasAttribute(a)",arg=attr)
                        x,y,w,h = map(float,page.locator("html").get_attribute(attr).split(","))
                        assert w>0 and h>0
                        # ComposeViewport occupies #app. Canvas backing stores can
                        # be scaled and multiple canvases may be present. Use root
                        # CSS coordinates, not an arbitrary canvas origin.
                        point = page.evaluate("""([x,y,w,h])=>{
                            const app=document.querySelector('#app').getBoundingClientRect();
                            const px=app.left+(x+w/2)/devicePixelRatio, py=app.top+(y+h/2)/devicePixelRatio;
                            const target=document.elementFromPoint(px,py);
                            return {px,py,app:app.toJSON(),dpr:devicePixelRatio,
                                target:target?.outerHTML?.slice(0,250),
                                canvases:[...document.querySelectorAll('canvas')].map(c=>({rect:c.getBoundingClientRect().toJSON(),width:c.width,height:c.height})),
                                inside:!!target&&document.querySelector('#app').contains(target)};
                        }""",[x,y,w,h])
                        interactions.append({"control":name,"bounds":[x,y,w,h],"point":point})
                        assert point["inside"], point
                        page.mouse.move(point["px"],point["py"])
                        page.mouse.down()
                        page.wait_for_timeout(90)
                        page.mouse.up()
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
                except Exception:
                    page.screenshot(path=str(out/f"{width}-failure.png"))
                    raise
                finally:
                    (out/f"{width}-input-diagnostics.json").write_text(json.dumps({"interactions":interactions,"errors":errors},indent=2)+"\n")
                    page.close()
        finally:
            browser.close()
finally:
    server.shutdown()
    (out/"report.json").write_text(json.dumps(report,indent=2)+"\n")
print("PASS: G32 real Wasm pointer interaction, disabled state, independent state editing, RTL, reduced motion, reload and reset")
