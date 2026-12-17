package com.nous.designsystem.ui.foundation

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nous.designsystem.ui.ThemeChoice
import java.util.Collections

/** Stable product identity. Product IDs are data, never component implementation selectors. */
enum class NousProductId { Hub, Orbit, Lens, Folio, Updates }

enum class NousContentDensity { Compact, Regular, Comfortable }

enum class NousSurfaceRole { Canvas, Reading, Card, Control, Navigation, Overlay, Spatial }

/** Design intent from Master Visual Reference v2.0, not a renderer or an optical-quality preset. */
enum class NousSurfaceMaterial { Paper, Mineral, Glass, Clay, Spatial }

/** Maps semantic material intent to the existing renderer without changing its optical parameters. */
fun NousSurfaceMaterial.toRendererMaterial(): NousMaterial = when (this) {
    NousSurfaceMaterial.Paper, NousSurfaceMaterial.Mineral, NousSurfaceMaterial.Clay -> NousMaterial.Editorial
    NousSurfaceMaterial.Glass -> NousMaterial.Frosted
    NousSurfaceMaterial.Spatial -> NousMaterial.Refractive
}

@Immutable
data class NousSurfaceMaterialPolicy(
    val canvas: NousSurfaceMaterial = NousSurfaceMaterial.Paper,
    val reading: NousSurfaceMaterial = NousSurfaceMaterial.Paper,
    val card: NousSurfaceMaterial = NousSurfaceMaterial.Mineral,
    val control: NousSurfaceMaterial = NousSurfaceMaterial.Clay,
    val navigation: NousSurfaceMaterial = NousSurfaceMaterial.Glass,
    val overlay: NousSurfaceMaterial = NousSurfaceMaterial.Glass,
    val spatial: NousSurfaceMaterial = NousSurfaceMaterial.Spatial,
) {
    fun forRole(role: NousSurfaceRole): NousSurfaceMaterial = when (role) {
        NousSurfaceRole.Canvas -> canvas
        NousSurfaceRole.Reading -> reading
        NousSurfaceRole.Card -> card
        NousSurfaceRole.Control -> control
        NousSurfaceRole.Navigation -> navigation
        NousSurfaceRole.Overlay -> overlay
        NousSurfaceRole.Spatial -> spatial
    }

    companion object {
        /** Shared material grammar; profiles may change a role only with a documented product reason. */
        val MasterReference = NousSurfaceMaterialPolicy()
    }
}

@Immutable
data class NousAppearancePolicy(
    val supportsLight: Boolean,
    val supportsDark: Boolean,
    val defaultChoice: ThemeChoice = ThemeChoice.System,
) {
    init {
        require(supportsLight || supportsDark) { "A product profile must support at least one appearance mode." }
        require(defaultChoice != ThemeChoice.Light || supportsLight) { "The default light mode is not supported." }
        require(defaultChoice != ThemeChoice.Dark || supportsDark) { "The default dark mode is not supported." }
        require(defaultChoice != ThemeChoice.System || supportsLight && supportsDark) {
            "System appearance requires both light and dark palettes."
        }
    }
}

