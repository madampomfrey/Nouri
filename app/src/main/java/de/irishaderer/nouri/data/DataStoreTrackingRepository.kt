package de.irishaderer.nouri.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

/**
 * Speichert die Zähler mit ihrem Tag und die Gemüsesorten mit ihrer Woche. Außerhalb dieses
 * Zeitraums gelten sie als leer. So braucht das Zurücksetzen keinen Hintergrunddienst.
 */
class DataStoreTrackingRepository(
    private val dataStore: DataStore<Preferences>,
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : TrackingRepository {

    override val data: Flow<TrackingData> =
        combine(dataStore.data, dayChanges()) { preferences, _ ->
            val today = now().toLocalDate()
            TrackingData(
                counts = CounterType.entries.associateWith { preferences.count(it, today) },
                eatenVegetables = preferences.eatenNames(today).let { names ->
                    Vegetable.entries.filterTo(mutableSetOf()) { it.name in names }
                },
            )
        }.distinctUntilChanged()

    override suspend fun increase(type: CounterType) = change(type, by = 1)

    override suspend fun decrease(type: CounterType) = change(type, by = -1)

    override suspend fun setEaten(vegetable: Vegetable, eaten: Boolean) {
        dataStore.edit { preferences ->
            val today = now().toLocalDate()
            val names = preferences.eatenNames(today)
            preferences[EATEN_VEGETABLES_KEY] =
                if (eaten) names + vegetable.name else names - vegetable.name
            preferences[VEGETABLE_WEEK_KEY] = today.startOfWeek().toEpochDay()
        }
    }

    private suspend fun change(type: CounterType, by: Int) {
        dataStore.edit { preferences ->
            val today = now().toLocalDate()
            // Alle Zähler übertragen, damit Stände eines alten Tages nicht wieder gültig werden.
            CounterType.entries.forEach { preferences[it.preferencesKey] = preferences.count(it, today) }
            preferences[type.preferencesKey] = (preferences.count(type, today) + by).coerceAtLeast(0)
            preferences[COUNT_DAY_KEY] = today.toEpochDay()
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

/** Tag der gespeicherten Zähler als [LocalDate.toEpochDay]. */
internal val COUNT_DAY_KEY = longPreferencesKey("countDay")

/** Erster Tag der Woche, zu der die Gemüsesorten gehören, als [LocalDate.toEpochDay]. */
internal val VEGETABLE_WEEK_KEY = longPreferencesKey("vegetableWeek")

private val EATEN_VEGETABLES_KEY = stringSetPreferencesKey("eatenVegetables")

private val CounterType.preferencesKey get() = intPreferencesKey(storageKey)

/** Am Sonntag beginnt eine neue Woche. */
internal fun LocalDate.startOfWeek(): LocalDate =
    with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))

private fun Preferences.count(type: CounterType, today: LocalDate): Int =
    if (this[COUNT_DAY_KEY] == today.toEpochDay()) this[type.preferencesKey] ?: 0 else 0

private fun Preferences.eatenNames(today: LocalDate): Set<String> =
    if (this[VEGETABLE_WEEK_KEY] == today.startOfWeek().toEpochDay()) {
        this[EATEN_VEGETABLES_KEY].orEmpty()
    } else {
        emptySet()
    }
