package com.felipeserver.nous.spatial.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.patterns.NousEmptyState
import com.felipeserver.nous.designsystem.spatial.*

/** Debug-only neutral media fixtures. No network or user data. */
class ContentKitReviewActivity : ComponentActivity() {
    var darkTheme by mutableStateOf(false)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, SpatialDirection.Editorial,
                darkTheme = darkTheme, reduceTransparency = true, reduceMotion = true) {
                Column(Modifier.fillMaxSize().background(NousColors.Canvas).safeDrawingPadding()
                    .verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("NOUS / CONTEÚDO · P0", style = MaterialTheme.typography.labelLarge)
                    ContentKitSpecimens()
                }
            }
        }
    }
}

@Composable
private fun KitImage(resource: Int, ratio: Float, description: String?, scale: ContentScale) {
    Image(painterResource(resource), contentDescription = description,
        modifier = Modifier.widthIn(max = 208.dp).fillMaxWidth().aspectRatio(ratio)
            .background(NousColors.Muted), contentScale = scale)
}

@Composable
private fun ContentKitSpecimens() {
    var added by remember { mutableStateOf(false) }
    var retried by remember { mutableStateOf(false) }
    NousMediaCard("Estudo de ritmo e forma", Modifier.fillMaxWidth().testTag("content-illustration"),
        description = "Ilustração geométrica sintética", media = {
            KitImage(R.drawable.p0_editorial_illustration, 4f/3f,
                "Composição abstrata de folhas, círculo e linhas.", ContentScale.Fit)
        })
    for ((name,ratio) in listOf("square" to 1f, "standard" to 4f/3f,
        "wide" to 16f/9f, "portrait" to 3f/4f)) {
        NousMediaCard("Composição geométrica · amostra", Modifier.fillMaxWidth().testTag("content-crop-$name"),
            media = { KitImage(R.drawable.p0_crop_stress, ratio, null, ContentScale.Crop) })
    }
    NousMediaCard("Mídia sintética · teste de recorte, não fotografia.",
        Modifier.fillMaxWidth().testTag("content-contain"), media = {
            KitImage(R.drawable.p0_crop_stress, 3f/4f,
                "Cena de teste com alvo central e marcadores nas bordas.", ContentScale.Fit)
        })
    Column(Modifier.fillMaxWidth().testTag("content-loading"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NousSkeleton(Modifier.widthIn(max = 208.dp).fillMaxWidth().aspectRatio(4f/3f))
        Text("Carregando conteúdo…", color = NousColors.Secondary)
    }
    NousEmptyState(NousSymbols.Bookmark, "Coleção vazia", "Nenhum item nesta coleção.",
        Modifier.testTag("content-empty"), actionLabel = "Adicionar item", onAction = { added = true })
    if (added) Text("Ação de exemplo registrada.", Modifier.testTag("content-added"))
    Column(Modifier.fillMaxWidth().testTag("content-unavailable"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Imagem indisponível.", style = MaterialTheme.typography.titleMedium)
        NousButton({ retried = true }, Modifier.heightIn(min = 48.dp)) { Text("Tentar novamente") }
    }
    if (retried) Text("Nova tentativa de exemplo.", Modifier.testTag("content-retried"))
}
