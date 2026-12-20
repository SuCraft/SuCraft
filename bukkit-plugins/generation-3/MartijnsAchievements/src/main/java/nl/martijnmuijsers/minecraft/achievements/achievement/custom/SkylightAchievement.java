package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.util.minecraft.item.MaterialGroups;

public class SkylightAchievement extends CustomAchievement {
	
	public static final int maxSearchDownIterations = 2000;
	
	@Override
	public String getAchievementId() {
		return "skylight";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		@NotNull Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			@NotNull Block block = event.getBlockPlaced();
			@NotNull Material blockType = block.getType();
			if (MaterialGroups.isStainedGlass(blockType) || MaterialGroups.isStainedGlassPane(blockType)) {
				@NotNull Block relativeBlock = block.getRelative(BlockFace.DOWN);
				for (int iterationLimiter = 0; iterationLimiter < maxSearchDownIterations; iterationLimiter++) {
					if (relativeBlock.getType() == Material.BEACON) {
						markAsCompleted(player);
					}
					if (relativeBlock.getType().isOccluding() || relativeBlock.getType() == Material.VOID_AIR || relativeBlock.getY() < relativeBlock.getWorld().getMinHeight()) {
						return;
					}
					relativeBlock = relativeBlock.getRelative(BlockFace.DOWN);
				}
			}
		}
	}
	
}
