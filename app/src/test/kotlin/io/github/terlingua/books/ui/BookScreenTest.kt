package io.github.terlingua.books.ui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.terlingua.books.Demo
import io.github.terlingua.books.FakeBooks
import io.github.terlingua.books.FakeProgress
import io.github.terlingua.books.KeyboardModeRule
import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.ui.book.BookScreen
import io.github.terlingua.books.ui.book.BookViewModel
import io.github.terlingua.books.ui.theme.TerlinguaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class BookScreenTest {

    @get:Rule(order = 0) val keyboardMode = KeyboardModeRule()
    @get:Rule(order = 1) val compose = createComposeRule()

    private val progress = FakeProgress()

    private fun show(initialSection: String? = null) {
        val vm = BookViewModel("demo", FakeBooks(), progress)
        compose.setContent {
            TerlinguaTheme(ThemeMode.Light, reduceMotion = true) { BookScreen(vm, initialSection, {}, {}) }
        }
        compose.waitForIdle()
    }

    private fun reveal(list: String, tag: String) = compose.onNodeWithTag(list).performScrollToNode(hasTestTag(tag))

    @Test
    fun opensASectionFromTheContents() {
        show()
        if (compose.onAllNodesWithTag("section-${Demo.b.key}").fetchSemanticsNodes().isEmpty()) {
            reveal("toc", "chapter-one")
            compose.onNodeWithTag("chapter-one").performClick()
        }
        reveal("toc", "section-${Demo.b.key}")
        compose.onNodeWithTag("section-${Demo.b.key}").performClick()
        compose.onNodeWithTag("reader-${Demo.b.key}").assertIsDisplayed()
        assertEquals(Demo.b.key, progress.stored.value["demo"]?.lastSectionKey)
    }

    @Test
    fun solvingEveryQuestionOffersTheNextSection() {
        show(Demo.a.key)
        val reader = "reader-${Demo.a.key}"
        reveal(reader, "quiz-q1")
        listOf("q1" to listOf("b"), "q2" to listOf("a", "c")).forEach { (question, answers) ->
            answers.forEach { answer ->
                reveal(reader, "quiz-$question")
                compose.onNodeWithTag("option-$question-$answer").performClick()
            }
            compose.onNodeWithTag("check-$question").performClick()
        }
        reveal(reader, "section-complete")
        compose.onNodeWithTag("complete-next-section").performClick()
        compose.onNodeWithTag("reader-${Demo.b.key}").assertIsDisplayed()
        assertTrue(progress.stored.value.getValue("demo").section(Demo.a.key)!!.questions.all { it.answeredCorrectly })
    }

    @Test
    fun numberKeysPickAnOptionOfTheFocusedQuestion() {
        show(Demo.a.key)
        reveal("reader-${Demo.a.key}", "quiz-q1")
        compose.onNodeWithTag("option-q1-a").performSemanticsAction(SemanticsActions.RequestFocus)
        compose.onNodeWithTag("option-q1-a").performKeyInput { pressKey(Key.Two) }
        compose.onNodeWithTag("option-q1-b").assertIsSelected()
    }

    @Test
    fun arrowKeysMoveBetweenSections() {
        show(Demo.b.key)
        compose.onNodeWithTag("reader-${Demo.b.key}").performKeyInput { pressKey(Key.DirectionRight) }
        compose.onNodeWithTag("reader-${Demo.c.key}").assertIsDisplayed()
    }
}
