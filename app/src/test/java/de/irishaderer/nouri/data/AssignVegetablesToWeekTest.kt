package de.irishaderer.nouri.data

import androidx.datastore.preferences.core.preferencesOf
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssignVegetablesToWeekTest {
    private val sunday = LocalDate.of(2026, 12, 20)
    private val monday = LocalDate.of(2026, 12, 21)
    private val thursday = LocalDate.of(2026, 12, 24)

    @Test
    fun sundayWeekBecomesTheOverlappingMondayWeek() = runTest {
        val old = preferencesOf(VEGETABLE_WEEK_KEY to sunday.toEpochDay())
        val migration = AssignVegetablesToWeek(today = thursday)

        assertTrue(migration.shouldMigrate(old))
        val new = migration.migrate(old)

        assertEquals(monday.toEpochDay(), new[VEGETABLE_WEEK_KEY])
        assertFalse(migration.shouldMigrate(new))
    }

    @Test
    fun entriesOfASundayStayInTheWeekThatEndsThatDay() = runTest {
        val old = preferencesOf(VEGETABLE_WEEK_KEY to sunday.toEpochDay())

        val new = AssignVegetablesToWeek(today = sunday).migrate(old)

        assertEquals(monday.minusWeeks(1).toEpochDay(), new[VEGETABLE_WEEK_KEY])
    }

    @Test
    fun entriesWithoutAWeekUseTheDayOfTheCounts() = runTest {
        val old = preferencesOf(COUNT_DAY_KEY to thursday.toEpochDay())

        val new = AssignVegetablesToWeek(today = thursday.plusWeeks(1)).migrate(old)

        assertEquals(monday.toEpochDay(), new[VEGETABLE_WEEK_KEY])
    }
}
