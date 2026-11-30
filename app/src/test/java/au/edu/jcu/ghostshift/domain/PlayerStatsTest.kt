package au.edu.jcu.ghostshift.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerStatsTest {

    private fun attempt(success: Boolean, trace: Int, hints: Int = 0, minutes: Long = 2) =
        MissionAttempt(MissionCatalog.CIPHER_ID, success, trace, hints, minutes * 60_000, finishedAt = 0)

    @Test
    fun noAttempts_givesEmptyStats() {
        val s = PlayerStats.from(emptyList())
        assertEquals(0, s.totalAttempts)
        assertNull(s.bestTrace)
    }

    @Test
    fun aggregatesAttempts() {
        val s = PlayerStats.from(
            listOf(
                attempt(success = false, trace = 100, hints = 3, minutes = 4),
                attempt(success = true, trace = 30, hints = 1, minutes = 2),
                attempt(success = true, trace = 10, hints = 0, minutes = 3),
            )
        )
        assertEquals(3, s.totalAttempts)
        assertEquals(1, s.missionsCompleted)
        assertEquals(66, s.successRatePercent)
        assertEquals(10, s.bestTrace) // best = lowest trace on a win; the failed 100 doesn't count
        assertEquals(4, s.totalHintsUsed)
        assertEquals(3.0, s.averageMinutes, 0.001)
        assertEquals(listOf("Classical cryptography"), s.conceptsLearned)
    }

    @Test
    fun missionUnlocking_followsOrder() {
        val m1 = MissionCatalog.byId(MissionCatalog.CIPHER_ID)!!
        assertEquals(true, MissionCatalog.isUnlocked(m1, emptySet()))
        val m2 = MissionCatalog.byId(MissionCatalog.OSINT_ID)!!
        assertEquals(false, MissionCatalog.isUnlocked(m2, emptySet()))
        assertEquals(true, MissionCatalog.isUnlocked(m2, setOf(m1.id)))
        val m3 = MissionCatalog.byId(MissionCatalog.PHISHING_ID)!!
        assertEquals(false, MissionCatalog.isUnlocked(m3, setOf(m1.id)))
        assertEquals(true, MissionCatalog.isUnlocked(m3, setOf(m1.id, m2.id)))
        val m4 = MissionCatalog.byId(MissionCatalog.IOT_ID)!!
        assertEquals(false, MissionCatalog.isUnlocked(m4, setOf(m1.id, m2.id)))
        assertEquals(true, MissionCatalog.isUnlocked(m4, setOf(m1.id, m2.id, m3.id)))
        val m5 = MissionCatalog.byId(MissionCatalog.REPORT_ID)!!
        assertEquals(false, MissionCatalog.isUnlocked(m5, setOf(m1.id, m2.id, m3.id)))
        assertEquals(true, MissionCatalog.isUnlocked(m5, setOf(m1.id, m2.id, m3.id, m4.id)))
    }
}