/** Material 3 semantic roles plus NOUS roles not represented by ColorScheme. */
@Immutable
data class NousSemanticColors(
    val colorScheme: ColorScheme,
    val canvas: Color = colorScheme.background,
    val surfaceRaised: Color = colorScheme.surfaceContainerHigh,
    val textTertiary: Color = colorScheme.onSurfaceVariant,
    val selection: Color = colorScheme.primary,
    val selectionContainer: Color = colorScheme.primaryContainer,
    val focusRing: Color = colorScheme.primary,
    val success: Color? = null,
    val successContainer: Color? = null,
    val warning: Color? = null,
    val warningContainer: Color? = null,
    val info: Color? = null,
    val infoContainer: Color? = null,
    val glassWash: Color = colorScheme.surfaceVariant,
    val glassFrost: Color = colorScheme.surface,
    val glassRim: Color = colorScheme.outline,
    val navigationSurface: Color = colorScheme.surfaceContainerLow,
    val scrim: Color = colorScheme.scrim,
) {
    init {
        val required = listOf(
            canvas, surfaceRaised, textTertiary, selection, selectionContainer,
            focusRing, glassWash, glassFrost, glassRim, navigationSurface, scrim,
        )
        require(required.all { it.isSpecified }) { "Required semantic colors must be specified." }
        require(listOfNotNull(success, successContainer, warning, warningContainer, info, infoContainer)
            .all { it.isSpecified }) { "Optional semantic colors must be specified when present." }
        // Every semantic foreground role must be fully opaque. Alpha belongs to surface/material
        // roles and is evaluated after composition; translucent text/ink silently loses contrast.
        val opaqueForegrounds = listOf(
            colorScheme.primary, colorScheme.onPrimary, colorScheme.onPrimaryContainer,
            colorScheme.secondary, colorScheme.onSecondary, colorScheme.onSecondaryContainer,
            colorScheme.tertiary, colorScheme.onTertiary, colorScheme.onTertiaryContainer,
            colorScheme.onBackground, colorScheme.onSurface, colorScheme.onSurfaceVariant,
            colorScheme.inverseOnSurface, colorScheme.error, colorScheme.onError,
            colorScheme.onErrorContainer, canvas, surfaceRaised, textTertiary, selection, focusRing,
        ) + listOfNotNull(success, warning, info)
        require(opaqueForegrounds.all { it.alpha == 1f }) {
            "Text, accent, focus and status foreground roles must be opaque; translucency belongs to material roles."
        }
    }
}

/** Consumer-owned typefaces are injected into shared semantic roles; the library does not copy app fonts. */
@Immutable
data class NousTypographyTokens(
    val display: TextStyle? = null,
    val headline: TextStyle? = null,
    val title: TextStyle? = null,
    val body: TextStyle? = null,
    val bodyStrong: TextStyle? = null,
    val actionLabel: TextStyle? = null,
    val label: TextStyle? = null,
    val caption: TextStyle? = null,
    val eyebrow: TextStyle? = null,
    val mono: TextStyle? = null,
    val editorial: TextStyle? = null,
) {
    companion object {
        /** Shared type scale. Consumers may override font families/roles without copying the scale. */
        val Default = NousTypographyTokens(
            display = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-.8).sp),
            headline = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = (-.5).sp),
            title = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = (-.2).sp),
            body = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
            bodyStrong = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
            actionLabel = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
            label = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
            caption = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
            eyebrow = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 1.1.sp),
            mono = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp, fontFeatureSettings = "tnum"),
            editorial = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = (-.5).sp),
        )
    }
}

private fun mergeTypographyStyle(base: TextStyle?, override: TextStyle?): TextStyle? = when {
    base == null -> override
    override == null -> base
    else -> base.merge(override)
}

private fun mergeTypography(base: NousTypographyTokens, override: NousTypographyTokens) = NousTypographyTokens(
    display = mergeTypographyStyle(base.display, override.display),
    headline = mergeTypographyStyle(base.headline, override.headline),
    title = mergeTypographyStyle(base.title, override.title),
    body = mergeTypographyStyle(base.body, override.body),
    bodyStrong = mergeTypographyStyle(base.bodyStrong, override.bodyStrong),
    actionLabel = mergeTypographyStyle(base.actionLabel, override.actionLabel),
    label = mergeTypographyStyle(base.label, override.label),
    caption = mergeTypographyStyle(base.caption, override.caption),
    eyebrow = mergeTypographyStyle(base.eyebrow, override.eyebrow),
    mono = mergeTypographyStyle(base.mono, override.mono),
    editorial = mergeTypographyStyle(base.editorial, override.editorial),
)

@Immutable
data class NousSemanticTokens(
    val colors: NousSemanticColors,
    val typography: NousTypographyTokens = NousTypographyTokens.Default,
    val materials: NousSurfaceMaterialPolicy = NousSurfaceMaterialPolicy.MasterReference,
    val density: NousContentDensity = NousContentDensity.Regular,
)

