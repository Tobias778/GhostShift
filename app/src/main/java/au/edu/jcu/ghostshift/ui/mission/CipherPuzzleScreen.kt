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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import au.edu.jcu.ghostshift.ui.theme.Alert
import au.edu.jcu.ghostshift.ui.theme.TerminalGreen
import kotlinx.coroutines.delay

@Composable
fun CipherPuzzleScreen(
    onFinished: (MissionResult) -> Unit,
    onAbort: () -> Unit,
    viewModel: CipherViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Short pause so the player sees the result before the debrief opens.
    LaunchedEffect(state.status) {
        if (state.status != PuzzleStatus.PLAYING) {
            delay(1_200)
            onFinished(viewModel.result())
        }
    }

    CipherPuzzleContent(
        state = state,
        onShiftChange = viewModel::setShift,
        onNudge = viewModel::nudge,
        onHint = viewModel::requestHint,
        onLockIn = viewModel::lockIn,
        onAbort = onAbort,
    )
}

/** Stateless, so it can be previewed and UI-tested without Hilt. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CipherPuzzleContent(
    state: CipherUiState,
    onShiftChange: (Int) -> Unit,
    onNudge: (Int) -> Unit,
    onHint: () -> Unit,
    onLockIn: () -> Unit,
    onAbort: () -> Unit,
) {
    val playing = state.status == PuzzleStatus.PLAYING
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("voss_memo.enc") },
                navigationIcon = {
                    IconButton(onClick = onAbort) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TraceBar(state.trace.value, state.trace.fraction)

            MemoPanel("INTERCEPTED MESSAGE", state.ciphertext, highlight = false)
            MemoPanel("DECRYPTED OUTPUT", state.decoded, highlight = state.status == PuzzleStatus.SOLVED, tag = "decoded")

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Cipher shift", Modifier.weight(1f))
                Text(
                    "${state.shift}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("shiftValue"),
                )
            }
            Slider(
                value = state.shift.toFloat(),
                onValueChange = { onShiftChange(it.toInt()) },
                valueRange = 0f..25f,
                steps = 24,
                enabled = playing,
                modifier = Modifier.semantics { contentDescription = "Cipher shift slider" },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { onNudge(-1) }, enabled = playing, modifier = Modifier.weight(1f)) { Text("− Shift") }
                OutlinedButton(onClick = { onNudge(1) }, enabled = playing, modifier = Modifier.weight(1f)) { Text("Shift +") }
            }

            Button(onClick = onLockIn, enabled = playing, modifier = Modifier.fillMaxWidth()) {
                Text("Lock in this shift")
            }

            state.message?.let {
                Text(
                    it,
                    color = if (state.status == PuzzleStatus.SOLVED) TerminalGreen else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            HorizontalDivider()
            TextButton(onClick = onHint, enabled = playing && state.hintsLeft > 0) {
                Text("💡 Request hint (+${state.difficulty.hintCost}% trace) · ${state.hintsLeft} left")
            }
            state.revealedHints.forEachIndexed { i, hint ->
                Text("${i + 1}. $hint", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun TraceBar(value: Int, fraction: Float) {
    Column {
        Row {
            Text("Trace", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text("$value%", style = MaterialTheme.typography.labelLarge, color = if (value >= 50) Alert else MaterialTheme.colorScheme.onSurface)
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = if (value >= 50) Alert else MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .semantics { contentDescription = "Trace meter at $value percent" },
        )
    }
}

@Composable
private fun MemoPanel(label: String, lines: List<String>, highlight: Boolean, tag: String? = null) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(if (tag != null) Modifier.testTag(tag) else Modifier) {
                lines.forEach { line ->
                    Text(
                        line,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (highlight) TerminalGreen else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
