package com.dialcanvas.phone

import org.junit.Assert.*
import org.junit.Test

class SavedNumbersTest {
    @Test fun validOnly() {
        assertTrue(isSavableNumber("+441234567890"))
        assertTrue(isSavableNumber("012345"))
        listOf("", "+", "*123#", "12+34", "12 34", "9".repeat(41)).forEach {
            assertFalse(isSavableNumber(it))
        }
    }

    @Test fun persistedValuesAreValidatedAndBounded() {
        val values = (1..40).map(Int::toString).toSet() + setOf("bad", "*123#")
        val saved = validSavedNumbers(values)
        assertEquals(MAX_SAVED_NUMBERS, saved.size)
        assertTrue(saved.all(::isSavableNumber))
    }
}
