package io.github.terlingua.books.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.github.terlingua.books.domain.Block
import io.github.terlingua.books.domain.Inline

@Composable
fun BlocksColumn(blocks: List<Block>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        blocks.forEach { BlockView(it) }
    }
}

@Composable
fun BlockView(block: Block, modifier: Modifier = Modifier) {
    when (block) {
        is Block.Heading -> HeadingBlock(block, modifier)
        is Block.Paragraph -> InlineText(block.content, modifier = modifier)
        is Block.Code -> CodeBlock(block, modifier)
        is Block.Quote -> QuoteBlock(block, modifier)
        is Block.BulletList -> ListBlock(block.items, modifier) { "•" }
        is Block.OrderedList -> ListBlock(block.items, modifier) { "${block.start + it}." }
        is Block.Table -> TableBlock(block, modifier)
        Block.Rule -> HorizontalDivider(modifier.padding(vertical = 12.dp))
        is Block.Image -> ImageBlock(block, modifier)
    }
}

@Composable
private fun HeadingBlock(block: Block.Heading, modifier: Modifier) {
    val typography = MaterialTheme.typography
    val (style, space) = when (block.level) {
        1 -> typography.headlineMedium to 28.dp
        2 -> typography.headlineSmall to 24.dp
        3 -> typography.titleLarge to 14.dp
        else -> typography.titleMedium to 8.dp
    }
    InlineText(block.content, style = style, modifier = modifier.semantics { heading() }.padding(top = space, bottom = 2.dp))
}

@Composable
fun InlineText(
    content: List<Inline>,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = Color.Unspecified,
) {
    Text(rememberInlines(content), modifier = modifier, style = style, color = color)
}

@Composable
fun rememberInlines(content: List<Inline>): AnnotatedString {
    val link = MaterialTheme.colorScheme.primary
    val tint = LocalContentColor.current.copy(alpha = 0.10f)
    return remember(content, link, tint) {
        val linkStyles = TextLinkStyles(SpanStyle(color = link, textDecoration = TextDecoration.Underline))
        val codeStyle = SpanStyle(fontFamily = FontFamily.Monospace, fontSize = 0.92.em, background = tint)
        buildAnnotatedString {
            fun appendInlines(items: List<Inline>) {
                items.forEach { item ->
                    when (item) {
                        is Inline.Text -> append(item.v)
                        is Inline.Code -> withStyle(codeStyle) { append(item.v) }
                        is Inline.Emphasis -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { appendInlines(item.c) }
                        is Inline.Strong -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { appendInlines(item.c) }
                        is Inline.Strike -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) { appendInlines(item.c) }
                        is Inline.Link -> withLink(LinkAnnotation.Url(item.href, linkStyles)) { appendInlines(item.c) }
                        Inline.Break -> append('\n')
                    }
                }
            }
            appendInlines(content)
        }
    }
}

@Composable
private fun ListBlock(items: List<List<Block>>, modifier: Modifier, marker: (Int) -> String) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { index, blocks ->
            Row {
                Text(
                    marker(index),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.widthIn(min = 24.dp).padding(end = 8.dp),
                )
                BlocksColumn(blocks, Modifier.weight(1f))
            }
        }
    }
}
