package au.edu.jcu.ghostshift.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// Terminal-green palette. Text on background is above WCAG AA contrast (about 12:1).
val TerminalGreen = Color(0xFF7DFFB8)
val Amber = Color(0xFFE8B04A)
val Alert = Color(0xFFFF8A7A)
private val Background = Color(0xFF101614)
private val Surface = Color(0xFF16201D)
private val SurfaceHigh = Color(0xFF1E2C28)
private val OnSurface = Color(0xFFD6ECE2)

private val GhostColors = darkColorScheme(
    primary = TerminalGreen,
    onPrimary = Color(0xFF00210F),
    secondary = Amber,
    onSecondary = Color(0xFF2A1A00),
    error = Alert,
    background = Background,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = Color(0xFFA9C4B9),
    surfaceContainer = Surface,
    surfaceContainerHigh = SurfaceHigh,
    outline = Color(0xFF3C5A50),
)

private val Mono = FontFamily.Monospace

private val GhostTypography = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontFamily = Mono),
        headlineMedium = headlineMedium.copy(fontFamily = Mono),
        headlineSmall = headlineSmall.copy(fontFamily = Mono),
        titleLarge = titleLarge.copy(fontFamily = Mono),
        titleMedium = titleMedium.copy(fontFamily = Mono),
        labelLarge = labelLarge.copy(fontFamily = Mono),
    )
}

@Composable
fun GhostShiftTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GhostColors, typography = GhostTypography, content = content)
}
