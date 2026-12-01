package com.haimiyakurotsuki.hibikio.feature.library.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioPageHeader
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*

internal enum class LibraryDestination(val label: String) {
    LIKED("Liked"), PLAYLISTS("Playlists"), LOCAL("Local songs"), MIXES("Mixes"),
    RECENTS("Recents"), SESSIONS("Sessions")
}

/** Library tabs change the visible collection; Settings and Search stay in the agreed top actions. */
@Composable
internal fun LibraryHeader(selected: LibraryDestination, open: (LibraryDestination) -> Unit,
    settings: () -> Unit, search: () -> Unit) {
    LibraryTitle(settings, search)
    LibraryTabs(selected, open)
}

@Composable
internal fun LibraryTitle(settings: () -> Unit, search: () -> Unit) {
    HibikioPageHeader("Library") {
        IconButton(settings, Modifier.size(48.dp)) { HibikioIcon(HibikioSymbol.Settings, "Settings") }
        IconButton(search, Modifier.size(48.dp)) { HibikioIcon(HibikioSymbol.Search, "Search") }
    }
}

/** Scrollable tabs keep every collection reachable; the line indicator stays quiet under content. */
@Composable
internal fun LibraryTabs(selected: LibraryDestination, open: (LibraryDestination) -> Unit,
    modifier: Modifier = Modifier) {
    SecondaryScrollableTabRow(selectedTabIndex = selected.ordinal, edgePadding = 0.dp,
        containerColor = Color.Transparent, divider = {}, modifier = modifier) {
        LibraryDestination.entries.forEach { destination ->
            Tab(selected == destination, { open(destination) }, text = { Text(destination.label) },
                modifier = Modifier.heightIn(min = 48.dp))
        }
    }
}
