#!/usr/bin/env python3
"""Run real display-configuration cases on the disposable review AVD only.
Preserve overrides and settings, even when instrumentation fails.
"""
import argparse
import json
import re
import subprocess
import time
from pathlib import Path

PKG = "com.felipeserver.nous.spatial.sample"
CASES = [
    ("320",320,720,1.0,False,False,False,False),
    ("360",360,800,1.0,False,False,False,False),
    ("600-rtl",600,900,1.0,False,True,False,True),
    ("840",840,1000,1.0,False,True,True,False),
    ("600-font130",600,900,1.3,False,True,False,False),
    ("360-font200",360,800,2.0,False,False,False,False),
    ("landscape",840,480,1.0,True,True,False,False),
]
def adb(*args):
    result = subprocess.run(["adb", *args],capture_output=True,check=True)
    return result.stdout.decode(errors="replace").replace("\r","").strip()

def override(text, kind):
    match = re.search(r"^Override "+kind+r": (\S+)$",text,re.M)
    return match.group(1) if match else None

def config_matches(output, landscape, width):
    # am get-config reports the effective system Configuration rather than
    # the requested setting. Require orientation and width after rotation.
    config = next((line for line in output.splitlines() if line.startswith("config: ")), "")
    orientation = "land" if landscape else "port"
    match = re.search(r"(?:^|-)w(\d+)dp(?:-|$)", config)
    return bool(match and ("-"+orientation+"-") in config and abs(int(match.group(1))-width)<=48)

def await_configuration(landscape, width, font, timeout=25):
    deadline=time.monotonic()+timeout
    stable=0
    last=""
    while time.monotonic()<deadline:
        last=adb("shell","am","get-config")
        scale=adb("shell","settings","get","system","font_scale")
        try: scale_ok=abs(float(scale)-font)<.02
        except ValueError: scale_ok=False
        if config_matches(last,landscape,width) and scale_ok:
            stable+=1
            if stable>=3: return last
        else: stable=0
        time.sleep(.5)
    raise RuntimeError("Configuration did not stabilize: "+last)

def run(runner, out):
    out.mkdir(parents=True, exist_ok=True)
    # Refuse to change arbitrary physical devices.
    assert adb("shell","getprop","ro.kernel.qemu") == "1", "Disposable emulator required"
    before = {key: adb("shell","wm",key) for key in ("size","density")}
    settings = {k:adb("shell","settings","get","system",k)
                for k in ("font_scale","accelerometer_rotation","user_rotation")}
    report={"original":before,"settings":settings,"cases":[]}
    failed=False
    try:
        adb("shell","wm","density","160")
        adb("shell","settings","put","system","accelerometer_rotation","0")
        for label,w,h,font,landscape,rail,split,rtl in CASES:
            case={"name":label,"status":"failed"}
            report["cases"].append(case)
            try:
                adb("shell","am","force-stop",PKG)
                adb("shell","wm","size",f"{w}x{h}")
                # Set the real display dimensions in their natural orientation.
                # No rotation transition from a preceding case is needed.
                adb("shell","wm","user-rotation","lock","0")
                adb("shell","settings","put","system","font_scale",str(font))
                case["display"]={k:adb("shell","wm",k) for k in ("size","density")}
                assert override(case["display"]["size"],"size")==f"{w}x{h}"
                assert override(case["display"]["density"],"density")=="160"
                case["effective_config"]=await_configuration(landscape,w,font)
                (out/f"{label}-before-config.txt").write_text(case["effective_config"]+"\n")
                args=["-e","class",PKG+".LibraryAdaptiveTest"]
                for key,val in {"matrix":label,"width":w,"font":font,
                    "landscape":landscape,"rail":rail,"split":split,"rtl":rtl}.items():
                    args += ["-e",key,str(val).lower()]
                result = subprocess.run(["adb","shell","am","instrument","-w","-r",*args,runner],
                                        capture_output=True,timeout=180)
                text = (result.stdout+result.stderr).decode(errors="replace")
                (out/f"{label}-instrumentation.txt").write_text(text)
                instrumentation_ok = result.returncode==0 and re.search(r"^OK \(1 test\)\s*$",text,re.M)
                missing=[]
                for suffix in ("light-list","light-detail","dark-list","dark-detail","configuration"):
                    name=f"{label}.txt" if suffix=="configuration" else f"{label}-{suffix}.png"
                    try:
                        data=subprocess.check_output(["adb","exec-out","run-as",PKG,"cat","files/adaptive-review/"+name])
                        assert data.startswith(b"widthDp=" if suffix=="configuration" else b"\x89PNG\r\n\x1a\n"),name
                        (out/name).write_bytes(data)
                    except Exception:
                        missing.append(name)
                case["missing"]=missing
                assert instrumentation_ok, "Instrumentation failed"
                assert not missing, "Missing evidence: "+str(missing)
                case["status"]="passed"
            except Exception as error:
                case["error"]=str(error)
                failed=True
                print("::error::Adaptive case "+label+": "+str(error),flush=True)
    finally:
        errors=[]
        for key in ("size","density"):
            try:
                adb("shell","wm",key,override(before[key],key) or "reset")
                assert adb("shell","wm",key)==before[key],key
            except Exception as e: errors.append(str(e))
        for key,value in settings.items():
            try:
                if value=="null": adb("shell","settings","delete","system",key)
                else: adb("shell","settings","put","system",key,value)
                assert adb("shell","settings","get","system",key)==value,key
            except Exception as e: errors.append(str(e))
        report["restoration_errors"]=errors
        (out/"matrix-report.json").write_text(json.dumps(report,indent=2)+"\n")
        if errors: raise RuntimeError("Emulator restoration failed: "+str(errors))
    if failed: raise SystemExit(1)
    print("PASS: seven adaptive cases and restored emulator overrides")

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("runner")
    parser.add_argument("--out",type=Path,default=Path("captures/adaptive"))
    args=parser.parse_args()
    run(args.runner,args.out)
