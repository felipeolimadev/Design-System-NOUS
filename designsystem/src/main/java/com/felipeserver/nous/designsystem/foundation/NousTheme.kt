package com.felipeserver.nous.designsystem.foundation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.felipeserver.nous.designsystem.materials.*

object NousSpacing {
    val xs = NousGeneratedTokens.spacingXs; val sm = NousGeneratedTokens.spacingSm; val md = NousGeneratedTokens.spacingMd; val lg = NousGeneratedTokens.spacingLg
    val xl = NousGeneratedTokens.spacingXl; val xxl = NousGeneratedTokens.spacingXxl; val xxxl = NousGeneratedTokens.spacingXxxl
    val touchTarget = NousGeneratedTokens.spacingTouchTarget
}
object NousShapes {
    val compact = RoundedCornerShape(NousGeneratedTokens.radiusCompact)
    val control = RoundedCornerShape(NousGeneratedTokens.radiusControl)
    val menu = RoundedCornerShape(NousGeneratedTokens.radiusMenu)
    val card = RoundedCornerShape(NousGeneratedTokens.radiusCard)
    val panel = RoundedCornerShape(NousGeneratedTokens.radiusPanel)
    val pill = RoundedCornerShape(50)
}
object NousElevation { val subtle = NousGeneratedTokens.elevationSubtle; val floating = NousGeneratedTokens.elevationFloating }
val NousTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.Serif, fontSize = NousGeneratedTokens.spatialTypographyDisplaySmallSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyDisplaySmallLine.sp, letterSpacing = NousGeneratedTokens.spatialTypographyDisplaySmallTracking.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = NousGeneratedTokens.spatialTypographyHeadlineLargeSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyHeadlineLargeLine.sp, letterSpacing = NousGeneratedTokens.spatialTypographyHeadlineLargeTracking.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontSize = NousGeneratedTokens.spatialTypographyHeadlineMediumSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyHeadlineMediumLine.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = NousGeneratedTokens.spatialTypographyTitleLargeSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyTitleLargeLine.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = NousGeneratedTokens.spatialTypographyTitleMediumSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyTitleMediumLine.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = NousGeneratedTokens.spatialTypographyTitleSmallSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyTitleSmallLine.sp),
    bodyLarge = TextStyle(fontSize = NousGeneratedTokens.spatialTypographyBodyLargeSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyBodyLargeLine.sp),
    bodyMedium = TextStyle(fontSize = NousGeneratedTokens.spatialTypographyBodyMediumSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyBodyMediumLine.sp),
    bodySmall = TextStyle(fontSize = NousGeneratedTokens.spatialTypographyBodySmallSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyBodySmallLine.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = NousGeneratedTokens.spatialTypographyLabelLargeSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyLabelLargeLine.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = NousGeneratedTokens.spatialTypographyLabelMediumSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyLabelMediumLine.sp, letterSpacing = NousGeneratedTokens.spatialTypographyLabelMediumTracking.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = NousGeneratedTokens.spatialTypographyLabelSmallSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyLabelSmallLine.sp, letterSpacing = NousGeneratedTokens.spatialTypographyLabelSmallTracking.sp),
)
val LocalReduceMotion = staticCompositionLocalOf { false }
@Composable
fun NousTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reduceTransparency: Boolean = false,
    reduceMotion: Boolean = false,
    glass: NousGlassStyle = NousGlassStyle(),
    content: @Composable () -> Unit,
) {
    val p = if (darkTheme) NousDarkPalette else NousLightPalette
    val onPrimary = if (darkTheme) Color(0xFF252922) else p.surface
    val scheme = (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
        primary = p.olive, onPrimary = onPrimary, primaryContainer = p.oliveSoft, onPrimaryContainer = p.ink,
        secondary = p.clay, onSecondary = onPrimary, secondaryContainer = p.muted, onSecondaryContainer = p.ink,
        tertiary = p.offline, onTertiary = onPrimary, tertiaryContainer = p.offlineSoft, onTertiaryContainer = p.ink,
        background = p.canvas, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
        surfaceVariant = p.muted, onSurfaceVariant = p.secondary, outline = p.border, outlineVariant = p.border,
        surfaceTint = p.olive, surfaceContainerLowest = p.canvas, surfaceContainerLow = p.surface,
        surfaceContainer = p.surface, surfaceContainerHigh = p.muted, surfaceContainerHighest = p.muted,
        inverseSurface = if (darkTheme) NousLightPalette.surface else NousDarkPalette.surface,
        inverseOnSurface = if (darkTheme) NousLightPalette.ink else NousDarkPalette.ink,
        inversePrimary = if (darkTheme) NousLightPalette.olive else NousDarkPalette.olive,
    )
    CompositionLocalProvider(LocalNousPalette provides p, LocalReduceTransparency provides reduceTransparency,
        LocalReduceMotion provides reduceMotion, LocalNousGlassStyle provides glass) {
        MaterialTheme(colorScheme = scheme, typography = NousTypography,
            shapes = Shapes(extraSmall = NousShapes.compact, small = NousShapes.control, medium = NousShapes.card,
                large = NousShapes.panel, extraLarge = NousShapes.panel), content = content)
    }
}
