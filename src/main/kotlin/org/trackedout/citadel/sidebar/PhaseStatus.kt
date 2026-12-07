package org.trackedout.citadel.sidebar

import org.trackedout.client.models.LeaguePhasesInner
import java.time.Duration
import java.time.Instant

// Where a league's phase schedule is at, by the clock like the backend's queue gate. Null for a league
// without phases
fun phaseStatus(phases: List<LeaguePhasesInner>?, now: Instant): String? {
    val scheduled = phases.orEmpty().filter { it.phase != null && it.start != null && it.end != null }
    if (scheduled.isEmpty()) return null

    val playing = scheduled.find { !Instant.parse(it.start).isAfter(now) && now.isBefore(Instant.parse(it.end)) }
    if (playing != null) return "Phase ${playing.phase}"

    val next = scheduled.filter { Instant.parse(it.start).isAfter(now) }.minByOrNull { Instant.parse(it.start) }
    if (next != null) return "Phase ${next.phase} starts in ${shortDuration(Duration.between(now, Instant.parse(next.start)))}"

    return "Season over"
}

// Short enough for a sidebar line: <1 min, 5 min, 1h 5m, 3d
fun shortDuration(duration: Duration): String {
    val days = duration.toDays()
    val hours = duration.toHours() % 24
    val minutes = duration.toMinutes() % 60

    return when {
        days >= 1 -> "${days}d"
        hours >= 1 && minutes == 0L -> "${hours}h"
        hours >= 1 -> "${hours}h ${minutes}m"
        minutes >= 1 -> "$minutes min"
        else -> "<1 min"
    }
}
