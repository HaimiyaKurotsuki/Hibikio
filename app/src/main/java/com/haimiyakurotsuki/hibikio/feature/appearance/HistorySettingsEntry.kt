package com.haimiyakurotsuki.hibikio.feature.appearance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioSettingsGroup
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*

@Composable
internal fun HistorySettingsEntry(open: () -> Unit) {
    HibikioSettingsGroup("Your data") {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClick = open),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HibikioIcon(HibikioSymbol.Clock, modifier = Modifier.size(24.dp))
            Text("History & privacy", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            HibikioIcon(HibikioSymbol.Chevron)
        }
    }
}
