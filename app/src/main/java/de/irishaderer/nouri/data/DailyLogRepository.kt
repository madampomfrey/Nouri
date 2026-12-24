package de.irishaderer.nouri.data

import kotlinx.coroutines.flow.Flow

/** Einträge eines Tages. [counts] enthält immer alle [CounterType]. */
data class DailyLog(
    val counts: Map<CounterType, Int> = CounterType.entries.associateWith { 0 },
    val eatenVegetables: Set<Vegetable> = emptySet(),
)

interface DailyLogRepository {
    val today: Flow<DailyLog>

    suspend fun increase(type: CounterType)

    /** Verringert den Stand, aber nie unter 0. */
    suspend fun decrease(type: CounterType)

    suspend fun setEaten(vegetable: Vegetable, eaten: Boolean)
}
