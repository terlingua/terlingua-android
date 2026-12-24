package io.github.terlingua.books.ui.library

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.StudyStats
import io.github.terlingua.books.feedback.FeedbackButton
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.Avatar
import io.github.terlingua.books.ui.components.BookCover
import io.github.terlingua.books.ui.components.BookProgressRow
import io.github.terlingua.books.ui.components.Pill
import io.github.terlingua.books.ui.components.TagPill
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.components.horizontalFade
import io.github.terlingua.books.ui.components.percent
import io.github.terlingua.books.ui.theme.LocalReaderColors
import io.github.terlingua.books.ui.theme.LocalReduceMotion

private val CardShape = RoundedCornerShape(20.dp)

@Composable
internal fun ContinueReadingCard(card: ContinueCard, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    ElevatedCard(
        modifier = modifier.fillMaxWidth().testTag("continue-card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = scheme.secondaryContainer, contentColor = scheme.onSecondaryContainer),
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(card.book, Modifier.size(width = 92.dp, height = 128.dp), inset = 8.dp, monogramStyle = MaterialTheme.typography.titleMedium)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.library_continue_reading), style = MaterialTheme.typography.labelLarge)
                Text(card.book.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(card.section.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    FeedbackButton(onClick = onContinue, modifier = Modifier.focusRing().testTag("continue-reading")) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text(stringResource(R.string.library_continue), Modifier.padding(start = 6.dp), fontWeight = FontWeight.Bold)
                    }
                    ProgressRing(card.progress)
                }
            }
        }
    }
}

@Composable
private fun ProgressRing(fraction: Float) {
    val reduceMotion = LocalReduceMotion.current
    val shown by animateFloatAsState(fraction, if (reduceMotion) snap() else spring(stiffness = 120f), label = "ring")
    val description = stringResource(R.string.book_progress, percent(fraction))
    Box(contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { shown },
            modifier = Modifier.size(52.dp).semantics { contentDescription = description },
            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        )
        Text(stringResource(R.string.percent, percent(fraction)), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
internal fun StatsStrip(stats: StudyStats, modifier: Modifier = Modifier) {
    val reader = LocalReaderColors.current
    val scheme = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    Row(
        modifier.fillMaxWidth().horizontalFade(scroll, scheme.background).horizontalScroll(scroll).testTag("study-stats"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Stat(AppIcons.Flame, stats.streakDays, stringResource(R.string.stat_streak), reader.warning.accent)
        Stat(AppIcons.Book, stats.booksStarted, pluralStringResource(R.plurals.stat_started, stats.booksStarted), scheme.primary)
        Stat(AppIcons.Trophy, stats.booksCompleted, pluralStringResource(R.plurals.stat_completed, stats.booksCompleted), reader.success.accent)
        Stat(AppIcons.Section, stats.sectionsCompleted, pluralStringResource(R.plurals.stat_sections, stats.sectionsCompleted), reader.info.accent)
        Stat(AppIcons.Quiz, stats.questionsSolved, pluralStringResource(R.plurals.stat_solved, stats.questionsSolved), reader.tip.accent)
    }
}

@Composable
private fun Stat(icon: ImageVector, value: Int, label: String, tint: Color) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint)
            Column {
                Text("$value", style = MaterialTheme.typography.titleMedium)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Every text slot reserves its full height, so cards in a row match and progress lines up at the bottom. */
@Composable
internal fun BookCard(item: LibraryItem, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    val book = item.book
    ElevatedCard(
        onClick = rememberFeedbackClick { onOpen(book.slug) },
        modifier = modifier.fillMaxWidth().focusRing(CardShape).testTag("book-${book.slug}"),
        shape = CardShape,
    ) {
        Box {
            BookCover(book, Modifier.fillMaxWidth().height(120.dp), shape = RoundedCornerShape(0.dp))
            if (item.completed) {
                val success = LocalReaderColors.current.success
                Pill(
                    stringResource(R.string.section_complete),
                    Modifier.align(Alignment.TopEnd).padding(12.dp),
                    icon = AppIcons.Check,
                    container = success.accent,
                    content = success.onAccent,
                )
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                book.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                Modifier.heightIn(min = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                book.authors.take(3).forEach { Avatar(it.avatarAsset, it.name, 24.dp) }
                Text(
                    book.authors.joinToString { it.name },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(book.summary, style = MaterialTheme.typography.bodyMedium, minLines = 3, maxLines = 3, overflow = TextOverflow.Ellipsis)
            TagRow(book.tags)
            Text(
                stringResource(R.string.book_stats, book.chapterCount, book.sectionCount, book.readingMinutes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            BookProgressRow(item.progress)
        }
    }
}

/** One line of tags; an invisible pill holds the space when there are none, whatever the text size. */
@Composable
private fun TagRow(tags: List<String>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), maxLines = 1) {
        if (tags.isEmpty()) TagPill("", Modifier.alpha(0f).clearAndSetSemantics {})
        tags.forEach { TagPill(it) }
    }
}
