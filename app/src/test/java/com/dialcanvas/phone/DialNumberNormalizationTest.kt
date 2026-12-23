package com.dialcanvas.phone

import org.junit.Assert.assertEquals
import org.junit.Test

class DialNumberNormalizationTest {
    @Test
    fun keepsDigitsAndFormattingSeparators() {
        assertEquals("+12025550100", normalizeDialNumber("+1 (202) 555-0100"))
    }

    @Test
    fun stopsBeforeAlphabeticExtensionAndItsDigits() {
        assertEquals("5550100", normalizeDialNumber("555-0100 ext 123"))
    }

    @Test
    fun keepsOnlyOneLeadingPlus() {
        assertEquals("+123", normalizeDialNumber("++1+23"))
    }

    @Test
    fun normalizesUnicodeDigitsToAscii() {
        assertEquals("123", normalizeDialNumber("١٢٣"))
    }

    @Test
    fun enforcesMaximumDialStringLength() {
        assertEquals("1".repeat(40), normalizeDialNumber("1".repeat(45)))
    }
 @Test fun alphabeticExtensionStopsFurtherDigits() {
  assertEquals("5550100", normalizeDialNumber("555-0100 ext 123"))
 }
}
