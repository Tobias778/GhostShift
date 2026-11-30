package au.edu.jcu.ghostshift.ui.mission

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionBriefScreen(onAccept: () -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mission 1 · Briefing") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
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
            BriefCard(
                "Rules of engagement",
                "Client: Ayakasides Corporation (signed scope on file)\n" +
                    "In scope: CEO laptop AVOSS-LT, office network 10.0.4.0/24\n" +
                    "Out of scope: anything that damages, disrupts or deletes",
            )
            BriefCard(
                "The intercept",
                "You captured a memo from the CEO's laptop. It was 'encrypted' with a letter-shift cipher: " +
                    "every letter moved the same number of places along the alphabet. Find that number.",
            )
            BriefCard(
                "How you're scored",
                "Hints and wrong answers raise your trace. At 100% the target notices you and the test fails. " +
                    "You can change the difficulty in Settings.",
            )
            Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) { Text("Accept and start") }
        }
    }
}

@Composable
private fun BriefCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
