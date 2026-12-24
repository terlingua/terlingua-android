package io.github.terlingua.books.ui.book

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldDestinationItem
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.Question
import io.github.terlingua.books.domain.SectionContent
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.FeedbackIconButton
import io.github.terlingua.books.feedback.LocalFeedback
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.BackButton
import io.github.terlingua.books.ui.components.LoadingState
import io.github.terlingua.books.ui.components.LocalCelebration
import io.github.terlingua.books.ui.components.MessageState
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.reader.QuizActions
import io.github.terlingua.books.ui.reader.ReadingProgressStrip
import io.github.terlingua.books.ui.reader.SectionReader
import io.github.terlingua.books.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CELEBRATION_DELAY_MS = 420L

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun BookScreen(
    viewModel: BookViewModel,
    initialSection: String?,
    onBack: () -> Unit,
    onShareQr: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val section by viewModel.section.collectAsStateWithLifecycle()
    val quiz by viewModel.quiz.collectAsStateWithLifecycle()
    val expanded by viewModel.expandedChapters.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    val canSplit = directive.maxHorizontalPartitions > 1
    var focusRequested by rememberSaveable { mutableStateOf(false) }
    val focusMode = focusRequested && canSplit
    val navigator = rememberListDetailPaneScaffoldNavigator<String>(
        scaffoldDirective = if (focusMode) directive.copy(maxHorizontalPartitions = 1) else directive,
        initialDestinationHistory = listOfNotNull(
            ThreePaneScaffoldDestinationItem(ListDetailPaneScaffoldRole.List),
            initialSection?.let { ThreePaneScaffoldDestinationItem(ListDetailPaneScaffoldRole.Detail, it) },
        ),
    )
    val selected = navigator.currentDestination?.contentKey
    val twoPane = navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Expanded &&
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded

    LaunchedEffect(selected) {
        if (selected != null) {
            viewModel.open(selected)
        } else {
            viewModel.close()
            focusRequested = false
        }
    }
    LaunchedEffect(twoPane, state.toc) {
        if (twoPane && selected == null) state.resumeKey?.let { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, it) }
    }
    val openSection: (String) -> Unit = { key -> scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, key) } }
    val bookTitle = state.toc?.book?.title.orEmpty()
    BookCelebrations(viewModel, bookTitle)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { BookBarTitle(bookTitle, selected?.takeUnless { twoPane }?.let(state::ref)?.title) },
                navigationIcon = {
                    BackButton {
                        when {
                            focusMode -> focusRequested = false
                            !twoPane && selected != null && navigator.canNavigateBack() -> scope.launch { navigator.navigateBack() }
                            else -> onBack()
                        }
                    }
                },
                actions = {
                    if (canSplit && selected != null) {
                        FeedbackIconButton(
                            onClick = { focusRequested = !focusRequested },
                            modifier = Modifier.focusRing(CircleShape).testTag("focus-mode"),
                            event = FeedbackEvent.Toggle,
                        ) {
                            Icon(
                                if (focusMode) AppIcons.ShowPane else AppIcons.HidePane,
                                contentDescription = stringResource(if (focusMode) R.string.book_show_contents else R.string.book_hide_contents),
                            )
                        }
                    }
                    if (state.toc != null) {
                        FeedbackIconButton(onClick = onShareQr, modifier = Modifier.focusRing(CircleShape)) {
                            Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.share_progress_qr))
                        }
                    }
                },
            )
        },
    ) { padding ->
        val toc = state.toc
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            toc == null -> MessageState(Icons.Filled.Info, stringResource(R.string.book_not_found), null, Modifier.padding(padding))
            else -> NavigableListDetailPaneScaffold(
                navigator = navigator,
                modifier = Modifier.padding(padding),
                listPane = {
                    AnimatedPane {
                        TableOfContents(
                            toc = toc,
                            state = state,
                            selected = selected,
                            expanded = expanded,
                            onToggleChapter = viewModel::toggleChapter,
                            onExpandAll = viewModel::setAllExpanded,
                            onOpen = openSection,
                        )
                    }
                },
                detailPane = {
                    AnimatedPane {
                        // Registered inside the pane so it takes priority over the scaffold's own back handling.
                        BackHandler(enabled = focusMode) { focusRequested = false }
                        val content = section.content
                        when {
                            content != null -> ReaderPane(content, state, quiz, viewModel, openSection)
                            selected == null -> MessageState(AppIcons.Book, stringResource(R.string.book_select_section), null)
                            section.loading || section.key != selected -> LoadingState()
                            else -> MessageState(Icons.Filled.Info, stringResource(R.string.section_not_found), null)
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun BookCelebrations(viewModel: BookViewModel, bookTitle: String) {
    val celebration = LocalCelebration.current
    val feedback by rememberUpdatedState(LocalFeedback.current)
    val sectionDone by rememberUpdatedState(stringResource(R.string.celebrate_section))
    val bookDone by rememberUpdatedState(stringResource(R.string.celebrate_book, bookTitle))
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            // Lets the "correct answer" cue ring out first.
            delay(CELEBRATION_DELAY_MS)
            when (event) {
                is BookEvent.SectionCompleted -> {
                    feedback.perform(FeedbackEvent.SectionComplete)
                    celebration.celebrate(sectionDone)
                }
                BookEvent.BookCompleted -> {
                    feedback.perform(FeedbackEvent.Success)
                    celebration.celebrate(bookDone)
                }
            }
        }
    }
}

@Composable
private fun BookBarTitle(bookTitle: String, sectionTitle: String?) {
    if (sectionTitle == null) {
        Text(bookTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        return
    }
    Column {
        Text(sectionTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            bookTitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ReaderPane(
    content: SectionContent,
    state: BookUiState,
    quiz: Map<String, QuizUiState>,
    viewModel: BookViewModel,
    onNavigate: (String) -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    val scrolled = remember { mutableFloatStateOf(0f) }
    val currentKey by rememberUpdatedState(content.ref.key)
    Column {
        ReadingProgressStrip { scrolled.floatValue }
        AnimatedContent(
            targetState = content,
            contentKey = { it.ref.key },
            transitionSpec = {
                sectionTransition(forward = state.indexOf(targetState.ref.key) >= state.indexOf(initialState.ref.key), reduceMotion)
            },
            label = "section",
        ) { shown ->
            val key = shown.ref.key
            SectionReader(
                content = shown,
                quiz = quiz,
                isSolved = { state.isSolved(key, it) },
                actions = remember(viewModel, key) { viewModel.actionsFor(key) },
                previous = state.neighbour(key, -1),
                next = state.neighbour(key, 1),
                complete = state.isComplete(shown.ref),
                onNavigate = onNavigate,
                onScrolled = { if (key == currentKey) scrolled.floatValue = it },
            )
        }
    }
}

private fun sectionTransition(forward: Boolean, reduceMotion: Boolean): ContentTransform {
    if (reduceMotion) return ContentTransform(fadeIn(tween(120)), fadeOut(tween(120)), sizeTransform = null)
    val direction = if (forward) 1 else -1
    val enter = fadeIn(tween(220, delayMillis = 60)) + slideInHorizontally(tween(280)) { direction * it / 12 }
    return ContentTransform(enter, fadeOut(tween(120)), sizeTransform = null)
}

private fun BookViewModel.actionsFor(key: String) = object : QuizActions {
    override fun toggle(question: Question, optionId: String) = this@actionsFor.toggle(key, question, optionId)
    override fun check(question: Question) = this@actionsFor.check(key, question)
    override fun retry(question: Question) = this@actionsFor.retry(key, question)
    override fun reveal(question: Question) = this@actionsFor.reveal(key, question)
}
