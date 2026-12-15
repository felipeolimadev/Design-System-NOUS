"""Unit tests for failure recovery, without an emulator."""
import unittest
from unittest.mock import patch
import subprocess
import artefact_optical_review as review

class TreeTests(unittest.TestCase):
    @patch.object(review.time, "sleep")
    @patch.object(review, "shell")
    def test_missing_dump_is_retried(self, shell, sleep):
        shell.side_effect = ["", "ERROR: null root node", subprocess.CalledProcessError(1, "cat"),
                             "", "UI hierarchy dumped", '<hierarchy><node text="Buttons"/></hierarchy>']
        self.assertEqual(review.tree().find("node").get("text"), "Buttons")
        self.assertEqual(shell.call_count, 6)
        sleep.assert_called_once()

    @patch.object(review, "shell")
    def test_empty_dump_never_passes(self, shell):
        shell.side_effect = ["", "", "<hierarchy/>"]
        with self.assertRaisesRegex(RuntimeError, "No valid accessibility tree"):
            review.tree(timeout=0)

if __name__ == "__main__":
    unittest.main()
