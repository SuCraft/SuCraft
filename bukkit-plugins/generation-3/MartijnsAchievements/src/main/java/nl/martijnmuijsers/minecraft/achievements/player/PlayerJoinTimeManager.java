package nl.martijnmuijsers.minecraft.achievements.player;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.minecraft.event.BeforePlayerJoinOrPresentAtPluginEnableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class PlayerJoinTimeManager implements Listener {

	private static PlayerJoinTimeManager instance;
	public static PlayerJoinTimeManager instance() {
		if (instance == null) {
			instance = new PlayerJoinTimeManager();
		}
		return instance;
	}
	
	public static Logger logger;

	// Currently are not cleared in a server session (not much of a problem I think)
	Map<PlayerIdentifier, Long> playerJoinTimesAsMillisSinceUnixEpoch = new HashMap<>();
	//Map<PlayerIdentifier, Long> playerJoinTimesAsMainWorldFullTimeTicks = new HashMap<>();
	
	private PlayerJoinTimeManager() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Player join times");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsAchievementsPlugin.instance().registerEvents(this);
	}
	
	public long getPlayerJoinTimeAsMillisSinceUnixEpoch(Player player) {
		return playerJoinTimesAsMillisSinceUnixEpoch.get(PlayerIdentifier.getByPlayer(player));
	}
	
	public long getPlayerOnlineMillis(Player player) {
		return System.currentTimeMillis()-getPlayerJoinTimeAsMillisSinceUnixEpoch(player);
	}
	
	/*public long getPlayerJoinTimeAsMainWorldFullTimeTicks(Player player) {
		return playerJoinTimesAsMainWorldFullTimeTicks.get(PlayerIdentifier.getByPlayer(player));
	}*/
	
	/*public long getPlayerOnlineTicks(Player player) {
		return Bukkit.getWorlds().get(0).getFullTime()-getPlayerJoinTimeAsMainWorldFullTimeTicks(player);
	}*/
	
	public long getPlayerMaxOnlineTicks(Player player) {
		return getPlayerOnlineMillis(player)*20/1000;
	}
	
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerJoin(BeforePlayerJoinOrPresentAtPluginEnableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
			playerJoinTimesAsMillisSinceUnixEpoch.put(playerIdentifier, System.currentTimeMillis());
			//playerJoinTimesAsMainWorldFullTimeTicks.put(playerIdentifier, Bukkit.getWorlds().get(0).getFullTime());
		}
	}
	
}
