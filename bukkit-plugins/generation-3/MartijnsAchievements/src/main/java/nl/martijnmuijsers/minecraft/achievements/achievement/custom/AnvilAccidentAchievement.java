package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.item.MaterialGroups;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class AnvilAccidentAchievement extends CustomAchievement {
	
	@Override
	public String getAchievementId() {
		return "prex_anvil_accident";
	}
	
	private final @NotNull Map<Pair<Integer, Integer>, PlayerIdentifier> xzLastAnvilPlaced = new HashMap<>();
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockPlace(BlockPlaceEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (MaterialGroups.isAnvil(event.getBlock().getType())) {
				xzLastAnvilPlaced.put(new Pair<>(event.getBlock().getX(), event.getBlock().getZ()), PlayerIdentifier.getByPlayer(event.getPlayer()));
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
		if (event.getEntity() instanceof Player) {
			if (event.getDamager() instanceof FallingBlock) {
				if (MaterialGroups.isAnvil(((FallingBlock) event.getDamager()).getBlockData().getMaterial())) {
					PlayerIdentifier placedAnvilPlayerIdentifier = xzLastAnvilPlaced.get(new Pair<>(event.getDamager().getLocation().getBlockX(), event.getDamager().getLocation().getBlockZ()));
					Optional<Player> optionalPlacedAnvilPlayer = placedAnvilPlayerIdentifier.getOptionalPlayer();
					if (optionalPlacedAnvilPlayer.isPresent()) {
						Player placedAnvilPlayer = optionalPlacedAnvilPlayer.get();
						if (!(((Player) event.getEntity()).equals(placedAnvilPlayer))) {
							markAsCompleted(placedAnvilPlayer);
						}
					}
				}
			}
		}
	}
	
}
