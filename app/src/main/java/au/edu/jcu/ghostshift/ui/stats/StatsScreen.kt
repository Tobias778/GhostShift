package au.edu.jcu.ghostshift.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.domain.MissionCatalog
import au.edu.jcu.ghostshift.domain.PlayerStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(progress: ProgressRepository) : ViewModel() {
    val stats: StateFlow<PlayerStats> =
        progress.stats.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlayerStats())
}

@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    StatsContent(stats)
}

@Composable
fun StatsContent(stats: PlayerStats) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Operator stats", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Text(
            "Stored only on this device. Nothing is uploaded.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("Missions", "${stats.missionsCompleted}/${MissionCatalog.all.size}", Modifier.weight(1f))
            StatTile("Success rate", "${stats.successRatePercent}%", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("Best trace", stats.bestTrace?.let { "$it%" } ?: "—", Modifier.weight(1f))
            StatTile("Hints used", "${stats.totalHintsUsed}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("Attempts", "${stats.totalAttempts}", Modifier.weight(1f))
            StatTile("Avg. time", "%.1f min".format(stats.averageMinutes), Modifier.weight(1f))
        }

        Text("Concepts learned", style = MaterialTheme.typography.titleMedium)
        if (stats.conceptsLearned.isEmpty()) {
            Text("Complete a mission to add its concept here.", style = MaterialTheme.typography.bodySmall)
        } else {
            stats.conceptsLearned.forEach { AssistChip(onClick = {}, label = { Text(it) }) }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
