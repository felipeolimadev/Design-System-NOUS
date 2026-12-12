"""Synthetic evidence checks. These are not device motion tests."""
import tempfile
import unittest
from pathlib import Path
from PIL import Image
from p0_clock_interruptions import audit, PHASES, REST


class ClockInterruptionsTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)
        for variant in (1, 2):
            for phase in ('before', *PHASES):
                for suffix in ('', '-option'):
                    frame = Image.new('RGB', (20, 20), 'black')
                    if not suffix and phase != 'before' and phase not in REST:
                        frame.putpixel((5, 5), (variant * 16, 0, 0))
                    frame.save(self.root / f'variant-{variant}-{phase}{suffix}.png')
            for i, phase in enumerate(PHASES, 1):
                (self.root / f'variant-{variant}-{phase}.txt').write_text(str(i * 16))

    def change(self, name, color):
        path = self.root / name
        with Image.open(path) as image:
            image.putpixel((5, 5), color)
            image.save(path)

    def test_valid_synthetic_sequence(self):
        result = audit(self.root)
        self.assertEqual(result['issues'], [])
        self.assertEqual(len(result['rows']), 14)
        self.assertFalse(result['visual_approval'])

    def test_unrelated_option_even_one_channel(self):
        self.change('variant-2-forward-option.png', (0, 0, 1))
        self.assertIn('variant-2-forward: untouched_option changed', audit(self.root)['issues'])

    def test_cancel_and_reverse_restore(self):
        for phase in REST:
            self.change(f'variant-1-{phase}.png', (1, 0, 0))
        self.assertEqual(sum('resting frame not restored' in x for x in audit(self.root)['issues']), 3)

    def test_missing_response(self):
        self.change('variant-1-reversing.png', (0, 0, 0))
        self.assertIn('variant-1-reversing: no visible response', audit(self.root)['issues'])

    def test_identical_tactile_press(self):
        for red in (16, 17, 19):
            self.change('variant-2-pressed-selected.png', (red, 0, 0))
            self.assertIn('B/C selected press: no distinct visible response above observed raster variation',
                          audit(self.root)['issues'])

    def test_missing_and_nonincreasing_time(self):
        (self.root / 'variant-1-forward.txt').unlink()
        (self.root / 'variant-2-reversing.txt').write_text('1')
        issues = audit(self.root)['issues']
        self.assertTrue(any('variant-1-forward:' in x for x in issues))
        self.assertIn('variant-2-reversing: non-increasing clock', issues)

    def test_changed_bounds(self):
        Image.new('RGB', (21, 20)).save(self.root / 'variant-1-forward-option.png')
        self.assertTrue(any('Capture bounds changed' in x for x in audit(self.root)['issues']))
