package com.nous.catalog

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.ThemeChoice

/** Catalogue-only preferences, owned by the Activity, shared by every route.
 * A lab can deliberately override material for an A/B specimen without
 * changing the preferences of the host or any consuming application.
 */
internal enum class CatalogBackdrop { Editorial, Optical }

internal data class CatalogAppearance(
    val theme: ThemeChoice,
    val clean: Boolean,
    val backdrop: CatalogBackdrop = CatalogBackdrop.Editorial,
)

internal val LocalCatalogAppearance = staticCompositionLocalOf {
    CatalogAppearance(ThemeChoice.System, false)
}

internal fun catalogIsDark(choice: ThemeChoice, systemDark: Boolean): Boolean =
    when (choice) {
        ThemeChoice.System -> systemDark
        ThemeChoice.Light -> false
        ThemeChoice.Dark -> true
    }

@Composable
internal fun catalogIsDark(): Boolean =
    catalogIsDark(LocalCatalogAppearance.current.theme, isSystemInDarkTheme())

@Composable
internal fun CatalogTheme(cleanAppearance: Boolean = LocalCatalogAppearance.current.clean, content: @Composable () -> Unit) {
    NousTheme(choice = LocalCatalogAppearance.current.theme, cleanAppearance = cleanAppearance, content = content)
}