@Immutable
data class NousAccentOption(
    val id: String,
    val label: String,
    val color: Color,
    val onColor: Color,
    val container: Color? = null,
    val onContainer: Color? = null,
) {
    init {
        require(id.isNotBlank() && label.isNotBlank())
        require(color.isSpecified && color.alpha == 1f)
        require(onColor.isSpecified && onColor.alpha == 1f)
        require(container == null || container.isSpecified)
        require(onContainer == null || onContainer.isSpecified && onContainer.alpha == 1f)
    }
}

/** A host may persist the selected ID; this immutable policy never reads or writes storage. */
@Immutable
class NousAccentPolicy(
    val default: NousAccentOption,
    options: List<NousAccentOption> = listOf(default),
    val userSelectable: Boolean = false,
) {
    val options: List<NousAccentOption> = Collections.unmodifiableList(options.toList())

    init {
        require(this.options.isNotEmpty())
        require(this.options.map { it.id }.distinct().size == this.options.size)
        require(this.options.any { it.id == default.id })
        require(if (userSelectable) this.options.size > 1 else this.options.size == 1) {
            "Selectable accent policies need multiple options; fixed policies expose only their default."
        }
    }

    fun resolve(id: String?): NousAccentOption {
        if (id == null) return default
        require(userSelectable) { "This product does not expose a user-selectable accent." }
        return options.firstOrNull { it.id == id }
            ?: throw IllegalArgumentException("Unknown accent '$id' for this product profile.")
    }
}


enum class NousButtonVariant { Filled, Tonal, Outlined, Text, IconOnly }
enum class NousChipVariant { Assist, Filter, Input, Suggestion }
enum class NousTextFieldVariant { Standard, Search }
enum class NousCardVariant { Filled, Elevated, Outlined, Media }
enum class NousNavigationVariant { Bar, Rail, Dock }
enum class NousOverlayVariant { Dialog, Sheet, Popover }

/** Shared starting variants, not per-product component implementations or styling forks. */
@Immutable
data class NousComponentVariantDefaults(
    val button: NousButtonVariant = NousButtonVariant.Filled,
    val chip: NousChipVariant = NousChipVariant.Assist,
    val textField: NousTextFieldVariant = NousTextFieldVariant.Standard,
    val card: NousCardVariant = NousCardVariant.Elevated,
    val navigation: NousNavigationVariant = NousNavigationVariant.Dock,
    val overlay: NousOverlayVariant = NousOverlayVariant.Sheet,
)

/** Immutable design-time contract. It contains semantic values, never component implementations. */
@Immutable
data class NousProductProfile(
    val id: NousProductId,
    val name: String,
    val direction: String,
    val appearance: NousAppearancePolicy,
    val light: NousSemanticTokens?,
    val dark: NousSemanticTokens?,
    val accents: NousAccentPolicy,
    val variants: NousComponentVariantDefaults = NousComponentVariantDefaults(),
) {
    init {
        require(name.isNotBlank() && direction.isNotBlank())
        require(!appearance.supportsLight || light != null) { "A supported light mode requires light semantic tokens." }
        require(!appearance.supportsDark || dark != null) { "A supported dark mode requires dark semantic tokens." }
        if (accents.userSelectable) {
            listOfNotNull(light, dark).forEach { tokens ->
                require(tokens.colors.colorScheme.primary == accents.default.color &&
                    tokens.colors.colorScheme.onPrimary == accents.default.onColor) {
                    "The default selectable accent and its foreground must match every supported palette's primary roles."
                }
                require(accents.default.container == null || tokens.colors.colorScheme.primaryContainer == accents.default.container)
                require(accents.default.onContainer == null || tokens.colors.colorScheme.onPrimaryContainer == accents.default.onContainer)
            }
        }
    }

    fun tokensFor(isDark: Boolean): NousSemanticTokens {
        require(if (isDark) appearance.supportsDark else appearance.supportsLight) {
            "Profile $id does not support the requested ${if (isDark) "dark" else "light"} appearance."
        }
        return if (isDark) dark!! else light!!
    }

    /** Injects app-owned font resources without changing the palette or shared component contract. */
    fun withTypography(typography: NousTypographyTokens): NousProductProfile = copy(
        light = light?.let { it.copy(typography = mergeTypography(it.typography, typography)) },
        dark = dark?.let { it.copy(typography = mergeTypography(it.typography, typography)) },
    )
}

