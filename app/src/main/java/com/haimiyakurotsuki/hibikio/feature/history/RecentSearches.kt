package com.haimiyakurotsuki.hibikio.feature.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.model.library.SearchRecord
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*

@Composable
fun RecentSearches(searches: List<SearchRecord>, open: (SearchRecord) -> Unit, remove: (String) -> Unit) {
    if (searches.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Recent searches", style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
        searches.forEach { record ->
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    HibikioIcon(HibikioSymbol.Clock, null, Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton({ open(record) }, Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(record.query, Modifier.fillMaxWidth(), maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyLarge)
                            Text("${record.kind.name.lowercase().replaceFirstChar(Char::uppercase)} search",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton({ remove(record.id) }) {
                        HibikioIcon(HibikioSymbol.Close, "Remove ${record.query} from recent searches",
                            Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
