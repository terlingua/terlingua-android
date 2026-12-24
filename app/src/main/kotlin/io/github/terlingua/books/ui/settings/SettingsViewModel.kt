package io.github.terlingua.books.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.terlingua.books.data.ProgressFiles
import io.github.terlingua.books.domain.BookRepository
import io.github.terlingua.books.domain.BookSummary
import io.github.terlingua.books.domain.ProgressCodec
import io.github.terlingua.books.domain.ProgressRepository
import io.github.terlingua.books.domain.Settings
import io.github.terlingua.books.domain.SettingsRepository
import io.github.terlingua.books.domain.StudyStats
import io.github.terlingua.books.domain.StudyStatsCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

sealed interface SettingsMessage {
    data object Exported : SettingsMessage
    data class Failed(val reason: String) : SettingsMessage
}

/** What the bundled library holds and how much of it has been studied on this device. */
data class LibraryOverview(
    val books: List<BookSummary> = emptyList(),
    val withProgress: List<BookSummary> = emptyList(),
    val stats: StudyStats = StudyStats(),
) {
    val sectionCount: Int get() = books.sumOf { it.sectionCount }
    val questionCount: Int get() = books.sumOf { it.questionCount }
}

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progress: ProgressRepository,
    private val files: ProgressFiles,
    private val incomingImports: MutableStateFlow<String?>,
    books: BookRepository,
) : ViewModel() {

    val settings: StateFlow<Settings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())

    val overview: StateFlow<LibraryOverview> =
        combine(flow { emit(books.books() to books.sectionsByBook()) }, progress.observeAll()) { (list, sections), stored ->
            val zone = ZoneId.systemDefault()
            LibraryOverview(
                books = list,
                withProgress = list.filter { stored[it.slug]?.isStarted == true },
                stats = StudyStatsCalculator.stats(sections, stored, LocalDate.now(zone), zone),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryOverview())

    private val _message = MutableStateFlow<SettingsMessage?>(null)
    val message: StateFlow<SettingsMessage?> = _message.asStateFlow()

    fun suggestedFileName(): String = files.suggestedName()

    fun update(transform: (Settings) -> Settings) = launch { settingsRepository.update(transform) }

    fun exportTo(uri: Uri) = launch {
        runCatching { files.write(uri, ProgressCodec.encode(progress.exportAll())) }
            .onSuccess { _message.value = SettingsMessage.Exported }
            .onFailure { _message.value = SettingsMessage.Failed(it.message ?: it::class.simpleName.orEmpty()) }
    }

    suspend fun shareableUri(): Uri = files.shareableUri(ProgressCodec.encode(progress.exportAll()))

    fun importFrom(uri: Uri) = launch {
        runCatching { files.read(uri) }
            .onSuccess { incomingImports.value = it }
            .onFailure { _message.value = SettingsMessage.Failed(it.message ?: it::class.simpleName.orEmpty()) }
    }

    fun consumeMessage() {
        _message.value = null
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
