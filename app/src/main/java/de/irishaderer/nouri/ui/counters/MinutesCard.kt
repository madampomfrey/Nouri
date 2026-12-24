package de.irishaderer.nouri.ui.counters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import de.irishaderer.nouri.R
import de.irishaderer.nouri.ui.theme.NouriTheme

private val QuickSteps = listOf(10, 30)

/** Reicht für 999 Minuten auf einmal, also mehr als 16 Stunden. */
private const val MAX_DIGITS = 3

/** Zählt Minuten in festen Schritten oder mit einer frei eingegebenen Zahl. */
@Composable
internal fun MinutesCard(
    name: String,
    minutes: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showInput by rememberSaveable { mutableStateOf(false) }

    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = stringResource(R.string.minutes_value, minutes),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickSteps.forEach { step ->
                    val description = stringResource(R.string.minutes_add_description, step)
                    FilledTonalButton(
                        onClick = { onChange(step) },
                        modifier = Modifier.weight(1f).semantics { contentDescription = description },
                    ) {
                        Text(stringResource(R.string.minutes_step, step))
                    }
                }
                OutlinedButton(onClick = { showInput = true }, modifier = Modifier.weight(1.4f)) {
                    Text(stringResource(R.string.minutes_custom), maxLines = 1)
                }
            }
        }
    }

    if (showInput) {
        MinutesDialog(
            title = name,
            canSubtract = minutes > 0,
            onConfirm = {
                showInput = false
                onChange(it)
            },
            onDismiss = { showInput = false },
        )
    }
}

@Composable
private fun MinutesDialog(
    title: String,
    canSubtract: Boolean,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var input by rememberSaveable { mutableStateOf("") }
    val value = input.toIntOrNull() ?: 0
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            MinutesField(
                input = input,
                onInputChange = { input = it },
                onDone = { if (value > 0) onConfirm(value) },
                modifier = Modifier.focusRequester(focusRequester),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value) }, enabled = value > 0) {
                Text(stringResource(R.string.minutes_add))
            }
        },
        dismissButton = {
            // Damit lassen sich versehentlich eingetragene Minuten korrigieren.
            TextButton(onClick = { onConfirm(-value) }, enabled = value > 0 && canSubtract) {
                Text(stringResource(R.string.minutes_subtract))
            }
        },
    )
}

/** Nimmt nur Ziffern an. */
@Composable
internal fun MinutesField(
    input: String,
    onInputChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = input,
        onValueChange = { text -> onInputChange(text.filter { it in '0'..'9' }.take(MAX_DIGITS)) },
        modifier = modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.minutes_label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

@PreviewLightDark
@Composable
private fun MinutesCardPreview() {
    NouriTheme { MinutesCard(name = "Alltagsbewegung", minutes = 40, onChange = {}) }
}
