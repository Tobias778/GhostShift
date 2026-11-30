package au.edu.jcu.ghostshift.domain

/** One finished play of a mission, as stored in Room. */
data class MissionAttempt(
    val missionId: String,
    val success: Boolean,
    val traceAtEnd: Int,
    val hintsUsed: Int,
    val durationMillis: Long,
    val finishedAt: Long,
)

data class PlayerStats(
    val totalAttempts: Int = 0,
    val missionsCompleted: Int = 0,
    val successRatePercent: Int = 0,
    val bestTrace: Int? = null,
    val totalHintsUsed: Int = 0,
    val averageMinutes: Double = 0.0,
    val conceptsLearned: List<String> = emptyList(),
) {
    companion object {
        /** Pure aggregation so it can be unit-tested without a database. */
        fun from(attempts: List<MissionAttempt>, catalog: List<Mission> = MissionCatalog.all): PlayerStats {
            if (attempts.isEmpty()) return PlayerStats()
            val wins = attempts.filter { it.success }
            val completedIds = wins.map { it.missionId }.toSet()
            return PlayerStats(
                totalAttempts = attempts.size,
                missionsCompleted = completedIds.size,
                successRatePercent = wins.size * 100 / attempts.size,
                bestTrace = wins.minOfOrNull { it.traceAtEnd },
                totalHintsUsed = attempts.sumOf { it.hintsUsed },
                averageMinutes = attempts.map { it.durationMillis }.average() / 60_000.0,
                conceptsLearned = catalog.filter { it.id in completedIds }.map { it.concept },
            )
        }
    }
}
