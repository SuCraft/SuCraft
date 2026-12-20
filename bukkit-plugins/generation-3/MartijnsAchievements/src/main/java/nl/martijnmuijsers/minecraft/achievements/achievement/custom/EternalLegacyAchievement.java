package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.function.Supplier;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;

public class EternalLegacyAchievement extends CustomAchievement {
	
	public static final Supplier<Location> fountainLocationSupplier = () -> new Location(Bukkit.getWorld("filmworld_the_end"), 0, 62, 0);
	public static final double minDistanceToFountain = 10;
	
	@Override
	public String getAchievementId() {
		return "prex_indestructible";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getBlockPlaced().getType() == Material.BEDROCK) {
				try {
					Location fountainLocation = fountainLocationSupplier.get();
					if (!fountainLocation.getWorld().equals(player.getWorld()) || fountainLocation.distance(player.getLocation()) >= minDistanceToFountain) {
						markAsCompleted(player);
					}
				} catch (@SuppressWarnings("unused") Exception e) {}
			}
		}
	}
	
}
