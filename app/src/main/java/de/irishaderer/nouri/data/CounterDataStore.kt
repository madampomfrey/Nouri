package de.irishaderer.nouri.data

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import java.time.DayOfWeek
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
    AssignVegetablesToWeek(),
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

/**
 * Ordnet Gemüsesorten älterer Versionen der Woche ab Montag zu. In 2.5 und 2.6 galten sie nur
 * für den Tag der Zähler, in 2.7 begann die Woche am Sonntag.
 */
internal class AssignVegetablesToWeek(
    private val today: LocalDate = LocalDate.now(),
) : DataMigration<Preferences> {
    override suspend fun shouldMigrate(currentData: Preferences): Boolean {
        val week = currentData[VEGETABLE_WEEK_KEY]?.let(LocalDate::ofEpochDay)
        return week == null || week.dayOfWeek != DayOfWeek.MONDAY
    }

    override suspend fun migrate(currentData: Preferences): Preferences =
        currentData.toMutablePreferences().apply {
            val sunday = this[VEGETABLE_WEEK_KEY]?.let(LocalDate::ofEpochDay)
            val day = when {
                sunday != null -> minOf(sunday.plusDays(1), today)
                else -> this[COUNT_DAY_KEY]?.let(LocalDate::ofEpochDay) ?: today
            }
            this[VEGETABLE_WEEK_KEY] = day.startOfWeek().toEpochDay()
        }

    override suspend fun cleanUp() = Unit
}
