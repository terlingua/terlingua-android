package io.github.terlingua.books.ui.reader

import android.content.ClipData
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.Block
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.FeedbackTextButton
import io.github.terlingua.books.feedback.LocalFeedback
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.components.horizontalFade
import io.github.terlingua.books.ui.theme.CodeColors
import io.github.terlingua.books.ui.theme.LocalCodeColors
import io.github.terlingua.books.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val COPIED_MS = 2_000L

@Composable
internal fun CodeBlock(block: Block.Code, modifier: Modifier = Modifier) {
    val colors = LocalCodeColors.current
    var wrap by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val text = remember(block, colors) {
        buildAnnotatedString {
            block.tokens.forEach { t ->
                withStyle(SpanStyle(color = colors.forKind(t.k), fontStyle = if (t.k == "com") FontStyle.Italic else null)) { append(t.v) }
            }
        }
    }
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = colors.background, contentColor = colors.plain) {
        Column {
            DisableSelection { CodeHeader(block, colors, wrap, onWrap = { wrap = it }) }
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, lineHeight = 1.5.em),
                softWrap = wrap,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (wrap) Modifier else Modifier.horizontalFade(scroll, colors.background).horizontalScroll(scroll))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun CodeHeader(block: Block.Code, colors: CodeColors, wrap: Boolean, onWrap: (Boolean) -> Unit) {
    val feedback = LocalFeedback.current
    Row(
        Modifier.fillMaxWidth().background(lerp(colors.background, colors.plain, 0.07f)).padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            block.lang.ifEmpty { stringResource(R.string.code_plain_text) },
            style = MaterialTheme.typography.labelMedium,
            color = colors.plain,
            modifier = Modifier.background(lerp(colors.background, colors.plain, 0.16f), CircleShape).padding(horizontal = 10.dp, vertical = 3.dp),
        )
        Spacer(Modifier.weight(1f))
        OutlinedIconToggleButton(
            checked = wrap,
            onCheckedChange = {
                feedback.perform(FeedbackEvent.Toggle)
                onWrap(it)
            },
            modifier = Modifier.focusRing(CircleShape).size(40.dp).testTag("code-wrap"),
            colors = IconButtonDefaults.outlinedIconToggleButtonColors(
                contentColor = colors.plain,
                checkedContainerColor = colors.plain,
                checkedContentColor = colors.background,
            ),
            border = null,
        ) { Icon(AppIcons.Wrap, contentDescription = stringResource(R.string.code_wrap), modifier = Modifier.size(20.dp)) }
        CopyButton(block, colors)
    }
}

@Composable
private fun CopyButton(block: Block.Code, colors: CodeColors) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    var copies by remember(block) { mutableIntStateOf(0) }
    var copied by remember(block) { mutableStateOf(false) }
    LaunchedEffect(copies) {
        if (copies == 0) return@LaunchedEffect
        copied = true
        delay(COPIED_MS)
        copied = false
    }
    FeedbackTextButton(
        onClick = {
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(block.lang, block.text)))
                copies++
            }
        },
        modifier = Modifier.focusRing().testTag("code-copy"),
        event = FeedbackEvent.Copy,
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        AnimatedContent(
            targetState = copied,
            transitionSpec = {
                val enter = fadeIn(tween(140))
                ContentTransform(if (reduceMotion) enter else enter + scaleIn(initialScale = 0.8f), fadeOut(tween(100)))
            },
            label = "copy",
        ) { done ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(if (done) AppIcons.Check else AppIcons.Copy, contentDescription = null, tint = colors.plain, modifier = Modifier.size(18.dp))
                Text(stringResource(if (done) R.string.code_copied else R.string.code_copy), color = colors.plain)
            }
        }
    }
}
