package de.irishaderer.nouri.data

import java.time.LocalDate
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
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RoomTrackingRepositoryTest {
    private val allZero = CounterType.entries.associateWith { 0 }

    /** Die Uhr startet an einem Donnerstag um 22 Uhr und folgt der virtuellen Zeit des Tests. */
    private fun TestScope.createRepository() = RoomTrackingRepository(
        dao = FakeTrackingDao(),
        now = { LocalDateTime.of(2026, 12, 24, 22, 0).plus(currentTime, ChronoUnit.MILLIS) },
    )

    @Test
    fun allCountersStartAtZero() = runTest {
        assertEquals(allZero, createRepository().data.first().counts)
    }

    @Test
    fun changesOnlyAffectTheGivenCounter() = runTest {
        val repository = createRepository()

        repeat(3) { repository.change(CounterType.FRUIT, 1) }
        repository.change(CounterType.FRUIT, -1)

        assertEquals(allZero + (CounterType.FRUIT to 2), repository.data.first().counts)
    }

    @Test
    fun countNeverDropsBelowZero() = runTest {
        val repository = createRepository()

        repository.change(CounterType.MEAT, -1)
        repository.change(CounterType.MEAT, 1)

        assertEquals(1, repository.data.first().counts[CounterType.MEAT])
    }

    @Test
    fun countsAreKeptUntilMidnight() = runTest {
        val repository = createRepository()
        repository.change(CounterType.FRUIT, 1)

        delay(1.hours)

        assertEquals(allZero + (CounterType.FRUIT to 1), repository.data.first().counts)
    }

    @Test
    fun countsResetAtMidnightWhileObserved() = runTest {
        val repository = createRepository()
        repository.change(CounterType.FRUIT, 1)
        val seen = mutableListOf<Int?>()
        backgroundScope.launch { repository.data.collect { seen += it.counts[CounterType.FRUIT] } }

        delay(3.hours)

        assertEquals(listOf<Int?>(1, 0), seen)
    }

    @Test
    fun firstChangeOfANewDayDropsAllOldCounts() = runTest {
        val repository = createRepository()
        repeat(3) { repository.change(CounterType.FRUIT, 1) }
        repository.change(CounterType.MEAT, 1)

        delay(3.hours)
        repository.change(CounterType.FRUIT, 1)

        assertEquals(allZero + (CounterType.FRUIT to 1), repository.data.first().counts)
    }

    @Test
    fun vegetablesCanBeCheckedAndUnchecked() = runTest {
        val repository = createRepository()

        repository.setEaten(Produce.CARROT, true)
        repository.setEaten(Produce.LEEK, true)
        repository.setEaten(Produce.CARROT, false)

        assertEquals(TrackingData(eatenProduce = setOf(Produce.LEEK)), repository.data.first())
    }

    @Test
    fun vegetablesAreKeptUntilSundayNightWhileCountsReset() = runTest {
        val repository = createRepository()
        repository.setEaten(Produce.CARROT, true)
        repository.change(CounterType.FRUIT, 1)

        // Donnerstag 22 Uhr bis Sonntag 23 Uhr
        delay(73.hours)
        repository.change(CounterType.MEAT, 1)

        assertEquals(
            TrackingData(allZero + (CounterType.MEAT to 1), setOf(Produce.CARROT)),
            repository.data.first(),
        )
    }

    @Test
    fun vegetablesResetWhenMondayStarts() = runTest {
        val repository = createRepository()
        repository.setEaten(Produce.CARROT, true)

        // Montag 1 Uhr
        delay(75.hours)
        assertEquals(TrackingData(), repository.data.first())

        repository.setEaten(Produce.LEEK, true)
        assertEquals(setOf(Produce.LEEK), repository.data.first().eatenProduce)
    }

    @Test
    fun pastDaysStayInTheStatistics() = runTest {
        val repository = createRepository()
        val monday = LocalDate.of(2026, 12, 21)
        assertEquals(null, repository.firstWeek.first())

        // Donnerstag, Freitag und der folgende Montag
        repeat(2) { repository.change(CounterType.FRUIT, 1) }
        repository.setEaten(Produce.CARROT, true)
        repository.setEaten(Produce.APPLE, true)
        delay(3.hours)
        repository.change(CounterType.FRUIT, 1)
        delay(72.hours)
        repository.change(CounterType.FRUIT, 1)

        val lastWeek = repository.week(monday).first()
        assertEquals(listOf(0, 0, 0, 2, 1, 0, 0), lastWeek.counts[CounterType.FRUIT])
        assertEquals(mapOf(ProduceKind.VEGETABLE to 1, ProduceKind.FRUIT to 1), lastWeek.varieties)
        val thisWeek = repository.week(monday.plusWeeks(1)).first()
        assertEquals(listOf(1, 0, 0, 0, 0, 0, 0), thisWeek.counts[CounterType.FRUIT])
        assertEquals(mapOf(ProduceKind.VEGETABLE to 0, ProduceKind.FRUIT to 0), thisWeek.varieties)
        assertEquals(monday, repository.firstWeek.first())
    }

    @Test
    fun legacyDataIsImportedOnceBeforeTheFirstChange() = runTest {
        val dao = FakeTrackingDao()
        val today = LocalDate.of(2026, 12, 24)
        var imports = 0
        val repository = RoomTrackingRepository(
            dao = dao,
            importLegacy = {
                imports++
                dao.insertCounts(listOf(DailyCount(today.toEpochDay(), CounterType.MEAT.storageKey, 4)))
            },
            now = { today.atTime(12, 0) },
        )

        repository.change(CounterType.MEAT, 1)

        assertEquals(5, repository.data.first().counts[CounterType.MEAT])
        assertEquals(1, imports)
    }

    @Test
    fun weeksPerProduceCoversAllWeeks() = runTest {
        val repository = createRepository()
        repository.setEaten(Produce.CARROT, true)
        repository.setEaten(Produce.APPLE, true)
        delay(75.hours)
        repository.setEaten(Produce.CARROT, true)

        assertEquals(mapOf(Produce.CARROT to 2, Produce.APPLE to 1), repository.weeksPerProduce.first())
    }

    @Test
    fun minutesAddUpAndSubtractingStopsAtZero() = runTest {
        val repository = createRepository()
        suspend fun minutes() = repository.data.first().counts[CounterType.EVERYDAY_MOVEMENT]

        listOf(10, 30, 45).forEach { repository.change(CounterType.EVERYDAY_MOVEMENT, it) }
        assertEquals(85, minutes())

        repository.change(CounterType.EVERYDAY_MOVEMENT, -100)
        assertEquals(0, minutes())
    }

    @Test
    fun sessionsBelongToTheirDayAndCountInTheStatistics() = runTest {
        val repository = createRepository()
        val monday = LocalDate.of(2026, 12, 21)
        // Einheit aus einer Version ohne Sportarten
        repository.change(CounterType.EXERCISE, 1)
        repository.addSession(Sport.JOGGING, 30)
        repository.addSession(Sport.HIIT, 20)
        repository.removeSession(repository.data.first().sessions.last().id)
        assertEquals(listOf(ExerciseSession(1, Sport.JOGGING, 30)), repository.data.first().sessions)

        // Freitag 1 Uhr
        delay(3.hours)
        assertEquals(emptyList<ExerciseSession>(), repository.data.first().sessions)
        repository.addSession(Sport.SWIMMING, 45)

        val week = repository.week(monday).first()
        assertEquals(listOf(0, 0, 0, 2, 1, 0, 0), week.counts[CounterType.EXERCISE])
        assertEquals(listOf(0, 0, 0, 30, 45, 0, 0), week.sessions.map { day -> day.sumOf { it.minutes } })
    }

    @Test
    fun movementMinutesAddUpOverTheWeekAndRestartOnMonday() = runTest {
        val repository = createRepository()
        suspend fun minutes() = repository.data.first().movementMinutesThisWeek

        repository.change(CounterType.EVERYDAY_MOVEMENT, 40)
        repository.addSession(Sport.JOGGING, 30)
        repository.change(CounterType.FRUIT, 3)
        // Freitag 1 Uhr
        delay(3.hours)
        repository.addSession(Sport.HIIT, 20)
        assertEquals(90, minutes())

        // Montag 1 Uhr
        delay(72.hours)
        assertEquals(0, minutes())
        assertEquals(90, repository.week(LocalDate.of(2026, 12, 21)).first().movementMinutes)
    }
}
