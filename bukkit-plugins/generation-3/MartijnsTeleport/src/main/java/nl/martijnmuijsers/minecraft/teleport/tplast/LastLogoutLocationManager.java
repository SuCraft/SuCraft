package nl.martijnmuijsers.minecraft.teleport.tplast;

import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import nl.martijnmuijsers.minecraft.teleport.main.MartijnsTeleportPlugin;
import nl.martijnmuijsers.minecraft.teleport.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;

public class LastLogoutLocationManager implements Listener {
	
	private static LastLogoutLocationManager instance;
	public static LastLogoutLocationManager instance() {
		if (instance == null) {
			instance = new LastLogoutLocationManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private LastLogoutLocationManager() {
		logger = new Logger(MartijnsTeleportPlugin.instance(), "Last logout locations");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsTeleportPlugin.instance().registerEvents(this);
	}
	
	public Optional<Location> getLastLogoutLocation(PlayerIdentifier playerIdentifier) {
		return PlayerSettingsManager.instance().getPlayerSettings(playerIdentifier).flatMap(playerSettings -> Optional.ofNullable(playerSettings.getLastLogoutLocation().get())).flatMap(LocationCoordinates::getOptionalLocation);
	}
	
	public void setLastLogoutLocation(Player player, Location lastLogoutLocation) {
		PlayerSettingsManager.instance().getPlayerSettings(player).getLastLogoutLocation().set(LocationCoordinates.getByLocation(lastLogoutLocation));
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onPlayerQuit(PlayerQuitEvent event) {
		setLastLogoutLocation(event.getPlayer(), event.getPlayer().getLocation());
	}
	
}
