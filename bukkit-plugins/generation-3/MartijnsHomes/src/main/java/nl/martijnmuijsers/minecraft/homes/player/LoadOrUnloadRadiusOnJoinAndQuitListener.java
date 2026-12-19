package nl.martijnmuijsers.minecraft.homes.player;

import java.util.List;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import nl.martijnmuijsers.minecraft.homes.home.HomesManager;
import nl.martijnmuijsers.minecraft.homes.home.PlayerHomesList;
import nl.martijnmuijsers.minecraft.homes.main.MartijnsHomesPlugin;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class LoadOrUnloadRadiusOnJoinAndQuitListener implements Listener {
	
	private static LoadOrUnloadRadiusOnJoinAndQuitListener instance;
	public static LoadOrUnloadRadiusOnJoinAndQuitListener instance() {
		if (instance == null) {
			instance = new LoadOrUnloadRadiusOnJoinAndQuitListener();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private LoadOrUnloadRadiusOnJoinAndQuitListener() {
		super();
		logger = new Logger(MartijnsHomesPlugin.instance(), "Load or unload radius on join and quit listener");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsHomesPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onPlayerJoin(PlayerJoinEvent event) {
		if (!HomesManager.keepHomesLoaded) {
			return;
		}
		SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsHomesPlugin.instance(), event.getPlayer(), onlinePlayer -> {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(onlinePlayer);
			PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
			List<Integer> homeNumbersOrderedByLastUse = homesList.getNumbersOrderedByLastUse();
			for (int i = 0; i < homeNumbersOrderedByLastUse.size() && i < HomesManager.numberOfHomesToKeepLoadedPerPlayer; i++) {
				homesList.getSlotByNumber(homeNumbersOrderedByLastUse.get(i)).ifPresent(home -> HomesManager.instance().loadRadiusAroundHome(home));
			}
		}, 1L);
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onPlayerQuit(PlayerQuitEvent event) {
		if (!HomesManager.keepHomesLoaded) {
			return;
		}
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
		PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
		List<Integer> homeNumbersOrderedByLastUse = homesList.getNumbersOrderedByLastUse();
		for (int i = 0; i < homeNumbersOrderedByLastUse.size() && i < HomesManager.numberOfHomesToKeepLoadedPerPlayer; i++) {
			homesList.getSlotByNumber(homeNumbersOrderedByLastUse.get(i)).ifPresent(home -> HomesManager.instance().unloadRadiusAroundHome(home));
		}
	}
	
}
