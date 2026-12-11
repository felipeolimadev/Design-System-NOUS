#!/usr/bin/env python3
"""Record real-time, ADB-driven sample journeys on a disposable emulator.

No Compose test clock, no signing credentials, no network traffic or user data.
Run after screenshot instrumentation. ADB interactions are selected using the
actual Android accessibility hierarchy, not fixed screen coordinates.
"""
import hashlib
import json
import re
import select
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PKG = "com.felipeserver.nous.spatial.sample"
OUT = Path("captures/videos")
OUT.mkdir(parents=True, exist_ok=True)
DUMP = "/sdcard/nous-motion-window.xml"
SCALES = ("window_animation_scale", "transition_animation_scale", "animator_duration_scale")


def adb(*args, timeout=30, check=True):
    return subprocess.run(["adb", *args], capture_output=True, text=True,
                          timeout=timeout, check=check).stdout.strip()


def hierarchy():
    # UIAutomator waits for idle, but each tap is a real Android input event.
    adb("shell", "uiautomator", "dump", DUMP, timeout=20)
    return ET.fromstring(adb("exec-out", "cat", DUMP))


def bounds(node):
    nums = list(map(int, re.findall(r"-?\d+", node.get("bounds", ""))))
    return nums if len(nums) == 4 else [0, 0, 0, 0]


