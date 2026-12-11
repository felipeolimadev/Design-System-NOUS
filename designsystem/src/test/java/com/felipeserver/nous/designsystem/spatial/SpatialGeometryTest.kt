package com.felipeserver.nous.designsystem.spatial

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.felipeserver.nous.designsystem.foundation.NousGeneratedTokens
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpatialGeometryTest {
    private val density = Density(1f)

    private fun rounded(shape: Shape, width: Float, height: Float, direction: LayoutDirection) =
        shape.createOutline(Size(width, height), direction, density) as Outline.Rounded

    @Test fun editorialLogicalCornerRolesMatchTokens() {
        val shape = SpatialGeometry.editorial
        val size = Size(120f, 100f)
        val large = NousGeneratedTokens.spatialGeometryEditorialLargeRadius.toFloat()
        val small = NousGeneratedTokens.spatialGeometryEditorialSmallRadius.toFloat()
        assertEquals(large, shape.topStart.toPx(size, density), .001f)
        assertEquals(small, shape.topEnd.toPx(size, density), .001f)
        assertEquals(large, shape.bottomEnd.toPx(size, density), .001f)
        assertEquals(small, shape.bottomStart.toPx(size, density), .001f)
        assertTrue(large > small)
    }

    @Test fun contentRadiusRemainsNestedInsidePanelRadius() {
        val panel = rounded(SpatialGeometry.panel, 120f, 100f, LayoutDirection.Ltr).roundRect
        val content = rounded(SpatialGeometry.content, 120f, 100f, LayoutDirection.Ltr).roundRect
        assertEquals(NousGeneratedTokens.spatialGeometryPanelRadius.toFloat(),
            panel.topLeftCornerRadius.x, .001f)
        assertEquals(NousGeneratedTokens.spatialGeometryContentRadius.toFloat(),
            content.topLeftCornerRadius.x, .001f)
        assertTrue(panel.topLeftCornerRadius.x > content.topLeftCornerRadius.x)
    }

    @Test fun capsuleCornerRadiusAdaptsToAvailableBounds() {
        val wide = rounded(SpatialGeometry.capsule, 160f, 48f, LayoutDirection.Ltr).roundRect
        val compact = rounded(SpatialGeometry.capsule, 48f, 32f, LayoutDirection.Ltr).roundRect
        assertEquals(24f, wide.topLeftCornerRadius.x, .001f)
        assertEquals(16f, compact.topLeftCornerRadius.x, .001f)
        assertEquals(160f, wide.width, .001f)
        assertEquals(32f, compact.height, .001f)
    }

    @Test fun roleRadiiRespectDirectionAndProductConstraints() {
        val editorial = SpatialRolePolicy.resolve(SpatialDirection.Editorial, NousProductProfile.Editorial)
        assertEquals(NousGeneratedTokens.spatialEditorialNavigationRadius, editorial.navigationRadius)
        assertEquals(NousGeneratedTokens.spatialEditorialContextualRadius, editorial.contextualRadius)

        val immersive = SpatialRolePolicy.resolve(SpatialDirection.Tactile, NousProductProfile.Immersive)
        assertEquals(minOf(NousGeneratedTokens.spatialTactileNavigationRadius,
            NousGeneratedTokens.spatialLimitsImmersiveNavigationRadius), immersive.navigationRadius)
        assertEquals(minOf(NousGeneratedTokens.spatialTactileContextualRadius,
            NousGeneratedTokens.spatialLimitsImmersiveContextualRadius), immersive.contextualRadius)
    }
}
