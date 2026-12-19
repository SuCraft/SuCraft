package nl.martijnmuijsers.minecraft.homes.event;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.homes.home.HomeSlot;
import nl.martijnmuijsers.minecraft.homes.home.SetHomeSlot;

public class PlayerSetHomeEvent extends PlayerHomeEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public PlayerSetHomeEvent(@NotNull Player who, @NotNull HomeSlot homeSlot) {
		super(who, homeSlot);
	}
	
	public @Nullable Location getOldLocation() {
		if (getHome() instanceof SetHomeSlot) {
			return ((SetHomeSlot) getHome()).getLocationCoordinates().getOptionalLocation().orElse(null);
		}
		return null;
	}
	
	public @NotNull Location getNewLocation() {
		return getPlayer().getLocation();
	}
	
}
