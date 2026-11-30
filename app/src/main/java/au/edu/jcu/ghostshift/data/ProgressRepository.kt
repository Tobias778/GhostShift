package au.edu.jcu.ghostshift.data

import au.edu.jcu.ghostshift.data.local.BestRun
import au.edu.jcu.ghostshift.data.local.MissionAttemptDao
import au.edu.jcu.ghostshift.data.local.MissionAttemptEntity
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.MissionAttempt
import au.edu.jcu.ghostshift.domain.PlayerStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Single source of truth for mission progress. ViewModels never touch the DAO directly. */
@Singleton
class ProgressRepository @Inject constructor(
    private val dao: MissionAttemptDao,
    private val clock: Clock,
) {
    val stats: Flow<PlayerStats> =
        dao.observeAll().map { rows -> PlayerStats.from(rows.map { it.toDomain() }) }

    val bestRuns: Flow<Map<String, BestRun>> =
        dao.observeBestRuns().map { rows -> rows.associateBy { it.missionId } }

    val completedMissionIds: Flow<Set<String>> = bestRuns.map { it.keys }

    suspend fun recordAttempt(
        missionId: String,
        success: Boolean,
        traceAtEnd: Int,
        hintsUsed: Int,
        startedAt: Long,
    ) {
        val now = clock.now()
        dao.insert(
            MissionAttemptEntity.fromDomain(
                MissionAttempt(
                    missionId = missionId,
                    success = success,
                    traceAtEnd = traceAtEnd,
                    hintsUsed = hintsUsed,
                    durationMillis = (now - startedAt).coerceAtLeast(0),
                    finishedAt = now,
                )
            )
        )
    }

    suspend fun resetProgress() = dao.clear()
}
