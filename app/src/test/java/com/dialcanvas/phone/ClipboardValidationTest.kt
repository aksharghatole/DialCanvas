package com.dialcanvas.phone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClipboardValidationTest {
 @Test fun rejectsAmbiguousText() {
  assertNull(clipboardDialNumber("Order 12345"))
  assertNull(clipboardDialNumber("12345\n67890"))
  assertNull(clipboardDialNumber("12345\t67890"))
  assertNull(clipboardDialNumber("12345\u202867890"))
  assertNull(clipboardDialNumber("2026/12/17"))
  assertNull(clipboardDialNumber("a+123"))
  assertNull(clipboardDialNumber("123+456"))
  assertNull(clipboardDialNumber("++123"))
  assertNull(clipboardDialNumber("1".repeat(41)))
 }
 @Test fun acceptsFormattedNumbers() {
  assertEquals("+441234567890", clipboardDialNumber(" +44 (1234) 567-890 "))
  assertEquals("123", clipboardDialNumber("١٢٣"))
 }
}
