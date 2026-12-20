package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.itemamount;

import nl.martijnmuijsers.minecraft.shops.activity.manageoffer.ExecutingManageOptionalOfferActivityCaller;
import nl.martijnmuijsers.minecraft.shops.activity.sub.ChooseOptionalOfferFiniteAmountAndPriceActivityCaller;
import nl.martijnmuijsers.minecraft.shops.economy.Money;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.minecraft.shops.offer.amount.FiniteOfferAmount;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public interface ExecutingManageOptionalOfferChooseFiniteAmountAndPriceActivityCaller extends ExecutingManageOptionalOfferActivityCaller, ChooseOptionalOfferFiniteAmountAndPriceActivityCaller {
	
	public void validConfirmExecuted();
	
	public void invalidConfirmExecuted();
	
	@Override
	public ItemAmountOffer getOffer();
	
	@Override
	public default void chosen(FiniteOfferAmount amount, Money price) {
		if (!getOffer().exists()) {
			return;
		}
		// The (block shop specific) management variant of this is implemented in CreateFiniteItemAmountBlockShopActivity.subChooseOfferAmountAndPriceActivitySupplier:ChooseFiniteAmountAndPriceActivityCaller.chosen
		// When called, the amount and price will be valid, as already verified by the calling ChooseFiniteAmountAndPriceInventory
		// update the offer, and call validConfirmExecuted if successful, or invalidConfirmExecuted if it could not be done (something is wrong) which should keep the current screen up (start the same sub activity again)
		try {
			// This should be configurable by the player TODO
			boolean giveToInventoryFirst = false;
			OfferManager.instance().modifyOfferAmountAndPriceByPlayer(getPlayerIdentifier().getPlayer(), getOffer(), amount, price, true, giveToInventoryFirst, isManagedViaLinkedShop());
			//getPlayerIdentifier().getPlayer().sendMessage("Offer would update now, normally.");
			validConfirmExecuted();
			return;
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		invalidConfirmExecuted();
	}
	
}