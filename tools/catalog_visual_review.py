"""Capture a real signed catalog on a disposable emulator. No physical device."""
import contextlib
import json
import math
import statistics
import pathlib
import re
import sys
import subprocess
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

def save_diagnostics(prefix):
    # Independent attempts: a broken accessibility tree must not prevent logcat.
    for suffix, operation in (
        ("screenshot", lambda: ui.capture(prefix)),
        ("logcat.txt", lambda: (ui.out/(prefix+"-logcat.txt")).write_text(ui.adb("logcat","-d","-t","1500"))),
        ("activity.txt", lambda: (ui.out/(prefix+"-activity.txt")).write_text(ui.shell("dumpsys","activity","activities"))),
        ("window.txt", lambda: (ui.out/(prefix+"-window.txt")).write_text(ui.shell("dumpsys","window","windows"))),
    ):
        try:
            operation()
        except Exception as exc:
            print("Diagnostic", suffix, "failed:", exc, flush=True)

def confirmed_launcher_anr(window_dump):
    """Accept only allowlisted launcher ANR, never a catalog/app ANR.
    Some Android dumps omit mCurrentFocus. In that case require exactly one
    visible, unobscured Android-owned ANR window with a drawn surface.
    """
    allowed={"com.android.launcher3","com.google.android.apps.nexuslauncher"}
    focus=re.findall(r"mCurrentFocus=.*Application Not Responding: ([a-zA-Z0-9_.]+)(?:[ }]|$)",window_dump)
    if focus:
        return len(focus)==1 and focus[0] in allowed
    windows=re.split(r"(?m)^  Window #\d+ Window\{",window_dump)[1:]
    anrs=[w for w in windows if "Application Not Responding:" in w.splitlines()[0]]
    if len(anrs)!=1:
        return False
    block=anrs[0]
    match=re.search(r"Application Not Responding: ([a-zA-Z0-9_.]+)\}:",block.splitlines()[0])
    return bool(match and match.group(1) in allowed
        and re.search(r"mOwnerUid=1000\b.*\bpackage=android\b",block)
        and "mObscured=false" in block and "mHasSurface=true" in block
        and "Surface: shown=true" in block and "isOnScreen=true" in block
        and "isVisible=true" in block)

def launch_lab(theme, extra, expected, extra_args=()):
    prefix = theme+"-"+(extra or "catalog")
    ui.shell("am","force-stop",ui.pkg)
    ui.shell("pm","clear",ui.pkg)
    ui.shell("cmd","uimode","night","yes" if theme=="dark" else "no")
    package_path = ui.shell("pm", "path", ui.pkg).strip()
    if not package_path.startswith("package:"):
        raise RuntimeError("Catalog APK is not installed for " + ui.pkg + ": " + package_path)
    def start():
        args = ("--ez",extra,"true") if extra else ()
        result = ui.shell("am","start","-W","-n",ui.activity,*args,*extra_args)
        with (ui.out/(prefix+"-launch.txt")).open("a") as log:
            log.write(result+"\n")
        assert "Error:" not in result, result
    start()
    time.sleep(12)
    retried_home = False
    deadline = time.monotonic()+120
    while time.monotonic()<deadline:
        try:
            tree = ui.tree(timeout=20)
        except RuntimeError:
            continue
        nodes = list(tree.iter("node"))
        if all(any(n.get("package")==ui.pkg and ui.matches(n,label) for n in nodes) for label in expected):
            return
        root = tree.find("node")
        if root is not None and root.get("package")=="com.android.launcher3" and not retried_home:
            # Recover from an explicit start that returned OK but left HOME resumed.
            ui.shell("input","keyevent","4")
            time.sleep(1)
            ui.shell("monkey", "-p", ui.pkg, "-c", "android.intent.category.LAUNCHER", "1")
            time.sleep(3)
            start()
            retried_home = True
            continue
        # Recover only from a positively identified unrelated launcher ANR.
        launcher_anr = any(n.get("package")=="android" and n.get("resource-id")=="android:id/alertTitle"
            and n.get("text") in ("Pixel Launcher isn't responding","Launcher3 isn't responding","Quickstep isn't responding") for n in nodes)
        if launcher_anr:
            focus = ui.shell("dumpsys","window","windows")
            if not confirmed_launcher_anr(focus):
                time.sleep(2)
                continue
            for n in nodes:
                if n.get("package")=="android" and n.get("resource-id")=="android:id/aerr_close":
                    with (ui.out/(prefix+"-launcher-anr.txt")).open("a") as log:
                        log.write(ui.ET.tostring(tree,encoding="unicode")+"\n"+focus+"\n")
                    x1,y1,x2,y2 = map(int,re.findall(r"\d+",n.attrib["bounds"]))
                    ui.shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
                    time.sleep(3)
                    start()  # preserve the lab extra
                    break
            continue
        # Never dismiss an ANR of the catalog itself.
        time.sleep(2)
    raise AssertionError("Lab did not become visible: "+(extra or "catalog"))


def dismiss_search_with_back_action(tap, find_label, label="Back"):
    """Exercise the persistent navigation Back action exactly once while search is open."""
    tap(label)
    assert find_label("Previous") is None and find_label("Next") is None, \
        "Back action did not dismiss SearchBar"

def capture_export(theme):
    launch_lab(theme,"export_lab",("Run baseline","Run candidate"))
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

def capture_invalidation(theme):
    launch_lab(theme,"invalidation_lab",("Run baseline","Run candidate"))
    results={}
    pattern = re.compile(r"Wash updates: (\d+) \| Optical updates: (\d+) \| Wash native: (\d+) \| Optical native: (\d+)")
    for mode in ("baseline","candidate"):
        ui.tap_text("Run "+mode,timeout=60)
        deadline=time.monotonic()+100
        while time.monotonic()<deadline:
            for node in ui.tree().iter("node"):
                if node.get("package") != ui.pkg:
                    continue
                match=pattern.fullmatch(node.get("text",""))
                if match:
                    results[mode]=dict(zip(("wash_updates","optical_updates","wash_native","optical_native"),map(int,match.groups())))
                    break
            if mode in results:
                break
            time.sleep(2)
        assert mode in results, "No completed invalidation measurement: "+mode
        ui.capture(theme+"-invalidation-"+mode)
        (ui.out/(theme+"-invalidation-results.json")).write_text(json.dumps(results,indent=2))
    baseline,candidate=results["baseline"],results["candidate"]
    assert baseline["wash_updates"]>0, "Baseline must observe wash-only recomposition"
    assert candidate["wash_updates"]<baseline["wash_updates"], "No reduction in effect updates"
    assert candidate["wash_native"]<baseline["wash_native"], "No reduction in native effect creation"
    assert baseline["optical_updates"]>=4 and candidate["optical_updates"]>=4, "Optical state changes must still be observed"

def capture_resolution(theme, refractive=False, dispersive=False):
    name = "dispersion" if dispersive else "lens-resolution" if refractive else "resolution"
    launch_lab(theme,"dispersion_lab" if dispersive else "lens_resolution_lab" if refractive else "resolution_lab",("Run 100%","Run 75%","Run 50%","Run 25%"))
    results={}
    pattern=re.compile(r"Scale: (\d+) \| Captures: (\d+) \| Pixels: (\d+) \| Scaled: (\d+) \| Logical: (\d+)(?: \| Lens: (\d+))?(?: \| Dispersion: (\d+))?")
    native_bounds=None
    for percent in (100,75,50,25):
        ui.tap_text("Run "+str(percent)+"%",timeout=60)
        deadline=time.monotonic()+100
        while time.monotonic()<deadline:
            for node in ui.tree().iter("node"):
                if node.get("package") != ui.pkg:
                    continue
                match=pattern.fullmatch(node.get("text",""))
                if match and int(match.group(1))==percent:
                    results[percent]=dict(zip(("captures","pixels","scaled","logical"),map(int,match.groups()[1:5])))
                    if refractive or dispersive:
                        assert match.group(6) is not None, "Missing lens activity metric"
                        results[percent]["lens_uniform_batches"]=int(match.group(6))
                    if dispersive:
                        assert match.group(7) is not None, "Missing dispersion activity metric"
                        results[percent]["dispersion_uniform_batches"]=int(match.group(7))
                    break
            if percent in results:
                break
            time.sleep(2)
        assert percent in results, "No completed resolution measurement: "+str(percent)
        current=results[percent]
        assert current["captures"]>0 and current["pixels"]>0
        if refractive or dispersive:
            assert current["lens_uniform_batches"]>0, "No lens shader updates observed"
        if dispersive:
            assert current["dispersion_uniform_batches"]==current["lens_uniform_batches"], "Dispersion path was not used for every lens update"
        prefix=theme+"-"+name+"-"+str(percent)
        ui.capture(prefix)
        root=ui.ET.parse(ui.out/(prefix+".txt"))
        labels=[n for n in root.iter("node") if n.get("package")==ui.pkg and n.get("text")=="Native text"]
        assert len(labels)==1, "Native foreground not found"
        current["native_text_bounds"]=labels[0].get("bounds")
        if native_bounds is None:
            native_bounds=current["native_text_bounds"]
        assert native_bounds and current["native_text_bounds"]==native_bounds, "Native text bounds changed"
        (ui.out/(theme+"-"+name+"-results.json")).write_text(json.dumps(results,indent=2))
        if percent==100:
            assert current["scaled"]==0 and current["logical"]==0
        else:
            assert current["scaled"]==current["captures"] and current["logical"]>0
            ratio=current["pixels"]/current["logical"]
            assert abs(ratio-(percent/100)**2)<.02, "Unexpected requested layer area ratio"

def capture_material(theme):
    modes=(("Editorial","Editorial"),("Static","Static"),("Frosted","Frosted"),("Refractive","Refractive"),("Opaque fallback","Opaque"))
    launch_lab(theme,"material_lab",tuple("Run "+label for label,_ in modes))
    results={}
    pattern=re.compile(r"Mode: (\w+) \| Capture: (\d+) \| Native: (\d+) \| Lens: (\d+) \| Source: (\d+)")
    for label,key in modes:
        ui.tap_text("Run "+label,timeout=60)
        deadline=time.monotonic()+100
        while time.monotonic()<deadline:
            for node in ui.tree().iter("node"):
                if node.get("package")!=ui.pkg:
                    continue
                match=pattern.fullmatch(node.get("text",""))
                if match and match.group(1)==key:
                    results[key]=dict(zip(("captures","native_effects","lens_updates","source_captures"),map(int,match.groups()[1:])))
                    break
            if key in results:
                break
            time.sleep(2)
        assert key in results,"No completed material measurement: "+key
        ui.capture(theme+"-material-"+key.lower())
        (ui.out/(theme+"-material-results.json")).write_text(json.dumps(results,indent=2))
        current=results[key]
        assert current["source_captures"]>0,"Background source must actually update"
        if key in ("Editorial","Static","Opaque"):
            assert current["captures"]==current["native_effects"]==current["lens_updates"]==0,"Non-optical material installed optical work"
        else:
            assert current["captures"]>0 and current["native_effects"]>0,"Optical material not measured"
            if key=="Frosted":
                assert current["lens_updates"]==0,"Frosted material unexpectedly refracts"
            else:
                assert current["lens_updates"]>0,"Refractive material did not update lens"

def verify_tab_semantics(tree, selected):
    """Compose may export role/action and description on separate virtual nodes.
    Resolve a unique, same-bounds focusable ancestor for each tab label.
    Never count the non-actionable tonal copy as an accessibility target.
    """
    labels=("Read","Notes","Index")
    parents={child:parent for parent in tree.iter("node") for child in parent if child.tag=="node"}
    targets={}
    for label in labels:
        matches=[n for n in tree.iter("node") if n.get("package")==ui.pkg
                 and label in n.get("content-desc","").split(", ")]
        assert len(matches)==1, "Missing or duplicated accessibility label: "+label
        node=matches[0]
        bounds=node.get("bounds")
        while node is not None and node.get("package")==ui.pkg and node.get("bounds")==bounds:
            if node.get("focusable")=="true":
                break
            node=parents.get(node)
        assert node is not None and node.get("package")==ui.pkg and node.get("bounds")==bounds and node.get("focusable")=="true", "Missing focusable tab target: "+label
        assert node.get("enabled")=="true", "Tab unexpectedly disabled: "+label
        assert (node.get("selected")=="true")== (label==selected), "Wrong tab selection: "+label
        if label!=selected:
            assert node.get("clickable")=="true", "Unselected tab must be actionable: "+label
        targets[label]=node
    assert len(set(targets.values()))==3,"Tab action targets must be distinct"
    return targets

