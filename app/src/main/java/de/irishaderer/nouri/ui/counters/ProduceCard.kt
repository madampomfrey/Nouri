package de.irishaderer.nouri.ui.counters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import de.irishaderer.nouri.R
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import de.irishaderer.nouri.ui.WEEKLY_GOAL
import de.irishaderer.nouri.ui.label
import de.irishaderer.nouri.ui.theme.NouriTheme
import de.irishaderer.nouri.ui.title

/** Aufklappbare Liste, in der die in dieser Woche gegessenen Sorten einer Art abgehakt werden. */
@Composable
internal fun ProduceCard(
    kind: ProduceKind,
    eaten: Set<Produce>,
    onEatenChange: (Produce, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
) {
    val items = Produce.entries.filter { it.kind == kind }
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }

    Card(modifier.fillMaxWidth()) {
        Header(stringResource(kind.title), expanded, eaten.count { it.kind == kind }, onClick = { expanded = !expanded })
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(bottom = 8.dp)) {
                items.forEach { produce ->
                    ProduceRow(
                        name = stringResource(produce.label),
                        checked = produce in eaten,
                        onCheckedChange = { onEatenChange(produce, it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, expanded: Boolean, eatenCount: Int, onClick: () -> Unit) {
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "arrow")
    val state = stringResource(if (expanded) R.string.list_expanded else R.string.list_collapsed)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = state }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(
                    if (eatenCount >= WEEKLY_GOAL) R.string.produce_goal_reached else R.string.produce_progress,
                    eatenCount,
                    WEEKLY_GOAL,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            LinearProgressIndicator(
                progress = { (eatenCount.toFloat() / WEEKLY_GOAL).coerceAtMost(1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, end = 16.dp),
            )
        }
        Icon(
            painterResource(R.drawable.ic_expand_more),
            contentDescription = null,
            modifier = Modifier.rotate(rotation),
        )
    }
}

@Composable
private fun ProduceRow(name: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(name, style = MaterialTheme.typography.bodyLarge)
    }
}


@PreviewLightDark
@Composable
private fun ProduceCardPreview() {
    NouriTheme {
        ProduceCard(ProduceKind.VEGETABLE, setOf(Produce.CARROT), { _, _ -> }, initiallyExpanded = true)
    }
}
