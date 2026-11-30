package au.edu.jcu.ghostshift.ui.mission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.data.SettingsRepository
import au.edu.jcu.ghostshift.domain.CaesarCipher
import au.edu.jcu.ghostshift.domain.CipherMission
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.Difficulty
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

enum class PuzzleStatus { PLAYING, SOLVED, CAUGHT }

data class CipherUiState(
    val ciphertext: List<String> = CipherMission.ciphertextLines,
    val shift: Int = 0,
    val trace: TraceMeter = TraceMeter(),
    val revealedHints: List<String> = emptyList(),
    val difficulty: Difficulty = Difficulty.NORMAL,
    val status: PuzzleStatus = PuzzleStatus.PLAYING,
    val message: String? = null,
) {
    /** Recomputed from the shift, so the UI never shows a stale decryption. */
    val decoded: List<String> get() = ciphertext.map { CaesarCipher.decode(it, shift) }
    val hintsLeft: Int get() = CipherMission.hints.size - revealedHints.size
}

data class MissionResult(val success: Boolean, val trace: Int, val hintsUsed: Int)

@HiltViewModel
class CipherViewModel @Inject constructor(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    clock: Clock,
) : ViewModel() {

    private val startedAt = clock.now()
    private val _state = MutableStateFlow(CipherUiState())
    val state: StateFlow<CipherUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val difficulty = settings.settings.first().difficulty
            _state.update { it.copy(difficulty = difficulty) }
        }
    }

    fun setShift(shift: Int) {
        if (_state.value.status != PuzzleStatus.PLAYING) return
        _state.update { it.copy(shift = CaesarCipher.normalise(shift), message = null) }
    }

    fun nudge(delta: Int) = setShift(_state.value.shift + delta)

    fun requestHint() {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING || s.hintsLeft == 0) return
        val next = CipherMission.hints[s.revealedHints.size]
        applyTrace(s.difficulty.hintCost, s.copy(revealedHints = s.revealedHints + next))
    }

    /** Commits the current shift as the answer. */
    fun lockIn() {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING) return
        if (CipherMission.isCorrect(s.shift)) {
            _state.value = s.copy(status = PuzzleStatus.SOLVED, message = "Decrypted. Password part one: DOMINION")
            save(success = true)
        } else {
            applyTrace(
                s.difficulty.wrongAnswerPenalty,
                s.copy(message = "That shift doesn't produce readable English. +${s.difficulty.wrongAnswerPenalty}% trace"),
            )
        }
    }

    fun result(): MissionResult = _state.value.let {
        MissionResult(it.status == PuzzleStatus.SOLVED, it.trace.value, it.revealedHints.size)
    }

    private fun applyTrace(amount: Int, base: CipherUiState) {
        val trace = base.trace.raise(amount)
        val caught = trace.isCaught
        _state.value = base.copy(
            trace = trace,
            status = if (caught) PuzzleStatus.CAUGHT else base.status,
            message = if (caught) "Trace hit 100%. The target noticed you." else base.message,
        )
        if (caught) save(success = false)
    }

    private fun save(success: Boolean) {
        val s = _state.value
        viewModelScope.launch {
            progress.recordAttempt(
                missionId = MissionCatalog.CIPHER_ID,
                success = success,
                traceAtEnd = s.trace.value,
                hintsUsed = s.revealedHints.size,
                startedAt = startedAt,
            )
        }
    }
}
