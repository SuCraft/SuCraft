package nl.martijnmuijsers.util.minecraft.item;

import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;

@UtilityClass
public final class InventoryUtils {
	
	public final int maxInventoryItems = (9*4+5)*64;
	
	public boolean isRightClick(ClickType clickType) {
		switch (clickType) {
		case RIGHT: case SHIFT_RIGHT:
			return true;
		default:
			return false;
		}
	}
	
	public boolean isLeftClick(ClickType clickType) {
		switch (clickType) {
		case LEFT: case SHIFT_LEFT:
			return true;
		default:
			return false;
		}
	}
	
	public long getNumberOfItemsInInventory(Player player, ItemDescription itemDescription) {
		return getNumberOfItemsInInventory(player.getInventory(), itemDescription);
	}
	
	public long getNumberOfItemsInInventory(Inventory inventory, ItemDescription itemDescription) {
		ItemStack itemStack = itemDescription.itemize();
		ItemStack[] contents = inventory.getContents();
		int amount = 0;
		if (contents != null) {
			for (ItemStack inventoryItemStack : contents) {
				if (inventoryItemStack != null) {
					if (inventoryItemStack.isSimilar(itemStack)) {
						amount += inventoryItemStack.getAmount();
					}
				}
			}
		}
		EquipmentSlot[] equipmentSlotsToIgnore = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFF_HAND};
		if (inventory instanceof PlayerInventory) {
			PlayerInventory playerInventory = (PlayerInventory) inventory;
			for (EquipmentSlot equipmentSlot : equipmentSlotsToIgnore) {
				ItemStack equipmentSlotItemStack = playerInventory.getItem(equipmentSlot);
				if (equipmentSlotItemStack != null) {
					if (equipmentSlotItemStack.isSimilar(itemStack)) {
						amount -= equipmentSlotItemStack.getAmount();
					}
				}
			}
		}
		return amount;
	}
	
	/**
	 * @return The number of items that can be added to non-equipment slots (off-hand counts as equipment here)
	 */
	public int getAmountCanBeAddedToNonEquipmentSlots(Player player, ItemDescription itemDescription) {
		return getAmountCanBeAddedToNonEquipmentSlots(player.getInventory(), itemDescription);
	}
	
	/**
	 * @return The number of items that can be added to non-equipment slots (off-hand counts as equipment here)
	 */
	public int getAmountCanBeAddedToNonEquipmentSlots(Inventory inventory, ItemDescription itemDescription) {
		ItemStack itemStack = itemDescription.itemize();
		int amountCanBeAdded = 0;
		for (ItemStack inventoryItemStack : inventory.getStorageContents()) {
			if (inventoryItemStack == null) {
				amountCanBeAdded += itemStack.getType().getMaxStackSize();
			} else {
				if (itemStack.isSimilar(inventoryItemStack)) {
					amountCanBeAdded += itemStack.getType().getMaxStackSize()-inventoryItemStack.getAmount();
				}
			}
		}
		return amountCanBeAdded;
	}
	
	public void addItemsToInventoryOrDrop(Player player, ItemDescription itemDescription, long amount) {
		long notAddedItems = addItemsToInventory(player.getInventory(), itemDescription, amount);
		ItemUtils.dropItemsAtPlayer(player, itemDescription, notAddedItems);
	}
	
	/**
	 * @return The number of items that were not added
	 */
	public long addItemsToInventory(Inventory inventory, ItemDescription itemDescription, long amount) {
		long amountTodo = amount;
		long notAddedAmount = 0;
		if (amountTodo > maxInventoryItems) {
			notAddedAmount += amountTodo-maxInventoryItems;
			amountTodo = maxInventoryItems;
		}
		while (true) {
			ItemStack itemStack = itemDescription.itemize();
			long amountTryToAdd = Math.min(amountTodo, itemStack.getType().getMaxStackSize());
			long thisTryNotAddedAmount = amountTodo-amountTryToAdd;
			itemStack.setAmount((int) amountTryToAdd);
			Map<Integer, ItemStack> notAdded = inventory.addItem(itemStack);
			if (notAdded != null) {
				for (Entry<Integer, ItemStack> entry : notAdded.entrySet()) {
					thisTryNotAddedAmount += entry.getValue().getAmount();
				}
			}
			if (thisTryNotAddedAmount == amountTodo) {
				notAddedAmount += thisTryNotAddedAmount;
				break;
			}
			amountTodo = thisTryNotAddedAmount;
		}
		return notAddedAmount;
	}
	
	/**
	 * @return The number of items that were not removed
	 */
	/*public long removeItemsFromInventory(Inventory inventory, ItemDescription itemDescription, long amount) {
		return removeItemsFromInventory(inventory, itemDescription, amount, true);
	}*/
	
	/**
	 * @return The number of items that were not removed
	 */
	public long removeItemsFromInventory(Inventory inventory, ItemDescription itemDescription, long amount/*, boolean takeFromPlayerEquipment*/) {
		long amountTodo = amount;
		long notRemovedAmount = 0;
		if (amountTodo > maxInventoryItems) {
			notRemovedAmount += amountTodo-maxInventoryItems;
			amountTodo = maxInventoryItems;
		}
		ItemStack itemStack = itemDescription.itemize();
		itemStack.setAmount((int) amountTodo);
		Map<Integer, ItemStack> notAdded = inventory.removeItem(itemStack);
		if (notAdded != null) {
			for (Entry<Integer, ItemStack> entry : notAdded.entrySet()) {
				notRemovedAmount += entry.getValue().getAmount();
			}
		}
		/*if (inventory instanceof PlayerInventory) {
			PlayerInventory playerInventory = (PlayerInventory) inventory;
			for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
				if (notRemovedAmount == 0) {
					break;
				}
				if (playerInventory.getItem(equipmentSlot).isSimilar(itemStack)) {
					long amountToRemove = Math.min(notRemovedAmount, playerInventory.getItem(equipmentSlot).getAmount());
					
				}
			}
		}*/
		return notRemovedAmount;
	}
	
	public boolean isHoldingNonAirInMainHand(LivingEntity entity) {
		EntityEquipment equipment = entity.getEquipment();
		if (equipment == null) {
			return false;
		}
		if (equipment.getItemInMainHand() == null) {
			return false;
		}
		if (equipment.getItemInMainHand().getType().isAir()) {
			return false;
		}
		return true;
	}
	
	public boolean isHoldingNonAirInOffHand(LivingEntity entity) {
		EntityEquipment equipment = entity.getEquipment();
		if (equipment == null) {
			return false;
		}
		if (equipment.getItemInOffHand() == null) {
			return false;
		}
		if (equipment.getItemInOffHand().getType().isAir()) {
			return false;
		}
		return true;
	}
	
	public static void runForPlayerInventoryDifference(JavaPlugin plugin, Player player, BiConsumer<Player, InventoryCount> playerAndDifferenceConsumer) {
		InventoryCount preCount = InventoryCount.get(player.getInventory());
		SchedulerUtils.runLaterForPlayerIfStillOnline(plugin, player, onlinePlayer -> {
			InventoryCount postCount = InventoryCount.get(onlinePlayer.getInventory());
			InventoryCount difference = postCount.subtract(preCount);
			playerAndDifferenceConsumer.accept(onlinePlayer, difference);
		}, 1);
	}
	
	public static void operateOnClick(JavaPlugin plugin, InventoryClickEvent event, BiConsumer<Player, InventoryCount> playerInventoryDifferenceConsumer, ItemDescription singleResult, int resultAmount, Consumer<Player> successConsumer) {
		if (!(event.getWhoClicked() instanceof Player)) {
			return;
		}
		if (event.getClick().equals(ClickType.CREATIVE)) {
			// Ignored for now
		} else if (event.getClick().equals(ClickType.UNKNOWN)) {
			// Ignored for now
		} else if (event.getClick().equals(ClickType.MIDDLE) || event.getClick().equals(ClickType.WINDOW_BORDER_LEFT) || event.getClick().equals(ClickType.WINDOW_BORDER_RIGHT)) {
			// Nothing happens
		} else if ((event.isShiftClick() || event.getClick().equals(ClickType.NUMBER_KEY)) && !event.getClick().equals(ClickType.CONTROL_DROP)) {
			// The result goes to the inventory
			InventoryUtils.runForPlayerInventoryDifference(plugin, (Player) event.getWhoClicked(), playerInventoryDifferenceConsumer);
		} else {
			// The result goes to a drop or the cursor
			boolean isPossiblyDroppedOrAddedToCursor = false;
			ItemStack cursor = event.getCursor();
			if (event.getClick().equals(ClickType.CONTROL_DROP) || event.getClick().equals(ClickType.DROP)) {
				// Must have been dropped if cursor is empty
				isPossiblyDroppedOrAddedToCursor = cursor == null || cursor.getType().isAir();
			} else {
				// Adding to the cursor is only possible if the cursor has space and is of the same type (or is completely empty)
				if (cursor == null || cursor.getType() == Material.AIR) {
					isPossiblyDroppedOrAddedToCursor = true;
				} else if (ItemDescription.getByItemStack(cursor).equals(singleResult)) {
					if (resultAmount+cursor.getAmount() <= singleResult.getType().getMaxStackSize()) {
						isPossiblyDroppedOrAddedToCursor = true;
					}
				}
			}
			if (isPossiblyDroppedOrAddedToCursor) {
				// In this case, exactly 1 action was executed (for crafting: the recipe was crafted once (so the number of items crafted would be the amount of the result of the recipe))
				successConsumer.accept((Player) event.getWhoClicked());
			}
		}
	}
	
}
