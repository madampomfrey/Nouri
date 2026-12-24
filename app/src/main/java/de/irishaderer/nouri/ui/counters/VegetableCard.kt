package de.irishaderer.nouri.ui.counters

import androidx.annotation.StringRes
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
import de.irishaderer.nouri.data.Vegetable
import de.irishaderer.nouri.ui.theme.NouriTheme

/** So viele verschiedene Sorten sollen es pro Woche sein. */
private const val WEEKLY_GOAL = 10

/** Aufklappbare Liste, in der die in dieser Woche gegessenen Gemüsesorten abgehakt werden. */
@Composable
internal fun VegetableCard(
    eaten: Set<Vegetable>,
    onEatenChange: (Vegetable, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }

    Card(modifier.fillMaxWidth()) {
        Header(expanded, eaten.size, onClick = { expanded = !expanded })
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(bottom = 8.dp)) {
                Vegetable.entries.forEach { vegetable ->
                    VegetableRow(
                        name = stringResource(vegetable.label),
                        checked = vegetable in eaten,
                        onCheckedChange = { onEatenChange(vegetable, it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(expanded: Boolean, eatenCount: Int, onClick: () -> Unit) {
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
            Text(stringResource(R.string.vegetables_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(
                    if (eatenCount >= WEEKLY_GOAL) R.string.vegetables_goal_reached else R.string.vegetables_progress,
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
private fun VegetableRow(name: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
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

@get:StringRes
private val Vegetable.label: Int
    get() = when (this) {
        Vegetable.AUBERGINE -> R.string.vegetable_aubergine
        Vegetable.CAULIFLOWER -> R.string.vegetable_cauliflower
        Vegetable.BEANS -> R.string.vegetable_beans
        Vegetable.BROCCOLI -> R.string.vegetable_broccoli
        Vegetable.PEAS -> R.string.vegetable_peas
        Vegetable.GREEN_BEANS -> R.string.vegetable_green_beans
        Vegetable.CUCUMBER -> R.string.vegetable_cucumber
        Vegetable.CARROT -> R.string.vegetable_carrot
        Vegetable.KOHLRABI -> R.string.vegetable_kohlrabi
        Vegetable.PUMPKIN -> R.string.vegetable_pumpkin
        Vegetable.LEEK -> R.string.vegetable_leek
        Vegetable.BELL_PEPPER -> R.string.vegetable_bell_pepper
        Vegetable.MUSHROOMS -> R.string.vegetable_mushrooms
        Vegetable.RED_CABBAGE -> R.string.vegetable_red_cabbage
        Vegetable.LETTUCE -> R.string.vegetable_lettuce
        Vegetable.SPINACH -> R.string.vegetable_spinach
        Vegetable.POINTED_CABBAGE -> R.string.vegetable_pointed_cabbage
        Vegetable.TOMATO -> R.string.vegetable_tomato
        Vegetable.ZUCCHINI -> R.string.vegetable_zucchini
        Vegetable.ONION -> R.string.vegetable_onion
    }

@PreviewLightDark
@Composable
private fun VegetableCardPreview() {
    NouriTheme {
        VegetableCard(setOf(Vegetable.CARROT), { _, _ -> }, initiallyExpanded = true)
    }
}
