"""Capture a real signed catalog on a disposable emulator. No physical device."""
import contextlib
import json
import pathlib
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
