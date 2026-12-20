package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;

public class ReachForTheSkyAchievement extends CustomAchievement {
	
	public static final double minY = 1000;
	
	@Override
	public String getAchievementId() {
		return "heaven";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerMove(PlayerMoveEvent event) {
		if (event.getTo().getY() >= minY) {
			Player player = event.getPlayer();
			if (player.isGliding()) {
				if (!hasBeenCompletedBy(player)) {
					markAsCompleted(player);
				}
			}
		}
	}
	
}
