package de.irishaderer.nouri.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LegacyDataStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun entriesAreMovedToTheDatabase() = runTest {
        val monday = LocalDate.of(2026, 12, 21).toEpochDay()
        val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(folder.root, "legacy.preferences_pb")
        }
        dataStore.edit {
            it[COUNT_DAY_KEY] = monday + 3
            it[intPreferencesKey("Obst")] = 2
            it[intPreferencesKey("Sport")] = 0
            it[PRODUCE_WEEK_KEY] = monday
            it[EATEN_PRODUCE_KEY] = setOf("CARROT", "APPLE")
        }
        val dao = FakeTrackingDao()

        dataStore.moveTo(dao)

        assertEquals(listOf(DailyCount(monday + 3, "Obst", 2)), dao.counts(monday, monday + 6).first())
        assertEquals(setOf("CARROT", "APPLE"), dao.eatenNames(monday).first().toSet())
        assertTrue(dataStore.data.first().asMap().isEmpty())
    }
}
