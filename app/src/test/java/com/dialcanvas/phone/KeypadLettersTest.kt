package com.dialcanvas.phone

import org.junit.Assert.assertEquals
import org.junit.Test

class KeypadLettersTest {
 @Test fun standardMapping() {
  assertEquals(listOf("ABC", "DEF", "GHI", "JKL", "MNO", "PQRS", "TUV", "WXYZ"),
   ('2'..'9').map(::keypadLetters))
 }
 @Test fun otherKeysHaveNoLetters() {
  for (key in "01*#+") assertEquals("", keypadLetters(key))
 }
}
