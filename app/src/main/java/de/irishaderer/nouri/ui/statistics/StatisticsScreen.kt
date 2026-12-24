package de.irishaderer.nouri.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.irishaderer.nouri.R
import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.CounterUnit
import de.irishaderer.nouri.data.ExerciseSession
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import de.irishaderer.nouri.data.Sport
import de.irishaderer.nouri.data.WeekStatistics
import de.irishaderer.nouri.ui.MovementGoalCard
import de.irishaderer.nouri.ui.WEEKLY_GOAL
import de.irishaderer.nouri.ui.label
import de.irishaderer.nouri.ui.theme.NouriTheme
import de.irishaderer.nouri.ui.title
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Alle Texte der App sind deutsch, daher auch die Datumsangaben. */
private val DayAndMonth = DateTimeFormatter.ofPattern("d. MMM", Locale.GERMAN)
private val FullDate = DateTimeFormatter.ofPattern("d. MMM yyyy", Locale.GERMAN)

@Composable
fun StatisticsRoute(
    modifier: Modifier = Modifier,
    viewModel: StatisticsViewModel = viewModel(factory = StatisticsViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StatisticsScreen(
        uiState = uiState,
        onPreviousWeek = viewModel::showPreviousWeek,
        onNextWeek = viewModel::showNextWeek,
        modifier = modifier,
    )
}

@Composable
fun StatisticsScreen(
    uiState: StatisticsUiState,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState !is StatisticsUiState.Ready) return
    val week = uiState.week

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "week") { WeekSelector(uiState, onPreviousWeek, onNextWeek) }
            items(CounterType.entries, key = { "count-${it.name}" }) { type ->
                CountCard(type, week, uiState.today)
            }
            item(key = "exercise-minutes") { ExerciseMinutesCard(week, uiState.today) }
            item(key = "movement-goal") { MovementGoalCard(week.movementMinutes) }
            item(key = "varieties") { VarietiesCard(week.varieties) }
            item(key = "all-time") {
                Text(
                    text = stringResource(R.string.statistics_all_time),
                    modifier = Modifier.padding(top = 12.dp).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            items(ProduceKind.entries, key = { "ranking-${it.name}" }) { kind ->
                ProduceRankingCard(kind, uiState.weeksPerProduce)
            }
        }
    }
}

@Composable
private fun WeekSelector(
    state: StatisticsUiState.Ready,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
) {
    val start = state.week.start
    val range = stringResource(
        R.string.week_range,
        start.format(DayAndMonth),
        start.plusDays(6).format(FullDate),
    )
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPreviousWeek, enabled = state.hasPrevious) {
            Icon(painterResource(R.drawable.ic_chevron_left), stringResource(R.string.week_previous))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            if (state.isCurrentWeek) {
                Text(stringResource(R.string.week_current), style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = range,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        IconButton(onClick = onNextWeek, enabled = !state.isCurrentWeek) {
            Icon(painterResource(R.drawable.ic_chevron_right), stringResource(R.string.week_next))
        }
    }
}

@Composable
private fun CountCard(type: CounterType, week: WeekStatistics, today: LocalDate) {
    val counts = week.counts.getValue(type)
    val isMinutes = type.unit == CounterUnit.MINUTES
    ChartCard(
        title = stringResource(type.label),
        total = stringResource(
            if (isMinutes) R.string.statistics_total_minutes else R.string.statistics_total,
            counts.sum(),
        ),
    ) {
        WeekBarChart(week.start, counts, today, if (isMinutes) week.minutesScale() else week.countScale())
    }
}

@Composable
private fun ExerciseMinutesCard(week: WeekStatistics, today: LocalDate) {
    val minutes = week.sessions.map { day -> day.sumOf { it.minutes } }
    ChartCard(
        title = stringResource(R.string.statistics_exercise_minutes),
        total = stringResource(R.string.statistics_total_minutes, minutes.sum()),
    ) {
        WeekBarChart(week.start, minutes, today, week.minutesScale())
        week.sessions.flatten()
            .groupBy { it.sport }
            .mapValues { (_, sessions) -> sessions.size to sessions.sumOf { it.minutes } }
            .entries.sortedByDescending { (_, value) -> value.second }
            .forEach { (sport, value) ->
                Row {
                    Text(stringResource(sport.label), Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.statistics_sport, value.first, value.second),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
    }
}

@Composable
private fun ChartCard(title: String, total: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = total,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            content()
        }
    }
}

@Composable
private fun VarietiesCard(varieties: Map<ProduceKind, Int>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.statistics_varieties), style = MaterialTheme.typography.titleLarge)
            varieties.forEach { (kind, count) ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row {
                        Text(stringResource(kind.title), Modifier.weight(1f))
                        Text(stringResource(R.string.statistics_goal, count, WEEKLY_GOAL))
                    }
                    LinearProgressIndicator(
                        progress = { (count.toFloat() / WEEKLY_GOAL).coerceAtMost(1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

// Alle Diagramme einer Einheit haben denselben Maßstab, damit ihre Balken vergleichbar sind. Die
// Untergrenze verhindert, dass schon ein kleiner Eintrag die volle Höhe bekommt.

private fun WeekStatistics.countScale(): Int =
    maxOf(5, counts.filterKeys { it.unit != CounterUnit.MINUTES }.values.maxOf { it.max() })

private fun WeekStatistics.minutesScale(): Int = maxOf(
    60,
    counts.filterKeys { it.unit == CounterUnit.MINUTES }.values.maxOf { it.max() },
    sessions.maxOf { day -> day.sumOf { it.minutes } },
)

@PreviewLightDark
@Composable
private fun StatisticsScreenPreview() {
    val monday = LocalDate.of(2026, 12, 21)
    NouriTheme {
        StatisticsScreen(
            uiState = StatisticsUiState.Ready(
                week = WeekStatistics(
                    start = monday,
                    counts = CounterType.entries.associateWith { listOf(3, 2, 0, 5, 1, 0, 0) },
                    sessions = List(7) { listOf(ExerciseSession(it.toLong(), Sport.JOGGING, 30)) },
                    varieties = mapOf(ProduceKind.VEGETABLE to 7, ProduceKind.FRUIT to 10),
                ),
                today = monday.plusDays(4),
                hasPrevious = true,
                weeksPerProduce = mapOf(Produce.CARROT to 3, Produce.LEEK to 1),
            ),
            onPreviousWeek = {},
            onNextWeek = {},
        )
    }
}
