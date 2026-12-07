package org.trackedout.citadel

import java.time.Duration
import java.time.Instant

private fun plural(count: Long, unit: String) = "$count $unit${if (count == 1L) "" else "s"}"

// Reads after "in", e.g. "ends in 2 hours and 5 minutes". Null once the time has passed
fun getFutureRelativeTime(isoString: String, now: Instant = Instant.now()): String? {
    val diff = Duration.between(now, Instant.parse(isoString))

    if (diff.isNegative || diff.isZero) return null

    val days = diff.toDays()
    val hours = diff.toHours() % 24
    val minutes = diff.toMinutes() % 60

    return when {
        days >= 1 -> plural(days, "day")
        hours >= 1 && minutes == 0L -> plural(hours, "hour")
        hours >= 1 -> "${plural(hours, "hour")} and ${plural(minutes, "minute")}"
        minutes >= 1 -> plural(minutes, "minute")
        else -> "less than a minute"
    }
}
