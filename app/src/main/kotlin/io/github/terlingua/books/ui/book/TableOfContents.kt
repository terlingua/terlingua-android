package io.github.terlingua.books.ui.book

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.BookToc
import io.github.terlingua.books.domain.ChapterToc
import io.github.terlingua.books.domain.SectionRef
import io.github.terlingua.books.feedback.FeedbackButton
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.FeedbackTextButton
import io.github.terlingua.books.feedback.FeedbackTonalButton
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.AuthorCard
import io.github.terlingua.books.ui.components.Avatar
import io.github.terlingua.books.ui.components.BookCover
import io.github.terlingua.books.ui.components.BookProgressRow
import io.github.terlingua.books.ui.components.Pill
import io.github.terlingua.books.ui.components.TagPill
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.theme.LocalReaderColors
import io.github.terlingua.books.ui.theme.LocalReduceMotion

private const val ITEMS_BEFORE_CHAPTERS = 2

@Composable
internal fun TableOfContents(
    toc: BookToc,
    state: BookUiState,
    selected: String?,
    expanded: Set<String>,
    onToggleChapter: (String) -> Unit,
    onExpandAll: (Boolean) -> Unit,
    onOpen: (String) -> Unit,
) {
    val list = rememberLazyListState()
    val chapterIndex = remember(toc, selected) { toc.chapters.indexOfFirst { c -> c.sections.any { it.key == selected } } }
    var followed by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(chapterIndex) {
        val previous = followed
        followed = chapterIndex
        val item = chapterIndex + ITEMS_BEFORE_CHAPTERS
        if (previous != null && previous >= 0 && chapterIndex >= 0 && list.layoutInfo.visibleItemsInfo.none { it.index == item }) {
            list.animateScrollToItem(item)
        }
    }
    LazyColumn(
        Modifier.fillMaxSize().testTag("toc"),
        state = list,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "header") { BookHeader(toc, state, onOpen) }
        item(key = "contents") {
            val allExpanded = toc.chapters.all { it.slug in expanded }
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.book_contents), style = MaterialTheme.typography.titleMedium)
                FeedbackTextButton(
                    onClick = { onExpandAll(!allExpanded) },
                    modifier = Modifier.focusRing().testTag("toggle-all-chapters"),
                    event = FeedbackEvent.Toggle,
                ) {
                    Icon(if (allExpanded) AppIcons.CollapseAll else AppIcons.ExpandAll, contentDescription = null)
                    Text(
                        stringResource(if (allExpanded) R.string.book_collapse_all else R.string.book_expand_all),
                        Modifier.padding(start = 6.dp),
                    )
                }
            }
        }
        itemsIndexed(toc.chapters, key = { _, c -> "chapter-${c.slug}" }, contentType = { _, _ -> "chapter" }) { index, chapter ->
            ChapterCard(index + 1, chapter, state, selected, chapter.slug in expanded, { onToggleChapter(chapter.slug) }, onOpen)
        }
        items(toc.book.authors, key = { "author-${it.id}" }) { AuthorCard(it, Modifier.padding(top = 8.dp)) }
    }
}

