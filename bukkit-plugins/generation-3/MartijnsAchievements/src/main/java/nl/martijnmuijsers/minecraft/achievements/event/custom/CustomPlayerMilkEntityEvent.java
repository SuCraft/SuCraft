package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerMilkEntityEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull CustomPlayerInteractEntityEvent originalEvent;
	
	public @NotNull Entity getEntity() {
		return originalEvent.getEntity();
	}
	
	public @NotNull Player getPlayer() {
		return originalEvent.getPlayer();
	}
	
	public @NotNull ItemStack getItemBefore() {
		return originalEvent.getItem();
	}
	
}
