package io.github.terlingua.books.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.terlingua.books.domain.BookRepository
import io.github.terlingua.books.domain.SearchHit
import io.github.terlingua.books.domain.Settings
import io.github.terlingua.books.domain.SettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val kind: SearchHit.Kind? = null,
    val results: List<SearchHit> = emptyList(),
    val searched: Boolean = false,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(private val books: BookRepository, private val settings: SettingsRepository) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _kind = MutableStateFlow<SearchHit.Kind?>(null)
    val kind: StateFlow<SearchHit.Kind?> = _kind.asStateFlow()

    val recent: StateFlow<List<String>> = settings.settings
        .map { it.recentSearches }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val state: StateFlow<SearchUiState> = combine(_query.debounce { if (it.isBlank()) 0L else DEBOUNCE_MS }, _kind, ::Pair)
        .distinctUntilChanged()
        .mapLatest { (query, kind) ->
            if (query.isBlank()) {
                SearchUiState(query, kind)
            } else {
                SearchUiState(query, kind, runCatching { books.search(query, kind) }.getOrDefault(emptyList()), searched = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onKindChange(value: SearchHit.Kind?) {
        _kind.value = value
    }

    /** Remembers the current query once it led somewhere: a result was opened or the keyboard's search key pressed. */
    fun remember() = update { it.withRecentSearch(_query.value) }

    fun forget(query: String) = update { it.withoutRecentSearch(query) }

    fun forgetAll() = update { it.copy(recentSearches = emptyList()) }

    private fun update(transform: (Settings) -> Settings) {
        viewModelScope.launch { settings.update(transform) }
    }

    private companion object {
        const val DEBOUNCE_MS = 200L
    }
}
