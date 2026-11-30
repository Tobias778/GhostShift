package au.edu.jcu.ghostshift.domain

/** The text around a mission: what the player is told before, and taught after. */
data class MissionScript(
    val briefTitle: String,
    val briefCards: List<Pair<String, String>>,
    val debrief: String,
    val finding: String,
)

object MissionScripts {

    private const val RULES =
        "Client: Ayakasides Corporation (signed scope on file)\n" +
            "In scope: CEO laptop AVOSS-LT, office network 10.0.4.0/24, public information\n" +
            "Out of scope: anything that damages, disrupts or deletes"

    private const val SCORING =
        "Hints and wrong answers raise your trace. At 100% the target notices you and the test fails. " +
            "You can change the difficulty in Settings."

    private val scripts = mapOf(
        MissionCatalog.CIPHER_ID to MissionScript(
            briefTitle = "Mission 1 · Briefing",
            briefCards = listOf(
                "Rules of engagement" to RULES,
                "The intercept" to "You captured a memo from the CEO's laptop. It was 'encrypted' with a " +
                    "letter-shift cipher: every letter moved the same number of places along the alphabet. " +
                    "Find that number.",
                "How you're scored" to SCORING,
            ),
            debrief = "A letter-shift cipher has only 25 possible keys, so an attacker can simply try them all " +
                "(a brute-force attack). Real systems use modern, vetted encryption such as AES, never " +
                "home-made schemes.",
            finding = "Severity: Critical\nIssue: Sensitive memo protected by a trivially breakable cipher.\n" +
                "Fix: Use the operating system's full-disk encryption and an approved algorithm (e.g. AES-256).",
        ),
        MissionCatalog.OSINT_ID to MissionScript(
            briefTitle = "Mission 2 · Briefing",
            briefCards = listOf(
                "Rules of engagement" to RULES +
                    "\nThis mission uses public sources only. Don't guess passwords on live login pages.",
                "What you know" to "The memo gave you the first half of Voss's password: DOMINION. " +
                    "The second half isn't on his laptop. It's somewhere on the open web.",
                "Your tools" to "Use the browser to search. Tap highlighted facts to pin them to your notebook. " +
                    "When you know the password rule, build the password in the notebook.",
                "How you're scored" to SCORING,
            ),
            debrief = "Everything you used was public: a press interview and a forum post by a former employee. " +
                "This is OSINT (open-source intelligence), and attackers always start here. Passwords " +
                "built from public facts like birthdays, pets or company history fall quickly, and a " +
                "predictable formula means one leak exposes every executive at once.",
            finding = "Severity: High\nIssue: Executive passwords follow a predictable formula based on public facts, " +
                "and the formula was leaked online by ex-staff.\n" +
                "Fix: Random passphrases from a password manager, multi-factor authentication, and staff " +
                "training on what not to share publicly.",
        ),
        MissionCatalog.PHISHING_ID to MissionScript(
            briefTitle = "Mission 3 · Briefing",
            briefCards = listOf(
                "Rules of engagement" to RULES +
                    "\nThis mission is defensive. You are helping Ayakasides' staff, not attacking anyone.",
                "The situation" to "Ayakasides' staff are receiving scam emails. Your job is to show how to " +
                    "triage one safely: find the warning signs, then respond the right way.",
                "Your task" to "Read the suspicious email. Drag every warning sign into the Red flags tray " +
                    "(leave the normal parts alone). Then put the response steps in the correct order.",
                "How you're scored" to SCORING,
            ),
            debrief = "Phishing is still the most common way attackers get in, because it targets people, not " +
                "software. The warning signs you found — a look-alike sender domain, manufactured urgency, a " +
                "request for your password, and a link that doesn't match its text — appear in most scam " +
                "emails. The safest response is always the same: don't interact, report it, and verify " +
                "through a channel you already trust before doing anything.",
            finding = "Severity: High\nIssue: Staff receive convincing phishing emails and may not recognise the signs.\n" +
                "Fix: Regular phishing-awareness training, an easy 'Report phishing' button in the mail client, " +
                "email authentication (SPF, DKIM, DMARC) to block look-alike senders, and multi-factor " +
                "authentication so a stolen password alone isn't enough.",
        ),
    )

    fun forId(id: String): MissionScript = scripts[id] ?: scripts.getValue(MissionCatalog.CIPHER_ID)
}
