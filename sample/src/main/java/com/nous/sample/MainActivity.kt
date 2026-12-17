package com.nous.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.ThemeChoice
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.foundation.NousProductId
import com.nous.designsystem.ui.foundation.NousProductProfile
import com.nous.designsystem.ui.foundation.NousProductProfiles
import com.nous.designsystem.ui.foundation.LocalNousResolvedTokens
import com.nous.designsystem.ui.glass.GlassCard
import com.nous.designsystem.ui.glass.GlassChip
import com.nous.designsystem.ui.glass.GlassPill
import com.nous.designsystem.ui.glass.GlassRow
import com.nous.designsystem.ui.glass.GlassStage
import com.nous.designsystem.ui.glass.GlassTextAction
import com.nous.designsystem.ui.glass.GlassTextField
import com.nous.designsystem.ui.glass.GlassToggle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NousSampleApp() }
    }
}

private enum class SampleDestination(val label: String, val icon: ImageVector) {
    Experiences("Experiências", LucideIcons.BookOpenText),
    Components("Componentes", LucideIcons.Layers),
    Tokens("Fundação", LucideIcons.SlidersHorizontal),
}

@Composable
private fun NousSampleApp() {
    var profileId by remember { mutableStateOf(NousProductId.Hub) }
    val profile = remember(profileId) { NousProductProfiles.get(profileId) }
    var choice by remember(profileId) { mutableStateOf(profile.appearance.defaultChoice) }
    var destination by remember { mutableStateOf(SampleDestination.Experiences) }

    NousTheme(profile = profile, choice = choice, cleanAppearance = false) {
        SampleStage(
            profile = profile,
            choice = choice,
            destination = destination,
            onProfile = { profileId = it },
            onChoice = { choice = it },
            onDestination = { destination = it },
        )
    }
}

@Composable
private fun SampleStage(
    profile: NousProductProfile,
    choice: ThemeChoice,
    destination: SampleDestination,
    onProfile: (NousProductId) -> Unit,
    onChoice: (ThemeChoice) -> Unit,
    onDestination: (SampleDestination) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary
    CompositionLocalProvider(LocalContentColor provides colors.onBackground) {
        GlassStage(
            wallpaper = {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(colors.background, colors.surface, colors.background),
                        ),
                    ),
                )
            },
            screens = {
                Column(
                    Modifier.fillMaxSize()
                        .statusBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 18.dp, bottom = 132.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    SampleMasthead()
                    ProfilePicker(profile, onProfile)
                    AppearancePicker(profile, choice, onChoice)
                    when (destination) {
                        SampleDestination.Experiences -> ProductExperience(profile)
                        SampleDestination.Components -> ComponentGallery(accent)
                        SampleDestination.Tokens -> TokenInspector(profile)
                    }
                    Text(
                        "NOUS DESIGN SYSTEM  ·  SAMPLE BUILD",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            },
            chrome = {
                FloatingNavigationDock(destination, onDestination)
            },
        )
    }
}

@Composable
private fun SampleMasthead() {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("NOUS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("EXTENSIONS OF THE MIND", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, letterSpacing = 1.4.sp)
        }
        Surface(color = colors.surfaceContainerHigh, shape = CircleShape) {
            Text("FOUNDATION  ·  02", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelSmall, color = colors.onSurface)
        }
    }
}

