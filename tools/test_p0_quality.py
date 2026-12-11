import unittest
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest.mock import Mock, patch
import p0_motion_quality as motion
import p0_palette_audit as palette


class QualityTest(unittest.TestCase):
    def test_roles_and_contrast(self):
        for mode in ('light','dark'):
            result = palette.audit(mode)
            self.assertTrue(all(p['passed'] for p in result['pairs']), result['pairs'])
            self.assertEqual(len(result['roles']), 48)
            self.assertEqual(len(result['pairs']), 64)
            self.assertEqual(result['roles']['scrim'], 'neutral.black')
            self.assertEqual(result['roles']['outline'], mode+'.secondary')
            self.assertEqual(result['roles']['outlineVariant'], mode+'.border')

    def test_fixed_roles_are_theme_independent(self):
        light,dark = palette.roles('light'),palette.roles('dark')
        fixed = [r for r in light if 'Fixed' in r]
        self.assertEqual(len(fixed),12)
        self.assertTrue(all(light[r]==dark[r] for r in fixed))

    def test_frame_intervals(self):
        result = motion.frame_stats([0,.04,.08,.12,.32])
        self.assertEqual(result['frames'],5)
        self.assertEqual(result['measuredFps'],12.5)
        self.assertEqual(result['maxGapMs'],200)
        self.assertEqual(result['gapsOver100Ms'],1)

    def test_invalid_frames(self):
        for timestamps in ([],[0],[0,0],[0,.1,.05],[0,float('nan')]):
            with self.subTest(timestamps=timestamps), self.assertRaises(ValueError):
                motion.frame_stats(timestamps)

    def test_lighter_profile_preserves_aspect(self):
        a,b = (motion.PROFILES[key] for key in ('baseline','lighter'))
        w,h = map(int,a[0].split('x'))
        x,y = map(int,b[0].split('x'))
        self.assertEqual(w*y,h*x)
        self.assertLess(x*y,w*h)
        self.assertLess(b[1],a[1])


    def test_host_console_rejects_ko_even_if_adb_exits_zero(self):
        for response in ('KO: unsupported', 'unrecognized response', 'KO: busy\nOK'):
            with self.subTest(response=response), self.assertRaises(RuntimeError):
                motion.console(Mock(return_value=response), 'screenrecord', 'start')
        self.assertEqual(motion.console(Mock(return_value='OK'), 'screenrecord', 'stop'), 'OK')

    def test_host_recording_finalizes_local_webm(self):
        with TemporaryDirectory() as tmp:
            output = Path(tmp) / 'recording.webm'
            adb = Mock(return_value='OK')
            host = motion.HostRecorder(adb, output)
            host.start()
            host.output.write_bytes(b'fixture-not-a-real-video')
            with patch.object(motion.time, 'sleep'):
                host.close()
            adb.assert_any_call('emu', 'screenrecord', 'start', '--time-limit', '90', str(host.output), timeout=30)
            adb.assert_any_call('emu', 'screenrecord', 'stop', timeout=30)
            self.assertEqual(output.read_bytes(), b'fixture-not-a-real-video')

    def test_host_failed_start_never_stops_another_recorder(self):
        with TemporaryDirectory() as tmp:
            adb = Mock(return_value='KO: busy')
            host = motion.HostRecorder(adb, Path(tmp) / 'recording.webm')
            with self.assertRaises(RuntimeError):
                host.start()
            host.close()
            self.assertEqual(adb.call_count, 1)

    def test_guest_screenrecord_uses_exec_preserved_shell_pid(self):
        command = motion.guest_record_command('720x1600', 4000000, '/sdcard/nous-p0-motion-quality.mp4')
        self.assertEqual(command.split(';', 1)[0], 'echo ' + chr(36) * 2)
        self.assertTrue(command.split(';', 1)[1].lstrip().startswith('exec screenrecord '))
        self.assertIn('--size 720x1600 --bit-rate 4000000 --time-limit 90', command)

    def test_profile_extensions(self):
        self.assertEqual(motion.output_suffix('host'), '.webm')
        for profile in ('baseline','lighter'):
            self.assertEqual(motion.output_suffix(profile), '.mp4')
