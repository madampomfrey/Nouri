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
 * Speichert die Zähler mit ihrem Tag und die Obst- und Gemüsesorten mit ihrer Woche. Außerhalb dieses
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
                eatenProduce = preferences.eatenNames(today).let { names ->
                    Produce.entries.filterTo(mutableSetOf()) { it.name in names }
                },
            )
        }.distinctUntilChanged()

    override suspend fun increase(type: CounterType) = change(type, by = 1)

    override suspend fun decrease(type: CounterType) = change(type, by = -1)

    override suspend fun setEaten(produce: Produce, eaten: Boolean) {
        dataStore.edit { preferences ->
            val today = now().toLocalDate()
            val names = preferences.eatenNames(today)
            preferences[EATEN_PRODUCE_KEY] =
                if (eaten) names + produce.name else names - produce.name
            preferences[PRODUCE_WEEK_KEY] = today.startOfWeek().toEpochDay()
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

/** Erster Tag der Woche, zu der die Obst- und Gemüsesorten gehören, als [LocalDate.toEpochDay]. */
internal val PRODUCE_WEEK_KEY = longPreferencesKey("vegetableWeek")

/** Enthält auch Obst. Der Name stammt aus der Zeit, als es nur Gemüsesorten gab. */
private val EATEN_PRODUCE_KEY = stringSetPreferencesKey("eatenVegetables")

private val CounterType.preferencesKey get() = intPreferencesKey(storageKey)

/** Am Montag beginnt eine neue Woche. */
internal fun LocalDate.startOfWeek(): LocalDate =
    with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

private fun Preferences.count(type: CounterType, today: LocalDate): Int =
    if (this[COUNT_DAY_KEY] == today.toEpochDay()) this[type.preferencesKey] ?: 0 else 0

private fun Preferences.eatenNames(today: LocalDate): Set<String> =
    if (this[PRODUCE_WEEK_KEY] == today.startOfWeek().toEpochDay()) {
        this[EATEN_PRODUCE_KEY].orEmpty()
    } else {
        emptySet()
    }
