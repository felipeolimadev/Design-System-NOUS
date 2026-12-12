package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.NousColors

/** A static silhouette, with input and accessibility owned by the library row. */
@Composable
internal fun LibraryThumbnail(destination: String, modifier: Modifier = Modifier) {
    val palette = NousColors.current
    Canvas(modifier.size(48.dp, 32.dp)) {
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun line(start: Float, end: Float, y: Float, color: Color, stroke: Float) {
            fun x(value: Float) = (if (rtl) 48f - value else value).dp.toPx()
            drawLine(color, Offset(x(start), y.dp.toPx()), Offset(x(end), y.dp.toPx()),
                stroke.dp.toPx(), StrokeCap.Round)
        }
        fun tray(x: Float, y: Float, width: Float, height: Float, radius: Float, color: Color) {
            drawRoundRect(color, Offset(x.dp.toPx(), y.dp.toPx()), Size(width.dp.toPx(), height.dp.toPx()),
                CornerRadius(radius.dp.toPx()))
        }
        when (destination) {
            "G25" -> {
                line(6f, 42f, 8f, palette.secondary, 1f)
                line(13f, 42f, 16f, palette.olive, 1.5f)
                line(13f, 35f, 24f, palette.secondary, 1f)
            }
            "G27" -> {
                tray(6f, 3f, 36f, 26f, 7f, palette.surface)
                tray(8f, 12f, 32f, 8f, 3f, palette.oliveSoft)
                line(14f, 31f, 8.5f, palette.secondary, 1.5f)
                line(14f, 35f, 16f, palette.olive, 1.5f)
                line(14f, 29f, 23.5f, palette.secondary, 1.5f)
            }
            "G30" -> {
                val disc = if (rtl) 21.dp.toPx() else 27.dp.toPx()
                line(7f, 41f, 16f, palette.muted, 5f)
                line(7f, 27f, 16f, palette.olive, 5f)
                val center = Offset(disc, 16.dp.toPx())
                drawCircle(palette.surface, 7.dp.toPx(), center)
                drawCircle(palette.olive, 6.5.dp.toPx(), center, style = Stroke(1.dp.toPx()))
            }
            "G32" -> {
                tray(6f, 6f, 36f, 20f, 10f, palette.muted)
                val center = Offset((if (rtl) 32f else 16f).dp.toPx(), 16.dp.toPx())
                drawCircle(palette.surface, 7.5.dp.toPx(), center)
                drawCircle(palette.secondary, 7.dp.toPx(), center, style = Stroke(1.dp.toPx()))
                drawCircle(palette.secondary, 2.5.dp.toPx(), center, style = Stroke(1.dp.toPx()))
            }
        }
    }
}
