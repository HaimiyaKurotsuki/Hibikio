package com.haimiyakurotsuki.hibikio.feature.lyrics

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.data.settings.LyricsSettings
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioConfirmDialog
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioSettingsGroup
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioSettingsToggle

@Composable
fun LyricsSettingsSection(value: LyricsSettings, onChange: (LyricsSettings) -> Unit,
    cacheBytes: Long, onClearCache: () -> Unit) {
    var confirmClear by remember { mutableStateOf(false) }
    HibikioSettingsGroup("Lyrics") {
            HibikioSettingsToggle("Find lyrics online", value.lrclibEnabled,
                { onChange(value.copy(lrclibEnabled = it)) },
                "Checks BetterLyrics and LRCLIB using the song title and artist")
            HorizontalDivider()
            HibikioSettingsToggle("Save lyrics offline", value.cacheEnabled,
                { onChange(value.copy(cacheEnabled = it)) },
                "Turning off clears saved lyrics")
            HorizontalDivider()
            Text("Text size · ${value.textSizeSp} sp", style = MaterialTheme.typography.titleSmall)
            Slider(value.textSizeSp.toFloat(), { onChange(value.copy(textSizeSp = it.toInt())) },
                valueRange = 18f..34f, steps = 15)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Cache · ${cacheBytes / 1024} KiB", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton({ confirmClear = true }) { Text("Clear cache") }
            }
    }
    if (confirmClear) HibikioConfirmDialog("Clear lyrics cache?",
        "This removes cached lyric text. Likes, playlists, queue and saved timing offsets remain.", "Clear",
        { onClearCache(); confirmClear = false }, { confirmClear = false })
}
