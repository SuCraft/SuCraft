package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;

public class TopOfTheWorldAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "prex_top_of_the_world";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getBlock().getY() >= event.getBlock().getWorld().getMaxHeight() - 1) {
				markAsCompleted(player);
			}
		}
	}
	
}
