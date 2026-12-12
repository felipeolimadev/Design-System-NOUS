package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.NousColors

/** Decorative separator. Logical start/end insets follow LayoutDirection.
 * No action, focus, announcement, elevation, or motion is added. */
@Composable
fun NousDivider(modifier: Modifier = Modifier, startInset: Dp = 0.dp, endInset: Dp = 0.dp) {
    require(startInset.value.isFinite() && endInset.value.isFinite() &&
        startInset >= 0.dp && endInset >= 0.dp)
    Box(modifier.fillMaxWidth().padding(start = startInset, end = endInset)
        .height(1.dp).background(NousColors.Border))
}

/** Explicitly bounded length, including inside a vertically unbounded list. */
@Composable
fun NousVerticalDivider(length: Dp, modifier: Modifier = Modifier,
    topInset: Dp = 0.dp, bottomInset: Dp = 0.dp) {
    require(length.value.isFinite() && topInset.value.isFinite() && bottomInset.value.isFinite() &&
        length > 0.dp && topInset >= 0.dp && bottomInset >= 0.dp && topInset + bottomInset < length)
    Box(modifier.height(length).padding(top = topInset, bottom = bottomInset)
        .width(1.dp).background(NousColors.Border))
}
