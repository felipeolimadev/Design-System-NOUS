import importlib.util
from pathlib import Path
import unittest
from unittest.mock import patch

spec=importlib.util.spec_from_file_location("adaptive",Path(__file__).with_name("library_adaptive_review.py"))
m=importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)

class ConfigurationTests(unittest.TestCase):
    def test_port_and_land_are_not_interchangeable(self):
        port="config: en-rUS-ldltr-sw600dp-w600dp-h850dp-normal-long-port-mdpi"
        land="config: en-rUS-ldltr-sw480dp-w795dp-h432dp-normal-long-land-mdpi"
        self.assertTrue(m.config_matches(port,False,600))
        self.assertTrue(m.config_matches(land,True,840))
        self.assertFalse(m.config_matches(land,False,600))
        self.assertFalse(m.config_matches(port,False,840))
        self.assertFalse(m.config_matches("Override size: 600x900",False,600))
    def test_landscape_is_last_and_uses_wide_display(self):
        self.assertEqual(len(m.CASES),7)
        self.assertEqual(m.CASES[-1][:3],("landscape",840,480))
        self.assertTrue(all(w<h for _,w,h,*_ in m.CASES[:-1]))
        # Both 840dp cases must use the same width-based split contract.
        self.assertTrue(m.CASES[-1][6])
        self.assertTrue(next(c for c in m.CASES if c[0]=="840")[6])
    def test_wait_requires_three_consecutive_matches(self):
        port="config: en-rUS-w600dp-h850dp-port-mdpi"
        land="config: en-rUS-w795dp-h432dp-land-mdpi"
        values=[land,"1.3",port,"1.3",port,"1.0",port,"1.3",port,"1.3",port,"1.3"]
        with patch.object(m,"adb",side_effect=values) as adb,patch.object(m.time,"sleep"):
            self.assertEqual(m.await_configuration(False,600,1.3),port)
            self.assertEqual(adb.call_count,12)
if __name__=="__main__":unittest.main()
