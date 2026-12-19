package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button;

import org.bukkit.event.inventory.ClickType;

import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryListener;

public interface InterfaceWithExitButtonListener extends InterfaceInventoryListener {
	
	public void onClickExitButton(ClickType clickType, boolean mayBeDoubleClick);
	
}
