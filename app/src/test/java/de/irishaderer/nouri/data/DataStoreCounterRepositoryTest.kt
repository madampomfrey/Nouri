package de.irishaderer.nouri.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreCounterRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.createRepository() = DataStoreCounterRepository(
        PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(folder.root, "counters.preferences_pb")
        },
    )

    @Test
    fun allCountersStartAtZero() = runTest {
        assertEquals(CounterType.entries.associateWith { 0 }, createRepository().counts.first())
    }

    @Test
    fun changesOnlyAffectTheGivenCounter() = runTest {
        val repository = createRepository()

        repeat(3) { repository.increase(CounterType.FRUIT) }
        repository.decrease(CounterType.FRUIT)

        val expected = CounterType.entries.associateWith { 0 } + (CounterType.FRUIT to 2)
        assertEquals(expected, repository.counts.first())
    }

    @Test
    fun countNeverDropsBelowZero() = runTest {
        val repository = createRepository()

        repository.decrease(CounterType.MEAT)
        repository.increase(CounterType.MEAT)

        assertEquals(1, repository.counts.first()[CounterType.MEAT])
    }
}
