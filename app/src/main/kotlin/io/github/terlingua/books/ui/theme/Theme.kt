package io.github.terlingua.books.ui.theme

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import io.github.terlingua.books.domain.ThemeMode

@Immutable
data class CodeColors(
    val background: Color,
    val plain: Color,
    val keyword: Color,
    val string: Color,
    val comment: Color,
    val number: Color,
    val function: Color,
    val type: Color,
    val annotation: Color,
    val operator: Color,
) {
    fun forKind(kind: String): Color = when (kind) {
        "kw" -> keyword
        "str" -> string
        "com" -> comment
        "num", "lit" -> number
        "fn" -> function
        "type", "tag" -> type
        "ann", "attr", "var" -> annotation
        "op" -> operator
        else -> plain
    }
}

@Immutable
data class Tone(val accent: Color, val onAccent: Color, val container: Color, val onContainer: Color)

@Immutable
data class ReaderColors(val success: Tone, val warning: Tone, val info: Tone, val tip: Tone)

@Immutable
data class ThemePalette(val scheme: ColorScheme, val code: CodeColors, val reader: ReaderColors, val dark: Boolean)

val LocalCodeColors = staticCompositionLocalOf { LightCode }
val LocalReaderColors = staticCompositionLocalOf { LightReader }
val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalReduceMotion = staticCompositionLocalOf { false }

private const val THEME_FADE_MS = 320

@Composable
fun TerlinguaTheme(
    mode: ThemeMode,
    reduceMotion: Boolean = false,
    reading: ReadingStyle = ReadingStyle(),
    content: @Composable () -> Unit,
) {
    val target = rememberPalette(mode)
    val palette = if (reduceMotion) target else animatedPalette(target)
    CompositionLocalProvider(
        LocalCodeColors provides palette.code,
        LocalReaderColors provides palette.reader,
        LocalIsDarkTheme provides target.dark,
        LocalReduceMotion provides reduceMotion,
        LocalReadingStyle provides reading,
    ) {
        MaterialTheme(colorScheme = palette.scheme, typography = TerlinguaTypography, content = content)
    }
}

@Composable
fun rememberPalette(mode: ThemeMode): ThemePalette {
    val systemDark = isSystemInDarkTheme()
    val context = LocalContext.current
    return remember(mode, systemDark, context) {
        val palette = paletteFor(mode, systemDark)
        if (mode != ThemeMode.System || Build.VERSION.SDK_INT < 31) {
            palette
        } else {
            palette.copy(scheme = if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context))
        }
    }
}

/** Static palettes; [ThemeMode.System] resolves to the light or dark palette without dynamic colour. */
fun paletteFor(mode: ThemeMode, systemDark: Boolean): ThemePalette = when (mode) {
    ThemeMode.System -> paletteFor(if (systemDark) ThemeMode.Dark else ThemeMode.Light, systemDark)
    ThemeMode.Light -> ThemePalette(LightScheme, LightCode, LightReader, dark = false)
    ThemeMode.Dark -> ThemePalette(DarkScheme, DarkCode, DarkReader, dark = true)
    ThemeMode.Sepia -> ThemePalette(SepiaScheme, SepiaCode, SepiaReader, dark = false)
    ThemeMode.SolarizedLight -> ThemePalette(SolarizedLightScheme, SolarizedLightCode, SolarizedLightReader, dark = false)
    ThemeMode.SolarizedDark -> ThemePalette(SolarizedDarkScheme, SolarizedDarkCode, SolarizedDarkReader, dark = true)
    ThemeMode.HighContrast -> ThemePalette(HighContrastScheme, HighContrastCode, HighContrastReader, dark = true)
}

@Composable
private fun animatedPalette(target: ThemePalette): ThemePalette {
    val progress = remember { Animatable(1f) }
    var start by remember { mutableStateOf(target) }
    var end by remember { mutableStateOf(target) }
    LaunchedEffect(target) {
        if (target == end) return@LaunchedEffect
        start = lerp(start, end, progress.value)
        end = target
        progress.snapTo(0f)
        progress.animateTo(1f, tween(THEME_FADE_MS))
    }
    return if (progress.value >= 1f) end else lerp(start, end, progress.value)
}

