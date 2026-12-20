package nl.martijnmuijsers.minecraft.protectnonblockthings.entity;

import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.minecraft.protectnonblockthings.main.MartijnsProtectNonBlockThingsPlugin;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.collection.Wrapper;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.entity.EntityUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class TridentListener implements Listener {
	
	private static TridentListener instance;
	public static TridentListener instance() {
		if (instance == null) {
			instance = new TridentListener();
		}
		return instance;
	}
	
	public static Logger logger;
	
	public static final long clearUUIDsWarnedAboutDamageInterval = 20L * 60 * 10; // 10 minutes
	
	private final @NotNull Set<Pair<UUID, DamageCause>> uuidsWarnedAboutDamage = new HashSet<>();
	
	public static final long postHitCheckTaskInterval = 20L * 60 * 5; // 5 minutes
	public static final int postHitCheckTaskIntervalMaxTimes = 12; // For a total span of 60 minutes
	
	//public static final int tridentTicksLivedOnHit = -20 * 60 * 60; // 1 hour
	
	private final @NotNull Map<UUID, BukkitTask> postHitCheckTasksPerTridentUUID = new HashMap<>();
	
	private TridentListener() {
		logger = new Logger(MartijnsProtectNonBlockThingsPlugin.instance(), "Trident listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsProtectNonBlockThingsPlugin.instance().registerEvents(this);
		logger.info(Logger.schedulingTasksText);
		SchedulerUtils.runTimerWhenPlayersAreOnline(MartijnsProtectNonBlockThingsPlugin.instance(), uuidsWarnedAboutDamage::clear, 1L, 1L, clearUUIDsWarnedAboutDamageInterval); // 10 minutes
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onProjectileHit_resetAge(ProjectileHitEvent event) {
		Projectile projectile = event.getEntity();
		if (projectile instanceof Trident) {
			Trident trident = (Trident) projectile;
			if (trident.getShooter() instanceof Player) {
				EntityUtils.resetAge(trident);
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onProjectileHit_startPostHitCheckTask(ProjectileHitEvent event) {
		Projectile projectile = event.getEntity();
		if (projectile instanceof Trident) {
			Trident trident = (Trident) projectile;
			if (trident.getShooter() instanceof Player) {
				startPostCheckTask(trident);
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerPickupArrow_stopPostHitCheckTask(PlayerPickupArrowEvent event) {
		Projectile projectile = event.getArrow();
		if (projectile instanceof Trident) {
			Trident trident = (Trident) projectile;
			if (trident.getShooter() instanceof Player) {
				stopPostHitCheckTask(trident);
			}
		}
	}
	
	private void startPostCheckTask(@NotNull Trident trident) {
		@NotNull Location hitLocation = trident.getLocation().clone();
		@NotNull Date hitDate = new Date();
		@NotNull Wrapper<@NotNull Integer> executedTimes = new Wrapper<>(0);
		@NotNull Wrapper<@NotNull Boolean> lastTimeInvalid = new Wrapper<>(false);
		schedulePostHitCheckTask(trident, hitLocation, hitDate, executedTimes, lastTimeInvalid);
	}
	
	private void stopPostHitCheckTask(@NotNull Trident trident) {
		BukkitTask existingTask = postHitCheckTasksPerTridentUUID.remove(trident.getUniqueId());
		if (existingTask != null) {
			existingTask.cancel();
		}
	}
	
	private void schedulePostHitCheckTask(@NotNull Trident trident, @NotNull Location hitLocation, @NotNull Date hitDate, @NotNull Wrapper<@NotNull Integer> executedTimes, @NotNull Wrapper<@NotNull Boolean> lastTimeInvalid) {
		stopPostHitCheckTask(trident);
		BukkitTask task = SchedulerUtils.runLaterForEntityAndUsePossiblyUpdatedVersion(MartijnsProtectNonBlockThingsPlugin.instance(), trident, updatedTrident -> runPostHitCheckTask((Trident) updatedTrident, hitLocation, hitDate, executedTimes, lastTimeInvalid), postHitCheckTaskInterval);
		postHitCheckTasksPerTridentUUID.put(trident.getUniqueId(), task);
	}
	
	private void runPostHitCheckTask(@NotNull Trident updatedTrident, @NotNull Location hitLocation, @NotNull Date hitDate, @NotNull Wrapper<@NotNull Integer> executedTimes, @NotNull Wrapper<@NotNull Boolean> lastTimeInvalid) {
		try {
			EntityUtils.resetAge(updatedTrident);
		} catch (Exception e) {
			logger.warning("Exception while resetting trident age in post hit check task:");
			e.printStackTrace();
		}
		if (updatedTrident.isValid()) {
			logger.info("For a trident thrown by a player (" + updatedTrident + ") that hit at " + hitLocation + " at " + hitDate + ", no pickup event has been fired");
		} else {
			if (!lastTimeInvalid.getValue()) {
				logger.info("A trident thrown by a player (" + updatedTrident + ") that hit at " + hitLocation + " at " + hitDate + " has become invalid");
				lastTimeInvalid.setValue(true);
			}
		}
		postHitCheckTasksPerTridentUUID.remove(updatedTrident.getUniqueId());
		executedTimes.setValue(executedTimes.getValue() + 1);
		if (executedTimes.getValue() < postHitCheckTaskIntervalMaxTimes) {
			schedulePostHitCheckTask(updatedTrident, hitLocation, hitDate, executedTimes, lastTimeInvalid);
		}
	}
	
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onEntityDamage_cancel(EntityDamageEvent event) {
		Entity damaged = event.getEntity();
		if (damaged instanceof Trident) {
			Trident trident = (Trident) damaged;
			if (trident.getShooter() instanceof Player) {
				switch (event.getCause()) {
					case VOID:
						logger.info("A trident thrown by a player (" + EntityUtils.getPrintableEntityDescription(trident) + ") is planned to potentially be damaged by " + event.getCause());
						return;
					default:
						break;
				}
				event.setCancelled(true);
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityDamage_log(EntityDamageEvent event) {
		Entity damaged = event.getEntity();
		if (damaged instanceof Trident) {
			Trident trident = (Trident) damaged;
			if (trident.getShooter() instanceof Player) {
				if (uuidsWarnedAboutDamage.add(new Pair<>(trident.getUniqueId(), event.getCause()))) {
					logger.info("A trident thrown by a player (" + EntityUtils.getPrintableEntityDescription(trident) + ") is being damaged by " + event.getCause());
				}
			}
		}
	}
	
}
