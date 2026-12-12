"""Mock only shell orchestration. Real focus/input remains an Android gate."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).resolve().parent / "run-recorder-journey.sh"

class RecorderSessionTest(unittest.TestCase):
    def check_case(self, prepare, instrument):
        with tempfile.TemporaryDirectory() as work:
            root=Path(work)
            adb=root/"adb"
            adb.write_text("""#!/usr/bin/env bash
printf '%s\\n' "$*" >> "$ADB_TRACE"
if [[ "$*" == *KEYCODE_WAKEUP* ]]; then exit "$PREPARE"; fi
if [[ "$*" == *'am instrument'* ]]; then exit "$INSTRUMENT"; fi
exit 0
""")
            adb.chmod(0o755)
            trace=root/"trace"
            env=dict(os.environ,PATH=str(root)+":"+os.environ["PATH"],ADB_TRACE=str(trace),
                     PREPARE=str(prepare),INSTRUMENT=str(instrument))
            result=subprocess.run(["bash",str(SCRIPT),"sample.test/runner"],cwd=root,env=env,capture_output=True)
            expected=1 if prepare else instrument
            self.assertEqual(result.returncode,expected,result.stderr)
            lines=trace.read_text().splitlines()
            wake=next(i for i,x in enumerate(lines) if "KEYCODE_WAKEUP" in x)
            dismiss=next(i for i,x in enumerate(lines) if "dismiss-keyguard" in x)
            runs=[i for i,x in enumerate(lines) if "am instrument" in x]
            self.assertEqual(len(runs),1)
            self.assertLess(wake,dismiss)
            self.assertLess(dismiss,runs[0])
            self.assertTrue(any("logcat" in x for x in lines[runs[0]+1:]))
            out=root/"captures/library/recorder-session"
            for name in ("before.txt","ready.txt","after.txt","logcat.txt","session-status.txt","gates.txt"):
                self.assertTrue((out/name).is_file(),name)
            self.assertEqual((out/"gates.txt").read_text(),f"prepare={1 if prepare else 0}\\ninstrumentation={instrument}\\n".replace("\\n","\n"))
    def test_success(self): self.check_case(0,0)
    def test_failed_test(self): self.check_case(0,4)
    def test_failed_preparation(self): self.check_case(3,0)
    def test_both_failed(self): self.check_case(3,4)

if __name__=="__main__": unittest.main()
