package io.github.terlingua.books.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

class StudyStatsTest {
    private val zone: ZoneId = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 12, 23)

    private val quizSection = SectionRef("one/a/quiz", "Quiz", 1, listOf("q1", "q2"))
    private val readSection = SectionRef("one/a/read", "Read", 1, emptyList())
    private val otherSection = SectionRef("two/a/read", "Other", 1, emptyList())
    private val sections = mapOf("one" to listOf(quizSection, readSection), "two" to listOf(otherSection))

    private fun daysAgo(days: Long, zone: ZoneId = this.zone, time: LocalTime = LocalTime.NOON) =
        today.minusDays(days).atTime(time).atZone(zone).toInstant().toEpochMilli()

    private fun visited(key: String, at: Long, vararg solved: String) =
        SectionProgress(key, firstVisitedAt = at, updatedAt = at, questions = solved.map { QuestionProgress(it, true, listOf("a"), at, at) })

    private fun book(slug: String, last: String?, at: Long, vararg sections: SectionProgress) =
        BookProgress(bookSlug = slug, lastSectionKey = last, updatedAt = at, sections = sections.toList())

    private fun stats(vararg books: BookProgress) =
        StudyStatsCalculator.stats(sections, books.associateBy { it.bookSlug }, today, zone)

    @Test
    fun emptyHistoryHasNoStats() {
        val stats = stats()
        assertTrue(stats.isEmpty)
        assertEquals(StudyStats(), stats)
        assertNull(StudyStatsCalculator.continueReading(sections, emptyMap()))
    }

    @Test
    fun countsStartedCompletedSectionsAndSolvedQuestions() {
        val stats = stats(
            book("one", quizSection.key, daysAgo(0), visited(quizSection.key, daysAgo(0), "q1"), visited(readSection.key, daysAgo(0))),
            book("two", otherSection.key, daysAgo(0), visited(otherSection.key, daysAgo(0))),
        )
        assertEquals(StudyStats(booksStarted = 2, booksCompleted = 1, sectionsCompleted = 2, questionsSolved = 1, streakDays = 1), stats)
    }

    @Test
    fun ignoresProgressForBooksOutsideThisBuild() {
        val stats = stats(book("gone", "gone/a/b", daysAgo(0), visited("gone/a/b", daysAgo(0), "q")))
        assertEquals(0, stats.booksStarted)
        assertEquals(0, stats.questionsSolved)
    }

    @Test
    fun streakCountsConsecutiveDaysAcrossBooks() {
        val stats = stats(
            book("one", readSection.key, daysAgo(0), visited(quizSection.key, daysAgo(2), "q1"), visited(readSection.key, daysAgo(0))),
            book("two", otherSection.key, daysAgo(1), visited(otherSection.key, daysAgo(1))),
        )
        assertEquals(3, stats.streakDays)
    }

    @Test
    fun streakSurvivesUntilTheEndOfTheNextDay() {
        assertEquals(2, StudyStatsCalculator.streak(setOf(today.minusDays(1), today.minusDays(2)), today))
        assertEquals(0, StudyStatsCalculator.streak(setOf(today.minusDays(2), today.minusDays(3)), today))
    }

    @Test
    fun gapsEndTheStreak() {
        assertEquals(1, StudyStatsCalculator.streak(setOf(today, today.minusDays(2), today.minusDays(3)), today))
        assertEquals(0, StudyStatsCalculator.streak(emptySet(), today))
    }

    @Test
    fun daysFollowTheReadersTimeZone() {
        val late = daysAgo(0, ZoneOffset.UTC, LocalTime.of(3, 0))
        val books = listOf(book("two", otherSection.key, late))
        assertEquals(setOf(today), StudyStatsCalculator.activeDays(books, ZoneOffset.UTC))
        assertEquals(setOf(today.minusDays(1)), StudyStatsCalculator.activeDays(books, ZoneId.of("America/New_York")))
    }

    @Test
    fun continueReadingPicksTheLatestKnownSection() {
        val progress = listOf(
            book("one", quizSection.key, daysAgo(1), visited(quizSection.key, daysAgo(1))),
            book("two", otherSection.key, daysAgo(3), visited(otherSection.key, daysAgo(3))),
            book("gone", "gone/a/b", daysAgo(0), visited("gone/a/b", daysAgo(0))),
        ).associateBy { it.bookSlug }
        assertEquals(ContinueReading("one", quizSection, 0f), StudyStatsCalculator.continueReading(sections, progress))
    }
}
