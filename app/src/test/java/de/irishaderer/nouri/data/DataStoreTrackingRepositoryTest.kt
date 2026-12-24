package de.irishaderer.nouri.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreTrackingRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val allZero = CounterType.entries.associateWith { 0 }

    /** Die Uhr startet an einem Donnerstag um 22 Uhr und folgt der virtuellen Zeit des Tests. */
    private fun TestScope.createRepository() = DataStoreTrackingRepository(
        dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(folder.root, "counters.preferences_pb")
        },
        now = { LocalDateTime.of(2026, 12, 24, 22, 0).plus(currentTime, ChronoUnit.MILLIS) },
    )

    @Test
    fun allCountersStartAtZero() = runTest {
        assertEquals(allZero, createRepository().data.first().counts)
    }

    @Test
    fun changesOnlyAffectTheGivenCounter() = runTest {
        val repository = createRepository()

        repeat(3) { repository.increase(CounterType.FRUIT) }
        repository.decrease(CounterType.FRUIT)

        assertEquals(allZero + (CounterType.FRUIT to 2), repository.data.first().counts)
    }

    @Test
    fun countNeverDropsBelowZero() = runTest {
        val repository = createRepository()

        repository.decrease(CounterType.MEAT)
        repository.increase(CounterType.MEAT)

        assertEquals(1, repository.data.first().counts[CounterType.MEAT])
    }

    @Test
    fun countsAreKeptUntilMidnight() = runTest {
        val repository = createRepository()
        repository.increase(CounterType.FRUIT)

        delay(1.hours)

        assertEquals(allZero + (CounterType.FRUIT to 1), repository.data.first().counts)
    }

    @Test
    fun countsResetAtMidnightWhileObserved() = runTest {
        val repository = createRepository()
        repository.increase(CounterType.FRUIT)
        val seen = mutableListOf<Int?>()
        backgroundScope.launch { repository.data.collect { seen += it.counts[CounterType.FRUIT] } }

        delay(3.hours)

        assertEquals(listOf<Int?>(1, 0), seen)
    }

    @Test
    fun firstChangeOfANewDayDropsAllOldCounts() = runTest {
        val repository = createRepository()
        repeat(3) { repository.increase(CounterType.FRUIT) }
        repository.increase(CounterType.MEAT)

        delay(3.hours)
        repository.increase(CounterType.FRUIT)

        assertEquals(allZero + (CounterType.FRUIT to 1), repository.data.first().counts)
    }

    @Test
    fun vegetablesCanBeCheckedAndUnchecked() = runTest {
        val repository = createRepository()

        repository.setEaten(Vegetable.CARROT, true)
        repository.setEaten(Vegetable.LEEK, true)
        repository.setEaten(Vegetable.CARROT, false)

        assertEquals(TrackingData(eatenVegetables = setOf(Vegetable.LEEK)), repository.data.first())
    }

    @Test
    fun vegetablesAreKeptUntilSaturdayNightWhileCountsReset() = runTest {
        val repository = createRepository()
        repository.setEaten(Vegetable.CARROT, true)
        repository.increase(CounterType.FRUIT)

        // Donnerstag 22 Uhr bis Samstag 23 Uhr
        delay(49.hours)
        repository.increase(CounterType.MEAT)

        assertEquals(
            TrackingData(allZero + (CounterType.MEAT to 1), setOf(Vegetable.CARROT)),
            repository.data.first(),
        )
    }

    @Test
    fun vegetablesResetWhenSundayStarts() = runTest {
        val repository = createRepository()
        repository.setEaten(Vegetable.CARROT, true)

        // Sonntag 1 Uhr
        delay(51.hours)
        assertEquals(TrackingData(), repository.data.first())

        repository.setEaten(Vegetable.LEEK, true)
        assertEquals(setOf(Vegetable.LEEK), repository.data.first().eatenVegetables)
    }
}
