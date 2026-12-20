package nl.martijnmuijsers.minecraft.achievements.event.custom;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.inventory.EnchantingInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;

public class CustomPlayerEnchantItemEventAdapter extends CustomEventAdapter<EnchantItemEvent, CustomPlayerEnchantItemEvent> {
	
	@Override
	public Class<CustomPlayerEnchantItemEvent> getAdaptedEventType() {
		return CustomPlayerEnchantItemEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EnchantItemEvent event) {
		Inventory inventory = event.getInventory();
		if (inventory instanceof EnchantingInventory) {
			EnchantingInventory enchantingInventory = (EnchantingInventory) inventory;
			int experienceLevelBefore = event.getEnchanter().getLevel();
			ItemStack secondaryItemBefore = enchantingInventory.getSecondary();
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), event.getEnchanter(), onlinePlayer -> {
				ItemStack resultItem = enchantingInventory.getItem();
				ItemStack secondaryItemAfter = enchantingInventory.getSecondary();
				if (resultItem != null && !resultItem.getType().isAir()) {
					int experienceLevelAfter = onlinePlayer.getLevel();
					Bukkit.getPluginManager().callEvent(new CustomPlayerEnchantItemEvent(event, resultItem, experienceLevelBefore, experienceLevelAfter, secondaryItemBefore, secondaryItemAfter));
				}
			}, 1);
		}
	}
	
}
