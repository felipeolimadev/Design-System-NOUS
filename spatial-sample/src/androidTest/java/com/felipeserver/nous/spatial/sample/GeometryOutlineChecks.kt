package com.felipeserver.nous.spatial.sample

import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Region
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.felipeserver.nous.designsystem.spatial.SpatialGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlin.math.roundToInt

/** Instrumented native outline and integer-region checks; no screenshot or visual approval. */
internal object GeometryOutlineChecks {
    private fun path(outline: Outline): AndroidPath = when (outline) {
        is Outline.Rectangle -> AndroidPath().apply {
            val r = outline.rect
            addRect(r.left, r.top, r.right, r.bottom, AndroidPath.Direction.CW)
        }
        is Outline.Rounded -> AndroidPath().apply {
            val r = outline.roundRect
            val corners = listOf(r.topLeftCornerRadius, r.topRightCornerRadius,
                r.bottomRightCornerRadius, r.bottomLeftCornerRadius)
            val radii = corners.flatMap { listOf(it.x, it.y) }.toFloatArray()
            addRoundRect(RectF(r.left, r.top, r.right, r.bottom), radii, AndroidPath.Direction.CW)
        }
        is Outline.Generic -> AndroidPath(outline.path.asAndroidPath())
    }

    private fun mask(path: AndroidPath, width: Int, height: Int): Region =
        Region().apply { setPath(path, Region(-1, -1, width + 1, height + 1)) }

    @Suppress("DEPRECATION")
    fun verify() {
        val sizes = listOf(48 to 32, 48 to 48, 120 to 48, 320 to 160, 600 to 120, 840 to 200)
        val shapes = listOf(
            "content" to SpatialGeometry.content,
            "panel" to SpatialGeometry.panel,
            "editorial" to SpatialGeometry.editorial,
            "superellipse" to ContinuousSuperellipseShape(SpatialGeometry.panel.topStart),
            "capsule" to SpatialGeometry.capsule
        )
        var outlines = 0
        var nested = 0
        for (densityValue in listOf(1f, 2.625f, 3f)) {
            val density = Density(densityValue)
            val inset = (16 * densityValue).roundToInt()
            for ((wDp,hDp) in sizes) {
                val w = (wDp * densityValue).roundToInt()
                val h = (hDp * densityValue).roundToInt()
                val size = Size(w.toFloat(), h.toFloat())
                for (direction in listOf(LayoutDirection.Ltr, LayoutDirection.Rtl)) {
                    for ((name, shape) in shapes) {
                        val description = "$name ${wDp}x${hDp}dp density=$densityValue $direction"
                        val outline = shape.createOutline(size, direction, density)
                        val native = path(outline)
                        val bounds = RectF()
                        native.computeBounds(bounds, true)
                        assertEquals("$description left", 0f, bounds.left, .05f)
                        assertEquals("$description top", 0f, bounds.top, .05f)
                        assertEquals("$description right", w.toFloat(), bounds.right, .05f)
                        assertEquals("$description bottom", h.toFloat(), bounds.bottom, .05f)
                        val outer = mask(native, w, h)
                        assertTrue("$description center excluded", outer.contains(w/2,h/2))
                        assertTrue("$description outside bounds", Region(outer).apply {
                            op(Region(0,0,w,h), Region.Op.DIFFERENCE)
                        }.isEmpty)
                        outlines++
                        // Capsule is intentionally excluded from this fixed-radius nesting
                        // contract: its percentage radius needs a separate adaptive inset.
                        if (name != "capsule" && w > 2*inset && h > 2*inset) {
                            val childSize = Size((w-2*inset).toFloat(), (h-2*inset).toFloat())
                            val child = path(SpatialGeometry.content.createOutline(childSize,direction,density))
                            child.offset(inset.toFloat(),inset.toFloat())
                            val outside = mask(child,w,h).apply { op(outer,Region.Op.DIFFERENCE) }
                            assertTrue("$description inner content protrudes", outside.isEmpty)
                            nested++
                        }
                    }
                }
            }
        }
        assertEquals(180,outlines)
        assertEquals(120,nested)
        println("NOUS_GEOMETRY_OUTLINES outlines=$outlines nested=$nested")
    }
}