def tab_frame_rates(run):
    """Session aggregates per valid identified window frame, not per-control attribution."""
    complete=(run["valid_frames"]>0 and run["missing_identity"]==0
        and run["conflicts"]==0 and run["lost_callbacks"]==0
        and run["canonical_frames"]==run["valid_frames"]
        and run["raw_callbacks"]-run["duplicate_callbacks"]==run["canonical_frames"])
    keys=("captures","native_effects","pixels","record_ns","primary","tonal","capsule")
    return {"complete":complete, "per_valid_window_frame":{
        key:run[key]/run["valid_frames"] for key in keys
    } if complete else None}

def capture_tabs_selection(theme):
    """Functional regression of the unchanged default optical path, not an A/B."""
    launch_lab(theme,"tabs_lab",("Run baseline","Run candidate"))
    states=[]
    for index,label in enumerate(("Read","Notes","Index","Read")):
        if index:
            ui.tap_text(label,timeout=30)
            time.sleep(2)
        prefix=theme+"-tabs-selection-"+str(index)
        ui.capture(prefix)
        verify_tab_semantics(ui.ET.parse(ui.out/(prefix+".txt")),label)
        states.append(label)
        (ui.out/(theme+"-tabs-selection-results.json")).write_text(json.dumps({
            "states":states,"mode":"default optical","performanceMeasured":False
        },indent=2))

def capture_tabs(theme):
    launch_lab(theme,"tabs_lab",("Run baseline","Run candidate"))
    results={"runs":[]}
    pattern=re.compile(r"Mode: (baseline|candidate) \| Captures: (\d+) \| Native: (\d+) \| Source: (\d+)")
    roles=re.compile(r"Primary: (\d+) \| Tonal: (\d+) \| Capsule: (\d+) \| Opaque: (\d+)")
    area=re.compile(r"Pixels: (\d+) \| Record ns: (\d+)")
    frames=re.compile(r"Frames: (\d+) \| Raw: (\d+) \| Duplicate: (\d+) \| Lost: (\d+)")
    identity=re.compile(r"Missing: (\d+) \| Conflicts: (\d+) \| Canonical: (\d+)")
    timing=re.compile(r"P95 us: (-?\d+) \| GPU p50 us: (-?\d+) \| Late: (\d+) \| Eligible: (\d+)")
    # Two counterbalanced pairs per theme, same sequence and warmup.
    for index,mode in enumerate(("baseline","candidate","candidate","baseline"),1):
        ui.tap_text("Run "+mode,timeout=60)
        deadline=time.monotonic()+110
        current=None
        while time.monotonic()<deadline:
            nodes=[n.get("text","") for n in ui.tree().iter("node") if n.get("package")==ui.pkg]
            summary=next((m for text in nodes if (m:=pattern.fullmatch(text)) and m.group(1)==mode),None)
            breakdown=next((m for text in nodes if (m:=roles.fullmatch(text))),None)
            bounds=next((m for text in nodes if (m:=area.fullmatch(text))),None)
            frame=next((m for text in nodes if (m:=frames.fullmatch(text))),None)
            ids=next((m for text in nodes if (m:=identity.fullmatch(text))),None)
            times=next((m for text in nodes if (m:=timing.fullmatch(text))),None)
            if summary and breakdown and bounds and frame and ids and times:
                current=dict(zip(("captures","native_effects","source_captures"),map(int,summary.groups()[1:])))
                current.update(zip(("primary","tonal","capsule","opaque"),map(int,breakdown.groups())))
                current.update(zip(("pixels","record_ns"),map(int,bounds.groups())))
                current.update(zip(("valid_frames","raw_callbacks","duplicate_callbacks","lost_callbacks"),map(int,frame.groups())))
                current.update(zip(("missing_identity","conflicts","canonical_frames"),map(int,ids.groups())))
                current.update(zip(("p95_us","gpu_p50_us","late","eligible"),map(int,times.groups())))
                current.update(tab_frame_rates(current))
                current.update(mode=mode, order=index)
                break
            time.sleep(2)
        assert current is not None, "No completed tab measurement: "+mode
        results["runs"].append(current)
        (ui.out/(theme+"-tabs-results.json")).write_text(json.dumps(results,indent=2))
        prefix=theme+"-tabs-"+str(index)+"-"+mode
        ui.capture(prefix)
        verify_tab_semantics(ui.ET.parse(ui.out/(prefix+".txt")), "Read")
        assert current["source_captures"]>0 and current["primary"]>0 and current["capsule"]>0
        assert current["captures"]==current["primary"]+current["tonal"]+current["capsule"], "Optical source attribution incomplete"
        if mode=="baseline":
            assert current["tonal"]>0 and current["opaque"]==0, "Original tonal optics not observed"
        else:
            assert current["tonal"]==0 and current["opaque"]>0, "Candidate did not skip the secondary optical source"
        ui.tap_text("Notes",timeout=30)
        time.sleep(2)
        tap_prefix=prefix+"-tap"
        ui.capture(tap_prefix)
        verify_tab_semantics(ui.ET.parse(ui.out/(tap_prefix+".txt")), "Notes")
    totals={mode:{key:sum(run[key] for run in results["runs"] if run["mode"]==mode)
        for key in ("captures","native_effects","source_captures","primary","tonal","capsule","opaque","pixels","record_ns")}
        for mode in ("baseline","candidate")}
    results["totals"]=totals
    baseline,candidate=totals["baseline"],totals["candidate"]
    results["performance_passed"]=all(candidate[key]<baseline[key] for key in ("captures","native_effects"))
    results["frame_normalization_complete"]=all(run["complete"] for run in results["runs"])
    if results["frame_normalization_complete"]:
        results["weighted_per_valid_window_frame"]={}
        for mode in ("baseline","candidate"):
            runs=[r for r in results["runs"] if r["mode"]==mode]
            count=sum(r["valid_frames"] for r in runs)
            results["weighted_per_valid_window_frame"][mode]={
                key:sum(r[key] for r in runs)/count
                for key in ("captures","native_effects","pixels","record_ns","primary","tonal","capsule")
            }
    else:
        results["weighted_per_valid_window_frame"]=None
    (ui.out/(theme+"-tabs-results.json")).write_text(json.dumps(results,indent=2))
    return results["performance_passed"]

def morph_video_cadence(frames):
    """Observed presentation timestamps, never inferred from nominal FPS."""
    timestamps = []
    for frame in frames:
        try:
            pts = float(frame["best_effort_timestamp_time"])
            timestamps.append(pts if math.isfinite(pts) else None)
        except (KeyError, TypeError, ValueError):
            timestamps.append(None)
    result = {
        "frameCount": len(frames),
        "presentationTimestampsSeconds": timestamps,
        "missingTimestamps": timestamps.count(None),
        "timingStatus": "insufficient",
        "spanSeconds": None,
        "medianIntervalMs": None,
        "maxIntervalMs": None,
        "nonIncreasingIntervals": None,
        "intervalsOver50ms": None,
        "intervalsOver100ms": None,
        "transitionCoverage": "unverified",
    }
    if len(timestamps) < 2 or result["missingTimestamps"]:
        return result
    intervals = [(b-a)*1000 for a,b in zip(timestamps,timestamps[1:])]
    result["nonIncreasingIntervals"] = sum(d <= 0 for d in intervals)
    if result["nonIncreasingIntervals"]:
        result["timingStatus"] = "non-monotonic"
        return result
    result.update(
        timingStatus="measured",
        spanSeconds=round(timestamps[-1]-timestamps[0],6),
        medianIntervalMs=round(statistics.median(intervals),3),
        maxIntervalMs=round(max(intervals),3),
        intervalsOver50ms=sum(d > 50.000001 for d in intervals),
        intervalsOver100ms=sum(d > 100.000001 for d in intervals),
    )
    return result


def probe_morph_video(path):
    """Preserve evidence even if the decoder is missing or the file is invalid."""
    try:
        raw = subprocess.check_output([
            "ffprobe", "-v", "error", "-select_streams", "v:0",
            "-show_frames", "-show_entries", "frame=best_effort_timestamp_time",
            "-of", "json", str(path)
        ], stderr=subprocess.STDOUT, timeout=30)
        frames = json.loads(raw).get("frames", [])
        return morph_video_cadence(frames)
    except (OSError, subprocess.SubprocessError, ValueError, TypeError, AttributeError):
        return {"timingStatus": "probe-unavailable-or-failed",
                "transitionCoverage": "unverified"}


def record_morph_action(prefix, action):
    """Record an emulator-only motion specimen; video is not frame telemetry."""
    remote = "/sdcard/nous-morph-review.mp4"
    ui.shell("rm", "-f", remote)
    started = time.monotonic()
    with (ui.out/(prefix+"-record.txt")).open("w") as log:
        process = subprocess.Popen(["adb", "shell", "screenrecord", "--size", "540x1200",
            "--bit-rate", "4000000", "--time-limit", "5", remote], stdout=log, stderr=log)
        try:
            time.sleep(1)
            assert process.poll() is None, "Screen recorder exited before the action"
            begin = time.monotonic()
            action()
            end = time.monotonic()
            assert process.wait(timeout=15) == 0, "Screen recorder failed"
            ui.adb("pull", remote, str(ui.out/(prefix+".mp4")))
            assert (ui.out/(prefix+".mp4")).stat().st_size > 0
            (ui.out/(prefix+"-cadence.json")).write_text(json.dumps(
                probe_morph_video(ui.out/(prefix+".mp4")), indent=2, allow_nan=False))
            (ui.out/(prefix+"-timing.json")).write_text(json.dumps({
                "commandStartSeconds":begin-started,"commandEndSeconds":end-started,
                "recordingResolution":"540x1200","recordingLimitSeconds":5,
                "note":"Host command offsets, not video frame timestamps"},indent=2))
        finally:
            if process.poll() is None:
                process.terminate()
                process.wait(timeout=5)
            ui.shell("rm","-f",remote)


