package de.irishaderer.nouri.ui.counters

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.irishaderer.nouri.R
import de.irishaderer.nouri.data.CounterCategory
import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.TrackingData
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import de.irishaderer.nouri.ui.theme.NouriTheme

@Composable
fun CountersRoute(
    category: CounterCategory,
    modifier: Modifier = Modifier,
    viewModel: CountersViewModel = viewModel(factory = CountersViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CountersScreen(
        category = category,
        uiState = uiState,
        onIncrease = viewModel::increase,
        onDecrease = viewModel::decrease,
        onEatenChange = viewModel::setEaten,
        modifier = modifier,
    )
}

@Composable
fun CountersScreen(
    category: CounterCategory,
    uiState: CountersUiState,
    onIncrease: (CounterType) -> Unit,
    onDecrease: (CounterType) -> Unit,
    onEatenChange: (Produce, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when (uiState) {
            // Das Laden dauert nur einen Moment, eine Anzeige würde nur flackern.
            CountersUiState.Loading -> Unit

            is CountersUiState.Ready -> LazyColumn(
                modifier = Modifier.widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(CounterType.entries.filter { it.category == category }, key = { it.name }) { type ->
                    CounterCard(
                        name = stringResource(type.label),
                        count = uiState.data.counts.getValue(type),
                        onIncrease = { onIncrease(type) },
                        onDecrease = { onDecrease(type) },
                    )
                }
                if (category == CounterCategory.FOOD) {
                    items(ProduceKind.entries, key = { "produce-${it.name}" }) { kind ->
                        ProduceCard(kind, uiState.data.eatenProduce, onEatenChange)
                    }
                }
            }
        }
    }
}

@Composable
private fun CounterCard(
    name: String,
    count: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            FilledTonalIconButton(onClick = onDecrease, enabled = count > 0) {
                Icon(
                    painterResource(R.drawable.ic_remove),
                    contentDescription = stringResource(R.string.counter_decrease, name),
                )
            }
            Text(
                text = count.toString(),
                modifier = Modifier.widthIn(min = 56.dp),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            FilledIconButton(onClick = onIncrease) {
                Icon(
                    painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.counter_increase, name),
                )
            }
        }
    }
}

@get:StringRes
private val CounterType.label: Int
    get() = when (this) {
        CounterType.VEGETABLES -> R.string.counter_vegetables
        CounterType.FRUIT -> R.string.counter_fruit
        CounterType.MEAT -> R.string.counter_meat
        CounterType.EXERCISE -> R.string.counter_exercise
    }

@PreviewLightDark
@Composable
private fun CountersScreenPreview() {
    NouriTheme {
        CountersScreen(
            category = CounterCategory.FOOD,
            uiState = CountersUiState.Ready(TrackingData(CounterType.entries.associateWith { it.ordinal })),
            onIncrease = {},
            onDecrease = {},
            onEatenChange = { _, _ -> },
        )
    }
}
