package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomSyncPlayerChatEvent;

public class LaughOutLoudAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "prex_laugh_out_loud";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomSyncPlayerChat(CustomSyncPlayerChatEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getMessage().toLowerCase().contains("lol")) {
				markAsCompleted(player);
			}
		}
	}
	
}
