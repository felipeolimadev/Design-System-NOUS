package com.nous.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.nous.designsystem.ui.LucideIcons
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.foundation.*
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*
import kotlin.math.roundToInt

/** Five product identities exercise one component contract; the final pair remains a legacy adapter diagnostic. */
@Composable
internal fun ThemeFoundationLab(onExit: () -> Unit) {
    CatalogTheme {
        var profileId by remember { mutableStateOf(NousProductProfiles.Hub.id) }
        val profile = remember(profileId) { NousProductProfiles.all.first { it.id == profileId } }
        var accentId by remember(profile.id) { mutableStateOf(profile.accents.default.id) }
        val requestedChoice = if (profile.appearance.supportsLight && profile.appearance.supportsDark) {
            LocalCatalogAppearance.current.theme
        } else profile.appearance.defaultChoice

        // The profile must wrap GlassStage itself so the stage, backdrop and overlay portal inherit
        // the same semantic theme as the screen and its components.
        ProvideNousProductProfile(
            profile,
            choice = requestedChoice,
            overrides = NousThemeOverrides(accentId = accentId.takeIf { profile.accents.userSelectable }),
        ) {
            val profileClear = clear
            val dark = profileClear.dark
            LabSystemBars(dark)
            val editorial = NousThemeConfig(
                colors = NousColors(actionPrimary = Color(0xFF45684D), surfaceWash = if (dark) Color(0xFFB7CEB3).copy(alpha = .14f) else Color(0xFFF0F2E4).copy(alpha = .78f)),
                typography = NousTypography(actionLabel = ClearType.BodyStrong.copy(fontFamily = FontFamily.Serif), body = ClearType.Body.copy(fontFamily = FontFamily.Serif)),
                shapes = NousShapes(RoundedCornerShape(12.dp), RoundedCornerShape(18.dp), RoundedCornerShape(8.dp)),
            )
            val spatial = NousThemeConfig(
                colors = NousColors(actionPrimary = Color(0xFF315C9B), surfaceWash = if (dark) Color(0xFF9EBCE6).copy(alpha = .14f) else Color(0xFFE4EDF9).copy(alpha = .72f)),
                typography = NousTypography(actionLabel = ClearType.BodyStrong.copy(fontFamily = FontFamily.SansSerif), body = ClearType.Body.copy(fontFamily = FontFamily.SansSerif)),
                shapes = NousShapes(RoundedCornerShape(28.dp), RoundedCornerShape(32.dp), RoundedCornerShape(24.dp)),
            )
            GlassStage(
                wallpaper = {
                    val lifted = profileClear.glass.compositeOver(profileClear.desk)
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                        listOf(profileClear.desk, lifted, profileClear.desk),
                    )))
                },
                screens = {
                    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                        .verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Theme foundation", color = profileClear.ink, style = ClearType.Headline)
                        Text("Five product identities. One shared component contract.", color = profileClear.inkSoft, style = ClearType.Body)
                        Text("Choose a profile to inspect the same specimen on its own themed stage.",
                            color = profileClear.inkSoft, style = MaterialTheme.typography.bodySmall)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                NousProductProfiles.all.take(3).forEach { option ->
                                    GlassTextAction(option.name, { profileId = option.id }, modifier = Modifier.weight(1f),
                                        primary = option.id == profile.id)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                NousProductProfiles.all.drop(3).forEach { option ->
                                    GlassTextAction(option.name, { profileId = option.id }, modifier = Modifier.weight(1f),
                                        primary = option.id == profile.id)
                                }
                            }
                        }
                        ProductProfileSpecimen(profile, accentId, onAccentChange = { accentId = it })
                        Text("Legacy adapter diagnostics", color = profileClear.ink, style = ClearType.Title)
                        Text("These two opt-in fixtures preserve the old NousThemeConfig and spacing APIs; they are not product profiles.",
                            color = profileClear.inkSoft, style = ClearType.Caption)
                        LegacyThemeSpecimen("Editorial", "Legacy typography and spacing override", editorial, FontFamily.Serif,
                            NousSpacing(rowHorizontal = 12.dp, rowVertical = 6.dp, rowIconGap = 10.dp, fieldHorizontal = 12.dp, fieldVertical = 9.dp, rowMinHeight = 48.dp, fieldMinHeight = 48.dp))
                        LegacyThemeSpecimen("Spatial", "Legacy override remains explicit and scoped", spatial, FontFamily.SansSerif,
                            NousSpacing(rowHorizontal = 20.dp, rowVertical = 13.dp, rowIconGap = 16.dp, fieldHorizontal = 20.dp, fieldVertical = 15.dp, rowMinHeight = 60.dp, fieldMinHeight = 60.dp))
                        GlassTextAction("Back to catalog", onExit)
                    }
                },
                chrome = {},
            )
        }
    }
}

