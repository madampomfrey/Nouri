package de.irishaderer.nouri.data

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/**
 * Einträge einer Woche.
 *
 * @property start Montag der Woche.
 * @property counts Je Zähler sieben Stände von Montag bis Sonntag.
 * @property sessions Je Tag die Sporteinheiten von Montag bis Sonntag. In [counts] sind sie mitgezählt,
 * zusammen mit Einheiten aus Versionen, die noch keine Sportart kannten.
 * @property varieties Anzahl verschiedener Sorten je Art.
 */
data class WeekStatistics(
    val start: LocalDate,
    val counts: Map<CounterType, List<Int>>,
    val sessions: List<List<ExerciseSession>>,
    val varieties: Map<ProduceKind, Int>,
) {
    /** Alltagsbewegung und Sport zusammen. */
    val movementMinutes: Int
        get() = counts.filterKeys { it.unit == CounterUnit.MINUTES }.values.sumOf { it.sum() } +
            sessions.flatten().sumOf { it.minutes }
}

interface StatisticsRepository {
    val today: Flow<LocalDate>

    /** Montag der ersten Woche mit Einträgen, sonst null. */
    val firstWeek: Flow<LocalDate?>

    /** In wie vielen Wochen jede Sorte bisher gegessen wurde. Nie gegessene Sorten fehlen. */
    val weeksPerProduce: Flow<Map<Produce, Int>>

    fun week(start: LocalDate): Flow<WeekStatistics>
}
