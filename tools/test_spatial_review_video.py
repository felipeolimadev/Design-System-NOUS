"""Pure regression checks for selection validation; no emulator or network."""
import importlib.util
import subprocess
import tempfile
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path
from unittest.mock import patch

spec = importlib.util.spec_from_file_location("review_video", Path(__file__).with_name("spatial-review-video.py"))
video = importlib.util.module_from_spec(spec)
spec.loader.exec_module(video)


class HierarchyTest(unittest.TestCase):
    def test_shell_error_payload_is_retried_on_a_fresh_dump(self):
        valid = '<hierarchy><node package="com.android.launcher3"/></hierarchy>'
        unavailable = "cat: /data/local/tmp/nous-motion-window.xml: No such file or directory"
        report = subprocess.CompletedProcess([], 0, "", "ERROR: null root node")
        with patch.object(video, "adb", side_effect=["", unavailable, "", valid]) as adb, \
             patch.object(video.subprocess, "run", return_value=report) as dumps, \
             patch.object(video.time, "sleep"):
            root = video.hierarchy()
        self.assertEqual(root.find("node").get("package"), "com.android.launcher3")
        self.assertEqual(dumps.call_count, 2)
        self.assertEqual([c.args for c in adb.call_args_list].count(("shell", "rm", "-f", video.DUMP)), 2)

    def test_diagnostics_keep_stderr_and_cat_output_when_all_dumps_fail(self):
        report = subprocess.CompletedProcess([], 0, "", "ERROR: null root node")
        with patch.object(video, "adb", side_effect=["", "cat: file missing"] * 4), \
             patch.object(video.subprocess, "run", return_value=report) as dumps, \
             patch.object(video.time, "sleep"):
            with self.assertRaisesRegex(RuntimeError, "ERROR: null root node.*cat: file missing"):
                video.hierarchy()
        self.assertEqual(dumps.call_count, 4)


class SelectionReviewTest(unittest.TestCase):
    def node(self, xml):
        return ET.fromstring(xml)

    def test_checked_or_selected_is_recognized(self):
        for attribute in ("checked", "selected"):
            with self.subTest(attribute=attribute):
                self.assertTrue(video.selection_is_active(self.node(f'<node {attribute}="true"/>'), "Salvos"))

    def test_label_is_not_enough(self):
        self.assertFalse(video.selection_is_active(self.node('<node text="Salvos" checked="false"/>'), "Salvos"))

    def test_checkmark_is_specific_to_choice(self):
        n = self.node('<node><node text="✓ Salvos"/></node>')
        self.assertTrue(video.selection_is_active(n, "Salvos"))
        self.assertFalse(video.selection_is_active(n, "Todos"))

    def selection_tree(self, active=("Todos",)):
        root = ET.Element("hierarchy")
        for label, key in video.CHOICE_TAGS.items():
            ET.SubElement(root, "node", {
                "package": video.PKG, "resource-id": "p0-living-choice-" + key,
                "text": label, "clickable": "true", "enabled": "true",
                "selected": str(label in active).lower()
            })
        return root

    def test_exact_tagged_selection_requires_exclusive_state(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(video, "OUT", Path(tmp)), \
             patch.object(video, "hierarchy", return_value=self.selection_tree(("Todos", "Lidos"))):
            with self.assertRaisesRegex(RuntimeError, "uniquely select"):
                video.assert_selected("Todos")
            self.assertTrue((Path(tmp) / "selection-all-hierarchy.xml").is_file())

    def test_tagged_selection_ignores_unrelated_selected_ancestor(self):
        root = self.selection_tree(("Salvos",))
        ET.SubElement(root, "node", {"package": video.PKG, "text": "Todos", "selected": "true"})
        self.assertEqual(video.selection_states(root), {"Todos": False, "Lidos": False, "Salvos": True})

    def test_checked_radio_without_click_action_is_valid(self):
        root = self.selection_tree()
        root[0].attrib.update(checked="true", selected="false", clickable="false")
        self.assertEqual(video.selection_states(root), {"Todos": True, "Lidos": False, "Salvos": False})

    def test_unselected_radio_without_click_action_fails(self):
        root = self.selection_tree()
        root[1].attrib.update(checked="false", clickable="false")
        with self.assertRaisesRegex(RuntimeError, "not actionable"):
            video.selection_states(root)

    def test_missing_tag_is_not_inferred_from_label(self):
        root = self.selection_tree()
        root[0].attrib.pop("resource-id")
        with self.assertRaisesRegex(RuntimeError, "Expected one accessibility node"):
            video.selection_states(root)

    def test_isolated_launch_validates_variant_and_initial_selection(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(video, "OUT", Path(tmp)), \
             patch.object(video, "adb", side_effect=["", "Status: ok"]) as adb, \
             patch.object(video, "find") as find, patch.object(video, "assert_selected") as selected:
            video.prepare_living_variant(2, "C · Tátil")
            adb.assert_any_call("shell", "am", "force-stop", video.PKG)
            adb.assert_any_call("shell", "am", "start", "-W", "-n",
                                video.PKG + "/.LivingSelectionReviewActivity", "--ei", "variant", "2")
            find.assert_any_call("C · Tátil", attempts=4)
            selected.assert_called_once_with("Todos")

    def test_failed_launch_is_not_accepted(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(video, "OUT", Path(tmp)), \
             patch.object(video, "adb", side_effect=["", "Error: activity not found"]):
            with self.assertRaises(RuntimeError):
                video.prepare_living_variant(0, "A · Imediata")

    def test_anr_is_not_treated_as_missing_label_or_scrolled(self):
        dialog = self.node('<hierarchy><node package="android" text="NOUS Spatial Sample isn\'t responding"/></hierarchy>')
        with tempfile.TemporaryDirectory() as tmp, patch.object(video, "OUT", Path(tmp)), \
             patch.object(video, "hierarchy", return_value=dialog) as hierarchy, \
             patch.object(video, "adb", return_value="") as adb, \
             patch.object(video.time, "sleep") as sleep:
            with self.assertRaisesRegex(RuntimeError, "Android ANR"):
                video.find("Criar", scroll="both")
            hierarchy.assert_called_once()
            sleep.assert_not_called()
            self.assertFalse(any("swipe" in c.args for c in adb.call_args_list))
            self.assertTrue((Path(tmp) / "last-anr-events.txt").is_file())
            self.assertTrue((Path(tmp) / "last-anr-traces.txt").is_file())

    def test_non_system_message_is_not_anr(self):
        video.check_foreground_anr(self.node('<node package="com.example" text="Service is not responding"/>'))


if __name__ == "__main__":
    unittest.main()
