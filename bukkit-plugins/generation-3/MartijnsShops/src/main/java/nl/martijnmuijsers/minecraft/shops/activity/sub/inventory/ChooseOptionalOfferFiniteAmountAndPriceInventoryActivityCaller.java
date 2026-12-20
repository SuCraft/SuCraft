package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;

public interface ChooseOptionalOfferFiniteAmountAndPriceInventoryActivityCaller extends ManageOptionalOfferInventoryActivityCaller {
	
	/**
	 * When called, the amount and price will be valid, as already verified by the calling ChooseFiniteAmountAndPriceInventory
	 */
	public void chosen(FiniteOfferAmount amount, Money price);
	
	public void wishesToEnterCustomAmount(FiniteOfferAmount maxAmount);
	
	public void wishesToEnterCustomPrice();
	
}