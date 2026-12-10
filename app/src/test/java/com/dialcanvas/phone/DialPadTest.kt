package com.dialcanvas.phone
import org.junit.Assert.assertEquals
import org.junit.Test
class DialPadTest {
 @Test fun acceptsDigits() { assertEquals("+911", appendDigit("+91", '1')) }
 @Test fun rejectsInvalid() { assertEquals("12", appendDigit("12", 'x')) }
 @Test fun boundsLength() { val n = "1".repeat(40); assertEquals(n, appendDigit(n, '2')) }
}
