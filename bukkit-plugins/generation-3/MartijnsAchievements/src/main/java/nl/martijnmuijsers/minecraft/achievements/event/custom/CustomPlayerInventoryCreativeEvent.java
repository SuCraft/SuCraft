package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.event.ArrayHandlerList;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerInventoryCreativeEvent extends CustomPlayerInventoryClickEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return new ArrayHandlerList(handlers, super.getHandlers());
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public CustomPlayerInventoryCreativeEvent(InventoryCreativeEvent originalEvent) {
		super(originalEvent);
	}
	
	@Override
	public @NotNull InventoryCreativeEvent getOriginalEvent() {
		return (InventoryCreativeEvent) super.getOriginalEvent();
	}
	
}
