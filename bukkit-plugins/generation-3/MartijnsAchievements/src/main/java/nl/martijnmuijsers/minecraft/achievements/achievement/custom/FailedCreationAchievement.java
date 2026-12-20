package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.ClickType;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerCraftItemEvent;

public class FailedCreationAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "failed_creation";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerCraftItem(CustomPlayerCraftItemEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (!event.getRecipeResult().getType().isAir()) {
				ClickType clickType = event.getOriginalEvent().getClick();
				if (clickType == ClickType.CONTROL_DROP || clickType == ClickType.DROP) {
					markAsCompleted(player);
				}
			}
		}
	}
	
}
