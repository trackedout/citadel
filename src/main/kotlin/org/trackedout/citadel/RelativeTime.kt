package org.trackedout.citadel

import java.time.Duration
import java.time.Instant
import kotlin.math.roundToLong

private fun plural(count: Long, unit: String) = "$count $unit${if (count == 1L) "" else "s"}"

// Reads after "in", e.g. "ends in 2 hours". Null once the time has passed
fun getFutureRelativeTime(isoString: String, now: Instant = Instant.now()): String? {
    val diff = Duration.between(now, Instant.parse(isoString))

    if (diff.isNegative || diff.isZero) return null

    return when (val unit = RoundedTime.of(diff)) {
        is RoundedTime.Days -> plural(unit.count, "day")
        is RoundedTime.Hours -> plural(unit.count, "hour")
        is RoundedTime.Minutes -> plural(unit.count, "minute")
        RoundedTime.UnderAMinute -> "less than a minute"
    }
}

// A duration in one unit: days and hours rounded to the nearest, minutes counted down
sealed interface RoundedTime {
    data class Days(val count: Long) : RoundedTime
    data class Hours(val count: Long) : RoundedTime
    data class Minutes(val count: Long) : RoundedTime
    data object UnderAMinute : RoundedTime

    companion object {
        private const val MINUTES_PER_HOUR = 60.0
        private const val HOURS_PER_DAY = 24.0

        fun of(duration: Duration): RoundedTime {
            val minutes = duration.seconds / 60.0
            val hours = minutes / MINUTES_PER_HOUR
            return when {
                hours.roundToLong() >= HOURS_PER_DAY -> Days((hours / HOURS_PER_DAY).roundToLong())
                minutes.roundToLong() >= MINUTES_PER_HOUR -> Hours(hours.roundToLong())
                minutes >= 1 -> Minutes(minutes.toLong())
                else -> UnderAMinute
            }
        }
    }
}