def capture_morph(theme, reduced=False, interaction=False, character=None, video=False):
    name="morph-interaction" if interaction else "reduced-morph" if reduced else "morph"
    extra="reduced_morph_lab" if reduced else "morph_lab"
    expected=("Morph lifecycle lab","Open morph") + (("Motion: Reduced",) if reduced else ())
    if character is not None:
        name += "-" + character.lower() + ("-reduced" if reduced else "")
        expected += ("Character: Legacy",)
    launch_lab(theme,extra,expected)
    if character == "Precise":
        ui.tap_text("Character: Legacy")
        assert ui.find_label("Character: Precise") is not None
    def action(label, phase):
        if not video:
            ui.tap_text(label)
            return
        node = ui.find_label(label)
        assert node is not None, "Missing motion control: "+label
        x1,y1,x2,y2 = map(int,re.findall(r"\d+",node.attrib["bounds"]))
        assert x2>x1 and y2>y1
        record_morph_action(theme+"-"+name+"-"+phase,
            lambda: ui.shell("input","tap",str((x1+x2)//2),str((y1+y2)//2)))
    ui.capture(theme+"-"+name+"-idle")
    def closed(expected):
        deadline=time.monotonic()+45
        while time.monotonic()<deadline:
            nodes=list(ui.tree().iter("node"))
            if any(n.get("package")==ui.pkg and n.get("text")==expected for n in nodes):
                time.sleep(2)  # catch late disposal and duplicated callbacks
                assert ui.find_label(expected) is not None,"Completion changed after disposal"
                assert ui.find_label("Apply action") is None,"Menu still exposed after close"
                return
            time.sleep(1)
        raise AssertionError("Expected lifecycle state: "+expected)
    action("Open morph","opening")
    time.sleep(2)
    assert ui.find_label("Apply action") is not None
    ui.capture(theme+"-"+name+"-open")
    if interaction:
        ui.tap_text("Switch action",timeout=45)
        assert ui.find_label("Apply action") is not None,"Switch unexpectedly closed menu"
        ui.capture(theme+"-"+name+"-switch")
    if video:
        record_morph_action(theme+"-"+name+"-closing", lambda: ui.shell("input","keyevent","4"))
    else:
        ui.shell("input","keyevent","4")
    closed("Gone: 1 | Actions: 0")
    if interaction:
        assert ui.find_label("Switches: 1") is not None,"Switch did not run exactly once"
    ui.capture(theme+"-"+name+"-dismissed")
    ui.tap_text("Open morph")
    time.sleep(2)
    action("Apply action","selection")
    closed("Gone: 2 | Actions: 1")
    ui.capture(theme+"-"+name+"-action")
    action("Interrupt opening","interruption")
    closed("Gone: 3 | Actions: 1")
    if interaction:
        assert ui.find_label("Switches: 1") is not None,"Unexpected switch action after closing"
    ui.capture(theme+"-"+name+"-interrupted")


def capture_morph_characters(theme):
    for character in ("Legacy", "Precise"):
        capture_morph(theme, interaction=True, character=character, video=True)
    capture_morph(theme, reduced=True, interaction=True, character="Precise")
    (ui.out/(theme+"-morph-character-result.json")).write_text(json.dumps({
        "characters":["Legacy","Precise"],"reducedPrecise":True,
        "lifecycleChecks":True,"videoReview":"pending",
        "cadenceReports":"per-video *-cadence.json; transition coverage unverified",
        "environment":"Android emulator, recording is not physical performance evidence"},indent=2))

def capture_deadline(theme):
    launch_lab(theme,"deadline_lab",("Deadline quality lab","Level: Full"))
    ui.capture(theme+"-deadline-quality")
    ui.tap_text("Performance")
    assert ui.find_label("Level: Economy") is not None, "Performance must use Economy"
    ui.capture(theme+"-deadline-performance")
    ui.tap_text("Adaptive")
    ui.shell("input","swipe","520","1750","520","750","350")
    time.sleep(3)
    ui.capture(theme+"-deadline-adaptive")
    ui.tap_text("Quality")
    assert ui.find_label("Level: Full") is not None, "Quality must restore Full"
    ui.capture(theme+"-deadline-restored")
    # Adaptive level is intentionally not asserted: it depends on real motion and deadlines.

PROFILE_NAMES = ("Hub", "Orbit", "Lens", "Folio", "Updates")
PROFILE_MEASUREMENT = re.compile(
    r"^(Hub|Orbit|Lens|Folio|Updates) row: (\d+)dp \| field: (\d+)dp \| hit target: (\d+)dp$"
)


def parse_profile_measurement(text):
    match = PROFILE_MEASUREMENT.fullmatch(text or "")
    if not match:
        return None
    return {
        "profile": match.group(1),
        "row_dp": int(match.group(2)),
        "field_dp": int(match.group(3)),
        "hit_target_dp": int(match.group(4)),
    }


def node_bounds(node):
    values = re.findall(r"-?\d+", node.get("bounds", ""))
    if len(values) != 4:
        return None
    return tuple(map(int, values))


def visible_on_screen(node, width, height, margin=120):
    bounds = node_bounds(node)
    if bounds is None:
        return False
    x1, y1, x2, y2 = bounds
    return x1 >= 0 and y1 >= margin and x2 <= width and y2 <= height - margin and x2 > x1 and y2 > y1


def validate_profile_heights(profile_heights):
    assert set(profile_heights) == set(PROFILE_NAMES), "Missing profile layout measurements"
    assert all(m["row_dp"] >= 48 and m["field_dp"] >= 48 and m["hit_target_dp"] == 48
               for m in profile_heights.values()), "Profile interaction geometry is below the shared 48dp contract"
    assert len({m["row_dp"] for m in profile_heights.values()}) == 1 \
        and len({m["field_dp"] for m in profile_heights.values()}) == 1, \
        "Product profiles changed shared component geometry"
    return True


def select_profile(name):
    ui.tap_text(name)
    time.sleep(1.5)
    size = re.search(r"(?:Physical|Override) size:\s*(\d+)x(\d+)", ui.shell("wm", "size"))
    assert size, "Unable to read emulator display size"
    width, height = int(size.group(1)), int(size.group(2))
    for _ in range(3):
        tree = ui.tree()
        node = next((n for n in tree.iter("node") if n.get("package") == ui.pkg
                     and (metrics := parse_profile_measurement(n.get("text", "")))
                     and metrics["profile"] == name), None)
        if node is not None and visible_on_screen(node, width, height):
            return tree, parse_profile_measurement(node.get("text", ""))
        ui.shell("input", "swipe", "520", "1850", "520", "650", "350")
        time.sleep(1)
    raise AssertionError("Profile specimen measurement is not visible: " + name)

def capture_theme(theme):
    launch_lab(theme,"theme_lab",("Theme foundation",)+PROFILE_NAMES)
    for name in PROFILE_NAMES:
        select_profile(name)
        ui.capture(theme+"-profile-"+name.lower())
    ui.capture(theme+"-theme-foundation")


def capture_spacing(theme):
    launch_lab(theme,"theme_lab",("Theme foundation",)+PROFILE_NAMES)
    profile_heights = {}
    for name in PROFILE_NAMES:
        tree, metrics = select_profile(name)
        assert metrics is not None, "Missing profile measurement: " + name
        profile_heights[name] = metrics
        ui.capture(theme+"-profile-spacing-"+name.lower())
    validate_profile_heights(profile_heights)

    # Preserve the legacy adapter comparison: opt-in scopes may vary spacing, but never below 48dp.
    heights={}
    pattern=re.compile(r"(Editorial|Spatial) row: (\d+) px \| field: (\d+) px")
    for _ in range(7):
        for node in ui.tree().iter("node"):
            if node.get("package")!=ui.pkg:
                continue
            match=pattern.fullmatch(node.get("text",""))
            if match:
                row, field = int(match.group(2)), int(match.group(3))
                if row > 0 and field > 0:
                    heights[match.group(1)]={"row":row,"field":field}
        if len(heights)==2:
            break
        ui.shell("input","swipe","520","1850","520","850","400")
        time.sleep(2)
    (ui.out/(theme+"-spacing-results.json")).write_text(json.dumps({"profiles":profile_heights,"legacy":heights},indent=2))
    assert set(heights)=={"Editorial","Spatial"}, "Missing legacy measured layout"
    assert all(heights[name][key] >= 132 for name in heights for key in ("row", "field")), "Legacy minimum touch target not met"
    assert all(heights["Spatial"][key]>heights["Editorial"][key] for key in ("row","field")), \
        "Legacy spacing scopes did not produce distinct layout"
    ui.capture(theme+"-spacing-measured")

def selection_accessible_node(tree, label, class_name):
    matches=[n for n in tree.iter("node") if n.get("package")==ui.pkg and n.get("class")==class_name
             and any(child.get("package")==ui.pkg and ui.matches(child,label) for child in n.iter("node"))]
    assert len(matches)==1, "Expected one accessible "+class_name+" for "+label
    return matches[0]

def radio_state_owner(tree,label):
    """Android can export the role and label as siblings inside the real target.
    Require one label, one associated RadioButton and an explicit state owner.
    The split case permits a larger touch target, but not arbitrary ancestors.
    """
    nodes=[n for n in tree.iter("node") if n.get("package")==ui.pkg]
    labels=[n for n in nodes if ui.matches(n,label)]
    assert len(labels)==1, "Missing or duplicated radio label: "+label
    desc=labels[0]
    radios=[n for n in nodes if n.get("class")=="android.widget.RadioButton"
            and desc in list(n.iter("node"))]
    if radios:
        assert len(radios)==1, "Ambiguous radio role: "+label
        owner=radios[0]
    else:
        parents={child:parent for parent in nodes for child in parent if child in nodes}
        owner=parents.get(desc)
        assert owner is not None and owner.get("focusable")=="true", "No focusable radio owner: "+label
        bounds=desc.get("bounds")
        roles=[n for n in owner if n.get("package")==ui.pkg
            and n.get("class")=="android.widget.RadioButton" and n.get("bounds")==bounds]
        assert bounds and len(roles)==1, "Missing unique co-located radio role: "+label
        def rect(n):
            nums=re.findall(r"-?\d+",n.get("bounds",""))
            assert len(nums)==4, "Invalid radio bounds"
            return tuple(map(int,nums))
        a,b,c,d=rect(owner)
        x,y,z,w=rect(desc)
        assert a<=x<z<=c and b<=y<w<=d, "Radio label outside touch target"
    assert owner.get("enabled","true")=="true", "Disabled radio: "+label
    assert owner.get("checkable")=="true" or owner.get("selected")=="true", "Missing explicit radio state: "+label
    return owner

def verify_radio_state(tree,label,selected):
    radio=radio_state_owner(tree,label)
    # Android maps Compose selected to checked for radio roles on some versions.
    actual=radio.get("selected")=="true" or (radio.get("checkable")=="true" and radio.get("checked")=="true")
    assert actual==selected, "Wrong radio selection: "+label

def capture_selection(theme, accessibility=False):
    launch_lab(theme,"selection_lab",("Selection colors lab","Editorial toggle","Spatial toggle"))
    def state(label):
        deadline=time.monotonic()+30
        while time.monotonic()<deadline:
            if ui.find_label(label) is not None:
                return
            time.sleep(1)
        raise AssertionError("Selection state missing: "+label)
    state("Editorial toggle: On | Choice: On | Value: 65")
    state("Spatial toggle: On | Choice: On | Value: 65")
    prefix=theme+"-selection-accessible" if accessibility else theme+"-selection"
    ui.capture(prefix+"-on")
    if accessibility:
        tree=ui.ET.parse(ui.out/(prefix+"-on.txt"))
        verify_radio_state(tree,"Editorial choice",True)
        verify_radio_state(tree,"Spatial choice",True)
        selection_accessible_node(tree,"Editorial adjustment","android.widget.SeekBar")
        selection_accessible_node(tree,"Spatial adjustment","android.widget.SeekBar")
    ui.tap_text("Editorial toggle")
    state("Editorial toggle: Off | Choice: On | Value: 65")
    state("Spatial toggle: On | Choice: On | Value: 65")
    ui.tap_text("Spatial choice")
    state("Spatial toggle: On | Choice: Off | Value: 65")
    state("Editorial toggle: Off | Choice: On | Value: 65")
    ui.capture(prefix+"-independent")
    if accessibility:
        tree=ui.ET.parse(ui.out/(prefix+"-independent.txt"))
        verify_radio_state(tree,"Editorial choice",True)
        verify_radio_state(tree,"Spatial choice",False)
        slider=selection_accessible_node(tree,"Editorial adjustment","android.widget.SeekBar")
        x1,y1,x2,y2=map(int,re.findall(r"\d+",slider.get("bounds")))
        y=(y1+y2)//2
        assert x2>x1 and y2>y1,"Invalid slider bounds"
        ui.shell("input","swipe",str(round(x1+(x2-x1)*.65)),str(y),
                 str(round(x1+(x2-x1)*.35)),str(y),"700")
        time.sleep(3)
        tree=ui.tree()
        states=[re.fullmatch(r"Editorial toggle: Off \| Choice: On \| Value: (\d+)",n.get("text",""))
                for n in tree.iter("node") if n.get("package")==ui.pkg]
        values=[int(m.group(1)) for m in states if m]
        assert len(values)==1 and 15<=values[0]<=50, "Slider did not respond to drag: "+str(values)
        state("Spatial toggle: On | Choice: Off | Value: 65")
        ui.capture(prefix+"-drag")

def has_keyboard_focus(tree, label):
    return any(node.get("package")==ui.pkg and node.get("focused")=="true"
        and any(child.get("package")==ui.pkg and ui.matches(child,label) for child in node.iter("node"))
        for node in tree.iter("node"))

def keyboard_activate(label, max_tabs=18):
    """Enter non-touch mode and traverse real focus targets, never simulate a successful focus."""
    for _ in range(max_tabs+1):
        if has_keyboard_focus(ui.tree(), label):
            ui.shell("input","keyevent","KEYCODE_ENTER")
            time.sleep(2)
            return
        ui.shell("input","keyevent","KEYCODE_TAB")
        time.sleep(.4)
    raise AssertionError("Keyboard could not reach "+label)

def capture_selection_keyboard(theme):
    launch_lab(theme,"selection_lab",("Selection colors lab","Editorial adjustment","Spatial adjustment"))
    initial="Spatial toggle: On | Choice: On | Value: 65"
    def assert_value(value):
        assert ui.find_label(f"Editorial toggle: On | Choice: On | Value: {value}") is not None, "Unexpected keyboard value"
        assert ui.find_label(initial) is not None, "Keyboard adjustment changed other scope"
        assert has_keyboard_focus(ui.tree(),"Editorial adjustment"), "Slider lost keyboard focus"
    for _ in range(19):
        if has_keyboard_focus(ui.tree(),"Editorial adjustment"):
            break
        ui.shell("input","keyevent","KEYCODE_TAB")
        time.sleep(.4)
    else:
        raise AssertionError("Keyboard could not reach slider")
    assert_value(65)
    ui.capture(theme+"-slider-keyboard-focus")
    for key,value in (("KEYCODE_DPAD_RIGHT",70),("KEYCODE_DPAD_UP",75),
                      ("KEYCODE_DPAD_LEFT",70),("KEYCODE_DPAD_DOWN",65)):
        ui.shell("input","keyevent",key)
        time.sleep(2)
        assert_value(value)
        ui.capture(theme+"-slider-keyboard-"+key.lower().replace("keycode_dpad_",""))

def capture_toggle_keyboard(theme):
    launch_lab(theme,"selection_lab",("Selection colors lab","Editorial toggle","Spatial toggle"))
    def assert_state(value, focused=True):
        assert ui.find_label(f"Editorial toggle: {value} | Choice: On | Value: 65") is not None, "Unexpected switch state"
        assert ui.find_label("Spatial toggle: On | Choice: On | Value: 65") is not None, "Switch changed other scope"
        if focused:
            assert has_keyboard_focus(ui.tree(),"Editorial toggle"), "Switch lost focus"
        nodes=[n for n in ui.tree().iter("node") if n.get("package")==ui.pkg]
        label=next((n for n in nodes if ui.matches(n,"Editorial toggle")),None)
        assert label is not None, "Missing switch label"
        # State can be on the label or on its focused ancestor.
        owners=[n for n in nodes if n.get("checkable")=="true" and label in list(n.iter("node"))]
        assert len(owners)==1 and (owners[0].get("checked")=="true")== (value=="On"), "Switch checked state differs"
    for _ in range(19):
        if has_keyboard_focus(ui.tree(),"Editorial toggle"):
            break
        ui.shell("input","keyevent","KEYCODE_TAB")
        time.sleep(.4)
    else:
        raise AssertionError("Keyboard could not reach switch")
    assert_state("On")
    ui.capture(theme+"-toggle-keyboard-focus")
    for key,value in (("KEYCODE_ENTER","Off"),("KEYCODE_SPACE","On"),("KEYCODE_DPAD_CENTER","Off")):
        ui.shell("input","keyevent",key)
        time.sleep(2)
        assert_state(value)
        ui.capture(theme+"-toggle-keyboard-"+key.lower().replace("keycode_",""))
    ui.tap_text("Editorial toggle")
    time.sleep(2)
    assert_state("On",focused=False)
    ui.capture(theme+"-toggle-keyboard-touch")

def toggle_drag_coordinates(tree, label, checked):
    """Derive swipe from the labeled switch's actual bounds, not screen coordinates.
    This fixture uses LTR and the legacy 64dp track / 40dp thumb geometry.
    """
    matches=[n for n in tree.iter("node") if n.get("package")==ui.pkg and ui.matches(n,label)]
    assert len(matches)==1, "Missing or ambiguous switch label: "+label
    node=matches[0]
    nums=re.findall(r"-?\d+",node.get("bounds",""))
    assert len(nums)==4, "Invalid switch bounds"
    x1,y1,x2,y2=map(int,nums)
    assert x2-x1>=64 and y2>y1, "Invalid switch extent"
    # 2dp padding + 20dp thumb radius = 22/64; checked adds 20dp.
    off=x1+round((x2-x1)*22/64)
    on=x1+round((x2-x1)*42/64)
    y=(y1+y2)//2
    # Travel slightly beyond the opposite centre to tolerate touch slop.
    destination=x1+round((x2-x1)*(.20 if checked else .80))
    return (on if checked else off,y,destination,y)

def capture_toggle_drag(theme, trace=False):
    if trace:
        ui.adb("logcat","-c")
    launch_lab(theme,"selection_lab",("Selection colors lab","Editorial toggle","Spatial toggle"),
        extra_args=("--ez","selection_trace","true") if trace else ())
    def save_trace():
        if trace:
            (ui.out/(theme+"-toggle-events.txt")).write_text(
                ui.adb("logcat","-d","-s","NousToggleTrace:I","*:S"))
    def verify(checked):
        value="On" if checked else "Off"
        tree=ui.tree()
        assert any(n.get("package")==ui.pkg and n.get("text")==f"Editorial toggle: {value} | Choice: On | Value: 65"
            for n in tree.iter("node")), "Unexpected editorial state after drag"
        assert any(n.get("package")==ui.pkg and n.get("text")=="Spatial toggle: On | Choice: On | Value: 65"
            for n in tree.iter("node")), "Drag changed other scope"
        labels=[n for n in tree.iter("node") if n.get("package")==ui.pkg and ui.matches(n,"Editorial toggle")]
        assert len(labels)==1, "Missing unique switch label"
        owners=[n for n in tree.iter("node") if n.get("package")==ui.pkg and n.get("checkable")=="true"
                and labels[0] in list(n.iter("node"))]
        assert len(owners)==1 and (owners[0].get("checked")=="true")==checked, "Checked state differs"
        return tree
    tree=verify(True)
    ui.capture(theme+"-toggle-drag-on")
    for checked in (True,False):
        coords=toggle_drag_coordinates(tree,"Editorial toggle",checked)
        if trace:
            with (ui.out/(theme+"-toggle-command.txt")).open("a") as log:
                log.write(f"checked={checked} coords={coords} duration_ms=850\n")
        ui.shell("input","swipe",*(str(v) for v in coords),"850")
        time.sleep(3)
        save_trace()
        tree=verify(not checked)
        ui.capture(theme+"-toggle-drag-"+("off" if checked else "restored"))
    ui.tap_text("Editorial toggle")
    save_trace()
    verify(False)
    ui.capture(theme+"-toggle-drag-tap")

def capture_feedback(theme):
    launch_lab(theme,"feedback_lab",("Feedback colors lab","Focus editorial","Focus spatial"))
    for target in ("Editorial","Spatial"):
        keyboard_activate("Focus "+target.lower())
        assert ui.find_label("Focus: "+target+" | Actions: 0") is not None, "Programmatic focus did not reach target"
        prefix=theme+"-feedback-"+target.lower()
        ui.capture(prefix)
        tree=ui.ET.parse(ui.out/(prefix+".txt"))
        assert has_keyboard_focus(tree,target+" library"), "Wrong focused row in actual Android hierarchy"
    # Activate the focused row without switching back to touch mode.
    assert has_keyboard_focus(ui.tree(),"Spatial library"), "Focus lost before activation"
    ui.shell("input","keyevent","KEYCODE_ENTER")
    time.sleep(2)
    assert any(re.fullmatch(r"Focus: (None|Spatial) \| Actions: 1",node.get("text",""))
               for node in ui.tree().iter("node") if node.get("package")==ui.pkg), "Row did not activate once"
    ui.capture(theme+"-feedback-action")

def verify_disabled_action(tree, label):
    nodes=[n for n in tree.iter("node") if n.get("package")==ui.pkg]
    matching=[n for n in nodes if ui.matches(n,label)]
    assert matching, "Missing disabled action label"
    # Android may split role and content description into sibling nodes with
    # identical bounds. Resolve the full button, not just the text glyph.
    bounds={n.get("bounds") for n in matching}
    buttons=[n for n in nodes if n.get("class")=="android.widget.Button"
             and n.get("bounds") in bounds]
    assert len(buttons)==1, "Expected one role-bearing disabled action"
    button=buttons[0]
    parents={child:parent for parent in tree.iter() for child in parent}
    owner=button
    # In an unmerged Android hierarchy, Compose can expose a role-only
    # virtual leaf and a description-only sibling, while the real node
    # owns disabled(). Only accept that exact colocated structure.
    parent=parents.get(button)
    if (parent is not None and parent.get("package")==ui.pkg
        and parent.get("bounds")==button.get("bounds")
        and not list(button) and not any(ui.labels(button))
        and any(n in matching and n.get("bounds")==button.get("bounds")
                for n in parent if n is not button)):
        owner=parent
    assert owner.get("enabled")=="false", "Disabled action owner exported as enabled"
    for node in owner.iter("node"):
        assert node.get("clickable")=="false", "Disabled action still clickable"
        assert node.get("focused")=="false", "Disabled action owns keyboard focus"
        assert node.get("focusable")=="false", "Disabled action accepts keyboard focus"
    return {**{k:owner.get(k) for k in ("enabled","clickable","focusable","focused","bounds")},
            "class":button.get("class"),"ownerClass":owner.get("class"),
            "roleNodeEnabled":button.get("enabled")}

def capture_text_action(theme):
    """Regression: disabled role, no activation or focus in both materials."""
    launch_lab(theme,"text_action_lab",("Text action lab","Mode: Optical","Unavailable action"))
    results={}
    for index,mode in enumerate(("Optical","Clean")):
        if index:
            ui.tap_text("Change material")
            assert ui.find_label("Mode: "+mode) is not None
        prefix=theme+"-text-action-"+mode.lower()
        expected=f"Saved: {index} | Cancelled: {index} | Blocked: 0"
        assert ui.find_label(expected) is not None
        ui.capture(prefix+"-initial")
        tree=ui.ET.parse(ui.out/(prefix+"-initial.txt"))
        nodes=[n for n in tree.iter("node") if n.get("package")==ui.pkg and ui.matches(n,"Unavailable action")]
        assert nodes, "Missing unavailable action label"
        results[mode]={"nodes":[{k:n.get(k) for k in ("class","enabled","clickable","focusable","focused","bounds")} for n in nodes]}
        results[mode]["disabledButton"]=verify_disabled_action(tree,"Unavailable action")
        ui.tap_text("Unavailable action")
        assert ui.find_label(expected) is not None, "Disabled pointer invoked callback"
        ui.tap_text("Save action")
        ui.tap_text("Cancel action")
        expected=f"Saved: {index+1} | Cancelled: {index+1} | Blocked: 0"
        assert ui.find_label(expected) is not None, "Enabled action did not execute exactly once"
        ui.tap_text("Focus unavailable")
        time.sleep(1)
        ui.capture(prefix+"-focus")
        results[mode]["requestedFocusReached"]=ui.find_label("Unavailable focus: Yes") is not None
        assert not results[mode]["requestedFocusReached"], "Disabled focus request succeeded"
        ui.shell("input","keyevent","KEYCODE_ENTER")
        time.sleep(2)
        assert ui.find_label(expected) is not None, "Disabled keyboard invoked callback"
        ui.capture(prefix+"-after")
        results[mode]["callbacksBlocked"]=True
        (ui.out/(theme+"-text-action-results.json")).write_text(json.dumps(results,indent=2))

def catalog_row_target(tree, label):
    """Find the unique enabled clickable owner of a catalogue label.
    Compose can expose the label as a separate, non-clickable child.
    """
    parents = {child: node for node in tree.iter() for child in node}
    targets = set()
    for node in tree.iter("node"):
        if node.get("package") != ui.pkg or not ui.matches(node, label):
            continue
        owner = node
        while owner is not None and owner.get("package") == ui.pkg:
            if owner.get("enabled") == "false":
                break
            if owner.get("clickable") == "true":
                targets.add(owner)
                break
            owner = parents.get(owner)
    if not targets:
        return None
    assert len(targets) == 1, "Ambiguous clickable catalogue row: " + label
    owner = next(iter(targets))
    x1,y1,x2,y2 = map(int,re.findall(r"\d+",owner.get("bounds","")))
    assert x2 > x1 and y2 > y1, "Empty row bounds: " + label
    return (x1,y1,x2,y2)


def open_catalog_row(label, destination, origin):
    """Tap a real clickable owner and wait for a distinct destination.
    A single retry is allowed only if the original route is still visible;
    preserve the first attempt in logs instead of treating it as a pass.
    """
    for attempt in range(2):
        for _ in range(7):
            bounds = catalog_row_target(ui.tree(), label)
            if bounds is not None:
                break
            ui.shell("input","swipe","520","1850","520","650","400")
            time.sleep(2)
        else:
            raise AssertionError("Missing clickable catalogue row: " + label)
        x1,y1,x2,y2 = bounds
        print("Catalogue row",label,"attempt",attempt+1,"bounds",bounds,flush=True)
        ui.shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
        deadline = time.monotonic()+20
        while time.monotonic() < deadline:
            tree = ui.tree()
            visible = {marker: any(n.get("package")==ui.pkg and ui.matches(n,marker)
                for n in tree.iter("node")) for marker in (destination,origin)}
            if visible[destination] and not visible[origin]:
                return
            time.sleep(1)
        assert visible[origin] and not visible[destination], "Unexpected route after " + label
        print("Catalogue tap did not navigate on attempt",attempt+1,flush=True)
    raise AssertionError("Catalogue row failed to open: " + label)


def capture_catalog_directory(theme):
    launch_lab(theme,None,("DESIGN SYSTEM","Component catalogue","Controls"))
    refined_counts = {}

    def refined_count():
        return sum(
            1 for node in ui.tree().iter("node")
            if node.get("package") == ui.pkg and node.get("text") == "Refined"
        )

    def open_family(title, detail, expected, stage):
        open_catalog_row(title,detail,"Component catalogue")
        assert ui.find_label("Components") is not None
        actual = refined_count()
        assert actual == expected, (
            title + " Refined count mismatch: expected " + str(expected)
            + ", got " + str(actual)
        )
        refined_counts[title] = actual
        ui.capture(theme+"-catalog-"+stage+"-index")

    def open_refined(title, detail, stage):
        open_catalog_row(title,detail,"Components")
        assert refined_count() == 1, title + " specimen is missing its Refined mark"
        ui.capture(theme+"-catalog-"+stage)
        ui.shell("input","keyevent","KEYCODE_BACK")
        time.sleep(2)
        assert ui.find_label("Components") is not None, "Back did not restore Components"

    ui.capture(theme+"-catalog-index")
    assert refined_count() == 1, "Top-level index must retain only its single global Refined status"

    open_family("Controls","Components",6,"controls")
    open_refined("Buttons","Neutral","buttons")
    open_refined("Rows","Structured list row","rows")
    ui.shell("input","keyevent","KEYCODE_BACK")
    time.sleep(2)
    assert ui.find_label("Component catalogue") is not None

    open_family("Cards","Content, collections and empty states",7,"cards")
    open_refined("Empty state","Illustrated empty hero","empty")
    open_refined("Mascot","Illustrated character","mascot")
    ui.shell("input","keyevent","KEYCODE_BACK")
    time.sleep(2)
    assert ui.find_label("Component catalogue") is not None

    open_family("Bars","Navigation and contextual actions",4,"bars")
    open_refined("Top bar & search","GlassTopBar and SearchBar","topbar")
    open_refined("Quick toolbar","QuickToolbar actions","quick-toolbar")
    open_refined("Sub toolbar","SubToolbar and selection","sub-toolbar")
    open_refined("Create dock","Floating cascading fan","dock")
    ui.shell("input","keyevent","KEYCODE_BACK")
    time.sleep(2)
    assert ui.find_label("Component catalogue") is not None

    ui.tap_text("Find components or labs",timeout=45)
    ui.shell("input","text","GlassSlider")
    time.sleep(2)
    assert ui.find_label("Selection") is not None
    ui.shell("input","keyevent","KEYCODE_BACK")
    ui.capture(theme+"-catalog-search")
    open_catalog_row("Selection","Toggle","Search results")
    assert refined_count() == 1, "Search result lost Selection Refined mark"
    ui.capture(theme+"-catalog-selection")
    ui.shell("input","keyevent","KEYCODE_BACK")
    assert ui.find_label("Clear search") is not None
    ui.tap_text("Clear search",timeout=45)

    open_catalog_row("Laboratories","Foundation","Component catalogue")
    groups={
        "Foundation": {"Theme foundation lab","Feedback colors lab","Selection colors lab","Material policy lab","Text action lab"},
        "Optics": {"Optical export lab","Effect invalidation lab","Optical resolution lab","Lens resolution lab",
            "Dispersion resolution lab","Tabs optical lab","Deadline quality lab"},
        "Motion": {"Morph lifecycle lab","Reduced morph lab","Motion feedback lab"},
    }
    seen={}
    for group,expected in groups.items():
        if group!="Foundation":
            ui.tap_text(group,timeout=45)
        time.sleep(2)
        found=set()
        for _ in range(6):
            tree=ui.tree()
            found.update(label for label in expected if any(n.get("package")==ui.pkg and ui.matches(n,label) for n in tree.iter("node")))
            if found==expected:
                break
            ui.shell("input","swipe","520","1800","520","700","400")
            time.sleep(2)
        seen[group]=sorted(found)
        ui.capture(theme+"-directory-"+group.lower())
        assert found==expected, "Missing lab entries: "+str(sorted(expected-found))
        assert refined_count() == 0, "Laboratory entries must not inherit specimen Refined marks"
        ui.shell("input","swipe","520","600","520","1850","400")
        time.sleep(2)
    open_catalog_row("Reduced morph lab","Motion: Reduced","Motion & interaction")
    assert ui.find_label("Motion: Reduced") is not None
    ui.capture(theme+"-directory-opened")
    ui.shell("input","keyevent","KEYCODE_BACK")
    assert ui.find_label("Reduced morph lab") is not None, "Back did not restore Motion directory"
    ui.shell("input","keyevent","KEYCODE_BACK")
    assert ui.find_label("Component catalogue") is not None
    (ui.out/(theme+"-directory-results.json")).write_text(json.dumps({
        "refinedCounts":refined_counts,"labGroups":seen
    },indent=2))

def explicit_theme_label(system_theme):
    if system_theme not in ("light","dark"):
        raise ValueError("Expected light or dark system theme")
    return "Light" if system_theme=="dark" else "Dark"


def capture_catalog_theme_override(theme):
    """Exercise the actual Style picker, not an intent or global theme change.
    PNGs must be inspected for effective appearance; route checks alone are
    not sufficient to approve the theme propagation contract.
    """
    launch_lab(theme,None,("DESIGN SYSTEM","Component catalogue","Style"))
    prefix=theme+"-system-opposite"
    ui.capture(prefix+"-auto-index")
    open_catalog_row("Style","Auto","Component catalogue")
    choice=explicit_theme_label(theme)
    bounds=catalog_row_target(ui.tree(),choice)
    assert bounds is not None, "Missing theme picker: "+choice
    x1,y1,x2,y2=bounds
    ui.shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
    time.sleep(3)
    ui.capture(prefix+"-style")
    ui.shell("input","keyevent","KEYCODE_BACK")
    time.sleep(2)
    assert ui.find_label("Component catalogue") is not None
    ui.capture(prefix+"-explicit-index")
    open_catalog_row("Laboratories","Foundation","Component catalogue")
    ui.tap_text("Motion",timeout=45)
    open_catalog_row("Motion feedback lab","Motion feedback","Motion & interaction")
    ui.capture(prefix+"-motion-feedback")
    ui.shell("input","keyevent","KEYCODE_BACK")
    time.sleep(2)
    assert ui.find_label("Motion feedback lab") is not None
    ui.capture(prefix+"-return-labs")
    ui.shell("input","keyevent","KEYCODE_BACK")
    time.sleep(2)
    assert ui.find_label("Component catalogue") is not None
    ui.capture(prefix+"-return-index")
    (ui.out/(prefix+"-theme-result.json")).write_text(json.dumps({
        "systemTheme":theme,"requestedTheme":choice.lower(),
        "routeChecksPassed":True,"pixelReview":"pending"
    },indent=2))


def select_catalog_option(label):
    """Scroll to a real enabled choice and require its selected semantics."""
    for _ in range(7):
        bounds=catalog_row_target(ui.tree(),label)
        if bounds is not None:
            break
        ui.shell("input","swipe","520","1850","520","650","400")
        time.sleep(2)
    else:
        raise AssertionError("Missing catalogue choice: "+label)
    x1,y1,x2,y2=bounds
    ui.shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
    time.sleep(2)
    assert catalog_option_selected(ui.tree(),label), "Choice not selected: "+label


def catalog_option_selected(tree,label):
    parents={child:parent for parent in tree.iter() for child in parent}
    for node in tree.iter("node"):
        if node.get("package")!=ui.pkg or not ui.matches(node,label):
            continue
        while node is not None and node.get("package")==ui.pkg:
            if node.get("selected")=="true" or node.get("checked")=="true":
                return True
            if node.get("clickable")=="true":
                break
            node=parents.get(node)
    return False


def capture_catalog_theme_foundation(theme):
    """Check explicit theme propagation through a non-motion Foundation lab."""
    launch_lab(theme,None,("DESIGN SYSTEM","Component catalogue","Style"))
    prefix=theme+"-theme-foundation"
    def back():
        ui.shell("input","keyevent","KEYCODE_BACK")
        time.sleep(2)
    def open_selection():
        open_catalog_row("Laboratories","Foundation","Component catalogue")
        open_catalog_row("Selection colors lab","Independent control fills, not action colors.","Foundation")
    def return_index():
        back()
        assert ui.find_label("Selection colors lab") is not None
        back()
        assert ui.find_label("Component catalogue") is not None
    ui.capture(prefix+"-auto-index")
    open_selection()
    ui.capture(prefix+"-auto-lab")
    return_index()
    open_catalog_row("Style","Auto","Component catalogue")
    choice=explicit_theme_label(theme)
    select_catalog_option(choice)
    ui.capture(prefix+"-explicit-style")
    back()
    assert ui.find_label("Component catalogue") is not None
    ui.capture(prefix+"-explicit-index")
    open_selection()
    ui.capture(prefix+"-explicit-lab")
    return_index()
    ui.capture(prefix+"-return-index")
    open_catalog_row("Style","Auto","Component catalogue")
    assert catalog_option_selected(ui.tree(),choice), "Explicit theme lost after lab return"
    select_catalog_option("Auto")
    ui.capture(prefix+"-restored-style")
    back()
    open_selection()
    ui.capture(prefix+"-restored-lab")
    return_index()
    (ui.out/(prefix+"-result.json")).write_text(json.dumps({
        "systemTheme":theme,"explicitTheme":choice.lower(),
        "explicitSelectionRetained":True,"autoRestored":True,
        "routeChecksPassed":True,"pixelReview":"pending"},indent=2))

def capture_selection_font_scale(theme):
    """Large-text navigation and independent state in a disposable emulator."""
    original = ui.shell("settings","get","system","font_scale").strip()
    results = []
    def find_scrolling(label):
        for _ in range(9):
            node = ui.find_label(label)
            if node is not None:
                return node
            ui.shell("input","swipe","520","1800","520","650","450")
            time.sleep(2)
        raise AssertionError("Large-text control missing: "+label)
    def fully_visible_label(label):
        size = re.findall(r"(\d+)x(\d+)", ui.shell("wm","size"))
        assert size, "Could not determine emulator viewport"
        width, height = map(int, size[-1])
        tree = ui.tree()
        viewports = []
        for node in tree.iter("node"):
            if node.get("package") == ui.pkg and node.get("scrollable") == "true":
                bounds = list(map(int, re.findall(r"-?\d+", node.get("bounds",""))))
                if len(bounds) == 4:
                    viewports.append(tuple(bounds))
        viewport = viewports[0] if viewports else (0,0,width,height)
        for node in tree.iter("node"):
            if node.get("package") != ui.pkg or not ui.matches(node,label):
                continue
            bounds = list(map(int, re.findall(r"-?\d+", node.get("bounds",""))))
            if len(bounds) != 4:
                continue
            x1,y1,x2,y2 = bounds
            vx1,vy1,vx2,vy2 = viewport
            if x2 > x1 and y2 > y1 and x1 >= vx1 and y1 >= vy1 and x2 <= vx2 and y2 <= vy2:
                return node
        return None
    def find_visible_scrolling(label):
        for _ in range(12):
            node = fully_visible_label(label)
            if node is not None:
                return node
            ui.shell("input","swipe","520","1800","520","650","450")
            time.sleep(2)
        raise AssertionError("Catalogue entry not fully visible after scrolling: "+label)
    def node_height(node):
        bounds = list(map(int, re.findall(r"-?\d+", node.get("bounds",""))))
        assert len(bounds) == 4 and bounds[3] > bounds[1], "Invalid node bounds"
        return bounds[3]-bounds[1]
    try:
        for scale in ("1.0","1.5","2.0"):
            ui.shell("settings","put","system","font_scale",scale)
            assert float(ui.shell("settings","get","system","font_scale").strip()) == float(scale)
            launch_lab(theme,"selection_lab",("Selection colors lab","Editorial toggle"))
            prefix = theme+"-selection-font-"+scale
            ui.capture(prefix+"-top")
            ui.tap_text("Editorial toggle")
            find_scrolling("Editorial toggle: Off | Choice: On | Value: 65")
            ui.capture(prefix+"-editorial")
            find_scrolling("Spatial choice")
            ui.tap_text("Spatial choice")
            find_scrolling("Spatial toggle: On | Choice: Off | Value: 65")
            ui.capture(prefix+"-spatial")
            find_scrolling("Back to catalog")
            ui.capture(prefix+"-bottom")
            ui.tap_text("Back to catalog")
            assert ui.find_label("Component catalogue") is not None
            ui.capture(prefix+"-return")
            find_scrolling("Controls")
            open_catalog_row("Controls","Components","Component catalogue")
            ui.capture(prefix+"-controls-index")
            rows = find_visible_scrolling("Rows")
            ordinal = find_visible_scrolling("05")
            assert node_height(ordinal) <= node_height(rows) * 1.25, \
                "Rows ordinal wrapped or grew beyond its one-line title"
            ui.capture(prefix+"-controls-rows")
            all_specimens = find_visible_scrolling("All specimens")
            final_ordinal = find_visible_scrolling("07")
            ui.capture(prefix+"-controls-all-specimens")
            results.append({"fontScale":float(scale),"stateChecks":True,
                "controlsIndexReached":True,"rowsReachable":True,
                "allSpecimensReachable":True,"ordinalSingleLine":True,
                "returnReachable":True,"pixelReview":"pending"})
    finally:
        if original == "null":
            ui.shell("settings","delete","system","font_scale")
        else:
            ui.shell("settings","put","system","font_scale",original)
        assert ui.shell("settings","get","system","font_scale").strip() == original
    (ui.out/(theme+"-selection-font-result.json")).write_text(json.dumps(results,indent=2))

def capture_catalog_backdrop(theme):
    """Keep the emulator theme fixed; exercise two backgrounds and restore."""
    launch_lab(theme,None,("DESIGN SYSTEM","Component catalogue","Style"))
    prefix=theme+"-backdrop"
    def back():
        ui.shell("input","keyevent","KEYCODE_BACK")
        time.sleep(2)
    def capture_buttons(stage):
        open_catalog_row("Controls","Components","Component catalogue")
        open_catalog_row("Buttons","Neutral","Components")
        ui.capture(prefix+"-"+stage+"-buttons")
        back()
        back()
        assert ui.find_label("Component catalogue") is not None
    ui.capture(prefix+"-editorial-index")
    capture_buttons("editorial")
    open_catalog_row("Style","Auto","Component catalogue")
    ui.capture(prefix+"-style")
    select_catalog_option("Optical test")
    ui.capture(prefix+"-optical-choice")
    back()
    assert ui.find_label("Component catalogue") is not None
    ui.capture(prefix+"-optical-index")
    capture_buttons("optical")
    open_catalog_row("Style","Auto","Component catalogue")
    select_catalog_option("Editorial")
    ui.capture(prefix+"-restored-choice")
    back()
    assert ui.find_label("Component catalogue") is not None
    ui.capture(prefix+"-restored-index")
    (ui.out/(prefix+"-result.json")).write_text(json.dumps({
        "selectedOptical":True,"restoredEditorial":True,
        "pixelReview":"pending"
    },indent=2))


def capture_editorial_families(theme):
    """Capture isolated specimens on the exact signed candidate.
    Presence gates are not visual approval or quantitative contrast tests.
    """
    launch_lab(theme,None,("DESIGN SYSTEM","Component catalogue","Controls"))
    families = (
        ("Controls", (
            ("Buttons", "Neutral", "buttons"),
            ("Selection", "Toggle", "selection"),
            ("Input", "Type something", "input"),
            ("Feedback", "Open dialog", "feedback"),
            ("Rows", "List row", "rows"),
            ("Instruments", "Editor controls", "instruments"),
        )),
        ("Cards", (
            ("Checklist", "Explore glass", "checklist"),
            ("Paper card", "This is a reusable note surface.", "note"),
            ("Collection card", "Files", "collection"),
            ("Layered card", "Photo glass", "stack"),
            ("Recording", "0:24", "voice"),
            ("Empty state", "Nothing here", "empty"),
            ("Mascot", "Mascot", "mascot"),
        )),
        ("Bars", (
            ("Top bar & search", "Sample", "topbar"),
            ("Quick toolbar", "Edit", "quick-toolbar"),
            ("Sub toolbar", "Dot", "sub-toolbar"),
            ("Create dock", "Find", "dock"),
        )),
    )
    seen=[]
    def back():
        ui.shell("input","keyevent","KEYCODE_BACK")
        time.sleep(2)
    def assert_selected(label, expected):
        nodes=[n for n in ui.tree().iter("node")
            if n.get("package")==ui.pkg and n.get("content-desc")==label]
        assert len(nodes)==1, "Expected one semantic control: "+label
        actual=nodes[0].get("selected")=="true"
        assert actual==expected, label+" selected="+str(actual)+", expected "+str(expected)
    def tap_content_desc(label):
        nodes=[n for n in ui.tree().iter("node")
            if n.get("package")==ui.pkg and n.get("content-desc")==label]
        assert len(nodes)==1, "Expected one content-description action: "+label
        bounds=list(map(int,re.findall(r"-?\d+",nodes[0].get("bounds",""))))
        assert len(bounds)==4, "Missing action bounds: "+label
        ui.shell("input","tap",str((bounds[0]+bounds[2])//2),str((bounds[1]+bounds[3])//2))
        time.sleep(2)
    def assert_touch_target(label,minimum_dp=48):
        tree=ui.tree()
        nodes=[n for n in tree.iter("node")
            if n.get("package")==ui.pkg and n.get("content-desc")==label]
        if not nodes:
            nodes=[n for n in tree.iter("node")
                if n.get("package")==ui.pkg and n.get("text")==label]
        assert len(nodes)>=1, "Expected one touch target: "+label
        parents={child:parent for parent in tree.iter("node") for child in parent}
        target=nodes[0]
        while target is not None and target.get("clickable")!="true":
            target=parents.get(target)
        assert target is not None, "No clickable owner for touch target: "+label
        bounds=list(map(int,re.findall(r"-?\d+",target.get("bounds",""))))
        density=re.findall(r"(\d+)",ui.shell("wm","density"))
        assert len(bounds)==4 and density, "Missing touch target metrics: "+label
        scale=int(density[-1])/160.0
        width,height=bounds[2]-bounds[0],bounds[3]-bounds[1]
        minimum_px=minimum_dp*scale-2
        assert width>=minimum_px and height>=minimum_px, (
            label+" touch target is "+str(round(width/scale,1))+"x"
            +str(round(height/scale,1))+"dp; minimum "+str(minimum_dp)+"dp"
        )
    def exercise_search(stage):
        assert ui.find_label("Find in document") is not None, "Search action missing"
        assert_touch_target("Find in document")
        tap_content_desc("Find in document")
        assert ui.find_label("Previous") is not None and ui.find_label("Next") is not None
        ui.shell("input","text","NOUS")
        assert ui.find_label("NOUS") is not None, "Search field did not accept keyboard input"
        assert ui.find_label("Clear") is not None, "Search clear action missing after input"
        ui.capture(theme+"-editorial-"+stage+"-search")
        dismiss_search_with_back_action(tap_content_desc, ui.find_label)
        assert ui.find_label("Sample") is not None, "TopBar Back exited the specimen instead of closing search"
        # Also exercise system Back: the first press may dismiss the IME; the next
        # must close search without popping the specimen route.
        tap_content_desc("Find in document")
        ui.shell("input","text","NOUS")
        ui.shell("input","keyevent","KEYCODE_BACK")
        time.sleep(1)
        if ui.find_label("Previous") is not None or ui.find_label("Next") is not None:
            ui.shell("input","keyevent","KEYCODE_BACK")
            time.sleep(1)
        assert ui.find_label("Previous") is None and ui.find_label("Next") is None, \
            "System Back did not close search after dismissing the keyboard"
        assert ui.find_label("Sample") is not None, "System Back exited the TopBar specimen"
        ui.capture(theme+"-editorial-"+stage+"-system-back")
    for family, entries in families:
        open_catalog_row(family,"Components","Component catalogue")
        assert ui.find_label("Components") is not None, "Missing family index: "+family
        for label,marker,slug in entries:
            family_returned = False
            open_catalog_row(label,marker,"Components")
            assert ui.find_label(marker) is not None, "Missing specimen: "+slug
            ui.capture(theme+"-editorial-"+slug)
            if slug=="rows":
                ui.tap_text("List row")
                assert ui.find_label("Row") is not None, "Structured row action missing"
                ui.capture(theme+"-editorial-row-action")
                if ui.find_label("Dismiss") is not None:
                    ui.tap_text("Dismiss")
            if slug=="empty":
                ui.tap_text("Create")
                assert ui.find_label("Sheet action") is not None, "Empty state action missing"
                ui.capture(theme+"-editorial-empty-action")
                ui.tap_text("Sheet action")
                assert ui.find_label("Nothing here") is not None
            if slug=="mascot":
                assert any(n.get("package")==ui.pkg and n.get("content-desc")=="Mascot"
                    for n in ui.tree().iter("node")), "Mascot illustration semantics missing"
            if slug=="feedback":
                seek("Open dialog")
                assert ui.find_label("Glass dialog") is not None
                ui.capture(theme+"-editorial-dialog")
                ui.tap_text("Done")
            if slug=="topbar":
                exercise_search("topbar")
            if slug=="quick-toolbar":
                assert_touch_target("Edit")
                ui.tap_text("Edit")
                assert ui.find_label("Dismiss") is not None, "Quick toolbar action feedback missing"
                ui.capture(theme+"-editorial-quick-action")
                ui.tap_text("Dismiss")
                assert_touch_target("More")
                tap_content_desc("More")
                assert ui.find_label("Bookmark") is not None and ui.find_label("Check") is not None, \
                    "Quick toolbar overflow did not expose remaining actions"
                ui.capture(theme+"-editorial-quick-overflow")
                ui.tap_text("Check")
                assert ui.find_label("Dismiss") is not None, "Overflow action did not execute"
                ui.tap_text("Dismiss")
            if slug=="sub-toolbar":
                assert_selected("Edit",True)
                assert_selected("Dot",False)
                for target in ("Edit","Text","Dot","Colour"):
                    assert_touch_target(target)
                ui.tap_text("Dot")
                assert_selected("Dot",True)
                assert_selected("Edit",False)
                ui.capture(theme+"-editorial-sub-dot-selected")
                ui.tap_text("Text")
                assert_selected("Text",True)
                assert_selected("Dot",False)
                assert_selected("Edit",False)
                ui.tap_text("Colour")
                assert_selected("Colour",True)
                assert_selected("Text",False)
                ui.capture(theme+"-editorial-sub-colour-selected")
            if slug=="dock":
                assert_touch_target("Create")
                tap_content_desc("Create")
                assert ui.find_label("New note") is not None
                assert_selected("Create",True)
                ui.capture(theme+"-editorial-dock-expanded")
                back()
                assert_selected("Create",False)
                assert_touch_target("Find")
                tap_content_desc("Find")
                assert ui.find_label("Previous") is not None and ui.find_label("Next") is not None
                ui.shell("input","text","NOUS")
                assert ui.find_label("NOUS") is not None, "Dock shortcut did not open a working search"
                ui.capture(theme+"-editorial-dock-search")
                dismiss_search_with_back_action(tap_content_desc, ui.find_label, "Back to catalogue")
                family_returned = True
            seen.append(slug)
            if not family_returned:
                back()
            assert ui.find_label("Components") is not None, "Family return failed: "+slug
        back()
        assert ui.find_label("Component catalogue") is not None
    assert len(seen)==17 and len(set(seen))==17
    (ui.out/(theme+"-editorial-results.json")).write_text(json.dumps(seen,indent=2))
    (ui.out/(theme+"-bars-interaction-results.json")).write_text(json.dumps({
        "topBarSearchKeyboard":True,"quickToolbarOverflowAction":"Check",
        "subToolbarExclusiveSelection":True,"subToolbarTargetsMinimumDp":48,
        "dockExpandedCollapsedSemantics":True,"dockSearchKeyboard":True,
    },indent=2))


def capture_bars_adaptive(theme):
    """Exercise Bars at large fonts, forced RTL and reduced system motion."""
    original_font=ui.shell("settings","get","system","font_scale").strip()
    original_rtl=ui.shell("settings","get","global","debug.force_rtl").strip()
    original_animator=ui.shell("settings","get","global","animator_duration_scale").strip()
    original_transition=ui.shell("settings","get","global","transition_animation_scale").strip()
    original_window=ui.shell("settings","get","global","window_animation_scale").strip()

    def setting(namespace,key,value):
        if value=="null":
            ui.shell("settings","delete",namespace,key)
        else:
            ui.shell("settings","put",namespace,key,value)

    def back():
        ui.shell("input","keyevent","KEYCODE_BACK")
        time.sleep(2)

    def tap_desc(label):
        nodes=[n for n in ui.tree().iter("node")
            if n.get("package")==ui.pkg and n.get("content-desc")==label]
        assert len(nodes)==1, "Expected one Bars action: "+label
        bounds=list(map(int,re.findall(r"-?\d+",nodes[0].get("bounds",""))))
        assert len(bounds)==4, "Missing Bars action bounds: "+label
        ui.shell("input","tap",str((bounds[0]+bounds[2])//2),str((bounds[1]+bounds[3])//2))
        time.sleep(2)

    def selected(label,expected):
        nodes=[n for n in ui.tree().iter("node")
            if n.get("package")==ui.pkg and n.get("content-desc")==label]
        assert len(nodes)==1, "Missing selected-state semantics: "+label
        actual=nodes[0].get("selected")=="true"
        assert actual==expected, label+" selected state mismatch"

    def assert_touch_target(label,minimum_dp=48):
        nodes=[n for n in ui.tree().iter("node")
            if n.get("package")==ui.pkg and n.get("content-desc")==label]
        assert len(nodes)==1, "Missing touch target: "+label
        bounds=list(map(int,re.findall(r"-?\d+",nodes[0].get("bounds",""))))
        density=re.findall(r"(\d+)",ui.shell("wm","density"))
        assert len(bounds)==4 and density, "Missing touch target metrics: "+label
        scale=int(density[-1])/160.0
        width,height=bounds[2]-bounds[0],bounds[3]-bounds[1]
        minimum_px=minimum_dp*scale-2
        assert width>=minimum_px and height>=minimum_px, (
            label+" touch target is "+str(round(width/scale,1))+"x"
            +str(round(height/scale,1))+"dp; minimum "+str(minimum_dp)+"dp"
        )

    def open_bars_specimen(label,detail):
        open_catalog_row("Bars","Navigation and contextual actions","Component catalogue")
        open_catalog_row(label,detail,"Components")

    try:
        # Large text: adaptive title and floating dock remain reachable.
        setting("global","debug.force_rtl","0")
        for scale in ("1.0","1.5","2.0"):
            setting("system","font_scale",scale)
            launch_lab(theme,None,("DESIGN SYSTEM","Component catalogue","Bars"))
            prefix=theme+"-bars-adaptive-"+scale
            open_bars_specimen("Top bar & search","Sample")
            assert ui.find_label("Sample") is not None
            assert ui.find_label("Find in document") is not None
            assert_touch_target("Find in document")
            ui.capture(prefix+"-topbar")
            back()
            open_catalog_row("Create dock","Find","Components")
            assert ui.find_label("New note") is None
            assert any(n.get("package")==ui.pkg and n.get("content-desc")=="Create"
                for n in ui.tree().iter("node")), "Dock create target missing at font scale "+scale
            assert any(n.get("package")==ui.pkg and n.get("content-desc")=="Find"
                for n in ui.tree().iter("node")), "Dock search target missing at font scale "+scale
            assert_touch_target("Create")
            assert_touch_target("Find")
            ui.capture(prefix+"-dock")
            tap_desc("Create")
            assert ui.find_label("New note") is not None
            selected("Create",True)
            ui.capture(prefix+"-dock-expanded")
            tap_desc("Create")
            selected("Create",False)
            tap_desc("Find")
            assert ui.find_label("Previous") is not None and ui.find_label("Next") is not None
            ui.shell("input","text","NOUS")
            assert ui.find_label("NOUS") is not None
            assert ui.find_label("Clear") is not None
            ui.capture(prefix+"-dock-search")
            dismiss_search_with_back_action(tap_desc, ui.find_label, "Back to catalogue")
            open_catalog_row("Sub toolbar","SubToolbar and selection","Components")
            for target in ("Edit","Text","Dot","Colour"):
                assert_touch_target(target)
            selected("Edit",True)
            tap_desc("Dot")
            selected("Dot",True)
            ui.capture(prefix+"-sub-toolbar")
            back()

        # Forced RTL is isolated to this disposable emulator and restored below.
        setting("system","font_scale","1.0")
        setting("global","debug.force_rtl","1")
        assert ui.shell("settings","get","global","debug.force_rtl").strip()=="1"
        launch_lab(theme,None,("DESIGN SYSTEM","Component catalogue","Bars"))
        open_bars_specimen("Top bar & search","Sample")
        assert ui.find_label("Sample") is not None and ui.find_label("Find in document") is not None
        ui.capture(theme+"-bars-adaptive-rtl-topbar")
        back()
        open_catalog_row("Create dock","Find","Components")
        tap_desc("Create")
        assert ui.find_label("New note") is not None
        ui.capture(theme+"-bars-adaptive-rtl-dock")
        tap_desc("Create")
        tap_desc("Find")
        assert ui.find_label("Previous") is not None and ui.find_label("Next") is not None
        ui.capture(theme+"-bars-adaptive-rtl-search")
        dismiss_search_with_back_action(tap_desc, ui.find_label, "Back to catalogue")
        open_catalog_row("Sub toolbar","SubToolbar and selection","Components")
        for target in ("Edit","Text","Dot","Colour"):
            assert_touch_target(target)
        selected("Edit",True)
        tap_desc("Dot")
        selected("Dot",True)
        ui.capture(theme+"-bars-adaptive-rtl-sub-toolbar")
        back()

        # System reduced motion: state and semantics remain operable without animation.
        setting("global","debug.force_rtl","0")
        setting("global","animator_duration_scale","0")
        setting("global","transition_animation_scale","0")
        setting("global","window_animation_scale","0")
        launch_lab(theme,None,("DESIGN SYSTEM","Component catalogue","Bars"))
        open_catalog_row("Create dock","Find","Components")
        tap_desc("Create")
        assert ui.find_label("New note") is not None
        selected("Create",True)
        ui.capture(theme+"-bars-adaptive-reduced-open")
        tap_desc("Create")
        selected("Create",False)
        tap_desc("Find")
        assert ui.find_label("Previous") is not None and ui.find_label("Next") is not None
        ui.capture(theme+"-bars-adaptive-reduced-search")
        dismiss_search_with_back_action(tap_desc, ui.find_label, "Back to catalogue")
        (ui.out/(theme+"-bars-adaptive-results.json")).write_text(json.dumps({
            "fontScales":["1.0","1.5","2.0"],"rtl":True,
            "systemAnimatorScalesZero":True,"motionSuppressionVerified":False,
            "searchKeyboard":True,"dockStateSemantics":True,
            "subToolbarFontScale":True,"subToolbarRtl":True,
            "minimumTouchTargetDp":48,"pixelReview":"pending"
        },indent=2))
    finally:
        setting("system","font_scale",original_font)
        setting("global","debug.force_rtl",original_rtl)
        setting("global","animator_duration_scale",original_animator)
        setting("global","transition_animation_scale",original_transition)
        setting("global","window_animation_scale",original_window)

def capture_motion_adaptive(theme):
    launch_lab(theme, "motion_feedback_lab",
        ("Adaptive motion specimen", "Level: Full", "Confirm wave"),
        extra_args=("--ez", "motion_adaptive_lab", "true"))
    prefix = theme + "-adaptive-"
    def expect(*labels):
        nodes = list(ui.tree().iter("node"))
        for label in labels:
            assert any(n.get("package") == ui.pkg and ui.matches(n, label)
                for n in nodes), "Missing adaptive evidence: " + label
    def snapshot(name):
        ui.capture(prefix + name)
    snapshot("full-idle")
    ui.tap_text("Report motion")
    expect("Level: Moving")
    ui.tap_text("Start beam")
    snapshot("moving-beam")
    ui.tap_text("End reported motion")
    expect("Level: Full")
    snapshot("recovered-beam")
    ui.tap_text("Stop beam")
    ui.tap_text("Report motion")
    expect("Level: Moving")
    ui.tap_text("Confirm wave")
    time.sleep(5)
    expect("Level: Moving", "Wave backends: Canvas")
    snapshot("moving-wave")
    ui.tap_text("End reported motion")
    expect("Level: Full", "Wave backends: Canvas")
    snapshot("moving-wave-recovered")
    ui.tap_text("Confirm wave")
    time.sleep(5)
    expect("Wave backends: Agsl")
    snapshot("new-full-wave")
    # Resolve clickable owners before triggering the finite wave. Do not
    # consume its animation timeline waiting for accessibility dumps.
    tree = ui.tree()
    def center(label):
        bounds = catalog_row_target(tree, label)
        assert bounds is not None, "Missing adaptive action: " + label
        x1,y1,x2,y2 = bounds
        return str((x1+x2)//2),str((y1+y2)//2)
    confirm = center("Confirm wave")
    motion = center("Report motion")
    started = time.monotonic()
    ui.shell("input","tap",*confirm)
    time.sleep(.75)
    ui.shell("input","tap",*motion)
    time.sleep(.75)
    ui.shell("input","tap",*motion)
    elapsed = time.monotonic() - started
    (ui.out/(prefix+"transition-timing.json")).write_text(json.dumps({"inputElapsedSeconds":elapsed}))
    assert elapsed < 4.18, "Transition input exceeded nominal wave duration"
    time.sleep(5)
    expect("Level: Full", "Wave backends: Agsl → Canvas")
    snapshot("downgrade-no-upgrade")
    ui.tap_text("Follow system motion")
    ui.tap_text("Confirm wave")
    time.sleep(5)
    expect("Wave backends: None", "Reduced motion")
    snapshot("reduced")
    (ui.out/(prefix+"result.json")).write_text(json.dumps({
        "movingStart":"Canvas","newFull":"Agsl","transition":["Agsl","Canvas"],
        "reduced":"None","pixelReview":"pending","controlledMotionOnly":True},indent=2))

def capture_adaptive_motion_frames(theme):
    """Sample real pixels throughout the event, independent of the semantic gate."""
    launch_lab(theme, "motion_feedback_lab",
        ("Adaptive motion specimen", "Level: Full", "Confirm wave"),
        extra_args=("--ez", "motion_adaptive_lab", "true"))
    prefix = theme + "-adaptive-frames-"
    def center(label):
        bounds = catalog_row_target(ui.tree(), label)
        assert bounds is not None, "Missing temporal action: " + label
        x1,y1,x2,y2 = bounds
        return str((x1+x2)//2), str((y1+y2)//2)
    def capture_series(name, seconds, start=None):
        start = time.monotonic() if start is None else start
        stamps = []
        for i in range(48):
            before = time.monotonic() - start
            png = ui.adb("exec-out", "screencap", "-p", binary=True)
            assert png.startswith(b"\x89PNG")
            (ui.out/(prefix+name+"-%02d.png"%i)).write_bytes(png)
            stamps.append({"beginSeconds":before, "endSeconds":time.monotonic()-start})
            if stamps[-1]["endSeconds"] >= seconds and len(stamps) >= 5:
                break
            time.sleep(.12)
        (ui.out/(prefix+name+"-timing.json")).write_text(json.dumps(stamps,indent=2))
        assert len(stamps) >= 5 and stamps[-1]["endSeconds"] >= seconds, "Incomplete temporal capture: "+name
        return len(stamps)
    counts = {}
    ui.capture(prefix+"idle")
    ui.tap_text("Start beam")
    assert ui.find_label("Level: Full") is not None
    counts["beam-full"] = capture_series("beam-full",3.2)
    ui.tap_text("Report motion")
    assert ui.find_label("Level: Moving") is not None
    counts["beam-moving"] = capture_series("beam-moving",3.2)
    ui.tap_text("End reported motion")
    assert ui.find_label("Level: Full") is not None
    counts["beam-recovered"] = capture_series("beam-recovered",3.2)
    ui.tap_text("Stop beam")
    ui.capture(prefix+"before-wave")
    for name, backend in (("wave-full","Agsl"),("wave-moving","Canvas")):
        if name == "wave-moving":
            ui.tap_text("Report motion")
            assert ui.find_label("Level: Moving") is not None
        coords = center("Confirm wave")
        start = time.monotonic()
        ui.shell("input","tap",*coords)
        counts[name] = capture_series(name,4.6,start)
        time.sleep(1)
        assert ui.find_label("Wave backends: "+backend) is not None, "Unexpected temporal wave renderer"
        ui.capture(prefix+name+"-settled")
    (ui.out/(prefix+"result.json")).write_text(json.dumps({
        "frameCounts":counts, "pixelReview":"pending",
        "sampling":"ADB screenshots, not display-frame telemetry",
        "controlledMotionOnly":True},indent=2))

def capture_external_motion_canvas(theme):
    """Lifecycle and eligibility proof, deliberately not an AGSL quality gate."""
    launch_lab(theme, "motion_feedback_lab",
        ("External motion specimen", "Diagnostic Canvas", "Saving specimen"),
        extra_args=("--ez","motion_external_lab","true","--ez","motion_external_canvas","true"))
    prefix = theme + "-external-canvas-"
    def expect(*labels, absent=()):
        nodes = list(ui.tree().iter("node"))
        def has(label):
            return any(n.get("package")==ui.pkg and ui.matches(n,label) for n in nodes)
        for label in labels:
            assert has(label), "Missing external evidence: " + label
        for label in absent:
            assert not has(label), "Unexpected external evidence: " + label
    def settled(name, *labels, absent=(), seconds=5):
        time.sleep(seconds)
        expect(*labels, absent=absent)
        ui.capture(prefix+name)
    initial = "Operation 1 · Morphs 0 · Dismissed 0"
    expect(initial, "Wave backends: None")
    ui.capture(prefix+"processing")
    ui.tap_text("Wait")
    settled("waiting", initial, "Waiting specimen", "Wave backends: None")
    ui.tap_text("Queue")
    settled("queued", "Operation 1 · Morphs 1 · Dismissed 0",
            "Queued · not saved", "Wave backends: None", absent=("Saved specimen",))
    ui.tap_text("Confirm")
    confirmed = "Operation 1 · Morphs 2 · Dismissed 0"
    settled("confirmed", confirmed, "Saved specimen", "Wave backends: Canvas")
    ui.tap_text("Hide feedback")
    settled("hidden", confirmed, absent=("Saved specimen",))
    ui.tap_text("Show feedback")
    settled("shown", confirmed, "Saved specimen", "Wave backends: Canvas")
    ui.tap_text("Restore success")
    restored = "Operation 2 · Morphs 1 · Dismissed 0"
    settled("restored", restored, "Saved specimen", "Wave gate: Off", "Wave backends: None")
    ui.tap_text("Wave gate: Off")
    settled("restored-no-replay", restored, "Saved specimen", "Wave gate: On", "Wave backends: None")
    ui.tap_text("Style: Reference")
    ui.tap_text("New operation")
    ui.tap_text("Confirm")
    settled("elegant", "Operation 3 · Morphs 1 · Dismissed 0",
            "Saved specimen", "Wave backends: Canvas", "Style: Elegant")
    ui.tap_text("Follow system motion")
    ui.tap_text("New operation")
    ui.tap_text("Confirm")
    settled("reduced", "Operation 4 · Morphs 1 · Dismissed 0",
            "Saved specimen", "Wave backends: None", "Reduced motion")
    (ui.out/(prefix+"result.json")).write_text(json.dumps({
        "mode":"forced Canvas","externalDismisses":0,"queuedWave":False,
        "restoredReplay":False,"reducedWave":False,"pixelReview":"pending"},indent=2))

def capture_motion_feedback(theme):
    launch_lab(theme,"motion_feedback_lab",("Motion feedback","New operation","Confirm success"))
    def frame(name):
        png = ui.adb("exec-out","screencap","-p",binary=True)
        assert png.startswith(b"\x89PNG")
        (ui.out/(theme+"-motion-"+name+".png")).write_bytes(png)
    def tap_now(label):
        node = ui.find_label(label)
        assert node is not None, "Missing action: "+label
        x1,y1,x2,y2 = map(int,re.findall(r"\d+",node.attrib["bounds"]))
        ui.shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))
    def confirm_sequence(prefix, expected):
        tap_now("Confirm success")
        start = time.monotonic()
        frames = []
        for i in range(5):
            frame(prefix+"-frame-"+str(i))
            frames.append(round(time.monotonic()-start,3))
            time.sleep(.12)
        (ui.out/(theme+"-motion-"+prefix+"-timing.json")).write_text(json.dumps(frames))
        time.sleep(3)
        assert ui.find_label("Saved specimen") is None, "Success did not dismiss"
        assert ui.find_label(expected) is not None, "Dismiss count mismatch"
        ui.capture(theme+"-motion-"+prefix+"-dismissed")
    beam_start=time.monotonic()
    beam_stamps=[]
    for i in range(48):
        frame("beam-"+str(i))
        beam_stamps.append(round(time.monotonic()-beam_start,3))
        if beam_stamps[-1] >= 3.0 and i >= 5:
            break
        time.sleep(.12)
    assert beam_stamps[-1] >= 2.4, "Beam capture shorter than one nominal lap"
    (ui.out/(theme+"-motion-beam-timing.json")).write_text(json.dumps(beam_stamps))
    logs=ui.shell("logcat","-d","-s","NOUSBeam:W","NOUSWave:W")
    assert "Reference shader compilation failed" not in logs and "Reference shader binding failed" not in logs, logs
    confirm_sequence("automatic","Demo operation 1 · Dismissed 1")
    ui.tap_text("New operation")
    ui.tap_text("Queue specimen")
    time.sleep(3)
    assert ui.find_label("Queued · not saved") is not None
    ui.capture(theme+"-motion-queued")
    ui.tap_text("Fail specimen")
    time.sleep(3)
    assert ui.find_label("Capture failed") is not None
    ui.capture(theme+"-motion-error")
    ui.tap_text("Retry specimen")
    assert ui.find_label("Saving specimen") is not None
    ui.tap_text("Automatic backend")
    confirm_sequence("canvas","Demo operation 2 · Dismissed 2")
    ui.tap_text("New operation")
    ui.tap_text("Follow system motion")
    ui.capture(theme+"-motion-reduced")
    confirm_sequence("reduced","Demo operation 3 · Dismissed 3")
    ui.tap_text("Interrupt success")
    time.sleep(3)
    assert ui.find_label("Demo operation 5 · Dismissed 3") is not None, "Interrupted operation dismissed"
    assert ui.find_label("Saving specimen") is not None
    ui.capture(theme+"-motion-interrupted")
    ui.tap_text("Confirm success")
    time.sleep(3)
    assert ui.find_label("Demo operation 5 · Dismissed 4") is not None
    ui.tap_text("Confirm success")
    time.sleep(3)
    assert ui.find_label("Demo operation 5 · Dismissed 4") is not None, "Duplicate success callback"
    ui.tap_text("Show optical specimen")
    ui.tap_text("Reduced motion")
    ui.tap_text("Canvas fallback")
    target=ui.find_label("Wave target")
    assert target is not None
    bounds=list(map(int,re.findall(r"\d+",target.attrib["bounds"])))
    (ui.out/(theme+"-motion-wave-bounds.json")).write_text(json.dumps(bounds))
    for mode in ("agsl","canvas","reduced"):
        frame("wave-"+mode+"-baseline")
        tap_now("Replay wave")
        start=time.monotonic()
        stamps=[]
        for i in range(80):
            frame("wave-"+mode+"-"+str(i))
            stamps.append(round(time.monotonic()-start,3))
            if stamps[-1] >= 4.5 and i >= 5:
                break
            time.sleep(.08)
        assert stamps[-1] >= 4.18, "Capture did not span the original Center timeline"
        time.sleep(1)
        frame("wave-"+mode+"-settled")
        backend = "Agsl" if mode == "agsl" else "Canvas" if mode == "canvas" else "None"
        assert ui.find_label("Last wave renderer: "+backend) is not None, "Unexpected native wave backend: "+mode
        (ui.out/(theme+"-motion-wave-"+mode+"-timing.json")).write_text(json.dumps(stamps))
        if mode=="agsl":
            ui.tap_text("Automatic backend")
        elif mode=="canvas":
            ui.tap_text("Follow system motion")
    ui.tap_text("Show external lifecycle")
    ui.tap_text("External queue")
    time.sleep(3)
    assert ui.find_label("External queued") is not None
    assert ui.find_label("External morphs 1 · Dismissed 0") is not None
    ui.capture(theme+"-motion-external-queued")
    ui.tap_text("External confirm")
    time.sleep(3)
    assert ui.find_label("External saved") is not None
    assert ui.find_label("External morphs 2 · Dismissed 0") is not None
    ui.capture(theme+"-motion-external-saved")
    ui.tap_text("External confirm")
    time.sleep(1)
    assert ui.find_label("External morphs 2 · Dismissed 0") is not None
    ui.tap_text("External hide")
    time.sleep(1)
    assert ui.find_label("External saved") is None
    assert ui.find_label("External morphs 2 · Dismissed 0") is not None
    ui.capture(theme+"-motion-external-hidden")

def run_labs(capture, name):
    completed=[]
    failed_performance=[]
    for theme in ("light","dark"):
        try:
            if capture(theme) is False:
                failed_performance.append(theme)
            completed.append(theme)
        except Exception:
            save_diagnostics(theme+"-"+name+"-failure")
            raise
        finally:
            (ui.out/(name+"-capture-status.json")).write_text(json.dumps({
                "completed_themes":completed,"failed_performance_themes":failed_performance,
                "environment":"Android emulator API 35 / software GPU"
            },indent=2))
    assert not failed_performance, "Performance gate failed in: "+", ".join(failed_performance)

def main():
    ui.out = pathlib.Path(sys.argv[1])
    ui.out.mkdir(parents=True, exist_ok=True)
    if ui.shell("getprop","ro.kernel.qemu").strip() != "1":
        raise RuntimeError("Disposable emulator required")
    ui.shell("svc","wifi","disable")
    ui.shell("svc","data","disable")
    ui.shell("wm","size","1080x2400")
    ui.shell("wm","density","440")
    install_result = ui.adb("install","-r",str(ui.out/"catalog.apk"))
    package_path = ui.shell("pm", "path", ui.pkg).strip()
    (ui.out/"install-diagnostics.txt").write_text(
        "adb install:\n" + install_result + "\npm path:\n" + package_path + "\n"
    )
    if not package_path.startswith("package:"):
        raise RuntimeError("Catalog package missing after install: " + package_path)
    if "--morph-characters" in sys.argv:
        run_labs(capture_morph_characters,"morph-characters")
        return
    if "--motion-external-canvas" in sys.argv:
        run_labs(capture_external_motion_canvas,"motion-external-canvas")
        return
    if "--motion-adaptive-frames" in sys.argv:
        run_labs(capture_adaptive_motion_frames,"motion-adaptive-frames")
        return
    if "--motion-adaptive" in sys.argv:
        run_labs(capture_motion_adaptive,"motion-adaptive")
        return
    if "--motion-feedback" in sys.argv:
        run_labs(capture_motion_feedback,"motion-feedback")
        return
    if "--text-action" in sys.argv:
        run_labs(capture_text_action,"text-action")
        return
    if "--catalog-backdrop" in sys.argv:
        run_labs(capture_catalog_backdrop,"catalog-backdrop")
        return
    if "--selection-font-scale" in sys.argv:
        run_labs(capture_selection_font_scale,"selection-font-scale")
        return
    if "--catalog-theme-foundation" in sys.argv:
        run_labs(capture_catalog_theme_foundation,"catalog-theme-foundation")
        return
    if "--catalog-theme-override" in sys.argv:
        run_labs(capture_catalog_theme_override,"catalog-theme-override")
        return
    if "--editorial-families" in sys.argv:
        run_labs(capture_editorial_families,"editorial-families")
        run_labs(capture_bars_adaptive,"bars-adaptive")
        return
    if "--catalog-directory" in sys.argv:
        run_labs(capture_catalog_directory,"catalog-directory")
        return
    if "--morph-interaction" in sys.argv:
        run_labs(lambda theme: capture_morph(theme, interaction=True),"morph-interaction")
        return
    if "--reduced-morph" in sys.argv:
        run_labs(lambda theme: capture_morph(theme, reduced=True),"reduced-morph")
        return
    if "--morph" in sys.argv:
        run_labs(capture_morph,"morph")
        return
    if "--tabs-selection" in sys.argv:
        run_labs(capture_tabs_selection,"tabs-selection")
        return
    if "--tabs" in sys.argv:
        run_labs(capture_tabs,"tabs")
        return
    if "--material" in sys.argv:
        run_labs(capture_material,"material")
        return
    if "--dispersion" in sys.argv:
        run_labs(lambda theme: capture_resolution(theme, dispersive=True),"dispersion")
        return
    if "--lens-resolution" in sys.argv:
        run_labs(lambda theme: capture_resolution(theme, refractive=True),"lens-resolution")
        return
    if "--resolution" in sys.argv:
        run_labs(capture_resolution,"resolution")
        return
    if "--deadline" in sys.argv:
        run_labs(capture_deadline,"deadline")
        return
    if "--invalidation" in sys.argv:
        run_labs(capture_invalidation,"invalidation")
        return
    if "--toggle-trace" in sys.argv:
        run_labs(lambda theme: capture_toggle_drag(theme,trace=True),"toggle-trace")
        return
    if "--toggle-drag" in sys.argv:
        run_labs(capture_toggle_drag,"toggle-drag")
        return
    if "--toggle-keyboard" in sys.argv:
        run_labs(capture_toggle_keyboard,"toggle-keyboard")
        return
    if "--selection-keyboard" in sys.argv:
        run_labs(capture_selection_keyboard,"selection-keyboard")
        return
    if "--selection-accessibility" in sys.argv:
        run_labs(lambda theme: capture_selection(theme,accessibility=True),"selection-accessibility")
        return
    if "--selection" in sys.argv:
        run_labs(capture_selection,"selection")
        return
    if "--feedback" in sys.argv:
        run_labs(capture_feedback,"feedback")
        return
    if "--theme" in sys.argv and "--spacing" in sys.argv:
        run_labs(capture_theme,"theme")
        run_labs(capture_spacing,"spacing")
        return
    if "--spacing" in sys.argv:
        run_labs(capture_spacing,"spacing")
        return
    if "--theme" in sys.argv:
        run_labs(capture_theme,"theme")
        return
    if "--export" in sys.argv:
        run_labs(capture_export,"export")
        return
    evidence=[]
    for theme in ("light","dark"):
        try:
            ui.shell("am","force-stop",ui.pkg)
            ui.shell("pm","clear",ui.pkg)
            ui.shell("cmd","uimode","night","yes" if theme=="dark" else "no")
            launch_lab(theme,None,("DESIGN SYSTEM","Controls"))
            ui.tap_text("Controls",timeout=45)
            seek("All specimens")
            ui.capture(theme+"-controls")
            seek("Open dialog")
            if ui.find_label("Glass dialog") is None:
                raise AssertionError("Dialog not visible")
            ui.capture(theme+"-dialog")
            ui.tap_text("Done")
            launch_lab(theme,None,("DESIGN SYSTEM","Controls"))
            ui.tap_text("Controls",timeout=45)
            seek("All specimens")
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
