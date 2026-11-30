package au.edu.jcu.ghostshift.domain

import kotlin.math.hypot

/**
 * Mission 4: IoT security. The office camera was never reconfigured, so it still uses the
 * factory default login that anyone can look up. The player first picks that known default
 * (the lesson: change default credentials), then pans and zooms the camera to document
 * physical-security weaknesses in the room for the client report.
 * Device, login and scene are all fictional.
 */
object IotMission {

    const val DEVICE = "AyakaCam VC-200 (office CCTV)"

    data class CredentialOption(val id: String, val label: String, val correct: Boolean)

    val credentialOptions: List<CredentialOption> = listOf(
        CredentialOption("admin_admin", "admin / admin (the published factory default)", correct = true),
        CredentialOption("root_toor", "root / toor", correct = false),
        CredentialOption("unique", "A unique password set when the camera was installed", correct = false),
        CredentialOption("none", "No login is possible on this model", correct = false),
    )

    fun isCorrectCredential(id: String): Boolean = credentialOptions.any { it.id == id && it.correct }

    /** A point of interest in the camera scene, at normalised coordinates (0..1). */
    data class Hotspot(
        val id: String,
        val x: Float,
        val y: Float,
        val label: String,
        val finding: String,
        val weakness: Boolean,
    )

    val hotspots: List<Hotspot> = listOf(
        Hotspot("sticky_note", 0.22f, 0.30f, "Password on a sticky note", "A password is written on a note stuck to the monitor.", weakness = true),
        Hotspot("open_cabinet", 0.78f, 0.40f, "Unlocked server cabinet", "The server cabinet is standing open and unlocked.", weakness = true),
        Hotspot("propped_door", 0.50f, 0.78f, "Propped-open secure door", "The secure door is propped open with a chair.", weakness = true),
        Hotspot("plant", 0.15f, 0.70f, "A pot plant", "Just a plant. Not a security issue.", weakness = false),
        Hotspot("clock", 0.85f, 0.18f, "A wall clock", "Just a clock. Not a security issue.", weakness = false),
    )

    val weaknessIds: Set<String> = hotspots.filter { it.weakness }.map { it.id }.toSet()

    private const val CAPTURE_RADIUS = 0.12f

    /** The hotspot nearest the centre of [viewport], if one is within capture range. */
    fun hotspotAt(viewport: CameraViewport): Hotspot? =
        hotspots
            .map { it to hypot((it.x - viewport.cx).toDouble(), (it.y - viewport.cy).toDouble()) }
            .filter { it.second <= CAPTURE_RADIUS }
            .minByOrNull { it.second }
            ?.first

    fun allWeaknessesFound(captured: Set<String>): Boolean = weaknessIds.all { it in captured }

    val hints: List<String> = listOf(
        "Cheap cameras ship with a login printed in the manual and on the maker's website. Which option is a well-known weak default?",
        "Pan with the arrows and zoom in before you capture. The camera won't focus when zoomed all the way out.",
        "Look for things people leave exposed: a written password, an open cabinet, a door that should be shut.",
    )
}
