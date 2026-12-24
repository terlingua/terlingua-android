package io.github.terlingua.books

import io.github.terlingua.books.domain.Author
import io.github.terlingua.books.domain.Block
import io.github.terlingua.books.domain.BookProgress
import io.github.terlingua.books.domain.BookRepository
import io.github.terlingua.books.domain.BookSummary
import io.github.terlingua.books.domain.BookToc
import io.github.terlingua.books.domain.ChapterToc
import io.github.terlingua.books.domain.ImportMode
import io.github.terlingua.books.domain.ImportPreview
import io.github.terlingua.books.domain.Inline
import io.github.terlingua.books.domain.ProgressBackup
import io.github.terlingua.books.domain.ProgressRepository
import io.github.terlingua.books.domain.Question
import io.github.terlingua.books.domain.QuestionOption
import io.github.terlingua.books.domain.QuestionProgress
import io.github.terlingua.books.domain.SearchHit
import io.github.terlingua.books.domain.SectionContent
import io.github.terlingua.books.domain.SectionProgress
import io.github.terlingua.books.domain.SectionRef
import io.github.terlingua.books.domain.Settings
import io.github.terlingua.books.domain.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

fun text(value: String) = listOf(Inline.Text(value))

fun question(id: String, vararg correct: String, options: List<String> = listOf("a", "b", "c"), multiple: Boolean = correct.size > 1) = Question(
    id = id,
    multiple = multiple,
    prompt = text("Prompt $id"),
    explanation = listOf(Block.Paragraph(text("Because $id."))),
    options = options.map { QuestionOption(it, text("Option $it"), it in correct) },
)

fun bookSummary(slug: String, title: String = slug, tags: List<String> = emptyList(), minutes: Int = 5, updated: String? = null) = BookSummary(
    slug = slug,
    title = title,
    summary = "A tiny book.",
    authors = listOf(Author("sample-author", "Sample Author", null, null, null, emptyMap())),
    published = "2025-06-01",
    updated = updated,
    tags = tags,
    imageAsset = null,
    chapterCount = 2,
    sectionCount = 3,
    questionCount = 4,
    readingMinutes = minutes,
)

/** Book "demo" with chapters "one" (sections a, b) and "two" (section c); only a has questions. */
object Demo {
    val q1 = question("q1", "b")
    val q2 = question("q2", "a", "c")
    val a = SectionRef("demo/one/a", "Section A", 2, listOf("q1", "q2"))
    val b = SectionRef("demo/one/b", "Section B", 3, emptyList())
    val c = SectionRef("demo/two/c", "Section C", 4, emptyList())
    val toc = BookToc(
        bookSummary("demo", "Demo Book"),
        listOf(ChapterToc("one", "Chapter One", "", listOf(a, b)), ChapterToc("two", "Chapter Two", "", listOf(c))),
    )
}

class FakeBooks(private vararg val tocs: BookToc = arrayOf(Demo.toc)) : BookRepository {
    val searches = mutableListOf<Pair<String, SearchHit.Kind?>>()

    override suspend fun books(): List<BookSummary> = tocs.map { it.book }
    override suspend fun sectionsByBook(): Map<String, List<SectionRef>> = tocs.associate { it.book.slug to it.sections }
    override suspend fun toc(bookSlug: String): BookToc? = tocs.firstOrNull { it.book.slug == bookSlug }

    override suspend fun section(sectionKey: String): SectionContent? = tocs.firstNotNullOfOrNull { toc ->
        toc.chapters.firstNotNullOfOrNull { chapter ->
            chapter.sections.firstOrNull { it.key == sectionKey }?.let { ref ->
                SectionContent(
                    bookSlug = toc.book.slug,
                    ref = ref,
                    chapterTitle = chapter.title,
                    blocks = listOf(Block.Paragraph(text("Body of ${ref.title}."))),
                    questions = listOf(Demo.q1, Demo.q2).filter { it.id in ref.questionIds },
                )
            }
        }
    }

    override suspend fun search(query: String, kind: SearchHit.Kind?): List<SearchHit> {
        searches += query to kind
        return listOf(SearchHit(kind ?: SearchHit.Kind.Section, "demo", "Demo Book", Demo.a.key, "Hit for $query", ""))
    }
}

class FakeProgress(vararg books: BookProgress, private val clock: () -> Long = { 1_000L }) : ProgressRepository {
    val stored = MutableStateFlow(books.associateBy { it.bookSlug })

    override fun observeAll(): Flow<Map<String, BookProgress>> = stored
    override fun observeBook(bookSlug: String): Flow<BookProgress?> = stored.map { it[bookSlug] }

    override suspend fun markVisited(bookSlug: String, sectionKey: String) = write(bookSlug, sectionKey) { it }

    override suspend fun recordAnswer(bookSlug: String, sectionKey: String, questionId: String, selection: List<String>, correct: Boolean) =
        write(bookSlug, sectionKey) { section ->
            val sticky = correct || section.question(questionId)?.answeredCorrectly == true
            val answer = QuestionProgress(questionId, sticky, selection, selectedAt = clock(), updatedAt = clock())
            section.copy(questions = section.questions.filterNot { it.id == questionId } + answer)
        }

    override suspend fun exportAll() = ProgressBackup(exportedAt = clock(), books = stored.value.values.toList())
    override suspend fun exportBook(bookSlug: String): BookProgress? = stored.value[bookSlug]
    override suspend fun preview(backup: ProgressBackup) = ImportPreview(backup, emptyList(), emptyList())
    override suspend fun apply(backup: ProgressBackup, mode: ImportMode) = Unit

    private fun write(slug: String, key: String, change: (SectionProgress) -> SectionProgress) = stored.update { all ->
        val book = all[slug] ?: BookProgress(bookSlug = slug, updatedAt = 0)
        val section = book.section(key) ?: SectionProgress(key, firstVisitedAt = clock(), updatedAt = clock())
        val sections = book.sections.filterNot { it.key == key } + change(section)
        all + (slug to book.copy(lastSectionKey = key, updatedAt = clock(), sections = sections))
    }
}

class FakeSettings(initial: Settings = Settings()) : SettingsRepository {
    override val settings = MutableStateFlow(initial)

    override suspend fun update(transform: (Settings) -> Settings) = settings.update(transform)
}
