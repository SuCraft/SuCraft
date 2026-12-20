package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerInventoryOpenEvent extends CustomEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	@NotNull InventoryOpenEvent originalEvent;
	
	public @NotNull Inventory getInventory() {
		return originalEvent.getInventory();
	}
	
	public @NotNull Player getPlayer() {
		return (Player) originalEvent.getPlayer();
	}
	
}
