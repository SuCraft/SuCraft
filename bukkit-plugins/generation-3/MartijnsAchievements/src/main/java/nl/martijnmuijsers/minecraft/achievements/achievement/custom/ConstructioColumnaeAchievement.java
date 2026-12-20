package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;

public class ConstructioColumnaeAchievement extends CustomAchievement {
	
	public static final int columnHeight = 4;
	
	@Override
	public String getAchievementId() {
		return "prex_constructio_columnae";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getBlockPlaced().getType() == Material.QUARTZ_PILLAR) {
				int up = 0;
				for (int i = 1; i <= columnHeight; i++) {
					if (event.getBlockPlaced().getRelative(0, i, 0).getType() == Material.QUARTZ_PILLAR) {
						up++;
					} else {
						break;
					}
				}
				int down = 0;
				for (int i = 1; i <= columnHeight; i++) {
					if (event.getBlockPlaced().getRelative(0, -i, 0).getType() == Material.QUARTZ_PILLAR) {
						down++;
					} else {
						break;
					}
				}
				if (1 + up + down >= columnHeight) {
					markAsCompleted(player);
				}
			}
		}
	}
	
}
