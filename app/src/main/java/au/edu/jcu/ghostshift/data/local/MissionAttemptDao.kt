package au.edu.jcu.ghostshift.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MissionAttemptDao {

    @Insert
    suspend fun insert(attempt: MissionAttemptEntity): Long

    @Query("SELECT * FROM mission_attempts ORDER BY finishedAt DESC")
    fun observeAll(): Flow<List<MissionAttemptEntity>>

    /** Aggregate query: best (lowest) trace and number of wins for every completed mission. */
    @Query(
        """
        SELECT missionId, MIN(traceAtEnd) AS bestTrace, COUNT(*) AS wins
        FROM mission_attempts
        WHERE success = 1
        GROUP BY missionId
        """
    )
    fun observeBestRuns(): Flow<List<BestRun>>

    @Query("DELETE FROM mission_attempts")
    suspend fun clear()
}
