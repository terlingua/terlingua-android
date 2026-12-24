package io.github.terlingua.books.ui

import io.github.terlingua.books.Demo
import io.github.terlingua.books.FakeBooks
import io.github.terlingua.books.FakeProgress
import io.github.terlingua.books.MainDispatcherRule
import io.github.terlingua.books.domain.BookProgress
import io.github.terlingua.books.domain.QuestionProgress
import io.github.terlingua.books.domain.SectionProgress
import io.github.terlingua.books.ui.book.BookEvent
import io.github.terlingua.books.ui.book.BookViewModel
import io.github.terlingua.books.ui.book.QuizUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private fun stored(vararg questions: QuestionProgress, last: String? = Demo.a.key) = BookProgress(
        bookSlug = "demo",
        lastSectionKey = last,
        updatedAt = 10,
        sections = listOf(SectionProgress(Demo.a.key, firstVisitedAt = 5, updatedAt = 10, questions = questions.toList())),
    )

    private fun answer(id: String, correct: Boolean, vararg selection: String) = QuestionProgress(id, correct, selection.toList(), 9, 9)

    private fun TestScope.open(progress: FakeProgress, key: String? = Demo.a.key): BookViewModel {
        val vm = BookViewModel("demo", FakeBooks(), progress)
        vm.quiz.launchIn(backgroundScope)
        vm.section.launchIn(backgroundScope)
        key?.let(vm::open)
        return vm
    }

    private fun BookViewModel.card(question: String) = quiz.value.getValue("${Demo.a.key}#$question")

    @Test
    fun hydratesSolvedQuestionsFromStoredProgress() = runTest(main.dispatcher) {
        val vm = open(FakeProgress(stored(answer("q1", true, "b"))))
        val solved = vm.card("q1")
        assertEquals(setOf("b"), solved.selection)
        assertEquals(QuizUiState.Result.Correct, solved.result)
        assertTrue(solved.locked && solved.restored)
        assertTrue(vm.state.value.isSolved(Demo.a.key, "q1"))
        assertEquals(QuizUiState(), vm.card("q2"))
    }

    @Test
    fun solvedQuestionsShowTheSolvingAnswerAfterAFailedPractice() = runTest(main.dispatcher) {
        val vm = open(FakeProgress(stored(answer("q1", true, "c"))))
        assertEquals(setOf("b"), vm.card("q1").selection)
        assertEquals(QuizUiState.Result.Correct, vm.card("q1").result)
    }

    @Test
    fun unsolvedAttemptsKeepTheirLastSelectionUnlocked() = runTest(main.dispatcher) {
        val vm = open(FakeProgress(stored(answer("q2", false, "a", "removed"))))
        val card = vm.card("q2")
        assertEquals(setOf("a"), card.selection)
        assertEquals(QuizUiState.Result.None, card.result)
        assertFalse(card.locked)

        vm.toggle(Demo.a.key, Demo.q2, "c")
        assertEquals(setOf("a", "c"), vm.card("q2").selection)
        assertTrue(vm.check(Demo.a.key, Demo.q2))
    }

    @Test
    fun practisingAgainNeverClearsCompletion() = runTest(main.dispatcher) {
        val progress = FakeProgress(stored(answer("q1", true, "b")))
        val vm = open(progress)
        vm.retry(Demo.a.key, Demo.q1)
        assertEquals(QuizUiState(), vm.card("q1"))
        assertTrue("still solved while practising", vm.state.value.isSolved(Demo.a.key, "q1"))

        vm.toggle(Demo.a.key, Demo.q1, "a")
        assertFalse(vm.check(Demo.a.key, Demo.q1))
        assertEquals(QuizUiState.Result.Incorrect, vm.card("q1").result)
        val question = progress.stored.value.getValue("demo").section(Demo.a.key)!!.question("q1")!!
        assertTrue(question.answeredCorrectly)
        assertEquals(listOf("a"), question.lastSelection)
    }

    @Test
    fun lockedCardsIgnoreToggles() = runTest(main.dispatcher) {
        val vm = open(FakeProgress(stored(answer("q1", true, "b"))))
        vm.toggle(Demo.a.key, Demo.q1, "a")
        assertEquals(setOf("b"), vm.card("q1").selection)
    }

    @Test
    fun expandsTheResumeChapterAndFollowsOpenedSections() = runTest(main.dispatcher) {
        val vm = open(FakeProgress(stored()), key = null)
        assertEquals(setOf("one"), vm.expandedChapters.value)
        vm.open(Demo.c.key)
        assertEquals(setOf("one", "two"), vm.expandedChapters.value)
        vm.toggleChapter("one")
        assertEquals(setOf("two"), vm.expandedChapters.value)
        vm.setAllExpanded(true)
        assertEquals(setOf("one", "two"), vm.expandedChapters.value)
        vm.setAllExpanded(false)
        assertTrue(vm.expandedChapters.value.isEmpty())
    }

    @Test
    fun offersTheNextUnreadSection() = runTest(main.dispatcher) {
        val fresh = open(FakeProgress(), key = null).state.value
        assertEquals(Demo.a.key, fresh.resumeKey)
        assertNull(fresh.nextUnread)

        val reading = open(FakeProgress(stored()), key = null).state.value
        assertEquals(Demo.a.key, reading.resumeKey)
        assertEquals(Demo.b, reading.nextUnread)
        assertEquals(Demo.b, reading.neighbour(Demo.a.key, 1))
        assertNull(reading.neighbour(Demo.a.key, -1))
    }

    @Test
    fun announcesSectionThenBookCompletionOnce() = runTest(main.dispatcher) {
        val vm = open(FakeProgress(stored(answer("q1", true, "b"))))
        val events = mutableListOf<BookEvent>()
        vm.events.onEach { events += it }.launchIn(backgroundScope)

        listOf("a", "c").forEach { vm.toggle(Demo.a.key, Demo.q2, it) }
        assertTrue(vm.check(Demo.a.key, Demo.q2))
        assertEquals(listOf<BookEvent>(BookEvent.SectionCompleted(Demo.a)), events)

        vm.open(Demo.b.key)
        assertEquals("reading-only sections finish quietly", 1, events.size)
        vm.open(Demo.c.key)
        assertEquals(BookEvent.BookCompleted, events.last())
        vm.open(Demo.a.key)
        assertEquals(2, events.size)
    }

    @Test
    fun leavingTheReaderForgetsThePreviousSection() = runTest(main.dispatcher) {
        val vm = open(FakeProgress())
        assertEquals(Demo.a.key, vm.section.value.content?.ref?.key)
        vm.close()
        vm.open(Demo.c.key)
        assertEquals(Demo.c.key, vm.section.value.content?.ref?.key)
        assertFalse(vm.section.value.loading)
    }
}
