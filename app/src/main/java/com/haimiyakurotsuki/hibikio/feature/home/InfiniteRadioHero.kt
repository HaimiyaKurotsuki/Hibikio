package com.haimiyakurotsuki.hibikio.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioIcon
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioSymbol

/**
 * Home's discovery anchor. It reads as a station rather than a promotion: a tonal
 * card, a static wave mark, one clear start action, and a short explanation of
 * where the music comes from.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun InfiniteRadioHero(
    badge: String,
    description: String,
    enabled: Boolean,
    onPlay: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("infinite_radio_hero"),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val expanded = maxWidth >= 560.dp
            HeroRings(colors.onPrimaryContainer, Modifier.matchParentSize())
            if (expanded) {
                Row(Modifier.padding(28.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    HeroCopy(badge, description, enabled, onPlay, Modifier.weight(1f))
                    RadioDial(Modifier.size(164.dp), colors.primary, colors.onPrimary)
                }
            } else {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StationMark(46.dp, colors.primary, colors.onPrimary)
                        Text(badge.uppercase(), style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    HeroTitleAndBody(description)
                    HeroAction(enabled, onPlay, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun HeroCopy(badge: String, description: String, enabled: Boolean, onPlay: () -> Unit,
    modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StationMark(40.dp, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
            Text(badge.uppercase(), style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        HeroTitleAndBody(description)
        HeroAction(enabled, onPlay)
    }
}

@Composable
private fun HeroTitleAndBody(description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Infinite Radio", style = MaterialTheme.typography.headlineMediumEmphasized,
            fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(description, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .82f),
            maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroAction(enabled: Boolean, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onPlay, enabled = enabled, shapes = ButtonDefaults.shapes(),
        modifier = modifier.heightIn(min = 52.dp).testTag("play_infinite_radio")) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HibikioIcon(HibikioSymbol.Play, null, Modifier.size(18.dp))
            Text("Start listening", style = MaterialTheme.typography.labelLargeEmphasized,
                fontWeight = FontWeight.Bold)
        }
    }
}

/** Concentric station rings echo the artwork accents without competing with the copy. */
@Composable
private fun HeroRings(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width * 0.94f, size.height * 0.06f)
        val step = size.minDimension * 0.14f
        val stroke = 1.5.dp.toPx()
        for (index in 1..6) {
            drawCircle(color.copy(alpha = 0.055f), radius = step * index, center = center,
                style = Stroke(width = stroke))
        }
        drawCircle(color.copy(alpha = 0.05f), radius = size.minDimension * 0.62f,
            center = Offset(size.width * 0.02f, size.height * 1.1f))
    }
}

@Composable
private fun StationMark(size: Dp, container: Color, content: Color) {
    Surface(shape = CircleShape, color = container, contentColor = content, modifier = Modifier.size(size)) {
        Box(Modifier.fillMaxSize().padding(size * 0.28f), contentAlignment = Alignment.Center) {
            RadioBars(Modifier.fillMaxSize(), content)
        }
    }
}

@Composable
private fun RadioDial(modifier: Modifier, container: Color, content: Color) {
    Surface(modifier, shape = CircleShape, color = container.copy(alpha = .55f), contentColor = content) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                val stroke = 1.dp.toPx()
                drawCircle(content.copy(alpha = .28f), radius = size.minDimension / 2, style = Stroke(stroke))
                drawCircle(content.copy(alpha = .18f), radius = size.minDimension / 2 - 16.dp.toPx(),
                    style = Stroke(stroke))
            }
            RadioBars(Modifier.fillMaxSize(.44f), content)
        }
    }
}

/** A fixed waveform mark; intentionally static so it never prevents reduced-motion use. */
@Composable
private fun RadioBars(modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val weights = floatArrayOf(.44f, .78f, .56f, 1f, .7f, .4f)
        val gap = size.width * .1f
        val barWidth = (size.width - gap * (weights.size - 1)) / weights.size
        weights.forEachIndexed { index, weight ->
            val height = size.height * weight
            drawRoundRect(
                color = color,
                topLeft = Offset(index * (barWidth + gap), (size.height - height) / 2f),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}
