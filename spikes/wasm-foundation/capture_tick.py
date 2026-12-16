"""Real browser rendering and interaction. Check pixels in the shared glyph only."""
from pathlib import Path
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from threading import Thread
from io import BytesIO
from PIL import Image
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parent
DIST = ROOT / "build/dist/wasmJs/productionExecutable"
OUT = ROOT / "build/tick-evidence"

def accent_pixels(raw, accent):
    img = Image.open(BytesIO(raw)).convert("RGB")
    return sum(all(abs(a-b)<=3 for a,b in zip(pixel,accent))
               for pixel in img.crop((46,130,74,158)).getdata())

def main():
    assert (DIST / "index.html").is_file(), "Missing browser distribution"
    assert list(DIST.rglob("*.wasm")), "Missing Wasm binary"
    OUT.mkdir(parents=True, exist_ok=True)
    server = ThreadingHTTPServer(("127.0.0.1", 0),partial(SimpleHTTPRequestHandler,directory=str(DIST)))
    Thread(target=server.serve_forever,daemon=True).start()
    try:
        with sync_playwright() as pw:
            browser=pw.chromium.launch(headless=True)
            for theme,accent in (("light",(65,101,72)),("dark",(155,200,165))):
                page=browser.new_page(viewport={"width":800,"height":420},device_scale_factor=1,color_scheme=theme)
                errors=[]
                wasm=[]
                page.on("pageerror",lambda error: errors.append(str(error)))
                page.on("response",lambda response: wasm.append(response.url) if ".wasm" in response.url and response.ok else None)
                page.goto(f"http://127.0.0.1:{server.server_port}/",wait_until="load")
                page.locator("canvas").first.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                before=page.screenshot(path=str(OUT/f"{theme}-off.png"))
                assert wasm, "No successful Wasm response"
                assert accent_pixels(before,accent)<15, "Unexpected initial accent"
                page.mouse.click(60,144)
                page.mouse.move(760,390)  # Compare resting state, not hover indication.
                page.wait_for_timeout(2000)
                after=page.screenshot(path=str(OUT/f"{theme}-on.png"))
                selected_pixels=accent_pixels(after,accent)
                print(theme, "selected accent pixels:", selected_pixels, flush=True)
                assert selected_pixels>140, "Shared glyph did not render selected fill"
                page.mouse.click(60,144)
                page.mouse.move(760,390)  # Compare resting state, not hover indication.
                page.wait_for_timeout(2000)
                restored=page.screenshot(path=str(OUT/f"{theme}-restored.png"))
                assert accent_pixels(restored,accent)<15, "Shared glyph did not deselect"
                assert not errors, errors
                print(theme, "accent pixels:",accent_pixels(before,accent),accent_pixels(after,accent),accent_pixels(restored,accent))
                page.close()
            browser.close()
    finally:
        server.shutdown()

if __name__=="__main__":
    main()
