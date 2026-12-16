"""Capture the real Compose shader fixture, not a generated illustration."""
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from io import BytesIO
from pathlib import Path
from threading import Thread
import json
import re
import math
import sys

from PIL import Image, ImageChops
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parent
DIST = ROOT / "build/dist/wasmJs/productionExecutable"
OUT = ROOT / "build/optics-evidence"

def panels(raw):
    image = Image.open(BytesIO(raw)).convert("RGB")
    return [image.crop((x, 112, x+256, 272)) for x in (24,304,584)]

def changes(a,b,box):
    return sum(max(px)>0 for px in ImageChops.difference(a.crop(box),b.crop(box)).getdata())

def verify(raw):
    source, lens, dispersion = panels(raw)
    core = (40,40,216,120)
    roi = (8,8,248,152)
    assert changes(source,lens,core)==0, "Lens changed core"
    assert changes(source,dispersion,core)==0, "Dispersion changed core"
    rim = changes(source,lens,roi)
    chromatic = changes(lens,dispersion,roi)
    assert rim>500, "Refraction did not render"
    assert chromatic>50, "Dispersion did not render"
    return {"rimChanges":rim,"chromaticChanges":chromatic}

def capture_panels(raw):
    image=Image.open(BytesIO(raw)).convert("RGB")
    assert image.height >= 608, "Captured reference panel missing from viewport"
    return [*panels(raw),image.crop((24,448,280,608))]

def compare_live_capture(live,captured):
    # Keep this a separate, quantitative capture-fidelity gate. Do not conflate
    # antialiasing/readback differences with the mathematical lens contract.
    core=(40,40,216,120)
    delta=ImageChops.difference(live.crop(core),captured.crop(core))
    pixels=list(delta.getdata())
    mae=sum(sum(px) for px in pixels)/(3*len(pixels))
    changed=sum(max(px)>0 for px in pixels)
    above3=sum(max(px)>3 for px in pixels)
    maximum=max(max(px) for px in pixels)
    # Conservative fixture guard: a small local raster difference is acceptable,
    # a displaced/blank/stale capture or materially different text is not.
    assert mae<1.0 and above3/len(pixels)<.08, ("Capture differs materially from live source",mae,above3)
    return {"changed":changed,"mae":mae,"above3":above3,"max":maximum}

def verify_capture(raw):
    live,lens,dispersion,captured=capture_panels(raw)
    core=(40,40,216,120)
    roi=(8,8,248,152)
    fidelity=compare_live_capture(live,captured)
    # Exact equality remains mandatory with the same input and draw path.
    assert changes(captured,lens,core)==0,"Captured refraction changed core"
    assert changes(captured,dispersion,core)==0,"Captured dispersion changed core"
    rim=changes(captured,lens,roi)
    chromatic=changes(lens,dispersion,roi)
    assert rim>500,"Captured refraction absent"
    assert chromatic>50,"Captured dispersion absent"
    return {"rimChanges":rim,"chromaticChanges":chromatic,"liveCaptureFidelity":fidelity}

def positioned_panels(raw):
    image=Image.open(BytesIO(raw)).convert("RGB")
    assert image.height >= 808
    return [image.crop((x,648,x+256,808)) for x in (24,304,584)]

def verify_positioned(raw,x):
    ref,lens,dispersion=positioned_panels(raw)
    # Keep the entire region beyond a two-pixel guard around the small lens unchanged.
    y=40
    outside=[(0,0,256,y-2),(0,y+82,256,160),
             (0,y-2,x-2,y+82),(x+130,y-2,256,y+82)]
    for output in (lens,dispersion):
        assert all(changes(ref,output,b)==0 for b in outside), "Lens leaked beyond its bounds"
        assert changes(ref,output,(x+20,y+20,x+108,y+60))==0, "Lens sampled wrong core coordinates"
    rim=changes(ref,lens,(x+4,y+4,x+124,y+76))
    chromatic=changes(lens,dispersion,(x+4,y+4,x+124,y+76))
    assert rim>100 and chromatic>10, ("Missing positioned optics",rim,chromatic)
    return {"x":x,"rimChanges":rim,"chromaticChanges":chromatic}

