package com.dialcanvas.phone

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

internal fun pickedContactNumber(value: String?): String? =
    clipboardDialNumber(value)?.takeIf { it.removePrefix("+").all { key -> key in '0'..'9' } }

@Composable
internal fun ContactPickButton(onNumber: (String) -> Unit) {
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            val selected = try {
                if (uri?.scheme != "content") null else context.contentResolver.query(
                    uri,
                    arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) pickedContactNumber(cursor.getString(0)) else null
                }
            } catch (_: RuntimeException) {
                null
            }
            if (selected == null) {
                error = "The selected contact has no supported phone number."
            } else {
                error = null
                onNumber(selected)
            }
        }
    }
    TextButton(onClick = {
        error = null
        try {
            launcher.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
        } catch (_: ActivityNotFoundException) {
            error = "No contact picker is available."
        } catch (_: SecurityException) {
            error = "The contact picker is not accessible."
        }
    }) { Text("Choose contact") }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
}
