package io.github.terlingua.books.ui.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.terlingua.books.domain.BookProgress
import io.github.terlingua.books.domain.BookRepository
import io.github.terlingua.books.domain.BookToc
import io.github.terlingua.books.domain.Completion
import io.github.terlingua.books.domain.ProgressRepository
import io.github.terlingua.books.domain.Question
import io.github.terlingua.books.domain.QuestionProgress
import io.github.terlingua.books.domain.QuizEvaluator
import io.github.terlingua.books.domain.SectionContent
import io.github.terlingua.books.domain.SectionRef
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookUiState(val loading: Boolean = true, val toc: BookToc? = null, val progress: BookProgress? = null) {
    val fraction: Float get() = Completion.fraction(toc?.sections.orEmpty(), progress)

    private val lastSection: SectionRef? get() = progress?.lastSectionKey?.let(::ref)

    val resumeKey: String? get() = (lastSection ?: toc?.sections?.firstOrNull())?.key

    /** The first unfinished section after the last one read, wrapping to earlier gaps; null when it equals [resumeKey]. */
    val nextUnread: SectionRef?
        get() {
            val sections = toc?.sections.orEmpty()
            val from = sections.indexOf(lastSection ?: return null) + 1
            return (sections.drop(from) + sections.take(from)).firstOrNull { !isComplete(it) }?.takeIf { it.key != resumeKey }
        }

    fun ref(key: String): SectionRef? = toc?.sections?.firstOrNull { it.key == key }

    fun indexOf(key: String): Int = toc?.sections?.indexOfFirst { it.key == key } ?: -1

    fun chapterOf(key: String): String? = toc?.chapters?.firstOrNull { chapter -> chapter.sections.any { it.key == key } }?.slug

    fun isComplete(ref: SectionRef): Boolean = Completion.isComplete(ref, progress?.section(ref.key))

    fun isSolved(sectionKey: String, questionId: String): Boolean =
        progress?.section(sectionKey)?.question(questionId)?.answeredCorrectly == true

    fun neighbour(key: String, offset: Int): SectionRef? {
        val index = indexOf(key)
        return if (index < 0) null else toc?.sections?.getOrNull(index + offset)
    }
}

/** While [loading], [content] still holds the section being left so moving between sections never flashes empty. */
data class SectionUiState(val key: String? = null, val loading: Boolean = false, val content: SectionContent? = null)

data class QuizUiState(
    val selection: Set<String> = emptySet(),
    val result: Result = Result.None,
    val revealed: Boolean = false,
    val restored: Boolean = false,
) {
    enum class Result { None, Correct, Incorrect }

    val locked: Boolean get() = result == Result.Correct || revealed

    companion object {
        /**
         * Rebuilds the card from stored progress. `answeredCorrectly` is sticky while `lastSelection` may hold a later
         * failed practice attempt, so a solved question always shows the answer that solved it.
         */
        fun restore(question: Question, stored: QuestionProgress?): QuizUiState = when {
            stored == null -> QuizUiState()
            stored.answeredCorrectly -> QuizUiState(question.correctIds, Result.Correct, restored = true)
            else -> QuizUiState(question.options.map { it.id }.filterTo(LinkedHashSet()) { it in stored.lastSelection }, restored = true)
        }
    }
}

