package nl.martijnmuijsers.minecraft.shops.activity.useoffer;

import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;
import nl.martijnmuijsers.minecraft.shops.offer.amount.ItemAmountOffer;

public interface UseLinkedShopUseFiniteItemAmountOfferActivityCaller extends UseFiniteItemAmountOfferActivityCaller {
	
	public LinkedShop getLinkedShop();
	
	public default ItemAmountOffer getOffer() {
		return (ItemAmountOffer) getLinkedShop().getOffer();
	}
	
}