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
            f'<hierarchy><node package="{self.home_package}" resource-id="{self.home_package}:id/workspace" '
            f'bounds="[0,0][1080,2400]"/><node package="{self.home_package}" '
            f'resource-id="{self.home_package}:id/hotseat" bounds="[0,1873][1080,2400]"/></hierarchy>'
        )
        self.drawer = ET.fromstring(
            f'<hierarchy><node package="{self.home_package}" resource-id="{self.home_package}:id/apps_view" />'
            f'<node package="{self.home_package}" content-desc="{m.APP_LABEL}" '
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

    def test_all_apps_key_then_exact_icon_tap_no_am_start(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            calls = self.launch(root, self.resumed)
            self.assertEqual(calls[1], ("shell", "input", "keyevent", "KEYCODE_ALL_APPS"))
            self.assertEqual(calls[3], ("shell", "input", "tap", "60", "50"))
            self.assertFalse(any("start" in c for c in calls))
            self.assertEqual(json.loads((root / "launch.json").read_text())["iconCenterPx"], [60, 50])

    def test_pixel_fallback_swipes_above_hotseat(self):
        diagnostics = {}
        with patch.object(m.video, "hierarchy", side_effect=[self.home, self.home, self.drawer]), \
             patch.object(m.video, "adb") as adb:
            self.assertEqual(m.launcher_icon(self.home_package, diagnostics), (60, 50))
        adb.assert_any_call("shell", "input", "swipe", "540", "1760", "540", "449", "160")
        self.assertEqual(diagnostics["iconSource"], "all apps")

    def test_does_not_reuse_the_predicted_workspace_icon_during_drawer_transition(self):
        import copy
        pending = copy.deepcopy(self.home)
        ET.SubElement(pending, "node", {
            "package": self.home_package, "text": m.APP_LABEL,
            "content-desc": "Predicted app: " + m.APP_LABEL,
            "enabled": "true", "bounds": "[824,1873][997,2068]",
        })
        with patch.object(m.video, "hierarchy", side_effect=[self.home, pending, self.drawer]), \
             patch.object(m.video, "adb") as adb:
            self.assertEqual(m.launcher_icon(self.home_package, {}), (60, 50))
        adb.assert_any_call("shell", "input", "swipe", "540", "1760", "540", "449", "160")

    def test_pixel_workspace_popup_is_dismissed_before_the_shorter_swipe(self):
        popup = ET.fromstring(
            f'<hierarchy><node package="{self.home_package}" '
            f'resource-id="{self.home_package}:id/popup_container" bounds="[470,1250][1040,1675]" /></hierarchy>'
        )
        stages = [self.home, self.home, popup, self.home, self.drawer]
        diagnostics = {}
        with patch.object(m.video, "hierarchy", side_effect=stages), patch.object(m.video, "adb") as adb:
            self.assertEqual(m.launcher_icon(self.home_package, diagnostics), (60, 50))
        self.assertEqual([call.args for call in adb.call_args_list], [
            ("shell", "input", "keyevent", "KEYCODE_ALL_APPS"),
            ("shell", "input", "swipe", "540", "1760", "540", "449", "160"),
            ("shell", "input", "keyevent", "KEYCODE_BACK"),
            ("shell", "input", "swipe", "540", "1760", "540", "449", "110"),
        ])
        self.assertIn("dismissed launcher popup", diagnostics["drawerAttempt"])

    def test_only_real_all_apps_list_can_scroll(self):
        initial_drawer = ET.fromstring(
            f'<hierarchy><node package="{self.home_package}" scrollable="true" '
            f'resource-id="{self.home_package}:id/apps_list" bounds="[0,240][1080,2280]"/></hierarchy>'
        )
        with patch.object(m.video, "hierarchy", side_effect=[self.home, initial_drawer, self.drawer]), \
             patch.object(m.video, "adb") as adb:
            self.assertEqual(m.launcher_icon(self.home_package, {}), (60, 50))
        adb.assert_any_call("shell", "input", "swipe", "540", "1770", "540", "750", "350")

    def test_health_diagnostics_when_wrong_activity_resumed(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            self.launch(root, self.resumed.replace("LibraryActivity", "OtherActivity"))
            evidence = json.loads((root / "launch.json").read_text())
            self.assertIn("not the resumed", evidence["error"])
            self.assertEqual(evidence["logcat"]["stderr"], "err")


class ExpandedJourneyTest(unittest.TestCase):
    def run_with_reduction(self, checked):
        turns = []
        report = {}
        def record(name, journey):
            self.assertEqual(name, "library-examples-and-materials")
            journey(lambda label, **args: turns.append(label))
        def find(label, **args):
            return ET.Element("node", checked=checked), (50, 50)
        with patch.object(m.video, "record", side_effect=record), \
             patch.object(m.video, "find", side_effect=find), \
             patch.object(m, "observation") as observe, \
             patch.object(m, "save_checkpoint") as capture, \
             patch.object(m, "verify_recording") as verify:
            if checked == "true":
                m.expanded_journey(report)
                verify.assert_called_once_with("library-examples-and-materials")
            else:
                with self.assertRaisesRegex(RuntimeError, "Reduced motion did not become enabled"):
                    m.expanded_journey(report)
                verify.assert_not_called()
        return turns, [call.args[0] for call in observe.call_args_list], capture.call_count

    def test_compares_frost_and_optical_with_same_backdrop(self):
        actions, observations, captures = self.run_with_reduction("true")
        self.assertEqual(actions.count("Texto rolável"), 1)
        self.assertLess(actions.index("Vidro difuso"), actions.index("Vidro óptico"))
        self.assertEqual(observations.count("scene-precision-reset"), 2)
        self.assertEqual(observations[-2:], ["figma-material-10:4081"] * 2)
        self.assertEqual(captures, 5)

    def test_requires_actual_motion_preference_change(self):
        actions, _, captures = self.run_with_reduction("false")
        self.assertIn("Reduzir movimento", actions)
        self.assertNotIn("Concluir", actions)
        self.assertEqual(captures, 4)


if __name__=="__main__":unittest.main()
