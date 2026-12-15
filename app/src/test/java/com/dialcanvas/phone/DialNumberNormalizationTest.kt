package com.dialcanvas.phone

import org.junit.Assert.assertEquals
import org.junit.Test

class DialNumberNormalizationTest {
 @Test fun formattedNumber() {
  assertEquals("+919876543210", normalizeDialNumber("+91 (98765) 43210"))
 }
 @Test fun unsupportedCharacters() {
  assertEquals("12*3#", normalizeDialNumber("1a2+*3#"))
 }
 @Test fun lengthLimit() {
  assertEquals("1".repeat(40), normalizeDialNumber("1".repeat(60)))
 }
}
