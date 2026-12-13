"""Browser QA for the real Wasm shader path, not just successful Kotlin compilation."""
import functools
import http.server
import json
import sys
import threading
from pathlib import Path
from PIL import Image, ImageChops
from playwright.sync_api import sync_playwright, expect

FINISHES = [
    "paper-smooth", "paper-finegrain", "paper-fiber", "paper-laid", "paper-pressed",
    "porcelain-matte", "porcelain-satin", "porcelain-glazed", "graphite-default", "mineral-default"
]
root = Path(sys.argv[1]).resolve()
out = Path(sys.argv[2]).resolve()
out.mkdir(parents=True, exist_ok=True)
server = http.server.ThreadingHTTPServer(("127.0.0.1", 0),
    functools.partial(http.server.SimpleHTTPRequestHandler, directory=str(root)))
threading.Thread(target=server.serve_forever, daemon=True).start()
base = f"http://127.0.0.1:{server.server_port}/runtime/index.html?component=SpatialSurface"
evidence = {}


def optical_evidence(page, html, theme):
    def assert_mode(mode):
        for material in ("frost", "optical"):
            expect(html).to_have_attribute("data-nous-material-" + material, mode, timeout=12000)

    def geometry(role):
        attr = "data-nous-material-" + role
        page.wait_for_function("(name) => document.documentElement.hasAttribute(name)", arg=attr)
        x, y, width, height = map(float, html.get_attribute(attr).split(","))
        origin = page.locator("#app").bounding_box()
        return {"x": x + origin["x"], "y": y + origin["y"], "width": width, "height": height}

    def capture(phase):
        page.evaluate("new Promise(r=>requestAnimationFrame(()=>requestAnimationFrame(r)))")
        name = out / f"{theme}-glass-{phase}.png"
        page.screenshot(path=str(name), clip=geometry("stage"))
        return name

    def toggle():
        bounds = geometry("toggle")
        x = bounds["x"] + bounds["width"] / 2
        y = bounds["y"] + bounds["height"] / 2
        assert page.evaluate("([x,y]) => !!document.elementFromPoint(x,y)?.closest('#app')", [x, y])
        page.mouse.click(x, y)

    assert_mode("Solid")
    before = capture("solid")
    toggle()
    assert_mode("Optical")
    active = capture("active")
    toggle()
    assert_mode("Solid")
    restored = capture("restored")
    with Image.open(before) as a, Image.open(active) as b, Image.open(restored) as c:
        def peak(x, y):
            return ImageChops.difference(x.convert("RGB"), y.convert("RGB"))
        changed = sum(max(pixel) > 2 for pixel in peak(a, b).getdata())
        assert changed > 1000, f"{theme}: glass eligibility changed without a visible response"
        assert peak(a, c).getbbox() is None, f"{theme}: solid fallback did not return pixel for pixel"
    return {"resolved": ["Solid", "Optical", "Solid"], "pixels_changed_above_2": changed}


try:
    with sync_playwright() as p:
        browser = p.chromium.launch(args=["--use-angle=swiftshader", "--enable-unsafe-swiftshader"])
        try:
            for theme in ("light", "dark"):
                for enabled in (True, False):
                    tag = theme + ("-sksl" if enabled else "-fallback")
                    page = browser.new_page(locale="pt-BR", viewport={"width": 880, "height": 780}, device_scale_factor=1)
                    errors, messages = [], []
                    page.on("pageerror", lambda error: errors.append(str(error)))
                    page.on("console", lambda msg: messages.append(msg.type + ": " + msg.text))
                    try:
                        page.goto(base + "&theme=" + theme + ("&procedural=off" if not enabled else ""), wait_until="networkidle")
                        expect(page.locator("#fallback")).to_have_count(0, timeout=60000)
                        canvas = page.locator("canvas").first
                        expect(canvas).to_be_visible(timeout=30000)
                        html = page.locator("html")
                        if enabled:
                            for finish in FINISHES:
                                expect(html).to_have_attribute("data-nous-shader-" + finish, "drawn", timeout=30000)
                        else:
                            assert not page.evaluate("Array.from(document.documentElement.attributes).some(a=>a.name.startsWith('data-nous-shader-'))"), "Fallback unexpectedly ran shader"
                        page.wait_for_timeout(900)
                        canvas.screenshot(path=str(out / (tag + ".png")))
                        assert not errors, errors
                        evidence[tag] = {"drawn": FINISHES if enabled else [], "page_errors": errors}
                        if enabled:
                            evidence[f"{theme}-glass"] = optical_evidence(page, html, theme)
                            assert not errors, errors
                    finally:
                        (out / (tag + "-console.txt")).write_text("\n".join(messages+errors))
                        page.screenshot(path=str(out / (tag + "-page.png")))
                        page.close()
                # Exclude the switch and explanatory caption at the bottom.
                with Image.open(out / (theme + "-sksl.png")) as a, Image.open(out / (theme + "-fallback.png")) as b:
                    assert a.size == b.size
                    w,h = a.size
                    delta = ImageChops.difference(a.convert("RGB"), b.convert("RGB")).crop((0,0,w,int(h*.78)))
                    changed = sum(max(rgb)>2 for rgb in delta.getdata())
                    assert changed > 1000, f"{theme}: no substantial shader pixel difference ({changed})"
                    evidence[theme+"-comparison"] = {"pixels_changed_above_2":changed}
                    print(f"PASS {theme}: 10 finishes reached draw path; {changed} changed pixels")
        finally:
            browser.close()
finally:
    server.shutdown()
    (out/"report.json").write_text(json.dumps(evidence, indent=2))
