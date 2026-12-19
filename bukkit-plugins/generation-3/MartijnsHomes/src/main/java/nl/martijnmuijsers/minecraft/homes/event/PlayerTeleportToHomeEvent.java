package nl.martijnmuijsers.minecraft.homes.event;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Value;
import nl.martijnmuijsers.minecraft.homes.home.SetHomeSlot;

@Value@EqualsAndHashCode(callSuper = false)
public class PlayerTeleportToHomeEvent extends Event {
	
	@Getter
	private static final HandlerList handlerList = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlerList;
	}
	
	@NotNull Player player;
	@NotNull SetHomeSlot home;
	
	public boolean isOwnHome() {
		return home.getPlayerIdentifier().represents(player);
	}
	
	public @NotNull Location getOldLocation() {
		return getPlayer().getLocation();
	}
	
	public @NotNull Location getNewLocation() {
		return getHome().getLocationCoordinates().getOptionalLocation().orElse(null);
	}
	
}
