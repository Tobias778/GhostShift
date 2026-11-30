package au.edu.jcu.ghostshift.domain

/** Injected so tests can control time instead of depending on the system clock. */
fun interface Clock {
    fun now(): Long
}