private fun lerp(a: ThemePalette, b: ThemePalette, t: Float): ThemePalette {
    if (t <= 0f) return a
    if (t >= 1f) return b
    return ThemePalette(lerp(a.scheme, b.scheme, t), lerp(a.code, b.code, t), lerp(a.reader, b.reader, t), b.dark)
}

private fun lerp(a: ColorScheme, b: ColorScheme, t: Float): ColorScheme = b.copy(
    primary = lerp(a.primary, b.primary, t),
    onPrimary = lerp(a.onPrimary, b.onPrimary, t),
    primaryContainer = lerp(a.primaryContainer, b.primaryContainer, t),
    onPrimaryContainer = lerp(a.onPrimaryContainer, b.onPrimaryContainer, t),
    secondary = lerp(a.secondary, b.secondary, t),
    onSecondary = lerp(a.onSecondary, b.onSecondary, t),
    secondaryContainer = lerp(a.secondaryContainer, b.secondaryContainer, t),
    onSecondaryContainer = lerp(a.onSecondaryContainer, b.onSecondaryContainer, t),
    tertiary = lerp(a.tertiary, b.tertiary, t),
    onTertiary = lerp(a.onTertiary, b.onTertiary, t),
    tertiaryContainer = lerp(a.tertiaryContainer, b.tertiaryContainer, t),
    onTertiaryContainer = lerp(a.onTertiaryContainer, b.onTertiaryContainer, t),
    background = lerp(a.background, b.background, t),
    onBackground = lerp(a.onBackground, b.onBackground, t),
    surface = lerp(a.surface, b.surface, t),
    onSurface = lerp(a.onSurface, b.onSurface, t),
    surfaceVariant = lerp(a.surfaceVariant, b.surfaceVariant, t),
    onSurfaceVariant = lerp(a.onSurfaceVariant, b.onSurfaceVariant, t),
    error = lerp(a.error, b.error, t),
    onError = lerp(a.onError, b.onError, t),
    errorContainer = lerp(a.errorContainer, b.errorContainer, t),
    onErrorContainer = lerp(a.onErrorContainer, b.onErrorContainer, t),
    outline = lerp(a.outline, b.outline, t),
    outlineVariant = lerp(a.outlineVariant, b.outlineVariant, t),
    surfaceContainerLowest = lerp(a.surfaceContainerLowest, b.surfaceContainerLowest, t),
    surfaceContainerLow = lerp(a.surfaceContainerLow, b.surfaceContainerLow, t),
    surfaceContainer = lerp(a.surfaceContainer, b.surfaceContainer, t),
    surfaceContainerHigh = lerp(a.surfaceContainerHigh, b.surfaceContainerHigh, t),
    surfaceContainerHighest = lerp(a.surfaceContainerHighest, b.surfaceContainerHighest, t),
)

private fun lerp(a: CodeColors, b: CodeColors, t: Float) = CodeColors(
    background = lerp(a.background, b.background, t),
    plain = lerp(a.plain, b.plain, t),
    keyword = lerp(a.keyword, b.keyword, t),
    string = lerp(a.string, b.string, t),
    comment = lerp(a.comment, b.comment, t),
    number = lerp(a.number, b.number, t),
    function = lerp(a.function, b.function, t),
    type = lerp(a.type, b.type, t),
    annotation = lerp(a.annotation, b.annotation, t),
    operator = lerp(a.operator, b.operator, t),
)

private fun lerp(a: ReaderColors, b: ReaderColors, t: Float) = ReaderColors(
    success = lerp(a.success, b.success, t),
    warning = lerp(a.warning, b.warning, t),
    info = lerp(a.info, b.info, t),
    tip = lerp(a.tip, b.tip, t),
)

