package nl.martijnmuijsers.util.minecraft.activity.sub.inventory;

import nl.martijnmuijsers.util.minecraft.activity.abstr.inventory.InventoryWithExitButtonActivityCaller;

public interface YesOrNoActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void yesChosen();
	
	public void noChosen();
	
}
