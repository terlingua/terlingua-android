package io.github.terlingua.books.ui.reader

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.Question
import io.github.terlingua.books.domain.QuestionOption
import io.github.terlingua.books.feedback.FeedbackButton
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.FeedbackOutlinedButton
import io.github.terlingua.books.feedback.FeedbackTextButton
import io.github.terlingua.books.feedback.LocalFeedback
import io.github.terlingua.books.ui.book.QuizUiState
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.Pill
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.components.pressScale
import io.github.terlingua.books.ui.theme.LocalReaderColors
import io.github.terlingua.books.ui.theme.LocalReduceMotion
import io.github.terlingua.books.ui.theme.Tone
import kotlinx.coroutines.launch

private enum class Verdict { Correct, Incorrect, Revealed }

private val QuizUiState.verdict: Verdict?
    get() = when {
        result == QuizUiState.Result.Correct -> Verdict.Correct
        revealed -> Verdict.Revealed
        result == QuizUiState.Result.Incorrect -> Verdict.Incorrect
        else -> null
    }

@Composable
fun QuizCard(
    number: Int,
    question: Question,
    state: QuizUiState,
    solvedBefore: Boolean,
    onToggle: (String) -> Unit,
    onCheck: () -> Boolean,
    onRetry: () -> Unit,
    onReveal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val feedback = LocalFeedback.current
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }
    var review by remember(state.restored) { mutableStateOf(!state.restored) }

    fun toggle(option: QuestionOption) {
        if (state.locked) return
        feedback.perform(FeedbackEvent.Toggle)
        onToggle(option.id)
    }

    fun check() {
        val correct = onCheck()
        feedback.perform(if (correct) FeedbackEvent.Correct else FeedbackEvent.Incorrect)
        if (!correct && !reduceMotion) scope.launch { shake.shake() }
    }

    OutlinedCard(
        modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shake.value.dp.toPx() }
            .onKeyEvent { event ->
                val option = event.digit()?.let { question.options.getOrNull(it - 1) } ?: return@onKeyEvent false
                if (event.type == KeyEventType.KeyDown) toggle(option)
                true
            }
            .testTag("quiz-${question.id}"),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            QuizHeader(number, question, solvedBefore)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEachIndexed { index, option -> OptionRow(index, question, option, state) { toggle(option) } }
            }
            Column {
                AnimatedContent(
                    targetState = state.verdict,
                    transitionSpec = { ContentTransform(fadeIn(tween(180)), fadeOut(tween(120))) },
                    label = "verdict",
                ) { verdict -> verdict?.let { VerdictBanner(it, question.id) } }
                AnimatedVisibility(
                    visible = state.locked && question.explanation.isNotEmpty() && review,
                    enter = if (reduceMotion) fadeIn(tween(120)) else fadeIn() + expandVertically(),
                    exit = if (reduceMotion) fadeOut(tween(120)) else fadeOut() + shrinkVertically(),
                ) { Explanation(question, Modifier.padding(top = 12.dp)) }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    state.locked -> {
                        val solved = solvedBefore || state.result == QuizUiState.Result.Correct
                        FeedbackOutlinedButton(onClick = onRetry, modifier = Modifier.focusRing().testTag("retry-${question.id}")) {
                            Text(stringResource(if (solved) R.string.quiz_practice_again else R.string.quiz_try_again))
                        }
                        if (state.restored && question.explanation.isNotEmpty()) {
                            FeedbackTextButton(onClick = { review = !review }, modifier = Modifier.focusRing(), event = FeedbackEvent.Reveal) {
                                Text(stringResource(if (review) R.string.quiz_hide_explanation else R.string.quiz_show_explanation))
                            }
                        }
                    }
                    state.result == QuizUiState.Result.Incorrect -> {
                        FeedbackButton(onClick = onRetry, modifier = Modifier.focusRing()) { Text(stringResource(R.string.quiz_try_again)) }
                        FeedbackOutlinedButton(onClick = onReveal, modifier = Modifier.focusRing(), event = FeedbackEvent.Reveal) {
                            Text(stringResource(R.string.quiz_show_answer))
                        }
                    }
                    else -> {
                        // Check gives correct/incorrect cues instead of the generic tap cue.
                        Button(
                            onClick = ::check,
                            enabled = state.selection.isNotEmpty(),
                            modifier = Modifier.focusRing().testTag("check-${question.id}"),
                        ) { Text(stringResource(R.string.quiz_check)) }
                        FeedbackTextButton(onClick = onReveal, modifier = Modifier.focusRing(), event = FeedbackEvent.Reveal) {
                            Text(stringResource(R.string.quiz_show_answer))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizHeader(number: Int, question: Question, solved: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "$number",
            style = MaterialTheme.typography.titleSmall,
            color = scheme.onPrimaryContainer,
            modifier = Modifier.background(scheme.primaryContainer, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            InlineText(question.prompt, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(if (question.multiple) R.string.quiz_select_many else R.string.quiz_select_one),
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
        }
        if (solved) {
            val success = LocalReaderColors.current.success
            Pill(stringResource(R.string.quiz_solved_before), icon = AppIcons.Check, container = success.container, content = success.onContainer)
        }
    }
}

@Composable
private fun OptionRow(index: Int, question: Question, option: QuestionOption, state: QuizUiState, onToggle: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val success = LocalReaderColors.current.success
    val selected = option.id in state.selection
    val right = state.locked && option.correct
    val wrong = selected && !option.correct && state.verdict in setOf(Verdict.Incorrect, Verdict.Revealed)
    val colors = when {
        right -> Triple(success.container, success.accent, success.onContainer)
        wrong -> Triple(scheme.errorContainer, scheme.error, scheme.onErrorContainer)
        selected -> Triple(scheme.secondaryContainer, scheme.primary, scheme.onSecondaryContainer)
        else -> Triple(scheme.surfaceContainerLow, scheme.outlineVariant, scheme.onSurface)
    }
    val container by animateColorAsState(colors.first, label = "option container")
    val border by animateColorAsState(colors.second, label = "option border")
    val shape = RoundedCornerShape(14.dp)
    val interactions = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val interaction = if (question.multiple) {
        Modifier.toggleable(selected, interactions, indication, enabled = !state.locked, role = Role.Checkbox) { onToggle() }
    } else {
        Modifier.selectable(selected, interactions, indication, enabled = !state.locked, role = Role.RadioButton, onClick = onToggle)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactions)
            .focusRing(shape)
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .then(interaction)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("option-${question.id}-${option.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OptionBadge(index, active = selected || right, accent = colors.second)
        InlineText(option.text, Modifier.weight(1f), MaterialTheme.typography.bodyLarge, colors.third)
        if (question.multiple) {
            Checkbox(checked = selected, onCheckedChange = null, enabled = !state.locked)
        } else {
            RadioButton(selected = selected, onClick = null, enabled = !state.locked)
        }
    }
}

/** Decorative letter; hidden from accessibility services because the option text already identifies the choice. */
@Composable
private fun OptionBadge(index: Int, active: Boolean, accent: Color) {
    val scheme = MaterialTheme.colorScheme
    val background by animateColorAsState(if (active) accent else scheme.surfaceContainerHighest, label = "badge")
    Box(Modifier.size(28.dp).background(background, CircleShape).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Text(
            if (index < 26) ('A' + index).toString() else "${index + 1}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (active) scheme.surface else scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun VerdictBanner(verdict: Verdict, questionId: String) {
    val scheme = MaterialTheme.colorScheme
    val reader = LocalReaderColors.current
    val (text: Int, icon: ImageVector, tone) = when (verdict) {
        Verdict.Correct -> Triple(R.string.quiz_correct, AppIcons.Check, reader.success)
        Verdict.Incorrect -> Triple(R.string.quiz_incorrect, AppIcons.Warning, Tone(scheme.error, scheme.onError, scheme.errorContainer, scheme.onErrorContainer))
        Verdict.Revealed -> Triple(R.string.quiz_revealed, AppIcons.Tip, reader.info)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(tone.container)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
            .testTag("quiz-status-$questionId"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tone.accent, modifier = Modifier.size(22.dp))
        Text(stringResource(text), style = MaterialTheme.typography.titleSmall, color = tone.onContainer)
    }
}

@Composable
private fun Explanation(question: Question, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(scheme.surfaceContainerHigh).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(AppIcons.Tip, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.quiz_explanation), style = MaterialTheme.typography.titleSmall, color = scheme.primary)
        }
        BlocksColumn(question.explanation)
    }
}

private suspend fun Animatable<Float, *>.shake() {
    animateTo(
        targetValue = 0f,
        animationSpec = keyframes {
            durationMillis = 360
            -9f at 60
            8f at 120
            -6f at 180
            4f at 240
            -2f at 300
        },
    )
}

private val Digits = listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine)
private val PadDigits =
    listOf(Key.NumPad1, Key.NumPad2, Key.NumPad3, Key.NumPad4, Key.NumPad5, Key.NumPad6, Key.NumPad7, Key.NumPad8, Key.NumPad9)

private fun KeyEvent.digit(): Int? = maxOf(Digits.indexOf(key), PadDigits.indexOf(key)).takeIf { it >= 0 }?.plus(1)
