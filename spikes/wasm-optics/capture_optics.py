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

def verify_capture(raw):
    source,lens,dispersion=panels(raw)
    core=(40,40,216,120)
    roi=(8,8,248,152)
    # The two output panels must use the captured image. The exact pixel gate
    # includes actual Compose text; the source is not reproduced by a shader.
    assert changes(source,lens,core)==0,"Captured refraction changed core"
    assert changes(source,dispersion,core)==0,"Captured dispersion changed core"
    rim=changes(source,lens,roi)
    chromatic=changes(lens,dispersion,roi)
    assert rim>500,"Captured refraction absent"
    assert chromatic>50,"Captured dispersion absent"
    return {"rimChanges":rim,"chromaticChanges":chromatic}

def capture_layer(page,theme):
    def click(x,y):
        page.mouse.click(x,y)
        page.mouse.move(880,430)
        page.wait_for_timeout(1600)
    def shot(name):
        return page.screenshot(path=str(OUT/f"{theme}-layer-{name}.png"))
    click(712,324)
    click(424,324)
    initial=shot("captured0")
    metrics0=verify_capture(initial)
    click(144,324)
    stale=shot("stale")
    a,b=panels(initial),panels(stale)
    core=(40,40,216,120);roi=(8,8,248,152)
    assert changes(a[0],b[0],core)>500,"Source did not change"
    assert all(changes(x,y,roi)==0 for x,y in zip(a[1:],b[1:])),"Snapshot changed without capture"
    click(424,324)
    fresh=shot("captured1")
    metrics1=verify_capture(fresh)
    assert all(changes(x,y,core)>500 for x,y in zip(a,panels(fresh))),"Recapture did not update panels"
    click(144,324)
    click(424,324)
    restored=shot("restored")
    verify_capture(restored)
    assert all(changes(x,y,roi)==0 for x,y in zip(a,panels(restored))),"Capture did not restore"
    click(712,324)
    verify(shot("returned"))
    return {"capture0":metrics0,"capture1":metrics1,"explicitSnapshot":True}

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
                result[theme]["capturedLayer"]=capture_layer(page,theme)
                assert not errors,errors
                (OUT/"results.json").write_text(json.dumps(result,indent=2))
                page.close()
            browser.close()
    finally:
        server.shutdown()

if __name__=="__main__":
    main()
