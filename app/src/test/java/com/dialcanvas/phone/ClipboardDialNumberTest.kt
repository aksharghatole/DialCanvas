package com.dialcanvas.phone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClipboardDialNumberTest {
    @Test
    fun acceptsFormattedInternationalNumber() {
        assertEquals("+442079460123", clipboardDialNumber("+44 (20) 7946-0123"))
    }

    @Test
    fun convertsUnicodeDecimalDigitsToAscii() {
        assertEquals("123456", clipboardDialNumber("１２３٤٥٦"))
    }

    @Test
    fun rejectsMultipleLinesAndSpreadsheetCells() {
        listOf("123\n456", "123\t456", "123\r456").forEach {
            assertNull(clipboardDialNumber(it))
        }
    }

    @Test
    fun rejectsLettersAndUnsupportedSymbols() {
        listOf("Call 123", "123,456", "123/456").forEach {
            assertNull(clipboardDialNumber(it))
        }
    }

    @Test
    fun rejectsMisplacedOrRepeatedInternationalPrefix() {
        listOf("12+34", "++1234", "+1+234").forEach {
            assertNull(clipboardDialNumber(it))
        }
    }

    @Test
    fun rejectsUnbalancedOrNestedParentheses() {
        listOf("+44 (20 7946-0123", "+44 20) 7946-0123", "+44 ((20)) 7946-0123").forEach {
            assertNull(clipboardDialNumber(it))
        }
    }

    @Test
    fun rejectsOverlongNumbersAndServiceCodeOnlyValues() {
        assertNull(clipboardDialNumber("1".repeat(41)))
        assertNull(clipboardDialNumber("*#"))
        assertNull(clipboardDialNumber(null))
    }
}
