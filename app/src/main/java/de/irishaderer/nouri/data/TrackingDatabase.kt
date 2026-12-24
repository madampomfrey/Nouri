package de.irishaderer.nouri.data

import android.content.Context
import androidx.room3.AutoMigration
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.Transaction
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.flow.Flow

/** [day] ist ein Epoch-Day, [type] der [CounterType.storageKey]. */
@Entity(tableName = "daily_count", primaryKeys = ["day", "type"])
data class DailyCount(val day: Long, val type: String, val count: Int)

/** [week] ist der Montag der Woche als Epoch-Day, [name] der Name von [Produce]. */
@Entity(tableName = "eaten_produce", primaryKeys = ["week", "name"])
data class EatenProduce(val week: Long, val name: String)

/** [sport] ist der Name von [Sport]. */
@Entity(tableName = "exercise_session")
data class StoredSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: Long,
    val sport: String,
    val minutes: Int,
)

/** In wie vielen Wochen die Sorte [name] abgehakt wurde. */
data class ProduceWeeks(val name: String, val weeks: Int)

@Dao
interface TrackingDao {
    @Query("SELECT * FROM daily_count WHERE day BETWEEN :from AND :to")
    fun counts(from: Long, to: Long): Flow<List<DailyCount>>

    @Query("SELECT name FROM eaten_produce WHERE week = :week")
    fun eatenNames(week: Long): Flow<List<String>>

    @Query("SELECT name, COUNT(*) AS weeks FROM eaten_produce GROUP BY name")
    fun weeksPerProduce(): Flow<List<ProduceWeeks>>

    /** Ältester Tag mit einem Eintrag, sonst null. */
    @Query(
        """
        SELECT MIN(entry_day) FROM (
            SELECT MIN(day) AS entry_day FROM daily_count WHERE count > 0
            UNION ALL
            SELECT MIN(week) AS entry_day FROM eaten_produce
            UNION ALL
            SELECT MIN(day) AS entry_day FROM exercise_session
        )
        """,
    )
    fun firstDay(): Flow<Long?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCounts(counts: List<DailyCount>)

    @Query("UPDATE daily_count SET count = MAX(0, count + :by) WHERE day = :day AND type = :type")
    suspend fun addToCount(day: Long, type: String, by: Int)

    @Transaction
    suspend fun changeCount(day: Long, type: String, by: Int) {
        insertCounts(listOf(DailyCount(day, type, 0)))
        addToCount(day, type, by)
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEaten(produce: List<EatenProduce>)

    @Query("DELETE FROM eaten_produce WHERE week = :week AND name = :name")
    suspend fun deleteEaten(week: Long, name: String)

    @Query("SELECT * FROM exercise_session WHERE day BETWEEN :from AND :to ORDER BY id")
    fun sessions(from: Long, to: Long): Flow<List<StoredSession>>

    @Insert
    suspend fun insertSession(session: StoredSession)

    @Query("DELETE FROM exercise_session WHERE id = :id")
    suspend fun deleteSession(id: Long)
}

@Database(
    entities = [DailyCount::class, EatenProduce::class, StoredSession::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class TrackingDatabase : RoomDatabase() {
    abstract fun trackingDao(): TrackingDao

    companion object {
        fun create(context: Context): TrackingDatabase =
            Room.databaseBuilder<TrackingDatabase>(context, "tracking.db")
                .setDriver(AndroidSQLiteDriver())
                .build()
    }
}