private fun lerp(a: Tone, b: Tone, t: Float) = Tone(
    accent = lerp(a.accent, b.accent, t),
    onAccent = lerp(a.onAccent, b.onAccent, t),
    container = lerp(a.container, b.container, t),
    onContainer = lerp(a.onContainer, b.onContainer, t),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF00696B), onPrimary = Color.White,
    primaryContainer = Color(0xFF9CF1F2), onPrimaryContainer = Color(0xFF002020),
    secondary = Color(0xFF4A6363), secondaryContainer = Color(0xFFCCE8E8), onSecondaryContainer = Color(0xFF051F1F),
    tertiary = Color(0xFF4B607C), tertiaryContainer = Color(0xFFD3E4FF), onTertiaryContainer = Color(0xFF041C35),
    background = Color(0xFFFAFDFC), onBackground = Color(0xFF191C1C),
    surface = Color(0xFFFAFDFC), onSurface = Color(0xFF191C1C),
    surfaceVariant = Color(0xFFDAE5E4), onSurfaceVariant = Color(0xFF3F4948),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF3F8F7),
    surfaceContainer = Color(0xFFEDF3F2), surfaceContainerHigh = Color(0xFFE7EEED),
    surfaceContainerHighest = Color(0xFFE1E9E8),
    outline = Color(0xFF6F7979), outlineVariant = Color(0xFFBEC9C8),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF80D4D5), onPrimary = Color(0xFF003737),
    primaryContainer = Color(0xFF004F50), onPrimaryContainer = Color(0xFF9CF1F2),
    secondary = Color(0xFFB0CCCB), onSecondary = Color(0xFF1B3434),
    secondaryContainer = Color(0xFF324B4B), onSecondaryContainer = Color(0xFFCCE8E8),
    tertiary = Color(0xFFB3C8E8), onTertiary = Color(0xFF1C314B),
    tertiaryContainer = Color(0xFF334863), onTertiaryContainer = Color(0xFFD3E4FF),
    background = Color(0xFF191C1C), onBackground = Color(0xFFE0E3E2),
    surface = Color(0xFF191C1C), onSurface = Color(0xFFE0E3E2),
    surfaceVariant = Color(0xFF3F4948), onSurfaceVariant = Color(0xFFBEC9C8),
    surfaceContainerLowest = Color(0xFF0F1212), surfaceContainerLow = Color(0xFF1D2121),
    surfaceContainer = Color(0xFF212626), surfaceContainerHigh = Color(0xFF2A3030),
    surfaceContainerHighest = Color(0xFF353B3B),
    outline = Color(0xFF889392), outlineVariant = Color(0xFF3F4948),
)

private val SepiaScheme = lightColorScheme(
    primary = Color(0xFF8B5A2B), onPrimary = Color.White,
    primaryContainer = Color(0xFFF1D9BC), onPrimaryContainer = Color(0xFF2E1500),
    secondary = Color(0xFF725A42), secondaryContainer = Color(0xFFEADCC6), onSecondaryContainer = Color(0xFF291806),
    tertiary = Color(0xFF5A6237), tertiaryContainer = Color(0xFFDEE7B1), onTertiaryContainer = Color(0xFF181E00),
    background = Color(0xFFF4ECD8), onBackground = Color(0xFF433422),
    surface = Color(0xFFF8F1E1), onSurface = Color(0xFF433422),
    surfaceVariant = Color(0xFFE9DDC5), onSurfaceVariant = Color(0xFF5B4A36),
    surfaceContainer = Color(0xFFF0E6D0), surfaceContainerHigh = Color(0xFFEBE0C8),
    surfaceContainerLow = Color(0xFFF6EEDB), surfaceContainerHighest = Color(0xFFE5D9BF),
    surfaceContainerLowest = Color(0xFFFDF8EC),
    outline = Color(0xFF8C7A63), outlineVariant = Color(0xFFD6C7AB),
)

private val SolarizedLightScheme = lightColorScheme(
    primary = Color(0xFF268BD2), onPrimary = Color(0xFFFDF6E3),
    primaryContainer = Color(0xFFD5E7F4), onPrimaryContainer = Color(0xFF073642),
    secondary = Color(0xFF2AA198), secondaryContainer = Color(0xFFD7EEEC), onSecondaryContainer = Color(0xFF073642),
    tertiary = Color(0xFF6C71C4), tertiaryContainer = Color(0xFFE2E2F5), onTertiaryContainer = Color(0xFF262A66),
    error = Color(0xFFDC322F),
    background = Color(0xFFFDF6E3), onBackground = Color(0xFF586E75),
    surface = Color(0xFFFDF6E3), onSurface = Color(0xFF586E75),
    surfaceVariant = Color(0xFFEEE8D5), onSurfaceVariant = Color(0xFF657B83),
    surfaceContainer = Color(0xFFF5EFDC), surfaceContainerHigh = Color(0xFFEEE8D5),
    surfaceContainerLow = Color(0xFFFAF3E0), surfaceContainerHighest = Color(0xFFE8E2CF),
    surfaceContainerLowest = Color(0xFFFFFBF0),
    outline = Color(0xFF93A1A1), outlineVariant = Color(0xFFD9D2BE),
)

