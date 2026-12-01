package com.haimiyakurotsuki.hibikio.feature.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.R
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*

private val startingPoints = listOf("Lo-fi beats", "Focus", "90s hits", "K-pop")

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchEmptyState(onSuggestion: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 48.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.secondaryContainer) {
            HibikioIcon(HibikioSymbol.Search, modifier = Modifier.padding(28.dp).size(56.dp))
        }
        Text(stringResource(R.string.start_title), style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center)
        Text(stringResource(R.string.start_description), Modifier.widthIn(max = 340.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text("Try one of these", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            startingPoints.forEach { term ->
                AssistChip(onClick = { onSuggestion(term) }, label = { Text(term) },
                    shape = CircleShape, modifier = Modifier.heightIn(min = 40.dp))
            }
        }
    }
}
