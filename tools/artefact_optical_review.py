"""Manual before/after catalog review on a disposable Android emulator only."""
import json
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

out = pathlib.Path(sys.argv[1])
pkg = "com.nous.catalog.artefact"
activity = pkg + "/com.nous.catalog.MainActivity"

def adb(*args, binary=False, timeout=90):
    return subprocess.check_output(["adb", *args], text=not binary, timeout=timeout)

def shell(*args):
    return adb("shell", *args)

def tree():
    shell("uiautomator", "dump", "/sdcard/artefact.xml")
    return ET.fromstring(shell("cat", "/sdcard/artefact.xml"))

def tap_text(label):
    for node in tree().iter("node"):
        if node.get("text") == label or node.get("content-desc") == label:
            x1,y1,x2,y2 = map(int,re.findall(r"\d+",node.attrib["bounds"]))
            shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
            time.sleep(2)
            return
    raise AssertionError("Missing visible action: "+label)

def capture(name):
    data = adb("exec-out","screencap","-p",binary=True)
    assert data.startswith(b"\x89PNG")
    (out/(name+".png")).write_bytes(data)
    (out/(name+".txt")).write_text(ET.tostring(tree(),encoding="unicode"))

def measure(name):
    remote="/data/misc/perfetto-traces/"+name
    config = """buffers { size_kb: 32768 fill_policy: RING_BUFFER }
data_sources { config { name: "linux.ftrace" ftrace_config {
 ftrace_events: "sched/sched_switch"
 atrace_categories: "gfx"
 atrace_categories: "view"
 atrace_apps: "com.nous.catalog.artefact"
} } }
data_sources { config { name: "android.surfaceflinger.frametimeline" } }
duration_ms: 14000
"""
    proc=subprocess.Popen(["adb","shell","perfetto","--txt","-c","-","-o",remote],stdin=subprocess.PIPE,stdout=subprocess.DEVNULL,stderr=subprocess.PIPE)
    proc.stdin.write(config.encode()); proc.stdin.close()
    time.sleep(1)
    shell("dumpsys","gfxinfo",pkg,"reset")
    for i in range(8):
        y1,y2=(1750,550) if i%2==0 else (550,1750)
        shell("input","swipe","520",str(y1),"520",str(y2),"350")
        time.sleep(.25)
    gfx=shell("dumpsys","gfxinfo",pkg,"framestats")
    (out/(name+"-gfx.txt")).write_text(gfx)
    proc.wait(timeout=30)
    assert proc.returncode==0,proc.stderr.read()
    adb("pull",remote,str(out/(name+".perfetto-trace")))
    result={}
    for label,key in [("Total frames rendered","frames"),("Janky frames","janky"),("50th percentile","p50_ms"),("95th percentile","p95_ms"),("99th percentile","p99_ms")]:
        m=re.search(r"^"+re.escape(label)+r":\s*(\d+)",gfx,re.M)
        if m:result[key]=int(m[1])
    assert result.get("frames",0)>10
    return result

assert shell("getprop","ro.kernel.qemu").strip()=="1"
shell("wm","size","1080x2400"); shell("wm","density","440")
results=[]
for version in ("baseline","candidate"):
    adb("install","-r",str(out/(version+".apk")))
    for theme in ("light","dark"):
        shell("am","force-stop",pkg)
        shell("pm","clear",pkg)
        shell("cmd","uimode","night","yes" if theme=="dark" else "no")
        shell("am","start","-W","-n",activity)
        time.sleep(8)
        tap_text("Bars")
        prefix=version+"-"+theme
        capture(prefix+"-bars")
        tap_text("Controls")
        capture(prefix+"-controls")
        results.append(dict(version=version,theme=theme,**measure(prefix)))
        capture(prefix+"-scroll")
        # The Bars tab exposes the create dock and the More action.
        shell("am","force-stop",pkg)
        shell("am","start","-W","-n",activity)
        time.sleep(5)
        # The Controls tab has a dialog action; scroll if initially below viewport.
        for i in range(5):
            if any(n.get("text")=="Open dialog" for n in tree().iter("node")):
                tap_text("Open dialog")
                break
            shell("input","swipe","520","1850","520","650","400")
        else: raise AssertionError("Dialog action unavailable")
        assert any(n.get("text")=="Glass dialog" for n in tree().iter("node"))
        capture(prefix+"-dialog")
        tap_text("Done")
        capture(prefix+"-dismissed")
    # Only the disposable emulator is cleared between signed debug artifacts.
    adb("uninstall",pkg)
    (out/"results.json").write_text(json.dumps(results,indent=2))
