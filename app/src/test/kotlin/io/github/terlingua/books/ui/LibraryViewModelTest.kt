package io.github.terlingua.books.ui

import io.github.terlingua.books.Demo
import io.github.terlingua.books.FakeBooks
import io.github.terlingua.books.FakeProgress
import io.github.terlingua.books.MainDispatcherRule
import io.github.terlingua.books.bookSummary
import io.github.terlingua.books.domain.BookProgress
import io.github.terlingua.books.domain.BookToc
import io.github.terlingua.books.domain.SectionProgress
import io.github.terlingua.books.ui.library.LibraryFilter
import io.github.terlingua.books.ui.library.LibraryItem
import io.github.terlingua.books.ui.library.LibrarySort
import io.github.terlingua.books.ui.library.LibraryViewModel
import io.github.terlingua.books.ui.library.arranged
import io.github.terlingua.books.ui.library.popularTags
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val items = listOf(
        LibraryItem(bookSummary("b", "beta", listOf("sql"), minutes = 30, updated = "2026-01-01"), progress = 0.4f, lastReadAt = 5),
        LibraryItem(bookSummary("a", "Alpha", listOf("dotnet", "sql"), minutes = 10, updated = "2026-06-01"), progress = 0f),
        LibraryItem(bookSummary("c", "Gamma", listOf("dotnet"), minutes = 20), progress = 1f, lastReadAt = 9),
        LibraryItem(bookSummary("d", "Delta", listOf("sql"), minutes = 40), progress = 0f, started = true, lastReadAt = 7),
    )

    private fun slugs(filter: LibraryFilter = LibraryFilter.All, sort: LibrarySort = LibrarySort.Title) =
        items.arranged(filter, sort).joinToString("") { it.book.slug }

    @Test
    fun filtersByStatusAndTag() {
        assertEquals("abdc", slugs())
        assertEquals("bd", slugs(LibraryFilter.InProgress))
        assertEquals("c", slugs(LibraryFilter.Completed))
        assertEquals("a", slugs(LibraryFilter.Unread))
        assertEquals("abd", slugs(LibraryFilter.Tag("sql")))
    }

    @Test
    fun sortsWithTitleAsTieBreaker() {
        assertEquals("cdba", slugs(sort = LibrarySort.RecentlyRead))
        assertEquals("cbad", slugs(sort = LibrarySort.Progress))
        assertEquals("acbd", slugs(sort = LibrarySort.ReadingTime))
        assertEquals("abdc", slugs(sort = LibrarySort.RecentlyUpdated))
    }

    @Test
    fun ranksTagsByUse() {
        assertEquals(listOf("sql", "dotnet"), items.popularTags())
        assertEquals(listOf("sql"), items.popularTags(limit = 1))
    }

    @Test
    fun buildsHeroAndStatsFromStoredProgress() = runTest(main.dispatcher) {
        val day = LocalDate.of(2026, 12, 23)
        val at = day.atTime(9, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        val progress = FakeProgress(
            BookProgress(bookSlug = "demo", lastSectionKey = Demo.b.key, updatedAt = at, sections = listOf(SectionProgress(Demo.b.key, at, at))),
        )
        val books = FakeBooks(Demo.toc, BookToc(bookSummary("empty", "Empty"), emptyList()))
        val vm = LibraryViewModel(books, progress, zone = { ZoneOffset.UTC }, today = { day })
        vm.state.launchIn(backgroundScope)

        val state = vm.state.value
        assertEquals(Demo.b, state.hero?.section)
        assertEquals("Demo Book", state.hero?.book?.title)
        assertEquals(1, state.stats.streakDays)
        assertEquals(listOf("demo", "empty"), state.visible.map { it.book.slug })

        vm.setFilter(LibraryFilter.Unread)
        assertEquals(listOf("empty"), vm.state.value.visible.map { it.book.slug })
    }

    @Test
    fun hasNoHeroBeforeReadingStarts() = runTest(main.dispatcher) {
        val vm = LibraryViewModel(FakeBooks(), FakeProgress())
        vm.state.launchIn(backgroundScope)
        assertNull(vm.state.value.hero)
        assertEquals(1, vm.state.value.visible.size)
    }
}
