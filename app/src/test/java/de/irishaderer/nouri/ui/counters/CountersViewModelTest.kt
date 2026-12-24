package de.irishaderer.nouri.ui.counters

import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.DailyLog
import de.irishaderer.nouri.data.DailyLogRepository
import de.irishaderer.nouri.data.Vegetable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CountersViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeDailyLogRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun isLoadingUntilTheLogArrives() = runTest(dispatcher) {
        val viewModel = CountersViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }
        assertEquals(CountersUiState.Loading, viewModel.uiState.value)

        repository.update { it }

        assertEquals(CountersUiState.Ready(DailyLog()), viewModel.uiState.value)
    }

    @Test
    fun actionsUpdateTheState() = runTest(dispatcher) {
        val viewModel = CountersViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.increase(CounterType.EXERCISE)
        viewModel.increase(CounterType.EXERCISE)
        viewModel.decrease(CounterType.EXERCISE)
        viewModel.setEaten(Vegetable.CARROT, true)

        val log = (viewModel.uiState.value as CountersUiState.Ready).log
        assertEquals(1, log.counts[CounterType.EXERCISE])
        assertEquals(setOf(Vegetable.CARROT), log.eatenVegetables)
    }
}

private class FakeDailyLogRepository : DailyLogRepository {
    private var log = DailyLog()
    override val today = MutableSharedFlow<DailyLog>(replay = 1)

    suspend fun update(transform: (DailyLog) -> DailyLog) {
        log = transform(log)
        today.emit(log)
    }

    override suspend fun increase(type: CounterType) = change(type, 1)

    override suspend fun decrease(type: CounterType) = change(type, -1)

    override suspend fun setEaten(vegetable: Vegetable, eaten: Boolean) = update {
        it.copy(
            eatenVegetables = if (eaten) it.eatenVegetables + vegetable else it.eatenVegetables - vegetable,
        )
    }

    private suspend fun change(type: CounterType, by: Int) = update {
        it.copy(counts = it.counts + (type to it.counts.getValue(type) + by))
    }
}
