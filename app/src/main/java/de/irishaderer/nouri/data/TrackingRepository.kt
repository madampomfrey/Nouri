package de.irishaderer.nouri.data

import kotlinx.coroutines.flow.Flow

/**
 * Aktuell gültige Einträge.
 *
 * @property counts Stände des heutigen Tages, enthält immer alle [CounterType].
 * @property eatenProduce In dieser Woche gegessene Sorten. Die Woche beginnt am Montag.
 */
data class TrackingData(
    val counts: Map<CounterType, Int> = CounterType.entries.associateWith { 0 },
    val eatenProduce: Set<Produce> = emptySet(),
)

interface TrackingRepository {
    val data: Flow<TrackingData>

    suspend fun increase(type: CounterType)

    /** Verringert den Stand, aber nie unter 0. */
    suspend fun decrease(type: CounterType)

    suspend fun setEaten(produce: Produce, eaten: Boolean)
}
