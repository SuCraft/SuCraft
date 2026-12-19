package nl.martijnmuijsers.util.minecraft.interfaceinventory.yesorno;

import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;

public interface YesOrNoInventoryListener extends InterfaceWithExitButtonListener {
	
	public void onClickYesButton();
	
	public void onClickNoButton();
	
}