@Composable
private fun BookHeader(toc: BookToc, state: BookUiState, onOpen: (String) -> Unit) {
    val book = toc.book
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BookCover(book, Modifier.fillMaxWidth().height(148.dp), shape = RoundedCornerShape(24.dp), inset = 16.dp)
        Text(book.title, style = MaterialTheme.typography.headlineSmall)
        if (book.authors.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                book.authors.take(3).forEach { Avatar(it.avatarAsset, it.name, 28.dp) }
                Text(
                    book.authors.joinToString { it.name },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (book.summary.isNotBlank()) Text(book.summary, style = MaterialTheme.typography.bodyLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Pill(pluralStringResource(R.plurals.book_chapters, book.chapterCount, book.chapterCount), icon = AppIcons.Chapter)
            Pill(pluralStringResource(R.plurals.book_sections, book.sectionCount, book.sectionCount), icon = AppIcons.Section)
            Pill(stringResource(R.string.book_minutes, book.readingMinutes), icon = AppIcons.History)
            book.published?.let { Pill(stringResource(R.string.book_published, it)) }
            book.updated?.let { Pill(stringResource(R.string.book_updated, it)) }
            book.tags.forEach { TagPill(it) }
        }
        BookProgressRow(state.fraction, Modifier.fillMaxWidth())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.resumeKey?.let { key ->
                FeedbackButton(onClick = { onOpen(key) }, modifier = Modifier.focusRing().testTag("resume")) {
                    Text(stringResource(if (state.progress?.lastSectionKey != null) R.string.book_continue else R.string.book_start))
                }
            }
            state.nextUnread?.let { next ->
                FeedbackTonalButton(onClick = { onOpen(next.key) }, modifier = Modifier.focusRing().testTag("next-unread")) {
                    Text(stringResource(R.string.book_next_unread))
                }
            }
        }
    }
}

@Composable
private fun ChapterCard(
    number: Int,
    chapter: ChapterToc,
    state: BookUiState,
    selected: String?,
    expanded: Boolean,
    onToggle: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    val scheme = MaterialTheme.colorScheme
    val done = chapter.sections.count(state::isComplete)
    val shape = RoundedCornerShape(16.dp)
    val chevron by animateFloatAsState(if (expanded) 180f else 0f, if (reduceMotion) snap() else spring(), label = "chevron")
    val status = stringResource(if (expanded) R.string.chapter_expanded else R.string.chapter_collapsed)
    Surface(shape = shape, color = scheme.surfaceContainerLow) {
        Column(if (reduceMotion) Modifier else Modifier.animateContentSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .focusRing(shape)
                    .clickable(role = Role.Button, onClick = rememberFeedbackClick(FeedbackEvent.Toggle, onToggle))
                    .semantics { stateDescription = status }
                    .padding(12.dp)
                    .testTag("chapter-${chapter.slug}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ChapterBadge(number, done, chapter.sections.size)
                Column(Modifier.weight(1f)) {
                    Text(chapter.title, style = MaterialTheme.typography.titleSmall)
                    if (expanded && chapter.summary.isNotBlank()) {
                        Text(chapter.summary, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                    }
                }
                Text("$done/${chapter.sections.size}", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                Icon(AppIcons.ChevronDown, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.rotate(chevron))
            }
            if (expanded) {
                Column(Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
                    chapter.sections.forEach { ref -> SectionRow(ref, ref.key == selected, state.isComplete(ref)) { onOpen(ref.key) } }
                }
            }
        }
    }
}

@Composable
private fun ChapterBadge(number: Int, done: Int, total: Int) {
    val success = LocalReaderColors.current.success
    val scheme = MaterialTheme.colorScheme
    val complete = total > 0 && done == total
    Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
        if (complete) {
            Icon(AppIcons.Check, null, Modifier.size(36.dp).background(success.accent, CircleShape).padding(8.dp), tint = success.onAccent)
        } else {
            CircularProgressIndicator(
                progress = { if (total == 0) 0f else done.toFloat() / total },
                modifier = Modifier.size(36.dp),
                strokeWidth = 3.dp,
                trackColor = scheme.surfaceContainerHighest,
            )
            Text("$number", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionRow(ref: SectionRef, selected: Boolean, complete: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .focusRing(shape)
            .clip(shape)
            .background(if (selected) scheme.secondaryContainer else Color.Transparent)
            .clickable(onClick = rememberFeedbackClick(onClick = onClick))
            .semantics { this.selected = selected }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("section-${ref.key}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            ref.title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) scheme.onSecondaryContainer else scheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (ref.readingMinutes > 0) {
            Text(
                stringResource(R.string.section_minutes, ref.readingMinutes),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
            )
        }
        Box(Modifier.size(20.dp)) {
            if (complete) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = stringResource(R.string.section_complete),
                    tint = LocalReaderColors.current.success.accent,
                )
            }
        }
    }
}
