package io.github.terlingua.books.ui.library

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.FeedbackIconButton
import io.github.terlingua.books.feedback.FeedbackTextButton
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.LoadingState
import io.github.terlingua.books.ui.components.MessageState
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.components.horizontalFade
import io.github.terlingua.books.ui.theme.LocalReduceMotion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onOpenBook: (String) -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onContinue: (slug: String, sectionKey: String) -> Unit = { slug, _ -> onOpenBook(slug) },
    onFilter: (LibraryFilter) -> Unit = {},
    onSort: (LibrarySort) -> Unit = {},
) {
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                scrollBehavior = scroll,
                actions = {
                    FeedbackIconButton(onClick = onSearch, modifier = Modifier.focusRing(CircleShape)) {
                        Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search))
                    }
                    FeedbackIconButton(onClick = onSettings, modifier = Modifier.focusRing(CircleShape)) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.error != null -> MessageState(
                Icons.Filled.Warning,
                stringResource(R.string.error_generic, state.error),
                null,
                Modifier.padding(padding),
            )
            state.items.isEmpty() -> MessageState(
                AppIcons.Book,
                stringResource(R.string.library_empty_title),
                stringResource(R.string.library_empty_body),
                Modifier.padding(padding).testTag("library-empty"),
            )
            else -> LibraryGrid(state, padding, onOpenBook, onContinue, onFilter, onSort)
        }
    }
}

@Composable
private fun LibraryGrid(
    state: LibraryUiState,
    padding: PaddingValues,
    onOpenBook: (String) -> Unit,
    onContinue: (String, String) -> Unit,
    onFilter: (LibraryFilter) -> Unit,
    onSort: (LibrarySort) -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        modifier = Modifier.fillMaxSize().testTag("library-grid"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = padding.calculateTopPadding() + 8.dp,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        state.hero?.let { hero ->
            banner("hero") { ContinueReadingCard(hero, onContinue = { onContinue(hero.book.slug, hero.section.key) }) }
        }
        if (!state.stats.isEmpty) banner("stats") { StatsStrip(state.stats) }
        banner("controls") { LibraryControls(state, onFilter, onSort) }
        if (state.visible.isEmpty()) {
            banner("no-matches") {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 40.dp).testTag("library-no-matches"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(stringResource(R.string.library_no_matches), style = MaterialTheme.typography.titleMedium)
                    FeedbackTextButton(onClick = { onFilter(LibraryFilter.All) }, modifier = Modifier.focusRing()) {
                        Text(stringResource(R.string.library_show_all))
                    }
                }
            }
        }
        items(state.visible, key = { it.book.slug }, contentType = { "book" }) { item ->
            BookCard(item, onOpenBook, if (reduceMotion) Modifier else Modifier.animateItem())
        }
    }
}

private fun LazyGridScope.banner(key: String, content: @Composable () -> Unit) =
    item(key = "library-$key", span = { GridItemSpan(maxLineSpan) }, contentType = key) { content() }

@Composable
private fun LibraryControls(state: LibraryUiState, onFilter: (LibraryFilter) -> Unit, onSort: (LibrarySort) -> Unit) {
    val scroll = rememberScrollState()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            Modifier.fillMaxWidth().horizontalFade(scroll, MaterialTheme.colorScheme.background).horizontalScroll(scroll),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (StatusFilters + state.tags.map(LibraryFilter::Tag)).forEach { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = rememberFeedbackClick(FeedbackEvent.Toggle) { onFilter(filter) },
                    label = { Text(filter.label()) },
                    modifier = Modifier.focusRing(MaterialTheme.shapes.small).testTag("filter-${filter.id()}"),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                pluralStringResource(R.plurals.library_count, state.visible.size, state.visible.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SortMenu(state.sort, onSort)
        }
    }
}

@Composable
private fun SortMenu(sort: LibrarySort, onSort: (LibrarySort) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FeedbackTextButton(onClick = { open = true }, modifier = Modifier.focusRing().testTag("sort-menu")) {
            Icon(AppIcons.Sort, contentDescription = stringResource(R.string.library_sort))
            Text(stringResource(sort.label()), Modifier.padding(start = 8.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            LibrarySort.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label())) },
                    onClick = rememberFeedbackClick(FeedbackEvent.Toggle) {
                        open = false
                        onSort(option)
                    },
                    trailingIcon = if (option == sort) {
                        { Icon(AppIcons.Check, contentDescription = null) }
                    } else {
                        null
                    },
                    modifier = Modifier.testTag("sort-${option.name}"),
                )
            }
        }
    }
}

@Composable
private fun LibraryFilter.label(): String = when (this) {
    LibraryFilter.All -> stringResource(R.string.filter_all)
    LibraryFilter.InProgress -> stringResource(R.string.filter_in_progress)
    LibraryFilter.Completed -> stringResource(R.string.filter_completed)
    LibraryFilter.Unread -> stringResource(R.string.filter_unread)
    is LibraryFilter.Tag -> "#$name"
}

private fun LibraryFilter.id(): String = when (this) {
    LibraryFilter.All -> "all"
    LibraryFilter.InProgress -> "in-progress"
    LibraryFilter.Completed -> "completed"
    LibraryFilter.Unread -> "unread"
    is LibraryFilter.Tag -> "tag-$name"
}

private fun LibrarySort.label(): Int = when (this) {
    LibrarySort.RecentlyRead -> R.string.sort_recently_read
    LibrarySort.Title -> R.string.sort_title
    LibrarySort.Progress -> R.string.sort_progress
    LibrarySort.ReadingTime -> R.string.sort_reading_time
    LibrarySort.RecentlyUpdated -> R.string.sort_recently_updated
}
