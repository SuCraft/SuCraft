package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;

public interface ManageOfferLinkedShopsInventoryActivityCaller extends ManageOptionalOfferInventoryActivityCaller {
	
	public void specificUnlinkChosen(LinkedShop linkedShop);
	
}