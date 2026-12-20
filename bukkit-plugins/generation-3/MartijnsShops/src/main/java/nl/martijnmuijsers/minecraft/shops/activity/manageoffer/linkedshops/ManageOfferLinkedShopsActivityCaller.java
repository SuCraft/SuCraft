package nl.martijnmuijsers.minecraft.shops.activity.manageoffer.linkedshops;

import nl.martijnmuijsers.minecraft.shops.activity.sub.ManageOptionalOfferActivityCaller;
import nl.martijnmuijsers.minecraft.shops.linkedshop.LinkedShop;

public interface ManageOfferLinkedShopsActivityCaller extends ManageOptionalOfferActivityCaller {
	
	public void specificUnlinkChosen(LinkedShop linkedShop);
	
}