package io.github.terlingua.books.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.terlingua.books.domain.Settings
import io.github.terlingua.books.domain.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class DataStoreSettingsRepository(private val store: DataStore<Preferences>) : SettingsRepository {

    override val settings: Flow<Settings> = store.data.map(::read).distinctUntilChanged()

    override suspend fun update(transform: (Settings) -> Settings) {
        store.edit { write(it, transform(read(it))) }
    }

    private fun read(p: Preferences): Settings {
        val default = Settings()
        return Settings(
            theme = p.enum(THEME, default.theme),
            sound = p[SOUND] ?: default.sound,
            haptics = p[HAPTICS] ?: default.haptics,
            reduceMotion = p[REDUCE_MOTION] ?: default.reduceMotion,
            fontScale = (p[FONT_SCALE] ?: default.fontScale).coerceIn(Settings.MIN_FONT_SCALE, Settings.MAX_FONT_SCALE),
            readerFont = p.enum(READER_FONT, default.readerFont),
            lineSpacing = p.enum(LINE_SPACING, default.lineSpacing),
            recentSearches = p[RECENT_SEARCHES]?.split('\n')?.filter { it.isNotBlank() }?.take(Settings.MAX_RECENT_SEARCHES).orEmpty(),
        )
    }

    private fun write(p: MutablePreferences, s: Settings) {
        p[THEME] = s.theme.name
        p[SOUND] = s.sound
        p[HAPTICS] = s.haptics
        p[REDUCE_MOTION] = s.reduceMotion
        p[FONT_SCALE] = s.fontScale
        p[READER_FONT] = s.readerFont.name
        p[LINE_SPACING] = s.lineSpacing.name
        p[RECENT_SEARCHES] = s.recentSearches.joinToString("\n")
    }

    private inline fun <reified E : Enum<E>> Preferences.enum(key: Preferences.Key<String>, default: E): E =
        enumValues<E>().firstOrNull { it.name == this[key] } ?: default

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val SOUND = booleanPreferencesKey("sound")
        val HAPTICS = booleanPreferencesKey("haptics")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val READER_FONT = stringPreferencesKey("reader_font")
        val LINE_SPACING = stringPreferencesKey("line_spacing")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    }
}
