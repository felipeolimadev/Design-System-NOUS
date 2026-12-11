import tempfile
import unittest
from pathlib import Path
from xml.etree import ElementTree as ET
from verify_device_test_report import REQUIRED, M02_REQUIRED, verify

class DeviceReportTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)

    def write_report(self, omit=None, status=None, extra_failure=False):
        root = ET.Element("testsuites")
        suite = ET.SubElement(root, "testsuite")
        for name in sorted(REQUIRED):
            if name == omit:
                continue
            cls, method = name.rsplit(".", 1)
            case = ET.SubElement(suite, "testcase", classname=cls, name=method)
            if status and name == sorted(REQUIRED)[0]:
                ET.SubElement(case, status)
        if extra_failure:
            ET.SubElement(ET.SubElement(suite, "testcase", classname="Unexpected", name="case"), "failure")
        ET.ElementTree(root).write(self.root / "TEST-fixture.xml")
    def test_complete(self):
        self.write_report()
        self.assertEqual(set(verify(self.root)["passed"]), REQUIRED)
    def test_candidate_requires_haptic_contract(self):
        self.write_report()
        with self.assertRaisesRegex(ValueError, "Missing required"):
            verify(self.root, candidate=True)
        path = self.root / "TEST-fixture.xml"
        tree = ET.parse(path)
        suite = next(tree.getroot().iter("testsuite"))
        for name in M02_REQUIRED:
            cls, method = name.rsplit(".", 1)
            ET.SubElement(suite, "testcase", classname=cls, name=method)
        tree.write(path)
        self.assertEqual(set(verify(self.root, candidate=True)["passed"]), REQUIRED | M02_REQUIRED)

    def test_missing(self):
        self.write_report(omit=sorted(REQUIRED)[0])
        with self.assertRaisesRegex(ValueError, "Missing required"):
            verify(self.root)
    def test_missing_switch_contract(self):
        for name in sorted(n for n in REQUIRED if "SwitchContractTest" in n or "SwitchVisualFixtureTest" in n):
            with self.subTest(name=name):
                self.write_report(omit=name)
                with self.assertRaisesRegex(ValueError, "Missing required tests"):
                    verify(self.root)

    def test_skipped(self):
        self.write_report(status="skipped")
        with self.assertRaisesRegex(ValueError, "Non-passing"):
            verify(self.root)
    def test_failed(self):
        self.write_report(extra_failure=True)
        with self.assertRaisesRegex(ValueError, "Non-passing"):
            verify(self.root)
    def test_no_xml(self):
        with self.assertRaisesRegex(ValueError, "No AGP"):
            verify(self.root)
    def test_malformed(self):
        (self.root / "TEST-broken.xml").write_text("<")
        with self.assertRaises(ET.ParseError):
            verify(self.root)
