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
        # Capture each settled destination label as the exact visual oracle.
        labels = [img(initial).crop((24,184,min(300,img(initial).width),212))]
        for i in (1,2):
            click(i)
            labels.append(img(page.screenshot()).crop((24,184,min(300,img(initial).width),212)))
        click(0)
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
        # Tab moved focus to Saved. Directional keys navigate from actual
        # focus (not selected index), automatically select and transfer focus.
        def label_is(raw,i):
            assert ImageChops.difference(img(raw).crop((24,184,min(300,img(raw).width),212)),labels[i]).getbbox() is None, ("Wrong destination",i)
        def focus_is(raw,i):
            left=int(28+i*cell)
            assert accent_pixels(raw,accent,(left,118,left+3,138))>15, ("Focus not transferred",i)
        for key,i in (("ArrowRight",0),("ArrowLeft",2),("ArrowLeft",1),("Home",0),("End",2)):
            page.keyboard.press(key)
            page.wait_for_timeout(900)
            raw=shot(f"direction-{key}-{i}")
            label_is(raw,i)
            focus_is(raw,i)
        # Rapid retargeting; verify final destination and focus, not FPS or
        # frame-by-frame continuity (browser screenshot latency is variable).
        for key in ("Home","End","ArrowLeft"):
            page.keyboard.press(key)
            page.wait_for_timeout(35)
        page.wait_for_timeout(900)
        raw=shot("retarget-settled")
        label_is(raw,1)
        focus_is(raw,1)
        # Reduced motion must snap to the requested destination and stay
        # stable. Switch preference on the mounted specimen without reload.
        page.emulate_media(reduced_motion="reduce")
        page.wait_for_timeout(300)
        page.keyboard.press("End")
        page.wait_for_timeout(100)
        reduced=shot("reduced-end")
        label_is(reduced,2)
        focus_is(reduced,2)
        page.wait_for_timeout(600)
        stable=shot("reduced-stable")
        roi=(24,96,int(24+w),160)
        assert ImageChops.difference(img(reduced).crop(roi),img(stable).crop(roi)).getbbox() is None, "Reduced capsule did not settle immediately"
        page.emulate_media(reduced_motion="no-preference")
        page.wait_for_timeout(250)
        page.keyboard.press("Home")
        page.wait_for_timeout(900)
        label_is(shot("motion-restored"),0)
        # Focus indication must stay inside the rounded capsule, not tint
        # the rectangular corners of the first cell.
        focused_home=shot("rounded-focus")
        focus_is(focused_home,0)
        corner=(29,101,34,106)
        assert ImageChops.difference(img(initial).crop(corner),img(focused_home).crop(corner)).getbbox() is None, "Rectangular focus leaked"
        # Explicit web press wash, no default indication. Recognize the
        # original fill and the exact 12% black overlay (same tolerance).
        capsule_colors=[tuple(round(v*factor) for v in selected_color)
                        for factor in (1.0,.88)]
        def capsule_center(raw):
            raster=img(raw)
            points=[x for y in range(105,111) for x in range(28,int(20+w))
                if any(all(abs(a-b)<=3 for a,b in zip(raster.getpixel((x,y)),color))
                       for color in capsule_colors)]
            assert len(points)>150, ("Missing moving capsule",theme,len(points))
            return sum(points)/len(points)
        x=center(0)-18
        page.mouse.move(x,128)
        page.mouse.down()
        page.wait_for_timeout(250)
        raw=shot("drag-grab")
        assert abs(capsule_center(raw)-center(0))<7, "Jump at contact"
        page.mouse.move(x+cell*.65,128,steps=10)
        page.wait_for_timeout(300)
        raw=shot("drag-middle")
        label_is(raw,0)
        assert abs(capsule_center(raw)-(center(0)+cell*.65))<8, "Capsule did not follow pointer"
        # The actual keyboard focus stays on the original tab until release,
        # but the drag feedback is drawn only on the moving capsule.
        assert accent_pixels(raw,accent,(28,118,33,138))<5, "Stationary focus ring remained during drag"
        moving_left=int(28+cell*.65)
        assert accent_pixels(raw,accent,(moving_left-2,118,moving_left+5,138))>12, "Moving capsule outline missing"
        page.mouse.up()
        page.mouse.move(2,2)
        page.wait_for_timeout(900)
        raw=shot("drag-committed")
        label_is(raw,1)
        assert abs(capsule_center(raw)-center(1))<7
        focus_is(raw,1)
        # Reverse the gesture and release back on the first destination.
        x=center(1)
        page.mouse.move(x,128)
        page.mouse.down()
        page.mouse.move(x-cell*.8,128,steps=10)
        page.mouse.up()
        page.mouse.move(2,2)
        page.wait_for_timeout(900)
        raw=shot("drag-reversed")
        label_is(raw,0)
        assert abs(capsule_center(raw)-center(0))<7
        focus_is(raw,0)
        # A vertical-only gesture that ends outside the bar is not navigation.
        page.mouse.move(center(0),128)
        page.mouse.down()
        page.mouse.move(center(0),205,steps=10)
        page.mouse.up()
        page.mouse.move(2,2)
        page.wait_for_timeout(600)
        raw=shot("drag-vertical")
        label_is(raw,0)
        assert abs(capsule_center(raw)-center(0))<7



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
