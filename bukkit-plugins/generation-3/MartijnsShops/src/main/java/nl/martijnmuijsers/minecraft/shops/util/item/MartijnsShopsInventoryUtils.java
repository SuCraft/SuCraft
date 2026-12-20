package nl.martijnmuijsers.minecraft.shops.util.item;

import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.util.minecraft.item.InventoryUtils;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;

@UtilityClass
public final class MartijnsShopsInventoryUtils {
	
	public void addItemsToInventoryOrDrop(Player player, ItemDescription itemDescription, long amount, boolean sendMessageIfInventory, boolean sendMessageIfDropped) {
		long notAddedItems = addItemsToInventory(player, itemDescription, amount, sendMessageIfInventory);
		MartijnsShopsItemUtils.dropItemsAtPlayer(player, itemDescription, notAddedItems, sendMessageIfDropped);
	}
	
	/**
	 * @return The number of items that were not added
	 */
	public long addItemsToInventory(Player player, ItemDescription itemDescription, long amount, boolean sendMessage) {
		long notAddedItems = InventoryUtils.addItemsToInventory(player.getInventory(), itemDescription, amount);
		long addedItems = amount-notAddedItems;
		if (sendMessage && addedItems > 0) {
			Locale.sendItemAddedToInventory(player, itemDescription, amount);
		}
		return notAddedItems;
	}
	
	/**
	 * @return The number of items that were not removed
	 */
	public long removeItemsFromInventory(Player player, ItemDescription itemDescription, long amount, boolean sendMessage) {
		long notRemovedItems = InventoryUtils.removeItemsFromInventory(player.getInventory(), itemDescription, amount);
		long removedItems = amount-notRemovedItems;
		if (sendMessage && removedItems > 0) {
			Locale.sendItemTakenFromInventory(player, itemDescription, amount);
		}
		return notRemovedItems;
	}
	
}
