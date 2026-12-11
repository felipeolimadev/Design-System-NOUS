import unittest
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
