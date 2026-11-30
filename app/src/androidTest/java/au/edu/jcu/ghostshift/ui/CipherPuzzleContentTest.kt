package au.edu.jcu.ghostshift.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import au.edu.jcu.ghostshift.domain.CaesarCipher
import au.edu.jcu.ghostshift.domain.CipherMission
import au.edu.jcu.ghostshift.ui.mission.CipherPuzzleContent
import au.edu.jcu.ghostshift.ui.mission.CipherUiState
import au.edu.jcu.ghostshift.ui.mission.PuzzleStatus
import au.edu.jcu.ghostshift.ui.theme.GhostShiftTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** GUI tests for the stateless puzzle composable (no Hilt or database needed). */
@RunWith(AndroidJUnit4::class)
class CipherPuzzleContentTest {

    @get:Rule val compose = createComposeRule()

    private fun setContent(initial: CipherUiState = CipherUiState()) {
        compose.setContent {
            GhostShiftTheme {
                var state by remember { mutableStateOf(initial) }
                CipherPuzzleContent(
                    state = state,
                    onShiftChange = { state = state.copy(shift = CaesarCipher.normalise(it)) },
                    onNudge = { state = state.copy(shift = CaesarCipher.normalise(state.shift + it)) },
                    onHint = {},
                    onLockIn = {},
                    onAbort = {},
                )
            }
        }
    }

    @Test
    fun shiftPlusButton_incrementsShift() {
        setContent()
        compose.onNodeWithText("Shift +").performClick()
        compose.onNodeWithTag("shiftValue").assertTextEquals("1")
    }

    @Test
    fun secretShift_showsPlaintextInDecodedPanel() {
        setContent(CipherUiState(shift = CipherMission.SECRET_SHIFT))
        compose.onNodeWithText("DOMINION").assertExists()
    }

    @Test
    fun solvedPuzzle_disablesLockIn() {
        setContent(CipherUiState(shift = CipherMission.SECRET_SHIFT, status = PuzzleStatus.SOLVED))
        compose.onNodeWithText("Lock in this shift").assertIsNotEnabled()
    }
}
