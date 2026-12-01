package com.haimiyakurotsuki.hibikio.feature.search

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.R
import com.haimiyakurotsuki.hibikio.app.CatalogActions
import com.haimiyakurotsuki.hibikio.app.CatalogState
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioPageHeader
import com.haimiyakurotsuki.hibikio.core.model.CatalogKind

/** The destination title scrolls away; the query and category controls stay reachable. */
@Composable
internal fun SearchTitle() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        HibikioPageHeader(stringResource(R.string.search))
        Text("Find songs, albums, artists, and playlists.", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Search input and category selection; search execution remains in HibikioViewModel. */
@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun SearchControls(state: CatalogState, actions: CatalogActions, submit: () -> Unit,
    modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextField(state.query, actions.editQuery, Modifier.fillMaxWidth().testTag("search_input"),
            placeholder = { Text(stringResource(R.string.search_hint), maxLines = 1,
                overflow = TextOverflow.Ellipsis) },
            leadingIcon = { HibikioIcon(HibikioSymbol.Search) },
            trailingIcon = {
                if (state.query.isNotEmpty()) IconButton({ actions.editQuery("") }) {
                    HibikioIcon(HibikioSymbol.Close, "Clear search")
                }
            },
            singleLine = true, shape = CircleShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit() }))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CatalogKind.entries.forEach { kind ->
                val selected = kind == state.kind
                FilterChip(selected, { actions.chooseKind(kind) },
                    label = { Text(stringResource(kind.label())) },
                    leadingIcon = if (selected) { { HibikioIcon(HibikioSymbol.Check, null, Modifier.size(18.dp)) } } else null,
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 40.dp).testTag("filter_${kind.name.lowercase()}"))
            }
        }
    }
}
