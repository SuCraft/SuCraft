package nl.martijnmuijsers.minecraft.shops.activity.useoffer;

import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.amount.OfferAmount;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;

public interface UseFiniteItemAmountOfferActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void useExecuted(Money price, OfferAmount amount);
	
	public void offerWasRemovedInMeantime();
	
	public void walkedAwayWhileEnteringAmount();
	
	public void forceUnlinkChosen();
	
}