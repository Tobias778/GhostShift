package au.edu.jcu.ghostshift.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TraceMeterTest {

    @Test
    fun raise_addsAmount() {
        assertEquals(15, TraceMeter(10).raise(5).value)
    }

    @Test
    fun raise_capsAtMax_andMarksCaught() {
        val meter = TraceMeter(95).raise(20)
        assertEquals(TraceMeter.MAX, meter.value)
        assertTrue(meter.isCaught)
    }

    @Test
    fun raise_ignoresNegativeAmounts() {
        assertEquals(40, TraceMeter(40).raise(-30).value)
    }

    @Test
    fun belowMax_isNotCaught() {
        assertFalse(TraceMeter(99).isCaught)
    }

    @Test(expected = IllegalArgumentException::class)
    fun constructor_rejectsOutOfRange() {
        TraceMeter(101)
    }
}
