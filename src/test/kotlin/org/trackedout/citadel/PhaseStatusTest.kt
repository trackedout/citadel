package org.trackedout.citadel

import org.trackedout.citadel.sidebar.phaseStatus
import org.trackedout.client.models.LeaguePhasesInner
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PhaseStatusTest {
    private val phases = listOf(
        LeaguePhasesInner(phase = 1, start = "2026-01-01T00:00:00Z", end = "2026-01-15T00:00:00Z"),
        LeaguePhasesInner(phase = 2, start = "2026-01-15T01:00:00Z", end = "2026-01-29T01:00:00Z"),
    )

    private fun statusAt(iso: String) = phaseStatus(phases, Instant.parse(iso))

    @Test
    fun `during a phase`() = assertEquals("Phase 1", statusAt("2026-01-10T00:00:00Z"))

    @Test
    fun `in the break`() = assertEquals("Phase 2 starts in 30 min", statusAt("2026-01-15T00:30:00Z"))

    @Test
    fun `in the last minute of the break`() = assertEquals("Phase 2 starts in <1 min", statusAt("2026-01-15T00:59:18Z"))

    @Test
    fun `hours round to the nearest hour`() = assertEquals("Phase 1 starts in 1h", statusAt("2025-12-31T22:55:00Z"))

    @Test
    fun `before the first phase`() = assertEquals("Phase 1 starts in 1d", statusAt("2025-12-31T00:00:00Z"))

    @Test
    fun `after the last phase`() = assertEquals("Season over", statusAt("2026-02-01T00:00:00Z"))

    @Test
    fun `a league without phases`() = assertNull(phaseStatus(emptyList(), Instant.parse("2026-01-10T00:00:00Z")))
}
