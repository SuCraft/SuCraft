package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockPlaceEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerFinishBeaconEventAdapter.BeaconDescription;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerFinishBeaconEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull BlockPlaceEvent originalEvent;
	@NotNull BeaconDescription beaconDescription;
	
	/**
	 * It is guaranteed that this block is part of the functional beacon pyramid of the beacon block of this event
	 */
	public @NotNull Block getLastPlacedBlock() {
		return originalEvent.getBlockPlaced();
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
}
