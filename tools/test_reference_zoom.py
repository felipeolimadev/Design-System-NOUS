"""Exercise Chromium's native per-tab zoom, not CSS zoom or pinch scaling."""
import argparse
import functools
import http.server
import json
import tempfile
import threading
from pathlib import Path
from playwright.sync_api import sync_playwright, expect

def run(root, out):
    out.mkdir(parents=True, exist_ok=True)
    server = http.server.ThreadingHTTPServer(("127.0.0.1",0),
        functools.partial(http.server.SimpleHTTPRequestHandler,directory=str(root)))
    threading.Thread(target=server.serve_forever,daemon=True).start()
    base=f"http://127.0.0.1:{server.server_port}"
    report={}
    try:
        with tempfile.TemporaryDirectory(prefix="nous-zoom-") as temp, sync_playwright() as p:
            temp=Path(temp)
            ext=temp/"extension"
            ext.mkdir()
            (ext/"manifest.json").write_text(json.dumps({"manifest_version":3,"name":"NOUS QA native zoom","version":"1.0",
                "permissions":["tabs"],"host_permissions":["http://127.0.0.1/*"],
                "background":{"service_worker":"worker.js"}}))
            (ext/"worker.js").write_text("chrome.runtime.onInstalled.addListener(()=>{});")
            context=p.chromium.launch_persistent_context(str(temp/"profile"),channel="chromium",headless=True,
                viewport={"width":1440,"height":900},device_scale_factor=1,locale="pt-BR",
                args=[f"--disable-extensions-except={ext}",f"--load-extension={ext}",
                    "--use-angle=swiftshader","--enable-unsafe-swiftshader"])
            try:
                worker=context.service_workers[0] if context.service_workers else context.wait_for_event("serviceworker")
                page=context.pages[0]
                errors=[]
                page.on("pageerror",lambda e:errors.append(str(e)))
                page.goto(base+"/index.html",wait_until="domcontentloaded")
                initial=page.evaluate("({width:innerWidth,dpr:devicePixelRatio})")
                zoom=worker.evaluate("""async () => {
                    const tabs=await chrome.tabs.query({});
                    const tab=tabs.find(t=>t.url?.startsWith('http://127.0.0.1:'));
                    if(!tab) throw Error('No test tab');
                    await chrome.tabs.setZoom(tab.id,2);
                    return await chrome.tabs.getZoom(tab.id);
                }""")
                assert zoom==2,zoom
                page.wait_for_function("devicePixelRatio >= 1.99")
                measured=page.evaluate("({width:innerWidth,dpr:devicePixelRatio})")
                assert abs(measured["width"]*2-initial["width"])<=4,(initial,measured)
                report.update({"native_zoom":zoom,"initial":initial,"measured":measured})
                def no_overflow():
                    assert page.evaluate("document.documentElement.scrollWidth <= document.documentElement.clientWidth+1"),page.url
                for theme in ("light","dark"):
                    page.goto(base+"/index.html",wait_until="domcontentloaded")
                    if page.locator("html").get_attribute("data-theme")!=theme:
                        page.locator("#theme").click()
                    expect(page.locator("html")).to_have_attribute("data-theme",theme)
                    no_overflow()
                    page.screenshot(path=str(out/f"{theme}-home-200.png"))
                    page.locator(".header-search").click()
                    search=page.locator("#search")
                    search.fill("chave")
                    item=page.locator("[data-destination]:visible")
                    expect(item).to_have_count(1)
                    expect(item).to_have_attribute("data-destination","G32")
                    no_overflow()
                    page.screenshot(path=str(out/f"{theme}-search-200.png"))
                    item.click()
                    expect(page.locator("h1")).to_have_text("Interruptores")
                    no_overflow()
                    if (root/"runtime/index.html").is_file():
                        frame=page.frame_locator("#destination-preview")
                        expect(frame.locator("#fallback")).to_have_count(0,timeout=90000)
                        expect(frame.locator("canvas").first).to_be_visible(timeout=30000)
                    page.screenshot(path=str(out/f"{theme}-detail-200.png"))
                    menu=page.locator("#menu")
                    menu.click()
                    panel=page.locator("#navigation")
                    expect(panel).to_have_attribute("aria-modal","true")
                    expect(page.locator("#drawer-close")).to_be_focused()
                    panel.get_by_text("Entradas de texto",exact=True).click()
                    last=panel.get_by_role("link",name="Campos de texto",exact=True)
                    last.scroll_into_view_if_needed()
                    assert last.evaluate("(el)=>{const r=el.getBoundingClientRect(),p=el.closest('nav').getBoundingClientRect();return r.top>=p.top-1&&r.bottom<=p.bottom+1}")
                    no_overflow()
                    page.screenshot(path=str(out/f"{theme}-drawer-200.png"))
                    page.keyboard.press("Escape")
                    expect(menu).to_be_focused()
                    page.go_back(wait_until="domcontentloaded")
                    expect(search).to_have_value("chave")
                    expect(item).to_be_focused()
                    no_overflow()
                    report[theme]={"search":True,"detail":True,"drawer":True,"focus_restored":True}
                assert not errors,errors
            finally:
                context.close()
    finally:
        server.shutdown()
        (out/"report.json").write_text(json.dumps(report,indent=2)+"\n")
    print("PASS: native Chromium tab zoom 200%, responsive reflow, real preview, menu and history")

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("root",type=Path)
    parser.add_argument("out",type=Path)
    args=parser.parse_args()
    run(args.root.resolve(),args.out.resolve())
