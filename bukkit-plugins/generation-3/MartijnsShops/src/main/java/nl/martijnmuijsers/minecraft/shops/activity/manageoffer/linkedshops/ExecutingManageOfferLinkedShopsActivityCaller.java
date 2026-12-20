package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.linkedshops;

import nl.martijnmuijsers.minecraft.shops.activity.manageoffer.ExecutingManageOptionalOfferActivityCaller;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShop;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public interface ExecutingManageOfferLinkedShopsActivityCaller extends ExecutingManageOptionalOfferActivityCaller, ManageOfferLinkedShopsActivityCaller {
	
	public void specificUnlinkExecuted(LinkedShop linkedShop);
	
	@Override
	public default void specificUnlinkChosen(LinkedShop linkedShop) {
		if (!getOffer().exists()) {
			return;
		}
		try {
			switch (linkedShop.getLinkedType()) {
			case BLOCK:
				BlockShopManager.instance().removeBlockShopByPlayer((BlockShop) linkedShop, getPlayerIdentifier().getPlayer());
				break;
			}
			specificUnlinkExecuted(linkedShop);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}