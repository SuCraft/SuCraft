package nl.martijnmuijsers.minecraft.achievements.event.custom;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityTargetEvent;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CustomEntityTargetPlayerEventAdapter extends CustomEventAdapter<EntityTargetEvent, CustomEntityTargetPlayerEvent> {
	
	private final Map<UUID, PlayerIdentifier> lastKnownTargetForEntity = new HashMap<>();
	private final Map<PlayerIdentifier, Set<UUID>> lastKnownTargetingEntitiesForPlayer = new HashMap<>();
	
	public Optional<Player> getLastKnownTarget(Entity entity) {
		return Optional.ofNullable(lastKnownTargetForEntity.get(entity.getUniqueId())).flatMap(PlayerIdentifier::getOptionalPlayer);
	}
	
	public List<Entity> getTargetingEntities(Player player) {
		return Optional.ofNullable(lastKnownTargetingEntitiesForPlayer.get(PlayerIdentifier.getByPlayer(player))).stream().flatMap(Set::stream).flatMap(uuid -> Optional.ofNullable(Bukkit.getEntity(uuid)).stream()).collect(Collectors.toList());
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
			Set<UUID> lastKnownTargetingEntities = lastKnownTargetingEntitiesForPlayer.remove(playerIdentifier);
			if (lastKnownTargetingEntities != null) {
				for (UUID entityUUID : lastKnownTargetingEntities) {
					lastKnownTargetForEntity.remove(entityUUID);
				}
			}
		}
	}
	
	@Override
	public Class<CustomEntityTargetPlayerEvent> getAdaptedEventType() {
		return CustomEntityTargetPlayerEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(EntityTargetEvent event) {
		Entity entity = event.getEntity();
		UUID entityUUID = entity.getUniqueId();
		PlayerIdentifier lastKnownTarget = lastKnownTargetForEntity.remove(entityUUID);
		if (lastKnownTarget != null) {
			Set<UUID> lastKnownTargetingEntities = lastKnownTargetingEntitiesForPlayer.get(lastKnownTarget);
			if (lastKnownTargetingEntities != null) {
				lastKnownTargetingEntities.remove(entityUUID);
			}
		}
		Entity target = event.getTarget();
		if (target instanceof Player) {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer((Player) target);
			lastKnownTargetForEntity.put(entityUUID, playerIdentifier);
			Set<UUID> lastKnownTargetingEntities = lastKnownTargetingEntitiesForPlayer.get(playerIdentifier);
			if (lastKnownTargetingEntities == null) {
				lastKnownTargetingEntities = new HashSet<>();
				lastKnownTargetingEntitiesForPlayer.put(playerIdentifier, lastKnownTargetingEntities);
			}
			lastKnownTargetingEntities.add(entityUUID);
		}
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomEntityTargetPlayerEvent> adapt(EntityTargetEvent event) {
		Entity target = event.getTarget();
		if (target instanceof Player) {
			return Optional.of(new CustomEntityTargetPlayerEvent(event));
		}
		return Optional.empty();
	}
	
}
