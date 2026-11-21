package com.soiadmahedi.qurantask.core.time

/**
 * Detailed calendar breakdown between two dates.
 */
data class DateSpan(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Int,
)

/**
 * Result of streak calculation over active reading dates.
 */
data class StreakInfo(
    val currentStreak: Int,
    val longestStreak: Int,
)

object DateCalculations {

    /**
     * Parses an ISO-8601 date string (`YYYY-MM-DD`) into `(year, month, day)`.
     */
    fun parseIsoDate(iso: String): Triple<Int, Int, Int>? {
        if (iso.length < 10) return null
        val parts = iso.take(10).split('-')
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return Triple(y, m, d)
    }

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    /**
     * Converts a civil calendar date (`year, month, day`) to an epoch day count
     * (number of days since 1970-01-01), based on the standard Gregorian algorithm.
     */
    fun toEpochDay(year: Int, month: Int, day: Int): Long {
        val y = if (month <= 2) year - 1 else year
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val m = if (month > 2) month - 3 else month + 9
        val doy = (153 * m + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097L + doe - 719468L
    }

    /**
     * Converts an epoch day back to `YYYY-MM-DD` string format.
     */
    fun fromEpochDay(epochDay: Long): String {
        val z = epochDay + 719468L
        val era = (if (z >= 0) z else z - 146096L) / 146097L
        val doe = z - era * 146097L
        val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
        val y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = (doy - (153L * mp + 2L) / 5L + 1L).toInt()
        val m = (if (mp < 10L) mp + 3L else mp - 9L).toInt()
        val year = (if (m <= 2) y + 1L else y).toInt()

        val yStr = year.toString().padStart(4, '0')
        val mStr = m.toString().padStart(2, '0')
        val dStr = d.toString().padStart(2, '0')
        return "$yStr-$mStr-$dStr"
    }

    /**
     * Calculates the calendar difference (years, months, days, totalDays) between two ISO dates.
     */
    fun calculateDifference(startIso: String, endIso: String): DateSpan {
        val start = parseIsoDate(startIso) ?: return DateSpan(0, 0, 0, 0)
        val end = parseIsoDate(endIso) ?: return DateSpan(0, 0, 0, 0)

        val startEpoch = toEpochDay(start.first, start.second, start.third)
        val endEpoch = toEpochDay(end.first, end.second, end.third)
        val totalDays = (endEpoch - startEpoch).coerceAtLeast(0L).toInt()

        if (totalDays == 0) {
            return DateSpan(years = 0, months = 0, days = 0, totalDays = 0)
        }

        var d = end.third - start.third
        var m = end.second - start.second
        var y = end.first - start.first

        if (d < 0) {
            val prevMonth = if (end.second == 1) 12 else end.second - 1
            val prevYear = if (end.second == 1) end.first - 1 else end.first
            d += daysInMonth(prevYear, prevMonth)
            m -= 1
        }
        if (m < 0) {
            m += 12
            y -= 1
        }

        return DateSpan(
            years = y.coerceAtLeast(0),
            months = m.coerceAtLeast(0),
            days = d.coerceAtLeast(0),
            totalDays = totalDays,
        )
    }

    /**
     * Calculates current streak and all-time longest streak from a sorted list of descending active dates.
     */
    fun calculateStreaks(activeDatesDesc: List<String>, todayIso: String): StreakInfo {
        if (activeDatesDesc.isEmpty()) return StreakInfo(0, 0)

        val todayTriple = parseIsoDate(todayIso) ?: return StreakInfo(0, 0)
        val todayEpoch = toEpochDay(todayTriple.first, todayTriple.second, todayTriple.third)
        val yesterdayEpoch = todayEpoch - 1L

        val distinctEpochs = activeDatesDesc.mapNotNull { iso ->
            parseIsoDate(iso)?.let { toEpochDay(it.first, it.second, it.third) }
        }.distinct().sortedDescending()

        if (distinctEpochs.isEmpty()) return StreakInfo(0, 0)

        // Calculate current streak
        val firstEpoch = distinctEpochs.first()
        var currentStreak = 0
        if (firstEpoch == todayEpoch || firstEpoch == yesterdayEpoch) {
            var expected = firstEpoch
            for (epoch in distinctEpochs) {
                if (epoch == expected) {
                    currentStreak++
                    expected--
                } else if (epoch < expected) {
                    break
                }
            }
        }

        // Calculate longest streak
        var longestStreak = 0
        var currentChain = 0
        var prevEpoch: Long? = null
        for (epoch in distinctEpochs) {
            if (prevEpoch == null || epoch == prevEpoch - 1L) {
                currentChain++
            } else {
                currentChain = 1
            }
            if (currentChain > longestStreak) {
                longestStreak = currentChain
            }
            prevEpoch = epoch
        }

        return StreakInfo(
            currentStreak = currentStreak,
            longestStreak = maxOf(currentStreak, longestStreak),
        )
    }
}
