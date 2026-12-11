package com.felipeserver.nous.spatial.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousIcons
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.spatial.*

/** Debug-only comparison of existing symbols. No new production glyphs. */
class IconographyReviewActivity : ComponentActivity() {
    var darkTheme by mutableStateOf(false)
    var rtl by mutableStateOf(false)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OrganicSpatialTheme(NousProductProfile.Editorial, SpatialDirection.Editorial,
                darkTheme = darkTheme, reduceTransparency = true, reduceMotion = true) {
                Column(Modifier.fillMaxSize().background(NousColors.Canvas).safeDrawingPadding()
                    .verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("NOUS / ICONOGRAFIA · P0", style = MaterialTheme.typography.labelLarge)
                    IconScaleBoard("navigation", listOf("Home" to NousSymbols.Home,
                        "Search" to NousSymbols.Search, "Bookmark" to NousSymbols.Bookmark,
                        "Link" to NousSymbols.Link))
                    IconScaleBoard("commands", listOf("Add" to NousSymbols.Add,
                        "Close" to NousSymbols.Close, "Check" to NousSymbols.Check,
                        "More" to NousSymbols.More))
                    IconScaleBoard("instrument", listOf("Lens" to NousSymbols.Lens,
                        "Orbit" to NousSymbols.Orbit, "Adjust" to NousSymbols.Adjust))
                    Text("Direção lógica: voltar (legado) e busca (original)")
                    CompositionLocalProvider(LocalLayoutDirection provides
                        if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon( NousIcons.Back, null, Modifier.size(32.dp).testTag("glyph-back"),
                                tint = NousColors.Ink)
                            Icon( NousSymbols.Search, null, Modifier.size(32.dp).testTag("glyph-search"),
                                tint = NousColors.Ink)
                        }
                    }
                    SelectionReference()
                }
            }
        }
    }
}

@Composable
private fun IconScaleBoard(id: String, glyphs: List<Pair<String, ImageVector>>) {
    Column(Modifier.fillMaxWidth().testTag("icon-board-$id").background(NousColors.Surface)
        .padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth()) {
            for (size in listOf(16,20,24,32)) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text("$size dp", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        for ((name,vector) in glyphs) {
            Text(name, style = MaterialTheme.typography.labelMedium)
            Row(Modifier.fillMaxWidth()) {
                for (size in listOf(16,20,24,32)) {
                    Box(Modifier.weight(1f).height(40.dp), contentAlignment = Alignment.Center) {
                        Icon(vector, null, Modifier.size(size.dp).testTag("glyph-$name-$size"),
                            tint = NousColors.Ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionReference() {
    var selected by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().testTag("icon-selection").background(NousColors.Surface)
        .padding(8.dp).selectableGroup()) {
        for ((value,label) in listOf(false to "Não salvo", true to "Salvo")) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .selectable(selected = selected == value, role = Role.RadioButton,
                    onClick = { selected = value })
                .testTag(if(value) "icon-choice-saved" else "icon-choice-unsaved")
                .padding(8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(NousSymbols.Bookmark, null, Modifier.size(24.dp), tint = NousColors.Ink)
                Text(label, Modifier.weight(1f))
                if (selected == value) Icon(NousSymbols.Check, null, Modifier.size(24.dp),
                    tint = NousColors.Olive)
            }
        }
    }
}
