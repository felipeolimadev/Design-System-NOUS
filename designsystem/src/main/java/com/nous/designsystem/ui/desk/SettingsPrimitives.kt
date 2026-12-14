// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted public reusable primitives. See NOTICE.
package com.nous.designsystem.ui.desk

import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nous.designsystem.R
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.screenColumn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import com.nous.designsystem.ui.ThemeChoice
import com.nous.designsystem.ui.glass.GlassCard
import com.nous.designsystem.ui.glass.GlassCircle
import com.nous.designsystem.ui.glass.GlassDialog
import com.nous.designsystem.ui.glass.GlassIcon
import com.nous.designsystem.ui.glass.GlassRow
import com.nous.designsystem.ui.glass.GlassSettings
import com.nous.designsystem.ui.glass.GlassStyle
import com.nous.designsystem.ui.glass.GlassTab
import com.nous.designsystem.ui.glass.GlassTabs
import com.nous.designsystem.ui.glass.GlassTextField
import com.nous.designsystem.ui.glass.GlassToggle
import com.nous.designsystem.ui.glass.MotionSettings
import com.nous.designsystem.ui.glass.MotionStyle
import com.nous.designsystem.ui.glass.WashPanel
import com.nous.designsystem.ui.glass.pressable
import com.nous.designsystem.ui.theme.Candy
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.theme.clear
import com.nous.designsystem.ui.glass.RoundedRectangle
import java.util.Locale

@Composable
fun SettingsSection(title: String, custom: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(start = 34.dp, end = 34.dp, top = 24.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title.uppercase(), style = ClearType.Eyebrow, color = clear.inkSoft, modifier = Modifier.weight(1f))
        if (custom) Text(stringResource(R.string.settings_custom), style = ClearType.Label, color = clear.inkSoft)
    }
}

/** A setting chosen by a segmented capsule: its name above, the glass capsule below. */
@Composable
fun SettingsChoice(label: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(label.uppercase(), style = ClearType.Eyebrow, color = clear.inkSoft, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
        content()
    }
}

@Composable
fun SettingsPanel(content: @Composable ColumnScope.() -> Unit) {
    WashPanel(Modifier.padding(horizontal = 16.dp, vertical = 2.dp).fillMaxWidth(), shape = RoundedRectangle(22.dp)) {
        Spacer(Modifier.height(4.dp))
        content()
        Spacer(Modifier.height(4.dp))
    }
}

/** The app surface choice is independent of the app's light or dark theme. */
@Composable
fun AppearancePicker(cleanAppearance: Boolean, onPick: (Boolean) -> Unit) {
    SettingsChoice(stringResource(R.string.settings_app_appearance)) {
        Column(Modifier.selectableGroup()) {
            for (clean in listOf(false, true)) {
                val active = clean == cleanAppearance
                Row(
                    Modifier.fillMaxWidth().pressable({ onPick(clean) }, role = Role.RadioButton)
                        .semantics { selected = active }.heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RadioButton(selected = active, onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = Candy.Sky, unselectedColor = clear.inkSoft))
                    Column {
                        Text(stringResource(if (clean) R.string.app_style_clean else R.string.app_style_glass), style = ClearType.BodyStrong, color = clear.ink)
                        Text(stringResource(if (clean) R.string.app_style_clean_detail else R.string.app_style_glass_detail), style = ClearType.Caption, color = clear.inkSoft)
                    }
                }
            }
        }
    }
}

/**
 * The theme as three little desks to pick from: the light one, the dark one, and System split
 * corner to corner between them. The chosen one is ringed and ticked, and lifts a touch.
 */
