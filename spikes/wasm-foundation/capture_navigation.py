"""Real Compose tab cells, independent opaque animated capsule, keyboard."""
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from threading import Thread
from io import BytesIO
from PIL import Image, ImageChops
from playwright.sync_api import sync_playwright
from capture_tick import DIST, OUT, accent_pixels

def verify_navigation(page, shot, theme, embedded=False):
    selected_color=(69,98,76) if theme=="dark" else (185,210,184)
    accent=(155,200,165) if theme=="dark" else (65,101,72)
    def img(raw): return Image.open(BytesIO(raw)).convert("RGB")
    initial=shot("initial")
    w=min(360,img(initial).width-48)
    cell=(w-8)/3
    def center(i): return 28+(i+.5)*cell
    def check(raw,selected):
        counts=[accent_pixels(raw,selected_color,(int(center(i)-8),103,int(center(i)+8),110)) for i in range(3)]
        assert counts[selected]>65 and all(n<5 for i,n in enumerate(counts) if i!=selected),("Capsule selection",selected,counts)
    def click(i):
        if embedded:
            page.frame_locator("#navigation-preview-frame").locator("canvas").first.click(position={"x":center(i),"y":128})
        else:
            page.mouse.click(center(i),128)
        page.mouse.move(2,2)
        page.wait_for_timeout(1600)
    check(initial,0)
    for i in (2,1,0):
        click(i)
        raw=shot(f"selected-{i}")
        check(raw,i)
        if i!=0:
            assert ImageChops.difference(img(initial).crop((24,184, min(300,img(initial).width),212)),
                img(raw).crop((24,184,min(300,img(raw).width),212))).getbbox(), "Destination label did not update"
    if not embedded:
        page.reload(wait_until="load")
        page.locator("canvas").first.wait_for(timeout=60000)
        page.wait_for_timeout(3500)
        # Focus the second tab with actual keyboard traversal, not DOM injection.
        for _ in range(8):
            page.keyboard.press("Tab")
            page.wait_for_timeout(250)
            raw=page.screenshot()
            left=int(28+cell)
            if accent_pixels(raw,accent,(left,118,left+3,138))>15:
                break
        else: raise AssertionError("Second tab did not receive keyboard focus")
        page.keyboard.press("Space")
        page.wait_for_timeout(1600)
        page.keyboard.press("Tab")
        page.wait_for_timeout(250)
        check(shot("keyboard-selected"),1)

def main():
    OUT.mkdir(parents=True,exist_ok=True)
    server=ThreadingHTTPServer(("127.0.0.1",0),partial(SimpleHTTPRequestHandler,directory=str(DIST)))
    Thread(target=server.serve_forever,daemon=True).start()
    try:
        with sync_playwright() as pw:
            browser=pw.chromium.launch(headless=True)
            for theme in ("light","dark"):
                page=browser.new_page(viewport={"width":360,"height":260},device_scale_factor=1,color_scheme=theme)
                errors=[]; wasm=[]
                page.on("pageerror",lambda e:errors.append(str(e)))
                page.on("response",lambda r:wasm.append(r.url) if r.ok and ".wasm" in r.url else None)
                page.goto(f"http://127.0.0.1:{server.server_port}/?demo=navigation")
                page.locator("canvas").first.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                verify_navigation(page,lambda state:page.screenshot(path=str(OUT/f"{theme}-navigation-{state}.png")),theme)
                assert wasm and not errors,(wasm,errors)
                page.close()
            browser.close()
    finally:
        server.shutdown()
if __name__=="__main__": main()