def matching(root, label):
    parents = {child: parent for parent in root.iter() for child in parent}
    for node in root.iter("node"):
        values = [node.get("text", ""), node.get("content-desc", "")]
        if not any(label == v or label in v.splitlines() or v.startswith(label + ",") for v in values):
            continue
        target = node
        while target.get("clickable") != "true" and target in parents and parents[target].tag == "node":
            target = parents[target]
        if target.get("enabled", "true") != "true":
            continue
        x1, y1, x2, y2 = bounds(target)
        if x2 > x1 and y2 > y1:
            return target, ((x1+x2)//2, (y1+y2)//2)
    return None


def find(label, scroll=False):
    last = None
    for attempt in range(7 if scroll else 4):
        try:
            root = hierarchy()
            found = matching(root, label)
            if found:
                return found
            last = "label not in visible accessibility tree"
            if scroll:
                containers = [n for n in root.iter("node") if n.get("scrollable") == "true"]
                if containers:
                    node = max(containers, key=lambda n: (bounds(n)[2]-bounds(n)[0]) * (bounds(n)[3]-bounds(n)[1]))
                    x1, y1, x2, y2 = bounds(node)
                    if y2-y1 > 100:
                        x = (x1+x2)//2
                        adb("shell", "input", "swipe", str(x), str(y1+int((y2-y1)*.80)), str(x), str(y1+int((y2-y1)*.25)), "350")
        except (subprocess.SubprocessError, ET.ParseError) as exc:
            last = str(exc)
        time.sleep(.3)
    raise RuntimeError(f"Cannot find {label!r}: {last}")


def tap(label, scroll=False, events=None, origin=None):
    _, (x, y) = find(label, scroll)
    if events is not None:
        events.append({"action": "tap", "label": label, "hostElapsedSeconds": round(time.monotonic()-origin, 3)})
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(.65)


def enter_demo(label):
    tap("Escolher demonstração")
    tap(label)


def record(name, actions):
    remote = f"/sdcard/nous-motion-{name}.mp4"
    local = OUT / f"{name}.mp4"
    adb("shell", "rm", "-f", remote)
    # exec makes the printed PID the screenrecord process, so stop only our recorder.
    proc = subprocess.Popen(["adb", "shell", f"echo $$; exec screenrecord --size 720x1600 --bit-rate 4000000 --time-limit 150 {remote}"],
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    events = []
    pid = None
    error = None
    origin = time.monotonic()
    try:
        ready, _, _ = select.select([proc.stdout], [], [], 10)
        if not ready:
            raise RuntimeError("screenrecord PID not returned")
        pid = proc.stdout.readline().strip()
        if not pid.isdigit():
            raise RuntimeError("screenrecord did not return numeric PID")
        time.sleep(1.2)
        if proc.poll() is not None:
            raise RuntimeError("screenrecord exited before journey")
        actions(lambda label, scroll=False: tap(label, scroll, events, origin))
        time.sleep(1)
    except Exception as exc:
        error = str(exc)
    finally:
        if pid and pid.isdigit() and proc.poll() is None:
            adb("shell", "kill", "-2", pid, check=False)
        try:
            proc.communicate(timeout=15)
        except subprocess.TimeoutExpired:
            proc.kill()
            proc.communicate()
            error = error or "screenrecord did not stop cleanly"
        try:
            adb("pull", remote, str(local), timeout=45)
            adb("shell", "rm", "-f", remote)
        except subprocess.SubprocessError as exc:
            error = error or str(exc)
    metadata = {"clip": name, "events": events, "error": error,
                "clock": "host monotonic; approximate, not frame-accurate input latency",
                "motion": "real-time native Android input; animation scales 1.0",
                "source": "emulator screenrecord; not physical GPU benchmark"}
    if local.exists():
        try:
            probe = subprocess.run(["ffprobe", "-v", "error", "-show_streams", "-show_format", "-of", "json", str(local)],
                                   check=True, capture_output=True, text=True, timeout=20)
            info = json.loads(probe.stdout)
            stream = next(s for s in info["streams"] if s.get("codec_type") == "video")
            duration = float(info["format"]["duration"])
            if duration <= 0 or not events or duration + 2 < events[-1]["hostElapsedSeconds"]:
                raise RuntimeError("Video ended before recorded actions")
            metadata.update(durationSeconds=duration, width=stream["width"], height=stream["height"],
                            frameRate=stream.get("avg_frame_rate"), sha256=hashlib.sha256(local.read_bytes()).hexdigest())
        except Exception as exc:
            metadata["error"] = error or str(exc)
    else:
        metadata["error"] = error or "Missing MP4"
    (OUT / f"{name}.json").write_text(json.dumps(metadata, indent=2), encoding="utf-8")
    if metadata["error"]:
        raise RuntimeError(f"{name}: {metadata['error']}")
    print(f"Recorded {name}: {metadata['durationSeconds']:.1f}s / {len(events)} real input actions", flush=True)


def main():
    saved = {key: adb("shell", "settings", "get", "global", key) for key in SCALES}
    try:
        for key in SCALES:
            adb("shell", "settings", "put", "global", key, "1.0")
        adb("shell", "am", "force-stop", PKG)
        adb("shell", "pm", "clear", PKG)
        adb("shell", "am", "start", "-W", "-n", PKG + "/.MainActivity")
        find("Interfaces que respiram.")
        # Put the menu in view before starting the short motion clip.
        find("Criar", scroll=True)

        def gallery(t):
            t("Criar")
            find("Nova coleção")
            t("Fechar")
            find("Criar")

        record("gallery-morph", gallery)
        tap("Mais ações")
        tap("Preferências")
        tap("Composição por tarefa (P0)", scroll=True)
        tap("Concluir")
        enter_demo("Orbit")
        tap("Endereço HTTP(S)")
        adb("shell", "input", "text", "https://example.org")
        # A real IME can cover the action; dismiss it only after editing.
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        find("Escolher destino")

        def orbit(t):
            t("Escolher destino")
            find("Encaminhar link")
            t("Navegador padrão", scroll=True)
            t("Tela cheia", scroll=True)
            t("Simular abertura")
            find("Encaminhamento simulado · Navegador padrão · Tela cheia")

        record("orbit-link-sheet", orbit)
        enter_demo("Folio")

        def folio(t):
            t("Ler")
            find("A arte de prestar atenção.")
            t("Voltar à biblioteca")
            find("Ideias reunidas.")

        record("folio-reader", folio)
        enter_demo("Lens")

        def lens(t):
            t("ISO 100 · Ajustar")
            find("Sensibilidade.")
            t("Mais")
            t("Concluir ajuste")
            t("Capturar amostra")
            find("Captura simulada · ISO 110", scroll=True)

        record("lens-instrument", lens)
    finally:
        for key, value in saved.items():
            if value in ("", "null"):
                adb("shell", "settings", "delete", "global", key, check=False)
            else:
                adb("shell", "settings", "put", "global", key, value, check=False)
        adb("shell", "rm", "-f", DUMP, check=False)


if __name__ == "__main__":
    main()
