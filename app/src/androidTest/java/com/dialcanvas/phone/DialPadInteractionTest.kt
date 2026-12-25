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
import org.junit.Assert.assertEquals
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

    private fun numberField() =
        composeRule.onNodeWithTag("dial-number-field", useUnmergedTree = true)

    private fun deleteControl() =
        composeRule.onNodeWithContentDescription(
            "Delete last digit; hold to clear entire number"
        )

    @Test
    fun dialingRequiresExplicitButtonPressAndKeepsNumberWhenHandoffFails() {
        var requestedNumber: String? = null
        composeRule.setContent {
            MaterialTheme {
                DialPad(onDial = {
                    requestedNumber = it
                    false
                })
            }
        }

        enterDigits("2025550100")
        composeRule.runOnIdle {
            assertEquals(null, requestedNumber)
        }

        composeRule.onNodeWithText("Open system dialer").performClick()
        composeRule.runOnIdle {
            assertEquals("2025550100", requestedNumber)
        }
        numberField().assertTextEquals("2025550100")
    }

    @Test
    fun deleteTapRemovesOnlyLastDigit() {
        launchDialPad()
        enterDigits("1234")

        deleteControl().performClick()

        numberField().assertTextEquals("123")
    }

    @Test
    fun deleteLongPressClearsNumberAndUndoRestoresIt() {
        launchDialPad()
        enterDigits("987654")

        deleteControl().performTouchInput {
            longClick()
        }

        numberField().assertTextEquals("")
        composeRule.onNodeWithText("Undo clear").performClick()
        numberField().assertTextEquals("987654")
    }
}
