// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/** Shared morphing indicator only; optical container and lifecycle remain caller-owned. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun GlassLoaderIndicator(modifier: Modifier, color: Color) {
    LoadingIndicator(modifier, color = color, polygons = LoadingIndicatorDefaults.IndeterminateIndicatorPolygons)
}
