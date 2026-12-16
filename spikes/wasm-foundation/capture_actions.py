"""Real shared action label, opaque web container and activation checks."""
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from threading import Thread
from io import BytesIO
from PIL import Image, ImageChops
from playwright.sync_api import sync_playwright
from capture_tick import DIST, OUT, accent_pixels

def verify_actions(page, shot, theme, embedded=False):
    def img(raw): return Image.open(BytesIO(raw)).convert("RGB")
    def status(raw): return img(raw).crop((24,282,min(336,img(raw).width),305))
    def same(a,b): return ImageChops.difference(a,b).getbbox() is None
    def click(y):
        if embedded:
            page.frame_locator("#actions-preview-frame").locator("canvas").first.click(position={"x":120,"y":y})
        else:
            page.mouse.click(120,y)
        page.mouse.move(2,2)
        page.wait_for_timeout(350)
    initial=shot("initial")
    assert accent_pixels(initial,(65,101,72),(50,108,95,132))>800
    click(240)
    assert same(status(initial),status(shot("disabled")))
    click(120)
    saved=shot("saved")
    assert not same(status(initial),status(saved))
    click(180)
    both=shot("cancelled")
    assert not same(status(saved),status(both))
    click(240)
    assert same(status(both),status(shot("disabled-after")))
    if not embedded:
        # Capture the exact expected count after a second Save (2/1/0)
        # independently through the pointer path.
        click(120)
        twice_saved=shot("saved-twice")
        assert not same(status(both),status(twice_saved))
        page.reload(wait_until="load")
        page.locator("canvas").first.wait_for(timeout=60000)
        page.wait_for_timeout(3500)
        for _ in range(8):
            page.keyboard.press("Tab")
            page.wait_for_timeout(200)
            raw=page.screenshot()
            if accent_pixels(raw,(255,255,255),(24,112,28,128))>15: break
        else: raise AssertionError("Primary focus not reached")
        shot("focus-primary")
        page.keyboard.press("Space")
        page.wait_for_timeout(350)
        assert same(status(saved),status(shot("key-save")))
        page.keyboard.press("Tab")
        page.wait_for_timeout(250)
        raw=shot("focus-secondary")
        accent=(155,200,165) if theme=="dark" else (65,101,72)
        assert accent_pixels(raw,accent,(24,172,28,188))>15
        page.keyboard.press("Space")
        page.wait_for_timeout(350)
        assert same(status(both),status(shot("key-cancel")))
        page.keyboard.press("Tab")
        page.wait_for_timeout(250)
        raw=shot("skip-disabled")
        assert accent_pixels(raw,accent,(24,232,28,248))<5
        # Standalone Compose focus wraps from Cancel to Save, skipping
        # Unavailable. Confirm the actual focus target before activation.
        assert accent_pixels(raw,(255,255,255),(24,112,28,128))>15, "Tab did not wrap to Save"
        assert same(status(both),status(raw)), "Focus traversal changed counts"
        page.keyboard.press("Space")
        page.wait_for_timeout(350)
        assert same(status(twice_saved),status(shot("key-wrapped-save"))), "Wrapped Save did not activate exactly once"

def main():
    OUT.mkdir(parents=True,exist_ok=True)
    server=ThreadingHTTPServer(("127.0.0.1",0),partial(SimpleHTTPRequestHandler,directory=str(DIST)))
    Thread(target=server.serve_forever,daemon=True).start()
    try:
        with sync_playwright() as pw:
            browser=pw.chromium.launch(headless=True)
            for theme in ("light","dark"):
                page=browser.new_page(viewport={"width":360,"height":350},device_scale_factor=1,color_scheme=theme)
                errors=[]; wasm=[]
                page.on("pageerror",lambda e:errors.append(str(e)))
                page.on("response",lambda r:wasm.append(r.url) if r.ok and ".wasm" in r.url else None)
                page.goto(f"http://127.0.0.1:{server.server_port}/?demo=actions")
                page.locator("canvas").first.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                verify_actions(page,lambda state:page.screenshot(path=str(OUT/f"{theme}-actions-{state}.png")),theme)
                assert wasm and not errors,(wasm,errors)
                page.close()
            browser.close()
    finally: server.shutdown()
if __name__=="__main__": main()
