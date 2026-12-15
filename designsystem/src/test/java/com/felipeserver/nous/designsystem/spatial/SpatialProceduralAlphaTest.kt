package com.felipeserver.nous.designsystem.spatial

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class SpatialProceduralAlphaTest {
    private fun original(base: Color, title: Color, caption: Color, white: Boolean): Int {
        fun ratio(a: Color, b: Color): Float {
            val x = a.luminance()
            val y = b.luminance()
            return (max(x, y) + .05f) / (min(x, y) + .05f)
        }
        val v = if (white) 1f else 0f
        var safe = 0
        for (a in 0..255) {
            val f = a / 255f
            val c = Color(base.red * (1-f) + v*f, base.green * (1-f) + v*f, base.blue * (1-f) + v*f)
            if (min(ratio(title, c), ratio(caption, c)) < 4.55f) break
            safe = a
        }
        return safe
    }

    @Test fun exactAlphaMatchesOriginalSearch() {
        val colors = listOf(Color.Black, Color.White, Color.Gray, Color(0xFFDED4BC), Color(0xFF3E4332), Color(0xFF83725C))
        for (base in colors) for (title in colors) for (caption in colors) for (white in listOf(false, true)) {
            assertEquals(original(base, title, caption, white),
                SpatialProceduralMaterials.safeAlpha(base, title, caption, white))
        }
    }
}
