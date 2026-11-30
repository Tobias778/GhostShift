package au.edu.jcu.ghostshift.ui.mission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.data.SettingsRepository
import au.edu.jcu.ghostshift.domain.Clock
import au.edu.jcu.ghostshift.domain.Clue
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.domain.OsintMission
import au.edu.jcu.ghostshift.domain.PasswordCheck
import au.edu.jcu.ghostshift.domain.TraceMeter
import au.edu.jcu.ghostshift.domain.WebPage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OsintUiState(
    val query: String = "",
    val pageId: String = OsintMission.SEARCH_PAGE_ID,
    /** null until the player has searched at least once. */
    val results: List<WebPage>? = null,
    /** Pages visited before the current one, for the in-game Back button. */
    val history: List<String> = emptyList(),
    val collected: List<String> = emptyList(),
    val selectedPart: String? = null,
    val trace: TraceMeter = TraceMeter(),
    val revealedHints: List<String> = emptyList(),
    val difficulty: Difficulty = Difficulty.NORMAL,
    val status: PuzzleStatus = PuzzleStatus.PLAYING,
    val message: String? = null,
) {
    val page: WebPage get() = OsintMission.page(pageId)
    val canGoBack: Boolean get() = history.isNotEmpty()
    /** The player can only build a password once they've found the rule. */
    val knowsFormula: Boolean get() = OsintMission.POLICY_CLUE in collected
    val candidates: List<Clue>
        get() = collected.filter { it != OsintMission.POLICY_CLUE }.mapNotNull { OsintMission.clues[it] }
    val passwordPreview: String
        get() = OsintMission.PASSWORD_PART_ONE + (selectedPart?.let { OsintMission.clues[it]?.value } ?: "____")
    val hintsLeft: Int get() = OsintMission.hints.size - revealedHints.size
}

@HiltViewModel
class OsintViewModel @Inject constructor(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    clock: Clock,
) : ViewModel() {

    private val startedAt = clock.now()
    private val _state = MutableStateFlow(OsintUiState())
    val state: StateFlow<OsintUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val difficulty = settings.settings.first().difficulty
            _state.update { it.copy(difficulty = difficulty) }
        }
    }

    fun onQueryChange(q: String) = _state.update { it.copy(query = q) }

    fun search(query: String = _state.value.query) {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING || query.isBlank()) return
        _state.value = s.copy(
            query = query,
            results = OsintMission.search(query),
            pageId = OsintMission.SEARCH_PAGE_ID,
            history = if (s.pageId == OsintMission.SEARCH_PAGE_ID) s.history else s.history + s.pageId,
        )
    }

    fun open(pageId: String) {
        val s = _state.value
        if (pageId == s.pageId) return
        _state.value = s.copy(pageId = pageId, history = s.history + s.pageId)
    }

    fun back() = _state.update { s ->
        if (s.history.isEmpty()) s else s.copy(pageId = s.history.last(), history = s.history.dropLast(1))
    }

    /** Pins a fact to the notebook. Collecting twice does nothing. */
    fun collect(clueId: String) = _state.update { s ->
        if (s.status != PuzzleStatus.PLAYING || clueId in s.collected || clueId !in OsintMission.clues) s
        else s.copy(collected = s.collected + clueId, message = "Pinned: ${OsintMission.clues.getValue(clueId).label}")
    }

    fun selectPart(clueId: String) = _state.update { s ->
        if (s.status != PuzzleStatus.PLAYING || clueId !in s.collected) s else s.copy(selectedPart = clueId, message = null)
    }

    fun requestHint() {
        val s = _state.value
        if (s.status != PuzzleStatus.PLAYING || s.hintsLeft == 0) return
        applyTrace(s.difficulty.hintCost, s.copy(revealedHints = s.revealedHints + OsintMission.hints[s.revealedHints.size]))
    }

    fun submit() {
        val s = _state.value
        val part = s.selectedPart
        if (s.status != PuzzleStatus.PLAYING || !s.knowsFormula || part == null) return
        when (val result = OsintMission.checkPassword(part)) {
            PasswordCheck.Accepted -> {
                _state.value = s.copy(
                    status = PuzzleStatus.SOLVED,
                    message = "Access granted to AVOSS-LT with ${OsintMission.passwordFor(part)}",
                )
                save(success = true)
            }
            is PasswordCheck.Rejected -> applyTrace(
                s.difficulty.wrongAnswerPenalty,
                s.copy(message = "${result.reason} +${s.difficulty.wrongAnswerPenalty}% trace"),
            )
        }
    }

    fun result(): MissionResult = _state.value.let {
        MissionResult(it.status == PuzzleStatus.SOLVED, it.trace.value, it.revealedHints.size)
    }

    private fun applyTrace(amount: Int, base: OsintUiState) {
        val trace = base.trace.raise(amount)
        val caught = trace.isCaught
        _state.value = base.copy(
            trace = trace,
            status = if (caught) PuzzleStatus.CAUGHT else base.status,
            message = if (caught) "Trace hit 100%. Ayakasides' security team locked the account." else base.message,
        )
        if (caught) save(success = false)
    }

    private fun save(success: Boolean) {
        val s = _state.value
        viewModelScope.launch {
            progress.recordAttempt(
                missionId = MissionCatalog.OSINT_ID,
                success = success,
                traceAtEnd = s.trace.value,
                hintsUsed = s.revealedHints.size,
                startedAt = startedAt,
            )
        }
    }
}
