package au.edu.jcu.ghostshift.ui.mission

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import au.edu.jcu.ghostshift.domain.CipherMission
import au.edu.jcu.ghostshift.ui.navigation.MissionDebriefRoute
import au.edu.jcu.ghostshift.ui.theme.Alert
import au.edu.jcu.ghostshift.ui.theme.TerminalGreen

@Composable
fun MissionDebriefScreen(args: MissionDebriefRoute, onRetry: () -> Unit, onDone: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            if (args.success) "MISSION COMPLETE" else "TRACE COMPLETE",
            style = MaterialTheme.typography.headlineMedium,
            color = if (args.success) TerminalGreen else Alert,
        )
        Text("Final trace: ${args.trace}% · Hints used: ${args.hintsUsed}")

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("What you just learned", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(CipherMission.DEBRIEF, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Finding for your report", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                Text(
                    "Severity: Critical\nIssue: Sensitive memo protected by a trivially breakable cipher.\n" +
                        "Fix: Use the operating system's full-disk encryption and an approved algorithm (e.g. AES-256).",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        if (!args.success) OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Try again") }
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Back to contracts") }
    }
}
