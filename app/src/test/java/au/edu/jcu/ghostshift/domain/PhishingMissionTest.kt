package au.edu.jcu.ghostshift.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhishingMissionTest {

    @Test
    fun isFlag_trueForWarningSigns_falseForDecoys() {
        PhishingMission.email.flags.forEach { assertTrue(it.id, PhishingMission.isFlag(it.id)) }
        PhishingMission.email.decoys.forEach { assertFalse(it.id, PhishingMission.isFlag(it.id)) }
    }

    @Test
    fun flagsAreComplete_onlyWhenExactlyAllFlagsChosen() {
        val all = PhishingMission.email.flags.map { it.id }.toSet()
        assertTrue(PhishingMission.flagsAreComplete(all))
        assertFalse(PhishingMission.flagsAreComplete(all.drop(1).toSet())) // missing one
        assertFalse(PhishingMission.flagsAreComplete(all + "company_logo")) // includes a decoy
    }

    @Test
    fun responseSteps_mustBeInExactOrder() {
        assertTrue(PhishingMission.stepsAreCorrect(PhishingMission.responseSteps))
        assertFalse(PhishingMission.stepsAreCorrect(PhishingMission.responseSteps.reversed()))
    }

    @Test
    fun doNotInteract_isAlwaysTheFirstStep() {
        assertEquals("Do not click the link or open attachments", PhishingMission.responseSteps.first())
    }

    @Test
    fun flagsAndDecoys_haveDistinctIds() {
        val ids = (PhishingMission.email.flags.map { it.id } + PhishingMission.email.decoys.map { it.id })
        assertEquals(ids.size, ids.toSet().size)
    }
}
