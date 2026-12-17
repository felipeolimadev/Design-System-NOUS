import tempfile
import unittest
import pathlib
import xml.etree.ElementTree as ET
from unittest.mock import call, patch
import catalog_visual_review as lab

class SearchBackButtonTest(unittest.TestCase):
    def test_search_closes_with_one_persistent_topbar_back_action(self):
        actions=[]
        lab.dismiss_search_with_back_action(actions.append, lambda label: None)
        self.assertEqual(actions,["Back"])

    def test_dock_uses_family_header_back_when_topbar_is_absent(self):
        actions=[]
        lab.dismiss_search_with_back_action(actions.append, lambda label: None, "Back to catalogue")
        self.assertEqual(actions,["Back to catalogue"])

    def test_search_back_must_remove_both_navigation_actions(self):
        actions=[]
        with self.assertRaisesRegex(AssertionError,"Back action did not dismiss SearchBar"):
            lab.dismiss_search_with_back_action(actions.append,
                lambda label: object() if label=="Next" else None)
        self.assertEqual(actions,["Back"])


class LabLaunchTest(unittest.TestCase):
    def test_launcher_anr_relaunch_preserves_extra(self):
        anr = ET.fromstring('<hierarchy><node package="android" resource-id="android:id/alertTitle" text="Quickstep isn&apos;t responding"/><node package="android" resource-id="android:id/aerr_close" bounds="[0,0][20,20]"/></hierarchy>')
        ready = ET.fromstring('<hierarchy><node package="com.nous.catalog.artefact" text="Run baseline"/><node package="com.nous.catalog.artefact" text="Run candidate"/></hierarchy>')
        def shell(*args):
            if args[:2] == ("pm", "path"):
                return "package:/data/app/com.nous.catalog.artefact/base.apk"
            if args[:2] == ("dumpsys", "window"):
                return "mCurrentFocus=Window{1 u0 Application Not Responding: com.android.launcher3}"
            return "Status: ok"
        with tempfile.TemporaryDirectory() as tmp, patch.object(lab.ui,"out",pathlib.Path(tmp)), patch.object(lab.ui,"tree",side_effect=[anr,ready]), patch.object(lab.ui,"shell",side_effect=shell) as shell_mock, patch.object(lab.time,"sleep"):
            lab.launch_lab("dark","export_lab",("Run baseline","Run candidate"))
            starts=[c.args for c in shell_mock.call_args_list if c.args[:2]==("am","start")]
            self.assertEqual(len(starts),2)
            self.assertTrue(all(c[-3:]==("--ez","export_lab","true") for c in starts))

    def test_catalog_launch_without_extra_uses_native_header(self):
        ready = ET.fromstring('<hierarchy><node package="com.nous.catalog.artefact" text="DESIGN SYSTEM"/><node package="com.nous.catalog.artefact" content-desc="Style"/></hierarchy>')
        def shell(*args):
            return "package:/data/app/com.nous.catalog.artefact/base.apk" if args[:2] == ("pm", "path") else "Status: ok"
        with tempfile.TemporaryDirectory() as tmp, patch.object(lab.ui,"out",pathlib.Path(tmp)), patch.object(lab.ui,"tree",return_value=ready), patch.object(lab.ui,"shell",side_effect=shell) as shell_mock, patch.object(lab.time,"sleep"):
            lab.launch_lab("light",None,("DESIGN SYSTEM","Style"))
            starts=[c.args for c in shell_mock.call_args_list if c.args[:2]==("am","start")]
            self.assertEqual(starts,[("am","start","-W","-n",lab.ui.activity)])

    def test_launcher_anr_window_without_focus(self):
        dump = """  Window #5 Window{abc u0 Application Not Responding: com.android.launcher3}:
    mOwnerUid=1000 showForAllUsers=true package=android appop=SYSTEM_ALERT_WINDOW
    mViewVisibility=0x0 mHaveFrame=true mObscured=false
    mHasSurface=true isReadyForDisplay()=true
      Surface: shown=true
    isOnScreen=true
    isVisible=true
"""
        self.assertTrue(lab.confirmed_launcher_anr(dump))
        self.assertFalse(lab.confirmed_launcher_anr(dump.replace("com.android.launcher3",lab.ui.pkg)))
        self.assertFalse(lab.confirmed_launcher_anr(dump.replace("isVisible=true","isVisible=false")))
        self.assertFalse(lab.confirmed_launcher_anr(dump.replace("mObscured=false","mObscured=true")))
        self.assertFalse(lab.confirmed_launcher_anr(dump+dump.replace("#5","#6").replace("com.android.launcher3",lab.ui.pkg)))

    def test_diagnostics_continue_after_capture_failure(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(lab.ui,"out",pathlib.Path(tmp)), patch.object(lab.ui,"capture",side_effect=RuntimeError("no tree")), patch.object(lab.ui,"adb",return_value="logs"), patch.object(lab.ui,"shell",return_value="state"):
            lab.save_diagnostics("failure")
            for name in ("logcat","activity","window"):
                self.assertTrue((pathlib.Path(tmp)/("failure-"+name+".txt")).is_file())

    def test_launcher_home_retries_activity_without_sending_menu_key(self):
        home = ET.fromstring('<hierarchy><node package="com.android.launcher3" text="Wallpaper &amp; style"/></hierarchy>')
        ready = ET.fromstring('<hierarchy><node package="com.nous.catalog.artefact" text="Theme foundation"/></hierarchy>')
        def shell(*args):
            if args[:2] == ("pm", "path"):
                return "package:/data/app/com.nous.catalog.artefact/base.apk"
            if args[:1] == ("monkey",):
                return "Events injected: 1"
            return "Status: ok"
        with tempfile.TemporaryDirectory() as tmp, \
                patch.object(lab.ui,"out",pathlib.Path(tmp)), \
                patch.object(lab.ui,"tree",side_effect=[home,ready]), \
                patch.object(lab.ui,"shell",side_effect=shell) as shell_mock, \
                patch.object(lab.time,"sleep"):
            lab.launch_lab("light","theme_lab",("Theme foundation",))
        starts=[c.args for c in shell_mock.call_args_list if c.args[:2]==("am","start")]
        monkeys=[c.args for c in shell_mock.call_args_list if c.args[:1]==("monkey",)]
        self.assertEqual(len(starts),2)
        self.assertEqual(len(monkeys),1)
        self.assertNotIn(("input","keyevent","82"), [c.args for c in shell_mock.call_args_list])

    def test_launch_lab_fails_fast_if_catalog_package_is_not_installed(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(lab.ui,"out",pathlib.Path(tmp)), patch.object(lab.ui,"shell",return_value="") as shell:
            with self.assertRaisesRegex(RuntimeError,"not installed"):
                lab.launch_lab("light","theme_lab",("Theme foundation",))
        self.assertIn(("pm","path",lab.ui.pkg), [c.args for c in shell.call_args_list])


class TabSemanticsTest(unittest.TestCase):
    def tree(self, selected="Read"):
        root=ET.Element("hierarchy")
        for i,label in enumerate(("Read","Notes","Index")):
            bounds=f"[{i*100},0][{(i+1)*100},100]"
            parent=ET.SubElement(root,"node",{"package":lab.ui.pkg,"bounds":bounds,
                "focusable":"true","enabled":"true","selected":str(label==selected).lower(),
                "clickable":str(label!=selected).lower()})
            ET.SubElement(parent,"node",{"package":lab.ui.pkg,"bounds":bounds,"content-desc":label,
                "focusable":"false","selected":"false","clickable":"false"})
        return root

    def test_split_virtual_nodes_resolve_real_actions(self):
        self.assertEqual(set(lab.verify_tab_semantics(self.tree(),"Read")),{"Read","Notes","Index"})
        lab.verify_tab_semantics(self.tree("Notes"),"Notes")

    def test_duplicate_label_rejected(self):
        root=self.tree()
        ET.SubElement(root,"node",{"package":lab.ui.pkg,"content-desc":"Read"})
        with self.assertRaises(AssertionError):
            lab.verify_tab_semantics(root,"Read")

    def test_missing_click_action_rejected(self):
        root=self.tree()
        root[1].set("clickable","false")
        with self.assertRaises(AssertionError):
            lab.verify_tab_semantics(root,"Read")

    def test_wrong_selection_rejected(self):
        with self.assertRaises(AssertionError):
            lab.verify_tab_semantics(self.tree("Notes"),"Read")

class TabFrameRatesTest(unittest.TestCase):
    def sample(self):
        return dict(valid_frames=10,raw_callbacks=20,duplicate_callbacks=10,lost_callbacks=0,
            missing_identity=0,conflicts=0,canonical_frames=10,captures=30,native_effects=50,
            pixels=1000,record_ns=100,primary=10,tonal=10,capsule=10)

    def test_counts_canonical_frames_not_raw_callbacks(self):
        result=lab.tab_frame_rates(self.sample())
        self.assertTrue(result["complete"])
        self.assertEqual(result["per_valid_window_frame"]["captures"],3)

    def test_refuses_incomplete_or_conflicting_denominator(self):
        for key in ("lost_callbacks","missing_identity","conflicts"):
            row=self.sample()
            row[key]=1
            result=lab.tab_frame_rates(row)
            self.assertFalse(result["complete"])
            self.assertIsNone(result["per_valid_window_frame"])

    def test_refuses_first_draw_or_missing_callback_counts(self):
        for key in ("valid_frames","canonical_frames","raw_callbacks"):
            row=self.sample()
            row[key]-=1
            self.assertFalse(lab.tab_frame_rates(row)["complete"])

class FeedbackKeyboardTest(unittest.TestCase):
    def tree(self, focused=True, package=None):
        package=package or lab.ui.pkg
        root=ET.Element("hierarchy")
        node=ET.SubElement(root,"node",{"package":package,"focused":str(focused).lower()})
        ET.SubElement(node,"node",{"package":package,"text":"Focus editorial"})
        return root

    def test_focus_requires_actual_focused_target(self):
        self.assertTrue(lab.has_keyboard_focus(self.tree(),"Focus editorial"))
        self.assertFalse(lab.has_keyboard_focus(self.tree(False),"Focus editorial"))
        self.assertFalse(lab.has_keyboard_focus(self.tree(package="android"),"Focus editorial"))
        self.assertFalse(lab.has_keyboard_focus(self.tree(),"Focus spatial"))

    def test_keyboard_activation_uses_tab_then_enter(self):
        with patch.object(lab.ui,"tree",side_effect=[self.tree(False),self.tree()]), patch.object(lab.ui,"shell") as shell, patch.object(lab.time,"sleep"):
            lab.keyboard_activate("Focus editorial")
            self.assertEqual([c.args[-1] for c in shell.call_args_list],["KEYCODE_TAB","KEYCODE_ENTER"])

    def test_keyboard_activation_fails_when_target_unreachable(self):
        with patch.object(lab.ui,"tree",return_value=self.tree(False)), patch.object(lab.ui,"shell") as shell, patch.object(lab.time,"sleep"):
            with self.assertRaises(AssertionError):
                lab.keyboard_activate("Focus editorial",max_tabs=2)
            self.assertNotIn("KEYCODE_ENTER",[c.args[-1] for c in shell.call_args_list])

class SelectionAccessibilityTest(unittest.TestCase):
    def tree(self, checked):
        root=ET.Element("hierarchy")
        radio=ET.SubElement(root,"node",{"package":lab.ui.pkg,"class":"android.widget.RadioButton",
            "checkable":"true","checked":str(checked).lower(),"selected":"false"})
        ET.SubElement(radio,"node",{"package":lab.ui.pkg,"content-desc":"Editorial choice"})
        ET.SubElement(root,"node",{"package":lab.ui.pkg,"class":"android.widget.SeekBar",
            "content-desc":"Editorial adjustment"})
        return root

    def test_radio_state_and_adjustable_role(self):
        lab.verify_radio_state(self.tree(True),"Editorial choice",True)
        lab.verify_radio_state(self.tree(False),"Editorial choice",False)
        lab.selection_accessible_node(self.tree(True),"Editorial adjustment","android.widget.SeekBar")

    def test_wrong_state_and_missing_role_fail(self):
        with self.assertRaises(AssertionError):
            lab.verify_radio_state(self.tree(False),"Editorial choice",True)
        with self.assertRaises(AssertionError):
            lab.selection_accessible_node(self.tree(True),"Spatial adjustment","android.widget.SeekBar")

class SplitRadioSemanticsTest(unittest.TestCase):
    def tree(self, checked=True):
        root=ET.Element("hierarchy")
        owner=ET.SubElement(root,"node",{"package":lab.ui.pkg,"focusable":"true",
            "enabled":"true","checkable":"true","checked":str(checked).lower(),
            "bounds":"[0,0][132,132]"})
        ET.SubElement(owner,"node",{"package":lab.ui.pkg,"content-desc":"Editorial choice",
            "bounds":"[16,16][115,115]"})
        ET.SubElement(owner,"node",{"package":lab.ui.pkg,"class":"android.widget.RadioButton",
            "bounds":"[16,16][115,115]"})
        return root

    def test_split_role_and_state_owner(self):
        lab.verify_radio_state(self.tree(True),"Editorial choice",True)
        lab.verify_radio_state(self.tree(False),"Editorial choice",False)

    def test_rejects_unrelated_role_or_missing_state(self):
        for attr,val in (("bounds","[20,20][100,100]"),("class","android.view.View")):
            root=self.tree()
            root[0][1].set(attr,val)
            with self.assertRaises(AssertionError):
                lab.verify_radio_state(root,"Editorial choice",True)
        root=self.tree(False)
        root[0].set("checkable","false")
        with self.assertRaises(AssertionError):
            lab.verify_radio_state(root,"Editorial choice",False)

    def test_rejects_duplicate_role_and_label_outside_target(self):
        root=self.tree()
        root[0].append(ET.Element("node",root[0][1].attrib))
        with self.assertRaises(AssertionError):
            lab.verify_radio_state(root,"Editorial choice",True)
        root=self.tree()
        root[0].set("bounds","[30,30][90,90]")
        with self.assertRaises(AssertionError):
            lab.verify_radio_state(root,"Editorial choice",True)

class ToggleDragTest(unittest.TestCase):
    def tree(self, bounds="[805,515][981,647]"):
        root=ET.Element("hierarchy")
        ET.SubElement(root,"node",{"package":lab.ui.pkg,"content-desc":"Editorial toggle","bounds":bounds})
        return root

    def test_both_directions_start_at_thumb(self):
        on=lab.toggle_drag_coordinates(self.tree(),"Editorial toggle",True)
        off=lab.toggle_drag_coordinates(self.tree(),"Editorial toggle",False)
        self.assertEqual(on,(921,581,840,581))
        self.assertEqual(off,(865,581,946,581))

    def test_rejects_ambiguous_or_invalid_bounds(self):
        tree=self.tree()
        tree.append(ET.Element("node",tree[0].attrib))
        with self.assertRaises(AssertionError):
            lab.toggle_drag_coordinates(tree,"Editorial toggle",True)
        with self.assertRaises(AssertionError):
            lab.toggle_drag_coordinates(self.tree("[0,0][0,10]"),"Editorial toggle",True)

class DisabledActionSemanticsTest(unittest.TestCase):
    def tree(self, **overrides):
        root=ET.Element("hierarchy")
        bounds="[0,0][200,48]"
        ET.SubElement(root,"node",{"package":lab.ui.pkg,"bounds":bounds,
                                   "content-desc":"Unavailable action"})
        attrs={"package":lab.ui.pkg,"bounds":bounds,"class":"android.widget.Button",
               "enabled":"false","clickable":"false","focusable":"false","focused":"false"}
        attrs.update(overrides)
        ET.SubElement(root,"node",attrs)
        return root

    def test_split_role_resolved(self):
        self.assertEqual(lab.verify_disabled_action(self.tree(),"Unavailable action")["enabled"],"false")

    def split_virtual_tree(self, owner_enabled="false", role_enabled="true", **overrides):
        root=ET.Element("hierarchy")
        bounds="[0,0][200,48]"
        attrs={"package":lab.ui.pkg,"bounds":bounds,"enabled":owner_enabled,
               "clickable":"false","focusable":"false","focused":"false",
               "class":"android.view.View"}
        parent=ET.SubElement(root,"node",attrs)
        ET.SubElement(parent,"node",{**attrs,"enabled":"true","content-desc":"Unavailable action"})
        ET.SubElement(parent,"node",{**attrs,"enabled":role_enabled,
                                     "class":"android.widget.Button",**overrides})
        return root

    def test_real_owner_disabled_with_virtual_role_enabled(self):
        report=lab.verify_disabled_action(self.split_virtual_tree(),"Unavailable action")
        self.assertEqual(report["enabled"],"false")
        self.assertEqual(report["roleNodeEnabled"],"true")

    def test_enabled_owner_or_interactive_virtual_child_rejected(self):
        for tree in (self.split_virtual_tree(owner_enabled="true"),
                     self.split_virtual_tree(clickable="true"),
                     self.split_virtual_tree(focusable="true")):
            with self.assertRaises(AssertionError):
                lab.verify_disabled_action(tree,"Unavailable action")

    def test_legacy_enabled_rejected(self):
        with self.assertRaises(AssertionError):
            lab.verify_disabled_action(self.tree(enabled="true"),"Unavailable action")

    def test_interaction_or_focus_rejected(self):
        for key in ("clickable","focusable","focused"):
            with self.subTest(key=key), self.assertRaises(AssertionError):
                lab.verify_disabled_action(self.tree(**{key:"true"}),"Unavailable action")

class CatalogRowTargetTest(unittest.TestCase):
    def tree(self, inner, enabled="true"):
        return ET.fromstring(f'<hierarchy><node package="{lab.ui.pkg}" clickable="true" enabled="{enabled}" bounds="[55,629][1025,783]">{inner}</node></hierarchy>')

    def test_child_resolves_clickable_parent_bounds(self):
        t=self.tree(f'<node package="{lab.ui.pkg}" text="Buttons" clickable="false" bounds="[196,653][347,708]"/>')
        self.assertEqual(lab.catalog_row_target(t,"Buttons"),(55,629,1025,783))

    def test_disabled_or_foreign_label_not_selected(self):
        for t in (self.tree(f'<node package="{lab.ui.pkg}" text="Buttons"/>',enabled="false"),
                  self.tree('<node package="android" text="Buttons"/>')):
            self.assertIsNone(lab.catalog_row_target(t,"Buttons"))

    def test_ambiguous_rows_fail(self):
        t=ET.Element("hierarchy")
        for _ in range(2):
            t.append(self.tree(f'<node package="{lab.ui.pkg}" text="Buttons"/>')[0])
        with self.assertRaises(AssertionError):
            lab.catalog_row_target(t,"Buttons")

class CatalogThemeOverrideTest(unittest.TestCase):
    def test_requests_opposite_to_system(self):
        self.assertEqual(lab.explicit_theme_label("dark"),"Light")
        self.assertEqual(lab.explicit_theme_label("light"),"Dark")

    def test_rejects_unknown_system_theme(self):
        with self.assertRaises(ValueError):
            lab.explicit_theme_label("auto")

class CatalogOptionSelectedTest(unittest.TestCase):
    def test_selected_owner_and_unselected_owner(self):
        for selected in ("true","false"):
            t=ET.fromstring(f'<hierarchy><node package="{lab.ui.pkg}" clickable="true" selected="{selected}"><node package="{lab.ui.pkg}" text="Optical test"/></node></hierarchy>')
            self.assertEqual(lab.catalog_option_selected(t,"Optical test"),selected=="true")

    def test_unrelated_selected_node_does_not_pass(self):
        t=ET.fromstring(f'<hierarchy><node package="{lab.ui.pkg}" clickable="true" selected="true" text="Editorial"/><node package="{lab.ui.pkg}" clickable="true" selected="false" text="Optical test"/></hierarchy>')
        self.assertFalse(lab.catalog_option_selected(t,"Optical test"))

class MorphVideoCadenceTest(unittest.TestCase):
    def frames(self, *pts):
        return [{"best_effort_timestamp_time": p} for p in pts]

    def test_observed_irregular_intervals(self):
        r=lab.morph_video_cadence(self.frames("0", "0.016", "0.080", "0.300"))
        self.assertEqual(r["timingStatus"], "measured")
        self.assertEqual(r["frameCount"], 4)
        self.assertEqual(r["spanSeconds"], .3)
        self.assertEqual(r["medianIntervalMs"], 64)
        self.assertEqual(r["maxIntervalMs"], 220)
        self.assertEqual(r["intervalsOver50ms"], 2)
        self.assertEqual(r["intervalsOver100ms"], 1)
        self.assertEqual(r["transitionCoverage"], "unverified")

    def test_missing_or_nonfinite_pts_never_estimated(self):
        for frames in ([], self.frames("1"), self.frames("0", "N/A"), self.frames("0", "nan"), [{}, {}]):
            r=lab.morph_video_cadence(frames)
            self.assertEqual(r["timingStatus"], "insufficient")
            self.assertIsNone(r["maxIntervalMs"])

    def test_duplicates_and_regressions_not_silently_sorted(self):
        for pts in (("0","0"), ("1","0")):
            r=lab.morph_video_cadence(self.frames(*pts))
            self.assertEqual(r["timingStatus"], "non-monotonic")
            self.assertEqual(r["nonIncreasingIntervals"], 1)
            self.assertIsNone(r["spanSeconds"])

    def test_failed_probe_keeps_explicit_unverified_status(self):
        with patch.object(lab.subprocess,"check_output",side_effect=FileNotFoundError()):
            r=lab.probe_morph_video(pathlib.Path("missing.mp4"))
        self.assertEqual(r["timingStatus"], "probe-unavailable-or-failed")
        self.assertEqual(r["transitionCoverage"], "unverified")



class ProductProfileFoundationReviewTest(unittest.TestCase):
    def test_parses_profile_measurement_and_shared_hit_target(self):
        self.assertEqual(lab.parse_profile_measurement(
            "Hub row: 52dp | field: 56dp | hit target: 48dp"),
            {"profile":"Hub","row_dp":52,"field_dp":56,"hit_target_dp":48})
        self.assertEqual(lab.parse_profile_measurement(
            "Updates row: 48dp | field: 60dp | hit target: 48dp"),
            {"profile":"Updates","row_dp":48,"field_dp":60,"hit_target_dp":48})

    def test_rejects_unknown_profile_units_and_fractional_layout(self):
        for text in (
            "Unknown row: 52dp | field: 56dp | hit target: 48dp",
            "Hub row: 52 px | field: 56 px | hit target: 48 px",
            "Hub row: 52.5dp | field: 56dp | hit target: 48dp",
            "Hub row: 52dp | field: 56dp | hit target: 44dp extra",
        ):
            with self.subTest(text=text):
                self.assertIsNone(lab.parse_profile_measurement(text))

    def test_profile_list_is_complete_and_ordered(self):
        self.assertEqual(lab.PROFILE_NAMES, ("Hub", "Orbit", "Lens", "Folio", "Updates"))

    def test_node_bounds_and_viewport_visibility(self):
        visible = ET.Element("node", {"bounds":"[100,200][300,400]"})
        above = ET.Element("node", {"bounds":"[100,-20][300,80]"})
        self.assertEqual(lab.node_bounds(visible), (100,200,300,400))
        self.assertTrue(lab.visible_on_screen(visible, 1080, 2400))
        self.assertFalse(lab.visible_on_screen(above, 1080, 2400))
        self.assertFalse(lab.visible_on_screen(ET.Element("node"), 1080, 2400))

    def test_profile_measurements_enforce_shared_geometry(self):
        heights = {
            name: {"profile":name,"row_dp":56,"field_dp":56,"hit_target_dp":48}
            for name in lab.PROFILE_NAMES
        }
        self.assertTrue(lab.validate_profile_heights(heights))

    def test_profile_measurements_reject_short_or_divergent_components(self):
        heights = {
            name: {"profile":name,"row_dp":56,"field_dp":56,"hit_target_dp":48}
            for name in lab.PROFILE_NAMES
        }
        heights["Lens"]["field_dp"] = 44
        with self.assertRaisesRegex(AssertionError,"48dp"):
            lab.validate_profile_heights(heights)
        heights["Lens"]["field_dp"] = 56
        heights["Folio"]["row_dp"] = 60
        with self.assertRaisesRegex(AssertionError,"shared component geometry"):
            lab.validate_profile_heights(heights)

    def test_theme_capture_requests_all_five_profiles(self):
        with patch.object(lab,"launch_lab"), patch.object(lab,"select_profile") as select, \
                patch.object(lab.ui,"capture") as capture:
            lab.capture_theme("dark")
        self.assertEqual([call.args[0] for call in select.call_args_list], list(lab.PROFILE_NAMES))
        self.assertEqual([call.args[0] for call in capture.call_args_list],
            ["dark-profile-hub","dark-profile-orbit","dark-profile-lens","dark-profile-folio",
             "dark-profile-updates","dark-theme-foundation"])

    def test_combined_theme_and_spacing_flags_run_both_labs(self):
        def shell(*args):
            if args == ("getprop", "ro.kernel.qemu"):
                return "1"
            if args[:2] == ("pm", "path"):
                return "package:/data/app/com.nous.catalog.artefact/base.apk"
            return ""
        with patch.object(lab.sys, "argv", ["catalog_visual_review.py", "/tmp/nous-profile-review-unit", "--theme", "--spacing"]), \
                patch.object(lab.ui, "shell", side_effect=shell), \
                patch.object(lab.ui, "adb", return_value="Success"), patch.object(lab, "run_labs") as run:
            lab.main()
        self.assertEqual(run.call_args_list, [
            call(lab.capture_theme, "theme"),
            call(lab.capture_spacing, "spacing"),
        ])


if __name__=="__main__":
    unittest.main()
