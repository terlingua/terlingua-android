package io.github.terlingua.books.data

import io.github.terlingua.books.domain.ProgressBackup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class ProgressFilesTest {

    @Test
    fun namesBackupsWithUtcSeconds() {
        val at = Instant.parse("2026-12-23T19:15:00Z")
        assertEquals("terlingua-2026-12-23-19-15-00.terlingua-progress.json", ProgressBackup.fileName(at))
        assertTrue(ProgressBackup.fileName(Instant.now()).matches(Regex("""terlingua-\d{4}(-\d{2}){5}\.terlingua-progress\.json""")))
    }

    @Test
    fun backupsOnTheSameDayDoNotCollide() {
        val at = Instant.parse("2026-12-23T19:15:00Z")
        assertNotEquals(ProgressBackup.fileName(at), ProgressBackup.fileName(at.plusSeconds(1)))
    }
}
