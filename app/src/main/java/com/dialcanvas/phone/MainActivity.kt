package com.dialcanvas.phone

import android.os.Bundle
import android.os.Build
import android.os.PersistableBundle
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val preferences = getSharedPreferences("appearance", MODE_PRIVATE)
  setContent {
   var preset by remember { mutableStateOf(AppearancePreset.parse(preferences.getString("preset", null))) }
   var keypadOnly by remember { mutableStateOf(preferences.getBoolean("keypad_only", false)) }
   var haptics by remember { mutableStateOf(preferences.getBoolean("keypad_haptics", false)) }
   var clearAfterDial by remember { mutableStateOf(preferences.getBoolean("clear_after_dial", false)) }
   MaterialTheme(colorScheme = appearanceColorScheme(preset)) {
    var error by rememberSaveable { mutableStateOf(false) }
    Surface(modifier = Modifier.fillMaxSize()) {
     Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState())) {
      Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
      AppearancePreview()
      Row(
       Modifier.fillMaxWidth().padding(horizontal = 20.dp),
       verticalAlignment = Alignment.CenterVertically
      ) {
       Text("Use on-screen keypad only", modifier = Modifier.weight(1f))
       Switch(checked = keypadOnly, onCheckedChange = {
        keypadOnly = it
        preferences.edit().putBoolean("keypad_only", it).apply()
       }, modifier = Modifier.semantics { contentDescription = "Use on-screen keypad only" })
      }
      Row(
       Modifier.fillMaxWidth().padding(horizontal = 20.dp),
       verticalAlignment = Alignment.CenterVertically
      ) {
       Text("Keypad vibration", modifier = Modifier.weight(1f))
       Switch(checked = haptics, onCheckedChange = {
        haptics = it
        preferences.edit().putBoolean("keypad_haptics", it).apply()
       }, modifier = Modifier.semantics { contentDescription = "Keypad vibration" })
      }
      Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
       Text("Clear number after opening dialer", modifier = Modifier.weight(1f))
       Switch(checked = clearAfterDial, onCheckedChange = {
        clearAfterDial = it
        preferences.edit().putBoolean("clear_after_dial", it).apply()
       }, modifier = Modifier.semantics { contentDescription = "Clear number after opening dialer" })
      }
      DialPad(keypadOnly = keypadOnly, haptics = haptics, clearAfterDial = clearAfterDial) { number ->
       try { startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))); error = false; true }
       catch (_: ActivityNotFoundException) { error = true; false }
      }
      if (error) Text("No system dialer available.", modifier = Modifier.padding(20.dp), color = MaterialTheme.colorScheme.error)
     }
    }
   }
  }
 }
}

internal fun appearanceColorScheme(preset: AppearancePreset): androidx.compose.material3.ColorScheme = when (preset) {
 AppearancePreset.MIDNIGHT -> darkColorScheme(primary = Color(0xFFB9C7FF))
 AppearancePreset.FOREST -> darkColorScheme(primary = Color(0xFFA5D6A7), background = Color(0xFF102018), surface = Color(0xFF102018))
 AppearancePreset.PAPER -> lightColorScheme(primary = Color(0xFF344A85))
}

