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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.spatial.*

/** Debug-only controlled RGB8 gradient comparison, not the procedural renderer. */
class MineralReviewActivity : ComponentActivity() {
    var darkTheme by mutableStateOf(false)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, SpatialDirection.Editorial,
                darkTheme = darkTheme, reduceTransparency = true, reduceMotion = true) {
                Column(Modifier.fillMaxSize().background(NousColors.Canvas).safeDrawingPadding()
                    .verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("NOUS / MINERAL · P0", style = MaterialTheme.typography.labelLarge)
                    Text("Comparação de gradiente sólido; sem shader procedural.",
                        style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
                    for (variant in mineralSpecimens(darkTheme)) {
                        Text(variant.id, style = MaterialTheme.typography.labelMedium)
                        Column(Modifier.fillMaxWidth().testTag("mineral-${variant.id}")
                            .clip(SpatialGeometry.panel)
                            .background(Brush.verticalGradient(listOf(variant.top,variant.base,variant.bottom)))
                            .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("O detalhe importa.", style = MaterialTheme.typography.headlineSmall,
                                color = variant.foreground)
                            Text("Uma superfície, o mesmo conteúdo.", style = MaterialTheme.typography.bodyMedium,
                                color = variant.foreground)
                            Text("62% · 12 itens", style = MaterialTheme.typography.labelMedium,
                                color = variant.foreground)
                        }
                    }
                    // Semantic accents stay canonical and separate from mineral finish.
                    Text("Olive · seleção", color = NousColors.Olive)
                    Text("Clay · ação", color = NousColors.Clay)
                    Text("Offline · estado", color = NousColors.Offline)
                }
            }
        }
    }
}
