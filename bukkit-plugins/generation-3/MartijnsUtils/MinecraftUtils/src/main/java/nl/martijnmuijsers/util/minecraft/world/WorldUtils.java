package nl.martijnmuijsers.util.minecraft.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import com.destroystokyo.paper.MaterialTags;
import io.papermc.paper.registry.keys.tags.BlockTypeTagKeys;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.mvplugins.multiverse.core.MultiverseCoreApi;
import org.sucraft.common.location.distance.nearbyentities.nearbyplayers.LocationNearbyPlayersExtensionsKt;

import lombok.experimental.Helper;
import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.entity.EntityUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.persistent_data.PersistentDataUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerUtils;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

@UtilityClass
public final class WorldUtils {

	/*
	private @Nullable Logger logger = null;
	public @NotNull Logger getLogger() {
		if (logger == null) {
			logger = new Logger(false, "Utils / World");
		}
		return logger;
	}
	*/

	public final String defaultMainWorldName = "filmworld";

	private final String shouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyNamespace = "world_utils";
	private final String oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyKey1 = "vulnerable_after_tp";
	private final String oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyKey2 = "new_vulnerable_after_tp";
	private final String shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKeyKey = "vulnerable_after_tp_ticket_count";
	private final String shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKeyKey = "vulnerable_after_tp_last_ticket_timestamp";
	@SuppressWarnings("deprecation")
	private final NamespacedKey oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKey1 = new NamespacedKey(shouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyNamespace, oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyKey1);
	@SuppressWarnings("deprecation")
	private final NamespacedKey oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKey2 = new NamespacedKey(shouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyNamespace, oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyKey2);
	@SuppressWarnings("deprecation")
	private final NamespacedKey shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey = new NamespacedKey(shouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyNamespace, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKeyKey);
	/* In Unix epoch milliseconds */
	@SuppressWarnings("deprecation")
	private final NamespacedKey shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKey = new NamespacedKey(shouldMakeVulnerableAfterTeleportPersistentDataNamespacedKeyNamespace, shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKeyKey);
	private final long makeVulnerableTimestampLongAgoInterval = 1000L * 30; // In millis, currently 30 seconds
	//private final long setVulnerableOfPlayersOnTimerIntervalInTicks = 20L * 60 * 3; // 3 minutes

	private final List<EntityTeleportBlocker> entityTeleportBlockers = new ArrayList<>();

	public void registerEntityTeleportBlocker(EntityTeleportBlocker blocker) {
		if (!entityTeleportBlockers.contains(blocker)) {
			entityTeleportBlockers.add(blocker);
		}
	}

	public void unregisterEntityTeleportBlocker(EntityTeleportBlocker blocker) {
		entityTeleportBlockers.remove(blocker);
	}

	public World getWorldByName(String worldName) throws WorldDoesNotExistException {
		World world = Bukkit.getWorld(worldName);
		if (world == null) {
			throw new WorldDoesNotExistException(worldName);
		}
		return world;
	}

	/*public boolean isChunkLoaded(BlockCoordinates coordinates) {
		int chunkX = coordinates.x >> 4;
		int chunkZ = coordinates.z >> 4;
		return coordinates.getWorld().map(world -> world.isChunkLoaded(chunkX, chunkZ)).orElse(false);
	}*/

	@SuppressWarnings("incomplete-switch")
	public boolean isBlockAtCoordinatesLoadedAndHigherThan1Block(BlockCoordinates coordinates) {
		if (/*!isChunkLoaded(coordinates) || */!coordinates.isChunkLoaded()) {
			return false;
		}
		Optional<Block> optionalBlock = coordinates.getBlockIfChunkIsLoaded();
		if (optionalBlock.isEmpty()) {
			return false;
		}
		Block block = optionalBlock.get();
		if (block.getChunk().isLoaded()) {
			Material type = block.getType();
			switch (type) {
			// Fences
			case OAK_FENCE:
			case SPRUCE_FENCE:
			case BIRCH_FENCE:
			case JUNGLE_FENCE:
			case ACACIA_FENCE:
			case DARK_OAK_FENCE:
			case CRIMSON_FENCE:
			case WARPED_FENCE:
			case NETHER_BRICK_FENCE:
			// Walls
			case ANDESITE_WALL:
			case BLACKSTONE_WALL:
			case BRICK_WALL:
			case COBBLESTONE_WALL:
			case DIORITE_WALL:
			case END_STONE_BRICK_WALL:
			case GRANITE_WALL:
			case MOSSY_COBBLESTONE_WALL:
			case MOSSY_STONE_BRICK_WALL:
			case NETHER_BRICK_WALL:
			case POLISHED_BLACKSTONE_BRICK_WALL:
			case POLISHED_BLACKSTONE_WALL:
			case PRISMARINE_WALL:
			case RED_NETHER_BRICK_WALL:
			case RED_SANDSTONE_WALL:
			case SANDSTONE_WALL:
			case STONE_BRICK_WALL:
			// Shulker boxes (only higher than 1 block when open, but just in case)
			case SHULKER_BOX:
			case WHITE_SHULKER_BOX:
			case ORANGE_SHULKER_BOX:
			case MAGENTA_SHULKER_BOX:
			case LIGHT_BLUE_SHULKER_BOX:
			case YELLOW_SHULKER_BOX:
			case LIME_SHULKER_BOX:
			case PINK_SHULKER_BOX:
			case GRAY_SHULKER_BOX:
			case LIGHT_GRAY_SHULKER_BOX:
			case CYAN_SHULKER_BOX:
			case PURPLE_SHULKER_BOX:
			case BLUE_SHULKER_BOX:
			case BROWN_SHULKER_BOX:
			case GREEN_SHULKER_BOX:
			case RED_SHULKER_BOX:
			case BLACK_SHULKER_BOX:
				return true;
			}
		}
		return false;
	}

	/**
	 * Lowers the location if in air, raises the location if in a block
	 */
	/*public Location getSaferLocation(Location location) {

		// Return null if null
		if (location == null) {
			return null;
		}

		// Clone the location to be modified
		Location newLocation = location.clone();
		// Return original location if cloning returned null
		if (newLocation == null) {
			return location;
		}

		double minY = -5;
		double maxY = newLocation.getWorld().getMaxHeight() + 5;

		// Quickly lower or raise the y if it is far out of bounds
		if (newLocation.getY() > maxY) {
			newLocation.setY(maxY);
		}
		if (newLocation.getY() < minY) {
			newLocation.setY(minY);
		}

		// While can go down, remove 1 from y
		//while (isFullyMoveThroughBlockType(newLocation.getBlock().getType())) {
		while (isFullyMoveThroughBlockType(newLocation.getBlock().getType()) && isFullyMoveThroughBlockType(newLocation.getBlock().getRelative(BlockFace.DOWN).getType()) && newLocation.getY() > minY) {
			newLocation.add(0, -1, 0);
		}
		// While should go up, add 1 to y
		//while (getHeightOfBlockType(newLocation.getBlock().getType()) >= 1) {
		while (!isFullyMoveThroughBlockType(newLocation.getBlock().getType()) && !isFullyMoveThroughBlockType(newLocation.getBlock().getRelative(BlockFace.UP).getType()) && newLocation.getY() < maxY) {
			newLocation.add(0, 1, 0);
		}
		// Move the y according to the height of the current block the location is in
		//newLocation.setY(newLocation.getBlockY()+getHeightOfBlockType(newLocation.getBlock().getType()));

		return newLocation;
	}*/

	/**
	 * Lowers the location if in air, raises the location if in a block
	 */
	public void getSaferLocationAsync(Location location, Consumer<Location> saferLocationConsumer) {

		// Return null if null
		if (location == null) {
			saferLocationConsumer.accept(null);
			return;
		}

		// Clone the location to be modified
		Location newLocation = location.clone();

		World world = newLocation.getWorld();
		if (world == null) {
			saferLocationConsumer.accept(null);
			return;
		}

		double minY = newLocation.getWorld().getMinHeight() - 5;
		double maxY = newLocation.getWorld().getMaxHeight() + 5;

		// Quickly lower or raise the y if it is far out of bounds
		if (newLocation.getY() > maxY) {
			newLocation.setY(maxY);
		}
		if (newLocation.getY() < minY) {
			newLocation.setY(minY);
		}

		final Location finalNewLocation = newLocation;

		Runnable moveLocationUpOrDown = () -> {
			Location upOrDownNewLocation = finalNewLocation.clone();
			// While can go down, remove 1 from y
			//while (isFullyMoveThroughBlockType(newLocation.getBlock().getType())) {
			while (isFullyMoveThroughBlockType(upOrDownNewLocation.getBlock().getType()) && isFullyMoveThroughBlockType(upOrDownNewLocation.getBlock().getRelative(BlockFace.DOWN).getType()) && upOrDownNewLocation.getY() > minY) {
				upOrDownNewLocation.add(0, -1, 0);
			}
			// While should go up, add 1 to y
			//while (getHeightOfBlockType(newLocation.getBlock().getType()) >= 1) {
			while (!isFullyMoveThroughBlockType(upOrDownNewLocation.getBlock().getType()) && !isFullyMoveThroughBlockType(upOrDownNewLocation.getBlock().getRelative(BlockFace.UP).getType()) && upOrDownNewLocation.getY() < maxY) {
				upOrDownNewLocation.add(0, 1, 0);
			}
			// Move the y according to the height of the current block the location is in
			//newLocation.setY(newLocation.getBlockY()+getHeightOfBlockType(newLocation.getBlock().getType()));

			saferLocationConsumer.accept(newLocation);
		};

		BlockCoordinates blockCoordinates = BlockCoordinates.getByCoordinates(world, newLocation.getBlockX(), newLocation.getBlockY(), newLocation.getBlockZ());

		if (world.isChunkLoaded(blockCoordinates.getChunkX(), blockCoordinates.getChunkZ())) {
			moveLocationUpOrDown.run();
		} else {
			Consumer<Chunk> chunkConsumer = chunk -> moveLocationUpOrDown.run();
			world.getChunkAtAsync(newLocation, chunkConsumer);
		}

	}

	void makeInvulnerableAndAddTagIfNeeded(Entity entity, Logger logger) {
		if (!entity.isInvulnerable()) {
			logger.info("Making invulnerable: " + EntityUtils.getPrintableEntityDescription(entity));
			PersistentDataUtils.setLong(entity, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey, 1L);
			PersistentDataUtils.setLong(entity, shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKey, System.currentTimeMillis());
			entity.setInvulnerable(true);
		} else {
			Optional<Long> optionalExistingTicketCount = PersistentDataUtils.getLong(entity, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey);
			if (optionalExistingTicketCount.isPresent()) {
				logger.info("Incrementing last make-vulnerable-after-teleport ticket count from " + optionalExistingTicketCount.get() + " to " + (optionalExistingTicketCount.get() + 1L) + ": " + EntityUtils.getPrintableEntityDescription(entity));
				PersistentDataUtils.setLong(entity, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey, optionalExistingTicketCount.get() + 1L);
				PersistentDataUtils.setLong(entity, shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKey, System.currentTimeMillis());
			}
		}
	}

	boolean hasAnyShouldMakeVulnerableTag(Entity entity) {
		if (PersistentDataUtils.getBoolean(entity, oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKey1).isPresent()) {
			return true;
		}
		if (PersistentDataUtils.getTag(entity, oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKey2)) {
			return true;
		}
		if (PersistentDataUtils.getLong(entity, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey).isPresent()) {
			return true;
		}
		if (PersistentDataUtils.getLong(entity, shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKey).isPresent()) {
			return true;
		}
		return false;
	}

	void makeVulnerableAndRemoveTagIfNeeded(Entity entity, boolean isAfterTeleportRemove, Logger logger) {
		if (PersistentDataUtils.getBoolean(entity, oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKey1).isPresent() || PersistentDataUtils.getTag(entity, oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKey2)) {
			logger.info("Making vulnerable because of old make-vulnerable-after-teleport tag: " + EntityUtils.getPrintableEntityDescription(entity));
			PersistentDataUtils.remove(entity, oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKey1);
			PersistentDataUtils.remove(entity, oldShouldMakeVulnerableAfterTeleportPersistentDataNamespacedKey2);
			entity.setInvulnerable(false);
		}
		boolean isLongAgo = false;
		Optional<Long> optionalLastTicketTimestamp = PersistentDataUtils.getLong(entity, shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKey);
		if (optionalLastTicketTimestamp.isPresent()) {
			if (optionalLastTicketTimestamp.get() + makeVulnerableTimestampLongAgoInterval <= System.currentTimeMillis()) {
				isLongAgo = true;
			}
		}
		if (isAfterTeleportRemove || isLongAgo) {
			Optional<Long> optionalExistingTicketCount = PersistentDataUtils.getLong(entity, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey);
			if (optionalExistingTicketCount.isPresent()) {
				long existingTicketCount = optionalExistingTicketCount.get();
				if (existingTicketCount <= 1) {
					logger.info("Making vulnerable because last make-vulnerable-after-teleport ticket count was one or less when decrementing: " + EntityUtils.getPrintableEntityDescription(entity));
					PersistentDataUtils.remove(entity, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey);
					PersistentDataUtils.remove(entity, shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKey);
					entity.setInvulnerable(false);
				} else {
					logger.info("Decrementing last make-vulnerable-after-teleport ticket count from " + existingTicketCount + " to " + (existingTicketCount - 1L) + ": " + EntityUtils.getPrintableEntityDescription(entity));
					PersistentDataUtils.setLong(entity, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey, existingTicketCount - 1L);
				}
			} else if (isLongAgo) {
				logger.info("Making vulnerable because last make-vulnerable-after-teleport ticket timestamp was too long ago: " + EntityUtils.getPrintableEntityDescription(entity));
				PersistentDataUtils.remove(entity, shouldMakeVulnerableAfterTeleportTicketCountPersistentDataNamespacedKey);
				PersistentDataUtils.remove(entity, shouldMakeVulnerableAfterTeleportLastTicketTimestampPersistentDataNamespacedKey);
				entity.setInvulnerable(false);
			}
		}
	}

