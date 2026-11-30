package au.edu.jcu.ghostshift.ui.mission

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import android.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.ghostshift.domain.CameraViewport
import au.edu.jcu.ghostshift.domain.IotMission
import au.edu.jcu.ghostshift.ui.theme.Alert
import au.edu.jcu.ghostshift.ui.theme.Amber
import au.edu.jcu.ghostshift.ui.theme.TerminalGreen
import kotlinx.coroutines.delay

@Composable
fun IotPuzzleScreen(
    onFinished: (MissionResult) -> Unit,
    onAbort: () -> Unit,
    viewModel: IotViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.status) {
        if (state.status != PuzzleStatus.PLAYING) {
            delay(1_200)
            onFinished(viewModel.result())
        }
    }

    IotPuzzleContent(
        state = state,
        actions = IotActions(
            onSelectCredential = viewModel::selectCredential,
            onSubmitCredential = viewModel::submitCredential,
            onPan = viewModel::pan,
            onZoomIn = viewModel::zoomIn,
            onZoomOut = viewModel::zoomOut,
            onRecenter = viewModel::recenter,
            onCapture = viewModel::capture,
            onHint = viewModel::requestHint,
            onAbort = onAbort,
        ),
    )
}

data class IotActions(
    val onSelectCredential: (String) -> Unit = {},
    val onSubmitCredential: () -> Unit = {},
    val onPan: (Float, Float) -> Unit = { _, _ -> },
    val onZoomIn: () -> Unit = {},
    val onZoomOut: () -> Unit = {},
    val onRecenter: () -> Unit = {},
    val onCapture: () -> Unit = {},
    val onHint: () -> Unit = {},
    val onAbort: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IotPuzzleContent(state: IotUiState, actions: IotActions) {
    val playing = state.status == PuzzleStatus.PLAYING
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Camera: ${IotMission.DEVICE}") },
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

            state.message?.let {
                Text(
                    it,
                    color = if (state.status == PuzzleStatus.SOLVED) TerminalGreen else Amber,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            when (state.stage) {
                IotStage.ACCESS -> AccessStage(state, actions, playing)
                IotStage.DOCUMENT -> DocumentStage(state, actions, playing)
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
private fun AccessStage(state: IotUiState, actions: IotActions, playing: Boolean) {
    Text("1 · Confirm the camera's default login", style = MaterialTheme.typography.titleMedium)
    Text(
        "Recon says the ${IotMission.DEVICE} was never reconfigured. Which login is its published factory default?",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    IotMission.credentialOptions.forEach { option ->
        Row(
            Modifier
                .fillMaxWidth()
                .selectable(
                    selected = state.chosenCredential == option.id,
                    enabled = playing,
                    onClick = { actions.onSelectCredential(option.id) },
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = state.chosenCredential == option.id, onClick = null)
            Text(option.label, Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
    Button(
        onClick = actions.onSubmitCredential,
        enabled = playing && state.chosenCredential != null,
        modifier = Modifier.fillMaxWidth().testTag("submitCredential"),
    ) { Text("Try this login") }
}

@Composable
private fun DocumentStage(state: IotUiState, actions: IotActions, playing: Boolean) {
    Text("2 · Document the room", style = MaterialTheme.typography.titleMedium)
    Text(
        "Pan with the arrows and zoom in. Centre the crosshair on a problem and capture it. " +
            "Found ${state.weaknessesFound} of ${state.totalWeaknesses}.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    CameraView(state.viewport, state.captured)

    // Pan pad: up / (left right) / down, plus zoom.
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        PanButton("Tilt up", Icons.Filled.KeyboardArrowUp, playing) { actions.onPan(0f, -1f) }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            PanButton("Pan left", Icons.Filled.KeyboardArrowLeft, playing) { actions.onPan(-1f, 0f) }
            PanButton("Pan right", Icons.Filled.KeyboardArrowRight, playing) { actions.onPan(1f, 0f) }
        }
        PanButton("Tilt down", Icons.Filled.KeyboardArrowDown, playing) { actions.onPan(0f, 1f) }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = actions.onZoomOut, enabled = playing, modifier = Modifier.weight(1f)) {
            Icon(Icons.Filled.Remove, contentDescription = "Zoom out"); Text(" Zoom")
        }
        OutlinedButton(onClick = actions.onZoomIn, enabled = playing, modifier = Modifier.weight(1f).testTag("zoomIn")) {
            Icon(Icons.Filled.Add, contentDescription = "Zoom in"); Text(" Zoom")
        }
        OutlinedButton(onClick = actions.onRecenter, enabled = playing, modifier = Modifier.weight(1f)) { Text("Recentre") }
    }

    Button(
        onClick = actions.onCapture,
        enabled = playing && state.viewport.canCapture,
        modifier = Modifier.fillMaxWidth().testTag("captureBtn"),
    ) { Text(if (state.viewport.canCapture) "📷 Capture evidence" else "Zoom in to capture") }

    if (state.captured.isNotEmpty()) {
        Text("Evidence captured", style = MaterialTheme.typography.titleSmall)
        state.captured.mapNotNull { id -> IotMission.hotspots.firstOrNull { it.id == id } }.forEach { h ->
            Text("• ${h.finding}", style = MaterialTheme.typography.bodySmall, color = TerminalGreen)
        }
    }
}

@Composable
private fun PanButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, enabled = enabled, modifier = Modifier.padding(2.dp)) {
        Icon(icon, contentDescription = label)
    }
}

/** A stylised CCTV view drawn on a Canvas. Scene objects move with pan/zoom. */
@Composable
private fun CameraView(viewport: CameraViewport, captured: List<String>) {
    val labelColor = MaterialTheme.colorScheme.onSurface.toArgb()
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .semantics {
                contentDescription = "Camera view. Zoom ${"%.1f".format(viewport.zoom)} times. " +
                    "Use the pan and zoom buttons below, then capture."
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFF0E1512)) // dark room
            val z = viewport.zoom
            // Scene point (sx,sy in 0..1) -> screen, so the viewport centre sits at canvas centre.
            fun toScreen(sx: Float, sy: Float): Offset = Offset(
                x = size.width / 2f + (sx - viewport.cx) * size.width * z,
                y = size.height / 2f + (sy - viewport.cy) * size.height * z,
            )

            // Floor and back wall, so panning feels like a room.
            drawLine(Color(0xFF24403A), toScreen(0f, 0.62f), toScreen(1f, 0.62f), strokeWidth = 2f)
            drawLine(Color(0xFF1A2E29), toScreen(0f, 0.18f), toScreen(1f, 0.18f), strokeWidth = 2f)

            val unit = size.minDimension * z
            IotMission.hotspots.forEach { h ->
                val p = toScreen(h.x, h.y)
                val found = h.id in captured
                drawObject(h.id, p, unit, found)
                if (found) drawCircle(TerminalGreen, radius = 0.09f * unit, center = p, style = Stroke(width = 3f))
                // Label under each object.
                drawContext.canvas.nativeCanvas.drawText(
                    h.label,
                    p.x,
                    p.y + 0.11f * unit,
                    Paint().apply {
                        color = if (found) TerminalGreen.toArgb() else labelColor
                        textSize = 0.045f * unit
                        textAlign = Paint.Align.CENTER
                        isAntiAlias = true
                    },
                )
            }

            // Centre crosshair.
            val c = Offset(size.width / 2f, size.height / 2f)
            val armColor = if (viewport.canCapture) Amber else Color(0x66FFFFFF)
            drawLine(armColor, c.copy(x = c.x - 24f), c.copy(x = c.x + 24f), strokeWidth = 2f)
            drawLine(armColor, c.copy(y = c.y - 24f), c.copy(y = c.y + 24f), strokeWidth = 2f)
            drawRect(armColor, topLeft = Offset(c.x - 30f, c.y - 24f), size = Size(60f, 48f), style = Stroke(width = 1.5f))
        }
        Text(
            "● REC",
            color = Alert,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(8.dp).testTag("recLabel"),
        )
    }
}

/** Draws a simple, recognisable icon for each scene object. */
private fun DrawScope.drawObject(id: String, p: Offset, unit: Float, found: Boolean) {
    val s = 0.07f * unit
    val body = if (found) TerminalGreen else Color(0xFFB9C2BD)
    when (id) {
        "sticky_note" -> {
            drawRect(Color(0xFFE8C65A), topLeft = Offset(p.x - s, p.y - s), size = Size(s * 2, s * 2))
            drawLine(Color(0xFF6B5A20), Offset(p.x - s * 0.5f, p.y), Offset(p.x + s * 0.5f, p.y), strokeWidth = 2f)
        }
        "open_cabinet" -> {
            drawRect(body, topLeft = Offset(p.x - s, p.y - s), size = Size(s * 2, s * 2.4f), style = Stroke(width = 3f))
            drawLine(body, Offset(p.x, p.y - s), Offset(p.x + s * 1.4f, p.y - s * 1.3f), strokeWidth = 3f) // open door
        }
        "propped_door" -> {
            drawRect(body, topLeft = Offset(p.x - s * 0.7f, p.y - s * 1.4f), size = Size(s * 1.4f, s * 2.8f), style = Stroke(width = 3f))
            drawCircle(body, radius = 3f, center = Offset(p.x + s * 0.4f, p.y))
        }
        "plant" -> {
            drawCircle(Color(0xFF3E8E5A), radius = s * 0.9f, center = Offset(p.x, p.y - s * 0.6f)) // leaves
            drawRect(Color(0xFF7A5A3A), topLeft = Offset(p.x - s * 0.5f, p.y + s * 0.2f), size = Size(s, s * 0.9f)) // pot
        }
        "clock" -> {
            drawCircle(body, radius = s, center = p, style = Stroke(width = 3f))
            drawLine(body, p, Offset(p.x, p.y - s * 0.7f), strokeWidth = 3f)
            drawLine(body, p, Offset(p.x + s * 0.5f, p.y), strokeWidth = 3f)
        }
        else -> drawCircle(body, radius = s, center = p)
    }
}
