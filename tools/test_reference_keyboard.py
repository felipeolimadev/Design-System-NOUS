"""Actual Chromium keyboard and read-only live-region QA of the G32 lab.
The Compose/Wasm AX bridge currently exposes toggles as buttons; this test
does not claim complete screen-reader parity or simulate interactive controls.
"""
import argparse
import functools
import http.server
import json
import threading
from pathlib import Path
from playwright.sync_api import sync_playwright, expect

def run(root,out):
    out.mkdir(parents=True,exist_ok=True)
    server=http.server.ThreadingHTTPServer(("127.0.0.1",0),functools.partial(http.server.SimpleHTTPRequestHandler,directory=str(root)))
    threading.Thread(target=server.serve_forever,daemon=True).start()
    report={}
    try:
        with sync_playwright() as p:
            browser=p.chromium.launch(args=["--use-angle=swiftshader","--enable-unsafe-swiftshader"])
            try:
                page=browser.new_page(viewport={"width":390,"height":720},reduced_motion="reduce")
                errors=[]
                page.on("pageerror",lambda e:errors.append(str(e)))
                page.goto(f"http://127.0.0.1:{server.server_port}/runtime/index.html?lab=g32&component=NousSwitch",wait_until="domcontentloaded")
                expect(page.locator("#fallback")).to_have_count(0,timeout=90000)
                expect(page.locator("html")).to_have_attribute("data-nous-g32-motion-effective","true")
                region=page.locator("#g32-status")
                expect(region).to_have_text("Notificações: desligado, habilitado. Direção LTR. Movimento reduzido.")
                expect(region).to_have_attribute("aria-live","polite")
                expect(region).to_have_attribute("aria-atomic","true")
                cdp=page.context.new_cdp_session(page)
                cdp.send("Accessibility.enable")
                def tree():
                    return cdp.send("Accessibility.getFullAXTree")["nodes"]
                def save(name):
                    (out/f"{name}-ax.json").write_text(json.dumps(tree(),ensure_ascii=False,indent=2))
                    page.screenshot(path=str(out/f"{name}.png"))
                save("initial-reduced")
                # First Tab enters the Compose viewport; second Tab focuses
                # the first actual control, as verified in the R38 audit.
                page.keyboard.press("Tab")
                page.keyboard.press("Tab")
                page.keyboard.press("Space")
                expect(page.locator("html")).to_have_attribute("data-nous-g32-state","true,true,false,false")
                expect(region).to_have_text("Notificações: ligado, habilitado. Direção LTR. Movimento reduzido.")
                save("keyboard-on")
                page.emulate_media(reduced_motion="no-preference")
                expect(page.locator("html")).to_have_attribute("data-nous-g32-motion-effective","false")
                expect(region).to_have_text("Notificações: ligado, habilitado. Direção LTR. Movimento normal.")
                expect(page.locator("html")).to_have_attribute("data-nous-g32-state","true,true,false,false")
                save("preference-change")
                assert any(n.get("role",{}).get("value")=="status" and not n.get("ignored") for n in tree()),"No accessible status in AX tree"
                assert not errors,errors
                report={"keyboard_space":True,"state_live_region":True,"system_preference_change":True,
                    "state_preserved":True,"scope":"NousSwitch lab; no screen reader playback"}
            finally: browser.close()
    finally:
        server.shutdown()
        (out/"report.json").write_text(json.dumps(report,indent=2)+"\n")
    print("PASS: keyboard activation, read-only status, live reduced-motion preference")
if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("root",type=Path)
    parser.add_argument("out",type=Path)
    args=parser.parse_args()
    run(args.root.resolve(),args.out.resolve())
