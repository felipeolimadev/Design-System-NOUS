"""Observe the renderer actually requested by the compiled optical specimen.

No synthetic getContext calls, forced context switches or GPU performance claims.
The wrappers observe successful calls in the page realm only; workers can be
invisible. Browser-wide CDP GPU diagnostics do not identify a specific surface.
"""
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from threading import Thread
import json
from playwright.sync_api import sync_playwright
from capture_optics import DIST, verify, verify_capture

OUT = Path(__file__).resolve().parent / "build/graphics-backend-evidence"
OBSERVE = r"""
(() => {
    const observations = [];
    const byContext = new WeakMap();
    function observe(proto, owner) {
        if (!proto || typeof proto.getContext !== "function") return;
        const original = proto.getContext;
        const descriptor = Object.getOwnPropertyDescriptor(proto, "getContext");
        if (!descriptor || !descriptor.configurable) return;
        Object.defineProperty(proto, "getContext", {
            ...descriptor,
            value: function (...args) {
                const context = Reflect.apply(original, this, args);
                // Preserve original return, arguments and exceptions.
                if (context && !byContext.has(context)) {
                    const row = {owner, requested: String(args[0]), context, canvas: this};
                    byContext.set(context, row);
                    observations.push(row);
                }
                return context;
            }
        });
    }
    observe(HTMLCanvasElement.prototype, "HTMLCanvasElement");
    if (typeof OffscreenCanvas !== "undefined") observe(OffscreenCanvas.prototype, "OffscreenCanvas");
    Object.defineProperty(window, "__nousGraphicsObservations", {value: () => observations.map(row => {
        const result = {
            owner: row.owner, requested: row.requested,
            width: row.canvas.width, height: row.canvas.height,
            attached: row.canvas.isConnected === true
        };
        if (row.requested === "webgl" || row.requested === "webgl2" || row.requested === "experimental-webgl") {
            try {
                const gl = row.context;
                result.lost = gl.isContextLost();
                result.renderer = gl.getParameter(gl.RENDERER);
                result.vendor = gl.getParameter(gl.VENDOR);
                result.version = gl.getParameter(gl.VERSION);
                // Query only after the specimen has been drawn; do not create a context.
                const debug = gl.getExtension("WEBGL_debug_renderer_info");
                if (debug) {
                    result.unmaskedRenderer = gl.getParameter(debug.UNMASKED_RENDERER_WEBGL);
                    result.unmaskedVendor = gl.getParameter(debug.UNMASKED_VENDOR_WEBGL);
                }
            } catch (error) { result.diagnosticError = String(error); }
        }
        return result;
    })});
})();
"""

def inspect(pw, url, name, args):
    result={"launchArgs":args,"visualPassed":False,"pageErrors":[],"contexts":[]}
    browser=None
    page=None
    try:
        browser=pw.chromium.launch(headless=True,args=args)
        result["browserVersion"]=browser.version
        try:
            cdp=browser.new_browser_cdp_session()
            gpu=cdp.send("SystemInfo.getInfo").get("gpu",{})
            # Browser-wide driver/backend metadata; not proof of the canvas path.
            result["browserGpu"]={key:gpu.get(key) for key in ("devices","featureStatus","auxAttributes","driverBugWorkarounds")}
            cdp.detach()
        except Exception as error:
            result["browserGpuDiagnosticError"]=str(error)
        page=browser.new_page(viewport={"width":900,"height":640},device_scale_factor=1,color_scheme="light")
        page.add_init_script(OBSERVE)
        page.on("pageerror",lambda error:result["pageErrors"].append(str(error)))
        wasm=[]
        page.on("response",lambda r:wasm.append(r.url) if ".wasm" in r.url and r.ok else None)
        page.goto(url,wait_until="load")
        page.locator("canvas").first.wait_for(timeout=60000)
        page.wait_for_timeout(3500)
        raw=page.screenshot(path=str(OUT/f"{name}-procedural.png"))
        assert wasm,"No successful WASM response"
        result["procedural"]=verify(raw)
        page.mouse.click(712,324)
        page.mouse.move(880,430)
        page.wait_for_timeout(1600)
        page.mouse.click(424,324)
        page.mouse.move(880,430)
        page.wait_for_timeout(1600)
        raw=page.screenshot(path=str(OUT/f"{name}-captured.png"))
        result["captured"]=verify_capture(raw)
        assert not result["pageErrors"],result["pageErrors"]
        result["visualPassed"]=True
    except Exception as error:
        result["failure"]=repr(error)
        if page:
            try: page.screenshot(path=str(OUT/f"{name}-failure.png"))
            except Exception: pass
    finally:
        if page:
            try: result["contexts"]=page.evaluate("window.__nousGraphicsObservations ? window.__nousGraphicsObservations() : []")
            except Exception as error: result["contextDiagnosticError"]=str(error)
        if browser: browser.close()
    return result

def main():
    assert (DIST/"index.html").is_file()
    OUT.mkdir(parents=True,exist_ok=True)
    server=ThreadingHTTPServer(("127.0.0.1",0),partial(SimpleHTTPRequestHandler,directory=str(DIST)))
    Thread(target=server.serve_forever,daemon=True).start()
    result={"scope":"Page-realm canvas observations; browser-wide GPU metadata separately. Worker contexts may be unobserved. No GPU timing."}
    try:
        with sync_playwright() as pw:
            url=f"http://127.0.0.1:{server.server_port}/"
            for name,args in (("default",[]),("disable-gpu",["--disable-gpu"])):
                result[name]=inspect(pw,url,name,args)
                (OUT/"backend.json").write_text(json.dumps(result,indent=2)+"\n")
                print(name, "visualPassed",result[name]["visualPassed"],"contexts",result[name]["contexts"])
        # The existing validated renderer must still pass. The diagnostic control
        # may legitimately fail to initialize: preserve evidence, don't pretend
        # that --disable-gpu guarantees a specific rendering backend.
        assert result["default"]["visualPassed"],result["default"]
    finally:
        server.shutdown()

if __name__=="__main__":
    main()
