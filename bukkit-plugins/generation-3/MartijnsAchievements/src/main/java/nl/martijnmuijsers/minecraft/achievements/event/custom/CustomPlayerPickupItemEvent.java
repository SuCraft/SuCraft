package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerPickupItemEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull EntityPickupItemEvent originalEvent;
	
	public @NotNull Item getItem() {
		return originalEvent.getItem();
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getEntity();
	}
	
}
