package io.github.terlingua.books.ui.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.BookSummary
import io.github.terlingua.books.domain.ProgressBackup
import io.github.terlingua.books.feedback.FeedbackTextButton
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.BackButton
import io.github.terlingua.books.ui.components.focusRing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onShowQr: (String) -> Unit,
    onScanQr: () -> Unit,
    onAbout: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val overview by viewModel.overview.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var pickBook by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(ProgressBackup.MIME_TYPE)) { uri ->
        uri?.let(viewModel::exportTo)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::importFrom)
    }

    val exported = stringResource(R.string.export_done)
    val noReceiver = stringResource(R.string.share_no_receiver)
    val chooserTitle = stringResource(R.string.share_chooser)
    LaunchedEffect(message) {
        when (val m = message) {
            SettingsMessage.Exported -> snackbar.showSnackbar(exported)
            is SettingsMessage.Failed -> snackbar.showSnackbar(context.resources.getString(R.string.export_failed, m.reason))
            null -> Unit
        }
        if (message != null) viewModel.consumeMessage()
    }
    val share: () -> Unit = {
        scope.launch {
            val send = Intent(Intent.ACTION_SEND)
                .setType(ProgressBackup.MIME_TYPE)
                .putExtra(Intent.EXTRA_STREAM, viewModel.shareableUri())
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            try {
                context.startActivity(Intent.createChooser(send, chooserTitle))
            } catch (_: ActivityNotFoundException) {
                snackbar.showSnackbar(noReceiver)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings)) }, navigationIcon = { BackButton(onBack) }) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).testTag("settings"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            card("appearance") { AppearanceCard(settings, viewModel::update) }
            card("feedback") { FeedbackCard(settings, viewModel::update) }
            card("progress") {
                SettingsCard(stringResource(R.string.settings_progress), AppIcons.Save) {
                    ProgressSummary(overview.stats)
                    ActionRow(AppIcons.Save, stringResource(R.string.settings_export), stringResource(R.string.settings_export_summary)) {
                        exportLauncher.launch(viewModel.suggestedFileName())
                    }
                    ActionRow(Icons.Filled.Share, stringResource(R.string.settings_share), stringResource(R.string.settings_share_summary), share)
                    ActionRow(AppIcons.Import, stringResource(R.string.settings_import), stringResource(R.string.settings_import_summary)) {
                        importLauncher.launch(arrayOf(ProgressBackup.MIME_TYPE, "application/octet-stream", "text/plain", "*/*"))
                    }
                    ActionRow(AppIcons.QrCode, stringResource(R.string.settings_qr_show), stringResource(R.string.settings_qr_summary)) { pickBook = true }
                    ActionRow(AppIcons.Scan, stringResource(R.string.settings_qr_scan), stringResource(R.string.settings_qr_summary), onScanQr)
                }
            }
            card("about") {
                SettingsCard(stringResource(R.string.about), AppIcons.Note) {
                    LibraryCounts(overview)
                    ActionRow(AppIcons.Section, stringResource(R.string.settings_licenses), stringResource(R.string.about_privacy), onAbout)
                }
            }
        }
    }

    if (pickBook) {
        BookPicker(overview.withProgress, onDismiss = { pickBook = false }) {
            pickBook = false
            onShowQr(it)
        }
    }
}

private fun LazyListScope.card(key: String, content: @Composable () -> Unit) =
    item(key = key) { Box(Modifier.widthIn(max = 720.dp)) { content() } }

@Composable
private fun BookPicker(books: List<BookSummary>, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_pick_book)) },
        text = {
            if (books.isEmpty()) {
                Text(stringResource(R.string.settings_no_progress))
            } else {
                LazyColumn {
                    items(books, key = { it.slug }) { book ->
                        Text(
                            book.title,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRing()
                                .clickable(onClick = rememberFeedbackClick { onPick(book.slug) })
                                .padding(horizontal = 8.dp, vertical = 14.dp),
                        )
                    }
                }
            }
        },
        confirmButton = { FeedbackTextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
