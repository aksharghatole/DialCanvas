package com.dialcanvas.phone

import android.os.Bundle
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val preferences = getSharedPreferences("appearance", MODE_PRIVATE)
  setContent {
   var preset by remember { mutableStateOf(AppearancePreset.parse(preferences.getString("preset", null))) }
   MaterialTheme(colorScheme = when (preset) {
    AppearancePreset.MIDNIGHT -> darkColorScheme(primary = Color(0xFFB9C7FF))
    AppearancePreset.FOREST -> darkColorScheme(primary = Color(0xFFA5D6A7), background = Color(0xFF102018), surface = Color(0xFF102018))
    AppearancePreset.PAPER -> lightColorScheme(primary = Color(0xFF344A85))
   }) {
    var error by rememberSaveable { mutableStateOf(false) }
    Surface(modifier = Modifier.fillMaxSize()) {
     Column {
      Row(Modifier.fillMaxWidth().safeDrawingPadding().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center) {
       AppearancePreset.entries.forEach { option ->
        FilterChip(
         selected = preset == option,
         onClick = {
          preset = option
          preferences.edit().putString("preset", option.name).apply()
         },
         label = { Text(option.label) }
        )
       }
      }
      DialPad { number ->
       try { startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))); error = false }
       catch (_: ActivityNotFoundException) { error = true }
      }
      if (error) Text("No system dialer available.")
     }
    }
   }
  }
 }
}

@Composable
fun DialPad(onDial: (String) -> Unit) {
 var number by rememberSaveable { mutableStateOf("") }
 Column(Modifier.fillMaxWidth().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
  Text("DialCanvas", style = MaterialTheme.typography.headlineMedium)
  Text("Preview · calls use your existing phone app")
  Spacer(Modifier.height(24.dp))
  OutlinedTextField(
   value = number,
   onValueChange = { number = normalizeDialNumber(it) },
   label = { Text("Phone number") },
   singleLine = true,
   keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
   modifier = Modifier.fillMaxWidth()
  )
  listOf("123", "456", "789", "*0#").forEach { row ->
   Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    row.forEach { key -> OutlinedButton(onClick = { number = appendDigit(number, key) }, modifier = Modifier.weight(1f).height(64.dp)) { Text(key.toString(), style = MaterialTheme.typography.headlineSmall) } }
   }
  }
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   TextButton(onClick = { if (number.isEmpty()) number = "+" }, enabled = number.isEmpty()) { Text("+") }
   TextButton(onClick = { number = number.dropLast(1) }, enabled = number.isNotEmpty()) { Text("Delete") }
   TextButton(onClick = { number = "" }, enabled = number.isNotEmpty()) { Text("Clear") }
  }
  Button(onClick = { onDial(number) }, enabled = number.any { it.isDigit() }) { Text("Open system dialer") }
 }
}
internal fun appendDigit(number: String, key: Char): String = if (number.length < 40 && key in "0123456789*#") number + key else number

internal fun normalizeDialNumber(input: String): String = buildString {
 for (key in input) {
  if (length >= 40) break
  if (key in "0123456789*#" || (key == '+' && isEmpty())) append(key)
 }
}

internal enum class AppearancePreset(val label: String) {
 MIDNIGHT("Midnight"), FOREST("Forest"), PAPER("Paper");
 companion object {
  fun parse(value: String?): AppearancePreset = entries.firstOrNull { it.name == value } ?: MIDNIGHT
 }
}
