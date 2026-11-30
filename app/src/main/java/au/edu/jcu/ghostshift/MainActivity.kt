package au.edu.jcu.ghostshift

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import au.edu.jcu.ghostshift.ui.navigation.GhostShiftNavHost
import au.edu.jcu.ghostshift.ui.theme.GhostShiftTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GhostShiftTheme {
                GhostShiftNavHost()
            }
        }
    }
}