	private Listener setVulnerableOnChunkLoadOrPlayerJoinListener;
	/*@SuppressWarnings("unused")
	private WhenPlayersAreOnlineTaskTimer setVulnerableOfPlayersOnTimerTimer;*/
	private Listener cancelDamageOrDeathOfWaitingToBecomeVulernableEntitiesListener;

	/**
	 * @param resultConsumer Will be given whether the teleport actually happened
	 */
	public void teleport(Entity entity, Location givenLocation, TypicalPlugin plugin, boolean makeLocationSafe, boolean withRiddenVehicleAndPassengers, boolean playSound, boolean putSmoke, @Nullable Player failureMessagePlayer, @Nullable Consumer<Boolean> resultConsumer) {

		Logger logger = new Logger(plugin, "Teleportation");

		if (setVulnerableOnChunkLoadOrPlayerJoinListener == null) {
			TypicalPlugin foundPlugin = null;
			Exception exceptionWhileGettingPlugin = null;
			try {
				foundPlugin = BasePluginDependent.getUtilsWrapperPlugin();
			} catch (Exception e) {
				exceptionWhileGettingPlugin = e;
			}
			if (foundPlugin == null) {
				String exceptionMessage = "Tried to start setVulnerableOnChunkLoadOrPlayerJoinListener when no usable base plugin (" + /*Arrays.toString(usableBasePlugins)*/"MartijnsUtils" + ") was loaded" + (exceptionWhileGettingPlugin == null ? "" : ":");
				Exception exception;
				if (exceptionWhileGettingPlugin == null) {
					exception = new IllegalStateException(exceptionMessage);
				} else {
					exception = new IllegalStateException(exceptionMessage, exceptionWhileGettingPlugin);
				}
				exception.printStackTrace();
			} else {
				final TypicalPlugin finalFoundPlugin = foundPlugin;
				setVulnerableOnChunkLoadOrPlayerJoinListener = new Listener() {

					@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
					public void onPlayerJoin(PlayerJoinEvent event) {
						SchedulerUtils.runLaterForPlayerIfStillOnline(finalFoundPlugin, event.getPlayer(), onlinePlayer -> {
							try {
								makeVulnerableAndRemoveTagIfNeeded(onlinePlayer, false, logger);
							} catch (Exception e) {
								e.printStackTrace();
							}
						}, 1);
					}

					@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
					public void onChunkLoad(ChunkLoadEvent event) {
						int chunkX = event.getChunk().getX();
						int chunkZ = event.getChunk().getZ();
						String worldName = event.getChunk().getWorld().getName();
						Bukkit.getScheduler().runTaskLater(finalFoundPlugin, () -> {
							try {
								World world = Bukkit.getWorld(worldName);
								if (world != null) {
									if (world.isChunkLoaded(chunkX, chunkZ)) {
										Chunk chunk = world.getChunkAt(chunkX, chunkZ);
										if (chunk.isLoaded()) {
											for (Entity chunkEntity : chunk.getEntities()) {
												try {
													makeVulnerableAndRemoveTagIfNeeded(chunkEntity, false, logger);
												} catch (Exception e) {
													e.printStackTrace();
												}
											}
										}
									}
								}
							} catch (Exception e) {
								e.printStackTrace();
							}
						}, 1);
					}

				};
				logger.info("Registering events for setVulnerableOnChunkLoadOrPlayerJoinListener...");
				finalFoundPlugin.registerEvents(setVulnerableOnChunkLoadOrPlayerJoinListener);
				cancelDamageOrDeathOfWaitingToBecomeVulernableEntitiesListener = new Listener() {

					@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
					public void onEntityDamage(EntityDamageEvent event) {
						@SuppressWarnings("hiding")
						Entity entity = event.getEntity();
						if (hasAnyShouldMakeVulnerableTag(entity)) {
							logger.warning("Cancelling damage of cause " + event.getCause() + " to a temporarily invulnerable entity: " + entity + " (this should not be necessary since the entity should already be invulnerable at this time)");
							event.setCancelled(true);
						}
					}

					@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
					public void onEntityDeath(EntityDeathEvent event) {
						@SuppressWarnings("hiding")
						LivingEntity entity = event.getEntity();
						if (hasAnyShouldMakeVulnerableTag(entity)) {
							logger.warning("Cancelling death of cause " + Optional.ofNullable(entity.getLastDamageCause()).map(EntityDamageEvent::getCause).map(DamageCause::name).orElse("<unknown>") + " of a temporarily invulnerable entity: " + entity + " (this should not be necessary since the entity should already be invulnerable at this time)");
							event.setCancelled(true);
						}
					}

				};
				logger.info("Registering events for cancelDamageOrDeathOfWaitingToBecomeVulernableEntitiesListener...");
				finalFoundPlugin.registerEvents(cancelDamageOrDeathOfWaitingToBecomeVulernableEntitiesListener);
				/*setVulnerableOfPlayersOnTimerTimer = SchedulerUtils.runTimerWhenPlayersAreOnline(foundPlugin, () -> {
					for (Player player : Bukkit.getOnlinePlayers()) {
						try {
							makeVulnerableAndRemoveTagIfNeeded(player, false);
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				}, setVulnerableOfPlayersOnTimerIntervalInTicks);*/
			}
		}

		Consumer<Location> teleportWhenLocationIsKnown = location -> {

			//String entityDescription = entity instanceof Player ? (((Player) entity).getName()) : entity.getType() + entity.getCustomName() == null ? "" : " '" + entity.getCustomName() + "'";
			String entityDescription = EntityUtils.getPrintableEntityDescription(entity);
			logger.infoOrWarning("Teleporting " + entityDescription + " from " + LocationCoordinates.getByLocation(entity.getLocation()) + " to " + LocationCoordinates.getByLocation(location) + " (with others: " + withRiddenVehicleAndPassengers + ")", entity.isDead() || !entity.isValid());

			if (withRiddenVehicleAndPassengers) {

				/*

				Chunk originalChunk = entity.getLocation().getChunk();
				Chunk newChunk = location.getChunk();
				@Helper
				class TeleportLater {

					void loadBothChunks() {
						if (!originalChunk.isLoaded()) {
							originalChunk.load();
						}
						if (!newChunk.isLoaded()) {
							newChunk.load();
						}
					}

					void teleportLater(@SuppressWarnings("hiding") Entity entity, long delay, @SuppressWarnings("hiding") boolean playSound, @SuppressWarnings("hiding") boolean putSmoke) {
						new BukkitRunnable() {

							@Override
							public void run() {
								loadBothChunks();
								teleport(entity, location, plugin, false, false, playSound, putSmoke);
							}

						}.runTaskLater(plugin, delay);
					}

					void addPassengerLater(Entity vehicle, Entity passenger, long delay) {
						new BukkitRunnable() {

							@Override
							public void run() {
								vehicle.addPassenger(passenger);
							}

						}.runTaskLater(plugin, delay);
					}

					void addLeashLater(Entity leashHolder, LivingEntity leashed, long delay) {
						new BukkitRunnable() {

							@Override
							public void run() {
								leashed.setLeashHolder(leashHolder);
							}

						}.runTaskLater(plugin, delay);
					}

				}
				boolean teleportPlanned = false;
				Entity vehicle = entity.getVehicle();
				if (vehicle != null && (vehicle instanceof AbstractHorse || vehicle instanceof Pig)) {
					for (int i = 0; i < ; i++) {
						vehicle.eject();
					}
					teleportLater(vehicle, 1, false, false);
					if (!teleportPlanned) {
						teleportLater(entity, 3, playSound, putSmoke);
						teleportPlanned = true;
					}
					addPassengerLater(vehicle, entity, 5);
				}
				int numberOfPassengers = entity.getPassengers().size();
				for (Entity passenger : entity.getPassengers()) {
					if (!teleportPlanned) {
						teleportLater(entity, 3, playSound, putSmoke);
						teleportPlanned = true;
					}
					teleportLater(passenger, 5, false, false);
					addPassengerLater(entity, passenger, 7);
				}
				for (int i = 0; i < numberOfPassengers*2; i++) {
					try {
						entity.eject();
					} catch (Exception e) {}
				}
				// Experimental: leashed entities
				{
					for (LivingEntity livingEntity : entity.getWorld().getEntitiesByClass(LivingEntity.class)) {
						try {
							if (livingEntity.getLeashHolder().getUniqueId().equals(entity.getUniqueId())) {
								if (!teleportPlanned) {
									teleportLater(entity, 3, playSound, putSmoke);
									teleportPlanned = true;
								}
								teleportLater(livingEntity, 5, false, false);
								addLeashLater(entity, livingEntity, 7);
							}
						} catch (IllegalStateException e) {}
					}
				}
				if (!teleportPlanned) {
					teleport(entity, location, plugin, false, false, playSound, putSmoke);
				}

				*/

				@Helper
				class TeleportLater {

					/**
					 * @return A block from this chunk: keep a reference and call getType or similar to keep the chunk loaded for sure
					 */
					Block loadChunk(Chunk chunk) {
						chunk.load();
						Block block = chunk.getBlock(0, 0, 0);
						block.getType();
						return block;
					}

					@NotNull BukkitTask teleportLater(Entity currentEntity, long delay, @SuppressWarnings("hiding") boolean playSound, @SuppressWarnings("hiding") boolean putSmoke) {
						Chunk originalEntityChunk = currentEntity.getChunk();
						MultipleChunkTickets.incrementTicketCount(plugin, originalEntityChunk);
						MultipleChunkTickets.incrementTicketCount(plugin, location.getChunk());
						return SchedulerUtils.runLaterForEntityAndUsePossiblyUpdatedVersion(plugin, currentEntity, updatedEntity -> {

							Chunk newEntityChunk = updatedEntity.getChunk();
							MultipleChunkTickets.incrementTicketCount(plugin, newEntityChunk);
							Block b1 = loadChunk(updatedEntity.getLocation().getChunk());
							Block b2 = loadChunk(location.getChunk());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							logger.infoOrWarning("As planned, teleporting " + EntityUtils.getPrintableEntityDescription(updatedEntity) + " to location " + LocationCoordinates.getByLocation(location), updatedEntity.isDead() || !updatedEntity.isValid());
							teleport(updatedEntity, location, plugin, false, false, playSound, putSmoke, null, null);
							Optional<Double> distance = Optional.empty();
							if (updatedEntity.getLocation().getWorld().equals(location.getWorld())) {
								distance = Optional.of(updatedEntity.getLocation().distance(location));
							}
							boolean verification = distance.map(foundDistance -> foundDistance < 10).orElse(false);
							logger.infoOrWarning("Instantly verifying teleport status: " + EntityUtils.getPrintableEntityDescription(updatedEntity) + " should have been teleported to " + LocationCoordinates.getByLocation(location) + ", and this is: " + verification + distance.map(foundDistance -> " (distance: " + foundDistance + ")").orElse(" (different world)"), !verification || updatedEntity.isDead() || !updatedEntity.isValid());
							//System.out.println("Later teleport executed now: entity " + entity.getType() + " (" + entity.getUniqueId());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							new BukkitRunnable() {

								@Override
								public void run() {
									try {
										b1.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									try {
										b2.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									MultipleChunkTickets.decrementTicketCount(plugin, originalEntityChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newEntityChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, location.getChunk());
								}

							}.runTaskLater(plugin, 1L);

						}, delay);
					}

					@NotNull BukkitTask checkTeleportLater(Entity currentEntity, long delay, boolean isMuchLater) {
						Chunk originalEntityChunk = currentEntity.getChunk();
						MultipleChunkTickets.incrementTicketCount(plugin, originalEntityChunk);
						MultipleChunkTickets.incrementTicketCount(plugin, location.getChunk());
						return SchedulerUtils.runLaterForEntityAndUsePossiblyUpdatedVersion(plugin, currentEntity, updatedEntity -> {

							Chunk newEntityChunk = updatedEntity.getChunk();
							MultipleChunkTickets.incrementTicketCount(plugin, newEntityChunk);
							Block b1 = loadChunk(updatedEntity.getLocation().getChunk());
							Block b2 = loadChunk(location.getChunk());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							Optional<Double> distance = Optional.empty();
							if (updatedEntity.getLocation().getWorld().equals(location.getWorld())) {
								distance = Optional.of(updatedEntity.getLocation().distance(location));
							}
							boolean verification = distance.map(foundDistance -> foundDistance < 10).orElse(false);
							logger.infoOrWarning("Verifying teleport status: " + EntityUtils.getPrintableEntityDescription(updatedEntity) + " should have been teleported to " + LocationCoordinates.getByLocation(location) + ", and this is: " + verification + distance.map(foundDistance -> " (distance: " + foundDistance + ")").orElse(" (different world)"), !isMuchLater && (!verification || updatedEntity.isDead() || !updatedEntity.isValid()));
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							new BukkitRunnable() {

								@Override
								public void run() {
									try {
										b1.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									try {
										b2.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									MultipleChunkTickets.decrementTicketCount(plugin, originalEntityChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newEntityChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, location.getChunk());
								}

							}.runTaskLater(plugin, 1L);

						}, delay);
					}

					@NotNull BukkitTask addPassengerLater(Entity currentVehicle, Entity currentPassenger, long delay) {
						Chunk originalVehicleChunk = currentVehicle.getChunk();
						Chunk originalPassengerChunk = currentPassenger.getChunk();
						MultipleChunkTickets.incrementTicketCount(plugin, originalVehicleChunk);
						MultipleChunkTickets.incrementTicketCount(plugin, originalPassengerChunk);
						return SchedulerUtils.runLaterForEntitiesAndUsePossiblyUpdatedVersions(plugin, new Entity[] {currentVehicle, currentPassenger}, updatedEntities -> {

							Entity updatedVehicle = updatedEntities[0];
							Entity updatedPassenger = updatedEntities[1];
							Chunk newVehicleChunk = updatedVehicle.getChunk();
							Chunk newPassengerChunk = updatedPassenger.getChunk();
							MultipleChunkTickets.incrementTicketCount(plugin, newVehicleChunk);
							MultipleChunkTickets.incrementTicketCount(plugin, newPassengerChunk);
							Block b1 = loadChunk(updatedVehicle.getLocation().getChunk());
							Block b2 = loadChunk(updatedPassenger.getLocation().getChunk());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							logger.infoOrWarning("As planned, adding passenger " + EntityUtils.getPrintableEntityDescription(updatedPassenger) + " to vehicle " + EntityUtils.getPrintableEntityDescription(updatedVehicle), updatedPassenger.isDead() || !updatedPassenger.isValid() || updatedVehicle.isDead() || !updatedVehicle.isValid());
							updatedVehicle.addPassenger(updatedPassenger);
							boolean verification = updatedPassenger.isInsideVehicle() && updatedVehicle.getUniqueId().equals(updatedPassenger.getVehicle().getUniqueId());
							logger.infoOrWarning("Instantly verifying vehicle status: " + EntityUtils.getPrintableEntityDescription(updatedPassenger) + " should be inside the vehicle " + EntityUtils.getPrintableEntityDescription(updatedVehicle) + ", and this is: " + verification, !verification || updatedPassenger.isDead() || !updatedPassenger.isValid() || updatedVehicle.isDead() || !updatedVehicle.isValid());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							new BukkitRunnable() {

								@Override
								public void run() {
									try {
										b1.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									try {
										b2.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									MultipleChunkTickets.decrementTicketCount(plugin, originalVehicleChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, originalPassengerChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newVehicleChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newPassengerChunk);
								}

							}.runTaskLater(plugin, 1L);

						}, delay);
					}

					@NotNull BukkitTask checkPassengerLater(Entity currentVehicle, Entity currentPassenger, long delay, boolean isMuchLater) {
						Chunk originalVehicleChunk = currentVehicle.getChunk();
						Chunk originalPassengerChunk = currentPassenger.getChunk();
						MultipleChunkTickets.incrementTicketCount(plugin, originalVehicleChunk);
						MultipleChunkTickets.incrementTicketCount(plugin, originalPassengerChunk);
						return SchedulerUtils.runLaterForEntitiesAndUsePossiblyUpdatedVersions(plugin, new Entity[] {currentVehicle, currentPassenger}, updatedEntities -> {

							Entity updatedVehicle = updatedEntities[0];
							Entity updatedPassenger = updatedEntities[1];
							Chunk newVehicleChunk = updatedVehicle.getChunk();
							Chunk newPassengerChunk = updatedPassenger.getChunk();
							MultipleChunkTickets.incrementTicketCount(plugin, newVehicleChunk);
							MultipleChunkTickets.incrementTicketCount(plugin, newPassengerChunk);
							Block b1 = loadChunk(updatedVehicle.getLocation().getChunk());
							Block b2 = loadChunk(updatedPassenger.getLocation().getChunk());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							boolean verification = updatedPassenger.isInsideVehicle() && updatedVehicle.getUniqueId().equals(updatedPassenger.getVehicle().getUniqueId());
							logger.infoOrWarning("Verifying vehicle status: " + EntityUtils.getPrintableEntityDescription(updatedPassenger) + " should be inside the vehicle " + EntityUtils.getPrintableEntityDescription(updatedVehicle) + ", and this is: " + verification, !isMuchLater && (!verification || updatedPassenger.isDead() || !updatedPassenger.isValid() || updatedVehicle.isDead() || !updatedVehicle.isValid()));
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							new BukkitRunnable() {

								@Override
								public void run() {
									try {
										b1.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									try {
										b2.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									MultipleChunkTickets.decrementTicketCount(plugin, originalVehicleChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, originalPassengerChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newVehicleChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newPassengerChunk);
								}

							}.runTaskLater(plugin, 1L);

						}, delay);
					}

					@NotNull BukkitTask addLeashLater(Entity currentLeashHolder, LivingEntity currentLeashed, long delay) {
						Chunk originalLeashHolderChunk = currentLeashHolder.getChunk();
						Chunk originalLeashedChunk = currentLeashed.getChunk();
						MultipleChunkTickets.incrementTicketCount(plugin, originalLeashHolderChunk);
						MultipleChunkTickets.incrementTicketCount(plugin, originalLeashedChunk);
						return SchedulerUtils.runLaterForEntitiesAndUsePossiblyUpdatedVersions(plugin, new Entity[] {currentLeashHolder, currentLeashed}, updatedEntities -> {

							Entity updatedLeashHolder = updatedEntities[0];
							LivingEntity updatedLeashed = (LivingEntity) updatedEntities[1];
							Chunk newLeashHolderChunk = updatedLeashHolder.getChunk();
							Chunk newLeashedChunk = updatedLeashed.getChunk();
							MultipleChunkTickets.incrementTicketCount(plugin, newLeashHolderChunk);
							MultipleChunkTickets.incrementTicketCount(plugin, newLeashedChunk);
							Block b1 = loadChunk(updatedLeashHolder.getLocation().getChunk());
							Block b2 = loadChunk(updatedLeashed.getLocation().getChunk());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							logger.infoOrWarning("As planned, leashing " + EntityUtils.getPrintableEntityDescription(updatedLeashed) + " to leash holder " + EntityUtils.getPrintableEntityDescription(updatedLeashHolder), updatedLeashed.isDead() || !updatedLeashed.isValid() || updatedLeashHolder.isDead() || !updatedLeashHolder.isValid());
							updatedLeashed.setLeashHolder(updatedLeashHolder);
							boolean verification = updatedLeashed.isLeashed() && updatedLeashHolder.getUniqueId().equals(updatedLeashed.getLeashHolder().getUniqueId());
							logger.infoOrWarning("Instantly verifying leash status: " + EntityUtils.getPrintableEntityDescription(updatedLeashed) + " should be leashed to " + EntityUtils.getPrintableEntityDescription(updatedLeashHolder) + ", and this is: " + verification, !verification || updatedLeashed.isDead() || !updatedLeashed.isValid() || updatedLeashHolder.isDead() || !updatedLeashHolder.isValid());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							new BukkitRunnable() {

								@Override
								public void run() {
									try {
										b1.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									try {
										b2.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									MultipleChunkTickets.decrementTicketCount(plugin, originalLeashHolderChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, originalLeashedChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newLeashHolderChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newLeashedChunk);
								}

							}.runTaskLater(plugin, 1L);

						}, delay);
					}

					@NotNull BukkitTask checkLeashLater(Entity currentLeashHolder, LivingEntity currentLeashed, long delay, boolean isMuchLater) {
						Chunk originalLeashHolderChunk = currentLeashHolder.getChunk();
						Chunk originalLeashedChunk = currentLeashed.getChunk();
						MultipleChunkTickets.incrementTicketCount(plugin, originalLeashHolderChunk);
						MultipleChunkTickets.incrementTicketCount(plugin, originalLeashedChunk);
						return SchedulerUtils.runLaterForEntitiesAndUsePossiblyUpdatedVersions(plugin, new Entity[] {currentLeashHolder, currentLeashed}, updatedEntities -> {

							Entity updatedLeashHolder = updatedEntities[0];
							LivingEntity updatedLeashed = (LivingEntity) updatedEntities[1];
							Chunk newLeashHolderChunk = updatedLeashHolder.getChunk();
							Chunk newLeashedChunk = updatedLeashed.getChunk();
							MultipleChunkTickets.incrementTicketCount(plugin, newLeashHolderChunk);
							MultipleChunkTickets.incrementTicketCount(plugin, newLeashedChunk);
							Block b1 = loadChunk(updatedLeashHolder.getLocation().getChunk());
							Block b2 = loadChunk(updatedLeashed.getLocation().getChunk());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							boolean verification = updatedLeashed.isLeashed() && updatedLeashHolder.getUniqueId().equals(updatedLeashed.getLeashHolder().getUniqueId());
							logger.infoOrWarning("Verifying leash status: " + EntityUtils.getPrintableEntityDescription(updatedLeashed) + " should be leashed to " + EntityUtils.getPrintableEntityDescription(updatedLeashHolder) + ", and this is: " + verification, !isMuchLater && (!verification || updatedLeashed.isDead() || !updatedLeashed.isValid() || updatedLeashHolder.isDead() || !updatedLeashHolder.isValid()));
							new BukkitRunnable() {

								@Override
								public void run() {
									try {
										b1.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									try {
										b2.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									MultipleChunkTickets.decrementTicketCount(plugin, originalLeashHolderChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, originalLeashedChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newLeashHolderChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newLeashedChunk);
								}

							}.runTaskLater(plugin, 1L);

						}, delay);
					}

					@NotNull Optional<BukkitTask> resetVulnerabilityLater(Entity currentEntity, long delay) {
						if (!hasAnyShouldMakeVulnerableTag(currentEntity)) {
							return Optional.empty();
						}
						Chunk originalEntityChunk = currentEntity.getChunk();
						MultipleChunkTickets.incrementTicketCount(plugin, originalEntityChunk);
						MultipleChunkTickets.incrementTicketCount(plugin, location.getChunk());
						return Optional.of(SchedulerUtils.runLaterForEntityAndUsePossiblyUpdatedVersion(plugin, currentEntity, updatedEntity -> {

							Chunk newEntityChunk = updatedEntity.getChunk();
							MultipleChunkTickets.incrementTicketCount(plugin, newEntityChunk);
							Block b1 = loadChunk(updatedEntity.getLocation().getChunk());
							Block b2 = loadChunk(location.getChunk());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							logger.infoOrWarning("As planned, making vulnerable: " + EntityUtils.getPrintableEntityDescription(updatedEntity), updatedEntity.isDead() || !updatedEntity.isValid());
							makeVulnerableAndRemoveTagIfNeeded(updatedEntity, true, logger);
							boolean isInvulnerable = updatedEntity.isInvulnerable();
							boolean hasShouldMakeVulnerableTag = hasAnyShouldMakeVulnerableTag(updatedEntity);
							logger.infoOrWarning("Instantly printing resulting invulnerability status: " + EntityUtils.getPrintableEntityDescription(updatedEntity) + " has invulnerability '" + isInvulnerable + "' (should be false unless there was another cause for invulnerability) and should-make-vulnerable tag '" + hasShouldMakeVulnerableTag + "' (should be false unless there was another temporary invulnerability ticket)", updatedEntity.isDead() || !updatedEntity.isValid());
							try {
								b1.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							try {
								b2.hashCode();
							} catch (@SuppressWarnings("unused") Exception e) {}
							new BukkitRunnable() {

								@Override
								public void run() {
									try {
										b1.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									try {
										b2.hashCode();
									} catch (@SuppressWarnings("unused") Exception e) {}
									MultipleChunkTickets.decrementTicketCount(plugin, originalEntityChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, newEntityChunk);
									MultipleChunkTickets.decrementTicketCount(plugin, location.getChunk());
								}

							}.runTaskLater(plugin, 1L);

						}, delay));
					}

				}

				// Experimental: leashed entities are included (doesn't work perfectly, the code below simply misses some cases, I don't care, it seems all reasonable cases will work (things like leashed entities being leash holders as well MIGHT not work if in the wrong entity order, etc., who cares)

				Entity topLevelEntity = entity;
				while (topLevelEntity.getVehicle() != null) {
					topLevelEntity = topLevelEntity.getVehicle();
				}

	//			/List<Pair<Entity, Long>> scheduleToTeleport = new ArrayList<>();

				//List<Runnable> taskCreators = new ArrayList<>();
				//List<Pair<Entity, Consumer<Long>>> teleportTaskCreators = new ArrayList<>();
				List<Entity> teleportTaskEntities = new ArrayList<>();
				List<Consumer<Long>> fixConnectionTaskCreators = new ArrayList<>();
				List<BiConsumer<Long, Boolean>> checkConnectionTaskCreators = new ArrayList<>();

				Set<UUID> entityUUIDsDone = new HashSet<>();
				//List<Entity> entitiesDone = new ArrayList<>();
				List<Entity> todo = new ArrayList<>();

				entityUUIDsDone.add(topLevelEntity.getUniqueId());
				todo.add(topLevelEntity);

				//teleportTaskCreators.add(new Pair<>(topLevelEntity, delay -> scheduleToTeleport.add(new Pair<>(topLevelEntity, delay))));
				teleportTaskEntities.add(topLevelEntity);

				//currentTeleportDelay += teleportDelayIncrease;
				while (!todo.isEmpty()) {
					while (!todo.isEmpty()) {
						List<Entity> newTodo = new ArrayList<>();
						for (Entity entityTodo : todo) {
							for (Entity entityTodoPassenger : entityTodo.getPassengers()) {
								if (!entityUUIDsDone.contains(entityTodoPassenger.getUniqueId())) {

									entityUUIDsDone.add(entityTodoPassenger.getUniqueId());
									newTodo.add(entityTodoPassenger);

									//scheduleToTeleport.add(new Pair<>(entityTodoPassenger, currentTeleportDelay));
									teleportTaskEntities.add(entityTodoPassenger);

									//long finalCurrentTeleportDelay = currentTeleportDelay;
									//long delayToUse = finalCurrentTeleportDelay + addBackConnectionDelay;

									//logger.info("Scheduling adding passenger later (after " + delayToUse + " ticks): passenger '" + entityTodoPassenger + "' to vehicle '" + entityTodo + "'");
									fixConnectionTaskCreators.add(delay -> {
										logger.infoOrWarning("Scheduling adding passenger later (after " + delay + " ticks): passenger " + EntityUtils.getPrintableEntityDescription(entityTodoPassenger) + " to vehicle " + EntityUtils.getPrintableEntityDescription(entityTodo), entityTodo.isDead() || !entityTodo.isValid() || entityTodoPassenger.isDead() || !entityTodoPassenger.isValid());
										addPassengerLater(entityTodo, entityTodoPassenger, delay);
									});
									checkConnectionTaskCreators.add((delay, isMuchLater) -> {
										checkPassengerLater(entityTodo, entityTodoPassenger, delay, isMuchLater);
									});
									//currentTeleportDelay += teleportDelayIncrease;
								}
							}
							//entitiesDone.add(entityTodo);
						}
						todo = newTodo;
						//currentTeleportDelay += teleportDelayIncrease;
					}
					for (Entity possibleLivingEntity : entity.getWorld().getEntities()) {
						if (possibleLivingEntity instanceof LivingEntity) {
							LivingEntity livingEntity = (LivingEntity) possibleLivingEntity;
							try {
								if (entityUUIDsDone.contains(livingEntity.getLeashHolder().getUniqueId())) {
									if (!entityUUIDsDone.contains(livingEntity.getUniqueId())) {

										entityUUIDsDone.add(livingEntity.getUniqueId());
										todo.add(livingEntity);

										//scheduleToTeleport.add(new Pair<>(livingEntity, currentTeleportDelay));
										teleportTaskEntities.add(livingEntity);

										//long finalCurrentTeleportDelay = currentTeleportDelay;
										//long delayToUse = finalCurrentTeleportDelay + addBackConnectionDelay;

										//logger.info("Scheduling adding leash later (after " + delayToUse + " ticks): leashed '" + livingEntity + "' to leash holder '" + livingEntity.getLeashHolder() + "'");
										fixConnectionTaskCreators.add(delay -> {
											logger.infoOrWarning("Scheduling adding leash later (after " + delay + " ticks): leashed " + EntityUtils.getPrintableEntityDescription(livingEntity) + " to leash holder " + EntityUtils.getPrintableEntityDescription(livingEntity.getLeashHolder()), livingEntity.isDead() || !livingEntity.isValid() || livingEntity.getLeashHolder().isDead() || !livingEntity.getLeashHolder().isValid());
											addLeashLater(livingEntity.getLeashHolder(), livingEntity, delay);
										});
										checkConnectionTaskCreators.add((delay, isMuchLater) -> {
											checkLeashLater(livingEntity.getLeashHolder(), livingEntity, delay, isMuchLater);
										});
										//currentTeleportDelay += teleportDelayIncrease;
									}
								}
							} catch (@SuppressWarnings("unused") IllegalStateException e) {}
						}
					}
					//currentTeleportDelay += teleportDelayIncrease;
				}

				if (entity instanceof Player) {
					for (Entity teleportTaskEntity : teleportTaskEntities) {
						for (EntityTeleportBlocker blocker : entityTeleportBlockers) {
							if (blocker.shouldBeBlocked((Player) entity, teleportTaskEntity)) {
								logger.infoOrWarning("The teleport of " + entityDescription + " could not be executed because of a lack of rights to teleport one of the involved entities" + (failureMessagePlayer == null ? "" : ": informing " + failureMessagePlayer.getName()), teleportTaskEntity.isDead() || !teleportTaskEntity.isValid());
								if (failureMessagePlayer != null) {
									failureMessagePlayer.sendMessage(ChatColor.RED + "The teleport could not be executed: you do not have the rights to teleport one of the involved entities.");
								}
								if (resultConsumer != null) {
									resultConsumer.accept(false);
								}
								return;
							}
						}
					}
				}

				// If it is 1, then we can just teleport normally, nothing special happens with regards to vehicles, passengers etc.
				if (teleportTaskEntities.size() > 1) {

					// If there is at least one player being teleported, we mark all entities involved as never despawning anymore
					if (teleportTaskEntities.stream().anyMatch(it -> it instanceof Player)) {
						for (Entity teleportTaskEntity : teleportTaskEntities) {
							if (teleportTaskEntity instanceof LivingEntity teleportTaskLivingEntity) {
								if ((teleportTaskLivingEntity instanceof Player)) {
									teleportTaskLivingEntity.setRemoveWhenFarAway(false);
								}
							}
						}
					}

					for (Entity teleportTaskEntity : teleportTaskEntities) {
						if (!(teleportTaskEntity instanceof Player)) {
							logger.infoOrWarning("Making non-player entity invulnerable before teleport: " + EntityUtils.getPrintableEntityDescription(teleportTaskEntity), teleportTaskEntity.isDead() || !teleportTaskEntity.isValid());
							makeInvulnerableAndAddTagIfNeeded(teleportTaskEntity, logger);
							boolean isInvulnerable = teleportTaskEntity.isInvulnerable();
							boolean hasShouldMakeVulnerableTag = hasAnyShouldMakeVulnerableTag(teleportTaskEntity);
							logger.infoOrWarning("Instantly printing resulting invulnerability status: " + EntityUtils.getPrintableEntityDescription(teleportTaskEntity) + " has invulnerability '" + isInvulnerable + "' (must be true at this moment) and should-make-vulnerable tag '" + hasShouldMakeVulnerableTag + "' (must be true at this moment)", !isInvulnerable || !hasShouldMakeVulnerableTag || teleportTaskEntity.isDead() || !teleportTaskEntity.isValid());
						}
					}

					long delay = 2;

					// Schedule teleporting all non-players
					for (Entity teleportTaskEntity : teleportTaskEntities) {
						if (!(teleportTaskEntity instanceof Player)) {
							logger.infoOrWarning("Scheduling teleporting non-player entity (after " + delay + " ticks): " + EntityUtils.getPrintableEntityDescription(teleportTaskEntity), teleportTaskEntity.isDead() || !teleportTaskEntity.isValid());
							boolean isTargetEntity = entity.equals(teleportTaskEntity);
							teleportLater(teleportTaskEntity, delay, playSound && isTargetEntity, putSmoke && isTargetEntity);
						}
					}

					delay += 2;

					// Schedule teleporting all players
					for (Entity teleportTaskEntity : teleportTaskEntities) {
						if (teleportTaskEntity instanceof Player) {
							logger.infoOrWarning("Scheduling teleporting player entity (after " + delay + " ticks): " + EntityUtils.getPrintableEntityDescription(teleportTaskEntity), teleportTaskEntity.isDead() || !teleportTaskEntity.isValid());
							boolean isTargetEntity = entity.equals(teleportTaskEntity);
							teleportLater(teleportTaskEntity, delay, playSound && isTargetEntity, putSmoke && isTargetEntity);
						}
					}

					// Schedule fixing all connections

					delay += 10;

					for (Consumer<Long> taskCreator : fixConnectionTaskCreators) {
						taskCreator.accept(delay);
						delay += 2;
					}

					delay += 10;

					for (Entity teleportTaskEntity : teleportTaskEntities) {
						checkTeleportLater(teleportTaskEntity, delay, false);
					}
					for (BiConsumer<Long, Boolean> taskCreator : checkConnectionTaskCreators) {
						taskCreator.accept(delay, false);
					}

					delay += 100;

					for (Entity teleportTaskEntity : teleportTaskEntities) {
						checkTeleportLater(teleportTaskEntity, delay, true);
					}
					for (BiConsumer<Long, Boolean> taskCreator : checkConnectionTaskCreators) {
						taskCreator.accept(delay, true);
					}

					delay += 2;

					for (Entity teleportTaskEntity : teleportTaskEntities) {
						if (!(teleportTaskEntity instanceof Player)) {
							logger.infoOrWarning("Scheduling making non-player entity vulnerable (after " + delay + " ticks): " + EntityUtils.getPrintableEntityDescription(teleportTaskEntity), teleportTaskEntity.isDead() || !teleportTaskEntity.isValid());
							resetVulnerabilityLater(teleportTaskEntity, delay);
						}
					}

					for (Entity teleportTaskEntity : teleportTaskEntities) {
						if (teleportTaskEntity.isInsideVehicle()) {
							Entity vehicle = teleportTaskEntity.getVehicle();
							if (!teleportTaskEntity.leaveVehicle()) {
								logger.warning("Failed to remove " + EntityUtils.getPrintableEntityDescription(teleportTaskEntity) + " from their vehicle " + EntityUtils.getPrintableEntityDescription(vehicle));
							}
						}
						int numberOfEntityTodoPassengers = teleportTaskEntity.getPassengers().size();
						for (int i = 0; i < numberOfEntityTodoPassengers*2; i++) {
							teleportTaskEntity.eject();
						}
						if (!teleportTaskEntity.getPassengers().isEmpty()) {
							logger.warning("Failed to remove all passengers from " + EntityUtils.getPrintableEntityDescription(teleportTaskEntity));
						}
						if (teleportTaskEntity instanceof LivingEntity) {
							if (((LivingEntity) teleportTaskEntity).isLeashed()) {
								if (!((LivingEntity) teleportTaskEntity).setLeashHolder(null)) {
									logger.warning("Failed to remove leash holder from " + EntityUtils.getPrintableEntityDescription(teleportTaskEntity));
								}
							}
						}
					}

					if (resultConsumer != null) {
						resultConsumer.accept(true);
					}
					return;

	//				for (Entity entityDone : entitiesDone) {
	//					int numberOfEntityTodoPassengers = entityDone.getPassengers().size();
	//					for (int i = 0; i < numberOfEntityTodoPassengers*2; i++) {
	//						entityDone.eject();
	//					}
	//					if (entityDone instanceof LivingEntity) {
	//						((LivingEntity) entityDone).setLeashHolder(null);
	//					}
	//				}
	//				for (Pair<Entity, Long> scheduleToTeleportPair : scheduleToTeleport) {
	//					boolean isTargetEntity = scheduleToTeleportPair.first().getUniqueId().equals(entity.getUniqueId());
	//					logger.info("Scheduling teleporting later (after " + scheduleToTeleportPair.second() + " ticks): entity '" + scheduleToTeleportPair.first() + "'");
	//					teleportLater(scheduleToTeleportPair.first(), scheduleToTeleportPair.second(), playSound && isTargetEntity, putSmoke && isTargetEntity);
	//				}
	//				return true;

				}

			}

			Location oldLocation = entity.getLocation().clone();
			// Don't play a sound or put smoke at the old location if it is too close to the new location
			boolean playSoundAtOldLocation = !oldLocation.getWorld().equals(location.getWorld()) || oldLocation.distance(location) > 14;
			boolean putSmokeAtOldLocation = !oldLocation.getWorld().equals(location.getWorld()) || oldLocation.distance(location) > 2;
			boolean playSoundBasedOnVanishing = playSound;
			boolean putSmokeBasedOnVanishing = putSmoke;
			// Disable playing sound and putting smoke if the entity is a vanished player (or alternative type of vanished: spectator, dead or with invisibility potion)
			if (entity instanceof Player) {
				Player player = (Player) entity;
				if (PlayerUtils.isVanished(player) || player.getGameMode().equals(GameMode.SPECTATOR) || player.isDead() || player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
					playSoundBasedOnVanishing = false;
					putSmokeBasedOnVanishing = false;
				}
			}
			if (playSoundBasedOnVanishing && playSoundAtOldLocation) {
				playTeleportSound(oldLocation);
			}
			if (putSmokeBasedOnVanishing && putSmokeAtOldLocation) {
				putTeleportSmoke(oldLocation);
			}
			entity.setVelocity(new Vector(0, 0, 0));
			if (entity instanceof LivingEntity) {
				entity.setFallDistance(0);
			}
			if (entity instanceof Player playerEntity && playerEntity.getWorld().getEnvironment().equals(location.getWorld().getEnvironment()) && playerEntity.getLocation().toVector().distance(location.toVector()) > (playerEntity.getClientViewDistance() + 2) * 16) {
				playerEntity.teleport/*WithoutRespawn*/(location);
			} else {
				entity.teleport(location);
			}
			if (playSoundBasedOnVanishing) {
				playTeleportSound(location);
			}
			if (putSmokeBasedOnVanishing) {
				putTeleportSmoke(location);
			}

			if (resultConsumer != null) {
				resultConsumer.accept(true);
			}
			return;

		};

		if (makeLocationSafe) {
			getSaferLocationAsync(givenLocation.clone(), newLocation -> SchedulerUtils.runOnMainThread(plugin, () -> teleportWhenLocationIsKnown.accept(newLocation)));
		} else {
			teleportWhenLocationIsKnown.accept(givenLocation.clone());
		}

	}

	public void playTeleportSound(Location location) {
		location.getWorld().playSound(location, teleportSound, teleportSoundVolume, teleportSoundPitch);
	}

	public void putTeleportSmoke(Location location) {
		location.getWorld().playEffect(location, teleportSmokeEffect, teleportSmokeEffectData);
	}

	public final Sound teleportSound = Sound.ENTITY_ENDERMAN_TELEPORT;
	public final float teleportSoundVolume = 1.8f;
	public final float teleportSoundPitch = 1f;

	public final Effect teleportSmokeEffect = Effect.SMOKE;
	public final int teleportSmokeEffectData = 4;

	/**
	 * This counts blocks that you partially can't move into, but if you are in them it doesn't cause problems (such as doors, trapdoors or carpets) as fully move-through
	 */
	public boolean isFullyMoveThroughBlockType(Material type) {
        BlockType blockType = type.asBlockType();
        if (blockType != null && blockType.is(BlockTypeTagKeys.CHAINS)) {
            return true;
        }
		//return getHeightOfBlockType(type) == 0;
		switch (type) {
		case ACACIA_BUTTON:
		case ACACIA_DOOR:
		case ACACIA_PRESSURE_PLATE:
		case ACACIA_SAPLING:
		case ACACIA_SIGN:
		case ACACIA_TRAPDOOR:
		case ACACIA_WALL_SIGN:
		case ACTIVATOR_RAIL:
		case AIR:
		case ALLIUM:
		case ATTACHED_MELON_STEM:
		case ATTACHED_PUMPKIN_STEM:
		case AZURE_BLUET:
		case BAMBOO_SAPLING:
		case BEETROOTS:
		case BIRCH_BUTTON:
		case BIRCH_DOOR:
		case BIRCH_PRESSURE_PLATE:
		case BIRCH_SAPLING:
		case BIRCH_SIGN:
		case BIRCH_TRAPDOOR:
		case BIRCH_WALL_SIGN:
		case BIRCH_WOOD:
		case BLACK_BANNER:
		case BLACK_CARPET:
		case BLACK_STAINED_GLASS_PANE:
		case BLACK_WALL_BANNER:
		case BLUE_BANNER:
		case BLUE_CARPET:
		case BLUE_ORCHID:
		case BLUE_STAINED_GLASS_PANE:
		case BLUE_WALL_BANNER:
		case BRAIN_CORAL:
		case BRAIN_CORAL_FAN:
		case BRAIN_CORAL_WALL_FAN:
		case BREWING_STAND:
		case BROWN_BANNER:
		case BROWN_CARPET:
		case BROWN_MUSHROOM:
		case BROWN_STAINED_GLASS_PANE:
		case BROWN_WALL_BANNER:
		case BUBBLE_COLUMN:
		case BUBBLE_CORAL:
		case BUBBLE_CORAL_FAN:
		case BUBBLE_CORAL_WALL_FAN:
		case CARROTS:
		case CAVE_AIR:
		// Move-through but dangerous
		//case COBWEB:
		case COMPARATOR:
		case CORNFLOWER:
		case CRIMSON_BUTTON:
		case CRIMSON_DOOR:
		case CRIMSON_FUNGUS:
		case CRIMSON_PRESSURE_PLATE:
		case CRIMSON_ROOTS:
		case CRIMSON_SIGN:
		case CRIMSON_TRAPDOOR:
		case CRIMSON_WALL_SIGN:
		case CYAN_BANNER:
		case CYAN_CARPET:
		case CYAN_STAINED_GLASS_PANE:
		case CYAN_WALL_BANNER:
		case DANDELION:
		case DARK_OAK_BUTTON:
		case DARK_OAK_DOOR:
		case DARK_OAK_PRESSURE_PLATE:
		case DARK_OAK_SAPLING:
		case DARK_OAK_SIGN:
		case DARK_OAK_TRAPDOOR:
		case DARK_OAK_WALL_SIGN:
		case DEAD_BRAIN_CORAL:
		case DEAD_BRAIN_CORAL_FAN:
		case DEAD_BRAIN_CORAL_WALL_FAN:
		case DEAD_BUBBLE_CORAL:
		case DEAD_BUBBLE_CORAL_FAN:
		case DEAD_BUBBLE_CORAL_WALL_FAN:
		case DEAD_BUSH:
		case DEAD_FIRE_CORAL:
		case DEAD_FIRE_CORAL_FAN:
		case DEAD_FIRE_CORAL_WALL_FAN:
		case DEAD_HORN_CORAL:
		case DEAD_HORN_CORAL_FAN:
		case DEAD_HORN_CORAL_WALL_FAN:
		case DEAD_TUBE_CORAL:
		case DEAD_TUBE_CORAL_FAN:
		case DEAD_TUBE_CORAL_WALL_FAN:
		case DETECTOR_RAIL:
		case END_PORTAL:
		// Tricky case
		//case END_ROD:
		case FERN:
		// Dangerous but still very move-through, similarly dangerous to be above it
		case FIRE:
		case FIRE_CORAL:
		case FIRE_CORAL_FAN:
		case FIRE_CORAL_WALL_FAN:
		case GLASS_PANE:
		case GLOW_ITEM_FRAME:
		case SHORT_GRASS:
		case GRAY_BANNER:
		case GRAY_CARPET:
		case GRAY_STAINED_GLASS_PANE:
		case GRAY_WALL_BANNER:
		case GREEN_BANNER:
		case GREEN_CARPET:
		case GREEN_STAINED_GLASS_PANE:
		case GREEN_WALL_BANNER:
		case HEAVY_WEIGHTED_PRESSURE_PLATE:
		case HORN_CORAL:
		case HORN_CORAL_FAN:
		case HORN_CORAL_WALL_FAN:
		case IRON_BARS:
		case IRON_DOOR:
		case IRON_TRAPDOOR:
		case ITEM_FRAME:
		case JUNGLE_BUTTON:
		case JUNGLE_DOOR:
		case JUNGLE_PRESSURE_PLATE:
		case JUNGLE_SAPLING:
		case JUNGLE_SIGN:
		case JUNGLE_TRAPDOOR:
		case JUNGLE_WALL_SIGN:
		case KELP_PLANT:
		case LADDER:
		case LARGE_FERN:
		// Dangerous but still very move-through, similarly dangerous to be above it
		case LAVA:
		case LEVER:
		case LIGHT_BLUE_BANNER:
		case LIGHT_BLUE_CARPET:
		case LIGHT_BLUE_STAINED_GLASS_PANE:
		case LIGHT_BLUE_WALL_BANNER:
		case LIGHT_GRAY_BANNER:
		case LIGHT_GRAY_CARPET:
		case LIGHT_GRAY_STAINED_GLASS_PANE:
		case LIGHT_GRAY_WALL_BANNER:
		case LIGHT_WEIGHTED_PRESSURE_PLATE:
		case LILAC:
		case LILY_OF_THE_VALLEY:
		// Counted as solid to prevent spawning down in the water: because it allows you to stand on the block under it, so it's effectively solid
		//case LILY_PAD:
		case LIME_BANNER:
		case LIME_CARPET:
		case LIME_STAINED_GLASS_PANE:
		case LIME_WALL_BANNER:
		case MAGENTA_BANNER:
		case MAGENTA_CARPET:
		case MAGENTA_STAINED_GLASS_PANE:
		case MAGENTA_WALL_BANNER:
		case MELON_STEM:
		case NETHER_PORTAL:
		case NETHER_SPROUTS:
		case NETHER_WART_BLOCK:
		case OAK_BUTTON:
		case OAK_DOOR:
		case OAK_PRESSURE_PLATE:
		case OAK_SAPLING:
		case OAK_SIGN:
		case OAK_TRAPDOOR:
		case OAK_WALL_SIGN:
		case ORANGE_BANNER:
		case ORANGE_CARPET:
		case ORANGE_STAINED_GLASS_PANE:
		case ORANGE_TULIP:
		case ORANGE_WALL_BANNER:
		case OXEYE_DAISY:
		case PEONY:
		case PINK_BANNER:
		case PINK_CARPET:
		case PINK_STAINED_GLASS_PANE:
		case PINK_TULIP:
		case PINK_WALL_BANNER:
		case POLISHED_BLACKSTONE_BUTTON:
		case POLISHED_BLACKSTONE_PRESSURE_PLATE:
		case POPPY:
		case POTATOES:
		case POWERED_RAIL:
		case PUMPKIN_STEM:
		case PURPLE_BANNER:
		case PURPLE_CARPET:
		case PURPLE_STAINED_GLASS_PANE:
		case PURPLE_WALL_BANNER:
		case RAIL:
		case REDSTONE_TORCH:
		case REDSTONE_WALL_TORCH:
		case REDSTONE_WIRE:
		case RED_BANNER:
		case RED_CARPET:
		case RED_MUSHROOM:
		case RED_STAINED_GLASS_PANE:
		case RED_TULIP:
		case RED_WALL_BANNER:
		case REPEATER:
		case ROSE_BUSH:
		case SCAFFOLDING:
		case SEAGRASS:
		case SNOW:
		// Dangerous but still very move-through, similarly dangerous to be above it
		case SOUL_FIRE:
		case SOUL_TORCH:
		case SOUL_WALL_TORCH:
		case SPRUCE_BUTTON:
		case SPRUCE_DOOR:
		case SPRUCE_PRESSURE_PLATE:
		case SPRUCE_SAPLING:
		case SPRUCE_SIGN:
		case SPRUCE_TRAPDOOR:
		case SPRUCE_WALL_SIGN:
		case STONE_BUTTON:
		case STONE_PRESSURE_PLATE:
		// Counted as solid here
		//case STRUCTURE_VOID:
		case SUGAR_CANE:
		case SUNFLOWER:
		// Dangerous but still very move-through, similarly dangerous to be above it
		case SWEET_BERRY_BUSH:
		case TALL_GRASS:
		case TALL_SEAGRASS:
		case TORCH:
		case TOTEM_OF_UNDYING:
		case TRIPWIRE:
		case TRIPWIRE_HOOK:
		case TUBE_CORAL:
		case TUBE_CORAL_FAN:
		case TUBE_CORAL_WALL_FAN:
		case TWISTING_VINES_PLANT:
		case VINE:
		case VOID_AIR:
		case WALL_TORCH:
		case WARPED_BUTTON:
		case WARPED_DOOR:
		case WARPED_FUNGUS:
		case WARPED_PRESSURE_PLATE:
		case WARPED_ROOTS:
		case WARPED_SIGN:
		case WARPED_TRAPDOOR:
		case WARPED_WALL_SIGN:
		case WARPED_WART_BLOCK:
		// Counted as fully move-through
		case WATER:
		case WEEPING_VINES_PLANT:
		case WHEAT_SEEDS:
		case WHITE_BANNER:
		case WHITE_CARPET:
		case WHITE_STAINED_GLASS_PANE:
		case WHITE_TULIP:
		case WHITE_WALL_BANNER:
		case WITHER_ROSE:
		case YELLOW_BANNER:
		case YELLOW_CARPET:
		case YELLOW_STAINED_GLASS_PANE:
		case YELLOW_WALL_BANNER:
			return true;
		default:
			return false;
		}
	}

	/*
	public double getHeightOfBlockType(Material type) {
		switch (type) {
		// Items
		case ACACIA_BOAT:
		case APPLE:
		case ARMOR_STAND:
		case ARROW:
		case BAKED_POTATO:
		case BAT_SPAWN_EGG:
		case BEEF:
		case BEETROOT:
		case BEETROOT_SEEDS:
		case BEETROOT_SOUP:
		case BEE_SPAWN_EGG:
		case BIRCH_BOAT:
			break;
		// Blocks
		case ACACIA_FENCE:
		case ACACIA_FENCE_GATE:
		case ANDESITE_WALL:
		case BIRCH_FENCE:
		case BIRCH_FENCE_GATE:
			return 1.5;
		case ACACIA_LEAVES:
		case ACACIA_LOG:
		case ACACIA_PLANKS:
		case ACACIA_STAIRS:
		case ACACIA_WOOD:
		case ANCIENT_DEBRIS:
		case ANDESITE:
		case ANDESITE_STAIRS:
		case ANVIL:
		case BAMBOO:
		case BARREL:
		case BARRIER:
		case BASALT:
		case BEACON:
		case BEDROCK:
		case BEEHIVE:
		case BEE_NEST:
		case BELL:
		case BIRCH_LEAVES:
		case BIRCH_LOG:
		case BIRCH_PLANKS:
			return 1;
		case ACACIA_SLAB:
		case ANDESITE_SLAB:
			return 0.5;
		case ACACIA_TRAPDOOR:
			return 0.1875;
		case ACACIA_BUTTON:
		case ACACIA_DOOR:
		case ACACIA_PRESSURE_PLATE:
		case ACACIA_SAPLING:
		case ACACIA_SIGN:
		case ACACIA_WALL_SIGN:
		case ACTIVATOR_RAIL:
		case AIR:
		case ALLIUM:
		case ATTACHED_MELON_STEM:
		case ATTACHED_PUMPKIN_STEM:
		case AZURE_BLUET:
		case BAMBOO_SAPLING:
		case BEETROOTS:
		case BIRCH_BUTTON:
		case BIRCH_DOOR:
			return 0;
		case BIRCH_PRESSURE_PLATE:
		case BIRCH_SAPLING:
		case BIRCH_SIGN:
		case BIRCH_SLAB:
		case BIRCH_STAIRS:
		case BIRCH_TRAPDOOR:
		case BIRCH_WALL_SIGN:
		case BIRCH_WOOD:
		case BLACKSTONE:
		case BLACKSTONE_SLAB:
		case BLACKSTONE_STAIRS:
		case BLACKSTONE_WALL:
		case BLACK_BANNER:
		case BLACK_BED:
		case BLACK_CARPET:
		case BLACK_CONCRETE:
		case BLACK_CONCRETE_POWDER:
		case BLACK_DYE:
		case BLACK_GLAZED_TERRACOTTA:
		case BLACK_SHULKER_BOX:
		case BLACK_STAINED_GLASS:
		case BLACK_STAINED_GLASS_PANE:
		case BLACK_TERRACOTTA:
		case BLACK_WALL_BANNER:
		case BLACK_WOOL:
		case BLAST_FURNACE:
		case BLAZE_POWDER:
		case BLAZE_ROD:
		case BLAZE_SPAWN_EGG:
		case BLUE_BANNER:
		case BLUE_BED:
		case BLUE_CARPET:
		case BLUE_CONCRETE:
		case BLUE_CONCRETE_POWDER:
		case BLUE_DYE:
		case BLUE_GLAZED_TERRACOTTA:
		case BLUE_ICE:
		case BLUE_ORCHID:
		case BLUE_SHULKER_BOX:
		case BLUE_STAINED_GLASS:
		case BLUE_STAINED_GLASS_PANE:
		case BLUE_TERRACOTTA:
		case BLUE_WALL_BANNER:
		case BLUE_WOOL:
		case BONE:
		case BONE_BLOCK:
		case BONE_MEAL:
		case BOOK:
		case BOOKSHELF:
		case BOW:
		case BOWL:
		case BRAIN_CORAL:
		case BRAIN_CORAL_BLOCK:
		case BRAIN_CORAL_FAN:
		case BRAIN_CORAL_WALL_FAN:
		case BREAD:
		case BREWING_STAND:
		case BRICK:
		case BRICKS:
		case BRICK_SLAB:
		case BRICK_STAIRS:
		case BRICK_WALL:
		case BROWN_BANNER:
		case BROWN_BED:
		case BROWN_CARPET:
		case BROWN_CONCRETE:
		case BROWN_CONCRETE_POWDER:
		case BROWN_DYE:
		case BROWN_GLAZED_TERRACOTTA:
		case BROWN_MUSHROOM:
		case BROWN_MUSHROOM_BLOCK:
		case BROWN_SHULKER_BOX:
		case BROWN_STAINED_GLASS:
		case BROWN_STAINED_GLASS_PANE:
		case BROWN_TERRACOTTA:
		case BROWN_WALL_BANNER:
		case BROWN_WOOL:
		case BUBBLE_COLUMN:
		case BUBBLE_CORAL:
		case BUBBLE_CORAL_BLOCK:
		case BUBBLE_CORAL_FAN:
		case BUBBLE_CORAL_WALL_FAN:
		case BUCKET:
		case CACTUS:
		case CAKE:
		case CAMPFIRE:
		case CARROT:
		case CARROTS:
		case CARROT_ON_A_STICK:
		case CARTOGRAPHY_TABLE:
		case CARVED_PUMPKIN:
		case CAT_SPAWN_EGG:
		case CAULDRON:
		case CAVE_AIR:
		case CAVE_SPIDER_SPAWN_EGG:
		case CHAIN:
		case CHAINMAIL_BOOTS:
		case CHAINMAIL_CHESTPLATE:
		case CHAINMAIL_HELMET:
		case CHAINMAIL_LEGGINGS:
		case CHAIN_COMMAND_BLOCK:
		case CHARCOAL:
		case CHEST:
		case CHEST_MINECART:
		case CHICKEN:
		case CHICKEN_SPAWN_EGG:
		case CHIPPED_ANVIL:
		case CHISELED_NETHER_BRICKS:
		case CHISELED_POLISHED_BLACKSTONE:
		case CHISELED_QUARTZ_BLOCK:
		case CHISELED_RED_SANDSTONE:
		case CHISELED_SANDSTONE:
		case CHISELED_STONE_BRICKS:
		case CHORUS_FLOWER:
		case CHORUS_FRUIT:
		case CHORUS_PLANT:
		case CLAY:
		case CLAY_BALL:
		case CLOCK:
		case COAL:
		case COAL_BLOCK:
		case COAL_ORE:
		case COARSE_DIRT:
		case COBBLESTONE:
		case COBBLESTONE_SLAB:
		case COBBLESTONE_STAIRS:
		case COBBLESTONE_WALL:
		case COBWEB:
		case COCOA:
		case COCOA_BEANS:
		case COD:
		case COD_BUCKET:
		case COD_SPAWN_EGG:
		case COMMAND_BLOCK:
		case COMMAND_BLOCK_MINECART:
		case COMPARATOR:
		case COMPASS:
		case COMPOSTER:
		case CONDUIT:
		case COOKED_BEEF:
		case COOKED_CHICKEN:
		case COOKED_COD:
		case COOKED_MUTTON:
		case COOKED_PORKCHOP:
		case COOKED_RABBIT:
		case COOKED_SALMON:
		case COOKIE:
		case CORNFLOWER:
		case COW_SPAWN_EGG:
		case CRACKED_NETHER_BRICKS:
		case CRACKED_POLISHED_BLACKSTONE_BRICKS:
		case CRACKED_STONE_BRICKS:
		case CRAFTING_TABLE:
		case CREEPER_BANNER_PATTERN:
		case CREEPER_HEAD:
		case CREEPER_SPAWN_EGG:
		case CREEPER_WALL_HEAD:
		case CRIMSON_BUTTON:
		case CRIMSON_DOOR:
		case CRIMSON_FENCE:
		case CRIMSON_FENCE_GATE:
		case CRIMSON_FUNGUS:
		case CRIMSON_HYPHAE:
		case CRIMSON_NYLIUM:
		case CRIMSON_PLANKS:
		case CRIMSON_PRESSURE_PLATE:
		case CRIMSON_ROOTS:
		case CRIMSON_SIGN:
		case CRIMSON_SLAB:
		case CRIMSON_STAIRS:
		case CRIMSON_STEM:
		case CRIMSON_TRAPDOOR:
		case CRIMSON_WALL_SIGN:
		case CROSSBOW:
		case CRYING_OBSIDIAN:
		case CUT_RED_SANDSTONE:
		case CUT_RED_SANDSTONE_SLAB:
		case CUT_SANDSTONE:
		case CUT_SANDSTONE_SLAB:
		case CYAN_BANNER:
		case CYAN_BED:
		case CYAN_CARPET:
		case CYAN_CONCRETE:
		case CYAN_CONCRETE_POWDER:
		case CYAN_DYE:
		case CYAN_GLAZED_TERRACOTTA:
		case CYAN_SHULKER_BOX:
		case CYAN_STAINED_GLASS:
		case CYAN_STAINED_GLASS_PANE:
		case CYAN_TERRACOTTA:
		case CYAN_WALL_BANNER:
		case CYAN_WOOL:
		case DAMAGED_ANVIL:
		case DANDELION:
		case DARK_OAK_BOAT:
		case DARK_OAK_BUTTON:
		case DARK_OAK_DOOR:
		case DARK_OAK_FENCE:
		case DARK_OAK_FENCE_GATE:
		case DARK_OAK_LEAVES:
		case DARK_OAK_LOG:
		case DARK_OAK_PLANKS:
		case DARK_OAK_PRESSURE_PLATE:
		case DARK_OAK_SAPLING:
		case DARK_OAK_SIGN:
		case DARK_OAK_SLAB:
		case DARK_OAK_STAIRS:
		case DARK_OAK_TRAPDOOR:
		case DARK_OAK_WALL_SIGN:
		case DARK_OAK_WOOD:
		case DARK_PRISMARINE:
		case DARK_PRISMARINE_SLAB:
		case DARK_PRISMARINE_STAIRS:
		case DAYLIGHT_DETECTOR:
		case DEAD_BRAIN_CORAL:
		case DEAD_BRAIN_CORAL_BLOCK:
		case DEAD_BRAIN_CORAL_FAN:
		case DEAD_BRAIN_CORAL_WALL_FAN:
		case DEAD_BUBBLE_CORAL:
		case DEAD_BUBBLE_CORAL_BLOCK:
		case DEAD_BUBBLE_CORAL_FAN:
		case DEAD_BUBBLE_CORAL_WALL_FAN:
		case DEAD_BUSH:
		case DEAD_FIRE_CORAL:
		case DEAD_FIRE_CORAL_BLOCK:
		case DEAD_FIRE_CORAL_FAN:
		case DEAD_FIRE_CORAL_WALL_FAN:
		case DEAD_HORN_CORAL:
		case DEAD_HORN_CORAL_BLOCK:
		case DEAD_HORN_CORAL_FAN:
		case DEAD_HORN_CORAL_WALL_FAN:
		case DEAD_TUBE_CORAL:
		case DEAD_TUBE_CORAL_BLOCK:
		case DEAD_TUBE_CORAL_FAN:
		case DEAD_TUBE_CORAL_WALL_FAN:
		case DEBUG_STICK:
		case DETECTOR_RAIL:
		case DIAMOND:
		case DIAMOND_AXE:
		case DIAMOND_BLOCK:
		case DIAMOND_BOOTS:
		case DIAMOND_CHESTPLATE:
		case DIAMOND_HELMET:
		case DIAMOND_HOE:
		case DIAMOND_HORSE_ARMOR:
		case DIAMOND_LEGGINGS:
		case DIAMOND_ORE:
		case DIAMOND_PICKAXE:
		case DIAMOND_SHOVEL:
		case DIAMOND_SWORD:
		case DIORITE:
		case DIORITE_SLAB:
		case DIORITE_STAIRS:
		case DIORITE_WALL:
		case DIRT:
		case DISPENSER:
		case DOLPHIN_SPAWN_EGG:
		case DONKEY_SPAWN_EGG:
		case DRAGON_BREATH:
		case DRAGON_EGG:
		case DRAGON_HEAD:
		case DRAGON_WALL_HEAD:
		case DRIED_KELP:
		case DRIED_KELP_BLOCK:
		case DROPPER:
		case DROWNED_SPAWN_EGG:
		case EGG:
		case ELDER_GUARDIAN_SPAWN_EGG:
		case ELYTRA:
		case EMERALD:
		case EMERALD_BLOCK:
		case EMERALD_ORE:
		case ENCHANTED_BOOK:
		case ENCHANTED_GOLDEN_APPLE:
		case ENCHANTING_TABLE:
		case ENDERMAN_SPAWN_EGG:
		case ENDERMITE_SPAWN_EGG:
		case ENDER_CHEST:
		case ENDER_EYE:
		case ENDER_PEARL:
		case END_CRYSTAL:
		case END_GATEWAY:
		case END_PORTAL:
		case END_PORTAL_FRAME:
		case END_ROD:
		case END_STONE:
		case END_STONE_BRICKS:
		case END_STONE_BRICK_SLAB:
		case END_STONE_BRICK_STAIRS:
		case END_STONE_BRICK_WALL:
		case EVOKER_SPAWN_EGG:
		case EXPERIENCE_BOTTLE:
		case FARMLAND:
		case FEATHER:
		case FERMENTED_SPIDER_EYE:
		case FERN:
		case FILLED_MAP:
		case FIRE:
		case FIREWORK_ROCKET:
		case FIREWORK_STAR:
		case FIRE_CHARGE:
		case FIRE_CORAL:
		case FIRE_CORAL_BLOCK:
		case FIRE_CORAL_FAN:
		case FIRE_CORAL_WALL_FAN:
		case FISHING_ROD:
		case FLETCHING_TABLE:
		case FLINT:
		case FLINT_AND_STEEL:
		case FLOWER_BANNER_PATTERN:
		case FLOWER_POT:
		case FOX_SPAWN_EGG:
		case FROSTED_ICE:
		case FURNACE:
		case FURNACE_MINECART:
		case GHAST_SPAWN_EGG:
		case GHAST_TEAR:
		case GILDED_BLACKSTONE:
		case GLASS:
		case GLASS_BOTTLE:
		case GLASS_PANE:
		case GLISTERING_MELON_SLICE:
		case GLOBE_BANNER_PATTERN:
		case GLOWSTONE:
		case GLOWSTONE_DUST:
		case GOLDEN_APPLE:
		case GOLDEN_AXE:
		case GOLDEN_BOOTS:
		case GOLDEN_CARROT:
		case GOLDEN_CHESTPLATE:
		case GOLDEN_HELMET:
		case GOLDEN_HOE:
		case GOLDEN_HORSE_ARMOR:
		case GOLDEN_LEGGINGS:
		case GOLDEN_PICKAXE:
		case GOLDEN_SHOVEL:
		case GOLDEN_SWORD:
		case GOLD_BLOCK:
		case GOLD_INGOT:
		case GOLD_NUGGET:
		case GOLD_ORE:
		case GRANITE:
		case GRANITE_SLAB:
		case GRANITE_STAIRS:
		case GRANITE_WALL:
		case GRASS:
		case GRASS_BLOCK:
		case GRASS_PATH:
		case GRAVEL:
		case GRAY_BANNER:
		case GRAY_BED:
		case GRAY_CARPET:
		case GRAY_CONCRETE:
		case GRAY_CONCRETE_POWDER:
		case GRAY_DYE:
		case GRAY_GLAZED_TERRACOTTA:
		case GRAY_SHULKER_BOX:
		case GRAY_STAINED_GLASS:
		case GRAY_STAINED_GLASS_PANE:
		case GRAY_TERRACOTTA:
		case GRAY_WALL_BANNER:
		case GRAY_WOOL:
		case GREEN_BANNER:
		case GREEN_BED:
		case GREEN_CARPET:
		case GREEN_CONCRETE:
		case GREEN_CONCRETE_POWDER:
		case GREEN_DYE:
		case GREEN_GLAZED_TERRACOTTA:
		case GREEN_SHULKER_BOX:
		case GREEN_STAINED_GLASS:
		case GREEN_STAINED_GLASS_PANE:
		case GREEN_TERRACOTTA:
		case GREEN_WALL_BANNER:
		case GREEN_WOOL:
		case GRINDSTONE:
		case GUARDIAN_SPAWN_EGG:
		case GUNPOWDER:
		case HAY_BLOCK:
		case HEART_OF_THE_SEA:
		case HEAVY_WEIGHTED_PRESSURE_PLATE:
		case HOGLIN_SPAWN_EGG:
		case HONEYCOMB:
		case HONEYCOMB_BLOCK:
		case HONEY_BLOCK:
		case HONEY_BOTTLE:
		case HOPPER:
		case HOPPER_MINECART:
		case HORN_CORAL:
		case HORN_CORAL_BLOCK:
		case HORN_CORAL_FAN:
		case HORN_CORAL_WALL_FAN:
		case HORSE_SPAWN_EGG:
		case HUSK_SPAWN_EGG:
		case ICE:
		case INFESTED_CHISELED_STONE_BRICKS:
		case INFESTED_COBBLESTONE:
		case INFESTED_CRACKED_STONE_BRICKS:
		case INFESTED_MOSSY_STONE_BRICKS:
		case INFESTED_STONE:
		case INFESTED_STONE_BRICKS:
		case INK_SAC:
		case IRON_AXE:
		case IRON_BARS:
		case IRON_BLOCK:
		case IRON_BOOTS:
		case IRON_CHESTPLATE:
		case IRON_DOOR:
		case IRON_HELMET:
		case IRON_HOE:
		case IRON_HORSE_ARMOR:
		case IRON_INGOT:
		case IRON_LEGGINGS:
		case IRON_NUGGET:
		case IRON_ORE:
		case IRON_PICKAXE:
		case IRON_SHOVEL:
		case IRON_SWORD:
		case IRON_TRAPDOOR:
		case ITEM_FRAME:
		case JACK_O_LANTERN:
		case JIGSAW:
		case JUKEBOX:
		case JUNGLE_BOAT:
		case JUNGLE_BUTTON:
		case JUNGLE_DOOR:
		case JUNGLE_FENCE:
		case JUNGLE_FENCE_GATE:
		case JUNGLE_LEAVES:
		case JUNGLE_LOG:
		case JUNGLE_PLANKS:
		case JUNGLE_PRESSURE_PLATE:
		case JUNGLE_SAPLING:
		case JUNGLE_SIGN:
		case JUNGLE_SLAB:
		case JUNGLE_STAIRS:
		case JUNGLE_TRAPDOOR:
		case JUNGLE_WALL_SIGN:
		case JUNGLE_WOOD:
		case KELP:
		case KELP_PLANT:
		case KNOWLEDGE_BOOK:
		case LADDER:
		case LANTERN:
		case LAPIS_BLOCK:
		case LAPIS_LAZULI:
		case LAPIS_ORE:
		case LARGE_FERN:
		case LAVA:
		case LAVA_BUCKET:
		case LEAD:
		case LEATHER:
		case LEATHER_BOOTS:
		case LEATHER_CHESTPLATE:
		case LEATHER_HELMET:
		case LEATHER_HORSE_ARMOR:
		case LEATHER_LEGGINGS:
		case LECTERN:
		case LEVER:
		case LIGHT_BLUE_BANNER:
		case LIGHT_BLUE_BED:
		case LIGHT_BLUE_CARPET:
		case LIGHT_BLUE_CONCRETE:
		case LIGHT_BLUE_CONCRETE_POWDER:
		case LIGHT_BLUE_DYE:
		case LIGHT_BLUE_GLAZED_TERRACOTTA:
		case LIGHT_BLUE_SHULKER_BOX:
		case LIGHT_BLUE_STAINED_GLASS:
		case LIGHT_BLUE_STAINED_GLASS_PANE:
		case LIGHT_BLUE_TERRACOTTA:
		case LIGHT_BLUE_WALL_BANNER:
		case LIGHT_BLUE_WOOL:
		case LIGHT_GRAY_BANNER:
		case LIGHT_GRAY_BED:
		case LIGHT_GRAY_CARPET:
		case LIGHT_GRAY_CONCRETE:
		case LIGHT_GRAY_CONCRETE_POWDER:
		case LIGHT_GRAY_DYE:
		case LIGHT_GRAY_GLAZED_TERRACOTTA:
		case LIGHT_GRAY_SHULKER_BOX:
		case LIGHT_GRAY_STAINED_GLASS:
		case LIGHT_GRAY_STAINED_GLASS_PANE:
		case LIGHT_GRAY_TERRACOTTA:
		case LIGHT_GRAY_WALL_BANNER:
		case LIGHT_GRAY_WOOL:
		case LIGHT_WEIGHTED_PRESSURE_PLATE:
		case LILAC:
		case LILY_OF_THE_VALLEY:
		case LILY_PAD:
		case LIME_BANNER:
		case LIME_BED:
		case LIME_CARPET:
		case LIME_CONCRETE:
		case LIME_CONCRETE_POWDER:
		case LIME_DYE:
		case LIME_GLAZED_TERRACOTTA:
		case LIME_SHULKER_BOX:
		case LIME_STAINED_GLASS:
		case LIME_STAINED_GLASS_PANE:
		case LIME_TERRACOTTA:
		case LIME_WALL_BANNER:
		case LIME_WOOL:
		case LINGERING_POTION:
		case LLAMA_SPAWN_EGG:
		case LODESTONE:
		case LOOM:
		case MAGENTA_BANNER:
		case MAGENTA_BED:
		case MAGENTA_CARPET:
		case MAGENTA_CONCRETE:
		case MAGENTA_CONCRETE_POWDER:
		case MAGENTA_DYE:
		case MAGENTA_GLAZED_TERRACOTTA:
		case MAGENTA_SHULKER_BOX:
		case MAGENTA_STAINED_GLASS:
		case MAGENTA_STAINED_GLASS_PANE:
		case MAGENTA_TERRACOTTA:
		case MAGENTA_WALL_BANNER:
		case MAGENTA_WOOL:
		case MAGMA_BLOCK:
		case MAGMA_CREAM:
		case MAGMA_CUBE_SPAWN_EGG:
		case MAP:
		case MELON:
		case MELON_SEEDS:
		case MELON_SLICE:
		case MELON_STEM:
		case MILK_BUCKET:
		case MINECART:
		case MOJANG_BANNER_PATTERN:
		case MOOSHROOM_SPAWN_EGG:
		case MOSSY_COBBLESTONE:
		case MOSSY_COBBLESTONE_SLAB:
		case MOSSY_COBBLESTONE_STAIRS:
		case MOSSY_COBBLESTONE_WALL:
		case MOSSY_STONE_BRICKS:
		case MOSSY_STONE_BRICK_SLAB:
		case MOSSY_STONE_BRICK_STAIRS:
		case MOSSY_STONE_BRICK_WALL:
		case MOVING_PISTON:
		case MULE_SPAWN_EGG:
		case MUSHROOM_STEM:
		case MUSHROOM_STEW:
		case MUSIC_DISC_11:
		case MUSIC_DISC_13:
		case MUSIC_DISC_BLOCKS:
		case MUSIC_DISC_CAT:
		case MUSIC_DISC_CHIRP:
		case MUSIC_DISC_FAR:
		case MUSIC_DISC_MALL:
		case MUSIC_DISC_MELLOHI:
		case MUSIC_DISC_PIGSTEP:
		case MUSIC_DISC_STAL:
		case MUSIC_DISC_STRAD:
		case MUSIC_DISC_WAIT:
		case MUSIC_DISC_WARD:
		case MUTTON:
		case MYCELIUM:
		case NAME_TAG:
		case NAUTILUS_SHELL:
		case NETHERITE_AXE:
		case NETHERITE_BLOCK:
		case NETHERITE_BOOTS:
		case NETHERITE_CHESTPLATE:
		case NETHERITE_HELMET:
		case NETHERITE_HOE:
		case NETHERITE_INGOT:
		case NETHERITE_LEGGINGS:
		case NETHERITE_PICKAXE:
		case NETHERITE_SCRAP:
		case NETHERITE_SHOVEL:
		case NETHERITE_SWORD:
		case NETHERRACK:
		case NETHER_BRICK:
		case NETHER_BRICKS:
		case NETHER_BRICK_FENCE:
		case NETHER_BRICK_SLAB:
		case NETHER_BRICK_STAIRS:
		case NETHER_BRICK_WALL:
		case NETHER_GOLD_ORE:
		case NETHER_PORTAL:
		case NETHER_QUARTZ_ORE:
		case NETHER_SPROUTS:
		case NETHER_STAR:
		case NETHER_WART:
		case NETHER_WART_BLOCK:
		case NOTE_BLOCK:
		case OAK_BOAT:
		case OAK_BUTTON:
		case OAK_DOOR:
		case OAK_FENCE:
		case OAK_FENCE_GATE:
		case OAK_LEAVES:
		case OAK_LOG:
		case OAK_PLANKS:
		case OAK_PRESSURE_PLATE:
		case OAK_SAPLING:
		case OAK_SIGN:
		case OAK_SLAB:
		case OAK_STAIRS:
		case OAK_TRAPDOOR:
		case OAK_WALL_SIGN:
		case OAK_WOOD:
		case OBSERVER:
		case OBSIDIAN:
		case OCELOT_SPAWN_EGG:
		case ORANGE_BANNER:
		case ORANGE_BED:
		case ORANGE_CARPET:
		case ORANGE_CONCRETE:
		case ORANGE_CONCRETE_POWDER:
		case ORANGE_DYE:
		case ORANGE_GLAZED_TERRACOTTA:
		case ORANGE_SHULKER_BOX:
		case ORANGE_STAINED_GLASS:
		case ORANGE_STAINED_GLASS_PANE:
		case ORANGE_TERRACOTTA:
		case ORANGE_TULIP:
		case ORANGE_WALL_BANNER:
		case ORANGE_WOOL:
		case OXEYE_DAISY:
		case PACKED_ICE:
		case PAINTING:
		case PANDA_SPAWN_EGG:
		case PAPER:
		case PARROT_SPAWN_EGG:
		case PEONY:
		case PETRIFIED_OAK_SLAB:
		case PHANTOM_MEMBRANE:
		case PHANTOM_SPAWN_EGG:
		case PIGLIN_BANNER_PATTERN:
		case PIGLIN_SPAWN_EGG:
		case PIG_SPAWN_EGG:
		case PILLAGER_SPAWN_EGG:
		case PINK_BANNER:
		case PINK_BED:
		case PINK_CARPET:
		case PINK_CONCRETE:
		case PINK_CONCRETE_POWDER:
		case PINK_DYE:
		case PINK_GLAZED_TERRACOTTA:
		case PINK_SHULKER_BOX:
		case PINK_STAINED_GLASS:
		case PINK_STAINED_GLASS_PANE:
		case PINK_TERRACOTTA:
		case PINK_TULIP:
		case PINK_WALL_BANNER:
		case PINK_WOOL:
		case PISTON:
		case PISTON_HEAD:
		case PLAYER_HEAD:
		case PLAYER_WALL_HEAD:
		case PODZOL:
		case POISONOUS_POTATO:
		case POLAR_BEAR_SPAWN_EGG:
		case POLISHED_ANDESITE:
		case POLISHED_ANDESITE_SLAB:
		case POLISHED_ANDESITE_STAIRS:
		case POLISHED_BASALT:
		case POLISHED_BLACKSTONE:
		case POLISHED_BLACKSTONE_BRICKS:
		case POLISHED_BLACKSTONE_BRICK_SLAB:
		case POLISHED_BLACKSTONE_BRICK_STAIRS:
		case POLISHED_BLACKSTONE_BRICK_WALL:
		case POLISHED_BLACKSTONE_BUTTON:
		case POLISHED_BLACKSTONE_PRESSURE_PLATE:
		case POLISHED_BLACKSTONE_SLAB:
		case POLISHED_BLACKSTONE_STAIRS:
		case POLISHED_BLACKSTONE_WALL:
		case POLISHED_DIORITE:
		case POLISHED_DIORITE_SLAB:
		case POLISHED_DIORITE_STAIRS:
		case POLISHED_GRANITE:
		case POLISHED_GRANITE_SLAB:
		case POLISHED_GRANITE_STAIRS:
		case POPPED_CHORUS_FRUIT:
		case POPPY:
		case PORKCHOP:
		case POTATO:
		case POTATOES:
		case POTION:
		case POTTED_ACACIA_SAPLING:
		case POTTED_ALLIUM:
		case POTTED_AZURE_BLUET:
		case POTTED_BAMBOO:
		case POTTED_BIRCH_SAPLING:
		case POTTED_BLUE_ORCHID:
		case POTTED_BROWN_MUSHROOM:
		case POTTED_CACTUS:
		case POTTED_CORNFLOWER:
		case POTTED_CRIMSON_FUNGUS:
		case POTTED_CRIMSON_ROOTS:
		case POTTED_DANDELION:
		case POTTED_DARK_OAK_SAPLING:
		case POTTED_DEAD_BUSH:
		case POTTED_FERN:
		case POTTED_JUNGLE_SAPLING:
		case POTTED_LILY_OF_THE_VALLEY:
		case POTTED_OAK_SAPLING:
		case POTTED_ORANGE_TULIP:
		case POTTED_OXEYE_DAISY:
		case POTTED_PINK_TULIP:
		case POTTED_POPPY:
		case POTTED_RED_MUSHROOM:
		case POTTED_RED_TULIP:
		case POTTED_SPRUCE_SAPLING:
		case POTTED_WARPED_FUNGUS:
		case POTTED_WARPED_ROOTS:
		case POTTED_WHITE_TULIP:
		case POTTED_WITHER_ROSE:
		case POWERED_RAIL:
		case PRISMARINE:
		case PRISMARINE_BRICKS:
		case PRISMARINE_BRICK_SLAB:
		case PRISMARINE_BRICK_STAIRS:
		case PRISMARINE_CRYSTALS:
		case PRISMARINE_SHARD:
		case PRISMARINE_SLAB:
		case PRISMARINE_STAIRS:
		case PRISMARINE_WALL:
		case PUFFERFISH:
		case PUFFERFISH_BUCKET:
		case PUFFERFISH_SPAWN_EGG:
		case PUMPKIN:
		case PUMPKIN_PIE:
		case PUMPKIN_SEEDS:
		case PUMPKIN_STEM:
		case PURPLE_BANNER:
		case PURPLE_BED:
		case PURPLE_CARPET:
		case PURPLE_CONCRETE:
		case PURPLE_CONCRETE_POWDER:
		case PURPLE_DYE:
		case PURPLE_GLAZED_TERRACOTTA:
		case PURPLE_SHULKER_BOX:
		case PURPLE_STAINED_GLASS:
		case PURPLE_STAINED_GLASS_PANE:
		case PURPLE_TERRACOTTA:
		case PURPLE_WALL_BANNER:
		case PURPLE_WOOL:
		case PURPUR_BLOCK:
		case PURPUR_PILLAR:
		case PURPUR_SLAB:
		case PURPUR_STAIRS:
		case QUARTZ:
		case QUARTZ_BLOCK:
		case QUARTZ_BRICKS:
		case QUARTZ_PILLAR:
		case QUARTZ_SLAB:
		case QUARTZ_STAIRS:
		case RABBIT:
		case RABBIT_FOOT:
		case RABBIT_HIDE:
		case RABBIT_SPAWN_EGG:
		case RABBIT_STEW:
		case RAIL:
		case RAVAGER_SPAWN_EGG:
		case REDSTONE:
		case REDSTONE_BLOCK:
		case REDSTONE_LAMP:
		case REDSTONE_ORE:
		case REDSTONE_TORCH:
		case REDSTONE_WALL_TORCH:
		case REDSTONE_WIRE:
		case RED_BANNER:
		case RED_BED:
		case RED_CARPET:
		case RED_CONCRETE:
		case RED_CONCRETE_POWDER:
		case RED_DYE:
		case RED_GLAZED_TERRACOTTA:
		case RED_MUSHROOM:
		case RED_MUSHROOM_BLOCK:
		case RED_NETHER_BRICKS:
		case RED_NETHER_BRICK_SLAB:
		case RED_NETHER_BRICK_STAIRS:
		case RED_NETHER_BRICK_WALL:
		case RED_SAND:
		case RED_SANDSTONE:
		case RED_SANDSTONE_SLAB:
		case RED_SANDSTONE_STAIRS:
		case RED_SANDSTONE_WALL:
		case RED_SHULKER_BOX:
		case RED_STAINED_GLASS:
		case RED_STAINED_GLASS_PANE:
		case RED_TERRACOTTA:
		case RED_TULIP:
		case RED_WALL_BANNER:
		case RED_WOOL:
		case REPEATER:
		case REPEATING_COMMAND_BLOCK:
		case RESPAWN_ANCHOR:
		case ROSE_BUSH:
		case ROTTEN_FLESH:
		case SADDLE:
		case SALMON:
		case SALMON_BUCKET:
		case SALMON_SPAWN_EGG:
		case SAND:
		case SANDSTONE:
		case SANDSTONE_SLAB:
		case SANDSTONE_STAIRS:
		case SANDSTONE_WALL:
		case SCAFFOLDING:
		case SCUTE:
		case SEAGRASS:
		case SEA_LANTERN:
		case SEA_PICKLE:
		case SHEARS:
		case SHEEP_SPAWN_EGG:
		case SHIELD:
		case SHROOMLIGHT:
		case SHULKER_BOX:
		case SHULKER_SHELL:
		case SHULKER_SPAWN_EGG:
		case SILVERFISH_SPAWN_EGG:
		case SKELETON_HORSE_SPAWN_EGG:
		case SKELETON_SKULL:
		case SKELETON_SPAWN_EGG:
		case SKELETON_WALL_SKULL:
		case SKULL_BANNER_PATTERN:
		case SLIME_BALL:
		case SLIME_BLOCK:
		case SLIME_SPAWN_EGG:
		case SMITHING_TABLE:
		case SMOKER:
		case SMOOTH_QUARTZ:
		case SMOOTH_QUARTZ_SLAB:
		case SMOOTH_QUARTZ_STAIRS:
		case SMOOTH_RED_SANDSTONE:
		case SMOOTH_RED_SANDSTONE_SLAB:
		case SMOOTH_RED_SANDSTONE_STAIRS:
		case SMOOTH_SANDSTONE:
		case SMOOTH_SANDSTONE_SLAB:
		case SMOOTH_SANDSTONE_STAIRS:
		case SMOOTH_STONE:
		case SMOOTH_STONE_SLAB:
		case SNOW:
		case SNOWBALL:
		case SNOW_BLOCK:
		case SOUL_CAMPFIRE:
		case SOUL_FIRE:
		case SOUL_LANTERN:
		case SOUL_SAND:
		case SOUL_SOIL:
		case SOUL_TORCH:
		case SOUL_WALL_TORCH:
		case SPAWNER:
		case SPECTRAL_ARROW:
		case SPIDER_EYE:
		case SPIDER_SPAWN_EGG:
		case SPLASH_POTION:
		case SPONGE:
		case SPRUCE_BOAT:
		case SPRUCE_BUTTON:
		case SPRUCE_DOOR:
		case SPRUCE_FENCE:
		case SPRUCE_FENCE_GATE:
		case SPRUCE_LEAVES:
		case SPRUCE_LOG:
		case SPRUCE_PLANKS:
		case SPRUCE_PRESSURE_PLATE:
		case SPRUCE_SAPLING:
		case SPRUCE_SIGN:
		case SPRUCE_SLAB:
		case SPRUCE_STAIRS:
		case SPRUCE_TRAPDOOR:
		case SPRUCE_WALL_SIGN:
		case SPRUCE_WOOD:
		case SQUID_SPAWN_EGG:
		case STICK:
		case STICKY_PISTON:
		case STONE:
		case STONECUTTER:
		case STONE_AXE:
		case STONE_BRICKS:
		case STONE_BRICK_SLAB:
		case STONE_BRICK_STAIRS:
		case STONE_BRICK_WALL:
		case STONE_BUTTON:
		case STONE_HOE:
		case STONE_PICKAXE:
		case STONE_PRESSURE_PLATE:
		case STONE_SHOVEL:
		case STONE_SLAB:
		case STONE_STAIRS:
		case STONE_SWORD:
		case STRAY_SPAWN_EGG:
		case STRIDER_SPAWN_EGG:
		case STRING:
		case STRIPPED_ACACIA_LOG:
		case STRIPPED_ACACIA_WOOD:
		case STRIPPED_BIRCH_LOG:
		case STRIPPED_BIRCH_WOOD:
		case STRIPPED_CRIMSON_HYPHAE:
		case STRIPPED_CRIMSON_STEM:
		case STRIPPED_DARK_OAK_LOG:
		case STRIPPED_DARK_OAK_WOOD:
		case STRIPPED_JUNGLE_LOG:
		case STRIPPED_JUNGLE_WOOD:
		case STRIPPED_OAK_LOG:
		case STRIPPED_OAK_WOOD:
		case STRIPPED_SPRUCE_LOG:
		case STRIPPED_SPRUCE_WOOD:
		case STRIPPED_WARPED_HYPHAE:
		case STRIPPED_WARPED_STEM:
		case STRUCTURE_BLOCK:
		case STRUCTURE_VOID:
		case SUGAR:
		case SUGAR_CANE:
		case SUNFLOWER:
		case SUSPICIOUS_STEW:
		case SWEET_BERRIES:
		case SWEET_BERRY_BUSH:
		case TALL_GRASS:
		case TALL_SEAGRASS:
		case TARGET:
		case TERRACOTTA:
		case TIPPED_ARROW:
		case TNT:
		case TNT_MINECART:
		case TORCH:
		case TOTEM_OF_UNDYING:
		case TRADER_LLAMA_SPAWN_EGG:
		case TRAPPED_CHEST:
		case TRIDENT:
		case TRIPWIRE:
		case TRIPWIRE_HOOK:
		case TROPICAL_FISH:
		case TROPICAL_FISH_BUCKET:
		case TROPICAL_FISH_SPAWN_EGG:
		case TUBE_CORAL:
		case TUBE_CORAL_BLOCK:
		case TUBE_CORAL_FAN:
		case TUBE_CORAL_WALL_FAN:
		case TURTLE_EGG:
		case TURTLE_HELMET:
		case TURTLE_SPAWN_EGG:
		case TWISTING_VINES:
		case TWISTING_VINES_PLANT:
		case VEX_SPAWN_EGG:
		case VILLAGER_SPAWN_EGG:
		case VINDICATOR_SPAWN_EGG:
		case VINE:
		case VOID_AIR:
		case WALL_TORCH:
		case WANDERING_TRADER_SPAWN_EGG:
		case WARPED_BUTTON:
		case WARPED_DOOR:
		case WARPED_FENCE:
		case WARPED_FENCE_GATE:
		case WARPED_FUNGUS:
		case WARPED_FUNGUS_ON_A_STICK:
		case WARPED_HYPHAE:
		case WARPED_NYLIUM:
		case WARPED_PLANKS:
		case WARPED_PRESSURE_PLATE:
		case WARPED_ROOTS:
		case WARPED_SIGN:
		case WARPED_SLAB:
		case WARPED_STAIRS:
		case WARPED_STEM:
		case WARPED_TRAPDOOR:
		case WARPED_WALL_SIGN:
		case WARPED_WART_BLOCK:
		case WATER:
		case WATER_BUCKET:
		case WEEPING_VINES:
		case WEEPING_VINES_PLANT:
		case WET_SPONGE:
		case WHEAT:
		case WHEAT_SEEDS:
		case WHITE_BANNER:
		case WHITE_BED:
		case WHITE_CARPET:
		case WHITE_CONCRETE:
		case WHITE_CONCRETE_POWDER:
		case WHITE_DYE:
		case WHITE_GLAZED_TERRACOTTA:
		case WHITE_SHULKER_BOX:
		case WHITE_STAINED_GLASS:
		case WHITE_STAINED_GLASS_PANE:
		case WHITE_TERRACOTTA:
		case WHITE_TULIP:
		case WHITE_WALL_BANNER:
		case WHITE_WOOL:
		case WITCH_SPAWN_EGG:
		case WITHER_ROSE:
		case WITHER_SKELETON_SKULL:
		case WITHER_SKELETON_SPAWN_EGG:
		case WITHER_SKELETON_WALL_SKULL:
		case WOLF_SPAWN_EGG:
		case WOODEN_AXE:
		case WOODEN_HOE:
		case WOODEN_PICKAXE:
		case WOODEN_SHOVEL:
		case WOODEN_SWORD:
		case WRITABLE_BOOK:
		case WRITTEN_BOOK:
		case YELLOW_BANNER:
		case YELLOW_BED:
		case YELLOW_CARPET:
		case YELLOW_CONCRETE:
		case YELLOW_CONCRETE_POWDER:
		case YELLOW_DYE:
		case YELLOW_GLAZED_TERRACOTTA:
		case YELLOW_SHULKER_BOX:
		case YELLOW_STAINED_GLASS:
		case YELLOW_STAINED_GLASS_PANE:
		case YELLOW_TERRACOTTA:
		case YELLOW_WALL_BANNER:
		case YELLOW_WOOL:
		case ZOGLIN_SPAWN_EGG:
		case ZOMBIE_HEAD:
		case ZOMBIE_HORSE_SPAWN_EGG:
		case ZOMBIE_SPAWN_EGG:
		case ZOMBIE_VILLAGER_SPAWN_EGG:
		case ZOMBIE_WALL_HEAD:
		case ZOMBIFIED_PIGLIN_SPAWN_EGG:
		default:

		}
		return true;
	}
	*/

	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public @NotNull Optional<Player> getClosestPlayer(@NotNull Location location) {
		return getClosestPlayer(location, null);
	}

	/**
	 * @deprecated Replaced by SuCraft-Core
	 */
	@Deprecated
	public @NotNull Optional<Player> getClosestPlayer(@NotNull Location location, @Nullable Predicate<Player> predicate) {
		/*Player closestPlayer = null;
		double closestPlayerDistance = 0;
		for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
			if (onlinePlayer.getWorld().equals(location.getWorld())) {
				double distance = onlinePlayer.getLocation().distanceSquared(location);
				if (closestPlayer == null || distance < closestPlayerDistance) {
					if (predicate == null || predicate.test(onlinePlayer)) {
						closestPlayer = onlinePlayer;
						closestPlayerDistance = distance;
					}
				}
			}
		}
		return Optional.ofNullable(closestPlayer);*/
		return Optional.ofNullable(LocationNearbyPlayersExtensionsKt.getClosestPlayer(location, null, predicate == null ? null : predicate::test));
	}

	public String getWorldDisplayName(String worldName) throws WorldDoesNotExistException {
		return getWorldDisplayName(worldName, null);
	}

	public String getWorldDisplayName(String worldName, String aliasPrefix) throws WorldDoesNotExistException {
		return getWorldDisplayName(worldName, aliasPrefix, true);
	}

	public String getWorldDisplayName(String worldName, String aliasPrefix, boolean stripColor) throws WorldDoesNotExistException {
		return getWorldDisplayName(getWorldByName(worldName), aliasPrefix, stripColor);
	}

	public String getWorldDisplayName(World world) {
		return getWorldDisplayName(world, null);
	}

	public String getWorldDisplayName(World world, String aliasPrefix) {
		return getWorldDisplayName(world, aliasPrefix, true);
	}

	public String getWorldDisplayName(World world, String aliasPrefix, boolean stripColor) {
		try {
			String alias = MultiverseCoreApi
					.get()
                    .getWorldManager()
					.getWorld(world)
					.get()
                    .getAlias();
			if (stripColor) {
				alias = ChatColor.stripColor(alias);
			}
			if (aliasPrefix != null) {
				alias = aliasPrefix + alias;
			}
			return alias;
		} catch (@SuppressWarnings("unused") Exception | NoClassDefFoundError e) {}
		return world.getName();
	}

	public World getMainWorld() {
		return Bukkit.getWorlds().stream().filter(world -> world.getName().equalsIgnoreCase(defaultMainWorldName)).findFirst().orElse(Bukkit.getWorlds().get(0));
	}

}
