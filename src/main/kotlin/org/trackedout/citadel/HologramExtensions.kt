package org.trackedout.citadel

import de.oliver.fancyholograms.api.HologramManager
import de.oliver.fancyholograms.api.hologram.Hologram

// Removes the hologram and despawns it for the players who see it. Don't call deleteHologram() first:
// it drops the display entity, so the hide that removeHologram() queues finds nothing to despawn and
// players keep seeing the old hologram until they relog
fun HologramManager.despawn(hologram: Hologram) = removeHologram(hologram)
