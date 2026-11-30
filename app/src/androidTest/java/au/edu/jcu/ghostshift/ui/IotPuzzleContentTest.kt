package au.edu.jcu.ghostshift.ui

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import au.edu.jcu.ghostshift.domain.CameraViewport
import au.edu.jcu.ghostshift.ui.mission.IotActions
import au.edu.jcu.ghostshift.ui.mission.IotPuzzleContent
import au.edu.jcu.ghostshift.ui.mission.IotStage
import au.edu.jcu.ghostshift.ui.mission.IotUiState
import au.edu.jcu.ghostshift.ui.theme.GhostShiftTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IotPuzzleContentTest {

    @get:Rule val compose = createComposeRule()

    @Test
    fun selectingACredential_sendsItsId() {
        var chosen: String? = null
        compose.setContent {
            GhostShiftTheme { IotPuzzleContent(IotUiState(), IotActions(onSelectCredential = { chosen = it })) }
        }
        compose.onNodeWithText("admin / admin", substring = true).performClick()
        assertEquals("admin_admin", chosen)
    }

    @Test
    fun documentStage_captureDisabledUntilZoomedIn() {
        compose.setContent {
            GhostShiftTheme {
                IotPuzzleContent(IotUiState(stage = IotStage.DOCUMENT, viewport = CameraViewport(zoom = 1f)), IotActions())
            }
        }
        compose.onNodeWithTag("captureBtn").assertIsNotEnabled()
    }

    @Test
    fun documentStage_captureEnabledWhenZoomedIn() {
        compose.setContent {
            GhostShiftTheme {
                IotPuzzleContent(
                    IotUiState(stage = IotStage.DOCUMENT, viewport = CameraViewport(zoom = CameraViewport.CAPTURE_ZOOM)),
                    IotActions(),
                )
            }
        }
        compose.onNodeWithTag("captureBtn").assertIsEnabled()
    }
}
