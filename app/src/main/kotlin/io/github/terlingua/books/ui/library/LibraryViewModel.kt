package io.github.terlingua.books.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.terlingua.books.domain.BookProgress
import io.github.terlingua.books.domain.BookRepository
import io.github.terlingua.books.domain.BookSummary
import io.github.terlingua.books.domain.Completion
import io.github.terlingua.books.domain.ProgressRepository
import io.github.terlingua.books.domain.SectionRef
import io.github.terlingua.books.domain.StudyStats
import io.github.terlingua.books.domain.StudyStatsCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId

data class LibraryItem(val book: BookSummary, val progress: Float, val started: Boolean = progress > 0f, val lastReadAt: Long = 0) {
    val completed: Boolean get() = progress >= 1f
}

data class ContinueCard(val book: BookSummary, val section: SectionRef, val progress: Float)

data class LibraryUiState(
    val loading: Boolean = true,
    val items: List<LibraryItem> = emptyList(),
    val error: String? = null,
    val hero: ContinueCard? = null,
    val stats: StudyStats = StudyStats(),
    val tags: List<String> = emptyList(),
    val filter: LibraryFilter = LibraryFilter.All,
    val sort: LibrarySort = LibrarySort.RecentlyRead,
) {
    val visible: List<LibraryItem> = items.arranged(filter, sort)
}

class LibraryViewModel(
    books: BookRepository,
    progress: ProgressRepository,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
    private val today: (ZoneId) -> LocalDate = LocalDate::now,
) : ViewModel() {
    private val filter = MutableStateFlow<LibraryFilter>(LibraryFilter.All)
    private val sort = MutableStateFlow(LibrarySort.RecentlyRead)

    val state: StateFlow<LibraryUiState> = combine(
        flow { emit(books.books() to books.sectionsByBook()) },
        progress.observeAll(),
        filter,
        sort,
    ) { (list, sections), stored, filter, sort -> library(list, sections, stored).copy(filter = filter, sort = sort) }
        .catch { emit(LibraryUiState(loading = false, error = it.message ?: it::class.simpleName)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun setFilter(value: LibraryFilter) {
        filter.value = value
    }

    fun setSort(value: LibrarySort) {
        sort.value = value
    }

    private fun library(
        list: List<BookSummary>,
        sections: Map<String, List<SectionRef>>,
        stored: Map<String, BookProgress>,
    ): LibraryUiState {
        val items = list.map { book ->
            val progress = stored[book.slug]
            LibraryItem(
                book = book,
                progress = Completion.fraction(sections[book.slug].orEmpty(), progress),
                started = progress?.isStarted == true,
                lastReadAt = progress?.updatedAt ?: 0,
            )
        }
        val zone = zone()
        return LibraryUiState(
            loading = false,
            items = items,
            hero = StudyStatsCalculator.continueReading(sections, stored)?.let { next ->
                list.firstOrNull { it.slug == next.bookSlug }?.let { ContinueCard(it, next.section, next.fraction) }
            },
            stats = StudyStatsCalculator.stats(sections, stored, today(zone), zone),
            tags = items.popularTags(),
        )
    }
}
