package com.nous.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*
import kotlinx.coroutines.delay

/** Controlled lifecycle specimen for the actual portal renderer, not a simulated morph. */
@Composable
internal fun MorphLifecycleLab(reduced: Boolean = false, onExit: () -> Unit) {
    var character by remember { mutableStateOf(NousMorphCharacter.Legacy) }
    var anchor by remember { mutableStateOf(Rect.Zero) }
    var mounted by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf(false) }
    var goneCalls by remember { mutableIntStateOf(0) }
    var actions by remember { mutableIntStateOf(0) }
    var switches by remember { mutableIntStateOf(0) }
    var sequence by remember { mutableIntStateOf(0) }
    LaunchedEffect(sequence) {
        if (sequence == 0) return@LaunchedEffect
        mounted = true
        open = true
        delay(120)
        open = false
    }
    CatalogTheme {
        val dark = clear.dark
        LabSystemBars(dark)
        GlassStage(
            wallpaper = {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                    if (dark) listOf(Color(0xFF1F303B), Color(0xFF435267), Color(0xFF202831))
                    else listOf(Color(0xFFDFE8E1), Color(0xFFB4CBD0), Color(0xFFF0E9DB))
                )))
            },
            screens = {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Morph lifecycle lab", color = clear.ink, style = ClearType.Headline)
                    Text(if (reduced) "Motion: Reduced" else "Motion: System", color = clear.inkSoft)
                    Text("Switches: $switches", color = clear.inkSoft)
                    Text("Gone: $goneCalls | Actions: $actions", color = clear.ink, style = ClearType.BodyStrong)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("Button to contextual menu", color = clear.ink)
                        GlassCircle(
                            onClick = { if (!mounted && anchor != Rect.Zero) { mounted = true; open = true } },
                            modifier = Modifier.onGloballyPositioned { anchor = it.boundsInWindow() },
                            label = "Open morph",
                        ) { GlassIcon(LucideIcons.Ellipsis, null) }
                    }
                    OutlinedButton(enabled = !mounted, onClick = {
                        character = if (character == NousMorphCharacter.Legacy)
                            NousMorphCharacter.Precise else NousMorphCharacter.Legacy
                    }) { Text("Character: ${character.name}") }
                    OutlinedButton(enabled = !mounted && anchor != Rect.Zero,
                        onClick = { sequence++ }) { Text("Interrupt opening") }
                    OutlinedButton(enabled = !mounted, onClick = onExit) { Text("Back to catalog") }
                    Text("Open the menu, dismiss it with Back, select a row, or interrupt the opening.",
                        color = clear.inkSoft, style = ClearType.Body)
                    if (mounted) {
                        ProvideNousMorphMotion(if (reduced) NousMorphMotion.Reduced else NousMorphMotion.FollowSystem) {
                            ProvideNousMorphCharacter(character) {
                                MorphButtonSurface(
                                    anchor = anchor, open = open,
                                    onDismiss = { open = false },
                                    onGone = { goneCalls++; mounted = false },
                                    items = listOf(
                                        GlassMenuItem("Apply action") { actions++ },
                                        GlassMenuItem("Second action") { actions++ },
                                        GlassMenuItem("Switch action", trail = MenuTrail.Switch(switches % 2 == 1)) { switches++ },
                                    ),
                                )
                            }
                        }
                    }
                }
            },
            chrome = {},
        )
    }
}
