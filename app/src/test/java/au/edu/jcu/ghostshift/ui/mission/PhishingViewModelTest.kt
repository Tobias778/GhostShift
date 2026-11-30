package au.edu.jcu.ghostshift.ui.mission

import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.domain.PhishingMission
import au.edu.jcu.ghostshift.domain.UserSettings
import au.edu.jcu.ghostshift.testing.FakeMissionAttemptDao
import au.edu.jcu.ghostshift.testing.FakeSettingsRepository
import au.edu.jcu.ghostshift.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PhishingViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val dao = FakeMissionAttemptDao()

    private fun viewModel(difficulty: Difficulty = Difficulty.NORMAL) = PhishingViewModel(
        progress = ProgressRepository(dao, Clock { 0L }),
        settings = FakeSettingsRepository(UserSettings(difficulty = difficulty)),
        clock = Clock { 0L },
    )

    private val allFlags = PhishingMission.email.flags.map { it.id }
    private val aDecoy = PhishingMission.email.decoys.first().id

    @Test
    fun flaggingADecoy_costsTrace_andStaysOnInspect() {
        val vm = viewModel(Difficulty.NORMAL)
        vm.toggleFlag(aDecoy)
        vm.submitFlags()
        assertEquals(PhishingStage.INSPECT, vm.state.value.stage)
        assertEquals(Difficulty.NORMAL.wrongAnswerPenalty, vm.state.value.trace.value)
    }

    @Test
    fun missingAFlag_doesNotAdvance_butDoesNotPenalise() {
        val vm = viewModel()
        allFlags.drop(1).forEach(vm::toggleFlag)
        vm.submitFlags()
        assertEquals(PhishingStage.INSPECT, vm.state.value.stage)
        assertEquals(0, vm.state.value.trace.value)
    }

    @Test
    fun allFlags_advanceToRespondStage() {
        val vm = viewModel()
        allFlags.forEach(vm::toggleFlag)
        vm.submitFlags()
        assertEquals(PhishingStage.RESPOND, vm.state.value.stage)
    }

    @Test
    fun toggleFlag_removesWhenTappedAgain() {
        val vm = viewModel()
        vm.toggleFlag(allFlags.first())
        vm.toggleFlag(allFlags.first())
        assertTrue(vm.state.value.flagged.isEmpty())
    }

    @Test
    fun correctOrder_solvesAndSavesWin() {
        val vm = viewModel()
        allFlags.forEach(vm::toggleFlag)
        vm.submitFlags()
        PhishingMission.responseSteps.forEach(vm::placeStep)
        vm.submitSteps()
        assertEquals(PuzzleStatus.SOLVED, vm.state.value.status)
        val saved = dao.rows.value.single()
        assertEquals(MissionCatalog.PHISHING_ID, saved.missionId)
        assertTrue(saved.success)
    }

    @Test
    fun wrongOrder_costsTrace_andResetsTheSteps() {
        val vm = viewModel(Difficulty.NORMAL)
        allFlags.forEach(vm::toggleFlag)
        vm.submitFlags()
        PhishingMission.responseSteps.reversed().forEach(vm::placeStep)
        vm.submitSteps()
        assertEquals(PuzzleStatus.PLAYING, vm.state.value.status)
        assertEquals(Difficulty.NORMAL.wrongAnswerPenalty, vm.state.value.trace.value)
        assertTrue(vm.state.value.orderedSteps.isEmpty()) // pulled back out to try again
    }

    @Test
    fun cannotSubmitSteps_untilAllPlaced() {
        val vm = viewModel()
        allFlags.forEach(vm::toggleFlag)
        vm.submitFlags()
        vm.placeStep(PhishingMission.responseSteps.first())
        vm.submitSteps() // only one placed -> ignored
        assertEquals(PuzzleStatus.PLAYING, vm.state.value.status)
        assertFalse(vm.state.value.allStepsPlaced)
    }

    @Test
    fun enoughWrongAnswers_getsCaught() {
        val vm = viewModel(Difficulty.HARD)
        repeat(5) { vm.toggleFlag(aDecoy); vm.submitFlags(); vm.toggleFlag(aDecoy) }
        assertEquals(PuzzleStatus.CAUGHT, vm.state.value.status)
        assertFalse(dao.rows.value.single().success)
    }
}
