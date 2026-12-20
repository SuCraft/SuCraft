package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class RainingArrowsAchievement extends CustomAchievement {
	
	public static final double numberOfArrowsNeeded = 10;
	public static final long arrowTimeoutInTicks = 25;
	
	private final @NotNull Map<Pair<@NotNull PlayerIdentifier, @NotNull BlockCoordinates>, Integer> numberOfArrowsHitWithinTimeframe = new HashMap<>();
	
	@Override
	public String getAchievementId() {
		return "raining_arrows";
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onProjectileHit(ProjectileHitEvent event) {
		@Nullable Block block = event.getHitBlock();
		if (block == null) {
			return;
		}
		if (block.getType() != Material.TARGET) {
			return;
		}
		@Nullable ProjectileSource projectileSource = event.getEntity().getShooter();
		if (projectileSource == null) {
			return;
		}
		if (!(projectileSource instanceof Player)) {
			return;
		}
		@NotNull Player player = (Player) projectileSource;
		if (hasBeenCompletedBy(player)) {
			return;
		}
		@NotNull Pair<@NotNull PlayerIdentifier, @NotNull BlockCoordinates> playerBlockPair = new Pair<>(PlayerIdentifier.getByPlayer(player), BlockCoordinates.getByBlock(block));
		int newCount = numberOfArrowsHitWithinTimeframe.getOrDefault(playerBlockPair, 0) + 1;
		numberOfArrowsHitWithinTimeframe.put(playerBlockPair, newCount);
		if (newCount >= numberOfArrowsNeeded) {
			markAsCompleted(player);
		}
		Bukkit.getScheduler().runTaskLater(MartijnsAchievementsPlugin.instance(), () -> {
			int decreasedCount = numberOfArrowsHitWithinTimeframe.getOrDefault(playerBlockPair, 0) - 1;
			if (decreasedCount <= 0) {
				numberOfArrowsHitWithinTimeframe.remove(playerBlockPair);
			} else {
				numberOfArrowsHitWithinTimeframe.put(playerBlockPair, decreasedCount);
			}
		}, arrowTimeoutInTicks);
	}
	
}
