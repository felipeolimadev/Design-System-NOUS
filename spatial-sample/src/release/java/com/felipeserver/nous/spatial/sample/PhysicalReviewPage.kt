package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable

internal const val PhysicalReviewAvailable = false

@Composable
internal fun ColumnScope.PhysicalReviewPage(onSettings: () -> Unit) {
    // Experimental review is available only in the signed debug Sample.
}
