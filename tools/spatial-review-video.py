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
from spatial_recording_stop import stop_owned_recorder

PKG = "com.felipeserver.nous.spatial.sample"
OUT = Path("captures/videos")
OUT.mkdir(parents=True, exist_ok=True)
DUMP = "/data/local/tmp/nous-motion-window.xml"
SCALES = ("window_animation_scale", "transition_animation_scale", "animator_duration_scale")


def adb(*args, timeout=30, check=True):
    return subprocess.run(["adb", *args], capture_output=True, text=True,
                          timeout=timeout, check=check).stdout.strip()


def hierarchy():
    # The shell can exit successfully while UIAutomator reports a transient
    # failure on stderr, or while exec-out cat returns an error as text.
    failures = []
    for attempt in range(4):
        dump = None
        raw = ""
        try:
            adb("shell", "rm", "-f", DUMP)
            dump = subprocess.run(["adb", "shell", "uiautomator", "dump", DUMP],
                                  capture_output=True, text=True, timeout=12, check=True)
            raw = adb("exec-out", "cat", DUMP, timeout=8)
            root = ET.fromstring(raw)
            if root.tag != "hierarchy" or root.find("node") is None:
                raise ValueError("UIAutomator did not return a hierarchy with nodes")
            return root
        except (subprocess.SubprocessError, ET.ParseError, ValueError) as exc:
            detail = f"{type(exc).__name__}: {exc}"
            if isinstance(exc, (subprocess.CalledProcessError, subprocess.TimeoutExpired)):
                detail += f" stdout={exc.stdout!r} stderr={exc.stderr!r}"
            elif dump is not None:
                detail += f" dump stdout={dump.stdout!r} stderr={dump.stderr!r} xml-prefix={raw[:200]!r}"
            failures.append(detail)
            if attempt < 3:
                time.sleep(.4)
    raise RuntimeError("Android UI hierarchy unavailable after four fresh dumps: " + " | ".join(failures))


def bounds(node):
    nums = list(map(int, re.findall(r"-?\d+", node.get("bounds", ""))))
    return nums if len(nums) == 4 else [0, 0, 0, 0]


def normalized(value):
    return " ".join(value.split()).removeprefix("✓ ")


def matching(root, label):
    label = normalized(label)
    parents = {child: parent for parent in root.iter() for child in parent}
    for node in root.iter("node"):
        if node.get("package") != PKG:
            continue
        raw = [node.get("text", ""), node.get("content-desc", "")]
        values = [normalized(v) for v in raw]
        values += [normalized(line) for v in raw for line in v.splitlines()]
        if not any(label == v or v.startswith(label + ",") for v in values):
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


class ForegroundAnr(RuntimeError):
    """A real Android ANR is a failure, not a missing control to scroll past."""


def check_foreground_anr(root):
    for node in root.iter("node"):
        if node.get("package") != "android":
            continue
        label = " ".join((node.get("text", ""), node.get("content-desc", ""))).lower()
        if ("isn't responding" in label or "is not responding" in label or
                "não está respondendo" in label):
            raise ForegroundAnr(label.strip())


def find(label, scroll=False, attempts=None):
    last = None
    # Search both directions when the initial viewport is unknown.
    for attempt in range(attempts if attempts is not None else (15 if scroll == "both" else 7 if scroll else 4)):
        try:
            root = hierarchy()
            check_foreground_anr(root)
            found = matching(root, label)
            if found:
                return found
            last = "label not in visible accessibility tree"
            if scroll:
                containers = [n for n in root.iter("node")
                              if n.get("scrollable") == "true" and n.get("package") == PKG]
                if containers:
                    node = max(containers, key=lambda n: (bounds(n)[2]-bounds(n)[0]) * (bounds(n)[3]-bounds(n)[1]))
                    x1, y1, x2, y2 = bounds(node)
                    if y2-y1 > 100:
                        x = (x1+x2)//2
                        start, end = (y1+int((y2-y1)*.80), y1+int((y2-y1)*.25))
                        if scroll == "up" or (scroll == "both" and attempt < 7):
                            start, end = end, start
                        adb("shell", "input", "swipe", str(x), str(start), str(x), str(end), "350")
        except ForegroundAnr as exc:
            last = f"Android ANR: {exc}"
            break
        except (subprocess.SubprocessError, ET.ParseError, RuntimeError) as exc:
            last = str(exc)
        time.sleep(.3)
    # Preserve actual foreground diagnostics; never dismiss an ANR dialog.
    (OUT / "last-missing-label.txt").write_text(f"{label}: {last}", encoding="utf-8")
    for name, args in (
        ("last-window.txt", ("shell", "dumpsys", "window", "windows")),
        ("last-activity.txt", ("shell", "dumpsys", "activity", "activities")),
        ("last-hierarchy.xml", ("exec-out", "cat", DUMP)),
        ("last-crashes.txt", ("logcat", "-d", "-s", "AndroidRuntime:E")),
        ("last-anr-events.txt", ("logcat", "-d", "-b", "events", "-s", "am_anr")),
        ("last-anr-activity.txt", ("shell", "dumpsys", "activity", "lastanr")),
        ("last-anr-traces.txt", ("shell", "dumpsys", "dropbox", "--print", "data_app_anr")),
        ("last-cpuinfo.txt", ("shell", "dumpsys", "cpuinfo")),
        ("last-memory.txt", ("shell", "dumpsys", "meminfo", PKG)),
    ):
        try:
            (OUT / name).write_text(adb(*args, check=False), encoding="utf-8")
        except subprocess.SubprocessError:
            pass
    raise RuntimeError(f"Cannot find {label!r}: {last}")


