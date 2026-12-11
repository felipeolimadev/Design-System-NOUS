"""Synthetic fixtures test the strict comparison contract, not native rendering."""
import tempfile
import unittest
from pathlib import Path
from PIL import Image
from p0_clock_isolation import audit, PHASES


class ClockIsolationTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)
        for variant in range(3):
            for phase in PHASES:
                for suffix in ('', '-option'):
                    path = self.root / f'variant-{variant}-{phase}{suffix}.png'
                    Image.new('RGB', (20, 20), 'black').save(path)

    def change(self, name, color):
        path = self.root / name
        with Image.open(path) as image:
            image.putpixel((5, 5), color)
            image.save(path)

    def test_whole_transition_can_change(self):
        self.change('variant-0-settled.png', (255, 255, 255))
        result = audit(self.root)
        self.assertEqual(result['issues'], [])
        self.assertEqual(len(result['rows']), 24)
        self.assertFalse(result['visual_approval'])

    def test_even_one_channel_level_in_middle_is_reported(self):
        self.change('variant-1-middle-option.png', (0, 0, 1))
        result = audit(self.root)
        self.assertEqual(result['issues'], ['variant-1-middle: untouched_option changed'])
        row = next(r for r in result['rows'] if r['changed_pixels'])
        self.assertEqual((row['changed_pixels'], row['max_channel_delta']), (1, 1))

    def test_unstable_rest_is_reported(self):
        self.change('variant-2-before-repeat.png', (1, 0, 0))
        self.assertIn('variant-2-before-repeat: whole changed', audit(self.root)['issues'])

    def test_missing_option_evidence(self):
        (self.root / 'variant-2-early-option.png').unlink()
        self.assertTrue(audit(self.root)['issues'])

    def test_size_mismatch(self):
        Image.new('RGB', (21, 20)).save(self.root / 'variant-0-early-option.png')
        self.assertTrue(any('Capture bounds changed' in i for i in audit(self.root)['issues']))
