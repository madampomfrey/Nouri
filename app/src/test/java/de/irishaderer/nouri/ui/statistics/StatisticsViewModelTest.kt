package de.irishaderer.nouri.ui.statistics

import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.ProduceKind
import de.irishaderer.nouri.data.StatisticsRepository
import de.irishaderer.nouri.data.WeekStatistics
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val monday = LocalDate.of(2026, 12, 21)
    private val repository = FakeStatisticsRepository(today = monday.plusDays(3), firstWeek = monday.minusWeeks(1))

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.createViewModel() = StatisticsViewModel(repository).also {
        backgroundScope.launch { it.uiState.collect {} }
    }

    private val StatisticsViewModel.ready get() = uiState.value as StatisticsUiState.Ready

    @Test
    fun navigationStaysBetweenFirstAndCurrentWeek() = runTest(dispatcher) {
        val viewModel = createViewModel()
        assertEquals(monday, viewModel.ready.week.start)
        assertTrue(viewModel.ready.isCurrentWeek)

        viewModel.showNextWeek()
        assertEquals(monday, viewModel.ready.week.start)

        repeat(2) { viewModel.showPreviousWeek() }
        assertEquals(monday.minusWeeks(1), viewModel.ready.week.start)
        assertFalse(viewModel.ready.hasPrevious)

        viewModel.showNextWeek()
        assertTrue(viewModel.ready.isCurrentWeek)
    }

    @Test
    fun currentWeekFollowsTheDate() = runTest(dispatcher) {
        val viewModel = createViewModel()

        repository.today.value = monday.plusWeeks(1)

        assertEquals(monday.plusWeeks(1), viewModel.ready.week.start)
    }
}

private class FakeStatisticsRepository(today: LocalDate, firstWeek: LocalDate) : StatisticsRepository {
    override val today = MutableStateFlow(today)
    override val firstWeek = flowOf(firstWeek)
    override val weeksPerProduce = flowOf(emptyMap<Produce, Int>())

    override fun week(start: LocalDate) = flowOf(
        WeekStatistics(
            start = start,
            counts = CounterType.entries.associateWith { List(7) { 0 } },
            sessions = List(7) { emptyList() },
            varieties = ProduceKind.entries.associateWith { 0 },
        ),
    )
}