sealed interface BookEvent {
    data class SectionCompleted(val section: SectionRef) : BookEvent
    data object BookCompleted : BookEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookViewModel(
    private val slug: String,
    private val books: BookRepository,
    private val progress: ProgressRepository,
) : ViewModel() {

    private val toc = viewModelScope.async { books.toc(slug) }

    val state: StateFlow<BookUiState> = combine(flow { emit(toc.await()) }, progress.observeBook(slug)) { toc, p ->
        BookUiState(loading = false, toc = toc, progress = p)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, BookUiState())

    private val selected = MutableStateFlow<String?>(null)
    private var shown: SectionContent? = null

    val section: StateFlow<SectionUiState> = selected.filterNotNull().transformLatest { key ->
        emit(SectionUiState(key, loading = true, content = shown))
        shown = books.section(key)
        emit(SectionUiState(key, loading = false, content = shown))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SectionUiState())

    private val attempts = MutableStateFlow<Map<String, QuizUiState>>(emptyMap())

    /**
     * Quiz cards of every section opened so far: attempts made now, falling back to what was stored earlier. Earlier
     * sections stay in the map so a section keeps its state while it animates out.
     */
    val quiz: StateFlow<Map<String, QuizUiState>> = combine(section, state, attempts) { section, book, attempts ->
        section.content?.let { content ->
            content.questions.associate { q ->
                val key = quizKey(content.ref.key, q)
                key to (attempts[key] ?: QuizUiState.restore(q, book.stored(content.ref.key, q)))
            }
        }.orEmpty()
    }
        .runningFold(emptyMap<String, QuizUiState>()) { seen, current -> seen + current }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    private val _expanded = MutableStateFlow<Set<String>>(emptySet())
    val expandedChapters: StateFlow<Set<String>> = _expanded.asStateFlow()

    private val _events = MutableSharedFlow<BookEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<BookEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            var previous: BookUiState? = null
            state.collect { current ->
                if (current.toc == null) return@collect
                val before = previous
                previous = current
                if (before == null) expandChapterOf(selected.value ?: current.resumeKey, current) else announce(before, current)
            }
        }
    }

    fun open(sectionKey: String) {
        if (selected.value == sectionKey) return
        selected.value = sectionKey
        expandChapterOf(sectionKey, state.value)
        viewModelScope.launch { progress.markVisited(slug, sectionKey) }
    }

    /** Called when the reader pane is left, so the next section does not start from this one's content. */
    fun close() {
        selected.value = null
        shown = null
    }

    fun toggleChapter(chapterSlug: String) =
        _expanded.update { if (chapterSlug in it) it - chapterSlug else it + chapterSlug }

    fun setAllExpanded(expanded: Boolean) {
        _expanded.value = if (expanded) state.value.toc?.chapters.orEmpty().mapTo(HashSet()) { it.slug } else emptySet()
    }

    fun toggle(sectionKey: String, question: Question, optionId: String) = attempt(sectionKey, question) { s ->
        if (s.locked) return@attempt s
        val selection = when {
            !question.multiple -> setOf(optionId)
            optionId in s.selection -> s.selection - optionId
            else -> s.selection + optionId
        }
        QuizUiState(selection)
    }

    /** Evaluates immediately and returns whether the answer was correct (used for feedback cues). */
    fun check(sectionKey: String, question: Question): Boolean {
        val current = quizState(sectionKey, question)
        val correct = QuizEvaluator.isCorrect(question, current.selection)
        attempt(sectionKey, question) {
            QuizUiState(it.selection, if (correct) QuizUiState.Result.Correct else QuizUiState.Result.Incorrect)
        }
        viewModelScope.launch {
            progress.recordAnswer(slug, sectionKey, question.id, current.selection.sorted(), correct)
        }
        return correct
    }

    fun retry(sectionKey: String, question: Question) = attempt(sectionKey, question) { QuizUiState() }

    fun reveal(sectionKey: String, question: Question) = attempt(sectionKey, question) { it.copy(revealed = true, restored = false) }

    private fun quizState(sectionKey: String, question: Question): QuizUiState =
        attempts.value[quizKey(sectionKey, question)] ?: QuizUiState.restore(question, state.value.stored(sectionKey, question))

    private inline fun attempt(sectionKey: String, question: Question, transform: (QuizUiState) -> QuizUiState) {
        val next = transform(quizState(sectionKey, question))
        attempts.update { it + (quizKey(sectionKey, question) to next) }
    }

    private fun BookUiState.stored(sectionKey: String, question: Question): QuestionProgress? =
        progress?.section(sectionKey)?.question(question.id)

    private fun expandChapterOf(sectionKey: String?, state: BookUiState) {
        sectionKey?.let(state::chapterOf)?.let { chapter -> _expanded.update { it + chapter } }
    }

    private fun announce(before: BookUiState, now: BookUiState) {
        val finished = now.toc?.sections.orEmpty().filter { now.isComplete(it) && !before.isComplete(it) }
        if (finished.isEmpty()) return
        if (now.fraction >= 1f) {
            _events.tryEmit(BookEvent.BookCompleted)
        } else {
            finished.singleOrNull { it.questionIds.isNotEmpty() }?.let { _events.tryEmit(BookEvent.SectionCompleted(it)) }
        }
    }

    companion object {
        fun quizKey(sectionKey: String, question: Question) = "$sectionKey#${question.id}"
    }
}
