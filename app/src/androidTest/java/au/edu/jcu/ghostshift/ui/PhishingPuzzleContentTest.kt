package au.edu.jcu.ghostshift.ui

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import au.edu.jcu.ghostshift.domain.PhishingMission
import au.edu.jcu.ghostshift.ui.mission.PhishingActions
import au.edu.jcu.ghostshift.ui.mission.PhishingPuzzleContent
import au.edu.jcu.ghostshift.ui.mission.PhishingStage
import au.edu.jcu.ghostshift.ui.mission.PhishingUiState
import au.edu.jcu.ghostshift.ui.theme.GhostShiftTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhishingPuzzleContentTest {

    @get:Rule val compose = createComposeRule()

    @Test
    fun tappingAnEmailPart_sendsItsId() {
        var toggled: String? = null
        compose.setContent {
            GhostShiftTheme { PhishingPuzzleContent(PhishingUiState(), PhishingActions(onToggleFlag = { toggled = it })) }
        }
        compose.onNodeWithText(PhishingMission.email.flags.first().text).performClick()
        assertEquals(PhishingMission.email.flags.first().id, toggled)
    }

    @Test
    fun checkFlagsButton_disabledWhenNothingFlagged() {
        compose.setContent { GhostShiftTheme { PhishingPuzzleContent(PhishingUiState(), PhishingActions()) } }
        compose.onNodeWithTag("checkFlags").assertIsNotEnabled()
    }

    @Test
    fun respondStage_confirmDisabledUntilAllStepsPlaced() {
        compose.setContent {
            GhostShiftTheme {
                PhishingPuzzleContent(
                    PhishingUiState(stage = PhishingStage.RESPOND, orderedSteps = emptyList(), stepPool = PhishingMission.responseSteps),
                    PhishingActions(),
                )
            }
        }
        compose.onNodeWithTag("submitSteps").assertIsNotEnabled()
    }
}
