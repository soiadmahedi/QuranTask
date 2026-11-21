package com.soiadmahedi.qurantask.core.time

/**
 * Returns the device's current local calendar date in ISO-8601 format (`YYYY-MM-DD`)
 * using ASCII digits regardless of active UI locale.
 */
expect fun currentLocalDateIso(): String

/**
 * Returns the current wall-clock time in epoch milliseconds for chronological ordering.
 */
expect fun currentEpochMillis(): Long
