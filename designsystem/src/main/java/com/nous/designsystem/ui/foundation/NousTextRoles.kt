package com.nous.designsystem.ui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import com.nous.designsystem.ui.theme.ClearType

/** Editorial roles extend .18 without changing its data-class constructors or copy signatures. */
@Immutable
data class NousEditorialTypography(
    val headline: TextStyle? = null,
    val title: TextStyle? = null,
    val label: TextStyle? = null,
    val eyebrow: TextStyle? = null,
)

val LocalNousEditorialTypography = staticCompositionLocalOf { NousEditorialTypography() }

/** Replaces the editorial scope. Install beside ProvideNousTheme above GlassStage for portals. */
@Composable
fun ProvideNousEditorialTypography(typography: NousEditorialTypography, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousEditorialTypography provides typography, content = content)
}

enum class NousTextRole { Headline, Title, Body, ActionLabel, Label, Eyebrow }

/** A semantic style for caller-owned text, with the .14 contextual adapter taking precedence.
 * A caller may still pass an explicit style directly to its text component.
 */
@Composable
fun nousTextStyle(role: NousTextRole): TextStyle {
    val appearance = contextualAppearance()
    return when (role) {
        NousTextRole.Headline -> appearance.headline ?: ClearType.Headline
        NousTextRole.Title -> appearance.title ?: ClearType.Title
        NousTextRole.Body -> appearance.body ?: ClearType.Body
        NousTextRole.ActionLabel -> appearance.bodyStrong ?: ClearType.BodyStrong
        NousTextRole.Label -> appearance.label ?: ClearType.Label
        NousTextRole.Eyebrow -> appearance.eyebrow ?: ClearType.Eyebrow
    }
}
