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

def accent_pixels(raw, accent, bounds=(46,130,74,158)):
    img = Image.open(BytesIO(raw)).convert("RGB")
    return sum(all(abs(a-b)<=3 for a,b in zip(pixel,accent))
               for pixel in img.crop(bounds).getdata())

def verify_radio(raw, accent, choice):
    counts = [accent_pixels(raw, accent, (52,y-14,80,y+14)) for y in (224,288)]
    assert counts[choice] > 140 and counts[1-choice] < 15, ("Radio exclusivity",choice,counts)
    return counts

def focus_by_tab(page, accent, y, key="Tab"):
    # Inspect the actual Compose focus outline, outside the glyph.
    for _ in range(8):
        page.keyboard.press(key)
        page.wait_for_timeout(250)
        raw = page.screenshot()
        if accent_pixels(raw, accent, (32,y-14,36,y+14)) > 20:
            return raw
    raise AssertionError(f"Keyboard focus did not reach row at y={y}")

def verify_keyboard(page, accent, theme):
    page.reload(wait_until="load")
    page.locator("canvas").first.wait_for(timeout=60000)
    page.wait_for_timeout(3500)
    page.mouse.move(760,390)
    tick_focus=focus_by_tab(page,accent,144)
    assert accent_pixels(tick_focus,accent)<15
    (OUT/f"{theme}-keyboard-focus.png").write_bytes(tick_focus)
    page.keyboard.press("Space")
    page.wait_for_timeout(1800)
    page.screenshot(path=str(OUT/f"{theme}-keyboard-on.png"))
    # Default Compose focus indication also tints the glyph. Do not compare
    # its focused RGB against the unfocused semantic accent. Move focus using
    # the real keyboard, then evaluate the same strict glyph gate as pointer.
    on=focus_by_tab(page,accent,224)
    (OUT/f"{theme}-keyboard-on-unfocused.png").write_bytes(on)
    assert accent_pixels(on,accent)>140, "Space did not select Tick"
    focus_by_tab(page,accent,144,key="Shift+Tab")
    page.keyboard.press("Space")
    page.wait_for_timeout(1800)
    page.screenshot(path=str(OUT/f"{theme}-keyboard-restored.png"))
    off=focus_by_tab(page,accent,224)
    (OUT/f"{theme}-keyboard-restored-unfocused.png").write_bytes(off)
    assert accent_pixels(off,accent)<15, "Space did not restore Tick"
    focus_by_tab(page,accent,288)
    page.keyboard.press("Space")
    page.wait_for_timeout(1800)
    page.screenshot(path=str(OUT/f"{theme}-keyboard-radio.png"))
    # Return focus to Tick without any pointer interaction. Both radio glyphs
    # are now unfocused, so the original exact accent/exclusivity gate applies.
    radio=focus_by_tab(page,accent,144,key="Shift+Tab")
    (OUT/f"{theme}-keyboard-radio-unfocused.png").write_bytes(radio)
    verify_radio(radio,accent,1)
    assert accent_pixels(radio,accent)<15, "Keyboard Radio changed Tick"


def verify_track(raw,accent,fraction,width=320):
    img=Image.open(BytesIO(raw)).convert("RGB")
    # Thumb position follows constrained travel (width-40); allow shadow guard.
    left=32+round((width-40)*fraction)
    right=left+40
    scan=[x for x in range(36,32+width-4) if not left-5<=x<=right+5]
    counts=[sum(all(abs(a-b)<=3 for a,b in zip(img.getpixel((x,y)),accent))
                for x in scan) for y in (387,388,389)]
    expected=sum(x<32+round(width*fraction) for x in scan)
    assert all(abs(n-expected)<=5 for n in counts), ("Track extent",fraction,counts,expected)
    # A distinct white opaque thumb must be present at its expected center.
    white=sum(min(px)>=247 for px in img.crop((left+8,380,right-8,396)).getdata())
    assert white>250, ("Thumb geometry/fill",fraction,white)
    return counts

