package com.dialcanvas.phone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContactPickerTest {
    @Test fun onlyOrdinarySelectedNumbersAreAccepted() {
        assertEquals("+441234567890", pickedContactNumber("+44 1234 567890"))
        assertEquals("012345", pickedContactNumber("(012) 345"))
        listOf(null, "", "*123#", "123 ext 42", "12\n34", "9".repeat(41)).forEach {
            assertNull(pickedContactNumber(it))
        }
    }
}
