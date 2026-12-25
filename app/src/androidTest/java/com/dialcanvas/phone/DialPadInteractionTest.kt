package com.dialcanvas.phone

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import org.junit.Rule
import org.junit.Test

class DialPadInteractionTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun launchDialPad() {
        composeRule.setContent {
            MaterialTheme {
                DialPad(onDial = { false })
            }
        }
    }

    private fun enterDigits(digits: String) {
        digits.forEach { digit ->
            composeRule.onNodeWithContentDescription(digit.toString()).performClick()
        }
    }

    @Test
    fun deleteTapRemovesOnlyLastDigit() {
        launchDialPad()
        enterDigits("1234")

        composeRule.onNodeWithText("Delete").performClick()

        composeRule.onNodeWithTag("dial-number-field").assertTextEquals("123")
    }

    @Test
    fun deleteLongPressClearsNumberAndUndoRestoresIt() {
        launchDialPad()
        enterDigits("987654")

        composeRule.onNodeWithText("Delete").performTouchInput {
            longClick()
        }

        composeRule.onNodeWithTag("dial-number-field").assertTextEquals("")
        composeRule.onNodeWithText("Undo clear").performClick()
        composeRule.onNodeWithTag("dial-number-field").assertTextEquals("987654")
    }
}
