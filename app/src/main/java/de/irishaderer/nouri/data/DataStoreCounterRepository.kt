package de.irishaderer.nouri.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

/**
 * Speichert die Stände zusammen mit dem Tag, zu dem sie gehören. An jedem anderen Tag gelten
 * alle Zähler als 0. So braucht das Zurücksetzen keinen Hintergrunddienst.
 */
class DataStoreCounterRepository(
    private val dataStore: DataStore<Preferences>,
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : CounterRepository {

    override val counts: Flow<Map<CounterType, Int>> =
        combine(dataStore.data, dayChanges()) { preferences, _ ->
            val isCurrent = preferences[COUNT_DAY_KEY] == now().toLocalDate().toEpochDay()
            CounterType.entries.associateWith { type ->
                if (isCurrent) preferences[type.preferencesKey] ?: 0 else 0
            }
        }.distinctUntilChanged()

    override suspend fun increase(type: CounterType) = change(type, by = 1)

    override suspend fun decrease(type: CounterType) = change(type, by = -1)

    private suspend fun change(type: CounterType, by: Int) {
        dataStore.edit { preferences ->
            val today = now().toLocalDate().toEpochDay()
            if (preferences[COUNT_DAY_KEY] != today) {
                CounterType.entries.forEach { preferences.remove(it.preferencesKey) }
                preferences[COUNT_DAY_KEY] = today
            }
            val current = preferences[type.preferencesKey] ?: 0
            preferences[type.preferencesKey] = (current + by).coerceAtLeast(0)
        }
    }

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

/** Tag der gespeicherten Stände als [LocalDate.toEpochDay]. */
internal val COUNT_DAY_KEY = longPreferencesKey("countDay")

private val CounterType.preferencesKey get() = intPreferencesKey(storageKey)
