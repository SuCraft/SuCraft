package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerInventoryCloseEvent;

public class SubdirectoryAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "subdirectory";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerCloseInventory(CustomPlayerInventoryCloseEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			Inventory inventory = event.getInventory();
			if (inventory.getType() == InventoryType.CHEST) {
				if (inventory.getHolder() instanceof BlockInventoryHolder || inventory.getHolder() instanceof DoubleChest) {
					ItemStack[] contents = inventory.getContents();
					for (ItemStack itemStack : contents) {
						if (itemStack != null) {
							if (itemStack.hasItemMeta()) {
								ItemMeta itemMeta = itemStack.getItemMeta();
								if (itemMeta instanceof BlockStateMeta) {
									BlockState blockState = ((BlockStateMeta) itemMeta).getBlockState();
									if (blockState instanceof ShulkerBox) {
										ShulkerBox shulkerBox = (ShulkerBox) blockState;
										for (ItemStack shulkerBoxItemStack : shulkerBox.getInventory().getContents()) {
											if (shulkerBoxItemStack != null) {
												if (shulkerBoxItemStack.getType().equals(Material.CHEST)) {
													markAsCompleted(player);
												}
											}
										}
									}
								}
							}
						}
					}
				}
			}
		}
	}
	
}
