package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.HandlerList;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerEnterVehicleEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull VehicleEnterEvent originalEvent;
	
	public @NotNull Vehicle getVehicle() {
		return originalEvent.getVehicle();
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getEntered();
	}
	
}
