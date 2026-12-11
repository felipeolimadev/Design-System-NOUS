import unittest
import p0_decoded_motion as motion


class DecodedMotionTest(unittest.TestCase):
    def test_channel_change_and_threshold(self):
        black = bytes([0,0,0,0,0,0])
        self.assertEqual(motion.compare_frames(black,bytes([0,0,8,7,0,0])),.5)

    def test_duplicates_and_change_rate(self):
        a,b,c = (bytes([v,0,0]) for v in (0,4,20))
        result = motion.summarize([0,.1,.2,.4],[a,a,b,c])
        self.assertEqual(result['exactAdjacentRepeats'],1)
        self.assertEqual(result['materialChanges'],1)
        self.assertEqual(result['decodedFps'],7.5)
        self.assertEqual(result['materialChangesPerSecond'],2.5)

    def test_all_static(self):
        result = motion.summarize([0,.05,.1],[bytes(3)]*3)
        self.assertEqual(result['materialChanges'],0)
        self.assertEqual(result['exactAdjacentRepeats'],2)

    def test_mismatched_frames(self):
        for frames in ([bytes(3)],[bytes(3)]*3):
            with self.assertRaises(ValueError):
                motion.summarize([0,.1],frames)

    def test_invalid_timestamps_and_thresholds(self):
        for pts in ([0],[0,0],[0,-1],[0,float('nan')]):
            with self.assertRaises(ValueError):
                motion.summarize(pts,[bytes(3)]*2)
        with self.assertRaises(ValueError):
            motion.summarize([0,1],[bytes(3)]*2,fraction=0)
