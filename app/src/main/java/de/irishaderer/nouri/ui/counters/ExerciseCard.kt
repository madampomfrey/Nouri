package de.irishaderer.nouri.ui.counters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import de.irishaderer.nouri.R
import de.irishaderer.nouri.data.ExerciseSession
import de.irishaderer.nouri.data.Sport
import de.irishaderer.nouri.ui.label
import de.irishaderer.nouri.ui.theme.NouriTheme

/** Heutige Sporteinheiten mit Sportart und Dauer. */
@Composable
internal fun ExerciseCard(
    name: String,
    sessions: List<ExerciseSession>,
    onAdd: (Sport, Int) -> Unit,
    onRemove: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showInput by rememberSaveable { mutableStateOf(false) }

    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = stringResource(R.string.minutes_value, sessions.sumOf { it.minutes }),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            sessions.forEach { session -> SessionRow(session, onRemove = { onRemove(session.id) }) }
            FilledTonalButton(
                onClick = { showInput = true },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Text(stringResource(R.string.session_add))
            }
        }
    }

    if (showInput) {
        SessionDialog(
            onConfirm = { sport, minutes ->
                showInput = false
                onAdd(sport, minutes)
            },
            onDismiss = { showInput = false },
        )
    }
}

@Composable
private fun SessionRow(session: ExerciseSession, onRemove: () -> Unit) {
    val sport = stringResource(session.sport.label)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(sport, Modifier.weight(1f))
        Text(
            text = stringResource(R.string.minutes_value, session.minutes),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        IconButton(onClick = onRemove) {
            Icon(
                painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.session_remove, sport),
            )
        }
    }
}

@Composable
private fun SessionDialog(onConfirm: (Sport, Int) -> Unit, onDismiss: () -> Unit) {
    var sport by rememberSaveable { mutableStateOf<Sport?>(null) }
    var input by rememberSaveable { mutableStateOf("") }
    val minutes = input.toIntOrNull() ?: 0
    val isComplete = sport != null && minutes > 0
    val confirm = { sport?.let { if (minutes > 0) onConfirm(it, minutes) } ?: Unit }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.session_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Sport.entries.forEach { option ->
                        FilterChip(
                            selected = option == sport,
                            onClick = { sport = option },
                            label = { Text(stringResource(option.label)) },
                        )
                    }
                }
                MinutesField(
                    input = input,
                    onInputChange = { input = it },
                    onDone = confirm,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = confirm, enabled = isComplete) {
                Text(stringResource(R.string.minutes_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@PreviewLightDark
@Composable
private fun ExerciseCardPreview() {
    NouriTheme {
        ExerciseCard(
            name = "Sporteinheiten",
            sessions = listOf(ExerciseSession(1, Sport.STRENGTH, 45), ExerciseSession(2, Sport.JOGGING, 30)),
            onAdd = { _, _ -> },
            onRemove = {},
        )
    }
}
