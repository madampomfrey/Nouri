package de.irishaderer.nouri.ui.counters

import de.irishaderer.nouri.data.CounterRepository
import de.irishaderer.nouri.data.CounterType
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
    private val repository = FakeCounterRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun isLoadingUntilCountsArrive() = runTest(dispatcher) {
        val viewModel = CountersViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }
        assertEquals(CountersUiState.Loading, viewModel.uiState.value)

        repository.publish()

        assertEquals(
            CountersUiState.Ready(CounterType.entries.associateWith { 0 }),
            viewModel.uiState.value,
        )
    }

    @Test
    fun increaseAndDecreaseUpdateTheState() = runTest(dispatcher) {
        val viewModel = CountersViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.increase(CounterType.EXERCISE)
        viewModel.increase(CounterType.EXERCISE)
        viewModel.decrease(CounterType.EXERCISE)

        val state = viewModel.uiState.value as CountersUiState.Ready
        assertEquals(1, state.counts[CounterType.EXERCISE])
    }
}

private class FakeCounterRepository : CounterRepository {
    private val values = CounterType.entries.associateWith { 0 }.toMutableMap()
    override val counts = MutableSharedFlow<Map<CounterType, Int>>(replay = 1)

    suspend fun publish() = counts.emit(values.toMap())

    override suspend fun increase(type: CounterType) = change(type, 1)

    override suspend fun decrease(type: CounterType) = change(type, -1)

    private suspend fun change(type: CounterType, by: Int) {
        values[type] = values.getValue(type) + by
        publish()
    }
}
