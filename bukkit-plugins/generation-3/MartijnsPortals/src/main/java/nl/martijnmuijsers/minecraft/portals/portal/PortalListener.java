package nl.martijnmuijsers.minecraft.portals.portal;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.minecraft.portals.main.MartijnsPortalsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class PortalListener implements Listener {

	private static PortalListener instance;
	public static PortalListener instance() {
		if (instance == null) {
			instance = new PortalListener();
		}
		return instance;
	}

	public static Logger logger;

    public static final NamespacedKey MAIN_OVERWORLD = new NamespacedKey("minecraft", "overworld");
    public static final NamespacedKey MAIN_NETHER_WORLD = new NamespacedKey("minecraft", "filmworld_nether_2");
    public static final NamespacedKey MAIN_END_WORLD = new NamespacedKey("minecraft", "the_end");

	private PortalListener() {
		logger = new Logger(MartijnsPortalsPlugin.instance(), "Portal listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsPortalsPlugin.instance().registerEvents(this);
	}

	final Set<UUID> playerPortalEventTimeoutUUIDS = new HashSet<>();
	private final int playerPortalEventTimeoutTicks = 20; // 1 second

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onPlayerPortal(PlayerPortalEvent event) {
		Player player = event.getPlayer();
		UUID uuid = player.getUniqueId();
		if (playerPortalEventTimeoutUUIDS.add(uuid)) {
			new BukkitRunnable() {

				@Override
				public void run() {
					playerPortalEventTimeoutUUIDS.remove(uuid);
				}

			}.runTaskLater(MartijnsPortalsPlugin.instance(), playerPortalEventTimeoutTicks);
			if (event.getCause() == TeleportCause.NETHER_PORTAL) {
				Location to = event.getTo();
				if (((CraftWorld) to.getWorld()).getHandle().dimensionType().equals(BuiltinDimensionTypes.NETHER) && !to.getWorld().getKey().equals(MAIN_NETHER_WORLD)) {
					event.setTo(new Location(Bukkit.getWorld(MAIN_NETHER_WORLD), to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch()));
				}
			}
		} else {
			event.setCancelled(true);
		}
	}

	final Set<UUID> entityPortalEventTimeoutUUIDs = new HashSet<>();
	private final int entityPortalEventTimeoutTicks = 20*10; // 10 seconds

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityPortal(EntityPortalEvent event) {
		Entity entity = event.getEntity();
		UUID uuid = entity.getUniqueId();
		if (entityPortalEventTimeoutUUIDs.add(uuid)) {
			new BukkitRunnable() {

				@Override
				public void run() {
					entityPortalEventTimeoutUUIDs.remove(uuid);
				}

			}.runTaskLater(MartijnsPortalsPlugin.instance(), entityPortalEventTimeoutTicks);
			boolean isEndPortal = false;
			for (int dx = -5; dx <= 5; dx++) {
				for (int dy = -5; dy <= 5; dy++) {
					for (int dz = -5; dz <= 5; dz++) {
						try {
							Location from = event.getFrom();
							World fromWorld = from.getWorld();
							int chunkX = getChunkCoordinate(from.getBlockX());
							int chunkZ = getChunkCoordinate(from.getBlockZ());
							if (fromWorld.isChunkLoaded(chunkX, chunkZ)) {
								int relativeChunkX = getChunkCoordinate(from.getBlockX() + dx);
								int relativeChunkZ = getChunkCoordinate(from.getBlockZ() + dz);
								if (fromWorld.isChunkLoaded(relativeChunkX, relativeChunkZ)) {
									if (from.getBlock().getRelative(dx, dy, dz).getType() == Material.END_PORTAL) {
										isEndPortal = true;
									}
								}
							}
						} catch (Exception e) {}
					}
				}
			}
			Location to = event.getTo();
			if (isEndPortal) {
                if (((CraftWorld) to.getWorld()).getHandle().dimensionType().equals(BuiltinDimensionTypes.END)) {
                    if (!to.getWorld().getKey().equals(MAIN_END_WORLD)) {
                        event.setTo(Bukkit.getWorld(MAIN_END_WORLD).getSpawnLocation());
                    }
				} else if (!to.getWorld().getKey().equals(MAIN_OVERWORLD)) {
					event.setTo(new Location(Bukkit.getWorld(MAIN_OVERWORLD), to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch()));
				}
			} else {
                if (((CraftWorld) to.getWorld()).getHandle().dimensionType().equals(BuiltinDimensionTypes.NETHER)) {
                    if (!to.getWorld().getKey().equals(MAIN_NETHER_WORLD)) {
                        event.setTo(new Location(Bukkit.getWorld(MAIN_NETHER_WORLD), to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch()));
                    }
				} else if (!to.getWorld().getKey().equals(MAIN_OVERWORLD)) {
					event.setTo(new Location(Bukkit.getWorld(MAIN_OVERWORLD), to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch()));
				}
			}
			// Set this entity to no longer despawn
			if (entity instanceof LivingEntity) {
				((LivingEntity) entity).setRemoveWhenFarAway(false);
			}
		} else {
			event.setCancelled(true);
		}
	}

    public static int getChunkCoordinate(final double blockCoordinate) {
        return ((int) (Math.floor(blockCoordinate))) >> 4;
    }

}
