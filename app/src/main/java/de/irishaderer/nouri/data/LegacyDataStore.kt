package de.irishaderer.nouri.data

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.first

/** Speicher bis Version 2.9. Wird nur noch gelesen, um die Einträge zu übernehmen. */
val Context.legacyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "counters",
    produceMigrations = ::legacyMigrations,
)

internal fun legacyMigrations(context: Context): List<DataMigration<Preferences>> = listOf(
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
    AssignProduceToWeek(),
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
internal class AssignProduceToWeek(
    private val today: LocalDate = LocalDate.now(),
) : DataMigration<Preferences> {
    override suspend fun shouldMigrate(currentData: Preferences): Boolean {
        val week = currentData[PRODUCE_WEEK_KEY]?.let(LocalDate::ofEpochDay)
        return week == null || week.dayOfWeek != DayOfWeek.MONDAY
    }

    override suspend fun migrate(currentData: Preferences): Preferences =
        currentData.toMutablePreferences().apply {
            val sunday = this[PRODUCE_WEEK_KEY]?.let(LocalDate::ofEpochDay)
            val day = when {
                sunday != null -> minOf(sunday.plusDays(1), today)
                else -> this[COUNT_DAY_KEY]?.let(LocalDate::ofEpochDay) ?: today
            }
            this[PRODUCE_WEEK_KEY] = day.startOfWeek().toEpochDay()
        }

    override suspend fun cleanUp() = Unit
}

/** Überträgt die alten Einträge in die Datenbank und leert danach den alten Speicher. */
internal suspend fun DataStore<Preferences>.moveTo(dao: TrackingDao) {
    val old = data.first()
    val day = old[COUNT_DAY_KEY]
    val counts = CounterType.entries.mapNotNull { type ->
        val count = old[intPreferencesKey(type.storageKey)] ?: 0
        if (day != null && count > 0) DailyCount(day, type.storageKey, count) else null
    }
    val week = old[PRODUCE_WEEK_KEY]
    val produce = old[EATEN_PRODUCE_KEY].orEmpty().mapNotNull { name -> week?.let { EatenProduce(it, name) } }
    if (counts.isEmpty() && produce.isEmpty()) return

    // Bricht die App dazwischen ab, wird beim nächsten Start gefahrlos erneut übertragen.
    dao.insertCounts(counts)
    dao.insertEaten(produce)
    edit { it.clear() }
}

/** Tag der gespeicherten Zähler als [LocalDate.toEpochDay]. */
internal val COUNT_DAY_KEY = longPreferencesKey("countDay")

/** Erster Tag der Woche, zu der die Obst- und Gemüsesorten gehören, als [LocalDate.toEpochDay]. */
internal val PRODUCE_WEEK_KEY = longPreferencesKey("vegetableWeek")

/** Enthält auch Obst. Der Name stammt aus der Zeit, als es nur Gemüsesorten gab. */
internal val EATEN_PRODUCE_KEY = stringSetPreferencesKey("eatenVegetables")
