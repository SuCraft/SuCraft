package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.world.PortalCreateEvent;
import org.bukkit.event.world.PortalCreateEvent.CreateReason;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;

public class NetherGateAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "nether_gate";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPortalCreate(PortalCreateEvent event) {
		if (event.getReason() == CreateReason.FIRE) {
			Entity entity = event.getEntity();
			if (entity instanceof Player) {
				Player player = (Player) entity;
				if (!hasBeenCompletedBy(player)) {
					SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), player, onlinePlayer -> {
						int count = 0;
						for (BlockState state : event.getBlocks()) {
							if (state.getChunk().isLoaded()) {
								if (state.getBlock().getType() == Material.NETHER_PORTAL) {
									count++;
								}
							}
						}
						if (count >= 25) {
							markAsCompleted(onlinePlayer);
						}
					}, 1);
				}
			}
		}
	}
	
}