@Composable
private fun AppearancePreview() {
 Card(
  modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
 ) {
  Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
   Text("Live appearance preview", style = MaterialTheme.typography.titleMedium)
   Text("DialCanvas", style = MaterialTheme.typography.headlineSmall)
   Text("+1 202 555 0100", style = MaterialTheme.typography.titleLarge)
   Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf("1", "2", "3").forEach { digit ->
     Surface(
      modifier = Modifier.weight(1f).heightIn(min = 44.dp),
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
     ) {
      Box(contentAlignment = Alignment.Center) {
       Text(digit, style = MaterialTheme.typography.titleMedium)
      }
     }
    }
   }
   Text("Preview updates when you choose a preset.", style = MaterialTheme.typography.bodySmall)
  }
 }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialPad(keypadOnly: Boolean = false, haptics: Boolean = false, clearAfterDial: Boolean = false, onDial: (String) -> Boolean) {
 var number by rememberSaveable { mutableStateOf("") }
 var clearedNumber by rememberSaveable { mutableStateOf("") }
 var pasteError by remember { mutableStateOf(false) }
 val feedback = LocalHapticFeedback.current
 val context = LocalContext.current
 val savedPrefs = remember(context) { context.getSharedPreferences("saved_numbers", Context.MODE_PRIVATE) }
 var savedNumbers by remember { mutableStateOf(validSavedNumbers(savedPrefs.getStringSet("numbers", emptySet()).orEmpty())) }
 fun saveNumbers(next: Set<String>) {
  savedNumbers = next
  savedPrefs.edit().putStringSet("numbers", next.toSet()).apply()
 }
 Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
  Text("DialCanvas", style = MaterialTheme.typography.headlineMedium)
  Text("Preview · calls use your existing phone app")
  Spacer(Modifier.height(24.dp))
  OutlinedTextField(
   value = number,
   onValueChange = { number = normalizeDialNumber(it); clearedNumber = ""; pasteError = false },
   label = { Text("Phone number") },
   singleLine = true,
   readOnly = keypadOnly,
   keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
   modifier = Modifier.fillMaxWidth().testTag("dial-number-field")
  )
  if (keypadOnly) Text("Use the keypad below or paste a copied number.", style = MaterialTheme.typography.bodySmall)
  TextButton(onClick = {
   val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
   val clip = clipboard?.primaryClip
   val pasted = clipboardDialNumber(if (clip != null && clip.itemCount > 0) clip.getItemAt(0).text else null)
   if (pasted == null) {
    pasteError = true
   } else {
    number = pasted
    clearedNumber = ""
    pasteError = false
   }
  }) { Text("Paste number") }
  if (pasteError) Text("Clipboard has no usable phone number.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
  ContactPickButton { selected -> number = selected; clearedNumber = ""; pasteError = false }
  listOf("123", "456", "789", "*0#").forEach { row ->
   Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    row.forEach { key ->
     val append = {
      val next = appendDigit(number, key)
      if (next != number) {
       number = next
       clearedNumber = ""
       pasteError = false
       if (haptics) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
      }
     }
     Surface(
      modifier = Modifier.weight(1f).heightIn(min = 64.dp).combinedClickable(
       onClick = append,
       onLongClick = if (key == '0' && number.isEmpty()) ({
        if (number.isEmpty()) {
         number = "+"
         pasteError = false
         clearedNumber = ""
         if (haptics) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
       }) else null,
       onLongClickLabel = if (key == '0' && number.isEmpty()) "Enter plus" else null,
       role = androidx.compose.ui.semantics.Role.Button
      ).semantics { contentDescription = when (key) { '*' -> "Star"; '#' -> "Hash"; else -> key.toString() } },
      shape = MaterialTheme.shapes.large,
      border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
     ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
       Text(key.toString(), style = MaterialTheme.typography.headlineSmall)
       Text(if (key == '0') "+" else keypadLetters(key), style = MaterialTheme.typography.labelSmall)
      }
     }
    }
   }
  }
  Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   TextButton(onClick = { if (number.isEmpty()) { number = "+"; clearedNumber = ""; pasteError = false } }, enabled = number.isEmpty()) { Text("+") }
   Surface(
    modifier = Modifier.combinedClickable(
     enabled = number.isNotEmpty(),
     onClick = { number = backspaceDialNumber(number); pasteError = false },
     onLongClick = { clearedNumber = number; number = backspaceDialNumber(number, clearAll = true); pasteError = false },
     onLongClickLabel = "Clear entire number"
    ).semantics {
     contentDescription = "Delete last digit; hold to clear entire number"
     role = androidx.compose.ui.semantics.Role.Button
    },
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surfaceVariant
   ) {
    Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
     Text("Delete")
    }
   }
   TextButton(onClick = {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clip = ClipData.newPlainText("Phone number", number)
    if (Build.VERSION.SDK_INT >= 33) {
     clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    }
    clipboard?.setPrimaryClip(clip)
   }, enabled = number.any { it.isDigit() }) { Text("Copy") }
   TextButton(onClick = { clearedNumber = number; number = ""; pasteError = false }, enabled = number.isNotEmpty()) { Text("Clear") }
  }
  if (number.isEmpty() && clearedNumber.isNotEmpty()) {
   TextButton(onClick = { number = clearedNumber; clearedNumber = ""; pasteError = false }) { Text("Undo clear") }
  }
  Button(onClick = { if (onDial(number)) { clearedNumber = ""; pasteError = false; if (clearAfterDial) number = "" } }, enabled = number.any { it.isDigit() }) { Text("Open system dialer") }
  TextButton(onClick = { saveNumbers(savedNumbers + number) }, enabled = isSavableNumber(number) && number !in savedNumbers && savedNumbers.size < MAX_SAVED_NUMBERS) { Text("Save number") }
  if (savedNumbers.isNotEmpty()) {
   Text("Saved numbers", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
   savedNumbers.sorted().forEach { saved ->
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
     TextButton(onClick = { number = saved; clearedNumber = ""; pasteError = false }, modifier = Modifier.weight(1f)) { Text(saved) }
     TextButton(onClick = { saveNumbers(savedNumbers - saved) }, modifier = Modifier.semantics { contentDescription = "Remove saved number $saved" }) { Text("Remove") }
    }
   }
   if (savedNumbers.size == MAX_SAVED_NUMBERS) Text("Saved numbers full. Remove one to save another.", style = MaterialTheme.typography.bodySmall)
  }
 }
}
internal fun keypadLetters(key: Char): String = when (key) {
 '2' -> "ABC"
 '3' -> "DEF"
 '4' -> "GHI"
 '5' -> "JKL"
 '6' -> "MNO"
 '7' -> "PQRS"
 '8' -> "TUV"
 '9' -> "WXYZ"
 else -> ""
}