private val SolarizedDarkScheme = darkColorScheme(
    primary = Color(0xFF268BD2), onPrimary = Color(0xFFFDF6E3),
    primaryContainer = Color(0xFF0B4A6F), onPrimaryContainer = Color(0xFFEEE8D5),
    secondary = Color(0xFF2AA198), secondaryContainer = Color(0xFF0E4A47), onSecondaryContainer = Color(0xFFD7EEEC),
    tertiary = Color(0xFF6C71C4), tertiaryContainer = Color(0xFF2E3163), onTertiaryContainer = Color(0xFFE2E2F5),
    error = Color(0xFFDC322F),
    background = Color(0xFF002B36), onBackground = Color(0xFF93A1A1),
    surface = Color(0xFF002B36), onSurface = Color(0xFF93A1A1),
    surfaceVariant = Color(0xFF073642), onSurfaceVariant = Color(0xFF839496),
    surfaceContainer = Color(0xFF04313D), surfaceContainerHigh = Color(0xFF073642),
    surfaceContainerLow = Color(0xFF012E39), surfaceContainerHighest = Color(0xFF0B3B48),
    surfaceContainerLowest = Color(0xFF00212B),
    outline = Color(0xFF586E75), outlineVariant = Color(0xFF1A4854),
)

private val HighContrastScheme = darkColorScheme(
    primary = Color(0xFFFFE500), onPrimary = Color.Black,
    primaryContainer = Color(0xFFFFE500), onPrimaryContainer = Color.Black,
    secondary = Color(0xFF66FFFF), onSecondary = Color.Black,
    secondaryContainer = Color(0xFF003C3C), onSecondaryContainer = Color.White,
    tertiary = Color(0xFFFF9EFF), onTertiary = Color.Black,
    error = Color(0xFFFF6B6B), onError = Color.Black,
    background = Color.Black, onBackground = Color.White,
    surface = Color.Black, onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A), onSurfaceVariant = Color.White,
    surfaceContainer = Color(0xFF0D0D0D), surfaceContainerHigh = Color(0xFF141414),
    surfaceContainerLow = Color(0xFF050505), surfaceContainerHighest = Color(0xFF1F1F1F),
    outline = Color.White, outlineVariant = Color(0xFFBDBDBD),
)

private val LightCode = CodeColors(
    background = Color(0xFFF3F6F6), plain = Color(0xFF1F2328), keyword = Color(0xFFCF222E),
    string = Color(0xFF0A3069), comment = Color(0xFF6E7781), number = Color(0xFF0550AE),
    function = Color(0xFF8250DF), type = Color(0xFF953800), annotation = Color(0xFF116329), operator = Color(0xFF57606A),
)
private val DarkCode = CodeColors(
    background = Color(0xFF0F1414), plain = Color(0xFFE6EDF3), keyword = Color(0xFFFF7B72),
    string = Color(0xFFA5D6FF), comment = Color(0xFF8B949E), number = Color(0xFF79C0FF),
    function = Color(0xFFD2A8FF), type = Color(0xFFFFA657), annotation = Color(0xFF7EE787), operator = Color(0xFFB1BAC4),
)
private val SepiaCode = CodeColors(
    background = Color(0xFFEDE3CC), plain = Color(0xFF433422), keyword = Color(0xFF9C3D10),
    string = Color(0xFF5F6B1F), comment = Color(0xFF8C7A63), number = Color(0xFF7A4E9C),
    function = Color(0xFF1E5E7A), type = Color(0xFF8B5A2B), annotation = Color(0xFF3E6B41), operator = Color(0xFF6B5843),
)
private val SolarizedLightCode = CodeColors(
    background = Color(0xFFEEE8D5), plain = Color(0xFF586E75), keyword = Color(0xFF859900),
    string = Color(0xFF2AA198), comment = Color(0xFF93A1A1), number = Color(0xFFD33682),
    function = Color(0xFF268BD2), type = Color(0xFFB58900), annotation = Color(0xFFCB4B16), operator = Color(0xFF657B83),
)
private val SolarizedDarkCode = SolarizedLightCode.copy(background = Color(0xFF073642), plain = Color(0xFF93A1A1), comment = Color(0xFF586E75), operator = Color(0xFF839496))
private val HighContrastCode = CodeColors(
    background = Color(0xFF111111), plain = Color.White, keyword = Color(0xFFFFE500),
    string = Color(0xFF66FFFF), comment = Color(0xFFBDBDBD), number = Color(0xFFFF9EFF),
    function = Color(0xFF8DFF8D), type = Color(0xFFFFB86B), annotation = Color(0xFF8DFF8D), operator = Color.White,
)

