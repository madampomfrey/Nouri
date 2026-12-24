package de.irishaderer.nouri.data

import kotlinx.coroutines.flow.Flow

/**
 * Aktuell gültige Einträge.
 *
 * @property counts Stände des heutigen Tages, enthält immer alle [CounterType].
 * @property sessions Heutige Sporteinheiten in der Reihenfolge ihrer Eingabe.
 * @property movementMinutesThisWeek Alltagsbewegung und Sport seit Montag zusammen.
 * @property eatenProduce In dieser Woche gegessene Sorten. Die Woche beginnt am Montag.
 */
data class TrackingData(
    val counts: Map<CounterType, Int> = CounterType.entries.associateWith { 0 },
    val eatenProduce: Set<Produce> = emptySet(),
    val sessions: List<ExerciseSession> = emptyList(),
    val movementMinutesThisWeek: Int = 0,
)

interface TrackingRepository {
    val data: Flow<TrackingData>

    /** Ändert den heutigen Stand um [by], aber nie unter 0. */
    suspend fun change(type: CounterType, by: Int)

    suspend fun setEaten(produce: Produce, eaten: Boolean)

    /** Trägt eine Sporteinheit für heute ein. */
    suspend fun addSession(sport: Sport, minutes: Int)

    suspend fun removeSession(id: Long)
}
