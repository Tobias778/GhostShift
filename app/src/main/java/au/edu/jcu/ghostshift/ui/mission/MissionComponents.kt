package au.edu.jcu.ghostshift.ui.mission

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import au.edu.jcu.ghostshift.ui.theme.Alert

/** Shared by every mission: how close the player is to being detected. */
@Composable
fun TraceBar(value: Int, fraction: Float, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row {
            Text("Trace", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text(
                "$value%",
                style = MaterialTheme.typography.labelLarge,
                color = if (value >= 50) Alert else MaterialTheme.colorScheme.onSurface,
            )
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