@Composable
fun ThemePicker(current: ThemeChoice, onPick: (ThemeChoice) -> Unit) {
    val c = clear
    val choices = listOf(
        ThemeChoice.System to stringResource(R.string.settings_theme_system),
        ThemeChoice.Light to stringResource(R.string.settings_theme_light),
        ThemeChoice.Dark to stringResource(R.string.settings_theme_dark),
    )
    if (c.clean) {
        SettingsChoice(stringResource(R.string.settings_theme)) {
            GlassTabs(
                choices.map { GlassTab(it.second, accent = Candy.Sky) },
                choices.indexOfFirst { it.first == current }, { onPick(choices[it].first) },
                Modifier.fillMaxWidth(), height = 48.dp,
            )
        }
        return
    }
    Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        choices.forEach { (choice, label) ->
            val on = choice == current
            val lift by androidx.compose.animation.core.animateFloatAsState(if (on) 1f else 0f, com.nous.designsystem.ui.glass.GlassMotion.pop(), label = "theme")
            Column(
                Modifier.weight(1f).pressable({ onPick(choice) }, pressedScale = 0.94f).semantics { contentDescription = label },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(0.78f)
                        .graphicsLayer { val s = 0.96f + 0.04f * lift; scaleX = s; scaleY = s }
                        .border(if (on) 2.5.dp else 1.dp, if (on) Candy.Sky else c.ink.copy(alpha = 0.12f), RoundedRectangle(18.dp))
                        .padding(4.dp)
                        .clip(RoundedRectangle(14.dp))
                        .drawBehind { drawThemeDesk(choice) },
                ) {
                    if (on) Box(
                        Modifier.align(Alignment.BottomEnd).padding(6.dp).size(20.dp).clip(CircleShape).background(Candy.Sky),
                        contentAlignment = Alignment.Center,
                    ) { Icon(LucideIcons.Check, null, tint = Color.White, modifier = Modifier.size(13.dp)) }
                }
                Spacer(Modifier.height(8.dp))
                Text(label, style = if (on) ClearType.BodyStrong else ClearType.Body, color = if (on) c.ink else c.inkSoft, maxLines = 1)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawThemeDesk(choice: ThemeChoice) {
    fun desk(dark: Boolean) {
        val sky = if (dark) listOf(Color(0xFF231A3D), Color(0xFF15122A)) else listOf(Color(0xFFDCD8F6), Color(0xFFC9C4EE))
        drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(sky))
        drawCircle(
            androidx.compose.ui.graphics.Brush.radialGradient(listOf((if (dark) Color(0xFF7B4DDB) else Color(0xFFF2B8E4)).copy(alpha = 0.7f), Color.Transparent), androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.15f), size.width * 0.8f),
            size.width * 0.8f, androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.15f),
        )
        val ink = if (dark) Color.White else Color(0xFF1C1733)
        val w = size.width
        val h = size.height
        drawRoundRect(ink.copy(alpha = 0.85f), androidx.compose.ui.geometry.Offset(w * 0.12f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.5f, h * 0.06f), androidx.compose.ui.geometry.CornerRadius(h * 0.03f))
        val card1 = if (dark) Color(0xFF3B6E5A) else Color(0xFFBFE8D2)
        val card2 = if (dark) Color(0xFF4A3F86) else Color(0xFFFFFFFF)
        drawRoundRect(card1, androidx.compose.ui.geometry.Offset(w * 0.1f, h * 0.27f), androidx.compose.ui.geometry.Size(w * 0.38f, h * 0.4f), androidx.compose.ui.geometry.CornerRadius(w * 0.08f))
        drawRoundRect(card2, androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.27f), androidx.compose.ui.geometry.Size(w * 0.38f, h * 0.3f), androidx.compose.ui.geometry.CornerRadius(w * 0.08f))
        drawRoundRect(ink.copy(alpha = if (dark) 0.22f else 0.12f), androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.8f), androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.1f), androidx.compose.ui.geometry.CornerRadius(h * 0.05f))
        drawCircle(Color.White, h * 0.035f, androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.85f))
    }
    when (choice) {
        ThemeChoice.Light -> desk(false)
        ThemeChoice.Dark -> desk(true)
        else -> {
            desk(false)
            val half = androidx.compose.ui.graphics.Path().apply { moveTo(size.width, 0f); lineTo(size.width, size.height); lineTo(0f, size.height); close() }
            clipPath(half) { desk(true) }
        }
    }
}

/** A setting's icon: a small solid tile with a white glyph, as grouped settings draw them. */
@Composable
private fun SettingIcon(icon: ImageVector, accent: Color) {
    Box(Modifier.size(30.dp).clip(RoundedRectangle(8.dp)).background(accent), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(17.dp))
    }
}

/** A hairline between rows of a panel, starting where the words do. */
private fun Modifier.rowDivider(show: Boolean, color: Color): Modifier = if (!show) this else drawBehind {
    val x = 60.dp.toPx()
    drawRect(color, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Size(size.width - x, 0.6.dp.toPx()))
}

