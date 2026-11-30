package au.edu.jcu.ghostshift.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import au.edu.jcu.ghostshift.domain.MissionAttempt

@Entity(tableName = "mission_attempts", indices = [Index("missionId")])
data class MissionAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val missionId: String,
    val success: Boolean,
    val traceAtEnd: Int,
    val hintsUsed: Int,
    val durationMillis: Long,
    val finishedAt: Long,
) {
    fun toDomain() = MissionAttempt(missionId, success, traceAtEnd, hintsUsed, durationMillis, finishedAt)

    companion object {
        fun fromDomain(a: MissionAttempt) = MissionAttemptEntity(
            missionId = a.missionId,
            success = a.success,
            traceAtEnd = a.traceAtEnd,
            hintsUsed = a.hintsUsed,
            durationMillis = a.durationMillis,
            finishedAt = a.finishedAt,
        )
    }
}

/** Result row of the per-mission aggregate query. */
data class BestRun(
    val missionId: String,
    val bestTrace: Int,
    val wins: Int,
)