/** Runtime preferences are supplied by the host and are never persisted by the design system. */
@Immutable
data class NousThemeOverrides(val accentId: String? = null) {
    init { require(accentId == null || accentId.isNotBlank()) }
}

val LocalNousProductProfile = staticCompositionLocalOf<NousProductProfile?> { null }

/** Resolve unsupported explicit choices to the profile's only supported appearance. */
fun resolveNousThemeChoice(
    profile: NousProductProfile,
    requested: ThemeChoice,
): ThemeChoice = when (requested) {
    ThemeChoice.System -> when {
        profile.appearance.supportsLight && profile.appearance.supportsDark -> ThemeChoice.System
        profile.appearance.supportsDark -> ThemeChoice.Dark
        else -> ThemeChoice.Light
    }
    ThemeChoice.Light -> if (profile.appearance.supportsLight) ThemeChoice.Light
        else if (profile.appearance.supportsDark) ThemeChoice.Dark else ThemeChoice.Light
    ThemeChoice.Dark -> if (profile.appearance.supportsDark) ThemeChoice.Dark
        else if (profile.appearance.supportsLight) ThemeChoice.Light else ThemeChoice.Dark
}

/** Canonical reference profiles. Typography remains injectable from each consumer's own font resources. */
object NousProductProfiles {
    private val hubMint = NousAccentOption(
        id = "mint", label = "Mint", color = Color(0xFFC3F0D4), onColor = Color(0xFF24382B),
        container = Color(0xFFC3F0D4).copy(alpha = .10f), onContainer = Color(0xFFC3F0D4),
    )
    private val hubAccents = NousAccentPolicy(
        default = hubMint,
        options = listOf(
            hubMint,
            NousAccentOption("lavender", "Lavender", Color(0xFFD5C8F4), Color(0xFF383150), Color(0xFFD5C8F4).copy(alpha = .10f), Color(0xFFD5C8F4)),
            NousAccentOption("blue", "Blue", Color(0xFFBDDBFA), Color(0xFF2B3E52), Color(0xFFBDDBFA).copy(alpha = .10f), Color(0xFFBDDBFA)),
            NousAccentOption("peach", "Peach", Color(0xFFF3C9AC), Color(0xFF4A382A), Color(0xFFF3C9AC).copy(alpha = .10f), Color(0xFFF3C9AC)),
        ),
        userSelectable = true,
    )

    private val hubColors = NousSemanticColors(
        colorScheme = darkColorScheme(
            primary = hubMint.color, onPrimary = hubMint.onColor,
            primaryContainer = hubMint.container!!, onPrimaryContainer = hubMint.onContainer!!,
            secondary = hubMint.color, onSecondary = hubMint.onColor,
            tertiary = hubMint.color, onTertiary = hubMint.onColor,
            background = Color(0xFF0C0E12), onBackground = Color(0xFFEDF0F3),
            surface = Color(0xFF161A22), onSurface = Color(0xFFEDF0F3),
            onSurfaceVariant = Color(0xFF8A8E9A), outline = Color(0xFF2D333D),
            outlineVariant = Color(0xFF2D333D),
            surfaceContainerLowest = Color(0xFF101217), surfaceContainerLow = Color(0xFF14191F),
            surfaceContainer = Color(0xFF1A2028), surfaceContainerHigh = Color(0xFF252A33),
            surfaceContainerHighest = Color(0xFF2E343D),
        ),
        canvas = Color(0xFF0C0E12), surfaceRaised = Color(0xFF1A2028),
        textTertiary = Color(0xFF9398A5), selection = hubMint.color,
        selectionContainer = Color(0xFF242D29), focusRing = Color(0xFFBCCABD),
        success = Color(0xFFA6D7B8), glassWash = Color(0xFF14191F),
        glassFrost = Color(0xFF161A22), glassRim = Color(0xFF2D333D),
        navigationSurface = Color(0xFF14191F),
    )

