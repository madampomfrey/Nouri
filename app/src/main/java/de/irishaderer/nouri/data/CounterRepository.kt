package de.irishaderer.nouri.data

import kotlinx.coroutines.flow.Flow

interface CounterRepository {
    /** Stände des heutigen Tages, enthält immer alle [CounterType]. */
    val counts: Flow<Map<CounterType, Int>>

    suspend fun increase(type: CounterType)

    /** Verringert den Stand, aber nie unter 0. */
    suspend fun decrease(type: CounterType)
}
