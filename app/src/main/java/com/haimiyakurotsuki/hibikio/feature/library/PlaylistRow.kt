package com.haimiyakurotsuki.hibikio.feature.library

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.model.library.LocalPlaylist

@Composable
internal fun PlaylistRow(playlist: LocalPlaylist, open: () -> Unit, actions: LibraryActionsViewModel,
    share: () -> Unit, modifier: Modifier = Modifier) {
    var menu by remember { mutableStateOf(false) }
    var rename by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf(false) }
    if (rename) PlaylistNameDialog("Rename playlist", playlist.name, dismiss = { rename = false }, save = { actions.rename(playlist.id, it) })
    if (delete) ConfirmLibraryChange("Delete playlist?", "Its local versions will also be deleted. Songs in Likes and the playing queue will remain.",
        { delete = false }, { actions.delete(playlist.id) })
    Surface(onClick = open, modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.secondaryContainer) {
                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) { HibikioIcon(HibikioSymbol.QueueMusic) }
            }
            Column(Modifier.weight(1f)) {
                Text(playlist.name, style = MaterialTheme.typography.titleMedium)
                Text("${playlist.songCount} songs${if (playlist.pinned) " • Pinned" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box {
                IconButton({ menu = true }) { HibikioIcon(HibikioSymbol.More, "Options for ${playlist.name}") }
                DropdownMenu(menu, { menu = false }) {
                    DropdownMenuItem(text = { Text("Share") }, onClick = { share(); menu = false })
                    DropdownMenuItem(text = { Text(if (playlist.pinned) "Unpin" else "Pin") }, onClick = { actions.pin(playlist); menu = false })
                    DropdownMenuItem(text = { Text("Rename") }, onClick = { rename = true; menu = false })
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { delete = true; menu = false })
                }
            }
        }
    }
}
