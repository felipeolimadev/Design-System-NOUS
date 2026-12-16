"""Capture the real Compose shader fixture, not a generated illustration."""
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from io import BytesIO
from pathlib import Path
from threading import Thread
import json

from PIL import Image, ImageChops
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parent
DIST = ROOT / "build/dist/wasmJs/productionExecutable"
OUT = ROOT / "build/optics-evidence"

def panels(raw):
    image = Image.open(BytesIO(raw)).convert("RGB")
    return [image.crop((x, 112, x+256, 272)) for x in (24,304,584)]

def changes(a,b,box):
    return sum(max(px)>0 for px in ImageChops.difference(a.crop(box),b.crop(box)).getdata())

def verify(raw):
    source, lens, dispersion = panels(raw)
    core = (40,40,216,120)
    roi = (8,8,248,152)
    assert changes(source,lens,core)==0, "Lens changed core"
    assert changes(source,dispersion,core)==0, "Dispersion changed core"
    rim = changes(source,lens,roi)
    chromatic = changes(lens,dispersion,roi)
    assert rim>500, "Refraction did not render"
    assert chromatic>50, "Dispersion did not render"
    return {"rimChanges":rim,"chromaticChanges":chromatic}

def main():
    assert (DIST/"index.html").is_file()
    assert list(DIST.rglob("*.wasm"))
    OUT.mkdir(parents=True,exist_ok=True)
    server=ThreadingHTTPServer(("127.0.0.1",0),partial(SimpleHTTPRequestHandler,directory=str(DIST)))
    Thread(target=server.serve_forever,daemon=True).start()
    result={}
    try:
        with sync_playwright() as pw:
            browser=pw.chromium.launch(headless=True)
            for theme in ("light","dark"):
                page=browser.new_page(viewport={"width":900,"height":440},device_scale_factor=1,color_scheme=theme)
                errors=[]; wasm=[]
                page.on("pageerror",lambda error: errors.append(str(error)))
                page.on("response",lambda r: wasm.append(r.url) if ".wasm" in r.url and r.ok else None)
                page.goto(f"http://127.0.0.1:{server.server_port}/",wait_until="load")
                page.locator("canvas").first.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                raw0=page.screenshot(path=str(OUT/f"{theme}-phase0.png"))
                assert wasm,"No WASM response"
                metrics0=verify(raw0)
                page.mouse.click(120,324)
                page.mouse.move(880,430)
                page.wait_for_timeout(1600)
                raw8=page.screenshot(path=str(OUT/f"{theme}-phase8.png"))
                metrics8=verify(raw8)
                moving=[changes(a,b,(40,40,216,120)) for a,b in zip(panels(raw0),panels(raw8))]
                assert all(n>500 for n in moving),("Source change not propagated",moving)
                page.mouse.click(120,324)
                page.mouse.move(880,430)
                page.wait_for_timeout(1600)
                restored=page.screenshot(path=str(OUT/f"{theme}-restored.png"))
                verify(restored)
                assert all(changes(a,b,(8,8,248,152))==0 for a,b in zip(panels(raw0),panels(restored))),"State did not restore"
                assert not errors,errors
                result[theme]={"phase0":metrics0,"phase8":metrics8,"changedCorePixels":moving}
                (OUT/"results.json").write_text(json.dumps(result,indent=2))
                page.close()
            browser.close()
    finally:
        server.shutdown()

if __name__=="__main__":
    main()
