import unittest
from nous_check import scan

class GuardTests(unittest.TestCase):
    def test_composite_is_rejected(self):
        self.assertEqual(scan("settings.gradle.kts", 'includeBuild("../Design-System-NOUS")')[0][:2], ("error", "NousLocalDependency"))

    def test_dynamic_is_rejected(self):
        self.assertEqual(scan("app/build.gradle.kts", 'implementation("com.felipeserver.nous:designsystem:0.+")')[0][1], "NousDynamicDependency")

    def test_legacy_color_is_advisory(self):
        self.assertEqual(scan("app/src/main/java/ui/Screen.kt", "val color = Color(0xFFABCDEF)")[0][:2], ("warning", "NousHardcodedColor"))

    def test_pinned_remote_passes(self):
        self.assertFalse(scan("app/build.gradle.kts", 'implementation("com.felipeserver.nous:designsystem:0.1.0-dev.11.1")'))

if __name__ == "__main__":
    unittest.main()
