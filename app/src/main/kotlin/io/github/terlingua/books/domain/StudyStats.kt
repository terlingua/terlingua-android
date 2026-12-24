package io.github.terlingua.books.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class StudyStats(
    val booksStarted: Int = 0,
    val booksCompleted: Int = 0,
    val sectionsCompleted: Int = 0,
    val questionsSolved: Int = 0,
    val streakDays: Int = 0,
) {
    val isEmpty: Boolean get() = booksStarted == 0
}

data class ContinueReading(val bookSlug: String, val section: SectionRef, val fraction: Float)

/** Derives study statistics from stored progress; nothing extra is persisted. */
object StudyStatsCalculator {

    fun stats(
        sections: Map<String, List<SectionRef>>,
        progress: Map<String, BookProgress>,
        today: LocalDate,
        zone: ZoneId,
    ): StudyStats {
        val known = sections.filterKeys { progress[it]?.isStarted == true }
        return StudyStats(
            booksStarted = known.size,
            booksCompleted = known.count { (slug, refs) -> Completion.fraction(refs, progress[slug]) >= 1f },
            sectionsCompleted = known.entries.sumOf { (slug, refs) ->
                refs.count { Completion.isComplete(it, progress[slug]?.section(it.key)) }
            },
            questionsSolved = known.entries.sumOf { (slug, refs) ->
                refs.sumOf { ref ->
                    val stored = progress[slug]?.section(ref.key)
                    ref.questionIds.count { stored?.question(it)?.answeredCorrectly == true }
                }
            },
            streakDays = streak(activeDays(progress.values, zone), today),
        )
    }

    /** The most recently read book that still exists in this build and has a known last section. */
    fun continueReading(sections: Map<String, List<SectionRef>>, progress: Map<String, BookProgress>): ContinueReading? =
        progress.values.sortedByDescending { it.updatedAt }.firstNotNullOfOrNull { book ->
            val refs = sections[book.bookSlug].orEmpty()
            refs.firstOrNull { it.key == book.lastSectionKey }
                ?.let { ContinueReading(book.bookSlug, it, Completion.fraction(refs, book)) }
        }

    /** Consecutive active days ending today, or yesterday when nothing has been read yet today. */
    fun streak(days: Set<LocalDate>, today: LocalDate): Int {
        val end = if (today in days) today else today.minusDays(1)
        return generateSequence(end) { it.minusDays(1) }.takeWhile { it in days }.count()
    }

    fun activeDays(books: Collection<BookProgress>, zone: ZoneId): Set<LocalDate> =
        books.asSequence()
            .flatMap { book ->
                sequenceOf(book.updatedAt) + book.sections.asSequence().flatMap { s ->
                    sequenceOf(s.firstVisitedAt ?: 0L, s.updatedAt) + s.questions.asSequence().map { it.selectedAt }
                }
            }
            .filter { it > 0 }
            .mapTo(HashSet()) { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
}
