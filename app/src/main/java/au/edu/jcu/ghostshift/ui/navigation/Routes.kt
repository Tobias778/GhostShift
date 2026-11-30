package au.edu.jcu.ghostshift.ui.navigation

import au.edu.jcu.ghostshift.domain.MissionCatalog
import kotlinx.serialization.Serializable

// Type-safe routes (Navigation Compose 2.8+). Arguments are checked at compile time.

@Serializable object HomeRoute
@Serializable object StatsRoute
@Serializable object SettingsRoute
@Serializable object PasswordLabRoute

// Each mission is its own nested graph: brief -> puzzle.
@Serializable object CipherMissionGraph
@Serializable object CipherBriefRoute
@Serializable object CipherPuzzleRoute

@Serializable object OsintMissionGraph
@Serializable object OsintBriefRoute
@Serializable object OsintPuzzleRoute

@Serializable object PhishingMissionGraph
@Serializable object PhishingBriefRoute
@Serializable object PhishingPuzzleRoute

@Serializable object IotMissionGraph
@Serializable object IotBriefRoute
@Serializable object IotPuzzleRoute

@Serializable object ReportMissionGraph
@Serializable object ReportBriefRoute
@Serializable object ReportPuzzleRoute

/** Shared by all missions, so it lives at the top level rather than inside one graph. */
@Serializable data class MissionDebriefRoute(
    val missionId: String,
    val success: Boolean,
    val trace: Int,
    val hintsUsed: Int,
)

/** Maps a mission to the graph that starts it and the puzzle used by "Try again". */
object MissionRoutes {
    fun graphFor(missionId: String): Any? = when (missionId) {
        MissionCatalog.CIPHER_ID -> CipherMissionGraph
        MissionCatalog.OSINT_ID -> OsintMissionGraph
        MissionCatalog.PHISHING_ID -> PhishingMissionGraph
        MissionCatalog.IOT_ID -> IotMissionGraph
        MissionCatalog.REPORT_ID -> ReportMissionGraph
        else -> null
    }

    fun puzzleFor(missionId: String): Any? = when (missionId) {
        MissionCatalog.CIPHER_ID -> CipherPuzzleRoute
        MissionCatalog.OSINT_ID -> OsintPuzzleRoute
        MissionCatalog.PHISHING_ID -> PhishingPuzzleRoute
        MissionCatalog.IOT_ID -> IotPuzzleRoute
        MissionCatalog.REPORT_ID -> ReportPuzzleRoute
        else -> null
    }
}
