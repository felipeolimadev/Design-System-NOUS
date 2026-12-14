package com.felipeserver.nous.designsystem

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Rect
import com.felipeserver.nous.designsystem.components.nousMenuMorphBounds
import com.felipeserver.nous.designsystem.components.nousMenuDampingRatio
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.felipeserver.nous.designsystem.components.nousMenuPlacement
import org.junit.Assert.*
import org.junit.Test

class NousMenuPlacementTest {
    @Test fun originFollowsLogicalAnchorAndFlipsAtBottom() {
        val window = IntSize(400, 800)
        val popup = IntSize(200, 240)
        for (direction in LayoutDirection.entries) {
            for (anchor in listOf(IntRect(8, 8, 56, 56), IntRect(344, 8, 392, 56),
                IntRect(8, 744, 56, 792), IntRect(344, 744, 392, 792))) {
                val placement = nousMenuPlacement(anchor, window, popup, direction, 4, 8)
                assertTrue(placement.offset.x >= 8)
                assertTrue(placement.offset.x + popup.width <= 392)
                assertTrue(placement.offset.y >= 8)
                assertTrue(placement.offset.y + popup.height <= 792)
                assertEquals(anchor.top > 400, placement.fromBottom)
                assertEquals(anchor.left > 200, placement.fromRight)
                if (placement.fromBottom) assertEquals(anchor.top - 4, placement.offset.y + popup.height)
                else assertEquals(anchor.bottom + 4, placement.offset.y)
            }
        }
    }

    @Test fun d3PresetConversionAndAnchoredMorphStayBounded() {
        assertEquals(.7442084f, nousMenuDampingRatio(260f, 24f), .00001f)
        assertEquals(.7807201f, nousMenuDampingRatio(420f, 32f), .00001f)
        val size = Size(200f, 240f)
        for (right in listOf(false, true)) for (bottom in listOf(false, true)) {
            var previousArea = 0f
            for (step in -1..101) {
                val rect = nousMenuMorphBounds(size, step / 100f, right, bottom)
                assertTrue(rect.left >= -.001f && rect.top >= -.001f)
                assertTrue(rect.right <= size.width + .001f && rect.bottom <= size.height + .001f)
                assertEquals(if (right) size.width else 0f, if (right) rect.right else rect.left, .001f)
                assertEquals(if (bottom) size.height else 0f, if (bottom) rect.bottom else rect.top, .001f)
                val area = rect.width * rect.height
                assertTrue(area + .001f >= previousArea)
                previousArea = area
            }
            assertEquals(Rect(0f, 0f, size.width, size.height), nousMenuMorphBounds(size, 1f, right, bottom))
        }
    }

    @Test fun narrowAndImeSizedWindowsClampWithoutNegativePosition() {
        for (window in listOf(IntSize(240, 320), IntSize(320, 170))) {
            val popup = IntSize(window.width - 16, window.height - 16)
            val placement = nousMenuPlacement(IntRect(100, 50, 148, 98), window, popup,
                LayoutDirection.Rtl, 4, 8)
            assertEquals(8, placement.offset.x)
            assertEquals(8, placement.offset.y)
        }
    }
}
