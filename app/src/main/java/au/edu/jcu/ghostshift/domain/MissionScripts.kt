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
        MissionCatalog.IOT_ID to MissionScript(
            briefTitle = "Mission 4 · Briefing",
            briefCards = listOf(
                "Rules of engagement" to RULES +
                    "\nThe camera is in scope for this test. Document only; don't disrupt anything.",
                "What recon found" to "The office CCTV camera, an AyakaCam VC-200, is reachable on the network " +
                    "and was never set up properly. It likely still has its factory login.",
                "Your task" to "First confirm the camera's published default login. Then pan and zoom the camera " +
                    "to find and capture physical-security problems in the room for the report.",
                "How you're scored" to SCORING,
            ),
            debrief = "Cheap internet-connected devices ship with the same default login for every unit, and those " +
                "logins are printed in manuals and listed on public websites. A camera left on its default is " +
                "open to anyone who finds it. Once inside, you also saw how much a camera reveals: a password " +
                "on a sticky note, an open cabinet, a propped door. Security is physical as well as digital.",
            finding = "Severity: Critical\nIssue: The office camera still uses its factory default credentials and " +
                "is reachable on the network; the room it watches has visible physical-security lapses.\n" +
                "Fix: Change default passwords on every device, put IoT devices on a separate network segment, " +
                "disable remote access where it isn't needed, and run physical-security awareness for staff.",
        ),
        MissionCatalog.REPORT_ID to MissionScript(
            briefTitle = "Mission 5 · Briefing",
            briefCards = listOf(
                "Rules of engagement" to RULES +
                    "\nThis is the whole point of an authorised test: you hand the client a report they can act on.",
                "The job" to "The test is done. Now write it up. For each of the four findings, rate how serious " +
                    "it is and choose the fix that actually solves it.",
                "Why it matters" to "Finding problems is only half the work. A good report ranks the risks so the " +
                    "client knows what to fix first, and recommends a real remedy for each. This is responsible disclosure.",
                "How you're scored" to SCORING,
            ),
            debrief = "A penetration test is only useful if it ends in a clear, honest report. Rating severity helps " +
                "the client spend their effort where the risk is highest, and matching each issue to the right fix " +
                "turns a list of problems into a plan. Reporting responsibly, and only ever testing with permission, " +
                "is what makes this white-hat work rather than an attack.",
            finding = "Outcome: Report delivered to Ayakasides.\n" +
                "Four findings, each rated and paired with a concrete remediation. Retest recommended once the fixes " +
                "are in place.",
        ),
    )

    fun forId(id: String): MissionScript = scripts[id] ?: scripts.getValue(MissionCatalog.CIPHER_ID)
}
