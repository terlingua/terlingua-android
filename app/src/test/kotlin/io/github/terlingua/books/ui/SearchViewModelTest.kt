package io.github.terlingua.books.ui

import io.github.terlingua.books.FakeBooks
import io.github.terlingua.books.FakeSettings
import io.github.terlingua.books.MainDispatcherRule
import io.github.terlingua.books.domain.SearchHit
import io.github.terlingua.books.ui.search.SearchViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    @Test
    fun debouncesTypingAndFiltersByKind() = runTest(main.dispatcher) {
        val books = FakeBooks()
        val vm = SearchViewModel(books, FakeSettings())
        vm.state.launchIn(backgroundScope)

        listOf("d", "da", "dapper").forEach(vm::onQueryChange)
        assertFalse(vm.state.value.searched)
        advanceTimeBy(250)
        assertEquals(listOf<Pair<String, SearchHit.Kind?>>("dapper" to null), books.searches)
        assertEquals("dapper", vm.state.value.query)
        assertTrue(vm.state.value.searched)

        vm.onKindChange(SearchHit.Kind.Chapter)
        assertEquals("dapper" to SearchHit.Kind.Chapter, books.searches.last())
        assertEquals(SearchHit.Kind.Chapter, vm.state.value.results.single().kind)
    }

    @Test
    fun remembersAndForgetsRecentSearches() = runTest(main.dispatcher) {
        val settings = FakeSettings()
        val vm = SearchViewModel(FakeBooks(), settings)
        listOf("blazor", "dapper").forEach {
            vm.onQueryChange(it)
            vm.remember()
        }
        assertEquals(listOf("dapper", "blazor"), settings.settings.value.recentSearches)
        vm.forget("dapper")
        assertEquals(listOf("blazor"), settings.settings.value.recentSearches)
        vm.forgetAll()
        assertTrue(settings.settings.value.recentSearches.isEmpty())
    }
}
