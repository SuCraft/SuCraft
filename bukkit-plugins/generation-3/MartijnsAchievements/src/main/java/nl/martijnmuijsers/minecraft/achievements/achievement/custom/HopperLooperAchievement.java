package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Hopper;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;

public class HopperLooperAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "prex_hopper_looper";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			Block block = event.getBlock();
			if (block.getType() == Material.HOPPER) {
				BlockData blockData = block.getBlockData();
				if (blockData instanceof Hopper) {
					Hopper hopper = (Hopper) blockData;
					BlockFace facing = hopper.getFacing();
					Block relativeBlock = block.getRelative(facing);
					if (relativeBlock.getType() == Material.HOPPER) {
						BlockData relativeBlockData = relativeBlock.getBlockData();
						if (relativeBlockData instanceof Hopper) {
							Hopper relativeHopper = (Hopper) relativeBlockData;
							BlockFace relativeFacing = relativeHopper.getFacing();
							if (facing.getOppositeFace().equals(relativeFacing)) {
								markAsCompleted(player);
							}
						}
					}
				}
			}
		}
	}
	
}
