package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;

import nl.martijnmuijsers.util.minecraft.item.MaterialGroups;

public class OvergrownAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "needs_more_nature";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (MaterialGroups.isVine(event.getBlockPlaced().getType())) {
				if (MaterialGroups.hasMossySides(event.getBlockAgainst().getType()) || event.getBlockAgainst().getType() == Material.MOSS_BLOCK || event.getBlockAgainst().getType() == Material.MOSS_CARPET) {
					markAsCompleted(player);
				}
			}
		}
	}
	
}
