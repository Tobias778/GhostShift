package au.edu.jcu.ghostshift.domain

import java.security.MessageDigest

/**
 * Helpers for the Pwned Passwords "range" API, which uses k-anonymity:
 * only the first 5 characters of the password's SHA-1 hash leave the phone,
 * and the server returns every known hash suffix that starts with them.
 * The password itself is never sent.
 */
object PwnedPasswords {

    const val PREFIX_LENGTH = 5

    fun sha1Hex(input: String): String =
        MessageDigest.getInstance("SHA-1")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02X".format(it) }

    /** Splits a 40-character hash into the 5-character prefix sent and the 35-character suffix kept on the phone. */
    fun split(hash: String): Pair<String, String> {
        require(hash.length == 40) { "SHA-1 hex hash must be 40 characters" }
        return hash.take(PREFIX_LENGTH).uppercase() to hash.drop(PREFIX_LENGTH).uppercase()
    }

    /**
     * Reads the API response ("SUFFIX:COUNT" per line) and returns how many times
     * [suffix] appears in breaches. Padding rows have a count of 0 and are ignored.
     */
    fun countFor(responseBody: String, suffix: String): Int =
        responseBody.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val parts = line.split(':')
                if (parts.size == 2) parts[0].uppercase() to (parts[1].toIntOrNull() ?: 0) else null
            }
            .firstOrNull { it.first == suffix.uppercase() }
            ?.second ?: 0
}
