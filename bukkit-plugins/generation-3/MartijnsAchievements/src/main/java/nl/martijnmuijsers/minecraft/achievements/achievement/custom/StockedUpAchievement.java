package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.block.DoubleChest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerInventoryCloseEvent;

public class StockedUpAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "prex_stocked_up";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerCloseInventory(CustomPlayerInventoryCloseEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			Inventory inventory = event.getInventory();
			if (inventory.getType() == InventoryType.CHEST) {
				if (inventory.getHolder() instanceof BlockInventoryHolder || inventory.getHolder() instanceof DoubleChest) {
					ItemStack[] contents = inventory.getContents();
					if (contents.length >= 6*9) {
						boolean isFilled = true;
						for (ItemStack itemStack : contents) {
							if (itemStack == null || itemStack.getType().isAir()) {
								isFilled = false;
								break;
							}
							if (itemStack.getAmount() < itemStack.getType().getMaxStackSize()) {
								isFilled = false;
								break;
							}
						}
						if (isFilled) {
							markAsCompleted(player);
						}
					}
				}
			}
		}
	}
	
}
