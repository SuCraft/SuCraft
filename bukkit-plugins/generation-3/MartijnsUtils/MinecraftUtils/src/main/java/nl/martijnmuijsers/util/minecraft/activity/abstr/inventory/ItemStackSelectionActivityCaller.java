package nl.martijnmuijsers.util.minecraft.activity.abstr.inventory;

import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public interface ItemStackSelectionActivityCaller extends InventoryWithExitButtonActivityCaller {
	
	public void selected(ItemStack itemStack, int pageLookingAt, boolean wasFromPlayerInventory, ClickType clickType, boolean mayBeDoubleClick);
	
}
