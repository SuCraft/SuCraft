package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.TradeSelectEvent;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.jetbrains.annotations.NotNull;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.util.minecraft.event.ArrayHandlerList;

@Value
@EqualsAndHashCode(callSuper = true)
public class CustomPlayerTradeSelectEvent extends CustomPlayerInventoryInteractEvent {
	
	private static final HandlerList handlers = new HandlerList();
	
	@Override
	public HandlerList getHandlers() {
		return new ArrayHandlerList(handlers, super.getHandlers());
	}
	
	public static HandlerList getHandlerList() {
		return handlers;
	}
	
	public CustomPlayerTradeSelectEvent(TradeSelectEvent originalEvent) {
		super(originalEvent);
	}
	
	@Override
	public @NotNull TradeSelectEvent getOriginalEvent() {
		return (TradeSelectEvent) super.getOriginalEvent();
	}
	
	@Override
	public @NotNull MerchantInventory getInventory() {
		return getOriginalEvent().getInventory();
	}
	
	public @NotNull Merchant getMerchant() {
		return getOriginalEvent().getMerchant();
	}
	
}