def duration_summary(samples):
    """Nearest-rank percentiles; integer ns from the WASM monotonic clock."""
    assert samples and all(isinstance(n,int) and n>=0 for n in samples)
    ordered=sorted(samples)
    return {"count":len(ordered),"zeroSamples":ordered.count(0),
            "totalNs":sum(ordered),"maxNs":ordered[-1],
            **{"p"+str(p)+"Ns":ordered[math.ceil(len(ordered)*p/100)-1]
               for p in (50,90,95,99)}}

def capture_layer(page,theme,picture_probe=False):
    compilation_events=[]
    adapter_events=[]
    builder_events=[]
    construction_ns=[]
    pool_events=[]
    picture_ops=[]
    def on_console(message):
        picture=re.search(r"NOUS_PICTURE_CAPTURE ops=(\d+)",message.text)
        if picture:
            picture_ops.append(int(picture[1]))
        match=re.search(r"NOUS_OPTICS_CAPTURE method=(bitmap|surface|picture) cache=(true|false) compiled=(\d+)",message.text)
        if match:
            compilation_events.append([match[1],match[2]=="true",int(match[3])])
        pool=re.search(r"NOUS_POSITION_POOL builders=(\d+) adapterCompiled=(\d+) lensCompiled=(\d+)",message.text)
        if pool:
            pool_events.append([int(pool[1]),int(pool[2]),int(pool[3])])
        adapter=re.search(r"NOUS_POSITION_ADAPTER cache=(true|false) x=(\d+) compiled=(\d+)",message.text)
        if adapter:
            adapter_events.append([adapter[1]=="true",int(adapter[2]),int(adapter[3])])
            work=re.search(r"builders=(\d+) lensCompiled=(\d+)",message.text)
            assert work, "Positioned lens missing work counters"
            builder_events.append([int(work[1]),int(work[2])])
            timing=re.search(r"constructionNs=(\d+)",message.text)
            assert timing, "Missing synchronous construction timing"
            construction_ns.append(int(timing[1]))
    page.on("console",on_console)
    def click(x,y):
        page.mouse.click(x,y)
        page.mouse.move(880,430)
        page.wait_for_timeout(1600)
    def shot(name):
        return page.screenshot(path=str(OUT/f"{theme}-layer-{name}.png"))
    page.set_viewport_size({"width":900,"height":640})
    click(712,324)
    click(424,324)
    initial=shot("captured0")
    metrics0=verify_capture(initial)
    click(144,324)
    stale=shot("stale")
    a,b=capture_panels(initial),capture_panels(stale)
    core=(40,40,216,120);roi=(8,8,248,152)
    assert changes(a[0],b[0],core)>500,"Source did not change"
    assert all(changes(x,y,roi)==0 for x,y in zip(a[1:],b[1:])),"Snapshot changed without capture"
    click(424,324)
    fresh=shot("captured1")
    metrics1=verify_capture(fresh)
    assert all(changes(x,y,core)>500 for x,y in zip(a,capture_panels(fresh))),"Recapture did not update panels"
    click(144,324)
    click(424,324)
    restored=shot("restored")
    verify_capture(restored)
    assert all(changes(x,y,roi)==0 for x,y in zip(a,capture_panels(restored))),"Capture did not restore"
    # A/B: same recorded layer and phase, only change the capture path.
    click(424,472)
    click(424,324)
    surface0=shot("surface0")
    surface_metrics0=verify_capture(surface0)
    def compare_methods(bitmap_raw,surface_raw):
        old,new=capture_panels(bitmap_raw),capture_panels(surface_raw)
        # Report method differences, separately from exact optical invariance.
        return [compare_live_capture(x,y) for x,y in zip(old,new)]
    method0=compare_methods(initial,surface0)
    click(144,324)
    surface_stale=shot("surface-stale")
    assert changes(capture_panels(surface0)[0],capture_panels(surface_stale)[0],core)>500
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(surface0)[1:],capture_panels(surface_stale)[1:]))
    click(424,324)
    surface1=shot("surface1")
    surface_metrics1=verify_capture(surface1)
    method1=compare_methods(fresh,surface1)
    assert all(changes(x,y,core)>500 for x,y in zip(capture_panels(surface0),capture_panels(surface1)))
    click(144,324)
    click(424,324)
    surface_restored=shot("surface-restored")
    verify_capture(surface_restored)
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(surface0),capture_panels(surface_restored)))
    # Isolate immutable program reuse: keep the surface method, phase and
    # all uniforms identical to the prior uncached surface run.
    assert compilation_events==[["bitmap",False,2]]*3+[["surface",False,2]]*3, compilation_events
    click(712,472)
    click(424,324)
    cached0=shot("program-cache0")
    verify_capture(cached0)
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(surface0),capture_panels(cached0))),"Cache altered first surface frame"
    click(144,324)
    click(424,324)
    cached1=shot("program-cache1")
    verify_capture(cached1)
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(surface1),capture_panels(cached1))),"Cache altered changed surface frame"
    click(144,324)
    click(424,324)
    cached_restored=shot("program-cache-restored")
    verify_capture(cached_restored)
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(surface0),capture_panels(cached_restored))),"Cache altered restored frame"
    expected=[["bitmap",False,2]]*3+[["surface",False,2]]*3+[["surface",True,2],["surface",True,0],["surface",True,0]]
    assert compilation_events==expected, compilation_events
    # Candidate: same surface and cached programs; change only capture scheduling.
    click(424,574)
    auto0=shot("auto0")
    verify_capture(auto0)
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(surface0),capture_panels(auto0)))
    assert len(compilation_events)==10, compilation_events
    page.wait_for_timeout(2500)
    assert len(compilation_events)==10, "Idle generated a capture"
    click(144,324)
    auto1=shot("auto1")
    verify_capture(auto1)
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(surface1),capture_panels(auto1)))
    assert len(compilation_events)==11
    click(144,324)
    auto_restored=shot("auto-restored")
    verify_capture(auto_restored)
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(surface0),capture_panels(auto_restored)))
    page.wait_for_timeout(2500)
    assert compilation_events==expected+[["surface",True,0]]*3, compilation_events
    click(424,574)
    click(144,324)
    manual_stale=shot("auto-disabled")
    assert changes(capture_panels(auto_restored)[0],capture_panels(manual_stale)[0],core)>500
    assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(auto_restored)[1:],capture_panels(manual_stale)[1:]))
    assert len(compilation_events)==12, "Capture after disabling automatic mode"
    # The same captured source, not a new recording: move only the lens.
    click(144,324)
    page.set_viewport_size({"width":900,"height":880})
    click(712,574)
    placed0=shot("positioned0")
    pos0=verify_positioned(placed0,16)
    click(144,840)
    placed1=shot("positioned1")
    pos1=verify_positioned(placed1,112)
    old,new=positioned_panels(placed0),positioned_panels(placed1)
    assert changes(old[0],new[0],(0,0,256,160))==0, "Translation changed input"
    assert changes(old[1],new[1],(0,0,256,160))>100, "Lens did not move"
    click(144,840)
    placed_restored=shot("positioned-restored")
    verify_positioned(placed_restored,16)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(old,positioned_panels(placed_restored))),"Position did not restore"
    assert len(compilation_events)==12,"Lens movement triggered capture"
    assert adapter_events==[[False,16,1],[False,112,1],[False,16,1]],adapter_events
    # Same source, positions, clip and uniforms, only adapter ownership differs.
    click(712,840)
    adapter0=shot("adapter-cache0")
    verify_positioned(adapter0,16)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(old,positioned_panels(adapter0)))
    click(144,840)
    adapter1=shot("adapter-cache1")
    verify_positioned(adapter1,112)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(new,positioned_panels(adapter1)))
    click(144,840)
    adapter_restored=shot("adapter-cache-restored")
    verify_positioned(adapter_restored,16)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(old,positioned_panels(adapter_restored)))
    assert adapter_events==[[False,16,1],[False,112,1],[False,16,1],
                            [True,16,1],[True,112,0],[True,16,0]],adapter_events
    assert len(compilation_events)==12,"Adapter cache triggered capture"
    # Real pointer gesture, rather than toggling between two prescribed states.
    # Test multiple interior positions and endpoints, not just the final result.
    start=len(adapter_events)
    page.mouse.move(350,728)
    page.mouse.down()
    page.mouse.move(399,728,steps=12)
    page.wait_for_timeout(600)
    mid=shot("drag-middle")
    assert len(adapter_events)>start, "Drag emitted no positions"
    mid_x=adapter_events[-1][1]
    assert 16<mid_x<112, ("Missing intermediate position",mid_x)
    mid_metrics=verify_positioned(mid,mid_x)
    page.mouse.move(485,728,steps=18)
    page.wait_for_timeout(600)
    page.mouse.up()
    page.mouse.move(880,430)
    page.wait_for_timeout(600)
    drag_end=shot("drag-end")
    verify_positioned(drag_end,112)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(new,positioned_panels(drag_end))),"Drag endpoint differs"
    forward=adapter_events[start:]
    assert len({e[1] for e in forward if 16<e[1]<112})>=3,forward
    assert all(a[1]<=b[1] for a,b in zip(forward,forward[1:])),forward
    reverse_start=len(adapter_events)
    page.mouse.move(485,728)
    page.mouse.down()
    page.mouse.move(350,728,steps=28)
    page.wait_for_timeout(600)
    page.mouse.up()
    page.mouse.move(880,430)
    page.wait_for_timeout(600)
    drag_restored=shot("drag-restored")
    verify_positioned(drag_restored,16)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(old,positioned_panels(drag_restored))),"Drag restoration differs"
    backward=adapter_events[reverse_start:]
    assert len({e[1] for e in backward if 16<e[1]<112})>=3,backward
    assert all(a[1]>=b[1] for a,b in zip(backward,backward[1:])),backward
    assert all(e[0] and e[2]==0 for e in adapter_events[start:]),"Drag compiled adapter"
    assert len(builder_events)==len(adapter_events),builder_events
    assert all(e[1]==0 for e in builder_events[start:]),"Drag compiled lens program"
    assert len(compilation_events)==12,"Drag recaptured source"
    count=len(adapter_events)
    page.wait_for_timeout(2500)
    assert len(adapter_events)==count and len(compilation_events)==12,"Idle rebuilt optics"
    drag_metrics={"middle":mid_metrics,"forwardPositions":[e[1] for e in forward],
        "reversePositions":[e[1] for e in backward],"adapterCompilations":sum(e[2] for e in adapter_events[start:]),
        "lensCompilations":sum(e[1] for e in builder_events[start:]),
         "builderCreations":sum(e[0] for e in builder_events[start:]),"extraCaptures":0,
        "constructionNs":construction_ns[start:],"constructionSummary":duration_summary(construction_ns[start:])}
    # A/B: warmed programs and the same snapshot, only builder ownership changes.
    # All three controls are inside the already active 900x880 viewport.
    # Avoid dispatching a click before Compose processes a viewport resize.
    click(424,840)
    pool_initial=shot("builder-cache0")
    verify_positioned(pool_initial,16)
    assert pool_events==[[3,0,0]], ("Builder mode did not initialize", pool_events)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(old,positioned_panels(pool_initial)))
    pool_start=len(adapter_events)
    page.mouse.move(350,728)
    page.mouse.down()
    page.mouse.move(399,728,steps=12)
    page.wait_for_timeout(600)
    pool_mid=shot("builder-cache-middle")
    pool_x=adapter_events[-1][1]
    assert 16<pool_x<112
    verify_positioned(pool_mid,pool_x)
    if pool_x==mid_x:
        assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(positioned_panels(mid),positioned_panels(pool_mid)))
    page.mouse.move(485,728,steps=18)
    page.wait_for_timeout(600)
    page.mouse.up()
    page.mouse.move(880,430)
    page.wait_for_timeout(600)
    pool_end=shot("builder-cache-end")
    verify_positioned(pool_end,112)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(new,positioned_panels(pool_end)))
    pool_forward=adapter_events[pool_start:]
    assert len({e[1] for e in pool_forward if 16<e[1]<112})>=3
    assert all(a[1]<=b[1] for a,b in zip(pool_forward,pool_forward[1:]))
    pool_reverse_start=len(adapter_events)
    page.mouse.move(485,728)
    page.mouse.down()
    page.mouse.move(350,728,steps=28)
    page.wait_for_timeout(600)
    page.mouse.up()
    page.mouse.move(880,430)
    page.wait_for_timeout(600)
    pool_restored=shot("builder-cache-restored")
    verify_positioned(pool_restored,16)
    assert all(changes(a,b,(0,0,256,160))==0 for a,b in zip(old,positioned_panels(pool_restored)))
    pool_backward=adapter_events[pool_reverse_start:]
    assert len({e[1] for e in pool_backward if 16<e[1]<112})>=3
    assert all(a[1]>=b[1] for a,b in zip(pool_backward,pool_backward[1:]))
    assert all(e[0] and e[2]==0 for e in adapter_events[pool_start:])
    assert all(e==[0,0] for e in builder_events[pool_start:]),builder_events
    count=len(adapter_events)
    page.wait_for_timeout(2500)
    assert len(adapter_events)==count and len(compilation_events)==12 and pool_events==[[3,0,0]]
    pool_metrics={"initialBuilderCreations":sum(e[0] for e in pool_events),
        "gestureBuilderCreations":sum(e[0] for e in builder_events[pool_start:]),
        "forwardPositions":[e[1] for e in pool_forward],"reversePositions":[e[1] for e in pool_backward],
         "extraCaptures":0,"adapterCompilations":0,"lensCompilations":0,
        "constructionNs":construction_ns[pool_start:],
        "constructionSummary":duration_summary(construction_ns[pool_start:]),
        "samePositionSequence": [e[1] for e in forward+backward]==[e[1] for e in pool_forward+pool_backward]}
    assert len(construction_ns)==len(adapter_events), "Timing sample count differs"
    click(424,840)
    click(712,574)
    picture_metrics={"status":"not-run","reason":"Known failing experiment; explicit --picture-probe required"}
    if picture_probe:
        # Third explicit source path: recorded drawing commands as a picture shader.
        # Keep all earlier bitmap/surface/gesture gates unchanged.
        click(712,626)
        assert len(compilation_events)==12, "Selecting picture unexpectedly captured"
        click(424,324)
        picture0=shot("picture0")
        # Save independent diagnostics before the unchanged strict fidelity gate.
        # Each sample comes from the real Compose canvas at DPR1.
        live,_,_,sampled=capture_panels(picture0)
        image=Image.open(BytesIO(picture0)).convert("RGB")
        replay,control,control_sampled=[image.crop((x,672,x+256,832)) for x in (24,304,584)]
        core=(40,40,216,120)
        def difference(a,b):
            pixels=list(ImageChops.difference(a.crop(core),b.crop(core)).getdata())
            return {"changed":sum(max(px)>0 for px in pixels),
                    "mae":sum(sum(px) for px in pixels)/(3*len(pixels))}
        def samples(image):
            return [list(image.getpixel(pt)) for pt in ((32,32),(128,80),(224,128))]
        diag={"recordedApproximateOps":picture_ops,
              "liveVsDirectReplay":difference(live,replay),
              "directReplayVsPictureShader":difference(replay,sampled),
              "controlReplayVsShader":difference(control,control_sampled),
              "samples":{"live":samples(live),"replay":samples(replay),
                         "capturedShader":samples(sampled),"controlReplay":samples(control),
                         "controlShader":samples(control_sampled)}}
        (OUT/f"{theme}-picture-diagnostic.json").write_text(json.dumps(diag,indent=2))
        print("NOUS_PICTURE_DIAGNOSTIC",theme,json.dumps(diag))
        picture_metrics0=verify_capture(picture0)
        picture_diff0=compare_methods(surface0,picture0)
        click(144,324)
        picture_stale=shot("picture-stale")
        assert changes(capture_panels(picture0)[0],capture_panels(picture_stale)[0],core)>500
        assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(picture0)[1:],capture_panels(picture_stale)[1:])), "Recorded picture retained live mutable content"
        click(424,324)
        picture1=shot("picture1")
        picture_metrics1=verify_capture(picture1)
        picture_diff1=compare_methods(surface1,picture1)
        assert all(changes(x,y,core)>500 for x,y in zip(capture_panels(picture0),capture_panels(picture1)))
        click(144,324)
        click(424,324)
        picture_restored=shot("picture-restored")
        verify_capture(picture_restored)
        assert all(changes(x,y,roi)==0 for x,y in zip(capture_panels(picture0),capture_panels(picture_restored)))
        assert compilation_events[12:]==[["picture",True,0]]*3, compilation_events
        picture_metrics={"status":"passed","capture0":picture_metrics0,"capture1":picture_metrics1,
            "methodComparison0":picture_diff0,"methodComparison1":picture_diff1,
            "captureEvents":compilation_events[12:]}
    else:
        assert len(compilation_events)==12, "Baseline unexpectedly captured picture"
    click(712,324)
    page.remove_listener("console",on_console)
    page.set_viewport_size({"width":900,"height":440})
    page.wait_for_timeout(500)
    verify(shot("returned"))
    return {"capture0":metrics0,"capture1":metrics1,"explicitSnapshot":True,
            "rasterSurface":{"capture0":surface_metrics0,"capture1":surface_metrics1,
                "methodComparison0":method0,"methodComparison1":method1},
            "programReuse":{"events":compilation_events[:12],"uncachedSurfaceCompilations":sum(e[2] for e in compilation_events[3:6]),
                "cachedSurfaceCompilations":sum(e[2] for e in compilation_events[6:9])},
             "automaticRevision":{"captureEvents":len(compilation_events[9:12]),"idleExtraCaptures":0,"disabledExtraCaptures":0},
             "pictureShader":picture_metrics,
             "positionedLens":{"initial":pos0,"moved":pos1,"extraCaptures":0,
                "adapterReuse":{"events":adapter_events[:6],
                    "uncachedCompilations":sum(e[2] for e in adapter_events[:3]),
                     "cachedCompilations":sum(e[2] for e in adapter_events[3:6])},
                "drag":drag_metrics,"builderReuse":pool_metrics}}

