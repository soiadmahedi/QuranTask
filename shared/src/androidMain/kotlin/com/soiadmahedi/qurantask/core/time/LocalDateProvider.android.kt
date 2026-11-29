package com.soiadmahedi.qurantask.core.time

import java.util.Calendar
import java.util.Locale

actual fun currentLocalDateIso(): String {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
}

actual fun currentEpochMillis(): Long = System.currentTimeMillis()
