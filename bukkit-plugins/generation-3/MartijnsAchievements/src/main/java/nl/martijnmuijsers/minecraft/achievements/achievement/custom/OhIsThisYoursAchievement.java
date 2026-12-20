package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.block.Block;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

public class OhIsThisYoursAchievement extends CustomAchievement {
	
	public static final double piglinMaxDistance = 4;
	public static final double piglinSearchRadius = 8;
	
	@Override
	public String getAchievementId() {
		return "i_dare_you";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockBreak(BlockBreakEvent event) {
		@NotNull Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			@NotNull Block block = event.getBlock();
			switch (block.getType()) {
			case GILDED_BLACKSTONE:
			case NETHER_GOLD_ORE:
			case GOLD_BLOCK:
				break;
			default:
				return;
			}
			for (@NotNull Piglin piglin : player.getLocation().getNearbyEntitiesByType(Piglin.class, piglinSearchRadius)) {
				if (piglin.getLocation().distance(player.getLocation()) < piglinMaxDistance) {
					if (piglin.getTarget() == null) {
						markAsCompleted(player);
						return;
					}
				}
			}
		}
	}
	
}
