package au.edu.jcu.ghostshift.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IotMissionTest {

    @Test
    fun onlyTheFactoryDefault_isCorrect() {
        assertTrue(IotMission.isCorrectCredential("admin_admin"))
        assertFalse(IotMission.isCorrectCredential("unique"))
        assertFalse(IotMission.isCorrectCredential("none"))
    }

    @Test
    fun exactlyOneCredentialIsMarkedCorrect() {
        assertEquals(1, IotMission.credentialOptions.count { it.correct })
    }

    @Test
    fun hotspotAt_findsAWeakness_whenCentred() {
        val sticky = IotMission.hotspots.first { it.id == "sticky_note" }
        val v = CameraViewport(cx = sticky.x, cy = sticky.y, zoom = 2f)
        assertEquals("sticky_note", IotMission.hotspotAt(v)?.id)
    }

    @Test
    fun hotspotAt_returnsNull_whenAimingAtEmptySpace() {
        val v = CameraViewport(cx = 0.5f, cy = 0.5f, zoom = 2f) // middle of the room, no hotspot
        assertNull(IotMission.hotspotAt(v))
    }

    @Test
    fun allWeaknessesFound_needsEveryWeakness_butIgnoresDecoys() {
        assertFalse(IotMission.allWeaknessesFound(setOf("sticky_note")))
        assertTrue(IotMission.allWeaknessesFound(IotMission.weaknessIds))
        assertTrue(IotMission.allWeaknessesFound(IotMission.weaknessIds + "plant"))
    }

    @Test
    fun thereAreThreeWeaknesses_andTheDecoysAreNotCounted() {
        assertEquals(3, IotMission.weaknessIds.size)
        assertFalse("plant" in IotMission.weaknessIds)
        assertFalse("clock" in IotMission.weaknessIds)
    }
}
