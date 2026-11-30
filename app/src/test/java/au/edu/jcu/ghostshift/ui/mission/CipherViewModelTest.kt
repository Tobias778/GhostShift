package au.edu.jcu.ghostshift.ui.mission

import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.domain.CipherMission
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.UserSettings
import au.edu.jcu.ghostshift.testing.FakeMissionAttemptDao
import au.edu.jcu.ghostshift.testing.FakeSettingsRepository
import au.edu.jcu.ghostshift.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CipherViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val dao = FakeMissionAttemptDao()

    private fun viewModel(difficulty: Difficulty = Difficulty.NORMAL) = CipherViewModel(
        progress = ProgressRepository(dao, Clock { 0L }),
        settings = FakeSettingsRepository(UserSettings(difficulty = difficulty)),
        clock = Clock { 0L },
    )

    @Test
    fun correctShift_solvesAndSavesWin() {
        val vm = viewModel()
        vm.setShift(CipherMission.SECRET_SHIFT)
        vm.lockIn()

        val s = vm.state.value
        assertEquals(PuzzleStatus.SOLVED, s.status)
        assertEquals("DOMINION", s.decoded.last())
        assertTrue(dao.rows.value.single().success)
    }

    @Test
    fun wrongShift_raisesTraceByDifficultyPenalty() {
        val vm = viewModel(Difficulty.HARD)
        vm.setShift(3)
        vm.lockIn()
        assertEquals(Difficulty.HARD.wrongAnswerPenalty, vm.state.value.trace.value)
        assertEquals(PuzzleStatus.PLAYING, vm.state.value.status)
    }

    @Test
    fun hints_costTrace_andRunOut() {
        val vm = viewModel(Difficulty.EASY)
        repeat(CipherMission.hints.size + 2) { vm.requestHint() } // extra taps do nothing
        val s = vm.state.value
        assertEquals(CipherMission.hints.size, s.revealedHints.size)
        assertEquals(CipherMission.hints.size * Difficulty.EASY.hintCost, s.trace.value)
    }

    @Test
    fun tooManyMistakes_getsCaught_andSavesLoss() {
        val vm = viewModel(Difficulty.HARD) // 20% per wrong answer -> caught on the 5th
        vm.setShift(1)
        repeat(5) { vm.lockIn() }
        assertEquals(PuzzleStatus.CAUGHT, vm.state.value.status)
        assertEquals(false, dao.rows.value.single().success)
    }

    @Test
    fun shiftChanges_areIgnoredAfterSolving_andMessageClearsOnMove() {
        val vm = viewModel()
        vm.setShift(2); vm.lockIn()
        vm.nudge(1)
        assertNull(vm.state.value.message)
        vm.setShift(CipherMission.SECRET_SHIFT); vm.lockIn()
        vm.setShift(0)
        assertEquals(CipherMission.SECRET_SHIFT, vm.state.value.shift)
    }

    @Test
    fun nudge_wrapsAround() {
        val vm = viewModel()
        vm.nudge(-1)
        assertEquals(25, vm.state.value.shift)
    }
}
