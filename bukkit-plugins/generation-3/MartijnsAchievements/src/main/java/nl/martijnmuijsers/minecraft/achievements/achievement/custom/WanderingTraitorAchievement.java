package nl.martijnmuijsers.minecraft.achievements.achievement.custom;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Llama;
import org.bukkit.entity.Player;
import org.bukkit.entity.TraderLlama;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityUnleashEvent;
import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomEventManager;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerKillEntityEvent;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerPostLeashEntityEvent;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerPostLeashEntityEventAdapter;
import nl.martijnmuijsers.minecraft.achievements.event.custom.CustomPlayerTransitivelyDealDamageEvent;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class WanderingTraitorAchievement extends CustomAchievement {
	
	public static final double maxLlamaToTraderDistanceForCountAsRelevantWanderingTrader = 50;
	
	@Override
	public String getAchievementId() {
		return "wandering_traitor";
	}
	
	/**
	 * llama UUID -> wandering trader UUID
	 */
	private final Map<UUID, UUID> previousLeashHoldingWanderingTraderUUID = new HashMap<>();
	
	public Optional<UUID> getPreviousLeashHoldingWanderingTraderUUID(TraderLlama traderLlama) {
		return Optional.ofNullable(previousLeashHoldingWanderingTraderUUID.get(traderLlama.getUniqueId()));
	}
	
	public void possiblyUpdatePreviousLeashHoldingWanderingTraderByUsingCurrentLeash(TraderLlama traderLlama) {
		//System.out.println("possible update to previous leash holder of " + entity + ": " + (entity instanceof LivingEntity ? (((LivingEntity) entity).isLeashed() ? ((LivingEntity) entity).getLeashHolder() : null) : null));
		if (traderLlama.isLeashed()) {
			Entity leashHolder = traderLlama.getLeashHolder();
			if (leashHolder instanceof WanderingTrader) {
				//System.out.println("Set previous leash holding wandering trader for " + entity.getUniqueId() + " to " + leashHolder.getUniqueId());
				previousLeashHoldingWanderingTraderUUID.put(traderLlama.getUniqueId(), leashHolder.getUniqueId());
			}
		}
	}
	
	public void possiblyUpdatePreviousLeashHoldingWanderingTraderIfNoneAndGivenIsClose(TraderLlama traderLlama, WanderingTrader wanderingTrader) {
		if (traderLlama.getWorld().equals(wanderingTrader.getWorld())) {
			if (traderLlama.getLocation().distance(wanderingTrader.getLocation()) <= maxLlamaToTraderDistanceForCountAsRelevantWanderingTrader) {
				if (!previousLeashHoldingWanderingTraderUUID.containsKey(traderLlama.getUniqueId())) {
					previousLeashHoldingWanderingTraderUUID.put(traderLlama.getUniqueId(), wanderingTrader.getUniqueId());
				}
			}
		}
	}
	
	/**
	 * wandering trader UUID -> killer player identifier
	 */
	private final Map<UUID, PlayerIdentifier> wanderingTraderKiller = new HashMap<>();
	
	public Optional<PlayerIdentifier> getWanderingTraderKiller(UUID wanderingTraderUUID) {
		return Optional.ofNullable(wanderingTraderKiller.get(wanderingTraderUUID));
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityUnleash(EntityUnleashEvent event) {
		if (event.getEntity() instanceof TraderLlama) {
			possiblyUpdatePreviousLeashHoldingWanderingTraderByUsingCurrentLeash((TraderLlama) event.getEntity());
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCreatureSpawn(CreatureSpawnEvent event) {
		if (event.getEntity() instanceof TraderLlama) {
			TraderLlama traderLlama = (TraderLlama) event.getEntity();
			possiblyUpdatePreviousLeashHoldingWanderingTraderByUsingCurrentLeash(traderLlama);
			new BukkitRunnable() {
				
				@Override
				public void run() {
					possiblyUpdatePreviousLeashHoldingWanderingTraderByUsingCurrentLeash(traderLlama);
				}
				
			}.runTaskLater(MartijnsAchievementsPlugin.instance(), 1);
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDeath(EntityDeathEvent event) {
		Entity entity = event.getEntity();
		if (entity instanceof WanderingTrader) {
			for (TraderLlama traderLlama : entity.getWorld().getEntitiesByClass(TraderLlama.class)) {
				possiblyUpdatePreviousLeashHoldingWanderingTraderIfNoneAndGivenIsClose(traderLlama, (WanderingTrader) entity);
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerTransitivelyDealDamage(CustomPlayerTransitivelyDealDamageEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			Entity entity = event.getEntity();
			if (entity instanceof WanderingTrader) {
				if (event.getAfterHealth() <= 0) {
					for (TraderLlama traderLlama : entity.getWorld().getEntitiesByClass(TraderLlama.class)) {
						possiblyUpdatePreviousLeashHoldingWanderingTraderByUsingCurrentLeash(traderLlama);
					}
				}
				//System.out.println("murderer of " + entity.getUniqueId() + " is now " + event.getPlayer().getName());
				wanderingTraderKiller.put(entity.getUniqueId(), PlayerIdentifier.getByPlayer(player));
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerKillEntity(CustomPlayerKillEntityEvent event) {
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			Entity entity = event.getEntity();
			if (entity instanceof WanderingTrader) {
				//System.out.println("murderer of " + entity.getUniqueId() + " is now " + event.getPlayer().getName());
				wanderingTraderKiller.put(entity.getUniqueId(), PlayerIdentifier.getByPlayer(player));
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onCustomPlayerPostLeashEntity(CustomPlayerPostLeashEntityEvent event) {
		//System.out.println("Post leash:" + event);
		Player player = event.getPlayer();
		if (!hasBeenCompletedBy(player)) {
			if (event.getEntity() instanceof Llama) {
				Map<UUID, Integer> leashedLlamasPerKilledWanderingTrader = new HashMap<>();
				for (Entity leashedEntity : CustomEventManager.instance().getGenerator(CustomPlayerPostLeashEntityEventAdapter.class).getLeashedEntities(player)) {
					if (leashedEntity instanceof TraderLlama) {
						TraderLlama leashedLlama = (TraderLlama) leashedEntity;
						Optional<UUID> wanderingTraderUUID = getPreviousLeashHoldingWanderingTraderUUID(leashedLlama);
						if (wanderingTraderUUID.isPresent()) {
							@SuppressWarnings("hiding")
							Optional<PlayerIdentifier> wanderingTraderKiller = getWanderingTraderKiller(wanderingTraderUUID.get());
							if (wanderingTraderKiller.isPresent()) {
								if (wanderingTraderKiller.get().represents(player)) {
									leashedLlamasPerKilledWanderingTrader.put(wanderingTraderUUID.get(), leashedLlamasPerKilledWanderingTrader.getOrDefault(wanderingTraderUUID.get(), 0) + 1);
								}
							}
						}
					}
				}
				//System.out.println(leashedLlamasPerKilledWanderingTrader);
				for (int value : leashedLlamasPerKilledWanderingTrader.values()) {
					if (value >= 2) {
						markAsCompleted(player);
						break;
					}
				}
			}
		}
	}
	
}