/** A row of a settings panel: icon, name, then a value and a chevron when it opens something. */
@Composable
fun SettingRow(icon: ImageVector, accent: Color, label: String, onClick: () -> Unit, value: String? = null, chevron: Boolean = false, first: Boolean = false) {
    val c = clear
    Row(
        Modifier.fillMaxWidth().rowDivider(!first, c.ink.copy(alpha = 0.08f)).pressable(onClick).heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIcon(icon, accent)
        Spacer(Modifier.width(14.dp))
        // the value under the name, as a subtitle, so neither is ever cut short
        Column(Modifier.weight(1f)) {
            Text(label, style = ClearType.Body, color = c.ink, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if (value != null) Text(value, style = ClearType.Caption, color = c.inkSoft, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        if (chevron) Icon(LucideIcons.ChevronRight, null, tint = c.inkFaint, modifier = Modifier.padding(start = 4.dp).size(16.dp))
    }
}

/** A switch row: icon, the setting's name and (smaller) what it does, and a glass toggle. */
@Composable
fun ToggleRow(icon: ImageVector, accent: Color, label: String, body: String?, checked: Boolean, first: Boolean = false, onChange: (Boolean) -> Unit) {
    val c = clear
    Row(
        Modifier.fillMaxWidth().rowDivider(!first, c.ink.copy(alpha = 0.08f)).pressable({ onChange(!checked) }).heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIcon(icon, accent)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = ClearType.Body, color = c.ink)
            if (body != null) Text(body, style = ClearType.Caption, color = c.inkSoft, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(12.dp))
        GlassToggle(checked, onChange, accent = Candy.Mint)
    }
}

@Composable
fun WallpaperPicker(context: android.content.Context) {
    val c = clear
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val current = GlassSettings.wallpaper
    val custom = GlassSettings.customWallpaper
    val failed = stringResource(R.string.settings_wallpaper_failed)
    val pick = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            if (!GlassSettings.setCustomWallpaper(context, uri)) android.widget.Toast.makeText(context, failed, android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    val choices = listOf(
        com.nous.designsystem.ui.glass.Wallpaper.Aurora to stringResource(R.string.settings_wallpaper_aurora),
        com.nous.designsystem.ui.glass.Wallpaper.Liquid to stringResource(R.string.settings_wallpaper_liquid),
        com.nous.designsystem.ui.glass.Wallpaper.Custom to stringResource(R.string.settings_wallpaper_custom),
    )
    Text(stringResource(R.string.settings_wallpaper), style = ClearType.Label, color = c.inkSoft, modifier = Modifier.padding(start = 18.dp, top = 10.dp))
    Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        choices.forEach { (w, label) ->
            val on = w == current
            val tap = {
                if (w == com.nous.designsystem.ui.glass.Wallpaper.Custom) {
                    pick.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
                } else GlassSettings.updateWallpaper(context, w)
            }
            Column(Modifier.weight(1f).pressable(tap, pressedScale = 0.94f).semantics { contentDescription = label }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(0.62f)
                        .border(if (on) 2.5.dp else 1.dp, if (on) Candy.Sky else c.ink.copy(alpha = 0.12f), RoundedRectangle(18.dp))
                        .padding(4.dp).clip(RoundedRectangle(14.dp)),
                ) {
                    when (w) {
                        com.nous.designsystem.ui.glass.Wallpaper.Liquid ->
                            Image(painterResource(if (c.dark) R.drawable.wallpaper_liquid_dark else R.drawable.wallpaper_liquid_light), null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        com.nous.designsystem.ui.glass.Wallpaper.Custom ->
                            if (custom != null) Image(custom, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                            else Box(Modifier.fillMaxSize().background(c.ink.copy(alpha = 0.06f)), contentAlignment = Alignment.Center) {
                                Icon(LucideIcons.ImagePlus, null, tint = c.inkSoft, modifier = Modifier.size(26.dp))
                            }
                        else -> Box(Modifier.fillMaxSize().drawBehind {
                            drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(if (c.dark) listOf(Color(0xFF231A3D), Color(0xFF15122A)) else listOf(Color(0xFFDCD8F6), Color(0xFFC9C4EE))))
                            drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFFB36BFF).copy(alpha = 0.55f), Color.Transparent), androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.2f), size.width * 0.7f), size.width * 0.7f, androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.2f))
                            drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFF5AA9FF).copy(alpha = 0.45f), Color.Transparent), androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.85f), size.width * 0.7f), size.width * 0.7f, androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.85f))
                        })
                    }
                    if (on) Box(
                        Modifier.align(Alignment.BottomEnd).padding(6.dp).size(20.dp).clip(CircleShape).background(Candy.Sky),
                        contentAlignment = Alignment.Center,
                    ) { Icon(LucideIcons.Check, null, tint = Color.White, modifier = Modifier.size(13.dp)) }
                    else if (w == com.nous.designsystem.ui.glass.Wallpaper.Custom && custom != null) Box(
                        Modifier.align(Alignment.BottomEnd).padding(6.dp).size(22.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center,
                    ) { Icon(LucideIcons.Pencil, null, tint = Color.White, modifier = Modifier.size(13.dp)) }
                }
                Spacer(Modifier.height(8.dp))
                Text(label, style = if (on) ClearType.BodyStrong else ClearType.Body, color = if (on) c.ink else c.inkSoft, maxLines = 1)
            }
        }
    }
}

