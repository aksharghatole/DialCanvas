package com.dialcanvas.phone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DialNumberNormalizationTest {
 @Test fun formattedNumber() {
  assertEquals("+919876543210", normalizeDialNumber("+91 (98765) 43210"))
 }
 @Test fun unsupportedCharacters() {
  assertEquals("1", normalizeDialNumber("1a2+*3#"))
 }
 @Test fun lengthLimit() {
  assertEquals("1".repeat(40), normalizeDialNumber("1".repeat(60)))
 }
 @Test fun internationalDecimalDigits() {
  assertEquals("+919876543210", normalizeDialNumber("+९१ ९८७६५४३२१०"))
  assertEquals("123", normalizeDialNumber("١٢٣"))
 }
 @Test fun clipboardNumber() {
  assertEquals("+919876543210", clipboardDialNumber("+91 (98765) 43210"))
  assertEquals("123#", clipboardDialNumber("１２３#"))
  assertNull(clipboardDialNumber(null))
  assertNull(clipboardDialNumber("text only +*#"))
 }
 @Test fun clipboardRejectsMultipleFieldsAndMisplacedInternationalPrefix() {
  assertNull(clipboardDialNumber("123\\t456"))
  assertNull(clipboardDialNumber("123\\n456"))
  assertNull(clipboardDialNumber("12+34"))
  assertNull(clipboardDialNumber("++123"))
  assertNull(clipboardDialNumber("+".repeat(2) + "123"))
 }
 @Test fun clipboardEnforcesCanonicalLengthAfterFormatting() {
  assertEquals("1".repeat(40), clipboardDialNumber("1".repeat(40)))
  assertNull(clipboardDialNumber("1".repeat(41)))
  assertEquals("+123", clipboardDialNumber("+ (123) "))
 }


 @Test fun keypadAppendAndBackspaceRespectDialStringBoundaries() {
  assertEquals("1234", appendDigit("123", '4'))
  assertEquals("123", appendDigit("123", 'x'))
  assertEquals("1".repeat(40), appendDigit("1".repeat(40), '2'))
  assertEquals("12", backspaceDialNumber("123"))
  assertEquals("", backspaceDialNumber("123", clearAll = true))
  assertEquals("", backspaceDialNumber(""))
 }
 @Test fun normalizationKeepsOnlyOneLeadingPlusAndDialableSymbols() {
  assertEquals("+1", normalizeDialNumber("++1a2+3*#"))
  assertEquals("123", normalizeDialNumber("☎ 1-2-3"))
 }

 @Test fun clipboardRejectsActualRecordAndSpreadsheetSeparators() {
  listOf("\\n", "\\r", "\\t", "\\u2028", "\\u2029").forEach { separator ->
   assertNull(clipboardDialNumber("123${separator}456"))
  }
  assertEquals("123456", clipboardDialNumber("123 456"))
 }

 @Test fun alphabeticExtensionStopsFurtherDigits() {
  assertEquals("5550100", normalizeDialNumber("555-0100 ext 123"))
 }
}
