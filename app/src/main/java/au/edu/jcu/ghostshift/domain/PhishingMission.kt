package au.edu.jcu.ghostshift.domain

/**
 * Mission 3: phishing triage. A defensive mission. The player learns to recognise
 * the warning signs of a scam email and the correct, safe way to respond to one.
 * All emails, senders and companies here are fictional.
 */
object PhishingMission {

    /** One warning sign the player can drag into the "red flags" tray. */
    data class Flag(val id: String, val text: String, val why: String)

    /** A distractor: a normal part of an email that is NOT a warning sign. */
    data class Decoy(val id: String, val text: String)

    /** A suspicious email the player inspects. */
    data class Suspicious(
        val id: String,
        val sender: String,
        val subject: String,
        val body: String,
        val flags: List<Flag>,
        val decoys: List<Decoy>,
    )

    val email = Suspicious(
        id = "invoice",
        sender = "IT Helpdesk <support@ayakaside-security.com>",
        subject = "ACTION REQUIRED: your account will be closed in 24 hours",
        body = "We detected unusual activity. Confirm your password now at the link below or your " +
            "account will be permanently disabled.",
        flags = listOf(
            Flag(
                id = "lookalike_domain",
                text = "Sender domain is ayakaside-security.com (not ayakasides.com)",
                why = "A look-alike domain is a classic sign. Attackers register names that are one letter off.",
            ),
            Flag(
                id = "urgency",
                text = "\"Account closed in 24 hours\" pressure",
                why = "Manufactured urgency is meant to stop you thinking. Real IT rarely threatens instant closure.",
            ),
            Flag(
                id = "credential_request",
                text = "Asks you to confirm your password at a link",
                why = "Legitimate IT never asks for your password. No real service needs you to type it to 'confirm'.",
            ),
            Flag(
                id = "mismatched_link",
                text = "Link text says the company site but points to a different address",
                why = "Hovering shows the real destination. If it doesn't match the text, don't click.",
            ),
        ),
        decoys = listOf(
            Decoy("company_logo", "The email shows the company logo"),
            Decoy("greeting", "It starts with \"Hello\""),
        ),
    )

    /** The correct response, in order. Shuffle for presentation, check against this. */
    val responseSteps: List<String> = listOf(
        "Do not click the link or open attachments",
        "Report the email to IT / security",
        "Verify through a known channel (type the real site, or phone IT)",
        "Delete the email",
    )

    fun isFlag(id: String): Boolean = email.flags.any { it.id == id }

    fun flagsAreComplete(selected: Set<String>): Boolean =
        selected == email.flags.map { it.id }.toSet()

    fun stepsAreCorrect(order: List<String>): Boolean = order == responseSteps

    val hints: List<String> = listOf(
        "Look at the sender's domain character by character. Is it exactly ayakasides.com?",
        "Scams create panic. Anything threatening instant account loss is a warning sign.",
        "The safest first move is to not interact. You verify later through a channel you already trust.",
    )
}
