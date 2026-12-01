package com.haimiyakurotsuki.hibikio.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haimiyakurotsuki.hibikio.R
import androidx.compose.ui.res.stringResource
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioSearchEntry
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*
import com.haimiyakurotsuki.hibikio.core.model.library.StreakProgress

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeHeader(search: () -> Unit, appearance: () -> Unit, statistics: () -> Unit,
    streak: StreakProgress, streakColor: Color, openStreak: () -> Unit) {
    val spaciousText = LocalDensity.current.fontScale > 1.35f
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = spaciousText || maxWidth < 352.dp
            val title: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("DISCOVER", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp)
                    Text(stringResource(R.string.home), maxLines = 1,
                        style = MaterialTheme.typography.displaySmallEmphasized,
                        fontWeight = FontWeight.Bold)
                }
            }
            val actions: @Composable () -> Unit = {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    StreakPill(streak, streakColor, openStreak)
                    IconButton(statistics, Modifier.size(48.dp).testTag("nav_stats")) {
                        HibikioIcon(HibikioSymbol.Equalizer, "Listening statistics", Modifier.size(24.dp))
                    }
                    IconButton(appearance, Modifier.size(48.dp).testTag("appearance")) {
                        HibikioIcon(HibikioSymbol.Tune, "Settings", Modifier.size(24.dp))
                    }
                }
            }
            if (stacked) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                title()
                actions()
            } else Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { title() }
                actions()
            }
        }
        Text("Fresh picks, familiar favorites, and room to explore.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HibikioSearchEntry(stringResource(R.string.home_search_prompt), search,
            Modifier.fillMaxWidth().testTag("home_search"))
    }
}

@Composable
private fun StreakPill(streak: StreakProgress, streakColor: Color, openStreak: () -> Unit) {
    val ember = if (streakColor == Color.Unspecified) MaterialTheme.colorScheme.tertiary else streakColor
    val active = streak.currentDays > 0
    Surface(onClick = openStreak, shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.tertiaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (active) MaterialTheme.colorScheme.onTertiaryContainer
        else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.heightIn(min = 48.dp).testTag("home_streak")
            .semantics(mergeDescendants = true) {
                contentDescription = "${streak.currentDays}-day listening streak"
            }) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CompositionLocalProvider(LocalContentColor provides ember) {
                HibikioIcon(HibikioSymbol.Fire, null, Modifier.size(20.dp))
            }
            Text(streak.currentDays.toString(), style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold)
        }
    }
}
