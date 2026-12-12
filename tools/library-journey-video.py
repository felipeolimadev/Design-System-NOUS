#!/usr/bin/env python3
"""Real input and screenrecord of the clean-data library candidate.
Explicit entry, not a claim about the current launcher. Rotation is verified
separately by LibraryRotationTest; recording remains in portrait.
"""
import importlib.util
import json
import time
from pathlib import Path

spec=importlib.util.spec_from_file_location("spatial_video",Path(__file__).with_name("spatial-review-video.py"))
video=importlib.util.module_from_spec(spec)
spec.loader.exec_module(video)
PKG=video.PKG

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


def run():
    if video.adb("shell","getprop","ro.kernel.qemu")!="1":
        raise RuntimeError("Disposable emulator required")
    video.OUT=Path("captures/library-video")
    video.OUT.mkdir(parents=True,exist_ok=True)
    saved={key:video.adb("shell","settings","get","global",key) for key in video.SCALES}
    report={"entry":"explicit LibraryActivity; current launcher unchanged","rotation":"separate instrumented gate","checkpoints":[], "freshInstallEvidence":str(Path("captures/library-install/install.txt"))}
    assert install_succeeded(Path("captures/library-install/install.txt").read_text()), "Fresh install gate required"
    try:
        for key in video.SCALES: video.adb("shell","settings","put","global",key,"1.0")
        video.adb("shell","am","force-stop",PKG)
        video.adb("shell","input","keyevent","KEYCODE_WAKEUP")
        video.adb("shell","wm","dismiss-keyguard")
        origin=time.monotonic()
        def mark(label):
            report["checkpoints"].append({"label":label,"elapsedSeconds":round(time.monotonic()-origin,3)})
            (video.OUT/f"checkpoint-{len(report['checkpoints']):02}.xml").write_text(
                video.ET.tostring(video.hierarchy(),encoding="unicode"))
        def launch_library():
            # Match the task-root intent when bringing the app forward after Home.
            return video.adb("shell","am","start","-W","-a","android.intent.action.MAIN",
                "-f","0x10200000","-n",PKG+"/.LibraryActivity")
        def journey(t):
            start=time.monotonic()
            launch=launch_library()
            (video.OUT/"launch.txt").write_text(launch)
            assert "Status: ok" in launch,launch
            observation("library-search")
            report["launchToVisibleSearchSeconds"]=round(time.monotonic()-start,3)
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
            resume=launch_library()
            (video.OUT/"resume.txt").write_text(resume)
            observation("library-switch",lambda n:n.get("checked")=="true")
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
            t("Abrir gravação contínua",scroll=True)
            video.find("NOUS / CATÁLOGO",attempts=8)
            mark("continuous recorder")
            video.adb("shell","input","keyevent","KEYCODE_BACK")
            video.find("Abrir gravação contínua",scroll=True)
            mark("returned to laboratory")
        video.record("library-clean-data-journey",journey)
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
