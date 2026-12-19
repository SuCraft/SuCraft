package nl.martijnmuijsers.util.minecraft.activity.abstr.inventory;

import org.bukkit.event.inventory.ClickType;

public interface ItemizedSelectionActivityCaller<I> extends InventoryWithExitButtonActivityCaller {
	
	public void selected(I itemizedObject, int itemizedObjectIndex, int pageLookingAt, ClickType clickType, boolean mayBeDoubleClick);
	
}
