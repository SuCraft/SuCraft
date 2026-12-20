package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.event.ArrayHandlerList;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerInventoryDragEvent extends CustomPlayerInventoryInteractEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return new ArrayHandlerList(handlers, super.getHandlers());
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public CustomPlayerInventoryDragEvent(InventoryDragEvent originalEvent) {
		super(originalEvent);
	}
	
	@Override
	public @NotNull InventoryDragEvent getOriginalEvent() {
		return (InventoryDragEvent) super.getOriginalEvent();
	}
	
}
