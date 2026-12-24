package io.github.terlingua.books.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SettingsTest {

    @Test
    fun recentSearchesAreTrimmedUniqueAndNewestFirst() {
        val settings = Settings().withRecentSearch("dapper").withRecentSearch("  blazor \n server ").withRecentSearch("Dapper")
        assertEquals(listOf("Dapper", "blazor server"), settings.recentSearches)
        assertSame(settings, settings.withRecentSearch("   "))
        assertEquals(listOf("Dapper"), settings.withoutRecentSearch("blazor server").recentSearches)
    }

    @Test
    fun keepsAtMostTenRecentSearches() {
        val settings = (1..15).fold(Settings()) { s, i -> s.withRecentSearch("term $i") }
        assertEquals(Settings.MAX_RECENT_SEARCHES, settings.recentSearches.size)
        assertEquals("term 15", settings.recentSearches.first())
        assertEquals("term 6", settings.recentSearches.last())
    }
}
