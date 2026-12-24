package de.irishaderer.nouri.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeTrackingDao : TrackingDao {
    private val counts = MutableStateFlow(emptyMap<Pair<Long, String>, Int>())
    private val eaten = MutableStateFlow(emptySet<EatenProduce>())
    private val sessions = MutableStateFlow(emptyList<StoredSession>())

    override fun counts(from: Long, to: Long): Flow<List<DailyCount>> = counts.map { all ->
        all.filterKeys { it.first in from..to }.map { (key, count) -> DailyCount(key.first, key.second, count) }
    }

    override fun eatenNames(week: Long): Flow<List<String>> =
        eaten.map { all -> all.filter { it.week == week }.map { it.name } }

    override fun weeksPerProduce(): Flow<List<ProduceWeeks>> = eaten.map { all ->
        all.groupBy { it.name }.map { (name, weeks) -> ProduceWeeks(name, weeks.size) }
    }

    override fun firstDay(): Flow<Long?> = combine(counts, eaten, sessions) { counts, eaten, sessions ->
        (counts.filterValues { it > 0 }.keys.map { it.first } + eaten.map { it.week } + sessions.map { it.day }).minOrNull()
    }

    override suspend fun insertCounts(counts: List<DailyCount>) =
        this.counts.update { old -> counts.associate { (it.day to it.type) to it.count } + old }

    override suspend fun addToCount(day: Long, type: String, by: Int) =
        counts.update { it + ((day to type) to maxOf(0, it.getValue(day to type) + by)) }

    override suspend fun insertEaten(produce: List<EatenProduce>) = eaten.update { it + produce }

    override suspend fun deleteEaten(week: Long, name: String) =
        eaten.update { it - EatenProduce(week, name) }

    override fun sessions(from: Long, to: Long): Flow<List<StoredSession>> =
        sessions.map { all -> all.filter { it.day in from..to } }

    override suspend fun insertSession(session: StoredSession) =
        sessions.update { it + session.copy(id = (it.maxOfOrNull { old -> old.id } ?: 0) + 1) }

    override suspend fun deleteSession(id: Long) = sessions.update { all -> all.filter { it.id != id } }
}
