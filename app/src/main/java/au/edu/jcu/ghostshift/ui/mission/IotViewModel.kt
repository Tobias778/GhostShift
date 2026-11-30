package au.edu.jcu.ghostshift.ui.mission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.data.SettingsRepository
import au.edu.jcu.ghostshift.domain.CameraViewport
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.IotMission
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.domain.TraceMeter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Stage 1: confirm the default login. Stage 2: pan/zoom to document the room. */
enum class IotStage { ACCESS, DOCUMENT }

data class IotUiState(
    val stage: IotStage = IotStage.ACCESS,
    val chosenCredential: String? = null,
    val viewport: CameraViewport = CameraViewport(zoom = CameraViewport.START_ZOOM),
    val captured: List<String> = emptyList(),
    val trace: TraceMeter = TraceMeter(),
    val revealedHints: List<String> = emptyList(),
    val difficulty: Difficulty = Difficulty.NORMAL,
    val status: PuzzleStatus = PuzzleStatus.PLAYING,
    val message: String? = null,
) {
    val hintsLeft: Int get() = IotMission.hints.size - revealedHints.size
    val weaknessesFound: Int get() = captured.count { it in IotMission.weaknessIds }
    val totalWeaknesses: Int get() = IotMission.weaknessIds.size
}

@HiltViewModel
class IotViewModel @Inject constructor(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    clock: Clock,
) : ViewModel() {

    private val startedAt = clock.now()
    private val panStep = 0.08f
    private val _state = MutableStateFlow(IotUiState())
    val state: StateFlow<IotUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val difficulty = settings.settings.first().difficulty
            _state.update { it.copy(difficulty = difficulty) }
        }
    }

    fun selectCredential(id: String) = _state.update { s ->
        if (s.status != PuzzleStatus.PLAYING) s else s.copy(chosenCredential = id, message = null)
    }

    fun submitCredential() {
        val s = _state.value
        val chosen = s.chosenCredential
        if (s.status != PuzzleStatus.PLAYING || s.stage != IotStage.ACCESS || chosen == null) return
        if (IotMission.isCorrectCredential(chosen)) {
            _state.value = s.copy(stage = IotStage.DOCUMENT, message = "Default login worked. The camera is yours. Now document the room.")
        } else {
            applyTrace(
                s.difficulty.wrongAnswerPenalty,
                s.copy(message = "That isn't the published default for this model. +${s.difficulty.wrongAnswerPenalty}% trace"),
            )
        }
    }

    fun pan(dx: Float, dy: Float) = _state.update { s ->
        if (s.status != PuzzleStatus.PLAYING) s else s.copy(viewport = s.viewport.panBy(dx * panStep, dy * panStep))
    }

    fun zoomIn() = _state.update { it.copy(viewport = it.viewport.zoomBy(1.3f)) }
    fun zoomOut() = _state.update { it.copy(viewport = it.viewport.zoomBy(1f / 1.3f)) }
    fun recenter() = _state.update { it.copy(viewport = CameraViewport(zoom = CameraViewport.START_ZOOM)) }

    fun capture() {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING || s.stage != IotStage.DOCUMENT) return
        if (!s.viewport.canCapture) {
            _state.value = s.copy(message = "Too far out to focus. Zoom in before you capture.")
            return
        }
        val hotspot = IotMission.hotspotAt(s.viewport)
        when {
            hotspot == null -> _state.value = s.copy(message = "Nothing of note in frame. Pan around the room.")
            !hotspot.weakness -> applyTrace(
                s.difficulty.hintCost,
                s.copy(message = "${hotspot.label}: not a security issue. A wasted capture adds noise. +${s.difficulty.hintCost}% trace"),
            )
            hotspot.id in s.captured -> _state.value = s.copy(message = "Already documented: ${hotspot.label}")
            else -> {
                val captured = s.captured + hotspot.id
                if (IotMission.allWeaknessesFound(captured.toSet())) {
                    _state.value = s.copy(captured = captured, status = PuzzleStatus.SOLVED, message = "All weaknesses documented. Evidence sent to the report.")
                    save(success = true)
                } else {
                    _state.value = s.copy(captured = captured, message = "Documented: ${hotspot.label}")
                }
            }
        }
    }

    fun requestHint() {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING || s.hintsLeft == 0) return
        applyTrace(s.difficulty.hintCost, s.copy(revealedHints = s.revealedHints + IotMission.hints[s.revealedHints.size]))
    }

    fun result(): MissionResult = _state.value.let {
        MissionResult(it.status == PuzzleStatus.SOLVED, it.trace.value, it.revealedHints.size)
    }

    private fun applyTrace(amount: Int, base: IotUiState) {
        val trace = base.trace.raise(amount)
        val caught = trace.isCaught
        _state.value = base.copy(
            trace = trace,
            status = if (caught) PuzzleStatus.CAUGHT else base.status,
            message = if (caught) "Trace hit 100%. Security noticed the camera session and cut it." else base.message,
        )
        if (caught) save(success = false)
    }

    private fun save(success: Boolean) {
        val s = _state.value
        viewModelScope.launch {
            progress.recordAttempt(
                missionId = MissionCatalog.IOT_ID,
                success = success,
                traceAtEnd = s.trace.value,
                hintsUsed = s.revealedHints.size,
                startedAt = startedAt,
            )
        }
    }
}
