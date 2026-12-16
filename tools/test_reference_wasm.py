"""Verify the exact staged Pages payload under a project subpath, not file://."""
from pathlib import Path
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from threading import Thread
import sys

ROOT = Path(__file__).resolve().parents[1]
def main():
    sys.path.insert(0, str(ROOT / "spikes/wasm-foundation"))
    from capture_tick import accent_pixels, verify_radio, verify_track, verify_switch
    from capture_feedback import verify_feedback, verify_toast
    from capture_navigation import verify_navigation
    from capture_actions import verify_actions
    from playwright.sync_api import sync_playwright
    stage = ROOT / "build/reference-site"
    assert list((stage / "previews/tick").rglob("*.wasm"))
    out = ROOT / "build/reference-browser"
    out.mkdir(parents=True, exist_ok=True)
    server = ThreadingHTTPServer(("127.0.0.1", 0), partial(SimpleHTTPRequestHandler, directory=str(stage.parent)))
    Thread(target=server.serve_forever, daemon=True).start()
    try:
        with sync_playwright() as pw:
            browser = pw.chromium.launch(headless=True)
            for name, width, height, theme, accent in (
                ("desktop-light",1440,1080,"light",(65,101,72)),
                ("desktop-dark",1440,1080,"dark",(155,200,165)),
                ("mobile-dark",390,844,"dark",(155,200,165)),
            ):
                page = browser.new_page(viewport={"width":width,"height":height},device_scale_factor=1,color_scheme=theme)
                wasm, errors = [], []
                page.on("response", lambda response: wasm.append(response.url) if response.ok and ".wasm" in response.url else None)
                page.on("pageerror", lambda error: errors.append(str(error)))
                page.goto(f"http://127.0.0.1:{server.server_port}/reference-site/")
                page.locator("#load-tick").scroll_into_view_if_needed()
                assert not wasm and page.locator("#tick-preview-frame").count() == 0
                page.locator("#load-tick").click()
                frame = page.locator("#tick-preview-frame")
                canvas = page.frame_locator("#tick-preview-frame").locator("canvas").first
                canvas.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                assert wasm and all("/reference-site/previews/tick/" in url for url in wasm)
                assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
                initial=frame.screenshot()
                assert accent_pixels(initial, accent) < 15
                verify_radio(initial, accent, 0)
                for selected in (True, False):
                    canvas.click(position={"x":60,"y":144})
                    page.mouse.move(2,2)
                    page.wait_for_timeout(2000)
                    raw = frame.screenshot(path=str(out / f"{name}-wasm-{'on' if selected else 'restored'}.png"))
                    pixels = accent_pixels(raw, accent)
                    assert (pixels > 140 if selected else pixels < 15), (name, selected, pixels)
                    if selected:
                        page.screenshot(path=str(out / f"{name}-wasm-embedded.png"))
                for choice,y in ((1,288),(0,224)):
                    canvas.click(position={"x":66,"y":y})
                    page.mouse.move(2,2)
                    page.wait_for_timeout(2000)
                    raw=frame.screenshot(path=str(out / f"{name}-wasm-radio-{choice}.png"))
                    verify_radio(raw, accent, choice)
                    assert accent_pixels(raw,accent)<15, "Radio changed tick"
                # Width can be narrower than the nominal 320 dp fixture.
                track_width=min(320,frame.bounding_box()["width"]-64)
                assert track_width>160
                verify_track(frame.screenshot(),accent,.5,int(track_width))
                canvas.click(position={"x":32+track_width*.75,"y":388})
                page.mouse.move(2,2)
                page.wait_for_timeout(500)
                verify_track(frame.screenshot(path=str(out / f"{name}-wasm-track.png")),accent,.75,int(track_width))
                # Use actual iframe coordinates and the narrower mobile track.
                frame.scroll_into_view_if_needed()
                bounds=frame.bounding_box()
                travel=track_width-40
                grab_x=bounds["x"]+32+travel*.75+30
                grab_y=bounds["y"]+388
                page.mouse.move(grab_x,grab_y)
                page.mouse.down()
                page.wait_for_timeout(300)
                verify_track(frame.screenshot(path=str(out / f"{name}-wasm-grab.png")),accent,.75,int(track_width))
                page.mouse.move(grab_x+travel*.10,grab_y,steps=6)
                page.mouse.up()
                page.mouse.move(2,2)
                page.wait_for_timeout(500)
                verify_track(frame.screenshot(path=str(out / f"{name}-wasm-grab-moved.png")),accent,.85,int(track_width))
                verify_switch(frame.screenshot(),accent,False,int(track_width))
                for enabled in (True,False):
                    canvas.click(position={"x":32+track_width-48,"y":506})
                    page.mouse.move(2,2)
                    page.wait_for_timeout(1800)
                    raw=frame.screenshot(path=str(out / f"{name}-wasm-switch-{int(enabled)}.png"))
                    verify_switch(raw,accent,enabled,int(track_width))
                    verify_track(raw,accent,.85,int(track_width))
                page.locator("#load-tick").click()
                assert page.locator("#tick-preview-frame").count() == 0
                assert page.locator("#feedback-preview-frame").count()==0
                page.locator("#load-feedback").click()
                feedback=page.locator("#feedback-preview-frame")
                page.frame_locator("#feedback-preview-frame").locator("canvas").first.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                verify_feedback(page,lambda state:feedback.screenshot(path=str(out/f"{name}-feedback-{state}.png")),accent,embedded=True)
                verify_toast(page,lambda state:feedback.screenshot(path=str(out/f"{name}-feedback-toast-{state}.png")),accent,embedded=True)
                page.locator("#load-feedback").click()
                assert page.locator("#feedback-preview-frame").count()==0
                assert page.locator("#navigation-preview-frame").count()==0
                page.locator("#load-navigation").click()
                navigation=page.locator("#navigation-preview-frame")
                page.frame_locator("#navigation-preview-frame").locator("canvas").first.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                verify_navigation(page,lambda state:navigation.screenshot(path=str(out/f"{name}-navigation-{state}.png")),theme,embedded=True)
                page.locator("#load-navigation").click()
                assert page.locator("#navigation-preview-frame").count()==0
                page.locator("#load-actions").click()
                actions=page.locator("#actions-preview-frame")
                page.frame_locator("#actions-preview-frame").locator("canvas").first.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                verify_actions(page,lambda state:actions.screenshot(path=str(out/f"{name}-actions-{state}.png")),theme,embedded=True)
                page.locator("#load-actions").click()
                assert actions.count()==0
                # Filtering out a mounted specimen must destroy its browsing
                # context. Keeping a match must preserve the existing instance.
                for kind, query in (("tick", "GlassTick"), ("navigation", "GlassTabs"), ("feedback", "GlassLoader"), ("actions", "GlassTextAction")):
                    button=page.locator(f"#load-{kind}")
                    button.click()
                    frame=page.locator(f"#{kind}-preview-frame")
                    child=page.frame_locator(f"#{kind}-preview-frame").locator("canvas").first
                    child.wait_for(timeout=60000)
                    page.wait_for_timeout(1200)
                    context=frame.element_handle().content_frame()
                    assert context is not None
                    if kind=="feedback":
                        child.click(position={"x":120,"y":208})
                        page.wait_for_timeout(400)
                        assert accent_pixels(frame.screenshot(),accent,(24,96,88,160))>100
                    page.locator("#search").fill(query)
                    assert frame.count()==1 and frame.is_visible()
                    assert not context.is_detached()
                    page.locator("#search").fill("zz-no-matches")
                    assert frame.count()==0 and context.is_detached()
                    assert button.get_attribute("aria-expanded")=="false"
                    assert page.locator(f"#{kind}-host").is_hidden()
                    page.locator("#search").fill("")
                    assert button.is_visible() and frame.count()==0
                    assert button.inner_text()=="Carregar exemplo nativo"
                assert not errors, errors
                page.close()
            browser.close()
    finally:
        server.shutdown()

if __name__ == "__main__":
    main()
