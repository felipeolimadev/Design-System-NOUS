"""Capture a real signed catalog on a disposable emulator. No physical device."""
import contextlib
import json
import pathlib
import re
import sys
import time
import artefact_optical_review as ui

def seek(label):
    for _ in range(7):
        if ui.find_label(label) is not None:
            ui.tap_text(label)
            return
        ui.shell("input","swipe","520","1850","520","650","400")
        time.sleep(2)
    raise AssertionError("Missing catalog control: " + label)

def capture_export(theme):
    ui.shell("am","force-stop",ui.pkg)
    ui.shell("pm","clear",ui.pkg)
    ui.shell("cmd","uimode","night","yes" if theme=="dark" else "no")
    ui.shell("am","start","-W","-n",ui.activity,"--ez","export_lab","true")
    time.sleep(12)
    results = {}
    for mode in ("baseline","candidate"):
        ui.tap_text("Run "+mode,timeout=90)
        deadline = time.monotonic()+100
        while time.monotonic()<deadline:
            for node in ui.tree().iter("node"):
                if node.get("package") != ui.pkg:
                    continue
                match = re.search(r"Captures: (\d+) \| Exports: (\d+) \| Reused: (\d+)",node.get("text",""))
                if match:
                    if mode == "candidate" and match.group(3) == "0":
                        continue
                    counts = list(map(int,match.groups()))
                    if counts[1] > 0:
                        results[mode] = dict(captures=counts[0],exports=counts[1],reused=counts[2])
                        break
            if mode in results:
                break
            time.sleep(2)
        if mode not in results:
            ui.capture(theme+"-export-"+mode+"-failure")
            raise AssertionError("No completed export measurement: "+mode)
        ui.capture(theme+"-export-"+mode)
    (ui.out/(theme+"-export-results.json")).write_text(json.dumps(results,indent=2))
    assert results["baseline"]["reused"] == 0
    assert results["candidate"]["reused"] > 0
    assert results["candidate"]["reused"] <= results["candidate"]["exports"]

def capture_theme(theme):
    ui.shell("am","force-stop",ui.pkg)
    ui.shell("pm","clear",ui.pkg)
    ui.shell("cmd","uimode","night","yes" if theme=="dark" else "no")
    ui.shell("am","start","-W","-n",ui.activity,"--ez","theme_lab","true")
    time.sleep(12)
    deadline = time.monotonic()+90
    while time.monotonic()<deadline:
        if ui.find_label("Editorial") is not None and ui.find_label("Spatial") is not None:
            ui.capture(theme+"-theme-foundation")
            return
        time.sleep(2)
    ui.capture(theme+"-theme-foundation-failure")
    raise AssertionError("Both independent semantic fixtures must be visible")

def main():
    ui.out = pathlib.Path(sys.argv[1])
    ui.out.mkdir(parents=True, exist_ok=True)
    if ui.shell("getprop","ro.kernel.qemu").strip() != "1":
        raise RuntimeError("Disposable emulator required")
    ui.shell("svc","wifi","disable")
    ui.shell("svc","data","disable")
    ui.shell("wm","size","1080x2400")
    ui.shell("wm","density","440")
    ui.adb("install","-r",str(ui.out/"catalog.apk"))
    if "--theme" in sys.argv:
        for theme in ("light","dark"):
            capture_theme(theme)
        return
    if "--export" in sys.argv:
        for theme in ("light","dark"):
            capture_export(theme)
        return
    evidence=[]
    for theme in ("light","dark"):
        try:
            ui.shell("am","force-stop",ui.pkg)
            ui.shell("pm","clear",ui.pkg)
            ui.shell("cmd","uimode","night","yes" if theme=="dark" else "no")
            ui.launch(theme)
            ui.capture(theme+"-controls")
            seek("Open dialog")
            if ui.find_label("Glass dialog") is None:
                raise AssertionError("Dialog not visible")
            ui.capture(theme+"-dialog")
            ui.tap_text("Done")
            ui.launch(theme+"-reset")
            seek("Consumer appearance override")
            time.sleep(4)
            switches = [n for n in ui.tree().iter("node") if n.get("package")==ui.pkg and n.get("checkable")=="true"]
            assert len(switches)>=2 and switches[1].get("checked")=="true", "Custom appearance switch not checked"
            ui.capture(theme+"-custom")
            evidence.append(theme)
        except Exception:
            with contextlib.suppress(Exception):
                ui.capture(theme+"-failure")
            raise
        finally:
            with contextlib.suppress(Exception):
                (ui.out/(theme+"-logcat.txt")).write_text(ui.adb("logcat","-d","-t","800"))
                (ui.out/(theme+"-activity.txt")).write_text(ui.shell("dumpsys","activity","activities"))
            (ui.out/"capture-status.json").write_text(json.dumps({"completed_themes":evidence,"environment":"Android emulator API 35 / software GPU"},indent=2))

if __name__=="__main__":
    main()
