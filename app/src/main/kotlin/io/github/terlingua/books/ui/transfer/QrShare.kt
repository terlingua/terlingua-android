package io.github.terlingua.books.ui.transfer

import android.graphics.Bitmap
import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.BookProgress
import io.github.terlingua.books.domain.BookRepository
import io.github.terlingua.books.domain.ProgressCodec
import io.github.terlingua.books.domain.ProgressRepository
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.BackButton
import io.github.terlingua.books.ui.components.LoadingState
import io.github.terlingua.books.ui.components.MessageState
import io.github.terlingua.books.ui.components.Pill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

sealed interface QrShareUiState {
    data object Loading : QrShareUiState
    data object NoProgress : QrShareUiState
    data object TooLarge : QrShareUiState
    data class Ready(
        val title: String,
        val code: ImageBitmap,
        val sections: Int,
        val questions: Int,
        val payloadBytes: Int,
    ) : QrShareUiState
}

class QrShareViewModel(slug: String, progress: ProgressRepository, books: BookRepository) : ViewModel() {
    val state: StateFlow<QrShareUiState> = flow {
        val title = books.books().firstOrNull { it.slug == slug }?.title ?: slug
        emit(progress.exportBook(slug)?.let { ready(title, it) } ?: QrShareUiState.NoProgress)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QrShareUiState.Loading)

    private fun ready(title: String, book: BookProgress): QrShareUiState {
        val payload = ProgressCodec.encodeQr(book)
        return QrShareUiState.Ready(
            title = title,
            code = encode(payload) ?: return QrShareUiState.TooLarge,
            sections = book.sections.size,
            questions = book.sections.sumOf { it.questions.size },
            payloadBytes = payload.length,
        )
    }

    private fun encode(payload: String): ImageBitmap? {
        if (payload.length > ProgressCodec.QR_MAX_LENGTH) return null
        val matrix = try {
            QRCodeWriter().encode(
                payload,
                BarcodeFormat.QR_CODE,
                0,
                0,
                mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L, EncodeHintType.MARGIN to 2),
            )
        } catch (_: WriterException) {
            return null
        }
        val pixels = IntArray(matrix.width * matrix.height) { i ->
            if (matrix[i % matrix.width, i / matrix.width]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        }
        return Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888).asImageBitmap()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrShareScreen(viewModel: QrShareViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.qr_title)) }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        when (val s = state) {
            QrShareUiState.Loading -> LoadingState(Modifier.padding(padding))
            QrShareUiState.NoProgress -> MessageState(Icons.Filled.Info, stringResource(R.string.qr_no_progress), null, Modifier.padding(padding))
            QrShareUiState.TooLarge -> MessageState(Icons.Filled.Info, stringResource(R.string.qr_too_large), null, Modifier.padding(padding))
            is QrShareUiState.Ready -> {
                BoostBrightness()
                QrContent(s, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun QrContent(state: QrShareUiState.Ready, modifier: Modifier) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(state.title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(pluralStringResource(R.plurals.book_sections, state.sections, state.sections), icon = AppIcons.Section)
            Pill(pluralStringResource(R.plurals.qr_questions, state.questions, state.questions), icon = AppIcons.Quiz)
        }
        // A white quiet zone keeps the code scannable in dark themes.
        Surface(Modifier.widthIn(max = 520.dp).fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 4.dp) {
            Image(
                state.code,
                contentDescription = stringResource(R.string.qr_title),
                filterQuality = FilterQuality.None,
                modifier = Modifier.padding(16.dp).fillMaxWidth().aspectRatio(1f),
            )
        }
        Column(
            Modifier.widthIn(max = 520.dp).fillMaxWidth().testTag("qr-size"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LinearProgressIndicator(progress = { state.payloadBytes.toFloat() / ProgressCodec.QR_MAX_LENGTH }, modifier = Modifier.fillMaxWidth())
            Text(
                stringResource(R.string.qr_size, state.payloadBytes / BYTES_PER_KB, ProgressCodec.QR_MAX_LENGTH / BYTES_PER_KB),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(stringResource(R.string.qr_instructions), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
}

/** Raises this window's brightness while the code is on screen and restores the previous value afterwards. */
@Composable
private fun BoostBrightness() {
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(window) {
        val previous = window.attributes.screenBrightness
        window.brightness(1f)
        onDispose { window.brightness(previous) }
    }
}

private fun Window.brightness(value: Float) {
    attributes = attributes.apply { screenBrightness = value }
}

private const val BYTES_PER_KB = 1024f