    val Hub = NousProductProfile(
        id = NousProductId.Hub, name = "Hub", direction = "Editorial funcional",
        appearance = NousAppearancePolicy(supportsLight = false, supportsDark = true, defaultChoice = ThemeChoice.Dark),
        light = null, dark = NousSemanticTokens(hubColors), accents = hubAccents,
    )

    private val mineralLight = NousSemanticColors(
        colorScheme = lightColorScheme(
            primary = Color(0xFF58664C), onPrimary = Color(0xFFFBF9F4),
            primaryContainer = Color(0xFFE4E8DB), onPrimaryContainer = Color(0xFF252922),
            secondary = Color(0xFF944E37), onSecondary = Color(0xFFFBF9F4),
            secondaryContainer = Color(0xFFECE9E0), onSecondaryContainer = Color(0xFF252922),
            tertiary = Color(0xFF536B53), onTertiary = Color(0xFFFBF9F4),
            tertiaryContainer = Color(0xFFE5EBE1), onTertiaryContainer = Color(0xFF252922),
            background = Color(0xFFF4F1E9), onBackground = Color(0xFF252922),
            surface = Color(0xFFFBF9F4), onSurface = Color(0xFF252922),
            surfaceVariant = Color(0xFFECE9E0), onSurfaceVariant = Color(0xFF64675F),
            surfaceContainerLowest = Color(0xFFF4F1E9), surfaceContainerLow = Color(0xFFFBF9F4),
            surfaceContainer = Color(0xFFFBF9F4), surfaceContainerHigh = Color(0xFFECE9E0),
            surfaceContainerHighest = Color(0xFFECE9E0), outline = Color(0xFFDFDDD4),
            outlineVariant = Color(0xFFDFDDD4), error = Color(0xFF922D24),
            onError = Color(0xFFFBF9F4), errorContainer = Color(0xFFFFE2DD),
            onErrorContainer = Color(0xFF922D24), scrim = Color.Black.copy(alpha = .20f),
        ),
        canvas = Color(0xFFF4F1E9), surfaceRaised = Color(0xFFECE9E0),
        textTertiary = Color(0xFF5C5E56), selection = Color(0xFF58664C),
        selectionContainer = Color(0xFFE4E8DB), focusRing = Color(0xFF58664C),
        success = Color(0xFF536B53), successContainer = Color(0xFFE5EBE1),
        warning = Color(0xFF704900), warningContainer = Color(0xFFFFE9BC),
        info = Color(0xFF28587C), infoContainer = Color(0xFFE1EFFB),
        glassWash = Color(0xFFFBF9F4).copy(alpha = .68f),
        glassFrost = Color(0xFFFBF9F4).copy(alpha = .88f),
        glassRim = Color.White.copy(alpha = .88f), navigationSurface = Color(0xFFFBF9F4),
        scrim = Color.Black.copy(alpha = .20f),
    )
    private val mineralDark = NousSemanticColors(
        colorScheme = darkColorScheme(
            primary = Color(0xFFB8C99F), onPrimary = Color(0xFF252922),
            primaryContainer = Color(0xFF3B4634), onPrimaryContainer = Color(0xFFF0EBDD),
            secondary = Color(0xFFE2A087), onSecondary = Color(0xFF252922),
            secondaryContainer = Color(0xFF32372F), onSecondaryContainer = Color(0xFFF0EBDD),
            tertiary = Color(0xFFB5CBAF), onTertiary = Color(0xFF20231E),
            tertiaryContainer = Color(0xFF354238), onTertiaryContainer = Color(0xFFF0EBDD),
            background = Color(0xFF20231E), onBackground = Color(0xFFF0EBDD),
            surface = Color(0xFF292D26), onSurface = Color(0xFFF0EBDD),
            surfaceVariant = Color(0xFF32372F), onSurfaceVariant = Color(0xFFC1C2B7),
            surfaceContainerLowest = Color(0xFF20231E), surfaceContainerLow = Color(0xFF292D26),
            surfaceContainer = Color(0xFF292D26), surfaceContainerHigh = Color(0xFF32372F),
            surfaceContainerHighest = Color(0xFF32372F), outline = Color(0xFF484D43),
            outlineVariant = Color(0xFF484D43), error = Color(0xFFFFB4A9),
            onError = Color(0xFF252922), errorContainer = Color(0xFF5A211C),
            onErrorContainer = Color(0xFFFFB4A9), scrim = Color.Black.copy(alpha = .40f),
        ),
        canvas = Color(0xFF20231E), surfaceRaised = Color(0xFF32372F),
        textTertiary = Color(0xFFA4A69B), selection = Color(0xFFB8C99F),
        selectionContainer = Color(0xFF3B4634), focusRing = Color(0xFFB8C99F),
        success = Color(0xFFB5CBAF), successContainer = Color(0xFF354238),
        warning = Color(0xFFFFD58A), warningContainer = Color(0xFF49371A),
        info = Color(0xFFB8D5F0), infoContainer = Color(0xFF263D53),
        glassWash = Color(0xFF32372F).copy(alpha = .58f),
        glassFrost = Color(0xFF32372F).copy(alpha = .80f),
        glassRim = Color.White.copy(alpha = .22f), navigationSurface = Color(0xFF292D26),
        scrim = Color.Black.copy(alpha = .40f),
    )

