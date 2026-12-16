// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Shared layout only. Surface, message style, action and lifetime are caller-owned. */
@Composable
internal fun GlassToastContent(
    modifier: Modifier,
    hasAction: Boolean,
    message: @Composable (Modifier) -> Unit,
    action: @Composable () -> Unit,
) {
    Row(
        modifier.padding(start = 20.dp, end = if (hasAction) 6.dp else 20.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        message(Modifier.weight(1f, fill = false).padding(vertical = 8.dp))
        if (hasAction) {
            Spacer(Modifier.width(10.dp))
            action()
        }
    }
}
