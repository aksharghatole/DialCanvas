package com.dialcanvas.phone

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import org.junit.Rule
import org.junit.Test

class DialPadInteractionTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun launchDialPad() {
        composeRule.activityRule.scenario.onActivity {
            composeRule.setContent {
                MaterialTheme {
                    DialPad(onDial = { false })
                }
            }
        }
    }

    @Test
    fun deleteTapRemovesOnlyLastDigit() {
        launchDialPad()
        composeRule.onNode(hasSetTextAction()).performTextInput("1234")

        composeRule.onNodeWithText("Delete").performClick()

        composeRule.onNode(hasSetTextAction()).assertTextEquals("123")
    }

    @Test
    fun deleteLongPressClearsNumberAndUndoRestoresIt() {
        launchDialPad()
        composeRule.onNode(hasSetTextAction()).performTextInput("987654")

        composeRule.onNodeWithText("Delete").performTouchInput {
            longClick()
        }

        composeRule.onNode(hasSetTextAction()).assertTextEquals("")
        composeRule.onNodeWithText("Undo clear").assertExists().performClick()
        composeRule.onNode(hasSetTextAction()).assertTextEquals("987654")
    }
}