def verify_slider(page,accent,theme):
    page.reload(wait_until="load")
    page.locator("canvas").first.wait_for(timeout=60000)
    page.wait_for_timeout(3500)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-half.png")),accent,.5)
    for x,fraction in ((112,.25),(272,.75)):
        page.mouse.click(x,388)
        page.mouse.move(760,460)
        page.wait_for_timeout(500)
        verify_track(page.screenshot(path=str(OUT/f"{theme}-track-{int(fraction*100)}.png")),accent,fraction)
    focus_by_tab(page,accent,388)
    page.keyboard.press("ArrowRight")
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-key-up.png")),accent,.8)
    page.keyboard.press("ArrowLeft")
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-key-restored.png")),accent,.75)
    verify_radio(page.screenshot(),accent,0)
    # Grabbing the edge of the thumb must not jump to the absolute track
    # coordinate. Move by exactly 5% of its 280 px travel, then reverse.
    page.mouse.move(276,388)
    page.mouse.down()
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-grab-edge.png")),accent,.75)
    page.mouse.move(290,388,steps=4)
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-grab-moved.png")),accent,.80)
    page.mouse.move(276,388,steps=4)
    page.mouse.up()
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-grab-restored.png")),accent,.75)
    # Continuous gesture from the thumb center, using its actual travel.
    page.mouse.move(262,388)
    page.mouse.down()
    page.mouse.move(192,388,steps=12)
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-drag-middle.png")),accent,.5)
    page.mouse.move(122,388,steps=12)
    page.mouse.up()
    page.mouse.move(760,460)
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-drag-end.png")),accent,.25)
    page.mouse.move(122,388)
    page.mouse.down()
    page.mouse.move(370,388,steps=16)
    page.mouse.up()
    page.mouse.move(760,460)
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-drag-max.png")),accent,1)
    page.mouse.move(332,388)
    page.mouse.down()
    page.mouse.move(12,388,steps=20)
    page.mouse.up()
    page.mouse.move(760,460)
    page.wait_for_timeout(300)
    verify_track(page.screenshot(path=str(OUT/f"{theme}-track-drag-min.png")),accent,0)
    verify_radio(page.screenshot(),accent,0)
    assert accent_pixels(page.screenshot(),accent)<15

def verify_switch(raw,accent,enabled,width=320):
    img=Image.open(BytesIO(raw)).convert("RGB")
    left=32+width-16-64
    y=506
    fill=accent_pixels(raw,accent,(left+7,y-5,left+16,y+5))
    assert (fill>50 if enabled else fill<5), ("Switch track",enabled,fill)
    # Thumb occupies x=2..42 when off and x=22..62 when on.
    def white(x):
        return sum(min(px)>=247 for px in img.crop((left+x,y-5,left+x+8,y+5)).getdata())
    near,far=white(12),white(44)
    assert (far>50 and near<5 if enabled else near>50 and far<5), ("Switch thumb",enabled,near,far)

def verify_switch_middle(raw,width=320):
    img=Image.open(BytesIO(raw)).convert("RGB")
    left=32+width-16-64
    # Compose's pressed indication tints the entire row, including the
    # opaque thumb (observed RGB 229/229/229 instead of resting white).
    # Identify its neutral bright plateau, not the unfocused white value.
    # The center belongs to the thumb at every progress, so the probes at
    # both ends, not this sample alone, must distinguish midpoint geometry.
    center=img.getpixel((left+32,506))
    assert min(center)>=200 and max(center)-min(center)<=3, ("Thumb tone",center)
    def thumb_pixels(x):
        return sum(all(abs(a-b)<=3 for a,b in zip(px,center))
                   for px in img.crop((left+x,502,left+x+4,510)).getdata())
    for x in (5,55):
        outside=img.getpixel((left+x+1,506))
        assert sum(center)-sum(outside)>=90, ("Thumb/track contrast",center,outside)
    # Half-travel thumb is x=12..52; both extremes must be uncovered.
    counts=[thumb_pixels(x) for x in (20,40,5,55)]
    assert counts[0]>25 and counts[1]>25 and counts[2]<5 and counts[3]<5, ("Switch intermediate geometry",center,counts)


