package org.trackedout.citadel

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FutureRelativeTimeTest {
    private val now = Instant.parse("2026-01-01T00:00:00Z")

    private fun inTime(target: String) = getFutureRelativeTime(target, now)

    @Test
    fun `under a minute`() = assertEquals("less than a minute", inTime("2026-01-01T00:00:30Z"))

    @Test
    fun `one minute`() = assertEquals("1 minute", inTime("2026-01-01T00:01:00Z"))

    @Test
    fun `whole hours leave out the minutes`() = assertEquals("1 hour", inTime("2026-01-01T01:00:00Z"))

    @Test
    fun `hours round to the nearest hour`() = assertEquals("2 hours", inTime("2026-01-01T02:25:00Z"))

    @Test
    fun `just under an hour rounds up to an hour`() = assertEquals("1 hour", inTime("2026-01-01T00:59:40Z"))

    @Test
    fun `days round to the nearest day`() = assertEquals("2 days", inTime("2026-01-02T13:00:00Z"))

    @Test
    fun `minutes count down`() = assertEquals("7 minutes", inTime("2026-01-01T00:07:50Z"))

    @Test
    fun `days`() = assertEquals("14 days", inTime("2026-01-15T00:00:00Z"))

    @Test
    fun `a time that has passed`() = assertNull(inTime("2025-12-31T00:00:00Z"))
}
