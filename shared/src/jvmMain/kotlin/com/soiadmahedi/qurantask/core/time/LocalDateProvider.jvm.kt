package com.soiadmahedi.qurantask.core.time

import java.time.LocalDate

actual fun currentLocalDateIso(): String = LocalDate.now().toString()

actual fun currentEpochMillis(): Long = System.currentTimeMillis()
