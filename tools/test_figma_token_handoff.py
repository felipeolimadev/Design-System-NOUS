"""Regression checks for the non-mutating Figma handoff."""
import unittest
import generate_tokens as gen
import figma_token_handoff as handoff


class FigmaTokenHandoffTest(unittest.TestCase):
    def setUp(self):
        self.plan = handoff.build()
        self.records = {(c["name"], v["name"]): v for c in self.plan["collections"] for v in c["variables"]}

    def test_every_source_token_mapped_once(self):
        source = dict(handoff.leaves(gen.DATA))
        mapped = [m["source"] for v in self.records.values() for m in v["modes"].values()]
        self.assertEqual(len(mapped), len(set(mapped)))
        self.assertEqual(set(mapped), set(source))
        for v in self.records.values():
            for m in v["modes"].values():
                token = source[m["source"]]
                self.assertEqual(m["resolved"], handoff.literal(gen.resolve(m["source"]), token["$type"]))
                self.assertEqual("alias" in m, isinstance(token["$value"], str) and token["$value"].startswith("{"))

    def test_aliases_preserve_target_and_mode(self):
        for v in self.records.values():
            for mode, m in v["modes"].items():
                if "alias" not in m:
                    continue
                a = m["alias"]
                target = self.records[a["collection"], a["name"]]["modes"][mode]
                self.assertEqual(a["source"], target["source"])
                self.assertEqual(m["resolved"], target["resolved"])
                self.assertEqual(gen.token_at(m["source"])["$value"], "{" + a["source"] + "}")

    def test_collection_modes_and_reference_units(self):
        self.assertEqual(len(self.plan["collections"]), 6)
        for c in self.plan["collections"]:
            self.assertEqual(c["modes"], ["Light", "Dark"] if c["name"].endswith("/Colors") else ["Default"])
        for name, unit in (("spatialCandidate/editorial/displaySize", "sp"),
                           ("spatialCandidate/geometry/panelRadius", "dp"),
                           ("spatialCandidate/editorial/feedbackMillis", "ms"),
                           ("spatialCandidate/geometry/capsulePercent", "percent"),
                           ("spatialCandidate/editorial/technicalHeadlines", "0/1"),
                           ("spatialCandidate/typography/displayLargeTracking", "sp"),
                           ("spatialCandidate/material/frostDiffusion", "fraction")):
            self.assertEqual(self.records["component/Foundation", name]["androidUnit"], unit)

    def test_deterministic(self):
        self.assertEqual(self.plan, handoff.build())


if __name__ == "__main__":
    unittest.main()
