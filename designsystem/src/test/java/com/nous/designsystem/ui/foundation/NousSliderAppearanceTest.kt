package com.nous.designsystem.ui.foundation

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class NousSliderAppearanceTest {
    @Test fun defaultKeepsLegacyTrackAndWhiteThumb() {
        val legacy = Color.Gray.copy(alpha = .2f)
        val appearance = NousSliderAppearance()
        assertEquals(legacy, appearance.resolveTrack(legacy))
        assertEquals(Color.White, appearance.resolveThumb())
        assertNull(appearance.thumbOutline)
    }

    @Test fun rolesResolveIndependently() {
        val appearance = NousSliderAppearance(inactiveTrack = Color.Gray, thumbOutline = Color.Black)
        assertEquals(Color.Gray, appearance.resolveTrack(Color.Red))
        assertEquals(Color.White, appearance.resolveThumb())
        assertEquals(Color.Black, appearance.thumbOutline)
        assertEquals(Color.Green, appearance.copy(thumbFill = Color.Green).resolveThumb())
    }

    @Test fun unspecifiedAndTranslucentRolesAreRejected() {
        for (bad in listOf(Color.Unspecified, Color.Transparent, Color.Red.copy(alpha = .5f))) {
            for (role in listOf<(Color) -> NousSliderAppearance>(
                { NousSliderAppearance(inactiveTrack = it) },
                { NousSliderAppearance(thumbFill = it) },
                { NousSliderAppearance(thumbOutline = it) },
            )) {
                try { role(bad); fail("Invalid appearance role accepted") }
                catch (_: IllegalArgumentException) {}
            }
        }
    }
}
