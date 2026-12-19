package nl.martijnmuijsers.util.minecraft.activity.abstr.chat;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import nl.martijnmuijsers.util.minecraft.activity.ActivityManager;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

@SuppressWarnings("deprecation")
public class ChatActivityManager extends BasePluginDependent implements Listener {
	
	private static ChatActivityManager instance;
	public static ChatActivityManager instance() {
		if (instance == null) {
			instance = new ChatActivityManager();
		}
		return instance;
	}
	
	/*
	private static final KnownUsableBasePlugin[] usableBasePlugins = {
			KnownUsableBasePlugin.MARTIJNS_SHOPS,
			KnownUsableBasePlugin.MARTIJNS_TRUST
	};
	@Override
	public KnownUsableBasePlugin[] getUsableBasePlugins() {
		return usableBasePlugins;
	}
	*/
	
	final Logger logger;
	
	private ChatActivityManager() {
		super();
		logger = new Logger(ActivityManager.logger, "Chat");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, getBasePlugin());
	}
	
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
		processEvent(event);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerMove(PlayerMoveEvent event) {
		processEvent(event);
	}
	
	private final Map<PlayerIdentifier, ChatActivity> activitiesByPlayer = new HashMap<>();
	
	/**
	 * Do not access this method outside of ChatActivity=
	 */
	public synchronized void startActivity(ChatActivity activity) {
		PlayerIdentifier playerIdentifier = activity.getPlayer();
		ChatActivity currentPlayerActivity = activitiesByPlayer.get(playerIdentifier);
		if (currentPlayerActivity != null) {
			try {
				currentPlayerActivity.forceEnd();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		activitiesByPlayer.put(playerIdentifier, activity);
	}
	
	/**
	 * Do not access this method outside of ChatActivity
	 */
	public synchronized void activityFinished(ChatActivity activity) {
		PlayerIdentifier player = activity.getPlayer();
		ChatActivity currentPlayerActivity = activitiesByPlayer.get(player);
		if (currentPlayerActivity == activity) {
			activitiesByPlayer.remove(player);
		}
	}
	
	private synchronized void processEvent(PlayerMoveEvent event) {
		Player player = event.getPlayer();
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		ChatActivity currentPlayerActivity = activitiesByPlayer.get(playerIdentifier);
		if (currentPlayerActivity != null) {
			currentPlayerActivity.onMove(event.getTo());
		}
	}
	
	private synchronized void processEvent(AsyncPlayerChatEvent event) {
		Player player = event.getPlayer();
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		ChatActivity currentPlayerActivity = activitiesByPlayer.get(playerIdentifier);
		if (currentPlayerActivity != null) {
			String message = event.getMessage();
			SchedulerUtils.runOnMainThread(getBasePlugin(), () -> {
				ChatActivity updatedPlayerActivity = activitiesByPlayer.get(playerIdentifier);
				if (updatedPlayerActivity != null) {
					updatedPlayerActivity.onChat(message);
				}
			});
			event.setCancelled(true);
		}
	}
	
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(getBasePlugin())) {
			activitiesByPlayer.remove(PlayerIdentifier.getByPlayer(event.getPlayer()));
		}
	}
	
}
