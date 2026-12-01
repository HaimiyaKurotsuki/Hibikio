package com.haimiyakurotsuki.hibikio.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.R
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*

internal enum class Destination(val label: Int, val icon: HibikioSymbol, val selectedIcon: HibikioSymbol) {
    HOME(R.string.home, HibikioSymbol.HomeOutline, HibikioSymbol.Home),
    SEARCH(R.string.search, HibikioSymbol.Search, HibikioSymbol.Search),
    STATS(R.string.stats, HibikioSymbol.Equalizer, HibikioSymbol.Equalizer),
    STREAK(R.string.streak, HibikioSymbol.Fire, HibikioSymbol.Fire),
    LIBRARY(R.string.library, HibikioSymbol.LibraryOutline, HibikioSymbol.Library),
}

private val primaryDestinations = listOf(Destination.HOME, Destination.SEARCH, Destination.LIBRARY)

/** Shared by top-level destinations: one selection owner and standard Material surface interactions. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HibikioNavigationBar(selected: Destination, select: (Destination) -> Unit) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.fillMaxWidth().selectableGroup().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            primaryDestinations.forEach { destination ->
                val active = destination == selected
                val background by animateColorAsState(
                    if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    MaterialTheme.motionScheme.defaultEffectsSpec(), label = "navigation selection")
                Surface(selected = active, onClick = { select(destination) }, shape = CircleShape, color = background,
                    contentColor = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).testTag("nav_${destination.name.lowercase()}").semantics { role = Role.Tab }) {
                    Column(Modifier.heightIn(min = 56.dp).padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)) {
                        HibikioIcon(if (active) destination.selectedIcon else destination.icon, modifier = Modifier.size(22.dp))
                        Text(stringResource(destination.label), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
