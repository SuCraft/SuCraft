package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

public class CrystalCaveAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "crystal_cave";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockBreak(BlockBreakEvent event) {
		@NotNull Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			@NotNull Block block = event.getBlock();
			switch (block.getType()) {
			case AMETHYST_CLUSTER:
			case LARGE_AMETHYST_BUD:
			case MEDIUM_AMETHYST_BUD:
			case SMALL_AMETHYST_BUD:
				break;
			default:
				return;
			}
			/*@NotNull PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
			AntiGriefUtils.hasEverBeenEditedByPlayerBefore(BlockCoordinates.getByBlock(block), hasBeenEdited -> {
				System.out.println("Has been edited: " + hasBeenEdited);
				if (hasBeenEdited.isPresent()) {
					if (!hasBeenEdited.get()) {
						try {
							Player onlinePlayer = playerIdentifier.getPlayer();
							SchedulerUtils.runOnMainThread(MartijnsAchievementsPlugin.instance(), () -> markAsCompleted(onlinePlayer));
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					}
				}
			});*/
			for (@NotNull BlockFace blockFace : BlockFace.values()) {
				if (blockFace.isCartesian()) {
					if (block.getRelative(blockFace).getType() == Material.BUDDING_AMETHYST) {
						markAsCompleted(player);
					}
				}
			}
		}
	}
	
}
