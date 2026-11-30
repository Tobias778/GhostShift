package au.edu.jcu.ghostshift.ui.mission

import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.domain.CameraViewport
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.IotMission
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.domain.UserSettings
import au.edu.jcu.ghostshift.testing.FakeMissionAttemptDao
import au.edu.jcu.ghostshift.testing.FakeSettingsRepository
import au.edu.jcu.ghostshift.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class IotViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val dao = FakeMissionAttemptDao()

    private fun viewModel(difficulty: Difficulty = Difficulty.NORMAL) = IotViewModel(
        progress = ProgressRepository(dao, Clock { 0L }),
        settings = FakeSettingsRepository(UserSettings(difficulty = difficulty)),
        clock = Clock { 0L },
    )

    /** Aims the camera at a hotspot and zooms in enough to capture. */
    private fun IotViewModel.aimAt(id: String) {
        val h = IotMission.hotspots.first { it.id == id }
        // Nudge the viewport to the hotspot by replaying pans is fiddly; set via zoom+recenter+pan.
        recenter()
        zoomIn(); zoomIn(); zoomIn() // zoom 1 -> ~2.2, above the capture threshold
        // Pan toward the hotspot in several steps (pan step is 0.08).
        repeat(12) {
            val v = state.value.viewport
            val dx = (h.x - v.cx)
            val dy = (h.y - v.cy)
            pan(if (dx > 0.001f) 1f else if (dx < -0.001f) -1f else 0f, if (dy > 0.001f) 1f else if (dy < -0.001f) -1f else 0f)
        }
    }

    @Test
    fun wrongCredential_costsTrace_rightOne_opensDocumentStage() {
        val vm = viewModel(Difficulty.NORMAL)
        vm.selectCredential("unique")
        vm.submitCredential()
        assertEquals(IotStage.ACCESS, vm.state.value.stage)
        assertEquals(Difficulty.NORMAL.wrongAnswerPenalty, vm.state.value.trace.value)

        vm.selectCredential("admin_admin")
        vm.submitCredential()
        assertEquals(IotStage.DOCUMENT, vm.state.value.stage)
    }

    @Test
    fun captureBlocked_whenZoomedOut() {
        val vm = viewModel()
        vm.selectCredential("admin_admin"); vm.submitCredential()
        // Viewport starts at zoom 1 (can't capture).
        assertFalse(vm.state.value.viewport.canCapture)
        vm.capture()
        assertTrue(vm.state.value.captured.isEmpty())
    }

    @Test
    fun capturingAllWeaknesses_solvesAndSaves() {
        val vm = viewModel()
        vm.selectCredential("admin_admin"); vm.submitCredential()
        IotMission.weaknessIds.forEach { id ->
            vm.aimAt(id)
            vm.capture()
        }
        assertEquals(PuzzleStatus.SOLVED, vm.state.value.status)
        val saved = dao.rows.value.single()
        assertEquals(MissionCatalog.IOT_ID, saved.missionId)
        assertTrue(saved.success)
    }

    @Test
    fun capturingADecoy_addsNoEvidence_butSomeTrace() {
        val vm = viewModel(Difficulty.NORMAL)
        vm.selectCredential("admin_admin"); vm.submitCredential()
        vm.aimAt("plant")
        vm.capture()
        assertEquals(0, vm.state.value.weaknessesFound)
        assertEquals(Difficulty.NORMAL.hintCost, vm.state.value.trace.value)
    }

    @Test
    fun startsZoomedIn_soPanningHasRoom_butCaptureStillNeedsMoreZoom() {
        val vm = viewModel()
        assertEquals(CameraViewport.START_ZOOM, vm.state.value.viewport.zoom, 0.0001f)
        assertFalse(vm.state.value.viewport.canCapture) // START_ZOOM is below CAPTURE_ZOOM
    }
}
