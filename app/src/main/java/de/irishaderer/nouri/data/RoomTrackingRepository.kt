package de.irishaderer.nouri.data

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Speichert jeden Tag und jede Woche getrennt. Am neuen Tag beginnen die Zähler deshalb von
 * selbst bei 0, und ältere Einträge bleiben für die Statistik erhalten.
 *
 * @param importLegacy Übernimmt einmalig Daten älterer Versionen, bevor etwas gelesen oder
 * geändert wird.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomTrackingRepository(
    private val dao: TrackingDao,
    private val importLegacy: suspend () -> Unit = {},
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : TrackingRepository, StatisticsRepository {

    private val importMutex = Mutex()
    private var imported = false

    /** Meldet den Tageswechsel auch dann, wenn die App gerade offen ist. */
    override val today: Flow<LocalDate> = flow {
        while (true) {
            val time = now()
            emit(time.toLocalDate())
            val untilMidnight = Duration.between(time, time.toLocalDate().plusDays(1).atStartOfDay())
            // Spätestens jede Minute prüfen, falls Uhrzeit oder Zeitzone geändert werden.
            delay(untilMidnight.toMillis().coerceIn(1, MAX_CHECK_INTERVAL_MILLIS))
        }
    }.distinctUntilChanged()

    override val data: Flow<TrackingData> = afterImport {
        today.flatMapLatest { today ->
            val day = today.toEpochDay()
            combine(dao.counts(day, day), dao.eatenNames(today.weekKey())) { counts, names ->
                val byType = counts.associate { it.type to it.count }
                TrackingData(
                    counts = CounterType.entries.associateWith { byType[it.storageKey] ?: 0 },
                    eatenProduce = names.toProduce(),
                )
            }
        }.distinctUntilChanged()
    }

    override val firstWeek: Flow<LocalDate?> = afterImport {
        dao.firstDay().map { day -> day?.let { LocalDate.ofEpochDay(it).startOfWeek() } }
    }

    override val weeksPerProduce: Flow<Map<Produce, Int>> = afterImport {
        dao.weeksPerProduce().map { rows ->
            val byName = rows.associate { it.name to it.weeks }
            Produce.entries.mapNotNull { produce -> byName[produce.name]?.let { produce to it } }.toMap()
        }
    }

    override fun week(start: LocalDate): Flow<WeekStatistics> = afterImport {
        val days = List(7) { start.plusDays(it.toLong()).toEpochDay() }
        combine(dao.counts(days.first(), days.last()), dao.eatenNames(start.weekKey())) { counts, names ->
            val byTypeAndDay = counts.associate { (it.type to it.day) to it.count }
            val produce = names.toProduce()
            WeekStatistics(
                start = start,
                counts = CounterType.entries.associateWith { type ->
                    days.map { byTypeAndDay[type.storageKey to it] ?: 0 }
                },
                varieties = ProduceKind.entries.associateWith { kind -> produce.count { it.kind == kind } },
            )
        }
    }

    override suspend fun increase(type: CounterType) = change(type, by = 1)

    override suspend fun decrease(type: CounterType) = change(type, by = -1)

    override suspend fun setEaten(produce: Produce, eaten: Boolean) {
        ensureImported()
        val week = now().toLocalDate().weekKey()
        if (eaten) {
            dao.insertEaten(listOf(EatenProduce(week, produce.name)))
        } else {
            dao.deleteEaten(week, produce.name)
        }
    }

    private suspend fun change(type: CounterType, by: Int) {
        ensureImported()
        dao.changeCount(now().toLocalDate().toEpochDay(), type.storageKey, by)
    }

    private fun <T> afterImport(source: () -> Flow<T>): Flow<T> = flow {
        ensureImported()
        emitAll(source())
    }

    private suspend fun ensureImported() = importMutex.withLock {
        if (!imported) {
            importLegacy()
            imported = true
        }
    }
}

private const val MAX_CHECK_INTERVAL_MILLIS = 60_000L

private fun LocalDate.weekKey() = startOfWeek().toEpochDay()

/** Überspringt Sorten, die es in der App nicht mehr gibt. */
private fun List<String>.toProduce(): Set<Produce> {
    val names = toSet()
    return Produce.entries.filterTo(mutableSetOf()) { it.name in names }
}
