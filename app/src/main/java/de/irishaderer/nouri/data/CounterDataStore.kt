package de.irishaderer.nouri.data

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalDate

val Context.counterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "counters",
    produceMigrations = ::counterMigrations,
)

internal fun counterMigrations(context: Context): List<DataMigration<Preferences>> = listOf(
    // Version 1 speicherte in zwei SharedPreferences-Dateien.
    SharedPreferencesMigration(
        context = context,
        sharedPreferencesName = "sharedPrefNahrung",
        keysToMigrate = setOf(
            CounterType.VEGETABLES.storageKey,
            CounterType.FRUIT.storageKey,
            CounterType.MEAT.storageKey,
        ),
    ),
    SharedPreferencesMigration(
        context = context,
        sharedPreferencesName = "sharedPrefBewegung",
        keysToMigrate = setOf(CounterType.EXERCISE.storageKey),
    ),
    AssignCountsToToday,
)

/** Bis Version 2.0 hatten die Stände keinen Tag. Sie gelten noch am Tag des Updates. */
private object AssignCountsToToday : DataMigration<Preferences> {
    override suspend fun shouldMigrate(currentData: Preferences) = COUNT_DAY_KEY !in currentData

    override suspend fun migrate(currentData: Preferences): Preferences =
        currentData.toMutablePreferences().apply {
            this[COUNT_DAY_KEY] = LocalDate.now().toEpochDay()
        }

    override suspend fun cleanUp() = Unit
}
