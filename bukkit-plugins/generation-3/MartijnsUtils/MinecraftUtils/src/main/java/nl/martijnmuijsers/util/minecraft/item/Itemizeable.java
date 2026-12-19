package nl.martijnmuijsers.util.minecraft.item;

import org.bukkit.inventory.ItemStack;

public interface Itemizeable {
	
	public ItemStack itemize();
	
	/**
	 * For use in interfaces, dropped items, etc.
	 */
	public default ItemStack itemizeUnusable() {
		return ItemStackBuilder.createTypicalForInterfaceInventory(itemize()).build();
	}
	
}
