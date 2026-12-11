package com.felipeserver.nous.designsystem.foundation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.felipeserver.nous.designsystem.R

@OptIn(ExperimentalTextApi::class)
private fun family(id: Int) = FontFamily(listOf(400, 500, 600, 700).map { weight ->
    Font(id, weight = FontWeight(weight), variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
})
object NousFonts {
    val Editorial = family(R.font.nous_source_serif)
    val Interface = family(R.font.nous_manrope)
    val Technical = FontFamily.Monospace
}
private fun editorial(style: TextStyle) = style.copy(fontFamily = NousFonts.Editorial)
private fun functional(style: TextStyle) = style.copy(fontFamily = NousFonts.Interface)
val NousEditorialTypography = NousTypography.copy(
    displayLarge = editorial(TextStyle(fontSize = NousGeneratedTokens.spatialTypographyDisplayLargeSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyDisplayLargeLine.sp, letterSpacing = NousGeneratedTokens.spatialTypographyDisplayLargeTracking.sp)),
    displayMedium = editorial(TextStyle(fontSize = NousGeneratedTokens.spatialTypographyDisplayMediumSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyDisplayMediumLine.sp)),
    displaySmall = editorial(NousTypography.displaySmall),
    headlineLarge = editorial(NousTypography.headlineLarge),
    headlineMedium = editorial(NousTypography.headlineMedium),
    headlineSmall = editorial(TextStyle(fontSize = NousGeneratedTokens.spatialTypographyHeadlineSmallSize.sp, lineHeight = NousGeneratedTokens.spatialTypographyHeadlineSmallLine.sp)),
    titleLarge = functional(NousTypography.titleLarge),
    titleMedium = functional(NousTypography.titleMedium),
    titleSmall = functional(NousTypography.titleSmall),
    bodyLarge = functional(NousTypography.bodyLarge),
    bodyMedium = functional(NousTypography.bodyMedium),
    bodySmall = functional(NousTypography.bodySmall),
    labelLarge = functional(NousTypography.labelLarge),
    labelMedium = functional(NousTypography.labelMedium),
    labelSmall = functional(NousTypography.labelSmall)
)
@Composable
fun NousEditorialType(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MaterialTheme.colorScheme, shapes = MaterialTheme.shapes,
        typography = NousEditorialTypography, content = content)
}