def verify_switch_drag(page,accent,theme):
    page.reload(wait_until="load")
    page.locator("canvas").first.wait_for(timeout=60000)
    page.wait_for_timeout(3500)
    verify_switch(page.screenshot(),accent,False)
    # A short drag below the midpoint must not become a tap.
    page.mouse.move(300,506)
    page.mouse.down()
    page.mouse.move(306,506,steps=3)
    page.mouse.up()
    page.mouse.move(760,570)
    page.wait_for_timeout(1800)
    verify_switch(page.screenshot(path=str(OUT/f"{theme}-switch-drag-short.png")),accent,False)
    # A real intermediate state while held, followed by commit at release.
    page.mouse.move(300,506)
    page.mouse.down()
    page.mouse.move(310,506,steps=5)
    page.wait_for_timeout(300)
    verify_switch_middle(page.screenshot(path=str(OUT/f"{theme}-switch-drag-middle.png")))
    page.mouse.move(320,506,steps=5)
    page.mouse.up()
    page.mouse.move(760,570)
    page.wait_for_timeout(1800)
    verify_switch(page.screenshot(path=str(OUT/f"{theme}-switch-drag-on.png")),accent,True)
    # Reverse direction, no duplicate parent activation.
    page.mouse.move(320,506)
    page.mouse.down()
    page.mouse.move(310,506,steps=5)
    page.wait_for_timeout(300)
    verify_switch_middle(page.screenshot(path=str(OUT/f"{theme}-switch-drag-reverse.png")))
    page.mouse.move(300,506,steps=5)
    page.mouse.up()
    page.mouse.move(760,570)
    page.wait_for_timeout(1800)
    verify_switch(page.screenshot(path=str(OUT/f"{theme}-switch-drag-off.png")),accent,False)
    # Vertical movement should neither commit nor trigger the parent toggle.
    page.mouse.move(300,506)
    page.mouse.down()
    page.mouse.move(300,520,steps=4)
    page.mouse.up()
    page.mouse.move(760,570)
    page.wait_for_timeout(1800)
    raw=page.screenshot(path=str(OUT/f"{theme}-switch-drag-vertical.png"))
    verify_switch(raw,accent,False)
    verify_track(raw,accent,.5)
    verify_radio(raw,accent,0)
    assert accent_pixels(raw,accent)<15
    # A normal label tap still uses the parent semantics and action.
    page.mouse.click(100,506)
    page.mouse.move(760,570)
    page.wait_for_timeout(1800)
    verify_switch(page.screenshot(path=str(OUT/f"{theme}-switch-label-on.png")),accent,True)
    page.mouse.click(100,506)
    page.mouse.move(760,570)
    page.wait_for_timeout(1800)
    verify_switch(page.screenshot(),accent,False)

def verify_switch_interaction(page,accent,theme):
    page.reload(wait_until="load")
    page.locator("canvas").first.wait_for(timeout=60000)
    page.wait_for_timeout(3500)
    verify_switch(page.screenshot(path=str(OUT/f"{theme}-switch-off.png")),accent,False)
    for enabled in (True,False):
        page.mouse.click(310,506)
        page.mouse.move(760,570)
        page.wait_for_timeout(1800)
        verify_switch(page.screenshot(path=str(OUT/f"{theme}-switch-pointer-{int(enabled)}.png")),accent,enabled)
    # Keyboard activation independently; transfer focus before strict color check.
    for enabled in (True,False):
        focus_by_tab(page,accent,506)
        page.keyboard.press("Space")
        page.wait_for_timeout(1800)
        page.screenshot(path=str(OUT/f"{theme}-switch-key-focus-{int(enabled)}.png"))
        raw=focus_by_tab(page,accent,388,key="Shift+Tab")
        (OUT/f"{theme}-switch-key-{int(enabled)}.png").write_bytes(raw)
        verify_switch(raw,accent,enabled)
        verify_radio(raw,accent,0)
        assert accent_pixels(raw,accent)<15
        verify_track(raw,accent,.5)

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
                page=browser.new_page(viewport={"width":800,"height":590},device_scale_factor=1,color_scheme=theme)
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
                verify_radio(before,accent,0)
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
                verify_radio(restored,accent,0)
                for choice,y in ((1,288),(0,224)):
                    page.mouse.click(66,y)
                    page.mouse.move(760,390)
                    page.wait_for_timeout(2000)
                    raw=page.screenshot(path=str(OUT/f"{theme}-radio-{choice}.png"))
                    counts=verify_radio(raw,accent,choice)
                    assert accent_pixels(raw,accent)<15, "Radio changed tick"
                    print(theme,"radio",choice,"accent pixels:",counts,flush=True)
                verify_keyboard(page,accent,theme)
                verify_slider(page,accent,theme)
                verify_switch_interaction(page,accent,theme)
                verify_switch_drag(page,accent,theme)
                assert not errors, errors
                print(theme, "accent pixels:",accent_pixels(before,accent),accent_pixels(after,accent),accent_pixels(restored,accent))
                page.close()
            browser.close()
    finally:
        server.shutdown()

if __name__=="__main__":
    main()
