package com.felipeserver.nous.designsystem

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
