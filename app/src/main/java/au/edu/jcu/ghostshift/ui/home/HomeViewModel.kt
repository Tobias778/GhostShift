package au.edu.jcu.ghostshift.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.domain.Mission
import au.edu.jcu.ghostshift.domain.MissionCatalog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MissionCard(
    val mission: Mission,
    val unlocked: Boolean,
    val completed: Boolean,
    val bestTrace: Int?,
)

data class HomeUiState(val cards: List<MissionCard> = emptyList())

@HiltViewModel
class HomeViewModel @Inject constructor(progress: ProgressRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = progress.bestRuns
        .map { best ->
            val done = best.keys
            HomeUiState(
                MissionCatalog.all.map { m ->
                    MissionCard(
                        mission = m,
                        unlocked = MissionCatalog.isUnlocked(m, done),
                        completed = m.id in done,
                        bestTrace = best[m.id]?.bestTrace,
                    )
                }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
