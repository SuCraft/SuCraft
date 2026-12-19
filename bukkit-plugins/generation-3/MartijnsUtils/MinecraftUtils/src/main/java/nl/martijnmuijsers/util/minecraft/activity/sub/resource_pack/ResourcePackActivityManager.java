package nl.martijnmuijsers.util.minecraft.activity.sub.resource_pack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class ResourcePackActivityManager implements Listener {
	
	private static ResourcePackActivityManager instance;
	public static ResourcePackActivityManager instance() {
		if (instance == null) {
			instance = new ResourcePackActivityManager();
		}
		return instance;
	}
	
	@Getter
	final Logger logger;
	
	private ResourcePackActivityManager() {
		super();
		logger = new Logger(ActivityManager.logger, "Resource packs");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, ActivityManager.instance().getBasePlugin());
	}
	
	private Set<PlayerIdentifier> playersThatWereMessageAfterClickingNo = new HashSet<>();
	
	private Map<PlayerIdentifier, SetResourcePackActivity> lastResourcePackActivities = new HashMap<>();
	
	public void warnPlayerThatClickedNo(Player player) {
		if (playersThatWereMessageAfterClickingNo.add(PlayerIdentifier.getByPlayer(player))) {
			logger.info("Because " + player.getName() + " pressed 'No' on the resource pack, reminding them how to enable it in the saved server list");
//			player.sendMessage(ChatColor.GRAY + "Because you pressed 'No' on the resource pack, you cannot see some of the icons. To enable it, go to your saved server list, click 'Edit' on SuCraft and set 'Server Resource Packs' to 'Enabled'.");
			player.sendMessage(ChatColor.GRAY + "Because you didn't add the server resource pack, you cannot see some of the icons. To add it, go to your saved server list, click 'Edit' on SuCraft and set 'Server Resource Packs' to 'Enabled'.");
		}
	}
	
	public void setLastResourcePackActivity(PlayerIdentifier playerIdentifier, SetResourcePackActivity activity) {
		lastResourcePackActivities.put(playerIdentifier, activity);
	}
	
	public void removeLastResourcePackActivity(PlayerIdentifier playerIdentifier) {
		lastResourcePackActivities.remove(playerIdentifier);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(ActivityManager.instance().getBasePlugin())) {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(event.getPlayer());
			lastResourcePackActivities.remove(playerIdentifier);
			playersThatWereMessageAfterClickingNo.remove(playerIdentifier);
		}
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onPlayerResourcePackStatus(PlayerResourcePackStatusEvent event) {
		Player player = event.getPlayer();
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		SetResourcePackActivity lastResourcePackActivity = lastResourcePackActivities.get(playerIdentifier);
		if (lastResourcePackActivity != null) {
			lastResourcePackActivity.onSelect(event.getStatus());
		}
	}
	
}
