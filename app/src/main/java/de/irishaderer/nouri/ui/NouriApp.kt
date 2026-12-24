package de.irishaderer.nouri.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import de.irishaderer.nouri.R
import de.irishaderer.nouri.data.CounterCategory
import de.irishaderer.nouri.ui.counters.CountersRoute
import de.irishaderer.nouri.ui.statistics.StatisticsRoute

private enum class Destination(@StringRes val label: Int, @DrawableRes val icon: Int) {
    FOOD(R.string.tab_food, R.drawable.ic_ramen_dining),
    MOVEMENT(R.string.tab_movement, R.drawable.ic_directions_run),
    STATISTICS(R.string.tab_statistics, R.drawable.ic_bar_chart),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NouriApp() {
    var current by rememberSaveable { mutableStateOf(Destination.FOOD) }

    // Zeigt je nach Fenstergröße eine Leiste unten oder an der Seite.
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            Destination.entries.forEach { destination ->
                item(
                    selected = destination == current,
                    onClick = { current = destination },
                    icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                    label = { Text(stringResource(destination.label)) },
                )
            }
        },
    ) {
        Scaffold(
            topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        ) { innerPadding ->
            val modifier = Modifier.padding(innerPadding)
            when (current) {
                Destination.FOOD -> CountersRoute(CounterCategory.FOOD, modifier)
                Destination.MOVEMENT -> CountersRoute(CounterCategory.MOVEMENT, modifier)
                Destination.STATISTICS -> StatisticsRoute(modifier)
            }
        }
    }
}
