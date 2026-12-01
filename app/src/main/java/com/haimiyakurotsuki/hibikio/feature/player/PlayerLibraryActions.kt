package com.haimiyakurotsuki.hibikio.feature.player

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.R
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*
import com.haimiyakurotsuki.hibikio.core.model.CatalogItem
import com.haimiyakurotsuki.hibikio.core.model.library.libraryKeyOrNull
import com.haimiyakurotsuki.hibikio.feature.library.*

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlayerLibraryActions(track: CatalogItem) {
    if (track.libraryKeyOrNull() == null) return
    val library = LocalLibraryUi.current
    val liked = track.libraryKeyOrNull() in library.liked
    var menu by remember(track.id) { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        IconToggleButton(liked, { library.toggle(track) }, shapes = IconButtonDefaults.toggleableShapes(),
            modifier = Modifier.size(48.dp)) {
            HibikioIcon(if (liked) HibikioSymbol.HeartFilled else HibikioSymbol.Heart,
                stringResource(if (liked) R.string.unlike_song else R.string.like_song, track.title),
                tint = if (liked) MaterialTheme.colorScheme.primary else null)
        }
        Box {
            FilledTonalIconButton({ menu = true }, shapes = IconButtonDefaults.shapes(), modifier = Modifier.size(48.dp)) {
                HibikioIcon(HibikioSymbol.Plus, stringResource(R.string.song_actions, track.title))
            }
            DropdownMenu(menu, { menu = false }) { LibraryMenuItems(track) { menu = false } }
        }
    }
}
