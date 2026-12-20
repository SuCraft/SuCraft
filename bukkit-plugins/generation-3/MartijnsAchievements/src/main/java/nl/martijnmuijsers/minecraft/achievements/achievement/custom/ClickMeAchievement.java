package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import nl.martijnmuijsers.minecraft.achievements.event.achievement.PlayerOpenAchievementDetailsInGUIEvent;

public class ClickMeAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "prex_click_me";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerKillEntity(PlayerOpenAchievementDetailsInGUIEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getAchievement().getId().equals(getAchievementId())) {
				markAsCompleted(player);
			}
		}
	}
	
}
