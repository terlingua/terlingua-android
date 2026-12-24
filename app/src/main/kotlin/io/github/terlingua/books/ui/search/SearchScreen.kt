package io.github.terlingua.books.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.SearchHit
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.FeedbackIconButton
import io.github.terlingua.books.feedback.FeedbackTextButton
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.BackButton
import io.github.terlingua.books.ui.components.MessageState
import io.github.terlingua.books.ui.components.focusRing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    kind: SearchHit.Kind?,
    state: SearchUiState,
    recent: List<String>,
    onQueryChange: (String) -> Unit,
    onKindChange: (SearchHit.Kind?) -> Unit,
    onSubmit: () -> Unit,
    onForget: (String) -> Unit,
    onForgetAll: () -> Unit,
    onOpen: (SearchHit) -> Unit,
    onBack: () -> Unit,
) {
    val pending = query.isNotBlank() && (state.query != query || state.kind != kind)
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(onBack) },
                title = { SearchField(query, onQueryChange, onSubmit) },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            Box(Modifier.fillMaxWidth().height(4.dp)) {
                if (pending) LinearProgressIndicator(Modifier.fillMaxWidth().testTag("search-loading"))
            }
            when {
                query.isBlank() && recent.isEmpty() ->
                    MessageState(Icons.Filled.Search, stringResource(R.string.search_prompt), null)
                query.isBlank() -> RecentSearches(recent, onQueryChange, onForget, onForgetAll)
                else -> {
                    KindFilters(kind, onKindChange)
                    if (state.searched && !pending && state.results.isEmpty()) {
                        MessageState(Icons.Filled.Search, stringResource(R.string.search_no_results, query), null)
                    } else {
                        Results(state.results, onOpen)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onSubmit: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val keyboard = LocalSoftwareKeyboardController.current
    val clear = Color.Transparent
    TextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        shape = CircleShape,
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = { Text(stringResource(R.string.search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = if (query.isEmpty()) {
            null
        } else {
            {
                FeedbackIconButton(onClick = { onQueryChange("") }, modifier = Modifier.focusRing(CircleShape).testTag("search-clear")) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.search_clear))
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = clear,
            unfocusedIndicatorColor = clear,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            onSubmit()
            keyboard?.hide()
        }),
        modifier = Modifier.fillMaxWidth().padding(end = 12.dp).focusRequester(focus).testTag("search-field"),
    )
}

@Composable
private fun KindFilters(kind: SearchHit.Kind?, onChange: (SearchHit.Kind?) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (listOf(null) + SearchHit.Kind.entries).forEach { option ->
            FilterChip(
                selected = kind == option,
                onClick = rememberFeedbackClick(FeedbackEvent.Toggle) { onChange(option) },
                label = { Text(stringResource(option.filterLabel())) },
                leadingIcon = option?.let { { Icon(it.icon(), contentDescription = null, modifier = Modifier.size(18.dp)) } },
                modifier = Modifier.focusRing(MaterialTheme.shapes.small).testTag("kind-${option?.name ?: "All"}"),
            )
        }
    }
}

@Composable
private fun RecentSearches(recent: List<String>, onPick: (String) -> Unit, onForget: (String) -> Unit, onForgetAll: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("recent-searches")) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.search_recent), style = MaterialTheme.typography.titleSmall)
            FeedbackTextButton(onClick = onForgetAll, modifier = Modifier.focusRing()) { Text(stringResource(R.string.search_clear_all)) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            recent.forEach { term ->
                InputChip(
                    selected = false,
                    onClick = rememberFeedbackClick { onPick(term) },
                    label = { Text(term, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    avatar = { Icon(AppIcons.History, contentDescription = null, modifier = Modifier.size(InputChipDefaults.IconSize)) },
                    trailingIcon = {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.search_forget, term),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = rememberFeedbackClick { onForget(term) })
                                .size(InputChipDefaults.IconSize),
                        )
                    },
                    modifier = Modifier.focusRing(MaterialTheme.shapes.small).testTag("recent-$term"),
                )
            }
        }
    }
}

@Composable
private fun Results(results: List<SearchHit>, onOpen: (SearchHit) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("search-results"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (results.isNotEmpty()) {
            item(key = "count") {
                Text(
                    pluralStringResource(R.plurals.search_count, results.size, results.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("search-count"),
                )
            }
        }
        items(results, key = { "${it.kind}-${it.bookSlug}-${it.sectionKey}-${it.title}" }) { hit -> HitRow(hit) { onOpen(hit) } }
    }
}

@Composable
private fun HitRow(hit: SearchHit, onOpen: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val mark = SpanStyle(fontWeight = FontWeight.Bold, color = scheme.onPrimaryContainer, background = scheme.primaryContainer)
    Row(
        Modifier
            .fillMaxWidth()
            .focusRing(shape)
            .clip(shape)
            .background(scheme.surfaceContainerLow)
            .clickable(onClick = rememberFeedbackClick(onClick = onOpen))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            hit.kind.icon(),
            contentDescription = null,
            tint = scheme.onSecondaryContainer,
            modifier = Modifier.background(scheme.secondaryContainer, CircleShape).padding(8.dp).size(20.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(hit.kind.label()) + " · " + hit.bookTitle,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
            Text(highlighted(hit.title, mark), style = MaterialTheme.typography.titleMedium)
            if (hit.snippet.isNotBlank()) {
                Text(
                    highlighted(hit.snippet, mark),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun SearchHit.Kind.icon(): ImageVector = when (this) {
    SearchHit.Kind.Book -> AppIcons.Book
    SearchHit.Kind.Chapter -> AppIcons.Chapter
    SearchHit.Kind.Section -> AppIcons.Section
}

private fun SearchHit.Kind.label(): Int = when (this) {
    SearchHit.Kind.Book -> R.string.search_kind_book
    SearchHit.Kind.Chapter -> R.string.search_kind_chapter
    SearchHit.Kind.Section -> R.string.search_kind_section
}

private fun SearchHit.Kind?.filterLabel(): Int = when (this) {
    null -> R.string.filter_all
    SearchHit.Kind.Book -> R.string.search_filter_books
    SearchHit.Kind.Chapter -> R.string.search_filter_chapters
    SearchHit.Kind.Section -> R.string.search_filter_sections
}

private fun highlighted(text: String, mark: SpanStyle): AnnotatedString = buildAnnotatedString {
    text.split(SearchHit.HIGHLIGHT_START).forEachIndexed { index, part ->
        val end = part.indexOf(SearchHit.HIGHLIGHT_END)
        if (index == 0 || end < 0) {
            append(part)
        } else {
            withStyle(mark) { append(part.take(end)) }
            append(part.drop(end + 1))
        }
    }
}
