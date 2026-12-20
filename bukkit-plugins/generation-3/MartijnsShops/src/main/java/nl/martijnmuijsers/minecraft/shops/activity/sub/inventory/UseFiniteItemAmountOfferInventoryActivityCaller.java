package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;

public interface UseFiniteItemAmountOfferInventoryActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	/**
	 * When called, the player is able to use 1 of this shop, as already verified by the calling UseOfferInventory
	 */
	public void wishesToUseOne(Money price, FiniteOfferAmount maxAmount);
	
	/**
	 * When called, the player is able to quick-use 1 of this shop, as already verified by the calling UseOfferInventory
	 */
	public void quickUse(Money price, FiniteOfferAmount maxAmount);
	
	/**
	 * When called, the player is able to use more than 1 of this shop, as already verified by the calling UseOfferInventory
	 */
	public void wishesToUseCustomAmount(Money price, FiniteOfferAmount maxAmount);
	
	public void offerWasRemovedInMeantime();
	
	public void forceUnlinkChosen();
	
}