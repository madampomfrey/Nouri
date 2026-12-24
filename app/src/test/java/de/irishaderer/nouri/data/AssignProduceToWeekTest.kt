package de.irishaderer.nouri.data

import androidx.datastore.preferences.core.preferencesOf
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssignProduceToWeekTest {
    private val sunday = LocalDate.of(2026, 12, 20)
    private val monday = LocalDate.of(2026, 12, 21)
    private val thursday = LocalDate.of(2026, 12, 24)

    @Test
    fun sundayWeekBecomesTheOverlappingMondayWeek() = runTest {
        val old = preferencesOf(PRODUCE_WEEK_KEY to sunday.toEpochDay())
        val migration = AssignProduceToWeek(today = thursday)

        assertTrue(migration.shouldMigrate(old))
        val new = migration.migrate(old)

        assertEquals(monday.toEpochDay(), new[PRODUCE_WEEK_KEY])
        assertFalse(migration.shouldMigrate(new))
    }

    @Test
    fun entriesOfASundayStayInTheWeekThatEndsThatDay() = runTest {
        val old = preferencesOf(PRODUCE_WEEK_KEY to sunday.toEpochDay())

        val new = AssignProduceToWeek(today = sunday).migrate(old)

        assertEquals(monday.minusWeeks(1).toEpochDay(), new[PRODUCE_WEEK_KEY])
    }

    @Test
    fun entriesWithoutAWeekUseTheDayOfTheCounts() = runTest {
        val old = preferencesOf(COUNT_DAY_KEY to thursday.toEpochDay())

        val new = AssignProduceToWeek(today = thursday.plusWeeks(1)).migrate(old)

        assertEquals(monday.toEpochDay(), new[PRODUCE_WEEK_KEY])
    }
}
