#!/usr/bin/env python3
"""Require named device test cases in fresh AGP JUnit reports, not just a green job."""
import argparse
import json
from pathlib import Path
import xml.etree.ElementTree as ET

PREFIX = "com.felipeserver.nous.designsystem."
REQUIRED = {
    PREFIX + "AdvancedComponentTest.segmentedSelectionAndExpand",
    PREFIX + "AdvancedComponentTest.menuReachesLastActionFromEachCornerInBothDirections",
    PREFIX + "AdvancedComponentTest.stableActionsAndDisabledLoading",
    PREFIX + "ComponentTest.buttonAndSwitchSemantics",
    PREFIX + "InstrumentRangeSliderTest.controlledIntervalCanMoveBeyondPreviousEndpoints",
    PREFIX + "InstrumentRangeSliderTest.disabledEndpointsExposeDisabledSemantics",
    PREFIX + "AdvancedComponentTest.disabledPrecisionIsOwnedByCaller",
    PREFIX + "AdvancedComponentTest.expandableCardKeyboardRtlAndLongTitle",
    PREFIX + "AdvancedComponentTest.precisionValueMatchesAnnouncementAcrossOverloads",
    PREFIX + "SwitchContractTest.keyboardSpaceTogglesEachPresentationOnce",
    PREFIX + "SwitchContractTest.lightLtrContract",
    PREFIX + "SwitchContractTest.darkRtlLargeTextReducedMotionContract",
    PREFIX + "InstrumentReliefStudyTest.sliderLight",
    PREFIX + "InstrumentReliefStudyTest.sliderDark",
    PREFIX + "InstrumentReliefStudyTest.sliderRtlLargeText",
    PREFIX + "InstrumentReliefStudyTest.crownLight",
    PREFIX + "InstrumentReliefStudyTest.crownDark",
    PREFIX + "InstrumentReliefStudyTest.crownRtlLargeText",
    PREFIX + "MenuOriginStudyTest.polishedLight",
    PREFIX + "MenuOriginStudyTest.polishedDark",
    PREFIX + "MenuOriginStudyTest.polishedRtlLargeTextReducedMotion",
    PREFIX + "MenuOriginStudyTest.polishedLongMenuReachesLastActionAtAllCorners",
    PREFIX + "MenuOriginStudyTest.morphLight",
    PREFIX + "MenuOriginStudyTest.morphDark",
    PREFIX + "MenuOriginStudyTest.morphRtlLargeTextReducedMotion",
    PREFIX + "MenuOriginStudyTest.morphLongMenuReachesLastActionAtAllCorners",
    PREFIX + "MenuOriginStudyTest.light",
    PREFIX + "MenuOriginStudyTest.dark",
    PREFIX + "MenuOriginStudyTest.rtlLargeTextReducedMotion",
    PREFIX + "MenuOriginStudyTest.longMenuReachesLastActionAtAllCorners",
    PREFIX + "InstrumentReliefStudyTest.dialLight",
    PREFIX + "InstrumentReliefStudyTest.dialDark",
    PREFIX + "InstrumentReliefStudyTest.dialRtlLargeText",
    PREFIX + "ButtonPressureStudyTest.light",
    PREFIX + "ButtonPressureStudyTest.unifiedLight",
    PREFIX + "ButtonPressureStudyTest.unifiedDark",
    PREFIX + "ButtonPressureStudyTest.dark",
    PREFIX + "ButtonPressureStudyTest.reducedMotionLargeText",
    PREFIX + "SwitchReliefStudyTest.light",
    PREFIX + "SwitchReliefStudyTest.dark",
    PREFIX + "SwitchVisualFixtureTest.light",
    PREFIX + "SwitchVisualFixtureTest.dark",
    PREFIX + "SwitchVisualFixtureTest.rtlLargeTextCustomPalette",
    PREFIX + "RenderPlanStudyTest.light",
    PREFIX + "RenderPlanStudyTest.dark",
    PREFIX + "VisualFixtureTest.dark",
    PREFIX + "VisualFixtureTest.light",
    PREFIX + "SwitchHapticContractTest.exactlyOnePulsePerValidChangeAndNoneOnCancelOrDisabled",
    PREFIX + "SwitchHapticContractTest.reconciledIntentRejectsVetoAndConfirmsEachAcceptedToggle",
}


def verify(directory):
    required = REQUIRED
    files = sorted(directory.rglob("TEST-*.xml"))
    if not files:
        raise ValueError("No AGP JUnit XML reports")
    results = {}
    for path in files:
        for case in ET.parse(path).getroot().iter("testcase"):
            name = case.attrib.get("classname", "") + "." + case.attrib.get("name", "")
            status = next((tag for tag in ("failure", "error", "skipped") if case.find(tag) is not None), "passed")
            results.setdefault(name, []).append(status)
    absent = sorted(required - results.keys())
    if absent:
        raise ValueError("Missing required tests: " + ", ".join(absent))
    bad = sorted(name for name, statuses in results.items() if any(s != "passed" for s in statuses))
    if bad:
        raise ValueError("Non-passing device tests: " + ", ".join(bad))
    return {"required": sorted(required), "passed": sorted(results), "reports": len(files)}

def main():
    p = argparse.ArgumentParser()
    p.add_argument("directory", type=Path)
    p.add_argument("--out", type=Path, required=True)
    a = p.parse_args()
    try:
        summary = verify(a.directory)
    except (ValueError, ET.ParseError, OSError) as exc:
        raise SystemExit(str(exc)) from exc
    a.out.parent.mkdir(parents=True, exist_ok=True)
    a.out.write_text(json.dumps(summary, indent=2) + "\n")
    print(f"Device report: {len(summary['required'])} required cases, {len(summary['passed'])} distinct passing cases")

if __name__ == "__main__":
    main()
