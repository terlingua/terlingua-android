package io.github.terlingua.books.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.terlingua.books.domain.BookDiff
import io.github.terlingua.books.domain.ImportMode
import io.github.terlingua.books.domain.ImportPreview
import io.github.terlingua.books.domain.ProgressBackup
import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.ui.components.CelebrationOverlay
import io.github.terlingua.books.ui.components.CelebrationState
import io.github.terlingua.books.ui.components.LocalCelebration
import io.github.terlingua.books.ui.theme.TerlinguaTheme
import io.github.terlingua.books.ui.transfer.ImportDialog
import io.github.terlingua.books.ui.transfer.ImportUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class ImportDialogTest {

    @get:Rule val compose = createComposeRule()

    private val confirmed = mutableListOf<ImportMode>()
    private var state by mutableStateOf<ImportUiState>(preview())

    private fun preview(): ImportUiState.Preview {
        val known = BookDiff("demo", newlyVisitedSections = 3, newlyCorrectQuestions = 2, changedSelections = 1)
        val unknown = BookDiff("other", newlyVisitedSections = 1, newlyCorrectQuestions = 0, changedSelections = 0, isNewBook = true)
        return ImportUiState.Preview(
            ImportPreview(ProgressBackup(exportedAt = 1, books = emptyList()), listOf(known, unknown), listOf(known.copy(lostCorrectQuestions = 4), unknown)),
            titles = mapOf("demo" to "Demo Book"),
        )
    }

    private fun show() = compose.setContent {
        val celebration = CelebrationState()
        TerlinguaTheme(ThemeMode.Dark, reduceMotion = true) {
            CompositionLocalProvider(LocalCelebration provides celebration) {
                ImportDialog(state, onConfirm = { confirmed += it }, onDismiss = { state = ImportUiState.Idle })
                CelebrationOverlay(celebration)
            }
        }
    }

    @Test
    fun showsWhatWouldChangeAndMerges() {
        show()
        compose.onNodeWithText("+3 visited").assertIsDisplayed()
        compose.onNodeWithText("+2 correct").assertIsDisplayed()
        compose.onNodeWithText("1 change").assertIsDisplayed()
        compose.onNodeWithText("not in this build").assertIsDisplayed()
        compose.onNodeWithTag("import-merge").performClick()
        assertEquals(listOf(ImportMode.Merge), confirmed)
    }

    @Test
    fun replaceNeedsASecondConfirmation() {
        show()
        compose.onNodeWithTag("import-replace").performScrollTo().performClick()
        assertEquals(emptyList<ImportMode>(), confirmed)
        compose.onNodeWithText("4 correct answers would be lost").assertIsDisplayed()

        compose.onNodeWithText("Keep my progress").performClick()
        compose.onNodeWithTag("import-dialog").assertIsDisplayed()
        compose.onNodeWithTag("import-replace").performScrollTo().performClick()
        compose.onNodeWithTag("import-replace-confirm").performClick()
        assertEquals(listOf(ImportMode.Replace), confirmed)
    }

    @Test
    fun celebratesAFinishedImport() {
        state = ImportUiState.Done
        compose.mainClock.autoAdvance = false
        show()
        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithText("Progress imported.").assertIsDisplayed()
        assertEquals(ImportUiState.Idle, state)
        compose.mainClock.advanceTimeBy(3_000)
        compose.onAllNodesWithTag("celebration").assertCountEquals(0)
    }
}