def main():
    assert (DIST/"index.html").is_file()
    assert list(DIST.rglob("*.wasm"))
    OUT.mkdir(parents=True,exist_ok=True)
    server=ThreadingHTTPServer(("127.0.0.1",0),partial(SimpleHTTPRequestHandler,directory=str(DIST)))
    Thread(target=server.serve_forever,daemon=True).start()
    result={}
    try:
        with sync_playwright() as pw:
            browser=pw.chromium.launch(headless=True)
            for theme in ("light","dark"):
                page=browser.new_page(viewport={"width":900,"height":440},device_scale_factor=1,color_scheme=theme)
                errors=[]; wasm=[]
                page.on("pageerror",lambda error: errors.append(str(error)))
                page.on("response",lambda r: wasm.append(r.url) if ".wasm" in r.url and r.ok else None)
                page.goto(f"http://127.0.0.1:{server.server_port}/",wait_until="load")
                page.locator("canvas").first.wait_for(timeout=60000)
                page.wait_for_timeout(3500)
                raw0=page.screenshot(path=str(OUT/f"{theme}-phase0.png"))
                assert wasm,"No WASM response"
                metrics0=verify(raw0)
                page.mouse.click(120,324)
                page.mouse.move(880,430)
                page.wait_for_timeout(1600)
                raw8=page.screenshot(path=str(OUT/f"{theme}-phase8.png"))
                metrics8=verify(raw8)
                moving=[changes(a,b,(40,40,216,120)) for a,b in zip(panels(raw0),panels(raw8))]
                assert all(n>500 for n in moving),("Source change not propagated",moving)
                page.mouse.click(120,324)
                page.mouse.move(880,430)
                page.wait_for_timeout(1600)
                restored=page.screenshot(path=str(OUT/f"{theme}-restored.png"))
                verify(restored)
                assert all(changes(a,b,(8,8,248,152))==0 for a,b in zip(panels(raw0),panels(restored))),"State did not restore"
                assert not errors,errors
                result[theme]={"phase0":metrics0,"phase8":metrics8,"changedCorePixels":moving}
                (OUT/"results.json").write_text(json.dumps(result,indent=2))
                result[theme]["capturedLayer"]=capture_layer(page,theme,picture_probe="--picture-probe" in sys.argv)
                assert not errors,errors
                (OUT/"results.json").write_text(json.dumps(result,indent=2))
                page.close()
            browser.close()
    finally:
        server.shutdown()

if __name__=="__main__":
    main()