@Composable
private fun ProfilePicker(profile: NousProductProfile, onProfile: (NousProductId) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Eyebrow("IDENTIDADES / 05")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NousProductProfiles.all.forEach { option ->
                GlassTextAction(
                    label = option.name,
                    onClick = { onProfile(option.id) },
                    primary = option.id == profile.id,
                    accent = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun AppearancePicker(profile: NousProductProfile, choice: ThemeChoice, onChoice: (ThemeChoice) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Eyebrow("APARÊNCIA")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextAction("Claro", { onChoice(ThemeChoice.Light) }, enabled = profile.appearance.supportsLight, primary = choice == ThemeChoice.Light, accent = MaterialTheme.colorScheme.primary)
            GlassTextAction("Escuro", { onChoice(ThemeChoice.Dark) }, enabled = profile.appearance.supportsDark, primary = choice == ThemeChoice.Dark, accent = MaterialTheme.colorScheme.primary)
            GlassTextAction("Sistema", { onChoice(ThemeChoice.System) }, enabled = profile.appearance.supportsLight && profile.appearance.supportsDark, primary = choice == ThemeChoice.System, accent = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ProductExperience(profile: NousProductProfile) {
    when (profile.id) {
        NousProductId.Hub -> HubExperience()
        NousProductId.Orbit -> OrbitExperience()
        NousProductId.Lens -> LensExperience()
        NousProductId.Folio -> FolioExperience()
        NousProductId.Updates -> UpdatesExperience()
    }
}

@Composable
private fun HubExperience() {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Eyebrow("HUB  /  EDITORIAL FUNCIONAL")
        Text("A place for\nwhat matters.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Medium, lineHeight = 42.sp)
        Text("Seu espaço de trabalho, organizado ao redor das ideias que merecem continuar.", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Eyebrow("CONTINUE DE ONDE PAROU")
                Text("The Shape of Thought", style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Serif)
                Text("Uma coleção de notas, leituras e conexões em construção.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("LEITURA  ·  08 MIN", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    GlassTextAction("Retomar", {}, primary = true, accent = colors.primary)
                }
            }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 6.dp)) {
                Eyebrow("HOJE")
                GlassRow("Capturar uma ideia", {}, icon = LucideIcons.FilePlus, value = "⌘ N")
                GlassRow("Revisar destaques", {}, icon = LucideIcons.Highlights, value = "12")
                GlassRow("Organizar coleção", {}, icon = LucideIcons.FolderOpen, value = "03")
            }
        }
    }
}

@Composable
private fun OrbitExperience() {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Eyebrow("ORBIT  /  SPATIAL CONTEXTUAL")
        Text("Keep the\nthread alive.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Medium, lineHeight = 42.sp)
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(LucideIcons.Globe, null, tint = colors.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("SESSION 04  /  RESEARCH", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
                Surface(color = colors.surfaceContainerHigh, shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(LucideIcons.Lock, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("fieldnotes.design / archive", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Text("A quieter way to browse", style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Serif)
                Text("Contextual surfaces keep the page in focus while tools remain close at hand.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip({}, label = "Reader") { Text("Reader", style = MaterialTheme.typography.labelMedium) }
                    GlassChip({}, label = "Save page") { Text("Save page", style = MaterialTheme.typography.labelMedium) }
                }
            }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Eyebrow("ABAS MINIMIZADAS")
                GlassRow("Designing for attention", {}, icon = LucideIcons.FileText, value = "2")
                GlassRow("Material research", {}, icon = LucideIcons.BookOpenText, value = "5")
            }
        }
    }
}

@Composable
private fun LensExperience() {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Eyebrow("LENS  /  TÁTIL INSTRUMENTAL")
        Text("See with\nintention.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Medium, lineHeight = 42.sp)
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Eyebrow("CAMERA LAB")
                    Text("RAW  ·  4:3", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
                Box(
                    Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(22.dp))
                        .background(colors.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(116.dp).border(1.dp, colors.primary.copy(alpha = .8f), CircleShape), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(8.dp).background(colors.primary, CircleShape))
                    }
                    Text("FOCUS  ·  1.0×", Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    LensSetting("ISO", "100")
                    LensSetting("SHUTTER", "1/125")
                    LensSetting("EV", "+0.0")
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(color = colors.primary, shape = CircleShape, modifier = Modifier.size(64.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(LucideIcons.Camera, null, tint = colors.onPrimary, modifier = Modifier.size(26.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LensSetting(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FolioExperience() {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Eyebrow("FOLIO  /  EDITORIAL IMERSIVO")
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("FIELD NOTES     Nº 014", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, letterSpacing = 1.2.sp)
                Text("The quiet architecture of attention", style = MaterialTheme.typography.displaySmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Normal, lineHeight = 42.sp))
                Text("BY THE EDITORIAL DESK  ·  6 MIN READ", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outlineVariant))
                Text("We build places for thought the same way we build rooms: by deciding what deserves space, what should remain close, and what can quietly disappear.", style = MaterialTheme.typography.bodyLarge, lineHeight = 28.sp)
                Text("A good reading space does not compete with the page. It gives the page room to become itself.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, fontFamily = FontFamily.Serif)
                GlassTextAction("Save this passage", {}, primary = true, accent = colors.primary)
            }
        }
    }
}

@Composable
private fun UpdatesExperience() {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Eyebrow("UPDATES  /  UTILITÁRIO E PRECISO")
        Text("Everything\nin its place.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Medium, lineHeight = 42.sp)
        Text("Versões instaladas e publicadas em uma visão direta.", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 8.dp)) {
                VersionRow("Hub", "1.8.2", "1.8.2", "Atualizado")
                VersionRow("Orbit", "0.9.4", "0.9.5", "Disponível")
                VersionRow("Lens", "1.2.0", "1.2.0", "Atualizado")
                VersionRow("Folio", "2.1.1", "2.1.3", "Disponível")
                VersionRow("Updates", "1.0.0", "1.0.0", "Atualizado")
            }
        }
        Text("ÚLTIMA VERIFICAÇÃO  ·  AGORA", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun VersionRow(name: String, installed: String, latest: String, status: String) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text("Instalado $installed  ·  Atual $latest", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        Surface(color = if (status == "Disponível") colors.primaryContainer else colors.surfaceContainerHigh, shape = CircleShape) {
            Text(status, Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = if (status == "Disponível") colors.onPrimaryContainer else colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun ComponentGallery(accent: Color) {
    val colors = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Eyebrow("COMPONENTES / MESMA ANATOMIA")
        Text("A shared language.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Medium)
        Text("Os mesmos componentes atravessam os cinco perfis. Aqui você pode experimentar seus estados.", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Eyebrow("AÇÕES")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTextAction("Ação principal", {}, primary = true, accent = accent)
                    GlassTextAction("Secundária", {})
                }
                Eyebrow("CAMPO DE TEXTO")
                GlassTextField(query, { query = it }, "Buscar na biblioteca", modifier = Modifier.fillMaxWidth())
                Eyebrow("SELEÇÃO")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip({ selected = !selected }, fill = { if (selected) accent.copy(alpha = .20f) else Color.Transparent }, label = "Filtro") {
                        Text(if (selected) "Selecionado" else "Filtro", style = MaterialTheme.typography.labelMedium)
                    }
                    GlassChip({}, label = "Sugestão") { Text("Sugestão", style = MaterialTheme.typography.labelMedium) }
                }
                Eyebrow("CONTROLE")
                GlassRow("Sugestões contextuais", { checked = !checked }, icon = LucideIcons.Sparkles, trailing = { GlassToggle(checked, { checked = it }) })
            }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Eyebrow("SUPERFÍCIES")
                Surface(color = colors.surfaceContainerLow, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Superfície elevada", style = MaterialTheme.typography.titleMedium)
                        Text("Cards, grupos e ações contextuais compartilham a mesma gramática de raios e espaçamentos.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun TokenInspector(profile: NousProductProfile) {
    val resolved = LocalNousResolvedTokens.current
    val colors = resolved?.semantic?.colors ?: profile.tokensFor(profile.appearance.defaultChoice == ThemeChoice.Dark).colors
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Eyebrow("FOUNDATION / SEMANTIC TOKENS")
        Text("Designed to adapt.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Medium)
        Text("${profile.name} · ${profile.direction}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Eyebrow("COLOR ROLES")
                TokenSwatch("Canvas", colors.canvas)
                TokenSwatch("Surface", colors.colorScheme.surface)
                TokenSwatch("Primary", colors.colorScheme.primary)
                TokenSwatch("Selection", colors.selectionContainer)
                TokenSwatch("Focus", colors.focusRing)
                TokenSwatch("Text", colors.colorScheme.onSurface)
            }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Eyebrow("MATERIAL GRAMMAR")
                listOf("Paper", "Mineral", "Glass", "Clay", "Spatial").forEachIndexed { index, name ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(listOf(colors.canvas, colors.surfaceRaised, colors.glassWash, colors.colorScheme.secondaryContainer, colors.navigationSurface)[index]))
                        Text(name, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun TokenSwatch(label: String, color: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(color).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(String.format(Locale.ROOT, "#%06X", color.toArgb() and 0x00FFFFFF), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FloatingNavigationDock(destination: SampleDestination, onDestination: (SampleDestination) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Surface(
            modifier = Modifier.fillMaxWidth(.92f).padding(bottom = 12.dp).navigationBarsPadding(),
            shape = RoundedCornerShape(28.dp),
            color = colors.surface.copy(alpha = .94f),
            contentColor = colors.onSurface,
            tonalElevation = 4.dp,
            shadowElevation = 14.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant.copy(alpha = .55f)),
        ) {
            Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SampleDestination.entries.forEach { item ->
                    val selected = item == destination
                    GlassPill(
                        onClick = { onDestination(item) },
                        modifier = Modifier.weight(if (selected) 2f else 1f),
                        tint = if (selected) colors.primaryContainer else Color.Unspecified,
                        height = 48.dp,
                        horizontalPadding = 8.dp,
                        label = item.label,
                        shape = RoundedCornerShape(22.dp),
                    ) {
                        Icon(item.icon, null, tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        if (selected) {
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Eyebrow(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold)
}
