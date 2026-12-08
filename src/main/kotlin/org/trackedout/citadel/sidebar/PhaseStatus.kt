package org.trackedout.citadel.sidebar

import org.trackedout.citadel.RoundedTime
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

// Short enough for a sidebar line: <1 min, 5 min, 2h, 3d
fun shortDuration(duration: Duration): String = when (val unit = RoundedTime.of(duration)) {
    is RoundedTime.Days -> "${unit.count}d"
    is RoundedTime.Hours -> "${unit.count}h"
    is RoundedTime.Minutes -> "${unit.count} min"
    RoundedTime.UnderAMinute -> "<1 min"
}