    private fun mineralAccent(scheme: ColorScheme) = NousAccentPolicy(
        default = NousAccentOption("olive", "Olive", scheme.primary, scheme.onPrimary, scheme.primaryContainer, scheme.onPrimaryContainer),
    )

    val Orbit = NousProductProfile(
        id = NousProductId.Orbit, name = "Orbit", direction = "Spatial contextual",
        appearance = NousAppearancePolicy(supportsLight = true, supportsDark = true),
        light = NousSemanticTokens(mineralLight), dark = NousSemanticTokens(mineralDark),
        accents = mineralAccent(mineralLight.colorScheme),
    )

    val Folio = NousProductProfile(
        id = NousProductId.Folio, name = "Folio", direction = "Editorial imersivo",
        appearance = NousAppearancePolicy(supportsLight = true, supportsDark = true),
        light = NousSemanticTokens(mineralLight), dark = NousSemanticTokens(mineralDark),
        accents = mineralAccent(mineralLight.colorScheme),
    )

    private val lensLightScheme = lightColorScheme(
        primary = Color(0xFF8A5A00), onPrimary = Color(0xFFFFFDF9),
        primaryContainer = Color(0xFFF4E2BF), onPrimaryContainer = Color(0xFF2B1B00),
        secondary = Color(0xFF4A505C), onSecondary = Color(0xFFF6F4EF),
        secondaryContainer = Color(0xFFDFD9CE), onSecondaryContainer = Color(0xFF16181D),
        tertiary = Color(0xFF1E6B3E), onTertiary = Color(0xFFF4FFF7),
        tertiaryContainer = Color(0xFFD3ECDC), onTertiaryContainer = Color(0xFF072B16),
        background = Color(0xFFF6F4EF), onBackground = Color(0xFF16181D),
        surface = Color(0xFFF6F4EF), onSurface = Color(0xFF16181D),
        surfaceVariant = Color(0xFFDFD9CE), onSurfaceVariant = Color(0xFF4A505C),
        surfaceContainerLowest = Color(0xFFFCFBF8), surfaceContainerLow = Color(0xFFF0EDE6),
        surfaceContainer = Color(0xFFEAE6DD), surfaceContainerHigh = Color(0xFFDFD9CE),
        surfaceContainerHighest = Color(0xFFD5CEC1), outline = Color(0xFF7E786C),
        outlineVariant = Color(0xFFC5BEB0), error = Color(0xFFB3261E),
        onError = Color(0xFFFFF8F7), errorContainer = Color(0xFFF7DCD9),
        onErrorContainer = Color(0xFF410E0B), scrim = Color(0xFF16181D),
    )
    private val lensDarkScheme = darkColorScheme(
        primary = Color(0xFFE5A93C), onPrimary = Color(0xFF191204),
        primaryContainer = Color(0xFF3A2A0C), onPrimaryContainer = Color(0xFFF7D794),
        secondary = Color(0xFF9CA5B4), onSecondary = Color(0xFF14171C),
        secondaryContainer = Color(0xFF252A34), onSecondaryContainer = Color(0xFFECEFF4),
        tertiary = Color(0xFF7CC998), onTertiary = Color(0xFF042914),
        tertiaryContainer = Color(0xFF123822), onTertiaryContainer = Color(0xFFB7EAD0),
        background = Color(0xFF0B0C0E), onBackground = Color(0xFFECEFF4),
        surface = Color(0xFF0B0C0E), onSurface = Color(0xFFECEFF4),
        surfaceVariant = Color(0xFF1D2129), onSurfaceVariant = Color(0xFF9CA5B4),
        surfaceContainerLowest = Color(0xFF08090B), surfaceContainerLow = Color(0xFF101216),
        surfaceContainer = Color(0xFF14171C), surfaceContainerHigh = Color(0xFF1D2129),
        surfaceContainerHighest = Color(0xFF252A34), outline = Color(0xFF4B5363),
        outlineVariant = Color(0xFF2D3340), error = Color(0xFFF28B82),
        onError = Color(0xFF3D0804), errorContainer = Color(0xFF561812),
        onErrorContainer = Color(0xFFFBD4D0), scrim = Color(0xFF0B0C0E),
    )

