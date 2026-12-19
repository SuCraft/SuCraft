package nl.martijnmuijsers.minecraft.portals.world;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.World.Environment;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

import nl.martijnmuijsers.minecraft.portals.main.MartijnsPortalsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.AdvancementUtils;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class WorldChangedListener implements Listener {
	
	private static WorldChangedListener instance;
	public static WorldChangedListener instance() {
		if (instance == null) {
			instance = new WorldChangedListener();
		}
		return instance;
	}
	
	public static final double minSubspaceBubbleAdvancementMinDistance = 875 - 5;
	private static final Advancement subspaceBubbleAdvancement = AdvancementUtils.getByKey("nether/fast_travel");
	private static final Advancement weNeedToGoDeeperAdvancement = AdvancementUtils.getByKey("story/enter_the_nether");
	private static final Advancement netherAdvancement = AdvancementUtils.getByKey("nether/root");
	
	public static Logger logger;
	
	private WorldChangedListener() {
		logger = new Logger(MartijnsPortalsPlugin.instance(), "Player world changed listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsPortalsPlugin.instance().registerEvents(this);
	}
	
	private Map<PlayerIdentifier, Vector> lastNetherEntryLocations = new HashMap<>();
	private Map<PlayerIdentifier, Vector> lastNetherLocations = new HashMap<>();
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerMove(PlayerMoveEvent event) {
		Player player = event.getPlayer();
		if (event.getTo().getWorld().getEnvironment().equals(Environment.NETHER)) {
			lastNetherLocations.put(PlayerIdentifier.getByPlayer(player), event.getTo().clone().toVector());
		} else if (event.getFrom().getWorld().getEnvironment().equals(Environment.NETHER)) {
			lastNetherLocations.put(PlayerIdentifier.getByPlayer(player), event.getFrom().clone().toVector());
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
		Player player = event.getPlayer();
		if (player.getWorld().getEnvironment().equals(Environment.NETHER)) {
			lastNetherEntryLocations.put(PlayerIdentifier.getByPlayer(player), player.getLocation().clone().toVector());
			AdvancementUtils.award(weNeedToGoDeeperAdvancement, player);
			AdvancementUtils.award(netherAdvancement, player);
		} else if (event.getFrom().getEnvironment().equals(Environment.NETHER)) {
			Vector lastNetherEntryLocation = lastNetherEntryLocations.get(PlayerIdentifier.getByPlayer(player));
			Vector lastNetherLocation = lastNetherLocations.get(PlayerIdentifier.getByPlayer(player));
			if (lastNetherEntryLocation != null && lastNetherLocation != null) {
				double dx = lastNetherLocation.getX() - lastNetherEntryLocation.getX();
				double dz = lastNetherLocation.getZ() - lastNetherEntryLocation.getZ();
				double distance = Math.sqrt(dx * dx + dz * dz);
				if (distance >= minSubspaceBubbleAdvancementMinDistance) {
					AdvancementUtils.award(subspaceBubbleAdvancement, player);
				}
			}
		}
	}
	
}
