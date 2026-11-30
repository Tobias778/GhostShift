package au.edu.jcu.ghostshift.ui

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import au.edu.jcu.ghostshift.domain.OsintMission
import au.edu.jcu.ghostshift.ui.mission.OsintActions
import au.edu.jcu.ghostshift.ui.mission.OsintPuzzleContent
import au.edu.jcu.ghostshift.ui.mission.OsintUiState
import au.edu.jcu.ghostshift.ui.theme.GhostShiftTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OsintPuzzleContentTest {

    @get:Rule val compose = createComposeRule()

    @Test
    fun tappingAClue_sendsItsId() {
        var collected: String? = null
        compose.setContent {
            GhostShiftTheme {
                OsintPuzzleContent(
                    state = OsintUiState(pageId = "news"),
                    actions = OsintActions(onCollect = { collected = it }),
                )
            }
        }
        compose.onNodeWithText("Voss founded Ayakasides in 2002", substring = true).performClick()
        assertEquals(OsintMission.FOUNDED_CLUE, collected)
    }

    @Test
    fun notebook_withoutFormula_hidesLoginButton() {
        compose.setContent {
            GhostShiftTheme { OsintPuzzleContent(OsintUiState(collected = listOf(OsintMission.FOUNDED_CLUE)), OsintActions()) }
        }
        compose.onNodeWithTag("notebookTab").performClick()
        compose.onNodeWithText("Log in to AVOSS-LT").assertDoesNotExist()
    }

    @Test
    fun notebook_withFormula_showsPreview_andLoginNeedsASelection() {
        compose.setContent {
            GhostShiftTheme {
                OsintPuzzleContent(OsintUiState(collected = listOf(OsintMission.POLICY_CLUE, OsintMission.FOUNDED_CLUE)), OsintActions())
            }
        }
        compose.onNodeWithTag("notebookTab").performClick()
        compose.onNodeWithTag("passwordPreview").assertTextEquals("dominion____")
        compose.onNodeWithText("Log in to AVOSS-LT").assertIsNotEnabled()
    }
}
