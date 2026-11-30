package au.edu.jcu.ghostshift.ui.mission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.data.SettingsRepository
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.domain.PhishingMission
import au.edu.jcu.ghostshift.domain.TraceMeter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The two stages of the mission: find the flags, then order the response. */
enum class PhishingStage { INSPECT, RESPOND }

data class PhishingUiState(
    val stage: PhishingStage = PhishingStage.INSPECT,
    /** Ids of parts the player has moved into the Red flags tray. */
    val flagged: List<String> = emptyList(),
    /** The response steps in the order the player has placed them. */
    val orderedSteps: List<String> = emptyList(),
    /** Response steps still waiting to be placed. */
    val stepPool: List<String> = PhishingMission.responseSteps.shuffled(),
    val trace: TraceMeter = TraceMeter(),
    val revealedHints: List<String> = emptyList(),
    val difficulty: Difficulty = Difficulty.NORMAL,
    val status: PuzzleStatus = PuzzleStatus.PLAYING,
    val message: String? = null,
) {
    val hintsLeft: Int get() = PhishingMission.hints.size - revealedHints.size
    val allStepsPlaced: Boolean get() = stepPool.isEmpty()
}

@HiltViewModel
class PhishingViewModel @Inject constructor(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    clock: Clock,
) : ViewModel() {

    private val startedAt = clock.now()
    private val _state = MutableStateFlow(PhishingUiState())
    val state: StateFlow<PhishingUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val difficulty = settings.settings.first().difficulty
            _state.update { it.copy(difficulty = difficulty) }
        }
    }

    /** Move a part of the email into the Red flags tray, or back out of it. */
    fun toggleFlag(id: String) = _state.update { s ->
        if (s.status != PuzzleStatus.PLAYING) s
        else if (id in s.flagged) s.copy(flagged = s.flagged - id, message = null)
        else s.copy(flagged = s.flagged + id, message = null)
    }

    /** Checks the chosen flags. All four correct, none wrong -> move to the response stage. */
    fun submitFlags() {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING) return
        val wrong = s.flagged.filterNot { PhishingMission.isFlag(it) }
        when {
            wrong.isNotEmpty() -> applyTrace(
                s.difficulty.wrongAnswerPenalty,
                s.copy(message = "At least one of those is a normal part of an email, not a warning sign. " +
                    "+${s.difficulty.wrongAnswerPenalty}% trace"),
            )
            !PhishingMission.flagsAreComplete(s.flagged.toSet()) ->
                _state.value = s.copy(message = "Good so far, but you've missed at least one warning sign.")
            else -> _state.value = s.copy(stage = PhishingStage.RESPOND, message = "All warning signs found. Now order the response.")
        }
    }

    /** Place the next response step from the pool into the ordered list. */
    fun placeStep(step: String) = _state.update { s ->
        if (s.status != PuzzleStatus.PLAYING || step !in s.stepPool) s
        else s.copy(orderedSteps = s.orderedSteps + step, stepPool = s.stepPool - step, message = null)
    }

    /** Pull every placed step back out so the player can start the ordering again. */
    fun resetSteps() = _state.update { s ->
        if (s.status != PuzzleStatus.PLAYING) s
        else s.copy(orderedSteps = emptyList(), stepPool = PhishingMission.responseSteps.shuffled(), message = null)
    }

    fun submitSteps() {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING || !s.allStepsPlaced) return
        if (PhishingMission.stepsAreCorrect(s.orderedSteps)) {
            _state.value = s.copy(status = PuzzleStatus.SOLVED, message = "Handled safely. The threat was reported, nothing was clicked.")
            save(success = true)
        } else {
            applyTrace(
                s.difficulty.wrongAnswerPenalty,
                s.copy(
                    orderedSteps = emptyList(),
                    stepPool = PhishingMission.responseSteps.shuffled(),
                    message = "That order isn't the safest. Remember: never interact first. " +
                        "+${s.difficulty.wrongAnswerPenalty}% trace",
                ),
            )
        }
    }

    fun requestHint() {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING || s.hintsLeft == 0) return
        applyTrace(s.difficulty.hintCost, s.copy(revealedHints = s.revealedHints + PhishingMission.hints[s.revealedHints.size]))
    }

    fun result(): MissionResult = _state.value.let {
        MissionResult(it.status == PuzzleStatus.SOLVED, it.trace.value, it.revealedHints.size)
    }

    private fun applyTrace(amount: Int, base: PhishingUiState) {
        val trace = base.trace.raise(amount)
        val caught = trace.isCaught
        _state.value = base.copy(
            trace = trace,
            status = if (caught) PuzzleStatus.CAUGHT else base.status,
            message = if (caught) "Trace hit 100%. In a real inbox, someone would already have clicked." else base.message,
        )
        if (caught) save(success = false)
    }

    private fun save(success: Boolean) {
        val s = _state.value
        viewModelScope.launch {
            progress.recordAttempt(
                missionId = MissionCatalog.PHISHING_ID,
                success = success,
                traceAtEnd = s.trace.value,
                hintsUsed = s.revealedHints.size,
                startedAt = startedAt,
            )
        }
    }
}
