package io.github.terlingua.books.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.terlingua.books.R
import io.github.terlingua.books.domain.SectionRef
import io.github.terlingua.books.feedback.FeedbackButton
import io.github.terlingua.books.ui.components.AppIcons
import io.github.terlingua.books.ui.components.focusRing
import io.github.terlingua.books.ui.theme.LocalReaderColors

@Composable
fun SectionCompleteCard(questionCount: Int, next: SectionRef?, onNavigate: (String) -> Unit, modifier: Modifier = Modifier) {
    val success = LocalReaderColors.current.success
    Surface(
        modifier.fillMaxWidth().testTag("section-complete"),
        shape = RoundedCornerShape(24.dp),
        color = success.container,
        contentColor = success.onContainer,
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(AppIcons.Trophy, contentDescription = null, tint = success.accent, modifier = Modifier.size(40.dp))
            Text(stringResource(R.string.celebrate_section), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(
                pluralStringResource(R.plurals.section_complete_body, questionCount, questionCount),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            next?.let {
                FeedbackButton(
                    onClick = { onNavigate(it.key) },
                    modifier = Modifier.focusRing().testTag("complete-next-section"),
                    colors = ButtonDefaults.buttonColors(containerColor = success.accent, contentColor = success.onAccent),
                ) { Text(stringResource(R.string.section_next_section)) }
            }
        }
    }
}
