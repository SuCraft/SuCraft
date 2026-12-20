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
import org.bukkit.event.entity.EntityUnleashEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CustomPlayerPostLeashEntityEventAdapter extends CustomEventAdapter<PlayerLeashEntityEvent, CustomPlayerPostLeashEntityEvent> {
	
	private final Map<UUID, PlayerIdentifier> lastKnownLeashHolderForEntity = new HashMap<>();
	private final Map<PlayerIdentifier, Set<UUID>> lastKnownLeashedEntitiesForPlayer = new HashMap<>();
	
	public Optional<Player> getLastKnownLeashHolder(Entity entity) {
		return Optional.ofNullable(lastKnownLeashHolderForEntity.get(entity.getUniqueId())).flatMap(PlayerIdentifier::getOptionalPlayer);
	}
	
	public List<Entity> getLeashedEntities(Player player) {
		return Optional.ofNullable(lastKnownLeashedEntitiesForPlayer.get(PlayerIdentifier.getByPlayer(player))).stream().flatMap(Set::stream).flatMap(uuid -> Optional.ofNullable(Bukkit.getEntity(uuid)).stream()).collect(Collectors.toList());
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
			Set<UUID> lastKnownTargetingEntities = lastKnownLeashedEntitiesForPlayer.remove(playerIdentifier);
			if (lastKnownTargetingEntities != null) {
				for (UUID entityUUID : lastKnownTargetingEntities) {
					lastKnownLeashHolderForEntity.remove(entityUUID);
				}
			}
		}
	}
	
	@Override
	public Class<CustomPlayerPostLeashEntityEvent> getAdaptedEventType() {
		return CustomPlayerPostLeashEntityEvent.class;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOriginal(PlayerLeashEntityEvent event) {
		Entity entity = event.getEntity();
		UUID entityUUID = entity.getUniqueId();
		PlayerIdentifier lastKnownLeashHolder = lastKnownLeashHolderForEntity.remove(entityUUID);
		if (lastKnownLeashHolder != null) {
			Set<UUID> lastKnownLeashedEntities = lastKnownLeashedEntitiesForPlayer.get(lastKnownLeashHolder);
			if (lastKnownLeashedEntities != null) {
				lastKnownLeashedEntities.remove(entityUUID);
			}
		}
		if (event.getLeashHolder() instanceof Player) {
			Player leashHolder = (Player) event.getLeashHolder();
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(leashHolder);
			lastKnownLeashHolderForEntity.put(entityUUID, playerIdentifier);
			Set<UUID> lastKnownLeashedEntities = lastKnownLeashedEntitiesForPlayer.get(playerIdentifier);
			if (lastKnownLeashedEntities == null) {
				lastKnownLeashedEntities = new HashSet<>();
				lastKnownLeashedEntitiesForPlayer.put(playerIdentifier, lastKnownLeashedEntities);
			}
			lastKnownLeashedEntities.add(entityUUID);
		}
		callAdapted(event);
	}
	
	@Override
	public Optional<CustomPlayerPostLeashEntityEvent> adapt(PlayerLeashEntityEvent event) {
		return Optional.of(new CustomPlayerPostLeashEntityEvent(event));
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityUnleash(EntityUnleashEvent event) {
		Entity entity = event.getEntity();
		UUID entityUUID = entity.getUniqueId();
		PlayerIdentifier lastKnownLeashHolder = lastKnownLeashHolderForEntity.remove(entityUUID);
		if (lastKnownLeashHolder != null) {
			Set<UUID> lastKnownLeashedEntities = lastKnownLeashedEntitiesForPlayer.get(lastKnownLeashHolder);
			if (lastKnownLeashedEntities != null) {
				lastKnownLeashedEntities.remove(entityUUID);
			}
		}
	}
	
}