    private fun lensColors(scheme: ColorScheme, dark: Boolean) = NousSemanticColors(
        colorScheme = scheme,
        canvas = if (dark) Color(0xFF0B0C0E) else Color(0xFFF6F4EF),
        surfaceRaised = if (dark) Color(0xFF1D2129) else Color(0xFFEAE6DD),
        textTertiary = if (dark) Color(0xFF9CA5B4) else Color(0xFF4A505C),
        selection = scheme.primary, selectionContainer = scheme.primaryContainer,
        focusRing = scheme.primary,
        success = if (dark) Color(0xFF7CC998) else Color(0xFF1E6B3E),
        successContainer = if (dark) Color(0xFF123822) else Color(0xFFD3ECDC),
        warning = if (dark) Color(0xFFE5A93C) else Color(0xFF8A5A00),
        warningContainer = if (dark) Color(0xFF3A2A0C) else Color(0xFFF4E2BF),
        glassWash = if (dark) Color(0xFF14171C) else Color(0xFFF0EDE6),
        glassFrost = if (dark) Color(0xFF1D2129) else Color(0xFFFCFBF8),
        glassRim = scheme.outline, navigationSurface = scheme.surfaceContainerLow,
        scrim = scheme.scrim,
    )

    private fun lensAccent(scheme: ColorScheme) = NousAccentPolicy(
        default = NousAccentOption("amber", "Amber", scheme.primary, scheme.onPrimary, scheme.primaryContainer, scheme.onPrimaryContainer),
    )

    val Lens = NousProductProfile(
        id = NousProductId.Lens, name = "Lens", direction = "Tátil instrumental",
        appearance = NousAppearancePolicy(supportsLight = true, supportsDark = true),
        light = NousSemanticTokens(lensColors(lensLightScheme, dark = false)),
        dark = NousSemanticTokens(lensColors(lensDarkScheme, dark = true)),
        accents = lensAccent(lensLightScheme),
    )

    private val updatesLight = lightColorScheme()
    private val updatesDark = darkColorScheme()
    private fun updatesAccent(scheme: ColorScheme) = NousAccentPolicy(
        default = NousAccentOption("material-default", "Material 3 default", scheme.primary, scheme.onPrimary,
            scheme.primaryContainer, scheme.onPrimaryContainer),
    )

    val Updates = NousProductProfile(
        id = NousProductId.Updates, name = "Updates", direction = "Utilitário e preciso",
        appearance = NousAppearancePolicy(supportsLight = true, supportsDark = true),
        light = NousSemanticTokens(NousSemanticColors(updatesLight)),
        dark = NousSemanticTokens(NousSemanticColors(updatesDark)),
        accents = updatesAccent(updatesLight),
    )

    val all: List<NousProductProfile> = Collections.unmodifiableList(listOf(Hub, Orbit, Lens, Folio, Updates))
    fun get(id: NousProductId): NousProductProfile = all.first { it.id == id }
}
