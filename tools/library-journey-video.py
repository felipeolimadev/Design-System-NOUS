#!/usr/bin/env python3
"""Real input and screenrecord of the clean-data library candidate.
Entry and return use the installed app icon on the emulator launcher.
Rotation is verified separately by LibraryRotationTest.
"""
import importlib.util
import json
import re
import subprocess
import time
from pathlib import Path

spec=importlib.util.spec_from_file_location("spatial_video",Path(__file__).with_name("spatial-review-video.py"))
video=importlib.util.module_from_spec(spec)
spec.loader.exec_module(video)
PKG=video.PKG
APP_LABEL = "NOUS Spatial Sample"

def tagged(root,tag):
    matches=[n for n in root.iter("node") if n.get("package")==PKG and n.get("resource-id") in (tag,PKG+":id/"+tag)]
    if len(matches)!=1: raise RuntimeError(f"Expected one visible {tag}, found {len(matches)}")
    n=matches[0]
    x1,y1,x2,y2=video.bounds(n)
    if x2<=x1 or y2<=y1: raise RuntimeError(f"Empty bounds: {tag}")
    return n,((x1+x2)//2,(y1+y2)//2)

def observation(tag, predicate=lambda n:True, attempts=8):
    last=None
    for _ in range(attempts):
        root=video.hierarchy()
        video.check_foreground_anr(root)
        try:
            n,point=tagged(root,tag)
            if predicate(n):return n,point
            last=str(n.attrib)
        except RuntimeError as exc: last=str(exc)
        time.sleep(.25)
    raise RuntimeError(f"{tag}: {last}")

def tap_tag(tag, predicate=lambda n:True):
    n,(x,y)=observation(tag,lambda n:n.get("enabled")=="true" and predicate(n))
    video.adb("shell","input","tap",str(x),str(y))
    return n

def install_succeeded(output):
    lines = [line.strip() for line in output.splitlines() if line.strip()]
    return bool(lines and lines[-1] == "Success" and not any(line.startswith(("Failure", "Error")) for line in lines))


def launcher_nodes(package):
    for _ in range(8):
        root = video.hierarchy()
        video.check_foreground_anr(root)
        nodes = [n for n in root.iter("node") if n.get("package") == package]
        if nodes:
            return nodes
        time.sleep(.25)
    raise RuntimeError(f"Home launcher {package} did not become visible")


def icon_center(nodes):
    for node in nodes:
        if node.get("enabled") != "true" or not any(
            video.normalized(node.get(attr, "")) == APP_LABEL for attr in ("text", "content-desc")
        ):
            continue
        left, top, right, bottom = video.bounds(node)
        if right > left and bottom > top:
            return (left + right) // 2, (top + bottom) // 2
    return None


def drawer_visible(nodes):
    return any(
        node.get("resource-id", "").rsplit("/", 1)[-1] in {"apps_view", "apps_list", "search_container_all_apps"}
        for node in nodes
    )


def launcher_icon(package, diagnostics):
    nodes = launcher_nodes(package)
    point = icon_center(nodes)
    if point is not None:
        diagnostics["iconSource"] = "all apps" if drawer_visible(nodes) else "home"
        return point

    diagnostics["drawerAttempt"] = "KEYCODE_ALL_APPS"
    try:
        video.adb("shell", "input", "keyevent", "KEYCODE_ALL_APPS")
    except subprocess.CalledProcessError as exc:
        diagnostics["allAppsKey"] = {"exitCode": exc.returncode, "stdout": exc.stdout, "stderr": exc.stderr}
    nodes = launcher_nodes(package)
    # The previous workspace can still be reported during an All Apps
    # transition, including its predicted shortcuts. Wait for drawer evidence.
    point = icon_center(nodes) if drawer_visible(nodes) else None
    if not drawer_visible(nodes):
        diagnostics["drawerAttempt"] += ", workspace swipe"
        for duration in ("160", "110"):
            # A delayed emulator may open Pixel Launcher's workspace context
            # menu after a swipe. Close that observed menu before trying again.
            if any(node.get("resource-id") == package + ":id/popup_container" for node in nodes):
                diagnostics["drawerAttempt"] += ", dismissed launcher popup"
                video.adb("shell", "input", "keyevent", "KEYCODE_BACK")
                nodes = launcher_nodes(package)
            workspace = next((node for node in nodes if node.get("resource-id") == package + ":id/workspace"), None)
            if workspace is None:
                raise RuntimeError(f"Workspace unavailable after ALL_APPS on {package}")
            left, top, right, bottom = video.bounds(workspace)
            hotseat = next((node for node in nodes if node.get("resource-id") == package + ":id/hotseat"), None)
            if hotseat is not None:
                bottom = min(bottom, video.bounds(hotseat)[1])
            if right <= left or bottom <= top:
                raise RuntimeError("Home launcher had no usable workspace bounds")
            x = str((left + right) // 2)
            start = str(top + (bottom - top) * 94 // 100)
            end = str(top + (bottom - top) * 24 // 100)
            video.adb("shell", "input", "swipe", x, start, x, end, duration)
            nodes = launcher_nodes(package)
            if drawer_visible(nodes):
                point = icon_center(nodes)
                break
    if point is None:
        # The last APK may be in a lower row. Only scroll a real app list.
        for _ in range(3):
            app_list = next((node for node in nodes if node.get("scrollable") == "true"
                             and node.get("resource-id", "").endswith("/apps_list")), None)
            if app_list is None:
                break
            left, top, right, bottom = video.bounds(app_list)
            if right <= left or bottom <= top:
                break
            x = str((left + right) // 2)
            start = str(top + (bottom - top) * 75 // 100)
            end = str(top + (bottom - top) * 25 // 100)
            video.adb("shell", "input", "swipe", x, start, x, end, "350")
            nodes = launcher_nodes(package)
            point = icon_center(nodes)
            if point is not None:
                break
    if point is None:
        raise RuntimeError(f"{APP_LABEL!r} missing from launcher {package} (drawer visible: {drawer_visible(nodes)})")
    diagnostics["iconSource"] = "all apps"
    return point


def launch_library(phase, expected_tag, predicate=lambda _: True):
    diagnostics = {}
    try:
        home = video.adb("shell", "cmd", "package", "resolve-activity", "--brief",
                         "--user", "current", "-a", "android.intent.action.MAIN",
                         "-c", "android.intent.category.HOME")
        diagnostics["homeResolution"] = home
        component = home.splitlines()[-1] if home else ""
        if "/" not in component:
            raise RuntimeError(f"Cannot resolve current user's Home: {home}")
        package = component.split("/", 1)[0]
        point = launcher_icon(package, diagnostics)
        (video.OUT / f"{phase}-icon.xml").write_text(video.adb("exec-out", "cat", video.DUMP))
        diagnostics["iconCenterPx"] = point
        start = time.monotonic()
        video.adb("shell", "input", "tap", *map(str, point))
        observation(expected_tag, predicate)
        elapsed = round(time.monotonic() - start, 3)
        activities = video.adb("shell", "dumpsys", "activity", "activities")
        (video.OUT / f"{phase}-activities.txt").write_text(activities)
        if not re.search(
            rf"(?m)^.*(?:topResumedActivity|mResumedActivity)[:=][^\n]*{re.escape(PKG)}/"
            rf"(?:{re.escape(PKG)})?\.LibraryActivity(?:\s|[}}])", activities
        ):
            raise RuntimeError("LibraryActivity is not the resumed Android activity")
        return elapsed
    except Exception as exc:
        diagnostics["error"] = str(exc)
        if isinstance(exc, subprocess.CalledProcessError):
            diagnostics["failedCommand"] = exc.cmd
            diagnostics["exitCode"] = exc.returncode
            diagnostics["stdout"] = exc.stdout
            diagnostics["stderr"] = exc.stderr
        for name, args in {
            "user": ("shell", "am", "get-current-user"),
            "window": ("shell", "dumpsys", "window", "windows"),
            "activities": ("shell", "dumpsys", "activity", "activities"),
            "logcat": ("logcat", "-d", "-t", "150", "-s", "ActivityTaskManager", "AndroidRuntime", "ActivityManager"),
            "hierarchy": ("exec-out", "cat", video.DUMP),
        }.items():
            try:
                result = subprocess.run(["adb", *args], capture_output=True, text=True, timeout=10)
                diagnostics[name] = {"exitCode": result.returncode, "stdout": result.stdout, "stderr": result.stderr}
            except (OSError, subprocess.SubprocessError) as error:
                diagnostics[name] = {"error": str(error)}
        raise
    finally:
        (video.OUT / f"{phase}.json").write_text(json.dumps(diagnostics, indent=2) + "\n")


def verify_recording(name):
    clip = video.OUT / (name + ".mp4")
    # Output timestamps here belong to the null muxer only. Decode every
    # input frame without changing the native variable-rate recording.
    subprocess.run(
        ["ffmpeg", "-v", "error", "-xerror", "-i", str(clip), "-map", "0:v:0",
         "-vf", "setpts=N/(30*TB)", "-f", "null", "-"],
        check=True,
    )


def save_checkpoint(label, checkpoints, prefix, origin, screenshot=False):
    root = video.hierarchy()
    video.check_foreground_anr(root)
    checkpoints.append({"label": label, "elapsedSeconds": round(time.monotonic() - origin, 3)})
    name = f"{prefix}-{len(checkpoints):02}"
    (video.OUT / f"{name}.xml").write_text(video.ET.tostring(root, encoding="unicode"))
    if screenshot:
        png = subprocess.run(["adb", "exec-out", "screencap", "-p"],
                             capture_output=True, check=True, timeout=12).stdout
        if not png.startswith(b"\x89PNG\r\n\x1a\n"):
            raise RuntimeError(f"{name}: Android did not return a PNG")
        (video.OUT / f"{name}.png").write_bytes(png)


def expanded_journey(report):
    checkpoints = report["examplesAndMaterials"] = []
    origin = time.monotonic()

    def mark(label):
        save_checkpoint(label, checkpoints, "expanded", origin, screenshot=True)

    def journey(tap):
        tap("Exemplos")
        tap("Precisão", scroll=True)
        observation("scene-precision-dial")
        tap("Aumentar 5 pontos", scroll=True)
        observation("scene-precision-reset", lambda n: n.get("enabled") == "true")
        mark("precision after one step")
        tap("Restaurar intensidade", scroll=True)
        observation("scene-precision-reset", lambda n: n.get("enabled") == "false")
        mark("precision reset")
        tap("Laboratório")
        tap("Materiais e shaders", scroll=True)
        observation("lab-materials")
        tap("Condições da amostra", scroll=True)
        tap("Fundo", scroll=True)
        tap("Texto rolável")
        tap("Material", scroll=True)
        tap("Vidro difuso")
        observation("figma-material-10:4063")
        mark("frost over text")
        tap("Material", scroll="up")
        tap("Vidro óptico")
        observation("figma-material-10:4081")
        mark("optical over the same text")
        tap("Tema e acessibilidade")
        tap("Reduzir movimento", scroll=True)
        node, _ = video.find("Reduzir movimento", attempts=5)
        if node.get("checked") != "true":
            raise RuntimeError("Reduced motion did not become enabled")
        tap("Concluir")
        observation("figma-material-10:4081")
        mark("optical scene restored with reduced motion")

    name = "library-examples-and-materials"
    video.record(name, journey)
    verify_recording(name)


def run():
    if video.adb("shell","getprop","ro.kernel.qemu")!="1":
        raise RuntimeError("Disposable emulator required")
    video.OUT=Path("captures/library-video")
    video.OUT.mkdir(parents=True,exist_ok=True)
    saved={key:video.adb("shell","settings","get","global",key) for key in video.SCALES}
    report={"entry":"LibraryActivity via the emulator launcher icon","rotation":"separate instrumented gate","checkpoints":[], "freshInstallEvidence":str(Path("captures/library-install/install.txt"))}
    assert install_succeeded(Path("captures/library-install/install.txt").read_text()), "Fresh install gate required"
    try:
        for key in video.SCALES: video.adb("shell","settings","put","global",key,"1.0")
        video.adb("shell","am","force-stop",PKG)
        video.adb("shell","input","keyevent","KEYCODE_WAKEUP")
        video.adb("shell","wm","dismiss-keyguard")
        video.adb("shell", "input", "keyevent", "KEYCODE_HOME")
        origin=time.monotonic()
        def mark(label):
            save_checkpoint(label, report["checkpoints"], "checkpoint", origin)
        def journey(t):
            report["launchToVisibleSearchSeconds"] = launch_library("launch", "library-search")
            mark("clean data library")
            t("Tema e acessibilidade")
            t("Claro",scroll=True)
            t("Concluir")
            t("Buscar componentes")
            video.adb("shell","input","text","chave")
            observation("library-search",lambda n:"chave" in n.get("text","").lower())
            video.adb("shell","input","keyevent","KEYCODE_BACK")
            t("Interruptores")
            observation("library-switch",lambda n:n.get("checked")=="false")
            t("Preferência")
            observation("library-switch",lambda n:n.get("checked")=="true")
            mark("switch on")
            video.adb("shell","input","keyevent","KEYCODE_HOME")
            home=video.hierarchy()
            video.check_foreground_anr(home)
            assert not any(n.get("package")==PKG for n in home.iter("node")), "Home did not interrupt foreground"
            (video.OUT/"interrupted-home.xml").write_text(video.ET.tostring(home,encoding="unicode"))
            launch_library("resume", "library-switch", lambda n: n.get("checked") == "true")
            mark("switch preserved after Home")
            t("Tema e acessibilidade")
            t("Escuro",scroll=True)
            t("Concluir")
            observation("library-switch",lambda n:n.get("checked")=="true")
            mark("dark switch on")
            t("Voltar")
            observation("library-search",lambda n:"chave" in n.get("text","").lower())
            t("Limpar busca")
            t("Buscar componentes")
            video.adb("shell","input","text","G27")
            observation("library-search",lambda n:"g27" in n.get("text","").lower())
            video.adb("shell","input","keyevent","KEYCODE_BACK")
            t("Menus")
            t("Abrir menu de ações")
            t("Copiar referência")
            observation("library-menu-feedback",lambda n:"Copiar referência" in n.get("text",""))
            mark("menu action selected")
            t("Abrir menu de ações")
            video.adb("shell","input","keyevent","KEYCODE_BACK")
            observation("library-detail-G27")
            observation("library-menu-feedback",lambda n:"Copiar referência" in n.get("text",""))
            t("Voltar")
            observation("library-search",lambda n:"g27" in n.get("text","").lower())
            t("Laboratório")
            t("Materiais e shaders",scroll=True)
            observation("lab-materials")
            mark("materials lab")
            video.adb("shell","input","keyevent","KEYCODE_BACK")
            video.find("Movimento e interação",scroll=True)
            mark("returned to laboratory")
        core = "library-clean-data-journey"
        video.record(core, journey)
        verify_recording(core)
        report["corePassed"] = True
        expanded_journey(report)
        report["passed"]=True
    finally:
        errors=[]
        for key,value in saved.items():
            try:
                if value in ("","null"):video.adb("shell","settings","delete","global",key)
                else:video.adb("shell","settings","put","global",key,value)
                if video.adb("shell","settings","get","global",key)!=value:errors.append(key)
            except Exception as exc:errors.append(str(exc))
        video.adb("shell","rm","-f",video.DUMP,check=False)
        report["restorationErrors"]=errors
        (video.OUT/"journey-report.json").write_text(json.dumps(report,indent=2)+"\n")
        if errors:raise RuntimeError(f"Animation settings not restored: {errors}")
if __name__=="__main__":run()
