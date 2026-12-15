import tempfile
import unittest
import pathlib
import xml.etree.ElementTree as ET
from unittest.mock import patch
import catalog_visual_review as lab

class LabLaunchTest(unittest.TestCase):
    def test_launcher_anr_relaunch_preserves_extra(self):
        anr = ET.fromstring('<hierarchy><node package="android" resource-id="android:id/alertTitle" text="Quickstep isn&apos;t responding"/><node package="android" resource-id="android:id/aerr_close" bounds="[0,0][20,20]"/></hierarchy>')
        ready = ET.fromstring('<hierarchy><node package="com.nous.catalog.artefact" text="Run baseline"/><node package="com.nous.catalog.artefact" text="Run candidate"/></hierarchy>')
        with tempfile.TemporaryDirectory() as tmp, patch.object(lab.ui,"out",pathlib.Path(tmp)), patch.object(lab.ui,"tree",side_effect=[anr,ready]), patch.object(lab.ui,"shell",side_effect=lambda *a: "mCurrentFocus=Window{1 u0 Application Not Responding: com.android.launcher3}" if a[:2]==("dumpsys","window") else "Status: ok") as shell, patch.object(lab.time,"sleep"):
            lab.launch_lab("dark","export_lab",("Run baseline","Run candidate"))
            starts=[c.args for c in shell.call_args_list if c.args[:2]==("am","start")]
            self.assertEqual(len(starts),2)
            self.assertTrue(all(c[-3:]==("--ez","export_lab","true") for c in starts))

    def test_diagnostics_continue_after_capture_failure(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(lab.ui,"out",pathlib.Path(tmp)), patch.object(lab.ui,"capture",side_effect=RuntimeError("no tree")), patch.object(lab.ui,"adb",return_value="logs"), patch.object(lab.ui,"shell",return_value="state"):
            lab.save_diagnostics("failure")
            for name in ("logcat","activity","window"):
                self.assertTrue((pathlib.Path(tmp)/("failure-"+name+".txt")).is_file())

if __name__=="__main__":
    unittest.main()
