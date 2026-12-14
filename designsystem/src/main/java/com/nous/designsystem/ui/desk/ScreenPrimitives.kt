// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted public reusable primitives. See NOTICE.
package com.nous.designsystem.ui.desk

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nous.designsystem.R
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.glass.GlassCircle
import com.nous.designsystem.ui.glass.GlassDialog
import com.nous.designsystem.ui.glass.GlassIcon
import com.nous.designsystem.ui.glass.GlassPill
import com.nous.designsystem.ui.glass.GlassRow
import com.nous.designsystem.ui.glass.GlassSheet
import com.nous.designsystem.ui.glass.GlassTextField
import com.nous.designsystem.ui.glass.pressable
import com.nous.designsystem.ui.theme.Candy
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.theme.clear
import com.nous.designsystem.ui.theme.glowing
import com.nous.designsystem.ui.glass.RoundedRectangle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

val DockClearance = 40.dp

/**
 * The big title a pushed screen opens with: a round glass Back above it (when [onBack]), a small
 * caps [eyebrow], the [title] large and white on the sky, and [trailing] controls.
 */
@Composable
fun ScreenHeader(eyebrow: String?, title: String, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null, titleStyle: TextStyle = ClearType.Display, onWallpaper: Boolean = true, trailing: @Composable () -> Unit = {}) {
    val c = clear
    Column(modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp)) {
        if (onBack != null) {
            Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                com.nous.designsystem.ui.glass.GlassBackButton(onBack)
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { trailing() }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 6.dp), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                if (eyebrow != null) {
                    Text(eyebrow.uppercase(), style = ClearType.Eyebrow, color = if (onWallpaper) c.hero.copy(alpha = 0.85f) else c.ink)
                    Spacer(Modifier.height(6.dp))
                }
                Text(title, style = if (onWallpaper) titleStyle.copy(color = c.hero).glowing(c) else titleStyle.copy(color = c.ink))
            }
            if (onBack == null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { trailing() }
        }
    }
}
@Composable
fun EmptyHero(title: String, body: String, action: String? = null, accent: Color = Candy.Tomato, onAction: (() -> Unit)? = null) {
    val c = clear
    Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(150.dp, 120.dp), contentAlignment = Alignment.Center) {
            Paper(Modifier.offset(x = (-30).dp, y = 6.dp).rotate(-14f), Candy.Sky)
            Paper(Modifier.offset(x = 30.dp, y = 4.dp).rotate(12f), Candy.Lemon)
            Paper(Modifier.rotate(-2f), accent)
        }
        Spacer(Modifier.height(18.dp))
        Text(title, style = ClearType.Headline, color = c.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, style = ClearType.Body, color = c.inkSoft, textAlign = TextAlign.Center)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            GlassPill(onClick = onAction, tint = accent) { Text(action, style = ClearType.BodyStrong, color = Color.White) }
        }
    }
}

@Composable
private fun Paper(modifier: Modifier, accent: Color) {
    Box(
        modifier.size(64.dp, 84.dp).clip(RoundedRectangle(10.dp))
            .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF4F0EA))))
            .border(1.dp, Color(0xFF17141F).copy(alpha = 0.08f), RoundedRectangle(10.dp))
            .padding(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.fillMaxWidth(0.7f).height(6.dp).clip(CircleShape).background(accent))
            repeat(3) { Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Color(0xFF17141F).copy(alpha = 0.10f))) }
        }
    }
}
