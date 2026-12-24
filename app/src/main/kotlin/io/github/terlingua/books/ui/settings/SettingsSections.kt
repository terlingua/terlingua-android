package io.github.terlingua.books.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.LineSpacing
import io.github.terlingua.books.domain.ReaderFont
import io.github.terlingua.books.domain.Settings
import io.github.terlingua.books.domain.StudyStats
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.LocalFeedback
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.Pill
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.theme.ReadingTheme
import io.github.terlingua.books.ui.theme.readingStyle
import kotlin.math.roundToInt

private const val FONT_STEPS = 10

@Composable
internal fun SettingsCard(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            }
            content()
        }
    }
}

@Composable
internal fun AppearanceCard(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) {
    val feedback = LocalFeedback.current
    SettingsCard(stringResource(R.string.settings_appearance), AppIcons.Palette) {
        ThemeSwatches(settings.theme, { mode -> onChange { it.copy(theme = mode) } }, MaterialTheme.colorScheme.surfaceContainerLow)

        val slider = rememberSliderState(settings.fontScale, FONT_STEPS, Settings.MIN_FONT_SCALE..Settings.MAX_FONT_SCALE)
        LaunchedEffect(settings.fontScale) { slider.value = settings.fontScale }
        val percent = (slider.value * 100).roundToInt()
        ReadingPreview(settings.copy(fontScale = slider.value))

        Label(stringResource(R.string.settings_font_size), stringResource(R.string.percent, percent))
        val sizeLabel = stringResource(R.string.settings_font_size)
        val sizeValue = stringResource(R.string.percent, percent)
        Slider(
            state = slider,
            onValueChange = { slider.value = it },
            onValueChangeFinished = {
                feedback.perform(FeedbackEvent.Toggle)
                val scale = (slider.value * 100).roundToInt() / 100f
                onChange { it.copy(fontScale = scale) }
            },
            modifier = Modifier.testTag("font-size").semantics {
                contentDescription = sizeLabel
                stateDescription = sizeValue
            },
        )
        Label(stringResource(R.string.settings_font))
        Choices(ReaderFont.entries, settings.readerFont, "font", { font -> onChange { it.copy(readerFont = font) } }) { font ->
            Text(
                stringResource(if (font == ReaderFont.Sans) R.string.font_sans else R.string.font_serif),
                fontFamily = if (font == ReaderFont.Sans) FontFamily.SansSerif else FontFamily.Serif,
            )
        }
        Label(stringResource(R.string.settings_line_spacing))
        Choices(LineSpacing.entries, settings.lineSpacing, "spacing", { spacing -> onChange { it.copy(lineSpacing = spacing) } }) { spacing ->
            Text(stringResource(spacing.label()), maxLines = 1)
        }
        SwitchRow(
            stringResource(R.string.settings_reduce_motion),
            stringResource(R.string.settings_reduce_motion_summary),
            settings.reduceMotion,
            Modifier.testTag("reduce-motion"),
        ) { on -> onChange { it.copy(reduceMotion = on) } }
    }
}

@Composable
private fun ReadingPreview(settings: Settings) {
    Surface(
        Modifier.fillMaxWidth().testTag("reading-preview"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        ReadingTheme(settings.readingStyle) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.settings_preview_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.settings_preview_body), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun Label(text: String, value: String? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text, style = MaterialTheme.typography.labelLarge)
        value?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun <T : Enum<T>> Choices(options: List<T>, selected: T, tag: String, onSelect: (T) -> Unit, label: @Composable (T) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = rememberFeedbackClick(FeedbackEvent.Toggle) { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                modifier = Modifier.testTag("$tag-${option.name}"),
                icon = {},
                label = { label(option) },
            )
        }
    }
}

@Composable
internal fun FeedbackCard(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) {
    val feedback = LocalFeedback.current
    SettingsCard(stringResource(R.string.settings_feedback), AppIcons.Volume) {
        SwitchRow(
            stringResource(R.string.settings_sound),
            stringResource(R.string.settings_sound_summary),
            settings.sound,
            Modifier.testTag("sound"),
        ) { on -> onChange { it.copy(sound = on) } }
        SwitchRow(
            stringResource(R.string.settings_haptics),
            stringResource(R.string.settings_haptics_summary),
            settings.haptics,
            Modifier.testTag("haptics"),
        ) { on -> onChange { it.copy(haptics = on) } }
        Label(stringResource(R.string.settings_preview_cues))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                FeedbackEvent.Tap to R.string.cue_tap,
                FeedbackEvent.Correct to R.string.cue_correct,
                FeedbackEvent.Incorrect to R.string.cue_incorrect,
                FeedbackEvent.SectionComplete to R.string.cue_celebrate,
            ).forEach { (event, label) ->
                AssistChip(
                    onClick = { feedback.perform(event) },
                    label = { Text(stringResource(label)) },
                    enabled = settings.sound || settings.haptics,
                    modifier = Modifier.focusRing(MaterialTheme.shapes.small).testTag("cue-${event.name}"),
                )
            }
        }
    }
}

@Composable
internal fun ProgressSummary(stats: StudyStats) {
    if (stats.isEmpty) {
        Text(stringResource(R.string.settings_no_progress), style = MaterialTheme.typography.bodyMedium)
        return
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("progress-summary"),
    ) {
        Pill(pluralStringResource(R.plurals.summary_books, stats.booksStarted, stats.booksStarted), icon = AppIcons.Book)
        Pill(pluralStringResource(R.plurals.summary_sections, stats.sectionsCompleted, stats.sectionsCompleted), icon = AppIcons.Section)
        Pill(pluralStringResource(R.plurals.summary_questions, stats.questionsSolved, stats.questionsSolved), icon = AppIcons.Quiz)
    }
}

@Composable
internal fun LibraryCounts(overview: LibraryOverview) {
    val books = overview.books.size
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("library-counts"),
    ) {
        Pill(pluralStringResource(R.plurals.library_count, books, books), icon = AppIcons.Book)
        Pill(pluralStringResource(R.plurals.book_sections, overview.sectionCount, overview.sectionCount), icon = AppIcons.Section)
        Pill(pluralStringResource(R.plurals.library_questions, overview.questionCount, overview.questionCount), icon = AppIcons.Quiz)
    }
}

@Composable
private fun SwitchRow(title: String, summary: String, checked: Boolean, modifier: Modifier, onChange: (Boolean) -> Unit) {
    val feedback = LocalFeedback.current
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .focusRing(shape)
            .clip(shape)
            .toggleable(value = checked, role = Role.Switch) {
                feedback.perform(FeedbackEvent.Toggle)
                onChange(it)
            }
            .padding(vertical = 8.dp)
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RowText(title, summary, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
internal fun ActionRow(icon: ImageVector, title: String, summary: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .focusRing(shape)
            .clip(shape)
            .clickable(role = Role.Button, onClick = rememberFeedbackClick(onClick = onClick))
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = scheme.onSecondaryContainer,
            modifier = Modifier.background(scheme.secondaryContainer, RoundedCornerShape(12.dp)).padding(10.dp).size(20.dp),
        )
        RowText(title, summary, Modifier.weight(1f))
    }
}

@Composable
private fun RowText(title: String, summary: String, modifier: Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun LineSpacing.label(): Int = when (this) {
    LineSpacing.Compact -> R.string.spacing_compact
    LineSpacing.Comfortable -> R.string.spacing_comfortable
    LineSpacing.Airy -> R.string.spacing_airy
}
