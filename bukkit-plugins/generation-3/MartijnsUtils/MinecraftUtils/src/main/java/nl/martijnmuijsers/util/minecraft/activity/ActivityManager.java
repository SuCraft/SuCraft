package nl.martijnmuijsers.util.minecraft.activity;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableActivity;
import nl.martijnmuijsers.util.minecraft.activity.abstr.FinishableActivityCaller;
import nl.martijnmuijsers.util.minecraft.activity.sub.resource_pack.ResourcePackActivityManager;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.plugin.dependent.BasePluginDependent;

public class ActivityManager extends BasePluginDependent implements Listener, FinishableActivityCaller {
	
	private static ActivityManager instance;
	@SuppressWarnings("unused")
	public static ActivityManager instance() {
		if (instance == null) {
			new ActivityManager();
		}
		return instance;
	}
	
	/*
	protected static final KnownUsableBasePlugin[] usableBasePlugins = {
			KnownUsableBasePlugin.MARTIJNS_SHOPS,
			KnownUsableBasePlugin.MARTIJNS_WARPS,
			KnownUsableBasePlugin.MARTIJNS_HELP,
			KnownUsableBasePlugin.MARTIJNS_ACHIEVEMENTS,
			KnownUsableBasePlugin.MARTIJNS_TRUST
	};
	@Override
	public KnownUsableBasePlugin[] getUsableBasePlugins() {
		return usableBasePlugins;
	}
	*/
	
	public static Logger logger;
	
	private ActivityManager() {
		super();
		instance = this;
		logger = new Logger(false, "Utils / Activities");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingManagersText);
		ResourcePackActivityManager.instance();
		logger.info(Logger.registeringEventsText);
		Bukkit.getPluginManager().registerEvents(this, getBasePlugin());
	}
	
	private final Map<PlayerIdentifier, FinishableActivity> activitiesByPlayer = new HashMap<>();
	
	public void startActivity(FinishableActivity activity) {
		PlayerIdentifier playerIdentifier = activity.getPlayer();
		forceCancelActivity(playerIdentifier);
		activitiesByPlayer.put(playerIdentifier, activity);
		activity.start();
	}
	
	/**
	 * Do not access this method outside of FinishableActivity
	 */
	@Override
	public void activityFinished(FinishableActivity activity) {
		PlayerIdentifier player = activity.getPlayer();
		FinishableActivity currentPlayerActivity = activitiesByPlayer.get(player);
		if (currentPlayerActivity == activity) {
			activitiesByPlayer.remove(player);
		}
	}
	
	private void forceCancelActivity(PlayerIdentifier player) {
		FinishableActivity activity = activitiesByPlayer.remove(player);
		if (activity != null) {
			try {
				activity.forceEnd();
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
	}
	
	public void forceCancelActivity(Player player) {
		forceCancelActivity(PlayerIdentifier.getByPlayer(player));
	}
	
	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(getBasePlugin())) {
			forceCancelActivity(event.getPlayer());
		}
	}
	
}
