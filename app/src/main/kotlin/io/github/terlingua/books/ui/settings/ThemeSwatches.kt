package io.github.terlingua.books.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.ThemeMode
import io.github.terlingua.books.feedback.FeedbackEvent
import io.github.terlingua.books.feedback.rememberFeedbackClick
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.components.horizontalFade
import io.github.terlingua.books.ui.theme.ThemePalette
import io.github.terlingua.books.ui.theme.rememberPalette

@Composable
internal fun ThemeSwatches(selected: ThemeMode, onSelect: (ThemeMode) -> Unit, container: Color) {
    val scroll = rememberScrollState()
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalFade(scroll, container)
            .horizontalScroll(scroll)
            .selectableGroup()
            .testTag("theme-swatches"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ThemeMode.entries.forEach { mode -> ThemeSwatch(mode, mode == selected) { onSelect(mode) } }
    }
}

@Composable
private fun ThemeSwatch(mode: ThemeMode, selected: Boolean, onSelect: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .width(104.dp)
            .focusRing(shape)
            .clip(shape)
            .selectable(selected, role = Role.RadioButton, onClick = rememberFeedbackClick(FeedbackEvent.Toggle, onSelect))
            .padding(4.dp)
            .testTag("theme-${mode.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box {
            Preview(rememberPalette(mode), if (selected) scheme.primary else scheme.outlineVariant, if (selected) 3 else 1)
            if (selected) {
                Icon(
                    AppIcons.Check,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(scheme.primary, CircleShape).padding(4.dp).size(14.dp),
                )
            }
        }
        Text(
            stringResource(mode.label()),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
        )
    }
}

@Composable
private fun Preview(palette: ThemePalette, outline: Color, stroke: Int) {
    val shape = RoundedCornerShape(16.dp)
    val scheme = palette.scheme
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.background)
            .border(stroke.dp, outline, shape)
            .padding(10.dp)
            .clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("Aa", style = MaterialTheme.typography.titleLarge, color = scheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(scheme.primary, scheme.secondary, scheme.tertiary).forEach { Spacer(Modifier.size(14.dp).background(it, CircleShape)) }
        }
        Column(
            Modifier.fillMaxWidth().background(palette.code.background, RoundedCornerShape(6.dp)).padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Bar(palette.code.keyword, 14)
                Bar(palette.code.function, 22)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Bar(palette.code.string, 26)
                Bar(palette.code.number, 10)
            }
        }
    }
}

@Composable
private fun Bar(color: Color, width: Int) = Spacer(Modifier.width(width.dp).height(4.dp).background(color, CircleShape))

internal fun ThemeMode.label(): Int = when (this) {
    ThemeMode.System -> R.string.theme_system
    ThemeMode.Light -> R.string.theme_light
    ThemeMode.Dark -> R.string.theme_dark
    ThemeMode.Sepia -> R.string.theme_sepia
    ThemeMode.SolarizedLight -> R.string.theme_solarized_light
    ThemeMode.SolarizedDark -> R.string.theme_solarized_dark
    ThemeMode.HighContrast -> R.string.theme_high_contrast
}
