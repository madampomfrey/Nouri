package de.irishaderer.nouri.ui.counters

import de.irishaderer.nouri.data.CounterType
import de.irishaderer.nouri.data.ExerciseSession
import de.irishaderer.nouri.data.TrackingData
import de.irishaderer.nouri.data.TrackingRepository
import de.irishaderer.nouri.data.Produce
import de.irishaderer.nouri.data.Sport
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
    private val repository = FakeTrackingRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun isLoadingUntilDataArrives() = runTest(dispatcher) {
        val viewModel = CountersViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }
        assertEquals(CountersUiState.Loading, viewModel.uiState.value)

        repository.update { it }

        assertEquals(CountersUiState.Ready(TrackingData()), viewModel.uiState.value)
    }

    @Test
    fun actionsUpdateTheState() = runTest(dispatcher) {
        val viewModel = CountersViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.change(CounterType.EXERCISE, 1)
        viewModel.change(CounterType.EXERCISE, 1)
        viewModel.change(CounterType.EXERCISE, -1)
        viewModel.setEaten(Produce.CARROT, true)
        viewModel.addSession(Sport.CARDIO, 20)
        viewModel.addSession(Sport.HIIT, 15)
        viewModel.removeSession(1)

        val data = (viewModel.uiState.value as CountersUiState.Ready).data
        assertEquals(1, data.counts[CounterType.EXERCISE])
        assertEquals(setOf(Produce.CARROT), data.eatenProduce)
        assertEquals(listOf(ExerciseSession(2, Sport.HIIT, 15)), data.sessions)
    }
}

private class FakeTrackingRepository : TrackingRepository {
    private var current = TrackingData()
    override val data = MutableSharedFlow<TrackingData>(replay = 1)

    suspend fun update(transform: (TrackingData) -> TrackingData) {
        current = transform(current)
        data.emit(current)
    }

    override suspend fun setEaten(produce: Produce, eaten: Boolean) = update {
        it.copy(
            eatenProduce = if (eaten) it.eatenProduce + produce else it.eatenProduce - produce,
        )
    }

    override suspend fun addSession(sport: Sport, minutes: Int) = update {
        it.copy(sessions = it.sessions + ExerciseSession(it.sessions.size + 1L, sport, minutes))
    }

    override suspend fun removeSession(id: Long) = update {
        it.copy(sessions = it.sessions.filter { session -> session.id != id })
    }

    override suspend fun change(type: CounterType, by: Int) = update {
        it.copy(counts = it.counts + (type to it.counts.getValue(type) + by))
    }
}
