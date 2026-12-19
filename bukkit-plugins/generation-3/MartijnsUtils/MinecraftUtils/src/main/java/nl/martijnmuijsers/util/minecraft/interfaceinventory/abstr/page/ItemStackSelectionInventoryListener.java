package nl.martijnmuijsers.util.minecraft.interfaceinventory.abstr.page;

import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public interface ItemStackSelectionInventoryListener extends ItemizedSelectionInventoryListener<ItemStack> {
	
	@Override
	public default void onSelect(ItemStack itemizedObject, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick) {
		onSelectItemStack(itemizedObject, pageLookingAt, false, clickType, mayBeDoubleClick);
	}
	
	public void onSelectItemStack(ItemStack itemStack, int pageLookingAt, boolean wasFromPlayerInventory, ClickType clickType, boolean mayBeDoubleClick);
	
}
