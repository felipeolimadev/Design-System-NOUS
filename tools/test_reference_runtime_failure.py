"""Actual browser failure/retry of the production runtime shell.
Use the compiled distribution, or an earlier distribution only for local shell QA.
Do not treat this as proof of newly changed Compose components.
"""
import argparse
import functools
import http.server
import json
import threading
from pathlib import Path
from playwright.sync_api import sync_playwright, expect

def run(root, out):
    out.mkdir(parents=True,exist_ok=True)
    server=http.server.ThreadingHTTPServer(("127.0.0.1",0),
        functools.partial(http.server.SimpleHTTPRequestHandler,directory=str(root)))
    threading.Thread(target=server.serve_forever,daemon=True).start()
    url=f"http://127.0.0.1:{server.server_port}/runtime/index.html?component=NousSwitch"
    report={}
    try:
        with sync_playwright() as p:
            browser=p.chromium.launch(args=["--use-angle=swiftshader","--enable-unsafe-swiftshader"])
            try:
                for theme in ("light","dark"):
                    page=browser.new_page(viewport={"width":390,"height":600},device_scale_factor=1)
                    try:
                        page.route("**/nous-playground.js",lambda route:route.abort("failed"))
                        page.goto(url+"&theme="+theme,wait_until="domcontentloaded")
                        retry=page.get_by_role("button",name="Tentar novamente")
                        expect(page.locator("#fallback")).to_have_attribute("data-state","failed")
                        expect(page.get_by_role("status")).to_contain_text("documentação continua disponível")
                        expect(retry).to_be_visible()
                        page.keyboard.press("Tab")
                        expect(retry).to_be_focused()
                        page.screenshot(path=str(out/f"{theme}-runtime-error.png"))
                        page.unroute("**/nous-playground.js")
                        retry.press("Enter")
                        expect(page.locator("#fallback")).to_have_count(0,timeout=90000)
                        expect(page.locator("canvas").first).to_be_visible(timeout=30000)
                        page.screenshot(path=str(out/f"{theme}-runtime-recovered.png"))
                        report[theme]={"failed_script":True,"keyboard_retry":True,"real_canvas_recovered":True}
                    finally:
                        page.close()
                page=browser.new_page(viewport={"width":320,"height":400})
                try:
                    # Script downloads but never initializes: exercise the watchdog,
                    # not the network error handler. Virtual time only for timeout.
                    page.clock.install()
                    page.route("**/nous-playground.js",lambda route:route.fulfill(status=200,content_type="application/javascript",body="/* intentional noninitializing fixture */"))
                    page.goto(url,wait_until="domcontentloaded")
                    expect(page.locator("#fallback")).to_have_attribute("data-state","loading")
                    page.clock.fast_forward(31000)
                    expect(page.locator("#fallback")).to_have_attribute("data-state","failed")
                    expect(page.get_by_role("button",name="Tentar novamente")).to_be_visible()
                    assert page.evaluate("document.documentElement.scrollWidth <= document.documentElement.clientWidth")
                    report["watchdog"]={"noninitializing_script":True,"width":320}
                finally:
                    page.close()
            finally:
                browser.close()
    finally:
        server.shutdown()
        (out/"report.json").write_text(json.dumps(report,indent=2)+"\n")
    print("PASS: runtime shell network error, keyboard retry, real Wasm recovery, timeout")

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("root",type=Path)
    parser.add_argument("out",type=Path)
    args=parser.parse_args()
    run(args.root.resolve(),args.out.resolve())
