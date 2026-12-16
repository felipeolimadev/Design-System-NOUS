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

def verify_toast(page, shot, accent, embedded=False):
    """Observe actual pixels and invoke the actual action, not fixture state."""
    def image(raw):
        return Image.open(BytesIO(raw)).convert("RGB")
    def click(x,y):
        if embedded:
            page.frame_locator("#feedback-preview-frame").locator("canvas").first.click(position={"x":x,"y":y})
        else:
            page.mouse.click(x,y)
        page.mouse.move(2,2)
    initial=shot("idle")
    width=image(initial).width
    toast_roi=(24,400,width-24,506)
    count_roi=(24,375,width-24,400)
    def difference(a,b,roi):
        return sum(max(px)>0 for px in ImageChops.difference(image(a).crop(roi),image(b).crop(roi)).getdata())
    def show(with_action):
        x=24+(width-48-8)*(.25 if with_action else .75)+(0 if with_action else 8)
        click(x,350)
        page.wait_for_timeout(600)
    show(True)
    undo=shot("undo")
    assert difference(initial,undo,toast_roi)>500, "Toast missing"
    assert accent_pixels(undo,accent,toast_roi)>350, "Undo action missing"
    # Locate the accent-filled action in the actual rendered toast.
    img=image(undo)
    points=[(x,y) for y in range(toast_roi[1],toast_roi[3])
            for x in range(toast_roi[0],toast_roi[2])
            if all(abs(a-b)<=3 for a,b in zip(img.getpixel((x,y)),accent))]
    x=(min(x for x,y in points)+max(x for x,y in points))/2
    y=(min(y for x,y in points)+max(y for x,y in points))/2
    click(x,y)
    page.wait_for_timeout(400)
    acted=shot("acted")
    assert difference(initial,acted,toast_roi)==0, "Action did not dismiss"
    assert difference(initial,acted,count_roi)>10, "Undo status did not change"
    show(False)
    plain=shot("plain")
    assert difference(acted,plain,toast_roi)>500, "Plain toast missing"
    assert accent_pixels(plain,accent,toast_roi)<15, "Unexpected action"
    if not embedded:
        # Replacement must cancel the old timeout; at 6.6s from the first
        # show the replacement should still be visible.
        page.wait_for_timeout(2700)
        show(False)
        page.wait_for_timeout(2900)
        replaced=shot("replacement")
        assert difference(plain,replaced,toast_roi)==0, "Old timeout dismissed replacement"
        page.wait_for_timeout(3000)
    else:
        page.wait_for_timeout(5700)
    expired=shot("expired")
    assert difference(acted,expired,toast_roi)==0, "Toast failed to expire"
    assert difference(acted,expired,count_roi)==0, "Plain message changed undo status"

def verify_toast_keyboard(page, shot, accent):
    """Actual Tab/Space; no test-only access to Compose state."""
    toast_roi=(24,400,336,506)
    count_roi=(24,375,336,400)
    def difference(a,b,roi):
        first=Image.open(BytesIO(a)).convert("RGB").crop(roi)
        second=Image.open(BytesIO(b)).convert("RGB").crop(roi)
        return sum(max(px)>0 for px in ImageChops.difference(first,second).getdata())
    initial=shot("idle")
    def focus_action():
        page.mouse.click(100,350)
        page.mouse.move(2,2)
        page.wait_for_timeout(650)
        assert difference(initial,shot("shown"),toast_roi)>500
        # Show undo -> Show message -> Undo. Both controls remain in traversal.
        page.keyboard.press("Tab")
        page.keyboard.press("Tab")
        page.wait_for_timeout(300)
    focus_action()
    # Wait past the original six-second deadline while action has focus.
    page.wait_for_timeout(6500)
    held=shot("held-beyond-timeout")
    assert difference(initial,held,toast_roi)>500, "Focused action expired"
    assert difference(initial,held,count_roi)==0, "Focus changed undo count"
    page.keyboard.press("Space")
    page.wait_for_timeout(400)
    acted=shot("keyboard-acted")
    assert difference(initial,acted,toast_roi)==0, "Space did not dismiss focused action"
    assert difference(initial,acted,count_roi)>10, "Space did not invoke Undo"
    # Focus restoration to Show undo: a second Space must reopen the message.
    page.keyboard.press("Space")
    page.wait_for_timeout(650)
    reopened=shot("keyboard-reopened")
    assert difference(acted,reopened,toast_roi)>500, "Trigger focus was not restored"
    page.keyboard.press("Tab")
    page.keyboard.press("Tab")
    page.wait_for_timeout(6500)
    assert difference(acted,shot("second-held"),toast_roi)>500, "Second focused action expired"
    page.keyboard.press("Shift+Tab")
    page.wait_for_timeout(1000)
    assert difference(acted,shot("blur-grace"),toast_roi)>500, "No fresh interval after blur"
    page.wait_for_timeout(5600)
    expired=shot("blur-expired")
    assert difference(acted,expired,toast_roi)==0, "Unfocused action did not expire"
    assert difference(acted,expired,count_roi)==0, "Expiry invoked action"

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
                    page.set_viewport_size({"width":360,"height":510})
                    page.wait_for_timeout(500)
                    verify_toast(page,lambda name:page.screenshot(path=str(OUT/f"{prefix}-toast-{name}.png")),accent)
                    if not reduced:
                        verify_toast_keyboard(page,lambda name:page.screenshot(path=str(OUT/f"{theme}-feedback-toast-keyboard-{name}.png")),accent)
                    assert wasm and not errors,(wasm,errors)
                    page.close()
            browser.close()
    finally:
        server.shutdown()

if __name__=="__main__":
    main()
