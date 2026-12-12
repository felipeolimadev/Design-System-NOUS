package com.felipeserver.nous.designsystem.iconography

import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.*
import androidx.compose.ui.unit.dp

/** Original NOUS outline glyphs; existing NousIcons remain binary compatible. */
object NousSymbols {
    private fun symbol(name: String, draw: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round, pathBuilder = draw)
        }.build()
    val Home = symbol("NousHome") {
        moveTo(3f, 11f); lineTo(12f, 3.5f); lineTo(21f, 11f)
        moveTo(5.5f, 9.5f); lineTo(5.5f, 20f); lineTo(10f, 20f); lineTo(10f, 14f)
        lineTo(14f, 14f); lineTo(14f, 20f); lineTo(18.5f, 20f); lineTo(18.5f, 9.5f)
    }
    val BookOpen = symbol("NousBookOpen") {
        moveTo(12f, 6f)
        curveTo(9f, 4f, 6f, 4f, 3.5f, 5f)
        lineTo(3.5f, 18f)
        curveTo(6f, 17f, 9f, 17f, 12f, 19f)
        curveTo(15f, 17f, 18f, 17f, 20.5f, 18f)
        lineTo(20.5f, 5f)
        curveTo(18f, 4f, 15f, 4f, 12f, 6f)
        lineTo(12f, 19f)
    }
    val Pages = symbol("NousPages") {
        moveTo(8f, 3.5f); lineTo(20f, 3.5f); lineTo(20f, 16f)
        moveTo(4f, 7f); lineTo(16.5f, 7f); lineTo(16.5f, 20.5f); lineTo(4f, 20.5f); close()
        moveTo(7.5f, 11f); lineTo(13f, 11f)
        moveTo(7.5f, 15f); lineTo(12f, 15f)
    }
    val Dial = symbol("NousDial") {
        moveTo(5f, 17.5f)
        curveTo(2f, 13f, 4f, 5.5f, 9f, 4f)
        curveTo(14f, 2f, 20f, 5.5f, 20.5f, 10.5f)
        curveTo(21f, 13f, 20.5f, 15.5f, 19f, 17.5f)
        moveTo(7f, 20f); lineTo(17f, 20f)
        moveTo(12f, 12.5f); lineTo(15.5f, 8.5f)
    }
    val Search = symbol("NousSearch") {
        moveTo(18f, 10.5f); curveTo(18f, 6.36f, 14.64f, 3f, 10.5f, 3f)
        curveTo(6.36f, 3f, 3f, 6.36f, 3f, 10.5f); curveTo(3f, 14.64f, 6.36f, 18f, 10.5f, 18f)
        curveTo(14.64f, 18f, 18f, 14.64f, 18f, 10.5f); close()
        moveTo(16f, 16f); lineTo(21f, 21f)
    }
    val Bookmark = symbol("NousBookmark") {
        moveTo(6f, 4f); lineTo(18f, 4f); lineTo(18f, 20f); lineTo(12f, 16f); lineTo(6f, 20f); close()
    }
    val Add = symbol("NousAdd") { moveTo(12f, 4f); lineTo(12f, 20f); moveTo(4f, 12f); lineTo(20f, 12f) }
    val Close = symbol("NousClose") { moveTo(5.5f, 5.5f); lineTo(18.5f, 18.5f); moveTo(18.5f, 5.5f); lineTo(5.5f, 18.5f) }
    val ChevronDown = symbol("NousChevronDown") {
        moveTo(6.5f, 9.5f); lineTo(12f, 15f); lineTo(17.5f, 9.5f)
    }
    val Check = symbol("NousCheck") { moveTo(4f, 12f); lineTo(9.5f, 17.5f); lineTo(20f, 7f) }
    val Lens = symbol("NousLens") {
        moveTo(12f, 3f); curveTo(17f, 3f, 21f, 7f, 21f, 12f); curveTo(21f, 17f, 17f, 21f, 12f, 21f)
        curveTo(7f, 21f, 3f, 17f, 3f, 12f); curveTo(3f, 7f, 7f, 3f, 12f, 3f); close()
        moveTo(8f, 7f); lineTo(16f, 7f); lineTo(19f, 12f); lineTo(16f, 17f); lineTo(8f, 17f); lineTo(5f, 12f); close()
    }
    val Orbit = symbol("NousOrbit") {
        moveTo(20f, 12f); curveTo(20f, 16.4f, 16.4f, 20f, 12f, 20f)
        curveTo(7.6f, 20f, 4f, 16.4f, 4f, 12f); curveTo(4f, 7.6f, 7.6f, 4f, 12f, 4f)
        curveTo(16.4f, 4f, 20f, 7.6f, 20f, 12f); close()
        moveTo(3f, 17f); curveTo(5f, 8f, 17f, 2f, 21f, 7f); curveTo(24f, 12f, 8f, 23f, 3f, 17f)
    }
    val More = symbol("NousMore") {
        moveTo(5f, 12f); lineTo(5.1f, 12f)
        moveTo(12f, 12f); lineTo(12.1f, 12f)
        moveTo(19f, 12f); lineTo(19.1f, 12f)
    }
    val Adjust = symbol("NousAdjust") {
        moveTo(4f, 6f); lineTo(11f, 6f); moveTo(15f, 6f); lineTo(20f, 6f)
        moveTo(4f, 12f); lineTo(7f, 12f); moveTo(11f, 12f); lineTo(20f, 12f)
        moveTo(4f, 18f); lineTo(15f, 18f); moveTo(19f, 18f); lineTo(20f, 18f)
        moveTo(13f, 4f); lineTo(13f, 8f); moveTo(9f, 10f); lineTo(9f, 14f)
        moveTo(17f, 16f); lineTo(17f, 20f)
    }
    val Link = symbol("NousLink") {
        moveTo(10f, 8f); lineTo(13f, 5f); curveTo(15f, 3f, 18f, 3f, 20f, 5f)
        curveTo(22f, 7f, 22f, 10f, 20f, 12f); lineTo(17f, 15f)
        moveTo(14f, 16f); lineTo(11f, 19f); curveTo(9f, 21f, 6f, 21f, 4f, 19f)
        curveTo(2f, 17f, 2f, 14f, 4f, 12f); lineTo(7f, 9f)
        moveTo(8.5f, 15.5f); lineTo(15.5f, 8.5f)
    }

}
