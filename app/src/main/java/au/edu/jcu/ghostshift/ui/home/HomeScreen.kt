package au.edu.jcu.ghostshift.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeScreen(
    onStartMission: (String) -> Unit,
    onOpenPasswordLab: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(state, onStartMission, onOpenPasswordLab)
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onStartMission: (String) -> Unit,
    onOpenPasswordLab: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("GHOST SHIFT", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                "Contract #0417 · Authorised penetration test",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { EthicsCard() }
        items(state.cards, key = { it.mission.id }) { card ->
            MissionRow(card, onClick = { onStartMission(card.mission.id) })
        }
        item {
            OutlinedButton(onClick = onOpenPasswordLab, modifier = Modifier.fillMaxWidth()) {
                Text("Open the Password Lab (live breach check)")
            }
        }
    }
}

@Composable
private fun EthicsCard() {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("You are a white-hat hacker", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Ayakasides has hired you and signed off the scope of this test. Permission is what " +
                        "separates security testing from a crime. Only ever test systems you are authorised to test.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun MissionRow(card: MissionCard, onClick: () -> Unit) {
    val m = card.mission
    val status = when {
        card.completed -> "completed"
        card.unlocked -> "available"
        !m.playable -> "coming soon"
        else -> "locked"
    }
    ElevatedCard(
        onClick = onClick,
        enabled = card.unlocked,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Mission ${m.number}, ${m.title}, $status" },
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = when {
                    card.completed -> Icons.Filled.CheckCircle
                    card.unlocked -> Icons.Filled.PlayArrow
                    else -> Icons.Filled.Lock
                },
                contentDescription = null,
                tint = if (card.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("Mission ${m.number} · ${m.concept}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Text(m.title, style = MaterialTheme.typography.titleMedium)
                Text(m.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                when {
                    card.bestTrace != null -> Text("Best trace: ${card.bestTrace}%", style = MaterialTheme.typography.labelSmall)
                    !m.playable -> Text("Coming soon", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
