"""Exercise the clean install shell without touching any actual device."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT=Path(__file__).with_name("library-clean-install.sh").resolve()
class CleanInstallTest(unittest.TestCase):
    def run_case(self,emulator="1",installed="1",bad_launcher="0",uninstall_fails="0"):
        with tempfile.TemporaryDirectory() as d:
            root=Path(d)
            apk=root/"spatial-sample/build/outputs/apk/debug/sample.apk"
            apk.parent.mkdir(parents=True)
            apk.write_bytes(b"mock apk")
            (root/"installed").write_text(installed)
            adb=root/"adb"
            adb.write_text("""#!/usr/bin/env bash
echo "$*" >> "$TRACE"
case "$*" in
  "shell getprop ro.kernel.qemu") echo "$EMULATOR";;
  "shell pm path "*) if [[ $(cat "$INSTALLED") == 1 ]]; then echo package:/data/app/sample.apk; fi;;
  "uninstall "*) if [[ "$FAIL_UNINSTALL" == 1 ]]; then exit 1; fi; echo 0 > "$INSTALLED"; echo Success;;
  "install "*) echo 1 > "$INSTALLED"; echo Success;;
  "shell cmd package resolve-activity "*) if [[ "$BAD_LAUNCHER" == 1 ]]; then echo com.felipeserver.nous.spatial.sample/.ContinuousCatalogueActivity; else echo com.felipeserver.nous.spatial.sample/.LibraryActivity; fi;;
  *) exit 2;;
esac
""")
            adb.chmod(0o755)
            trace=root/"trace"
            env=dict(os.environ,PATH=str(root)+":"+os.environ["PATH"],TRACE=str(trace),INSTALLED=str(root/"installed"),
              EMULATOR=emulator,BAD_LAUNCHER=bad_launcher,FAIL_UNINSTALL=uninstall_fails)
            result=subprocess.run(["bash",str(SCRIPT),str(apk)],cwd=root,env=env,capture_output=True)
            return result.returncode,trace.read_text().splitlines()
    def test_refuses_physical_device(self):
        rc,trace=self.run_case(emulator="0")
        self.assertNotEqual(rc,0)
        self.assertEqual(trace,["shell getprop ro.kernel.qemu"])
    def test_existing_app_uninstalled_before_install(self):
        rc,trace=self.run_case()
        self.assertEqual(rc,0)
        self.assertLess(next(i for i,x in enumerate(trace) if x.startswith("uninstall ")),
                        next(i for i,x in enumerate(trace) if x.startswith("install ")))
        self.assertFalse(any(x.startswith("install -r") for x in trace))
    def test_clean_emulator(self):
        rc,trace=self.run_case(installed="0")
        self.assertEqual(rc,0)
        self.assertFalse(any(x.startswith("uninstall ") for x in trace))
    def test_uninstall_failure_stops(self):
        rc,trace=self.run_case(uninstall_fails="1")
        self.assertNotEqual(rc,0)
        self.assertFalse(any(x.startswith("install ") for x in trace))
    def test_wrong_launcher_fails(self):
        rc,_=self.run_case(bad_launcher="1")
        self.assertNotEqual(rc,0)
if __name__=="__main__":unittest.main()
