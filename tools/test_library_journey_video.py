import importlib.util
import json
import subprocess
import tempfile
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path
from unittest.mock import patch

spec=importlib.util.spec_from_file_location("journey",Path(__file__).with_name("library-journey-video.py"))
m=importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)

class TaggedTest(unittest.TestCase):
    def tree(self,extra=""):
        return ET.fromstring(f'<hierarchy><node package="{m.PKG}" resource-id="library-switch" bounds="[10,20][110,80]" checked="true"/>{extra}</hierarchy>')
    def test_real_tag_and_bounds(self):
        n,pt=m.tagged(self.tree(),"library-switch")
        self.assertEqual(pt,(60,50))
        self.assertEqual(n.get("checked"),"true")
    def test_other_package_cannot_match(self):
        extra='<node package="android" resource-id="library-switch" bounds="[0,0][10,10]"/>'
        self.assertEqual(m.tagged(self.tree(extra),"library-switch")[1],(60,50))
    def test_duplicate_and_missing_are_failures(self):
        extra=f'<node package="{m.PKG}" resource-id="library-switch" bounds="[0,0][10,10]"/>'
        with self.assertRaises(RuntimeError):m.tagged(self.tree(extra),"library-switch")
        with self.assertRaises(RuntimeError):m.tagged(self.tree(),"not-found")
    def test_empty_bounds_fail(self):
        root=self.tree()
        root[0].set("bounds","[0,0][0,0]")
        with self.assertRaises(RuntimeError):m.tagged(root,"library-switch")
class InstallOutputTest(unittest.TestCase):
    def test_real_streamed_install(self):
        self.assertTrue(m.install_succeeded("Performing Streamed Install\nSuccess\n"))
        self.assertTrue(m.install_succeeded("Success\n"))
    def test_failure_and_missing_success(self):
        for value in ("", "Performing Streamed Install", "Failure [INSTALL_FAILED]", "Success\nFailure", "Error: failure\nSuccess"):
            self.assertFalse(m.install_succeeded(value))

class LauncherTest(unittest.TestCase):
    def setUp(self):
        self.home_package = "com.android.launcher3"
        self.component = self.home_package + "/.Launcher"
        self.home = ET.fromstring(
            f'<hierarchy><node package="{self.home_package}" bounds="[0,0][1080,2400]"/></hierarchy>'
        )
        self.drawer = ET.fromstring(
            f'<hierarchy><node package="{self.home_package}" content-desc="{m.APP_LABEL}" '
            'enabled="true" bounds="[10,20][110,80]"/></hierarchy>'
        )
        self.resumed = f"topResumedActivity=ActivityRecord{{abc u0 {m.PKG}/.LibraryActivity t12}}"

    def launch(self, directory, activities):
        with patch.object(m.video, "OUT", directory), \
             patch.object(m.video, "hierarchy", side_effect=[self.home, self.drawer]), \
             patch.object(m.video, "adb", side_effect=[self.component, "", "<hierarchy/>", "", activities]) as adb, \
             patch.object(m, "observation") as observe, \
             patch.object(m.subprocess, "run", return_value=subprocess.CompletedProcess([], 0, "out", "err")):
            if activities == self.resumed:
                self.assertGreaterEqual(m.launch_library("launch", "library-search"), 0)
                self.assertEqual(observe.call_args.args[0], "library-search")
            else:
                with self.assertRaisesRegex(RuntimeError, "not the resumed Android activity"):
                    m.launch_library("launch", "library-search")
            return [c.args for c in adb.call_args_list]

    def test_launcher_drawer_swipe_then_exact_icon_tap_no_am_start(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            calls = self.launch(root, self.resumed)
            self.assertEqual(calls[1][:3], ("shell", "input", "swipe"))
            self.assertEqual(calls[3], ("shell", "input", "tap", "60", "50"))
            self.assertFalse(any("start" in c for c in calls))
            self.assertEqual(json.loads((root / "launch.json").read_text())["iconCenterPx"], [60, 50])

    def test_health_diagnostics_when_wrong_activity_resumed(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            self.launch(root, self.resumed.replace("LibraryActivity", "OtherActivity"))
            evidence = json.loads((root / "launch.json").read_text())
            self.assertIn("not the resumed", evidence["error"])
            self.assertEqual(evidence["logcat"]["stderr"], "err")


if __name__=="__main__":unittest.main()
