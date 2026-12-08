package org.trackedout.citadel.config

import org.trackedout.client.models.League
import org.trackedout.client.models.LeagueDisplay
import kotlin.test.Test
import kotlin.test.assertEquals

class LeagueOrderTest {
    private fun league(slug: String, world: String, runTypeId: Int) =
        League(slug = slug, displayName = slug, world = world, display = LeagueDisplay(runTypeId = runTypeId))

    private fun sortedSlugs(vararg leagues: League) = leagues.sortedWith(leagueMenuOrder).map { it.slug }

    @Test
    fun `newer seasons come first`() = assertEquals(
        listOf("do2-s3-comp", "do2-s2-comp"),
        sortedSlugs(league("do2-s2-comp", "do2-s2", 2), league("do2-s3-comp", "do2-s3", 2)),
    )

    @Test
    fun `season numbers compare by value`() = assertEquals(
        listOf("do2-s10-comp", "do2-s9-comp"),
        sortedSlugs(league("do2-s9-comp", "do2-s9", 2), league("do2-s10-comp", "do2-s10", 2)),
    )

    @Test
    fun `a season lists competitive, practice, hardcore, then other run types`() = assertEquals(
        listOf("do2-s3-comp", "do2-s3-practice", "do2-s3-hardcore", "do2-s3-quick-comp"),
        sortedSlugs(
            league("do2-s3-quick-comp", "do2-s3", 7),
            league("do2-s3-hardcore", "do2-s3", 3),
            league("do2-s3-practice", "do2-s3", 1),
            league("do2-s3-comp", "do2-s3", 2),
        ),
    )

    @Test
    fun `leagues of worlds that are not seasons come last by name`() = assertEquals(
        listOf("do2-s1-comp", "hungry-hermits", "metro-mayhem"),
        sortedSlugs(
            league("metro-mayhem", "metro-mayhem", 5),
            league("hungry-hermits", "hungry-hermits", 6),
            league("do2-s1-comp", "do2-s1", 2),
        ),
    )
}
