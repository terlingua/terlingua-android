package io.github.terlingua.books.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.terlingua.books.bookSummary
import io.github.terlingua.books.domain.SectionRef
import io.github.terlingua.books.domain.StudyStats
import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.ui.library.ContinueCard
import io.github.terlingua.books.ui.library.LibraryFilter
import io.github.terlingua.books.ui.library.LibraryItem
import io.github.terlingua.books.ui.library.LibraryScreen
import io.github.terlingua.books.ui.library.LibrarySort
import io.github.terlingua.books.ui.library.LibraryUiState
import io.github.terlingua.books.ui.theme.TerlinguaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class LibraryScreenTest {

    @get:Rule val compose = createComposeRule()

    private val book = bookSummary("sample-book", "Sample Book", tags = listOf("kotlin"))
    private val finished = bookSummary("finished-book", "A Finished Book With a Title Long Enough to Wrap Onto a Second Line")

    private fun show(initial: LibraryUiState, onOpen: (String) -> Unit = {}, onContinue: (String, String) -> Unit = { _, _ -> }) {
        var state by mutableStateOf(initial)
        compose.setContent {
            TerlinguaTheme(ThemeMode.HighContrast, reduceMotion = true) {
                LibraryScreen(
                    state = state,
                    onOpenBook = onOpen,
                    onSearch = {},
                    onSettings = {},
                    onContinue = onContinue,
                    onFilter = { state = state.copy(filter = it) },
                    onSort = { state = state.copy(sort = it) },
                )
            }
        }
    }

    private fun scrollTo(tag: String) = compose.onNodeWithTag("library-grid").performScrollToNode(hasTestTag(tag))

    @Test
    fun showsHelpfulEmptyState() {
        show(LibraryUiState(loading = false))
        compose.onNodeWithTag("library-empty").assertIsDisplayed()
        compose.onNodeWithText("No books yet").assertIsDisplayed()
    }

    @Test
    fun listsBooksWithProgressAndOpensThem() {
        var opened: String? = null
        show(LibraryUiState(loading = false, items = listOf(LibraryItem(book, 0.5f))), onOpen = { opened = it })
        compose.onNodeWithText("Sample Book").assertIsDisplayed()
        compose.onNodeWithText("Sample Author").assertIsDisplayed()
        compose.onNodeWithText("50% complete").assertIsDisplayed()
        compose.onNodeWithTag("book-sample-book").performClick()
        assertEquals("sample-book", opened)
    }

    @Test
    fun heroContinuesTheLastSection() {
        var target: Pair<String, String>? = null
        val hero = ContinueCard(book, SectionRef("sample-book/a/b", "Last Section", 3, emptyList()), 0.5f)
        show(
            LibraryUiState(loading = false, items = listOf(LibraryItem(book, 0.5f)), hero = hero, stats = StudyStats(booksStarted = 1, streakDays = 3)),
            onContinue = { slug, section -> target = slug to section },
        )
        compose.onNodeWithTag("continue-card").assertIsDisplayed()
        compose.onNodeWithText("Last Section").assertIsDisplayed()
        compose.onNodeWithText("day streak").assertIsDisplayed()
        compose.onNodeWithTag("continue-reading").performClick()
        assertEquals("sample-book" to "sample-book/a/b", target)
    }

    @Test
    fun hidesHeroAndStatsBeforeReadingStarts() {
        show(LibraryUiState(loading = false, items = listOf(LibraryItem(book, 0f))))
        compose.onAllNodesWithTag("continue-card").assertCountEquals(0)
        compose.onAllNodesWithTag("study-stats").assertCountEquals(0)
    }

    @Test
    fun filtersAndRecoversFromAnEmptyFilter() {
        show(LibraryUiState(loading = false, items = listOf(LibraryItem(book, 0.5f), LibraryItem(finished, 1f)), sort = LibrarySort.Title))
        compose.onNodeWithTag("filter-completed").performClick().assertIsSelected()
        compose.onAllNodesWithTag("book-sample-book").assertCountEquals(0)
        compose.onNodeWithTag("book-finished-book").assertIsDisplayed()

        compose.onNodeWithTag("filter-unread").performClick()
        compose.onNodeWithTag("library-no-matches").assertIsDisplayed()
        compose.onNodeWithText("Show all books").performClick()
        compose.onNodeWithTag("filter-all").assertIsSelected()
        scrollTo("book-sample-book")
    }

    @Test
    fun changesTheSortOrder() {
        show(LibraryUiState(loading = false, items = listOf(LibraryItem(book, 0.5f)), filter = LibraryFilter.All))
        compose.onNodeWithTag("sort-menu").performClick()
        compose.onNodeWithTag("sort-Title").performClick()
        compose.onNodeWithText("Title").assertIsDisplayed()
    }

    @Test
    fun cardsKeepTheSameHeightWhateverTheirContent() {
        show(LibraryUiState(loading = false, items = listOf(LibraryItem(book, 0.5f), LibraryItem(finished, 1f)), sort = LibrarySort.Title))
        scrollTo("book-finished-book")
        val height = compose.onNodeWithTag("book-finished-book").getUnclippedBoundsInRoot().height
        scrollTo("book-sample-book")
        compose.onNodeWithTag("book-sample-book").assertHeightIsEqualTo(height)
    }
}
