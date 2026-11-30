package au.edu.jcu.ghostshift.ui.mission

import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.domain.OsintMission
import au.edu.jcu.ghostshift.domain.UserSettings
import au.edu.jcu.ghostshift.testing.FakeMissionAttemptDao
import au.edu.jcu.ghostshift.testing.FakeSettingsRepository
import au.edu.jcu.ghostshift.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OsintViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val dao = FakeMissionAttemptDao()

    private fun viewModel(difficulty: Difficulty = Difficulty.NORMAL) = OsintViewModel(
        progress = ProgressRepository(dao, Clock { 0L }),
        settings = FakeSettingsRepository(UserSettings(difficulty = difficulty)),
        clock = Clock { 0L },
    )

    @Test
    fun browsing_tracksHistory_andBackReturns() {
        val vm = viewModel()
        vm.search("adrian voss")
        vm.open("news")
        vm.open("home")
        assertEquals("home", vm.state.value.pageId)
        vm.back()
        assertEquals("news", vm.state.value.pageId)
        vm.back()
        assertEquals(OsintMission.SEARCH_PAGE_ID, vm.state.value.pageId)
        assertFalse(vm.state.value.canGoBack)
    }

    @Test
    fun collect_addsOnce_andIgnoresUnknownIds() {
        val vm = viewModel()
        vm.collect(OsintMission.FOUNDED_CLUE)
        vm.collect(OsintMission.FOUNDED_CLUE)
        vm.collect("not_a_clue")
        assertEquals(listOf(OsintMission.FOUNDED_CLUE), vm.state.value.collected)
    }

    @Test
    fun cannotSubmit_beforeFindingTheFormula() {
        val vm = viewModel()
        vm.collect(OsintMission.FOUNDED_CLUE)
        vm.selectPart(OsintMission.FOUNDED_CLUE)
        vm.submit()
        assertEquals(PuzzleStatus.PLAYING, vm.state.value.status)
        assertEquals(0, vm.state.value.trace.value) // no penalty for a blocked attempt
    }

    @Test
    fun selectPart_requiresThePieceToBeCollected() {
        val vm = viewModel()
        vm.selectPart(OsintMission.FOUNDED_CLUE)
        assertNull(vm.state.value.selectedPart)
    }

    @Test
    fun wrongYear_costsTrace_rightYear_solvesAndSaves() {
        val vm = viewModel(Difficulty.NORMAL)
        listOf(OsintMission.POLICY_CLUE, OsintMission.BIRTH_CLUE, OsintMission.FOUNDED_CLUE).forEach(vm::collect)

        vm.selectPart(OsintMission.BIRTH_CLUE)
        vm.submit()
        assertEquals(Difficulty.NORMAL.wrongAnswerPenalty, vm.state.value.trace.value)
        assertEquals(PuzzleStatus.PLAYING, vm.state.value.status)

        vm.selectPart(OsintMission.FOUNDED_CLUE)
        assertEquals("dominion2002", vm.state.value.passwordPreview)
        vm.submit()
        assertEquals(PuzzleStatus.SOLVED, vm.state.value.status)
        val saved = dao.rows.value.single()
        assertEquals(MissionCatalog.OSINT_ID, saved.missionId)
        assertTrue(saved.success)
    }

    @Test
    fun candidates_excludeTheFormulaItself() {
        val vm = viewModel()
        vm.collect(OsintMission.POLICY_CLUE)
        vm.collect(OsintMission.DOG_CLUE)
        assertEquals(listOf(OsintMission.DOG_CLUE), vm.state.value.candidates.map { it.id })
    }

    @Test
    fun tooManyWrongGuesses_getsCaught() {
        val vm = viewModel(Difficulty.HARD)
        listOf(OsintMission.POLICY_CLUE, OsintMission.DOG_CLUE).forEach(vm::collect)
        vm.selectPart(OsintMission.DOG_CLUE)
        repeat(5) { vm.submit() }
        assertEquals(PuzzleStatus.CAUGHT, vm.state.value.status)
        assertFalse(dao.rows.value.single().success)
    }
}
