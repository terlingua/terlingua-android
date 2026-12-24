package io.github.terlingua.books.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.domain.Block
import io.github.terlingua.books.domain.Inline
import io.github.terlingua.books.ui.components.horizontalFade

private val MaxCellWidth = 320.dp

private data class Cell(val content: List<Inline>, val header: Boolean, val align: TextAlign)

@Composable
internal fun TableBlock(table: Block.Table, modifier: Modifier) {
    val columns = maxOf(table.head.size, table.rows.maxOfOrNull { it.size } ?: 0)
    if (columns == 0) return
    val cells = remember(table) { table.cells(columns) }
    val hasHeader = table.head.isNotEmpty()
    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shape = RoundedCornerShape(12.dp)
    val scroll = rememberScrollState()
    Box(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.surfaceContainerLowest)
            .border(1.dp, scheme.outlineVariant, shape)
            .horizontalFade(scroll, scheme.surfaceContainerLowest),
    ) {
        GridLayout(
            columns = columns,
            rows = cells.size / columns,
            modifier = Modifier.fillMaxWidth().horizontalScroll(scroll),
            rowBackground = { row ->
                val color = when {
                    hasHeader && row == 0 -> scheme.surfaceContainerHigh
                    row % 2 == 0 -> scheme.surfaceContainerLow
                    else -> scheme.surfaceContainerLowest
                }
                Box(
                    Modifier.background(color).drawBehind {
                        if (row > 0) drawLine(scheme.outlineVariant, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx())
                    },
                )
            },
        ) {
            cells.forEach { cell ->
                val style = if (cell.header) typography.titleSmall.copy(fontWeight = FontWeight.Bold) else typography.bodyMedium
                InlineText(cell.content, Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style.copy(textAlign = cell.align))
            }
        }
    }
}

private fun Block.Table.cells(columns: Int): List<Cell> {
    val aligns = List(columns) {
        when (align.getOrNull(it)) {
            "c" -> TextAlign.Center
            "r" -> TextAlign.End
            else -> TextAlign.Start
        }
    }
    val head = if (head.isEmpty()) emptyList() else List(columns) { Cell(head.getOrNull(it).orEmpty(), true, aligns[it]) }
    return head + rows.flatMap { row -> List(columns) { Cell(row.getOrNull(it).orEmpty(), false, aligns[it]) } }
}

/**
 * Lays out row-major [cells]; each column is as wide as its widest cell (capped for readability) and shares any width
 * left over when the table is narrower than the page.
 */
@Composable
private fun GridLayout(
    columns: Int,
    rows: Int,
    modifier: Modifier,
    rowBackground: @Composable (Int) -> Unit,
    cells: @Composable () -> Unit,
) {
    Layout(contents = listOf({ repeat(rows) { rowBackground(it) } }, cells), modifier = modifier) { (backgrounds, content), constraints ->
        val cap = MaxCellWidth.roundToPx()
        val natural = content.map { it.maxIntrinsicWidth(Constraints.Infinity).coerceAtMost(cap) }
        val widths = IntArray(columns) { c -> (0 until rows).maxOf { r -> natural[r * columns + c] } }
        val spare = constraints.minWidth - widths.sum()
        if (spare > 0) for (c in widths.indices) widths[c] += spare / columns + if (c < spare % columns) 1 else 0
        val placeables = content.mapIndexed { i, cell -> cell.measure(Constraints.fixedWidth(widths[i % columns])) }
        val heights = IntArray(rows) { r -> (0 until columns).maxOf { c -> placeables[r * columns + c].height } }
        val width = widths.sum()
        val bands = backgrounds.mapIndexed { r, band -> band.measure(Constraints.fixed(width, heights[r])) }
        layout(width, heights.sum()) {
            var y = 0
            for (r in 0 until rows) {
                bands[r].placeRelative(0, y)
                var x = 0
                for (c in 0 until columns) {
                    placeables[r * columns + c].placeRelative(x, y)
                    x += widths[c]
                }
                y += heights[r]
            }
        }
    }
}
