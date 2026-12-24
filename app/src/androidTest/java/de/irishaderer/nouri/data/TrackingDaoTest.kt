package de.irishaderer.nouri.data

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class TrackingDaoTest {
    private val database = Room.inMemoryDatabaseBuilder<TrackingDatabase>(
        InstrumentationRegistry.getInstrumentation().targetContext,
    ).setDriver(AndroidSQLiteDriver()).build()
    private val dao = database.trackingDao()

    @After
    fun close() = database.close()

    @Test
    fun countsAreStoredPerDayAndNeverNegative() = runTest {
        dao.changeCount(10, "Obst", -1)
        dao.changeCount(10, "Obst", 1)
        dao.changeCount(10, "Obst", 1)
        dao.changeCount(11, "Obst", 1)

        assertEquals(listOf(DailyCount(10, "Obst", 2)), dao.counts(10, 10).first())
        assertEquals(2, dao.counts(10, 11).first().size)
    }

    @Test
    fun existingEntriesAreNotOverwrittenByAnImport() = runTest {
        dao.changeCount(10, "Obst", 1)
        dao.insertCounts(listOf(DailyCount(10, "Obst", 9), DailyCount(10, "Sport", 2)))

        assertEquals(mapOf("Obst" to 1, "Sport" to 2), dao.counts(10, 10).first().associate { it.type to it.count })
    }

    @Test
    fun produceBelongsToItsWeek() = runTest {
        dao.insertEaten(listOf(EatenProduce(7, "CARROT"), EatenProduce(14, "CARROT"), EatenProduce(14, "APPLE")))
        dao.deleteEaten(14, "CARROT")

        assertEquals(listOf("CARROT"), dao.eatenNames(7).first())
        assertEquals(listOf("APPLE"), dao.eatenNames(14).first())
    }

    @Test
    fun firstDayIgnoresEmptyCounts() = runTest {
        assertEquals(null, dao.firstDay().first())
        dao.changeCount(5, "Obst", -1)
        dao.changeCount(20, "Obst", 1)
        assertEquals(20L, dao.firstDay().first())
        dao.insertEaten(listOf(EatenProduce(14, "APPLE")))
        assertEquals(14L, dao.firstDay().first())
    }

    @Test
    fun weeksAreCountedPerProduce() = runTest {
        dao.insertEaten(listOf(EatenProduce(7, "CARROT"), EatenProduce(14, "CARROT"), EatenProduce(14, "APPLE")))

        assertEquals(
            setOf(ProduceWeeks("CARROT", 2), ProduceWeeks("APPLE", 1)),
            dao.weeksPerProduce().first().toSet(),
        )
    }

    @Test
    fun sessionsAreStoredAndRemovedIndividually() = runTest {
        repeat(2) { dao.insertSession(StoredSession(day = 10, sport = "HIIT", minutes = 20)) }
        dao.insertSession(StoredSession(day = 11, sport = "CARDIO", minutes = 30))
        assertEquals(10L, dao.firstDay().first())

        dao.deleteSession(dao.sessions(10, 10).first().first().id)

        assertEquals(listOf("HIIT" to 20, "CARDIO" to 30), dao.sessions(10, 11).first().map { it.sport to it.minutes })
    }
}
