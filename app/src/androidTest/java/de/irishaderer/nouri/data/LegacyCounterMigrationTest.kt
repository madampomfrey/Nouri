package de.irishaderer.nouri.data

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LegacyCounterMigrationTest {
    private val context = TestPrefixContext(InstrumentationRegistry.getInstrumentation().targetContext)
    private val file = File(context.cacheDir, "migration-test.preferences_pb")

    @After
    fun cleanUp() {
        file.delete()
        context.deleteSharedPreferences("sharedPrefNahrung")
        context.deleteSharedPreferences("sharedPrefBewegung")
    }

    @Test
    fun countsFromVersion1AreKept() = runTest {
        context.getSharedPreferences("sharedPrefNahrung", Context.MODE_PRIVATE).edit()
            .putInt("Gemüse", 5).putInt("Obst", 3).putInt("Fleisch", 1).commit()
        context.getSharedPreferences("sharedPrefBewegung", Context.MODE_PRIVATE).edit()
            .putInt("Sport", 2).commit()

        val dataStore = PreferenceDataStoreFactory.create(
            migrations = legacyMigrations(context),
            scope = backgroundScope,
        ) { file }

        val stored = dataStore.data.first()
        assertEquals(
            mapOf(
                CounterType.VEGETABLES to 5,
                CounterType.FRUIT to 3,
                CounterType.MEAT to 1,
                CounterType.EXERCISE to 2,
            ),
            (CounterType.entries - CounterType.EVERYDAY_MOVEMENT).associateWith { stored[intPreferencesKey(it.storageKey)] },
        )
    }
}

/** Trennt die Testdaten von den echten Ständen der installierten App. */
private class TestPrefixContext(base: Context) : ContextWrapper(base) {
    override fun getApplicationContext(): Context = this

    override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
        super.getSharedPreferences("test-$name", mode)

    override fun deleteSharedPreferences(name: String): Boolean =
        super.deleteSharedPreferences("test-$name")
}
