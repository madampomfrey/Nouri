package de.irishaderer.nouri.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import de.irishaderer.nouri.R
import de.irishaderer.nouri.ui.theme.NouriTheme

/** Die WHO empfiehlt Erwachsenen mindestens 150 Minuten moderate Bewegung pro Woche. */
internal const val WEEKLY_MOVEMENT_GOAL = 150

/** Fortschritt zum Wochenziel, Alltagsbewegung und Sport zusammen. */
@Composable
internal fun MovementGoalCard(minutes: Int, modifier: Modifier = Modifier) {
    val text = if (minutes >= WEEKLY_MOVEMENT_GOAL) R.string.movement_goal_reached else R.string.movement_goal_progress
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.movement_goal_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(text, minutes, WEEKLY_MOVEMENT_GOAL),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            LinearProgressIndicator(
                progress = { (minutes.toFloat() / WEEKLY_MOVEMENT_GOAL).coerceAtMost(1f) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MovementGoalCardPreview() {
    NouriTheme { MovementGoalCard(minutes = 85) }
}
