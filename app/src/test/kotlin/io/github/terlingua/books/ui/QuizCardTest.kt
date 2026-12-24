package io.github.terlingua.books.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.terlingua.books.KeyboardModeRule
import io.github.terlingua.books.domain.Question
import io.github.terlingua.books.domain.QuestionProgress
import io.github.terlingua.books.domain.QuizEvaluator
import io.github.terlingua.books.domain.SectionRef
import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.feedback.Feedback
import io.github.terlingua.books.feedback.FeedbackChannel
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.LocalFeedback
import io.github.terlingua.books.question
import io.github.terlingua.books.ui.book.QuizUiState
import io.github.terlingua.books.ui.reader.QuizCard
import io.github.terlingua.books.ui.reader.SectionCompleteCard
import io.github.terlingua.books.ui.theme.TerlinguaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

private const val CORRECT = "Correct!"
private const val INCORRECT = "Not quite. Try again or reveal the answer."

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class QuizCardTest {

    @get:Rule(order = 0) val keyboardMode = KeyboardModeRule()
    @get:Rule(order = 1) val compose = createComposeRule()

    private val cues = mutableListOf<FeedbackEvent>()
    private val single = question("q1", "b", options = listOf("a", "b"))
    private val multiple = question("q2", "a", "c")

    private fun setUp(question: Question, initial: QuizUiState = QuizUiState(), solved: Boolean = false, reduceMotion: Boolean = false) {
        var state by mutableStateOf(initial)
        compose.setContent {
            TerlinguaTheme(ThemeMode.Light, reduceMotion) {
                CompositionLocalProvider(LocalFeedback provides Feedback(listOf(FeedbackChannel { cues += it }))) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        QuizCard(
                            number = 1,
                            question = question,
                            state = state,
                            solvedBefore = solved,
                            onToggle = { id ->
                                val selection = if (question.multiple) state.selection.let { if (id in it) it - id else it + id } else setOf(id)
                                state = QuizUiState(selection)
                            },
                            onCheck = {
                                val ok = QuizEvaluator.isCorrect(question, state.selection)
                                state = state.copy(result = if (ok) QuizUiState.Result.Correct else QuizUiState.Result.Incorrect)
                                ok
                            },
                            onRetry = { state = QuizUiState() },
                            onReveal = { state = state.copy(revealed = true, restored = false) },
                        )
                    }
                }
            }
        }
    }

    private fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()

    @Test
    fun singleAnswerFlowWithRetry() {
        setUp(single)
        compose.onNodeWithTag("check-q1").assertIsNotEnabled()
        tap("option-q1-a").assertIsSelected()
        compose.onNodeWithTag("check-q1").assertIsEnabled()
        tap("check-q1")
        compose.onNodeWithTag("quiz-status-q1").assertTextEquals(INCORRECT)

        compose.onNodeWithText("Try again").performScrollTo().performClick()
        tap("option-q1-b")
        tap("check-q1")
        compose.onNodeWithTag("quiz-status-q1").assertTextEquals(CORRECT)
        compose.onNodeWithText("Because q1.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("option-q1-a").assertIsNotEnabled()
        assertEquals(
            listOf(FeedbackEvent.Toggle, FeedbackEvent.Incorrect, FeedbackEvent.Tap, FeedbackEvent.Toggle, FeedbackEvent.Correct),
            cues,
        )
    }

    @Test
    fun showAnswerRevealsExplanation() {
        setUp(single, reduceMotion = true)
        compose.onNodeWithText("Show answer").performClick()
        compose.onNodeWithTag("quiz-status-q1").assertTextEquals("Answer revealed")
        compose.onNodeWithText("Because q1.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Try again").assertExists()
        assertEquals(listOf(FeedbackEvent.Reveal), cues)
    }

    @Test
    fun multipleAnswerNeedsEveryCorrectOption() {
        setUp(multiple)
        tap("option-q2-a")
        tap("check-q2")
        compose.onNodeWithTag("quiz-status-q2").assertTextEquals(INCORRECT)
        compose.onNodeWithText("Try again").performScrollTo().performClick()
        tap("option-q2-a")
        tap("option-q2-c")
        tap("check-q2")
        compose.onNodeWithTag("quiz-status-q2").assertTextEquals(CORRECT)
    }

    @Test
    fun restoredSolutionIsLockedReviewableAndPractisable() {
        val stored = QuestionProgress("q1", answeredCorrectly = true, lastSelection = listOf("b"), selectedAt = 1, updatedAt = 1)
        setUp(single, QuizUiState.restore(single, stored), solved = true)
        compose.onNodeWithTag("quiz-status-q1").assertTextEquals(CORRECT)
        compose.onNodeWithTag("option-q1-b").assertIsSelected().assertIsNotEnabled()
        compose.onAllNodesWithText("Because q1.").assertCountEquals(0)

        compose.onNodeWithText("Show explanation").performScrollTo().performClick()
        compose.onNodeWithText("Because q1.").performScrollTo().assertIsDisplayed()

        compose.onNodeWithText("Practice again").performScrollTo().performClick()
        compose.onNodeWithTag("option-q1-b").assertIsNotSelected().assertIsEnabled()
        compose.onNodeWithText("Solved").assertExists()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun numberKeysToggleOptionsWhileTheCardHasFocus() {
        setUp(multiple)
        compose.onNodeWithTag("option-q2-a").performSemanticsAction(SemanticsActions.RequestFocus)
        compose.onNodeWithTag("option-q2-a").performKeyInput {
            pressKey(Key.One)
            pressKey(Key.NumPad3)
            pressKey(Key.Nine)
        }
        tap("check-q2")
        compose.onNodeWithTag("quiz-status-q2").assertTextEquals(CORRECT)
    }

    @Test
    fun sectionCompleteCardLeadsToTheNextSection() {
        var opened: String? = null
        compose.setContent {
            TerlinguaTheme(ThemeMode.SolarizedDark) {
                SectionCompleteCard(2, SectionRef("demo/one/b", "Section B", 3, emptyList()), onNavigate = { opened = it })
            }
        }
        compose.onNodeWithText("Section complete!").assertIsDisplayed()
        compose.onNodeWithText("You solved all 2 questions.").assertIsDisplayed()
        compose.onNodeWithTag("complete-next-section").performClick()
        assertEquals("demo/one/b", opened)
    }
}
