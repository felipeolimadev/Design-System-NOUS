"""Real shared loader: idle, morphing while mounted, stop, reduced-motion fallback."""
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from threading import Thread
from io import BytesIO
from PIL import Image, ImageChops
from playwright.sync_api import sync_playwright
from capture_tick import DIST, OUT, accent_pixels

ROI=(24,96,88,160)

def crop(raw):
    return Image.open(BytesIO(raw)).convert("RGB").crop(ROI)

def changed(a,b):
    return sum(max(px)>0 for px in ImageChops.difference(crop(a),crop(b)).getdata())

def verify_feedback(page, shot, accent, reduced=False, embedded=False):
    # shot(name) returns the canvas/frame screenshot, preserving all states.
    idle=shot("idle")
    assert accent_pixels(idle,accent,ROI)<15
    click = (lambda: page.frame_locator("#feedback-preview-frame").locator("canvas").first.click(position={"x":120,"y":208})) if embedded else (lambda: page.mouse.click(120,208))
    click()
    page.mouse.move(2,2)
    page.wait_for_timeout(400)
    frames=[]
    for index in range(5):
        frames.append(shot(f"running-{index}"))
        page.wait_for_timeout(210)
    assert all(accent_pixels(raw,accent,ROI)>100 for raw in frames), "Indicator absent"
    deltas=[changed(a,b) for a,b in zip(frames,frames[1:])]
    if reduced:
        assert all(n==0 for n in deltas), ("Reduced motion changed",deltas)
    else:
        assert sum(n>50 for n in deltas)>=2, ("No morphing movement",deltas)
    click()
    page.mouse.move(2,2)
    page.wait_for_timeout(400)
    stopped=shot("stopped")
    page.wait_for_timeout(600)
    stable=shot("stopped-stable")
    assert changed(idle,stopped)==0 and changed(stopped,stable)==0, "Loader did not stop/restore"
    print("Feedback", "reduced" if reduced else "animated", "pixel differences",deltas,flush=True)

def verify_live_preference(page, shot, accent):
    # No reload or new start click between animated/static/animated states.
    idle=shot("idle")
    page.mouse.click(120,208)
    page.mouse.move(2,2)
    page.wait_for_timeout(400)
    def sample(name, static):
        frames=[]
        for i in range(5):
            frames.append(shot(f"{name}-{i}"))
            page.wait_for_timeout(210)
        assert all(accent_pixels(raw,accent,ROI)>100 for raw in frames)
        deltas=[changed(a,b) for a,b in zip(frames,frames[1:])]
        if static:
            assert all(n==0 for n in deltas), (name,deltas)
        else:
            assert sum(n>50 for n in deltas)>=2, (name,deltas)
        print("Live motion",name,deltas,flush=True)
    sample("initial",False)
    page.emulate_media(reduced_motion="reduce")
    page.wait_for_timeout(400)
    sample("reduced",True)
    page.emulate_media(reduced_motion="no-preference")
    page.wait_for_timeout(400)
    sample("resumed",False)
    page.mouse.click(120,208)
    page.mouse.move(2,2)
    page.wait_for_timeout(400)
    assert changed(idle,shot("stopped"))==0
    # Changing preference while idle must not mount a running indicator.
    page.emulate_media(reduced_motion="reduce")
    page.wait_for_timeout(400)
    assert changed(idle,shot("idle-reduced"))==0
    page.emulate_media(reduced_motion="no-preference")
    page.wait_for_timeout(400)
    assert changed(idle,shot("idle-restored"))==0

def main():
    OUT.mkdir(parents=True,exist_ok=True)
    server=ThreadingHTTPServer(("127.0.0.1",0),partial(SimpleHTTPRequestHandler,directory=str(DIST)))
    Thread(target=server.serve_forever,daemon=True).start()
    try:
        with sync_playwright() as pw:
            browser=pw.chromium.launch(headless=True)
            for theme,accent in (("light",(65,101,72)),("dark",(155,200,165))):
                for reduced in (False,True):
                    page=browser.new_page(viewport={"width":360,"height":294},device_scale_factor=1,color_scheme=theme,reduced_motion="reduce" if reduced else "no-preference")
                    errors=[]; wasm=[]
                    page.on("pageerror",lambda e:errors.append(str(e)))
                    page.on("response",lambda r:wasm.append(r.url) if r.ok and ".wasm" in r.url else None)
                    page.goto(f"http://127.0.0.1:{server.server_port}/?demo=feedback")
                    page.locator("canvas").first.wait_for(timeout=60000)
                    page.wait_for_timeout(3500)
                    prefix=f"{theme}-feedback-"+("reduced" if reduced else "animated")
                    verify_feedback(page,lambda name:page.screenshot(path=str(OUT/f"{prefix}-{name}.png")),accent,reduced)
                    if not reduced:
                        verify_live_preference(page,lambda name:page.screenshot(path=str(OUT/f"{theme}-feedback-live-{name}.png")),accent)
                    assert wasm and not errors,(wasm,errors)
                    page.close()
            browser.close()
    finally:
        server.shutdown()

if __name__=="__main__":
    main()
