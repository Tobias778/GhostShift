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
    const val OSINT_ID = "m2_osint"
    const val PHISHING_ID = "m3_phishing"
    const val IOT_ID = "m4_iot"
    const val REPORT_ID = "m5_report"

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
            id = OSINT_ID,
            number = 2,
            title = "Read the open web",
            concept = "OSINT and password hygiene",
            summary = "Use only public sources to work out the second half of the CEO's password.",
            playable = true,
        ),
        Mission(
            id = PHISHING_ID,
            number = 3,
            title = "Inbox under attack",
            concept = "Phishing awareness",
            summary = "Spot the warning signs in a scam email, then put the safe response steps in order.",
            playable = true,
        ),
        Mission(
            id = IOT_ID,
            number = 4,
            title = "The forgotten camera",
            concept = "IoT security",
            summary = "The office camera still uses its factory login. Prove it, then document what it can see.",
            playable = true,
        ),
        Mission(
            id = REPORT_ID,
            number = 5,
            title = "Write the findings report",
            concept = "Responsible disclosure",
            summary = "Turn your findings into a report: rate each one's severity and match it to the right fix.",
            playable = true,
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

}
