package au.edu.jcu.ghostshift.domain

/**
 * How close the player is to being "detected". Mistakes and hints raise it;
 * at [MAX] the mission fails. Immutable, so every change returns a new meter.
 */
@JvmInline
value class TraceMeter(val value: Int = 0) {

    init {
        require(value in 0..MAX) { "Trace must be between 0 and $MAX, was $value" }
    }

    /** Adds [amount] (negative amounts are ignored) and caps the result at [MAX]. */
    fun raise(amount: Int): TraceMeter = TraceMeter((value + amount.coerceAtLeast(0)).coerceAtMost(MAX))

    val isCaught: Boolean get() = value >= MAX

    val fraction: Float get() = value / MAX.toFloat()

    companion object {
        const val MAX = 100
    }
}
