package au.edu.jcu.ghostshift.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PwnedPasswordsTest {

    @Test
    fun sha1Hex_matchesKnownValue() {
        // SHA-1 of "password" is a well-known test vector.
        assertEquals("5BAA61E4C9B93F3F0682250B6CF8331B7EE68FD8", PwnedPasswords.sha1Hex("password"))
    }

    @Test
    fun split_sendsOnlyFiveCharacters() {
        val (prefix, suffix) = PwnedPasswords.split("5BAA61E4C9B93F3F0682250B6CF8331B7EE68FD8")
        assertEquals("5BAA6", prefix)
        assertEquals(35, suffix.length)
    }

    @Test
    fun countFor_findsMatchingSuffix() {
        val body = """
            003D68EB55068C33ACE09247EE4C639306B:3
            1E4C9B93F3F0682250B6CF8331B7EE68FD8:9659365
            FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF:0
        """.trimIndent()
        assertEquals(9_659_365, PwnedPasswords.countFor(body, "1E4C9B93F3F0682250B6CF8331B7EE68FD8"))
    }

    @Test
    fun countFor_returnsZeroWhenMissing_orOnlyPadding() {
        val body = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA:0\r\nBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB:12"
        assertEquals(0, PwnedPasswords.countFor(body, "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"))
        assertEquals(0, PwnedPasswords.countFor(body, "CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC"))
    }
}
