/*
 * Copyright (c) SuCraft 2022 sucraft.org
 */

package org.sucraft.common.network

import io.netty.handler.traffic.ChannelTrafficShapingHandler
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player

private class PlayerRateLimitChannelTrafficShapingHandler(writeLimit: Long) :
	ChannelTrafficShapingHandler(writeLimit, 0L)

/**
 * Rate-limits the network connection of the player to the given maximum speed.
 * This only affects the write speed, i.e. the rate at which data is sent to the client.
 * This overrides any previous rate limits already applied through this function.
 *
 * @param maxSpeed The maximum network send speed to apply, in bytes/second.
 */
fun Player.rateLimitNetworkConnection(maxSpeed: Long) {
	val pipeline = (this as CraftPlayer).handle.connection
        .connection
		.channel
		.pipeline()
	pipeline
		.firstOrNull { it.value is PlayerRateLimitChannelTrafficShapingHandler }
		?.run { (value as PlayerRateLimitChannelTrafficShapingHandler).writeLimit = maxSpeed }
		?: PlayerRateLimitChannelTrafficShapingHandler(maxSpeed).let { pipeline.addFirst(it) }
}
