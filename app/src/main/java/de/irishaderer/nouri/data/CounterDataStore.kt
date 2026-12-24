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
    AssignVegetablesToWeek,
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

/** In Version 2.5 und 2.6 galten die Gemüsesorten nur für den Tag der Zähler. */
private object AssignVegetablesToWeek : DataMigration<Preferences> {
    override suspend fun shouldMigrate(currentData: Preferences) = VEGETABLE_WEEK_KEY !in currentData

    override suspend fun migrate(currentData: Preferences): Preferences =
        currentData.toMutablePreferences().apply {
            val day = this[COUNT_DAY_KEY]?.let(LocalDate::ofEpochDay) ?: LocalDate.now()
            this[VEGETABLE_WEEK_KEY] = day.startOfWeek().toEpochDay()
        }

    override suspend fun cleanUp() = Unit
}
