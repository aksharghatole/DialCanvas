package com.dialcanvas.phone

internal const val MAX_SAVED_NUMBERS = 20

// Store only ordinary canonical telephone numbers, not dialer service codes.
internal fun isSavableNumber(value: String): Boolean =
    value.length in 1..40 && value.removePrefix("+").let { digits ->
        digits.isNotEmpty() && digits.all { it in '0'..'9' }
    }

internal fun validSavedNumbers(values: Set<String>): Set<String> =
    values.filter(::isSavableNumber).sorted().take(MAX_SAVED_NUMBERS).toSet()
