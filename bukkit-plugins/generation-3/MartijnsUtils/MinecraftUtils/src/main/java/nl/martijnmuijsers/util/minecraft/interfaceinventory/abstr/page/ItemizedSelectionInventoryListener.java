package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import org.bukkit.event.inventory.ClickType;

import nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.button.InterfaceWithExitButtonListener;

public interface ItemizedSelectionInventoryListener<I> extends InterfaceWithExitButtonListener {
	
	public void onSelect(I itemizedObject, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick);
	
}
