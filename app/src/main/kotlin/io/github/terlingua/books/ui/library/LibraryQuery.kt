package io.github.terlingua.books.ui.library

sealed interface LibraryFilter {
    data object All : LibraryFilter
    data object InProgress : LibraryFilter
    data object Completed : LibraryFilter
    data object Unread : LibraryFilter
    data class Tag(val name: String) : LibraryFilter

    fun matches(item: LibraryItem): Boolean = when (this) {
        All -> true
        InProgress -> item.started && !item.completed
        Completed -> item.completed
        Unread -> !item.started
        is Tag -> name in item.book.tags
    }
}

/** Kept outside [LibraryFilter]: a companion would be initialised before the objects it lists. */
internal val StatusFilters: List<LibraryFilter> =
    listOf(LibraryFilter.All, LibraryFilter.InProgress, LibraryFilter.Completed, LibraryFilter.Unread)

enum class LibrarySort(internal val order: Comparator<LibraryItem>) {
    RecentlyRead(compareByDescending { it.lastReadAt }),
    Title(compareBy { 0 }),
    Progress(compareByDescending { it.progress }),
    ReadingTime(compareBy { it.book.readingMinutes }),
    RecentlyUpdated(compareByDescending { it.book.updated ?: it.book.published.orEmpty() }),
}

private val byTitle = compareBy(String.CASE_INSENSITIVE_ORDER) { item: LibraryItem -> item.book.title }

fun List<LibraryItem>.arranged(filter: LibraryFilter, sort: LibrarySort): List<LibraryItem> =
    filter(filter::matches).sortedWith(sort.order.then(byTitle))

fun List<LibraryItem>.popularTags(limit: Int = 8): List<String> =
    flatMap { it.book.tags }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .take(limit)
        .map { it.key }