private fun tone(accent: Long, onAccent: Long, container: Long, onContainer: Long) =
    Tone(Color(accent), Color(onAccent), Color(container), Color(onContainer))

private val LightReader = ReaderColors(
    success = tone(0xFF1B6E33, 0xFFFFFFFF, 0xFFC9F2CF, 0xFF00210B),
    warning = tone(0xFF8A5100, 0xFFFFFFFF, 0xFFFFE6CC, 0xFF2C1600),
    info = tone(0xFF0B61A4, 0xFFFFFFFF, 0xFFDCE9FA, 0xFF001C38),
    tip = tone(0xFF6B4FA0, 0xFFFFFFFF, 0xFFEEE4FF, 0xFF250059),
)
private val DarkReader = ReaderColors(
    success = tone(0xFF8BD89A, 0xFF00391A, 0xFF0F5226, 0xFFA6F5B4),
    warning = tone(0xFFFFB95C, 0xFF472A00, 0xFF533400, 0xFFFFDDB8),
    info = tone(0xFFA0CAFD, 0xFF003258, 0xFF1A3F60, 0xFFD3E4FF),
    tip = tone(0xFFD3BBFF, 0xFF3B1D71, 0xFF44326B, 0xFFEBDDFF),
)
private val SepiaReader = ReaderColors(
    success = tone(0xFF4E6B1E, 0xFFFFFFFF, 0xFFDDE8BC, 0xFF1C2600),
    warning = tone(0xFF8F4E00, 0xFFFFFFFF, 0xFFF7D9B0, 0xFF2E1500),
    info = tone(0xFF2F5D7C, 0xFFFFFFFF, 0xFFD5E3EA, 0xFF0E2430),
    tip = tone(0xFF6D4A7E, 0xFFFFFFFF, 0xFFEBDCEC, 0xFF2A1135),
)
private val SolarizedLightReader = ReaderColors(
    success = tone(0xFF5E6C00, 0xFFFDF6E3, 0xFFE9EDC4, 0xFF2F3600),
    warning = tone(0xFF8A6500, 0xFFFDF6E3, 0xFFF5E8BE, 0xFF3F2E00),
    info = tone(0xFF1F6FA8, 0xFFFDF6E3, 0xFFD5E7F4, 0xFF073642),
    tip = tone(0xFF5A5FB0, 0xFFFDF6E3, 0xFFE2E2F5, 0xFF262A66),
)
private val SolarizedDarkReader = ReaderColors(
    success = tone(0xFFA9BA1D, 0xFF002B36, 0xFF2F3A05, 0xFFDDE6A0),
    warning = tone(0xFFD9A520, 0xFF002B36, 0xFF4A3800, 0xFFF3DE9C),
    info = tone(0xFF5FB0E8, 0xFF002B36, 0xFF0B4A6F, 0xFFD5E7F4),
    tip = tone(0xFF9A9EE6, 0xFF002B36, 0xFF2E3163, 0xFFE2E2F5),
)
private val HighContrastReader = ReaderColors(
    success = tone(0xFF8DFF8D, 0xFF000000, 0xFF003D00, 0xFFFFFFFF),
    warning = tone(0xFFFFC247, 0xFF000000, 0xFF4A2F00, 0xFFFFFFFF),
    info = tone(0xFF66D9FF, 0xFF000000, 0xFF003247, 0xFFFFFFFF),
    tip = tone(0xFFFFB0FF, 0xFF000000, 0xFF420042, 0xFFFFFFFF),
)
