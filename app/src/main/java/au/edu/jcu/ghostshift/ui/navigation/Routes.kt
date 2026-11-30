package au.edu.jcu.ghostshift.ui.navigation

import kotlinx.serialization.Serializable

// Type-safe routes (Navigation Compose 2.8+). Arguments are checked at compile time.

@Serializable object HomeRoute
@Serializable object StatsRoute
@Serializable object SettingsRoute
@Serializable object PasswordLabRoute

/** Nested graph for one mission: brief -> puzzle -> debrief. */
@Serializable object CipherMissionGraph
@Serializable object MissionBriefRoute
@Serializable object CipherPuzzleRoute
@Serializable data class MissionDebriefRoute(
    val missionId: String,
    val success: Boolean,
    val trace: Int,
    val hintsUsed: Int,
)
