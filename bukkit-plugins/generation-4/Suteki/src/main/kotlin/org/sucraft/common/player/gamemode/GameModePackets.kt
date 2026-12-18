/*
 * Copyright (c) SuCraft 2022 sucraft.org
 */

package org.sucraft.common.player.gamemode

import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.world.level.GameType
import org.bukkit.GameMode
import org.bukkit.GameMode.*
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import org.sucraft.common.network.sendPacket
import java.util.EnumSet

/**
 * The value of this game mode when included in a game mode change packet.
 */
val GameMode.changePacketValue
    get() = when (this) {
        SURVIVAL -> 0
        CREATIVE -> 1
        ADVENTURE -> 2
        SPECTATOR -> 3
    }

/**
 * Sends a packet to this player that pretends as if their [GameMode] was changed
 * to the given [gameMode].
 * @return Whether the packet was sent successfully.
 */
fun Player.sendGameModeChangePacket(gameMode: GameMode) =
    sendPacket(
        ClientboundPlayerInfoUpdatePacket(
            EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE),
            listOf(
                ClientboundPlayerInfoUpdatePacket.Entry(
                    (this as CraftPlayer).handle.getUUID(),
                    null,
                    true,
                    0,
                    GameType.valueOf(gameMode.name),
                    null,
                    true,
                    0,
                    null
                )
            )
        )
    )
//	sendPacketWithProtocolLib(
//		WrapperPlayServerGameStateChange().apply {
//			reason = 3
//			value = gameMode.changePacketValue.toFloat()
//		}
//	)

/**
 * Sends a packet to this player that pretends as if their [GameMode] was just changed
 * to their actual current game mode.
 * @return Whether the packet was sent successfully.
 */
fun Player.sendCurrentGameModeChangePacket() =
    sendGameModeChangePacket(gameMode)
