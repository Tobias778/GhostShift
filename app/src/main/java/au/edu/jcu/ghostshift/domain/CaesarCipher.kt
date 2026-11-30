package au.edu.jcu.ghostshift.domain

/**
 * A letter-shift (Caesar) cipher. Each letter A-Z moves [shift] places along the
 * alphabet and wraps from Z back to A. Anything that is not a letter (spaces,
 * digits, punctuation) passes through unchanged, and letter case is kept.
 */
object CaesarCipher {

    private const val ALPHABET_SIZE = 26

    fun encode(text: String, shift: Int): String = transform(text, shift)

    fun decode(text: String, shift: Int): String = transform(text, -shift)

    /** Brings any shift, including negative or very large ones, into the range 0..25. */
    fun normalise(shift: Int): Int = Math.floorMod(shift, ALPHABET_SIZE)

    private fun transform(text: String, shift: Int): String {
        val k = normalise(shift)
        return buildString(text.length) {
            for (ch in text) {
                append(
                    when (ch) {
                        in 'A'..'Z' -> 'A' + (ch - 'A' + k) % ALPHABET_SIZE
                        in 'a'..'z' -> 'a' + (ch - 'a' + k) % ALPHABET_SIZE
                        else -> ch
                    }
                )
            }
        }
    }
}
