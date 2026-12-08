package org.trackedout.citadel.config

import org.trackedout.client.models.League

private const val COMPETITIVE_RUN_TYPE_ID = 2
private const val PRACTICE_RUN_TYPE_ID = 1
private const val HARDCORE_RUN_TYPE_ID = 3
private val RUN_TYPE_ORDER = listOf(COMPETITIVE_RUN_TYPE_ID, PRACTICE_RUN_TYPE_ID, HARDCORE_RUN_TYPE_ID)

// A season world is named <series>-s<number>, like do2-s3. Other worlds (minigames) are one-offs
private val SEASON_WORLD = "^(?<series>.+)-s(?<number>\\d+)$".toRegex()

private data class Season(val series: String, val number: Int)

private fun League.season(): Season? {
    val match = world?.let { SEASON_WORLD.matchEntire(it) } ?: return null
    return Season(match.groups["series"]!!.value, match.groups["number"]!!.value.toInt())
}

// Competitive, practice, hardcore, then other run types by id
private fun League.runTypeRank(): Int {
    val runTypeId = display?.runTypeId ?: return Int.MAX_VALUE
    val index = RUN_TYPE_ORDER.indexOf(runTypeId)
    return if (index >= 0) index else RUN_TYPE_ORDER.size + runTypeId
}

// The order leagues are listed in for players: season leagues first, newest season first and each
// season's leagues by run type (competitive, practice, hardcore, then the rest), then the leagues
// of other worlds by name
val leagueMenuOrder: Comparator<League> =
    compareBy<League> { it.season() == null }
        .thenBy { it.season()?.series }
        .thenByDescending { it.season()?.number }
        .thenBy { league -> league.season()?.let { league.runTypeRank() } ?: 0 }
        .thenBy { it.displayName ?: it.slug ?: "" }