@Composable
private fun ProductProfileSpecimen(
    profile: NousProductProfile,
    accentId: String,
    onAccentChange: (String) -> Unit,
) {
    var input by remember(profile.id) { mutableStateOf("") }
    var selected by remember(profile.id) { mutableStateOf(false) }
    var rowHeight by remember(profile.id) { mutableIntStateOf(0) }
    var fieldHeight by remember(profile.id) { mutableIntStateOf(0) }
    val tokens = LocalNousResolvedTokens.current!!
    val density = LocalDensity.current
    val rowHeightDp = with(density) { rowHeight.toDp() }
    val fieldHeightDp = with(density) { fieldHeight.toDp() }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(profile.name, color = clear.ink, style = MaterialTheme.typography.titleLarge)
            Text(profile.direction, color = clear.inkSoft, style = MaterialTheme.typography.labelLarge)
            Text("${profile.id} · ${if (tokens.isDark) "Dark" else "Light"} · ${tokens.semantic.density}",
                color = clear.inkSoft, style = MaterialTheme.typography.bodySmall)
            if (profile.accents.userSelectable) {
                Text("Accent", color = clear.inkSoft, style = MaterialTheme.typography.labelSmall)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    profile.accents.options.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { option ->
                                GlassTextAction(option.label, { onAccentChange(option.id) },
                                    modifier = Modifier.weight(1f), primary = accentId == option.id)
                            }
                        }
                    }
                }
            }
            GlassTextField(input, { input = it }, "${profile.name} search",
                modifier = Modifier.onSizeChanged { fieldHeight = it.height })
            GlassRow("${profile.name} library", { selected = !selected },
                modifier = Modifier.onSizeChanged { rowHeight = it.height },
                icon = LucideIcons.Bookmark,
                accent = tokens.components.selection.active,
                value = if (selected) "Selected" else "12")
            Text("${profile.name} row: ${rowHeightDp.value.roundToInt()}dp | field: ${fieldHeightDp.value.roundToInt()}dp | hit target: ${tokens.primitives.minimumTouchTarget.value.roundToInt()}dp",
                color = clear.inkSoft, style = MaterialTheme.typography.bodySmall)
            Text("Button ${profile.variants.button} · Chip ${profile.variants.chip} · Field ${profile.variants.textField} · Card ${profile.variants.card} · Dock ${profile.variants.navigation} · Sheet ${profile.variants.overlay}",
                color = clear.inkFaint, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassTextAction(if (selected) "Selected" else "Select", { selected = !selected }, primary = true)
                GlassTextAction("Cancel", { selected = false })
            }
            Text("Paper · Mineral · Glass · Clay · Spatial", color = clear.inkFaint, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun LegacyThemeSpecimen(title: String, subtitle: String, config: NousThemeConfig, family: FontFamily, spacing: NousSpacing) {
    var input by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(false) }
    var rowHeight by remember { mutableIntStateOf(0) }
    var fieldHeight by remember { mutableIntStateOf(0) }
    ProvideNousTheme(config) {
        ProvideNousSpacing(spacing) {
            ProvideNousEditorialTypography(NousEditorialTypography(
                title = ClearType.Title.copy(fontFamily = family),
                label = ClearType.Label.copy(fontFamily = family),
            )) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(title, color = clear.ink, style = nousTextStyle(NousTextRole.Title))
                        Text(subtitle, color = clear.inkSoft, style = nousTextStyle(NousTextRole.Label))
                        GlassTextField(input, { input = it }, "$title search",
                            modifier = Modifier.onSizeChanged { fieldHeight = it.height })
                        GlassRow("$title library", { selected = !selected },
                            modifier = Modifier.onSizeChanged { rowHeight = it.height },
                            icon = LucideIcons.Bookmark, accent = if (clear.dark) {
                            androidx.compose.ui.graphics.lerp(config.colors.actionPrimary ?: clear.ink, Color.White, .48f)
                        } else config.colors.actionPrimary ?: clear.ink,
                            value = if (selected) "Selected" else "12")
                        Text("$title row: $rowHeight px | field: $fieldHeight px",
                            color = clear.inkSoft, style = nousTextStyle(NousTextRole.Label))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassTextAction(if (selected) "Selected" else "Select", { selected = !selected }, primary = true)
                            GlassTextAction("Cancel", { selected = false })
                        }
                    }
                }
            }
        }
    }
}
