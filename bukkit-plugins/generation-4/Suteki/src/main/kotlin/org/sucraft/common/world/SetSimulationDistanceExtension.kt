/*
 * Copyright (c) SuCraft 2022 sucraft.org
 */

package org.sucraft.common.world

import io.papermc.paper.configuration.type.number.IntOr
import net.minecraft.network.protocol.game.ClientboundSetSimulationDistancePacket
import org.bukkit.World
import org.bukkit.craftbukkit.CraftWorld
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.sucraft.common.serverconfig.paperConfig
import java.util.OptionalInt

/**
 * This method is based on com.froobworld.viewdistancetweaks.hook.viewdistance.SpigotSimulationDistanceHook.setDistance.
 */
fun World.forceSetSimulationDistance(newSimulationDistance: Int) {

	val usedSimulationDistance = clampViewDistanceToAllowedPaperValues(newSimulationDistance)

	if (usedSimulationDistance == simulationDistance) return

	// Send updated simulation distance packet to players
	val packet = ClientboundSetSimulationDistancePacket(usedSimulationDistance)
	for (player in players)
		(player as CraftPlayer).handle.connection.send(packet, null)

	// Set the simulation distance
	(this as CraftWorld).handle.run {
		val chunkSource = chunkSource
		chunkSource.setSimulationDistance(usedSimulationDistance)
		// Update the Paper world configuration values
		paperConfig.chunks.simulationDistance = IntOr.Default(OptionalInt.of(usedSimulationDistance))
		// paperConfig.chunks.viewDistance = IntOr.Default(OptionalInt.of(viewDistance - 1))
	}

}
