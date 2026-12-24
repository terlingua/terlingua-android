package io.github.terlingua.books.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.Question
import io.github.terlingua.books.domain.SectionContent
import io.github.terlingua.books.domain.SectionRef
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.book.BookViewModel
import io.github.terlingua.books.ui.book.QuizUiState
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.theme.LocalReduceMotion
import io.github.terlingua.books.ui.theme.ReadingTheme
import kotlinx.coroutines.launch

private val ReadingWidth = 760.dp
private const val PAGE_FRACTION = 0.85f
private const val ITEMS_BEFORE_RETURN = 3

interface QuizActions {
    fun toggle(question: Question, optionId: String)
    fun check(question: Question): Boolean
    fun retry(question: Question)
    fun reveal(question: Question)
}

@Composable
fun SectionReader(
    content: SectionContent,
    quiz: Map<String, QuizUiState>,
    isSolved: (String) -> Boolean,
    actions: QuizActions,
    previous: SectionRef?,
    next: SectionRef?,
    complete: Boolean,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    onScrolled: (Float) -> Unit = {},
) {
    val key = content.ref.key
    key(key) {
        val listState = rememberLazyListState()
        val focus = remember { FocusRequester() }
        val scope = rememberCoroutineScope()
        val reduceMotion = LocalReduceMotion.current
        val report by rememberUpdatedState(onScrolled)
        LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
        LaunchedEffect(listState) { snapshotFlow { listState.readingFraction() }.collect { report(it) } }

        fun scroll(pages: Float) {
            scope.launch {
                val distance = listState.layoutInfo.viewportSize.height * PAGE_FRACTION * pages
                if (reduceMotion) listState.scrollBy(distance) else listState.animateScrollBy(distance)
            }
        }

        fun jump(index: Int) {
            scope.launch { if (reduceMotion) listState.scrollToItem(index) else listState.animateScrollToItem(index) }
        }

        Box(
            modifier
                .fillMaxSize()
                .focusRequester(focus)
                .onKeyEvent { event ->
                    when (val action = event.readerAction()) {
                        null -> return@onKeyEvent false
                        ReaderAction.Previous -> previous?.let { onNavigate(it.key) } ?: return@onKeyEvent false
                        ReaderAction.Next -> next?.let { onNavigate(it.key) } ?: return@onKeyEvent false
                        ReaderAction.Top -> jump(0)
                        ReaderAction.Bottom -> jump((listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
                        is ReaderAction.Page -> scroll(action.amount)
                    }
                    true
                }
                .focusable(),
        ) {
            // One container for the whole section keeps a single Tab stop and lets a selection span paragraphs.
            SelectionContainer {
                ReadingTheme {
                    SectionBody(content, listState, quiz, isSolved, actions, previous, next, complete, onNavigate)
                }
            }
            ScrollToTop(listState, Modifier.align(Alignment.BottomEnd).padding(20.dp)) { jump(0) }
        }
    }
}

@Composable
private fun SectionBody(
    content: SectionContent,
    listState: LazyListState,
    quiz: Map<String, QuizUiState>,
    isSolved: (String) -> Boolean,
    actions: QuizActions,
    previous: SectionRef?,
    next: SectionRef?,
    complete: Boolean,
    onNavigate: (String) -> Unit,
) {
    val key = content.ref.key
    val column = Modifier.widthIn(max = ReadingWidth).fillMaxWidth()
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().testTag("reader-$key"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 88.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header") { SectionHeader(content, column) }
        items(content.blocks) { block -> BlockView(block, column) }
        if (content.questions.isNotEmpty()) {
            item(key = "quiz-title") {
                Text(
                    stringResource(R.string.quiz_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = column.padding(top = 24.dp),
                )
            }
            itemsIndexed(content.questions, key = { _, q -> "q-${q.id}" }) { index, question ->
                DisableSelection {
                    QuizCard(
                        number = index + 1,
                        question = question,
                        state = quiz[BookViewModel.quizKey(key, question)] ?: QuizUiState(),
                        solvedBefore = isSolved(question.id),
                        onToggle = { actions.toggle(question, it) },
                        onCheck = { actions.check(question) },
                        onRetry = { actions.retry(question) },
                        onReveal = { actions.reveal(question) },
                        modifier = Modifier.widthIn(max = ReadingWidth),
                    )
                }
            }
            if (complete) {
                item(key = "section-complete") {
                    DisableSelection {
                        SectionCompleteCard(content.questions.size, next, onNavigate, column.animateItem())
                    }
                }
            }
        }
        item(key = "pager") { DisableSelection { Pager(previous, next, onNavigate, column.padding(top = 20.dp)) } }
    }
}

@Composable
private fun SectionHeader(content: SectionContent, modifier: Modifier) {
    Column(modifier) {
        Text(content.chapterTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(content.ref.title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 4.dp))
        if (content.ref.readingMinutes > 0) {
            Text(
                stringResource(R.string.section_minutes, content.ref.readingMinutes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
private fun Pager(previous: SectionRef?, next: SectionRef?, onNavigate: (String) -> Unit, modifier: Modifier) {
    Row(modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (previous != null) {
            PagerCard(previous, forward = false, Modifier.weight(1f).testTag("previous-section")) { onNavigate(previous.key) }
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (next != null) {
            PagerCard(next, forward = true, Modifier.weight(1f).testTag("next-section")) { onNavigate(next.key) }
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun PagerCard(section: SectionRef, forward: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Surface(
        onClick = rememberFeedbackClick(onClick = onClick),
        modifier = modifier.fillMaxHeight().focusRing(shape),
        shape = shape,
        color = if (forward) scheme.secondaryContainer else scheme.surfaceContainer,
        contentColor = if (forward) scheme.onSecondaryContainer else scheme.onSurface,
    ) {
        Column(
            Modifier.padding(14.dp),
            horizontalAlignment = if (forward) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!forward) Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                Text(stringResource(if (forward) R.string.section_next else R.string.section_previous), style = MaterialTheme.typography.labelLarge)
                if (forward) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
            Text(
                section.title,
                style = MaterialTheme.typography.titleSmall,
                textAlign = if (forward) TextAlign.End else TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (section.readingMinutes > 0) {
                Text(stringResource(R.string.section_minutes, section.readingMinutes), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun ScrollToTop(state: LazyListState, modifier: Modifier, onClick: () -> Unit) {
    val visible by remember(state) { derivedStateOf { state.firstVisibleItemIndex >= ITEMS_BEFORE_RETURN } }
    AnimatedVisibility(visible, modifier, enter = fadeIn(), exit = fadeOut()) {
        SmallFloatingActionButton(
            onClick = rememberFeedbackClick(onClick = onClick),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.focusRing(CircleShape).testTag("scroll-to-top"),
        ) { Icon(AppIcons.ArrowUp, contentDescription = stringResource(R.string.reader_scroll_to_top)) }
    }
}

@Composable
fun ReadingProgressStrip(modifier: Modifier = Modifier, progress: () -> Float) {
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val description = stringResource(R.string.reader_progress)
    Box(
        modifier
            .fillMaxWidth()
            .height(3.dp)
            .drawBehind {
                drawRect(track)
                val filled = size.width * progress()
                val start = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - filled
                drawRect(color, Offset(start, 0f), Size(filled, size.height))
            }
            .semantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(progress(), 0f..1f)
            }
            .testTag("reading-progress"),
    )
}

private sealed interface ReaderAction {
    data object Previous : ReaderAction
    data object Next : ReaderAction
    data object Top : ReaderAction
    data object Bottom : ReaderAction
    data class Page(val amount: Float) : ReaderAction
}

/** Section navigation fires on release so a held arrow key cannot skip sections; scrolling repeats while held. */
private fun KeyEvent.readerAction(): ReaderAction? = when (type) {
    KeyEventType.KeyUp -> when (key) {
        Key.DirectionLeft -> ReaderAction.Previous
        Key.DirectionRight -> ReaderAction.Next
        else -> null
    }
    KeyEventType.KeyDown -> when (key) {
        Key.PageDown -> ReaderAction.Page(1f)
        Key.PageUp -> ReaderAction.Page(-1f)
        Key.Spacebar -> ReaderAction.Page(if (isShiftPressed) -1f else 1f)
        Key.MoveHome -> ReaderAction.Top
        Key.MoveEnd -> ReaderAction.Bottom
        else -> null
    }
    else -> null
}

private fun LazyListState.readingFraction(): Float {
    val info = layoutInfo
    val first = info.visibleItemsInfo.firstOrNull() ?: return 0f
    val last = info.visibleItemsInfo.last()
    if (!canScrollForward) return 1f
    if (!canScrollBackward) return 0f
    val top = first.index + (info.viewportStartOffset - first.offset).toFloat().coerceAtLeast(0f) / first.size.coerceAtLeast(1)
    val bottom = last.index + ((info.viewportEndOffset - last.offset).toFloat() / last.size.coerceAtLeast(1)).coerceIn(0f, 1f)
    return readingFraction(top, bottom, info.totalItemsCount)
}

/** Share of a list already scrolled past, given fractional item positions at the viewport's top and bottom edges. */
internal fun readingFraction(top: Float, bottom: Float, total: Int): Float {
    val hidden = total - (bottom - top)
    return if (hidden <= 0f) 1f else (top / hidden).coerceIn(0f, 1f)
}
