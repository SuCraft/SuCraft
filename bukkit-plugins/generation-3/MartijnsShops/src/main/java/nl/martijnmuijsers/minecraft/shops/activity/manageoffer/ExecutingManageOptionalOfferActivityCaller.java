package nl.martijnmuijsers.minecraft.shops.activity.manageoffer;

import nl.martijnmuijsers.minecraft.shops.activity.sub.ManageOptionalOfferActivityCaller;
import nl.martijnmuijsers.minecraft.shops.linkedshop.blockshop.BlockShopManager;
import nl.martijnmuijsers.minecraft.shops.offer.Offer;
import nl.martijnmuijsers.minecraft.shops.offer.OfferManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public interface ExecutingManageOptionalOfferActivityCaller extends ManageOptionalOfferActivityCaller {
	
	public boolean isManagedViaLinkedShop();
	
	public void unlinkAllExecuted();
	
	public void removeExecuted();
	
	public Offer getOffer();
	
	public PlayerIdentifier getPlayerIdentifier();
	
	@Override
	public default void unlinkChosen() {}
	
	@Override
	public default void unlinkAllChosen() {
		if (!getOffer().exists()) {
			return;
		}
		try {
			BlockShopManager.instance().removeOfferBlockShopsByPlayer(getOffer(), getPlayerIdentifier().getPlayer(), isManagedViaLinkedShop());
			unlinkAllExecuted();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	@Override
	public default void removeChosen() {
		if (!getOffer().exists()) {
			return;
		}
		try {
			OfferManager.instance().removeOfferByPlayer(getOffer(), getPlayerIdentifier().getPlayer(), true, isManagedViaLinkedShop());
			removeExecuted();
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
}