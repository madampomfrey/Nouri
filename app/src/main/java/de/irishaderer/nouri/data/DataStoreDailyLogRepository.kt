package de.irishaderer.nouri.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

/**
 * Speichert die Einträge zusammen mit dem Tag, zu dem sie gehören. An jedem anderen Tag gelten
 * sie als leer. So braucht das Zurücksetzen keinen Hintergrunddienst.
 */
class DataStoreDailyLogRepository(
    private val dataStore: DataStore<Preferences>,
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : DailyLogRepository {

    override val today: Flow<DailyLog> =
        combine(dataStore.data, dayChanges()) { preferences, _ ->
            if (preferences[LOG_DAY_KEY] == currentEpochDay()) preferences.toDailyLog() else DailyLog()
        }.distinctUntilChanged()

    override suspend fun increase(type: CounterType) = change(type, by = 1)

    override suspend fun decrease(type: CounterType) = change(type, by = -1)

    override suspend fun setEaten(vegetable: Vegetable, eaten: Boolean) = editToday { preferences ->
        val names = preferences[EATEN_VEGETABLES_KEY].orEmpty()
        preferences[EATEN_VEGETABLES_KEY] =
            if (eaten) names + vegetable.name else names - vegetable.name
    }

    private suspend fun change(type: CounterType, by: Int) = editToday { preferences ->
        val current = preferences[type.preferencesKey] ?: 0
        preferences[type.preferencesKey] = (current + by).coerceAtLeast(0)
    }

    /** Verwirft vor der Änderung alles, was zu einem anderen Tag gehört. */
    private suspend fun editToday(transform: (MutablePreferences) -> Unit) {
        dataStore.edit { preferences ->
            val day = currentEpochDay()
            if (preferences[LOG_DAY_KEY] != day) {
                preferences.clear()
                preferences[LOG_DAY_KEY] = day
            }
            transform(preferences)
        }
    }

    private fun currentEpochDay() = now().toLocalDate().toEpochDay()

    /** Meldet den Tageswechsel auch dann, wenn die App gerade offen ist. */
    private fun dayChanges(): Flow<LocalDate> = flow {
        while (true) {
            val time = now()
            emit(time.toLocalDate())
            val untilMidnight = Duration.between(time, time.toLocalDate().plusDays(1).atStartOfDay())
            // Spätestens jede Minute prüfen, falls Uhrzeit oder Zeitzone geändert werden.
            delay(untilMidnight.toMillis().coerceIn(1, MAX_CHECK_INTERVAL_MILLIS))
        }
    }.distinctUntilChanged()
}

private const val MAX_CHECK_INTERVAL_MILLIS = 60_000L

/** Tag der gespeicherten Einträge als [LocalDate.toEpochDay]. */
internal val LOG_DAY_KEY = longPreferencesKey("countDay")

private val EATEN_VEGETABLES_KEY = stringSetPreferencesKey("eatenVegetables")

private val CounterType.preferencesKey get() = intPreferencesKey(storageKey)

private fun Preferences.toDailyLog(): DailyLog {
    val eatenNames = this[EATEN_VEGETABLES_KEY].orEmpty()
    return DailyLog(
        counts = CounterType.entries.associateWith { this[it.preferencesKey] ?: 0 },
        eatenVegetables = Vegetable.entries.filterTo(mutableSetOf()) { it.name in eatenNames },
    )
}
