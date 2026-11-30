package au.edu.jcu.ghostshift.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CaesarCipherTest {

    @Test
    fun encode_shiftsEachLetter() {
        assertEquals("DEF", CaesarCipher.encode("ABC", 3))
    }

    @Test
    fun encode_wrapsFromZBackToA() {
        assertEquals("ABC", CaesarCipher.encode("XYZ", 3))
    }

    @Test
    fun decode_reversesEncode_forEveryShift() {
        val text = "Password part one is DOMINION!"
        for (shift in 0..25) {
            assertEquals(text, CaesarCipher.decode(CaesarCipher.encode(text, shift), shift))
        }
    }

    @Test
    fun nonLetters_andCase_areKept() {
        assertEquals("Khoor, Zruog 123!", CaesarCipher.encode("Hello, World 123!", 3))
    }

    @Test
    fun normalise_handlesNegativeAndLargeShifts() {
        assertEquals(25, CaesarCipher.normalise(-1))
        assertEquals(1, CaesarCipher.normalise(27))
        assertEquals(0, CaesarCipher.normalise(26))
    }

    @Test
    fun cipherMission_secretShiftDecodesTheKeyLine() {
        assertEquals("DOMINION", CaesarCipher.decode(CipherMission.ciphertextLines.last(), CipherMission.SECRET_SHIFT))
        assertEquals(true, CipherMission.isCorrect(7))
        assertEquals(true, CipherMission.isCorrect(33)) // 33 mod 26 = 7
        assertEquals(false, CipherMission.isCorrect(6))
    }
}
