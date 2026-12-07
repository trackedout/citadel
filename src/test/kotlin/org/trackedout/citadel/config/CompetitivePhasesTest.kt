package org.trackedout.citadel.config

import org.trackedout.client.models.LeaguePhase
import org.trackedout.client.models.LeaguePhases
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CompetitivePhasesTest {
    private val schedule = LeaguePhases(
        phases = listOf(
            LeaguePhase(phase = 2, start = "2026-01-15T01:00:00Z", end = "2026-01-29T01:00:00Z"),
            LeaguePhase(phase = 1, start = "2026-01-01T00:00:00Z", end = "2026-01-15T00:00:00Z"),
            LeaguePhase(phase = 3, start = "2026-01-29T02:00:00Z", end = "2026-02-12T02:00:00Z"),
        )
    )

    @Test
    fun `next phase in the break is the one that opens next`() =
        assertEquals(2, schedule.nextPhaseSchedule(Instant.parse("2026-01-15T00:30:00Z"))?.phase)

    @Test
    fun `next phase during a phase is the one after it`() =
        assertEquals(3, schedule.nextPhaseSchedule(Instant.parse("2026-01-20T00:00:00Z"))?.phase)

    @Test
    fun `there is no next phase after the last one has started`() =
        assertNull(schedule.nextPhaseSchedule(Instant.parse("2026-02-01T00:00:00Z")))
}
