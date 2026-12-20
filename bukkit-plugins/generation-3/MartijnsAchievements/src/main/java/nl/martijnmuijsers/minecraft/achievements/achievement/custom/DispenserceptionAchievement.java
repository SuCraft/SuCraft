package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerInventoryCloseEvent;

public class DispenserceptionAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "prex_dispenserception";
	}
	
	public void checkInventory(@NotNull Inventory inventory, @NotNull Player player) {
		if (!hasBeenCompletedBy(player)) {
			if (inventory.getType() == InventoryType.DISPENSER) {
				for (ItemStack itemStack : inventory.getContents()) {
					if (itemStack != null && itemStack.getType() == Material.DISPENSER) {
						markAsCompleted(player);
						return;
					}
				}
			}
		}
		
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerCloseInventory(CustomPlayerInventoryCloseEvent event) {
		checkInventory(event.getInventory(), event.getPlayer());
	}
	
}
