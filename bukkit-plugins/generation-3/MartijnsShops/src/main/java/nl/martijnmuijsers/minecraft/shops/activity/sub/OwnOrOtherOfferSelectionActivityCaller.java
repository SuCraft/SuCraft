package nl.martijnmuijsers.minecraft.shops.activity.sub;

import org.bukkit.event.inventory.ClickType;

import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;

public interface OwnOrOtherOfferSelectionActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void selected(Offer offer, boolean selectedFromListOfOwnOffers, int offerIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick);
	
}
