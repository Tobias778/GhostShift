package au.edu.jcu.ghostshift.domain

/**
 * One mission of the authorised penetration test. Each one teaches a single
 * security concept, and the debrief explains how defenders stop it.
 */
data class Mission(
    val id: String,
    val number: Int,
    val title: String,
    val concept: String,
    val summary: String,
    val playable: Boolean,
)

object MissionCatalog {

    const val CIPHER_ID = "m1_cipher"

    val all: List<Mission> = listOf(
        Mission(
            id = CIPHER_ID,
            number = 1,
            title = "Crack the intercept",
            concept = "Classical cryptography",
            summary = "Decrypt a memo that was 'protected' with a letter-shift cipher.",
            playable = true,
        ),
        Mission(
            id = "m2_osint",
            number = 2,
            title = "Read the open web",
            concept = "OSINT and password hygiene",
            summary = "Find what the target has made public that should never protect a password.",
            playable = false,
        ),
        Mission(
            id = "m3_sqli",
            number = 3,
            title = "The legacy archive",
            concept = "SQL injection",
            summary = "Show why an unsanitised search box leaks restricted records.",
            playable = false,
        ),
        Mission(
            id = "m4_iot",
            number = 4,
            title = "Default credentials",
            concept = "IoT security",
            summary = "Prove that the office camera still uses its factory password.",
            playable = false,
        ),
        Mission(
            id = "m5_report",
            number = 5,
            title = "Write the findings report",
            concept = "Responsible disclosure",
            summary = "Rate each finding's severity and recommend the fix to the client.",
            playable = false,
        ),
    )

    fun byId(id: String): Mission? = all.firstOrNull { it.id == id }

    /** A mission unlocks when the one before it has been completed at least once. */
    fun isUnlocked(mission: Mission, completedIds: Set<String>): Boolean {
        if (!mission.playable) return false
        val previous = all.firstOrNull { it.number == mission.number - 1 } ?: return true
        return previous.id in completedIds || !previous.playable
    }
}

/** Content for Mission 1: the intercepted memo and its hints. */
object CipherMission {

    /** The secret shift. The player has to discover it. */
    const val SECRET_SHIFT = 7

    val plaintextLines: List<String> = listOf(
        "MEETING MOVED TO FRIDAY",
        "LAPTOP LOCKED AS USUAL",
        "PASSWORD PART ONE IS",
        "DOMINION",
    )

    val ciphertextLines: List<String> = plaintextLines.map { CaesarCipher.encode(it, SECRET_SHIFT) }

    /** Revealed one at a time; each one costs trace. */
    val hints: List<String> = listOf(
        "Short words are the weak spot. Two-letter words in English are often IS, TO, OF or AS.",
        "The memo has the two-letter word '${CaesarCipher.encode("IS", SECRET_SHIFT)}'. Count how far it is from IS.",
        "I is the 9th letter and P is the 16th. The shift is the gap between them.",
    )

    fun isCorrect(shift: Int): Boolean = CaesarCipher.normalise(shift) == SECRET_SHIFT

    const val DEBRIEF =
        "A letter-shift cipher has only 25 possible keys, so an attacker can simply try them all " +
            "(a brute-force attack). Real systems use modern, vetted encryption such as AES, never " +
            "home-made schemes. As a defender, you'd report this memo as a critical finding."
}