internal fun appendDigit(number: String, key: Char): String = if (number.length < 40 && key in "0123456789*#") number + key else number

internal fun backspaceDialNumber(number: String, clearAll: Boolean = false): String =
 if (clearAll) "" else number.dropLast(1)

internal fun normalizeDialNumber(input: String): String = buildString {
 for (key in input) {
  if (length >= 40 || key.isLetter()) break
  val digit = key.digitToIntOrNull()
  when {
   digit != null -> append(digit)
   key in "*#" || (key == '+' && isEmpty()) -> append(key)
  }
 }
}

internal fun clipboardDialNumber(input: CharSequence?): String? {
 val raw = input?.toString()?.trim() ?: return null
 // Never concatenate multiple copied lines or tab-separated spreadsheet cells.
 if (raw.any { it == '\n' || it == '\r' || it == '\t' || it == '\u2028' || it == '\u2029' }) return null
 if (raw.any { it.digitToIntOrNull() == null && it !in "+*#()-." && !it.isWhitespace() }) return null
 if (raw.count { it == '+' } > 1 || (raw.contains('+') && !raw.startsWith('+'))) return null
 var parentheses = 0
 for (character in raw) {
  when (character) {
   '(' -> {
    if (parentheses != 0) return null
    parentheses = 1
   }
   ')' -> {
    if (parentheses != 1) return null
    parentheses = 0
   }
  }
 }
 if (parentheses != 0) return null
 if (raw.count { it.digitToIntOrNull() != null || it in "+*#" } > 40) return null
 return normalizeDialNumber(raw).takeIf { it.any { key -> key in '0'..'9' } }
}

internal enum class AppearancePreset(val label: String) {
 MIDNIGHT("Midnight"), FOREST("Forest"), PAPER("Paper");
 companion object {
  fun parse(value: String?): AppearancePreset = entries.firstOrNull { it.name == value } ?: MIDNIGHT
 }
}
