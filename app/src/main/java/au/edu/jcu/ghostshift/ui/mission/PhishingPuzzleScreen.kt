package au.edu.jcu.ghostshift.ui.mission

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.ghostshift.domain.PhishingMission
import au.edu.jcu.ghostshift.ui.theme.Alert
import au.edu.jcu.ghostshift.ui.theme.Amber
import au.edu.jcu.ghostshift.ui.theme.TerminalGreen
import kotlinx.coroutines.delay

@Composable
fun PhishingPuzzleScreen(
    onFinished: (MissionResult) -> Unit,
    onAbort: () -> Unit,
    viewModel: PhishingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.status) {
        if (state.status != PuzzleStatus.PLAYING) {
            delay(1_200)
            onFinished(viewModel.result())
        }
    }

    PhishingPuzzleContent(
        state = state,
        actions = PhishingActions(
            onToggleFlag = viewModel::toggleFlag,
            onSubmitFlags = viewModel::submitFlags,
            onPlaceStep = viewModel::placeStep,
            onResetSteps = viewModel::resetSteps,
            onSubmitSteps = viewModel::submitSteps,
            onHint = viewModel::requestHint,
            onAbort = onAbort,
        ),
    )
}

data class PhishingActions(
    val onToggleFlag: (String) -> Unit = {},
    val onSubmitFlags: () -> Unit = {},
    val onPlaceStep: (String) -> Unit = {},
    val onResetSteps: () -> Unit = {},
    val onSubmitSteps: () -> Unit = {},
    val onHint: () -> Unit = {},
    val onAbort: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhishingPuzzleContent(state: PhishingUiState, actions: PhishingActions) {
    val playing = state.status == PuzzleStatus.PLAYING
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Phishing triage") },
                navigationIcon = {
                    IconButton(onClick = actions.onAbort) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Abort mission")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TraceBar(state.trace.value, state.trace.fraction)
            EmailCard()

            state.message?.let {
                Text(
                    it,
                    color = when (state.status) {
                        PuzzleStatus.SOLVED -> TerminalGreen
                        else -> Amber
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            when (state.stage) {
                PhishingStage.INSPECT -> InspectStage(state, actions, playing)
                PhishingStage.RESPOND -> RespondStage(state, actions, playing)
            }

            HorizontalDivider()
            TextButton(onClick = actions.onHint, enabled = playing && state.hintsLeft > 0) {
                Text("💡 Request hint (+${state.difficulty.hintCost}% trace) · ${state.hintsLeft} left")
            }
            state.revealedHints.forEachIndexed { i, hint ->
                Text("${i + 1}. $hint", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun EmailCard() {
    val email = PhishingMission.email
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(14.dp)) {
            Text("From: ${email.sender}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            Text("Subject: ${email.subject}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall, color = Alert)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(email.body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun InspectStage(state: PhishingUiState, actions: PhishingActions, playing: Boolean) {
    val email = PhishingMission.email
    // Flags and decoys are shown together and in a fixed order, so the player must decide which is which.
    val parts = (email.flags.map { it.id to it.text } + email.decoys.map { it.id to it.text }).sortedBy { it.first }

    Text("1 · Drag every warning sign into Red flags", style = MaterialTheme.typography.titleMedium)
    Text(
        "Tap a part of the email to flag it. Tap a flagged item to put it back. Normal parts should stay put.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    parts.filter { it.first !in state.flagged }.forEach { (id, text) ->
        PartChip(text = text, flagged = false, enabled = playing, onClick = { actions.onToggleFlag(id) })
    }

    Text("🚩 Red flags", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
    if (state.flagged.isEmpty()) {
        Text("Empty. Tap suspicious parts above.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Column(Modifier.testTag("redFlags"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        state.flagged.forEach { id ->
            val text = parts.first { it.first == id }.second
            PartChip(text = text, flagged = true, enabled = playing, onClick = { actions.onToggleFlag(id) })
        }
    }

    Button(
        onClick = actions.onSubmitFlags,
        enabled = playing && state.flagged.isNotEmpty(),
        modifier = Modifier.fillMaxWidth().testTag("checkFlags"),
    ) { Text("Check flags") }
}

@Composable
private fun PartChip(text: String, flagged: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        enabled = enabled,
        colors = CardDefaults.cardColors(
            containerColor = if (flagged) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = if (flagged) "$text. Flagged. Tap to remove." else "$text. Tap to flag." },
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Icon(
                if (flagged) Icons.Filled.Close else Icons.Filled.Flag,
                contentDescription = null,
                tint = if (flagged) Alert else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RespondStage(state: PhishingUiState, actions: PhishingActions, playing: Boolean) {
    Text("2 · Put the response in the safest order", style = MaterialTheme.typography.titleMedium)

    Column(Modifier.testTag("orderedSteps"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        state.orderedSteps.forEachIndexed { i, step ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                    Text(step, Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    if (state.stepPool.isNotEmpty()) {
        Text("Tap the step that comes next:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        state.stepPool.forEach { step ->
            Card(
                onClick = { actions.onPlaceStep(step) },
                enabled = playing,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(step, Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = actions.onResetSteps, enabled = playing && state.orderedSteps.isNotEmpty(), modifier = Modifier.weight(1f)) {
            Text("Reset")
        }
        Button(
            onClick = actions.onSubmitSteps,
            enabled = playing && state.allStepsPlaced,
            modifier = Modifier.weight(1f).testTag("submitSteps"),
        ) { Text("Confirm") }
    }
}
