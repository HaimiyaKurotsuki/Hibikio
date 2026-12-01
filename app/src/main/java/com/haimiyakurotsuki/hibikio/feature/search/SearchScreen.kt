package com.haimiyakurotsuki.hibikio.feature.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.R
import com.haimiyakurotsuki.hibikio.app.CatalogActions
import com.haimiyakurotsuki.hibikio.app.CatalogState
import com.haimiyakurotsuki.hibikio.core.designsystem.component.*
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*
import com.haimiyakurotsuki.hibikio.core.model.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchScreen(state: CatalogState, selectedId: String?, actions: CatalogActions, modifier: Modifier = Modifier,
    playbackReady: Boolean = true, recentSearches: @Composable () -> Unit = {}, hasRecentSearches: Boolean = false,
    playing: Boolean = false) {
    val listState = rememberLazyListState()
    DisposableEffect(Unit) { actions.active(true); onDispose { actions.active(false) } }
    val keyboard = LocalSoftwareKeyboardController.current
    val submit = { keyboard?.hide(); actions.search() }
    val searchFor = { term: String -> actions.editQuery(term); actions.search() }
    LazyColumn(modifier.fillMaxSize().testTag("catalog_list"), state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item("search_header") { SearchTitle() }
        stickyHeader("search_controls") {
            Surface(color = MaterialTheme.colorScheme.background) {
                SearchControls(state, actions, submit, Modifier.padding(vertical = 6.dp))
            }
        }
        if (state.query.isBlank() && state.page == null && !state.loading) item("recent_searches") { recentSearches() }
        if (state.inCollection) item {
            TextButton(actions.back) { HibikioIcon(HibikioSymbol.Back); Text(stringResource(R.string.back_results)) }
        }
        if (state.error != null) item {
            HibikioNotice("Search needs attention", stringResource(state.error.message()), stringResource(R.string.retry),
                actions.retry, isError = true, modifier = Modifier.testTag("catalog_error"))
        }
        state.page?.let { page ->
            item("result_heading", "heading") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(page.title, Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.headlineSmall, maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                    if (page.items.isNotEmpty()) Text(pluralStringResource(R.plurals.search_results_shown,
                        page.items.size, page.items.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (page.partial) Text(stringResource(R.string.partial_results), style = MaterialTheme.typography.bodySmall)
            }
            val notice = page.notice
            if (notice is CatalogNotice.ArtistBrowseUnavailable) item {
                Card {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.artist_unavailable), Modifier.testTag("artist_notice"))
                        FilledTonalButton({ actions.searchArtistSongs(notice.artistName) }, Modifier.testTag("artist_search_songs")) {
                            Text(stringResource(R.string.artist_search_songs))
                        }
                    }
                }
            } else if (page.items.isEmpty() && !state.loading) item {
                HibikioNotice("No matches", stringResource(R.string.no_results))
            }
            itemsIndexed(page.items, key = { _, item -> "${item.kind}:${item.id}" }, contentType = { _, item -> item.kind }) { index, item ->
                CatalogRow(item, item.id == selectedId, { keyboard?.hide(); actions.open(item) }, Modifier.testTag("result_$index"),
                    { actions.playNext(item) }, { actions.append(item) }, item.kind != CatalogKind.SONG || playbackReady,
                    playing)
            }
            if (page.next != null) item {
                OutlinedButton(actions.loadMore, Modifier.fillMaxWidth().testTag("load_more"), !state.loading) {
                    Text(stringResource(R.string.load_more))
                }
            }
        }
        if (state.loading) item("catalog_loading", "loading") {
            HibikioLoading(Modifier.testTag("catalog_loading"), stringResource(R.string.searching))
        }
        if (state.query.isBlank() && state.page == null && !state.loading && state.error == null && !hasRecentSearches)
            item("empty_state") { SearchEmptyState(searchFor) }
    }
}
