package com.haimiyakurotsuki.hibikio.feature.library.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioFilterField
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioIcon
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioSymbol
import com.haimiyakurotsuki.hibikio.core.model.library.LibrarySort

@Composable
internal fun LibraryPlaylistControls(filter: String, onFilter: (String) -> Unit,
    sort: LibrarySort, onSort: (LibrarySort) -> Unit,
    filtersExpanded: Boolean, onToggleFilters: () -> Unit, onNewPlaylist: () -> Unit,
    onScanPlaylist: () -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth()) {
            FilledTonalButton(onNewPlaylist, Modifier.heightIn(min = 48.dp)) { Text("New playlist") }
            Spacer(Modifier.weight(1f))
            TextButton(onScanPlaylist, Modifier.heightIn(min = 48.dp)) {
                HibikioIcon(HibikioSymbol.QrCodeScanner, null)
                Spacer(Modifier.width(4.dp))
                Text("Scan")
            }
            LibraryFilterToggle(filtersExpanded, filter.isNotBlank() || sort != LibrarySort.DEFAULT, onToggleFilters)
        }
        AnimatedVisibility(filtersExpanded, enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HibikioFilterField(filter, onFilter, "Filter playlists")
                LibrarySortChoices(sort, onSort, false)
            }
        }
    }
}
