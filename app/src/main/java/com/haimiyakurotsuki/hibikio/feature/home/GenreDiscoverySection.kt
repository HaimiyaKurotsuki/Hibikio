package com.haimiyakurotsuki.hibikio.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.designsystem.component.SectionHeading

private val discoveryGenres = listOf(
    "Pop", "Hip-hop", "Rock", "R&B", "Electronic", "Indie", "Jazz", "Classical",
    "Metal", "Country", "K-pop", "Lo-fi",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GenreDiscoverySection(onGenreSelected: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeading("Explore by genre")
        Text("Find music across styles and scenes.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            discoveryGenres.forEach { genre ->
                AssistChip(
                    onClick = { onGenreSelected(genre) },
                    label = { Text(genre) },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 40.dp)
                        .testTag("genre_${genre.lowercase().replace('-', '_')}")
                )
            }
        }
    }
}
