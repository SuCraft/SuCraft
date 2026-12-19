package nl.martijnmuijsers.util.minecraft.bukkit;

import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.NonFinal;
import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

@UtilityClass
public final class SchedulerUtils {
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	@Value@RequiredArgsConstructor
	public class WhenPlayersAreOnlineTaskTimer implements Listener {
		
		@NotNull JavaPlugin plugin;
		@NotNull Runnable runnable;
		long afterJoinDelay, interval;
		@NonFinal @Nullable BukkitTask task = null;
		
		@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
		public void onPlayerJoin(@SuppressWarnings("unused") PlayerJoinEvent event) {
			start(afterJoinDelay);
		}
		
		public void start(long initialDelay) {
			if (task != null) {
				return;
			}
			task = Bukkit.getScheduler().runTaskTimer(plugin, this::run, initialDelay, interval);
		}
		
		public void run() {
			if (Bukkit.getOnlinePlayers().isEmpty()) {
				task.cancel();
				task = null;
			}
			runnable.run();
		}
		
	}
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public WhenPlayersAreOnlineTaskTimer runTimerWhenPlayersAreOnline(JavaPlugin plugin, Runnable runnable, long initialStartDelay, long afterJoinDelay, long interval) {
		WhenPlayersAreOnlineTaskTimer timer = new WhenPlayersAreOnlineTaskTimer(plugin, runnable, afterJoinDelay, interval);
		Bukkit.getPluginManager().registerEvents(timer, plugin);
		if (!Bukkit.getOnlinePlayers().isEmpty()) {
			timer.start(initialStartDelay);
		}
		return timer;
	}
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public WhenPlayersAreOnlineTaskTimer runTimerWhenPlayersAreOnline(JavaPlugin plugin, Runnable runnable, long interval) {
		return runTimerWhenPlayersAreOnline(plugin, runnable, 1, 1, interval);
	}
	
	public @NotNull BukkitTask runOnMainThread(JavaPlugin plugin, Runnable runnable) {
		return new BukkitRunnable() {
			
			@Override
			public void run() {
				runnable.run();
			}
			
		}.runTask(plugin);
	}
	
	public @NotNull BukkitTask runLaterForEntityAndUsePossiblyUpdatedVersion(JavaPlugin plugin, Entity entity, Consumer<Entity> consumer, long delay) {
		UUID entityUUID = entity.getUniqueId();
		return new BukkitRunnable() {
			
			@Override
			public void run() {
				Entity newEntity = Bukkit.getEntity(entityUUID);
				if (newEntity == null || !newEntity.isValid()) {
					newEntity = entity;
				}
				consumer.accept(newEntity);
			}
			
		}.runTaskLater(plugin, delay);
	}
	
	public @NotNull BukkitTask runLaterForEntitiesAndUsePossiblyUpdatedVersions(JavaPlugin plugin, Entity[] entities, Consumer<Entity[]> consumer, long delay) {
		UUID[] entityUUIDs = new UUID[entities.length];
		for (int i = 0; i < entities.length; i++) {
			entityUUIDs[i] = entities[i].getUniqueId();
		}
		return new BukkitRunnable() {
			
			@Override
			public void run() {
				Entity[] newEntities = new Entity[entities.length];
				for (int i = 0; i < entities.length; i++) {
					newEntities[i] = Bukkit.getEntity(entityUUIDs[i]);
					if (newEntities[i] == null || !newEntities[i].isValid()) {
						newEntities[i] = entities[i];
					}
				}
				consumer.accept(newEntities);
			}
			
		}.runTaskLater(plugin, delay);
	}
	
	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public @NotNull BukkitTask runLaterForPlayerIfStillOnline(JavaPlugin plugin, Player player, Consumer<Player> consumer, long delay) {
		UUID playerUUID = player.getUniqueId();
		return new BukkitRunnable() {
			
			@Override
			public void run() {
				Player onlinePlayer = Bukkit.getPlayer(playerUUID);
				if (onlinePlayer != null && onlinePlayer.isOnline()) {
					consumer.accept(onlinePlayer);
				}
			}
			
		}.runTaskLater(plugin, delay);
	}
	
