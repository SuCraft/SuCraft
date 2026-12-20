package nl.martijnmuijsers.minecraft.shops.activity.sub.inventory;

import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;

public interface ManageOptionalOfferInventoryActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void unlinkChosen();
	
	public void unlinkAllChosen();
	
	public void removeChosen();
	
	public void offerWasRemovedInMeantime();
	
}