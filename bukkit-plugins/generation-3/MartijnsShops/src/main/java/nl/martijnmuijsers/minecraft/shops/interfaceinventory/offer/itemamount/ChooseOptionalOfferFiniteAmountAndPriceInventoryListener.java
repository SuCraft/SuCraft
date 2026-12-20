package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.itemamount;

import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.ManageOptionalOfferInventoryListener;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;

public interface ChooseOptionalOfferFiniteAmountAndPriceInventoryListener extends ManageOptionalOfferInventoryListener {
	
	/**
	 * When called, the amount and price will be valid, as already verified by the calling ChooseFiniteAmountAndPriceInventory
	 */
	public void onClickConfirmButton(FiniteOfferAmount amount, Money price);
	
	public void onClickCustomAmountButton(FiniteOfferAmount amount, Money price, FiniteOfferAmount maxAmount);
	
	public void onClickCustomPriceButton(FiniteOfferAmount amount, Money price);
	
}