	public @NotNull BukkitTask runLaterForChunkIfStillLoaded(JavaPlugin plugin, Chunk chunk, Consumer<Chunk> consumer, long delay) {
		World world = chunk.getWorld();
		int x = chunk.getX();
		int z = chunk.getZ();
		return new BukkitRunnable() {
			
			@Override
			public void run() {
				if (world.isChunkLoaded(x, z)) {
					Chunk loadedChunk = world.getChunkAt(x, z);
					if (loadedChunk.isLoaded()) {
						consumer.accept(loadedChunk);
					}
				}
			}
			
		}.runTaskLater(plugin, delay);
	}
	
	public static @Nullable BukkitTask runAsyncIfEnabledAndNotDisabling(TypicalPlugin plugin, @SuppressWarnings("unused") String taskId, boolean elseRunNowOnThisThreadInstead, Runnable runnable) {
		if (plugin.isDisabling() || !plugin.isEnabled()) {
			if (elseRunNowOnThisThreadInstead) {
				runnable.run();
			}
			return null;
		}
		return new BukkitRunnable() {
			
			@Override
			public void run() {
				//long startTime = System.nanoTime();
				runnable.run();
				//updateAsyncTaskTime(taskId, startTime);
			}
			
		}.runTaskLaterAsynchronously(plugin, 0);
	}
	
	public static @Nullable BukkitTask runSyncTimerIfEnabledAndNotDisabling(TypicalPlugin plugin, String taskId, boolean elseRunNowOnThisThreadInstead, Runnable runnable, long period) {
		return runSyncTimerIfEnabledAndNotDisabling(plugin, taskId, elseRunNowOnThisThreadInstead, runnable, period, period);
	}
	
	public static @Nullable BukkitTask runSyncTimerIfEnabledAndNotDisabling(TypicalPlugin plugin, @SuppressWarnings("unused") String taskId, boolean elseRunNowOnThisThreadInstead, Runnable runnable, long delay, long period) {
		if (plugin.isDisabling() || !plugin.isEnabled()) {
			if (elseRunNowOnThisThreadInstead) {
				runnable.run();
			}
			//System.out.println("No: " + plugin.isDisabling() + "" + plugin.isEnabled());
			return null;
		}
		return new BukkitRunnable() {
			
			@Override
			public void run() {
				//long startTime = System.nanoTime();
				//System.out.println("Run:");
				runnable.run();
				//updateSyncTaskTime(taskId, startTime);
			}
			
		}.runTaskTimer(plugin, delay, period);
	}
	
	public static @Nullable BukkitTask runSyncIfEnabledAndNotDisabling(TypicalPlugin plugin, @SuppressWarnings("unused") String taskId, boolean elseRunNowOnThisThreadInstead, Runnable runnable, long delay) {
		if (plugin.isDisabling() || !plugin.isEnabled()) {
			if (elseRunNowOnThisThreadInstead) {
				runnable.run();
			}
			return null;
		}
		return new BukkitRunnable() {
			
			@Override
			public void run() {
				//long startTime = System.nanoTime();
				runnable.run();
				//long endTime = System.nanoTime();
				//Long existingTime = syncTaskTimes.get(taskId);
				//if (existingTime == null) {
				//	existingTime = 0L;
				//}
				//syncTaskTimes.put(taskId, existingTime+(endTime-startTime));
			}
			
		}.runTaskLater(plugin, delay);
	}
	
	public static @Nullable BukkitTask runSyncIfEnabledAndNotDisabling(TypicalPlugin plugin, String taskId, boolean elseRunNowOnThisThreadInstead, Runnable runnable) {
		return runSyncIfEnabledAndNotDisabling(plugin, taskId, elseRunNowOnThisThreadInstead, runnable, 0L);
	}
	
	public static @Nullable BukkitTask runSyncIfEnabledAndNotDisabling(TypicalPlugin plugin, String taskId, boolean elseRunNowOnThisThreadInstead, PlayerIdentifier playerIdentifier, Consumer<Player> playerConsumer, long delay) {
		return runSyncIfEnabledAndNotDisabling(plugin, taskId, elseRunNowOnThisThreadInstead, () -> {
			playerIdentifier.getOptionalPlayer().ifPresent(playerConsumer);
		}, delay);
	}
	
	public static @Nullable BukkitTask runSyncIfEnabledAndNotDisabling(TypicalPlugin plugin, String taskId, boolean elseRunNowOnThisThreadInstead, PlayerIdentifier playerIdentifier, Consumer<Player> playerConsumer) {
		return runSyncIfEnabledAndNotDisabling(plugin, taskId, elseRunNowOnThisThreadInstead, playerIdentifier, playerConsumer, 0L);
	}
	
}
