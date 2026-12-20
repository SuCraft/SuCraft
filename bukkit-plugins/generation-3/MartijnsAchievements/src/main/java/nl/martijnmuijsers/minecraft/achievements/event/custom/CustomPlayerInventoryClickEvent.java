package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.util.minecraft.event.ArrayHandlerList;

@Value@NonFinal
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerInventoryClickEvent extends CustomPlayerInventoryInteractEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return new ArrayHandlerList(handlers, super.getHandlers());
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public CustomPlayerInventoryClickEvent(InventoryClickEvent originalEvent) {
		super(originalEvent);
	}
	
	@Override
	public @NotNull InventoryClickEvent getOriginalEvent() {
		return (InventoryClickEvent) super.getOriginalEvent();
	}
	
}
