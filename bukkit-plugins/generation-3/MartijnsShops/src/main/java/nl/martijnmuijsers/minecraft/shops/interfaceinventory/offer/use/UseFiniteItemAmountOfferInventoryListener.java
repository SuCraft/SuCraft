package nl.martijnmuijsers.minecraft.shops.interfaceinventory.offer.use;

import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;

public interface UseFiniteItemAmountOfferInventoryListener extends InterfaceWithExitButtonListener {
	
	/**
	 * When called, the intention behind this inventory interface (the offer being managed) no longer exists
	 */
	public void onOfferRemovedWhileInterfaceOpen();
	
	/**
	 * When called, the player being able to use this shop to left-click is valid, as already verified by the calling UseOfferInventory
	 */
	public void onLeftClickToUse(Money price, FiniteOfferAmount maxAmount);
	
	/**
	 * When called, the player being able to use this shop to shift-left-click is valid, as already verified by the calling UseOfferInventory
	 */
	public void onShiftLeftClickToQuickUse(Money price, FiniteOfferAmount maxAmount);
	
	/**
	 * When called, the player being able to use this shop to right-click is valid, as already verified by the calling UseOfferInventory
	 */
	public void onRightToClickToEnterCustomAmount(Money price, FiniteOfferAmount maxAmount);
	
	public void onClickForceUnlinkButton();
	
}
