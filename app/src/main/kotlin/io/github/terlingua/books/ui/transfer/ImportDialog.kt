package io.github.terlingua.books.ui.transfer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.BookDiff
import io.github.terlingua.books.domain.ImportMode
import io.github.terlingua.books.feedback.FeedbackButton
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.FeedbackTextButton
import io.github.terlingua.books.feedback.LocalFeedback
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.LocalCelebration
import io.github.terlingua.books.ui.components.Pill
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.theme.LocalReaderColors
import io.github.terlingua.books.ui.theme.Tone

@Composable
fun ImportDialog(state: ImportUiState, onConfirm: (ImportMode) -> Unit, onDismiss: () -> Unit) {
    when (state) {
        ImportUiState.Idle -> Unit
        is ImportUiState.Error -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.import_title)) },
            text = { Text(stringResource(R.string.import_error, state.message)) },
            confirmButton = { FeedbackTextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        )
        ImportUiState.Done -> {
            val feedback = LocalFeedback.current
            val celebration = LocalCelebration.current
            val message = stringResource(R.string.import_done)
            LaunchedEffect(Unit) {
                feedback.perform(FeedbackEvent.Success)
                celebration.celebrate(message)
                onDismiss()
            }
        }
        is ImportUiState.Preview -> {
            var confirmReplace by rememberSaveable(state) { mutableStateOf(false) }
            if (confirmReplace) {
                ReplaceDialog(state, onReplace = { onConfirm(ImportMode.Replace) }, onBack = { confirmReplace = false })
            } else {
                PreviewDialog(state, onMerge = { onConfirm(ImportMode.Merge) }, onReplace = { confirmReplace = true }, onDismiss)
            }
        }
    }
}

@Composable
private fun PreviewDialog(state: ImportUiState.Preview, onMerge: () -> Unit, onReplace: () -> Unit, onDismiss: () -> Unit) {
    val diffs = state.preview.mergeDiffs
    val unknown = diffs.count { it.bookSlug !in state.titles }
    AlertDialog(
        modifier = Modifier.testTag("import-dialog"),
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.import_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!state.preview.hasChanges) Text(stringResource(R.string.import_nothing_new))
                if (unknown > 0) {
                    Notice(pluralStringResource(R.plurals.import_unknown_warning, unknown, unknown), LocalReaderColors.current.warning)
                }
                diffs.forEach { BookChanges(it, state.titles[it.bookSlug]) }
                Text(stringResource(R.string.import_merge_explained), style = MaterialTheme.typography.bodySmall)
                FeedbackTextButton(onClick = onReplace, modifier = Modifier.focusRing().testTag("import-replace")) {
                    Text(stringResource(R.string.import_replace_instead), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            FeedbackButton(onClick = onMerge, modifier = Modifier.focusRing().testTag("import-merge")) {
                Text(stringResource(R.string.import_merge))
            }
        },
        dismissButton = {
            FeedbackTextButton(onClick = onDismiss, modifier = Modifier.focusRing()) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun ReplaceDialog(state: ImportUiState.Preview, onReplace: () -> Unit, onBack: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val lost = state.preview.replaceDiffs.filter { it.lostCorrectQuestions > 0 }
    AlertDialog(
        modifier = Modifier.testTag("import-replace-dialog"),
        onDismissRequest = onBack,
        icon = { Icon(AppIcons.Warning, contentDescription = null, tint = scheme.error) },
        title = { Text(stringResource(R.string.import_replace_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.import_replace_explained))
                lost.forEach { diff ->
                    Column {
                        Text(state.titles[diff.bookSlug] ?: diff.bookSlug, style = MaterialTheme.typography.titleSmall)
                        Text(
                            pluralStringResource(R.plurals.import_book_lost, diff.lostCorrectQuestions, diff.lostCorrectQuestions),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.error,
                        )
                    }
                }
            }
        },
        confirmButton = {
            FeedbackButton(
                onClick = onReplace,
                modifier = Modifier.focusRing().testTag("import-replace-confirm"),
                colors = ButtonDefaults.buttonColors(containerColor = scheme.error, contentColor = scheme.onError),
            ) { Text(stringResource(R.string.import_replace)) }
        },
        dismissButton = {
            FeedbackTextButton(onClick = onBack, modifier = Modifier.focusRing()) { Text(stringResource(R.string.import_keep)) }
        },
    )
}

@Composable
private fun BookChanges(diff: BookDiff, title: String?) {
    val reader = LocalReaderColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title ?: diff.bookSlug, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when {
                title == null -> TonePill(stringResource(R.string.import_unknown_book), reader.warning)
                diff.isNewBook -> TonePill(stringResource(R.string.import_new_book), reader.tip)
            }
            TonePill(stringResource(R.string.import_visited, diff.newlyVisitedSections), reader.info)
            TonePill(stringResource(R.string.import_correct, diff.newlyCorrectQuestions), reader.success)
            Pill(
                pluralStringResource(R.plurals.import_changes, diff.changedSelections, diff.changedSelections),
                container = MaterialTheme.colorScheme.surface,
            )
        }
    }
}

@Composable
private fun TonePill(text: String, tone: Tone) = Pill(text, container = tone.container, content = tone.onContainer)

@Composable
private fun Notice(text: String, tone: Tone) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = tone.container, contentColor = tone.onContainer) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(AppIcons.Warning, contentDescription = null, tint = tone.accent)
            Text(text, style = MaterialTheme.typography.bodySmall)
        }
    }
}
