package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.itemamount;

import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public interface ExecutingManageLinkedShopChooseFiniteAmountAndPriceActivityCaller extends ExecutingManageOptionalOfferChooseFiniteAmountAndPriceActivityCaller {
	
	@Override
	public default boolean isManagedViaLinkedShop() {
		return true;
	}
	
	public void unlinkExecuted();
	
	public LinkedShop getLinkedShop();
	
	@Override
	public default ItemAmountOffer getOffer() {
		return (ItemAmountOffer) getLinkedShop().getOffer();
	}
	
	@Override
	public default void unlinkChosen() {
		if (!getOffer().exists()) {
			return;
		}
		try {
			switch (getLinkedShop().getLinkedType()) {
			case BLOCK:
				BlockShopManager.instance().removeBlockShopByPlayer((BlockShop) getLinkedShop(), getPlayerIdentifier().getPlayer());
				break;
			}
			unlinkExecuted();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}