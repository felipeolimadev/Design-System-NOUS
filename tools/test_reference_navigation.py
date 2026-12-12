"""Real Chromium QA of functional Reference navigation, independently of Wasm."""
import argparse
import functools
import http.server
import json
import threading
from pathlib import Path
from playwright.sync_api import sync_playwright, expect

def run(root, out, executable=None):
    out.mkdir(parents=True, exist_ok=True)
    server = http.server.ThreadingHTTPServer(("127.0.0.1", 0),
        functools.partial(http.server.SimpleHTTPRequestHandler, directory=str(root)))
    threading.Thread(target=server.serve_forever, daemon=True).start()
    base = f"http://127.0.0.1:{server.server_port}"
    report = {"mode": "navigation", "viewports": [], "runtime": (root/"runtime/index.html").is_file()}
    try:
        with sync_playwright() as p:
            browser = p.chromium.launch(**({"executable_path": executable} if executable else {}), args=["--use-angle=swiftshader","--enable-unsafe-swiftshader"])
            try:
                for width, height in ((320,560),(390,720),(768,600),(1024,650),(1440,900)):
                    page = browser.new_page(locale="pt-BR", viewport={"width":width,"height":height},device_scale_factor=1)
                    errors = []
                    page.on("pageerror", lambda error: errors.append(str(error)))
                    try:
                        def no_overflow():
                            assert page.evaluate("document.documentElement.scrollWidth <= document.documentElement.clientWidth + 1"), page.url
                        page.goto(base+"/index.html",wait_until="domcontentloaded")
                        expect(page.locator("h1")).to_have_text("NOUS Design System")
                        expect(page.locator(".nav-rail .rail-link")).to_have_count(4)
                        no_overflow()
                        if width in (390,1440):
                            page.screenshot(path=str(out/f"{width}-home-light.png"))
                        page.locator(".header-search").click()
                        search = page.locator("#search")
                        expect(search).to_be_visible()
                        expect(page.locator("[data-destination]")).to_have_count(37)
                        search.fill("CHÁVE")
                        visible = page.locator("[data-destination]:visible")
                        expect(visible).to_have_count(1)
                        expect(visible).to_have_attribute("data-destination","G32")
                        search.fill("SpatialTactileSwitch")
                        expect(visible).to_have_count(1)
                        expect(visible).to_have_attribute("href", __import__("re").compile(r"destinations/G32\.html\?variant=SpatialTactileSwitch$"))
                        if width in (390,1440):
                            page.screenshot(path=str(out/f"{width}-search-light.png"))
                        visible.click()
                        expect(page.locator("h1")).to_have_text("Interruptores")
                        no_overflow()
                        if report["runtime"]:
                            expect(page.locator("#destination-variant")).to_have_value("SpatialTactileSwitch")
                        page.locator("#details summary").click()
                        expect(page.locator('#details a[href="../components/NousSwitch.html#maturity"]')).to_be_visible()
                        page.locator('#details a[href="../components/NousSwitch.html#maturity"]').click()
                        expect(page.locator("#maturity")).to_be_visible()
                        no_overflow()
                        page.go_back(wait_until="domcontentloaded")
                        page.go_back(wait_until="domcontentloaded")
                        expect(search).to_have_value("SpatialTactileSwitch")
                        expect(visible).to_have_count(1)
                        expect(visible).to_be_focused()
                        page.locator("#menu").click()
                        panel=page.locator("#navigation")
                        expect(panel).to_be_visible()
                        expect(page.locator("#drawer-close")).to_be_focused()
                        if width<1000:
                            expect(panel).to_have_attribute("aria-modal","true")
                            assert page.locator("main").evaluate("(el)=>el.inert")
                            page.keyboard.press("Shift+Tab")
                            assert panel.evaluate("(el)=>el.contains(document.activeElement)")
                        else:
                            assert not page.locator("main").evaluate("(el)=>el.inert")
                        panel.get_by_text("Entradas de texto",exact=True).click()
                        last=panel.get_by_role("link",name="Campos de texto",exact=True)
                        last.scroll_into_view_if_needed()
                        assert last.evaluate("(el)=>{const r=el.getBoundingClientRect(),p=el.closest('nav').getBoundingClientRect();return r.top>=p.top-1&&r.bottom<=p.bottom+1}")
                        no_overflow()
                        if width in (390,1440):
                            page.screenshot(path=str(out/f"{width}-drawer-light.png"))
                        page.keyboard.press("Escape")
                        expect(page.locator("#menu")).to_be_focused()
                        expect(panel).not_to_be_visible()
                        page.locator("#theme").click()
                        expect(page.locator("html")).to_have_attribute("data-theme","dark")
                        search.fill("zzzz-inexistente")
                        expect(page.locator("#empty-results")).to_be_visible()
                        page.locator("#reset-search").click()
                        expect(visible).to_have_count(37)
                        no_overflow()
                        if width in (390,1440):
                            page.screenshot(path=str(out/f"{width}-catalogue-dark.png"))
                        assert not errors, errors
                        report["viewports"].append({"width":width,"height":height,"status":"passed"})
                    finally:
                        page.close()
            finally:
                browser.close()
    finally:
        server.shutdown()
        (out/"navigation-report.json").write_text(json.dumps(report,indent=2)+"\n")
    print("PASS: Chromium navigation, aliases, history, focus, final drawer item and horizontal overflow at five viewport sizes")

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("root",type=Path)
    parser.add_argument("out",type=Path)
    parser.add_argument("--executable")
    args=parser.parse_args()
    run(args.root.resolve(),args.out.resolve(),args.executable)
