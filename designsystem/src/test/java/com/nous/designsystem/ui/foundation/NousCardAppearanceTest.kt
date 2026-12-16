package com.nous.designsystem.ui.foundation

import androidx.compose.ui.graphics.Color
import com.nous.designsystem.ui.theme.CardTone
import org.junit.Assert.*
import org.junit.Test

class NousCardAppearanceTest {
    private val legacy = CardTone(Color.White, Color.Gray, Color.Black, Color.Blue)
    private val editorial = CardTone(Color.White, Color.White, Color.Black, Color.Green)

    @Test fun absentRolesKeepLegacyTone() {
        val a = NousCardAppearance()
        assertEquals(legacy, cardTone(a.checklist, legacy))
        assertEquals(legacy, cardTone(a.note, legacy))
        assertEquals(legacy, cardTone(a.voice, legacy))
        assertNull(a.edge)
        assertNull(a.lightStrength)
    }

    @Test fun rolesAreIndependent() {
        val a = NousCardAppearance(checklist = editorial, lightStrength = .4f)
        assertEquals(editorial, cardTone(a.checklist, legacy))
        assertEquals(legacy, cardTone(a.note, legacy))
        assertEquals(editorial, cardTone(a.copy(voice = editorial).voice, legacy))
        assertNull(a.voice)
    }

    @Test fun rejectsInvalidOptInColorsAndLight() {
        for (bad in listOf(-.1f, 1.1f, Float.NaN)) {
            try { NousCardAppearance(lightStrength = bad); fail("Invalid light") }
            catch (_: IllegalArgumentException) {}
        }
        try { NousCardAppearance(note = editorial.copy(ink = Color.Transparent)); fail("Invisible ink") }
        catch (_: IllegalArgumentException) {}
        try { NousCardAppearance(edge = Color.Unspecified); fail("Unspecified edge") }
        catch (_: IllegalArgumentException) {}
    }
}