def tap(label, scroll=False, events=None, origin=None, hold_ms=0):
    _, (x, y) = find(label, scroll)
    if events is not None:
        events.append({"action": "hold" if hold_ms else "tap", "label": label,
                       "holdMs": hold_ms, "hostElapsedSeconds": round(time.monotonic()-origin, 3)})
    if hold_ms:
        adb("shell", "input", "swipe", str(x), str(y), str(x), str(y), str(hold_ms))
    else:
        adb("shell", "input", "tap", str(x), str(y))
    time.sleep(.65)


def enter_demo(label):
    tap("Escolher demonstração")
    tap(label)


def selection_is_active(node, label):
    # Android may expose RadioButton selection as checked or selected,
    # or merge the visible checkmark and label into its text.
    for child in node.iter("node"):
        values = [child.get("text", ""), child.get("content-desc", "")]
        for value in values:
            lines = [" ".join(line.split()) for line in value.splitlines()]
            if "✓ " + label in lines:
                return True
        if child is node and (child.get("checked") == "true" or child.get("selected") == "true"):
            return True
    return False


CHOICE_TAGS = {"Todos": "all", "Lidos": "read", "Salvos": "saved"}


def selection_states(root):
    """Read actual tagged radio nodes, never an arbitrary matching text ancestor."""
    states = {}
    for label, key in CHOICE_TAGS.items():
        tag = "p0-living-choice-" + key
        nodes = [n for n in root.iter("node") if n.get("package") == PKG
                 and n.get("resource-id") in (tag, PKG + ":id/" + tag)]
        if len(nodes) != 1:
            raise RuntimeError(f"Expected one accessibility node for {label!r}; found {len(nodes)}")
        node = nodes[0]
        active = selection_is_active(node, label)
        # Android's RadioButton accessibility delegate can omit ACTION_CLICK
        # for the already checked option. Unselected options must remain actionable.
        if node.get("enabled") != "true" or (not active and node.get("clickable") != "true"):
            raise RuntimeError(f"Selection node {label!r} is not actionable")
        states[label] = active
    return states


def assert_selected(label):
    root = hierarchy()
    check_foreground_anr(root)
    # Retain the exact observation even when semantic export or selection fails.
    (OUT / f"selection-{CHOICE_TAGS[label]}-hierarchy.xml").write_text(
        ET.tostring(root, encoding="unicode"), encoding="utf-8")
    states = selection_states(root)
    if states != {choice: choice == label for choice in CHOICE_TAGS}:
        raise RuntimeError(f"Input did not uniquely select {label!r}: {states}")


def prepare_living_variant(index, variant):
    # Fresh task and process for each sample: no inherited navigation,
    # scroll, optical gallery, or input state from product journeys.
    adb("shell", "am", "force-stop", PKG)
    launch = adb("shell", "am", "start", "-W", "-n",
                 PKG + "/.LivingSelectionReviewActivity", "--ei", "variant", str(index))
    (OUT / f"living-selection-{index+1}-launch.txt").write_text(launch, encoding="utf-8")
    if "Status: ok" not in launch:
        raise RuntimeError(f"Living Materials activity launch failed: {launch}")
    find("Seleção por tarefa", attempts=4)
    find(variant, attempts=4)
    assert_selected("Todos")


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
        actions(lambda label, scroll=False, hold_ms=0: tap(label, scroll, events, origin, hold_ms))
        time.sleep(1)
    except Exception as exc:
        error = str(exc)
    finally:
        shutdown, stop_error = stop_owned_recorder(proc, pid)
        error = error or stop_error
        try:
            adb("pull", remote, str(local), timeout=45)
            # A failed shutdown may leave the remote recorder writing. Keep
            # its original file on the disposable AVD; never unlink it mid-write.
            if stop_error is None:
                adb("shell", "rm", "-f", remote)
        except subprocess.SubprocessError as exc:
            error = error or str(exc)
    metadata = {"clip": name, "events": events, "error": error,
                "shutdown": shutdown,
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
        adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
        adb("shell", "wm", "dismiss-keyguard", check=False)
        launch = adb("shell", "am", "start", "-W", "-n", PKG + "/.MainActivity")
        (OUT / "launch.txt").write_text(launch, encoding="utf-8")
        # Allow the sample-owned window to become visible before interacting.
        find("Interfaces que respiram.", attempts=12)
        # Put the menu in view before starting the short motion clip.
        find("Criar", scroll="both")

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
        enter_demo("NOUS Hub")
        find("Abrir modelo", scroll=True)

        def hub(t):
            t("Abrir modelo")
            find("Selecionado")
            t("Limpar seleção")

        record("hub-workspace", hub)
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

        # The normal gallery remains covered by instrumented tests.
        # Record the same actual specimen in a debug-only isolated activity.
        variants = ("A · Imediata", "B · Contínua", "C · Tátil")
        for index, variant in enumerate(variants):
            prepare_living_variant(index, variant)

            def selection(t):
                t("Salvos", hold_ms=300)
                assert_selected("Salvos")
                t("Lidos")
                assert_selected("Lidos")
                t("Todos")
                assert_selected("Todos")

            record(f"living-selection-{index+1}", selection)
    finally:
        for key, value in saved.items():
            if value in ("", "null"):
                adb("shell", "settings", "delete", "global", key, check=False)
            else:
                adb("shell", "settings", "put", "global", key, value, check=False)
        adb("shell", "rm", "-f", DUMP, check=False)


if __name__ == "__main__":
    main()
