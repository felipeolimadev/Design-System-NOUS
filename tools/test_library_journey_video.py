import importlib.util
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path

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

if __name__=="__main__":unittest.main()
