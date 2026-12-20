package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class SoulmateAchievement extends CustomAchievement {
	
	public final NamespacedKey wolfBonesUsedPersistentDataNamespacedKey = MartijnsAchievementsPlugin.instance().getNamespacedKey("bones_used");
	
	private final @NotNull Map<PlayerIdentifier, UUID> lastRightClickedWolfUUID = new HashMap<>();
	
	@Override
	public String getAchievementId() {
		return "soulmate";
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
		@NotNull Entity entity = event.getRightClicked();
		if (entity instanceof Wolf) {
			if (event.getPlayer().getInventory().getItem(event.getHand()).getType() == Material.BONE) {
				PersistentDataUtils.setLong(entity, wolfBonesUsedPersistentDataNamespacedKey, PersistentDataUtils.getLong(entity, wolfBonesUsedPersistentDataNamespacedKey).orElse(0L) + 1);
				lastRightClickedWolfUUID.put(PlayerIdentifier.getByPlayer(event.getPlayer()), entity.getUniqueId());
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(PlayerQuitEvent event) {
		lastRightClickedWolfUUID.remove(PlayerIdentifier.getByPlayer(event.getPlayer()));
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityTame(EntityTameEvent event) {
		@NotNull AnimalTamer animalTamer = event.getOwner();
		if (animalTamer instanceof Player) {
			@NotNull Player player = (Player) animalTamer;
			if (!hasBeenCompletedBy(player)) {
				@NotNull LivingEntity entity = event.getEntity();
				if (entity instanceof Wolf) {
					if (PersistentDataUtils.getLong(entity, wolfBonesUsedPersistentDataNamespacedKey).orElse(0L) == 1) {
						@Nullable UUID playerLastClickedWolfUUID = lastRightClickedWolfUUID.get(PlayerIdentifier.getByPlayer(player));
						if (playerLastClickedWolfUUID != null && playerLastClickedWolfUUID.equals(entity.getUniqueId())) {
							markAsCompleted(player);
						}
					}
				}
			}
		}
	}
	
}
