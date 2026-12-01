package com.haimiyakurotsuki.hibikio.feature.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

/**
 * A straight, high-contrast progress rail. The expressive part of the control is the
 * tall handle; the time remaining should stay instantly readable.
 */
@Composable
internal fun PlayerSeekTrack(fraction: () -> Float) {
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.surfaceContainerHighest
    Canvas(Modifier.fillMaxWidth().height(16.dp)) {
        val y = size.height / 2
        val handleClearance = 8.dp.toPx()
        val thumbCenter = size.width * fraction().coerceIn(0f, 1f)
        val playedEnd = (thumbCenter - handleClearance).coerceAtLeast(0f)
        val unplayedStart = (thumbCenter + handleClearance).coerceAtMost(size.width)
        val stroke = 4.dp.toPx()
        if (unplayedStart < size.width) {
            drawRoundRect(inactive, topLeft = Offset(unplayedStart, y - stroke / 2),
                size = Size(size.width - unplayedStart, stroke),
                cornerRadius = CornerRadius(stroke / 2))
        }
        if (playedEnd > 0f) {
            drawRoundRect(active, topLeft = Offset(0f, y - stroke / 2),
                size = Size(playedEnd, stroke), cornerRadius = CornerRadius(stroke / 2))
        }
    }
}
