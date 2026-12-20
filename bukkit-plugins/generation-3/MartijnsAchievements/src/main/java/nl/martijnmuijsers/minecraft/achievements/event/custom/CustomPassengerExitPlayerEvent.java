package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPassengerExitPlayerEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull VehicleExitEvent originalEvent;
	
	public @NotNull LivingEntity getPassenger() {
		return originalEvent.getExited();
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getVehicle();
	}
	
}
