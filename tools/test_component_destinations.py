"""Keep the new functional index distinct from the legacy catalogue and runtime."""
from copy import deepcopy
import json
import unittest

from validate_component_destinations import ASSETS, ROOT, build_index, normalized
from reference_catalogue import detail


class DestinationContractTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.manifest = json.loads((ASSETS / "component-destinations.json").read_text(encoding="utf-8"))
        cls.tsv = (ASSETS / "figma-catalogue.tsv").read_text(encoding="utf-8")
        cls.web = json.loads((ROOT / "reference/web-components.json").read_text(encoding="utf-8"))
        cls.plan = (ROOT / "docs/NOUS-M3.md").read_text(encoding="utf-8")

    def build(self, manifest=None, tsv=None, web=None, live=False):
        return build_index(self.manifest if manifest is None else manifest,
                           self.tsv if tsv is None else tsv,
                           self.web if web is None else web, self.plan, live=live)

    def test_all_legacy_routes_and_nodes_preserved(self):
        index = self.build(live=True)
        specimens = [s for d in index["destinations"] for s in d["specimens"]]
        specimens += [a["specimen"] for a in index["auxiliary"]]
        rows = [line.split("\t") for line in self.tsv.splitlines() if line.strip()]
        self.assertEqual({s["route"] for s in specimens}, {f"components/{r[1]}.html" for r in rows})
        self.assertEqual({v["node"] for s in specimens for v in s["figma_variants"]}, {r[2] for r in rows})
        self.assertEqual({s["api"] for s in specimens if s["web_available"]}, set(self.web))
        self.assertEqual(index["counts"]["missing_destinations"], 9)
        self.assertEqual(index["counts"]["candidate_destinations"], 1)

    def test_new_candidate_has_no_fabricated_legacy_specimen(self):
        index = self.build(live=True)
        divider = next(d for d in index["destinations"] if d["id"] == "G25")
        self.assertEqual(divider["android_status"], "candidate_android")
        self.assertEqual(divider["candidate_apis"], ["NousDivider", "NousVerticalDivider"])
        self.assertEqual(divider["specimens"], [])
        self.assertIn("nousdivider", divider["search_terms"])
        manifest = deepcopy(self.manifest)
        manifest["destinations"][24]["candidate_apis"] = ["NousButton"]
        with self.assertRaisesRegex(ValueError, "candidate"):
            self.build(manifest)

    def test_no_false_runtime_or_specimen_claim(self):
        index = self.build()
        for d in index["destinations"]:
            if d["android_status"] == "missing":
                self.assertIsNone(d["example"])
                self.assertEqual(d["specimens"], [])
            self.assertFalse(any(s["web_available"] for s in d["specimens"]))
        switch = next(d for d in index["destinations"] if d["id"] == "G32")
        for term in ("Chave", "Interruptor", "Switch", "NousSwitch", "SpatialTactileSwitch"):
            self.assertIn(normalized(term), switch["search_terms"])

    def test_reference_uses_plain_language_names_and_preserves_variant_keys(self):
        index = self.build(live=True)
        switch = next(d for d in index["destinations"] if d["id"] == "G32")
        html = detail(index, switch, "../design.html")
        for api, label in switch["variant_labels"].items():
            selected = " selected" if api == switch["example"] else ""
            self.assertIn(f'<option value="{api}"{selected}>{label}</option>', html)
        manifest = deepcopy(self.manifest)
        manifest["destinations"][31]["variant_labels"]["UnrelatedApi"] = "Outro"
        with self.assertRaisesRegex(ValueError, "Invalid variant labels"):
            self.build(manifest)

    def test_rejects_duplicate_or_missing_destination(self):
        for mutate in (lambda m: m["destinations"].pop(),
                       lambda m: m["destinations"].__setitem__(1, m["destinations"][0])):
            manifest = deepcopy(self.manifest)
            mutate(manifest)
            with self.assertRaises(ValueError):
                self.build(manifest)

    def test_rejects_alias_collision_after_normalization(self):
        manifest = deepcopy(self.manifest)
        manifest["destinations"][0]["aliases"].append("  CHÁVE  ")
        with self.assertRaisesRegex(ValueError, "alias"):
            self.build(manifest)

    def test_rejects_orphan_duplicate_and_moved_api(self):
        for mutate in (lambda m: m["auxiliary"].pop(),
                       lambda m: m["auxiliary"].append(m["auxiliary"][0]),
                       lambda m: m["destinations"][0]["legacy"].append("NousButton")):
            manifest = deepcopy(self.manifest)
            mutate(manifest)
            with self.assertRaises(ValueError):
                self.build(manifest)

    def test_rejects_bad_legacy_node_and_web_inventory(self):
        rows = self.tsv.splitlines()
        rows[1] = rows[0]
        with self.assertRaisesRegex(ValueError, "node"):
            self.build(tsv="\n".join(rows))
        with self.assertRaisesRegex(ValueError, "WebAssembly"):
            self.build(web=self.web + ["NotAnAPI"])

    def test_rejects_wrong_group_and_fabricated_example(self):
        for key, value, index in (("group", "text", 0), ("example", "NousButton", 2)):
            manifest = deepcopy(self.manifest)
            manifest["destinations"][index][key] = value
            with self.assertRaises(ValueError):
                self.build(manifest)


if __name__ == "__main__":
    unittest.main()
