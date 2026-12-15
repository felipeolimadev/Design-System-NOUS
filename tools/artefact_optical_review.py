"""Manual before/after catalog review on a disposable Android emulator only."""
import json
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
import contextlib

out = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path("review")
pkg = "com.nous.catalog.artefact"
activity = pkg + "/com.nous.catalog.MainActivity"

def adb(*args, binary=False, timeout=90):
    return subprocess.check_output(["adb", *args], text=not binary, timeout=timeout)

def shell(*args):
    return adb("shell", *args)

def tree(timeout=35):
    # UiAutomator may report success but produce no XML while the root window
    # is still attaching. Never reuse a previous dump or accept an empty tree.
    deadline = time.monotonic() + timeout
    last_error = None
    while True:
        try:
            shell("rm", "-f", "/sdcard/artefact.xml")
            status = shell("uiautomator", "dump", "/sdcard/artefact.xml")
            root = ET.fromstring(shell("cat", "/sdcard/artefact.xml"))
            if root.tag != "hierarchy" or root.find("node") is None:
                raise ValueError("UiAutomator returned an empty hierarchy")
            return root
        except (subprocess.CalledProcessError, subprocess.TimeoutExpired, ET.ParseError, ValueError) as exc:
            last_error = exc
            print("Transient UI dump failure:", exc, flush=True)
        if time.monotonic() >= deadline:
            raise RuntimeError("No valid accessibility tree after bounded retries") from last_error
        time.sleep(3)

def labels(node):
    return [node.get("text", ""), node.get("content-desc", "")]

def matches(node, label):
    return any(label == value or label in value.split(", ") for value in labels(node))

def find_label(label):
    for node in tree().iter("node"):
        if matches(node, label) and node.get("package") == pkg:
            return node
    return None

def tap_text(label, timeout=25):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        node = find_label(label)
        if node is not None:
            x1,y1,x2,y2 = map(int,re.findall(r"\d+",node.attrib["bounds"]))
            if x2 > x1 and y2 > y1:
                shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
                time.sleep(2)
                return
        time.sleep(1)
    raise AssertionError("Missing visible action: "+label)

def capture(name):
    data = adb("exec-out","screencap","-p",binary=True)
    assert data.startswith(b"\x89PNG")
    (out/(name+".png")).write_bytes(data)
    (out/(name+".txt")).write_text(ET.tostring(tree(),encoding="unicode"))

def launch(prefix):
    shell("am","force-stop",pkg)
    shell("input","keyevent","82")
    result = shell("am","start","-W","-n",activity)
    (out/(prefix+"-launch.txt")).write_text(result)
    assert "Error:" not in result, result
    # Controls is the default tab. Avoid switching to a non-scrollable tab or
    # relying on tab text that may be merged by Compose accessibility semantics.
    time.sleep(12)  # allow first composition and window focus to settle
    deadline = time.monotonic() + 120
    while time.monotonic() < deadline:
        try:
            ui = tree(timeout=20)
        except RuntimeError:
            time.sleep(2)
            continue
        if any(n.get("package")==pkg and any(
            text in value for value in labels(n)
            for text in ("Buttons","Design system","Neutral")
        ) for n in ui.iter("node")):
            return
        # Confirmed on run 49529967074: unrelated Pixel Launcher ANR covers
        # the resumed catalog. Never dismiss an ANR belonging to the catalog.
        launcher_anr = any(
            n.get("package") == "android" and n.get("resource-id") == "android:id/alertTitle"
            and n.get("text") in ("Pixel Launcher isn't responding", "Launcher3 isn't responding")
            for n in ui.iter("node")
        )
        if launcher_anr:
            for n in ui.iter("node"):
                if n.get("package") == "android" and n.get("resource-id") == "android:id/aerr_close":
                    (out/(prefix+"-launcher-anr.txt")).write_text(ET.tostring(ui,encoding="unicode"))
                    x1,y1,x2,y2=map(int,re.findall(r"\d+",n.attrib["bounds"]))
                    shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
                    time.sleep(3)
                    shell("am","start","-W","-n",activity)
                    break
            continue
        # A first-install Android compatibility or permission dialog can cover
        # the activity. Dismiss only an identified system-owned acknowledgement.
        for n in ui.iter("node"):
            if n.get("package") in ("android","com.android.permissioncontroller") and n.get("text") in ("OK","Got it"):
                x1,y1,x2,y2=map(int,re.findall(r"\d+",n.attrib["bounds"]))
                shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
                break
        time.sleep(2)
    raise AssertionError("Catalog Controls did not become visible")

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

def main():
    assert shell("getprop","ro.kernel.qemu").strip()=="1"
    # Offline catalog: avoid Play services/network initialization during measurement.
    # Both APKs share the same fresh AOSP emulator and display configuration.
    shell("svc","wifi","disable")
    shell("svc","data","disable")
    shell("wm","size","1080x2400"); shell("wm","density","440")
    time.sleep(20)
    results=[]
    for version in ("baseline","candidate"):
        adb("install","-r",str(out/(version+".apk")))
        for theme in ("light","dark"):
            prefix=version+"-"+theme
            try:
                shell("am","force-stop",pkg)
                shell("pm","clear",pkg)
                shell("cmd","uimode","night","yes" if theme=="dark" else "no")
                launch(prefix)
                capture(prefix+"-controls")
                results.append(dict(version=version,theme=theme,**measure(prefix)))
                (out/"results.json").write_text(json.dumps(results,indent=2))
                capture(prefix+"-scroll")
                launch(prefix+"-restart")
                # Seek the dialog from the default Controls tab.
                for i in range(6):
                    if find_label("Open dialog") is not None:
                        tap_text("Open dialog")
                        break
                    shell("input","swipe","520","1850","520","650","400")
                    time.sleep(2)
                else: raise AssertionError("Dialog action unavailable")
                capture(prefix+"-dialog")
                assert find_label("Glass dialog") is not None
                tap_text("Done")
                capture(prefix+"-dismissed")
            except Exception:
                with contextlib.suppress(Exception):
                    capture(prefix+"-failure")
                raise
            finally:
                with contextlib.suppress(Exception):
                    (out/(prefix+"-logcat.txt")).write_text(adb("logcat","-d","-t","800"))
                    (out/(prefix+"-activity.txt")).write_text(shell("dumpsys","activity","activities"))
                    (out/(prefix+"-window.txt")).write_text(shell("dumpsys","window"))
                    (out/(prefix+"-crash.txt")).write_text(adb("logcat","-b","crash","-d"))
        # Only the disposable emulator is cleared between debug artifacts.
        adb("uninstall",pkg)


if __name__ == "__main__":
    main()
