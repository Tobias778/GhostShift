package au.edu.jcu.ghostshift.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import au.edu.jcu.ghostshift.data.ProgressRepository
import au.edu.jcu.ghostshift.data.SettingsRepository
import au.edu.jcu.ghostshift.domain.Difficulty
import au.edu.jcu.ghostshift.domain.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val progress: ProgressRepository,
) : ViewModel() {

    val settings: StateFlow<UserSettings> =
        settingsRepo.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun setDifficulty(d: Difficulty) = viewModelScope.launch { settingsRepo.setDifficulty(d) }
    fun setSound(on: Boolean) = viewModelScope.launch { settingsRepo.setSoundOn(on) }
    fun setReducedMotion(on: Boolean) = viewModelScope.launch { settingsRepo.setReducedMotion(on) }
    fun resetProgress() = viewModelScope.launch { progress.resetProgress() }
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val s by viewModel.settings.collectAsStateWithLifecycle()
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)

        Text("Difficulty", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            Difficulty.entries.forEachIndexed { i, d ->
                SegmentedButton(
                    selected = s.difficulty == d,
                    onClick = { viewModel.setDifficulty(d) },
                    shape = SegmentedButtonDefaults.itemShape(i, Difficulty.entries.size),
                ) { Text(d.label) }
            }
        }
        Text(
            "Hint cost: +${s.difficulty.hintCost}% · Wrong answer: +${s.difficulty.wrongAnswerPenalty}%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        ToggleRow("Sound effects", s.soundOn, viewModel::setSound)
        ToggleRow("Reduce motion", s.reducedMotion, viewModel::setReducedMotion)

        Text("Your data", style = MaterialTheme.typography.titleMedium)
        Text(
            "Ghost Shift has no accounts and no analytics. Progress stays in a local database on this phone. " +
                "The Password Lab sends only the first 5 characters of a password's hash, never the password.",
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Delete all my progress")
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Delete all progress?") },
            text = { Text("This removes every mission attempt and stat from this phone. It can't be undone.") },
            confirmButton = {
                TextButton(onClick = { viewModel.resetProgress(); confirmReset = false }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onChange, role = Role.Switch),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}
