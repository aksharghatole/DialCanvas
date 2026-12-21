package com.dialcanvas.phone

import org.junit.Assert.assertEquals
import org.junit.Test
import androidx.compose.ui.graphics.Color

class AppearancePresetTest {
 @Test fun savedPresetsRoundTrip() {
  AppearancePreset.entries.forEach { assertEquals(it, AppearancePreset.parse(it.name)) }
 }
 @Test fun invalidPreferenceFallsBack() {
  assertEquals(AppearancePreset.MIDNIGHT, AppearancePreset.parse("unknown"))
  assertEquals(AppearancePreset.MIDNIGHT, AppearancePreset.parse(null))
 }
}
