package com.felipeserver.nous.spatial.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.spatial.OrganicSpatialTheme
import com.felipeserver.nous.designsystem.spatial.SpatialDirection

/**
 * Debug-only recording entry point for the actual P0StudyLab.
 * No network, user data, permission or alternate implementation.
 * All three variants use the same light Editorial profile and viewport.
 * The normal MainActivity and its instrumented journeys remain unchanged.
 */
@OptIn(ExperimentalComposeUiApi::class)
class LivingSelectionReviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val variant = intent.getIntExtra("variant", 0).coerceIn(0, 2)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, SpatialDirection.Editorial,
                darkTheme = false, reduceTransparency = false, reduceMotion = false) {
                Column(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }
                    .background(NousColors.Canvas)
                    .safeDrawingPadding().verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("NOUS / P0 · Revisão isolada", style = MaterialTheme.typography.labelSmall,
                        color = NousColors.Secondary)
                    P0StudyLab(initialInteractionVariant = variant)
                }
            }
        }
    }
}
