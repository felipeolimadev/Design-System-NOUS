package com.felipeserver.nous.designsystem.foundation

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

@Immutable
data class NousPalette(
    val canvas: Color, val surface: Color, val muted: Color, val ink: Color,
    val secondary: Color, val tertiary: Color, val olive: Color, val oliveSoft: Color,
    val clay: Color, val border: Color, val offline: Color, val offlineSoft: Color,
    val glassVeil: Color, val glassVeilDense: Color, val glassHighlightTop: Color,
    val glassHighlightBottom: Color, val glassInnerTop: Color, val glassShadow: Color,
    val glassScrim: Color, val glassAccent: Color,
)

val NousLightPalette = NousPalette(
    Color(0xFFF4F1E9), Color(0xFFFBF9F4), Color(0xFFECE9E0), Color(0xFF252922),
    Color(0xFF64675F), Color(0xFF5C5E56), Color(0xFF58664C), Color(0xFFE4E8DB),
    Color(0xFF944E37), Color(0xFFDFDDD4), Color(0xFF536B53), Color(0xFFE5EBE1),
    Color(0xFFFBF9F4).copy(alpha = .68f), Color(0xFFFBF9F4).copy(alpha = .88f),
    Color.White.copy(alpha = .88f), Color(0xFFDFDDD4).copy(alpha = .78f),
    Color.White.copy(alpha = .45f), Color.Black.copy(alpha = .08f),
    Color.Black.copy(alpha = .20f), Color(0xFFE4E8DB).copy(alpha = .30f),
)
val NousDarkPalette = NousPalette(
    Color(0xFF20231E), Color(0xFF292D26), Color(0xFF32372F), Color(0xFFF0EBDD),
    Color(0xFFC1C2B7), Color(0xFFA4A69B), Color(0xFFB8C99F), Color(0xFF3B4634),
    Color(0xFFE2A087), Color(0xFF484D43), Color(0xFFB5CBAF), Color(0xFF354238),
    Color(0xFF32372F).copy(alpha = .58f), Color(0xFF32372F).copy(alpha = .80f),
    Color.White.copy(alpha = .22f), Color(0xFF484D43).copy(alpha = .78f),
    Color.White.copy(alpha = .10f), Color.Black.copy(alpha = .30f),
    Color.Black.copy(alpha = .40f), Color(0xFF3B4634).copy(alpha = .40f),
)
internal val LocalNousPalette = staticCompositionLocalOf { NousLightPalette }
object NousColors {
    val current: NousPalette @Composable get() = LocalNousPalette.current
    val Canvas: Color @Composable get() = current.canvas
    val Surface: Color @Composable get() = current.surface
    val Muted: Color @Composable get() = current.muted
    val Ink: Color @Composable get() = current.ink
    val Secondary: Color @Composable get() = current.secondary
    val Tertiary: Color @Composable get() = current.tertiary
    val Olive: Color @Composable get() = current.olive
    val OliveSoft: Color @Composable get() = current.oliveSoft
    val Clay: Color @Composable get() = current.clay
    val Border: Color @Composable get() = current.border
    val Offline: Color @Composable get() = current.offline
    val OfflineSoft: Color @Composable get() = current.offlineSoft
    val GlassVeil: Color @Composable get() = current.glassVeil
    val GlassVeilDense: Color @Composable get() = current.glassVeilDense
    val GlassHighlightTop: Color @Composable get() = current.glassHighlightTop
    val GlassHighlightBottom: Color @Composable get() = current.glassHighlightBottom
    val GlassInnerTop: Color @Composable get() = current.glassInnerTop
    val GlassShadow: Color @Composable get() = current.glassShadow
    val GlassScrim: Color @Composable get() = current.glassScrim
    val GlassAccent: Color @Composable get() = current.glassAccent
}
