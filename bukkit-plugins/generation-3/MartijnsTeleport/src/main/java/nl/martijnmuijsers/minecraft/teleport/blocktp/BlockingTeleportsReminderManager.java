package nl.martijnmuijsers.minecraft.teleport.blocktp;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import nl.martijnmuijsers.minecraft.teleport.main.MartijnsTeleportPlugin;
import nl.martijnmuijsers.minecraft.teleport.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class BlockingTeleportsReminderManager implements Listener {

	private static BlockingTeleportsReminderManager instance;
	public static BlockingTeleportsReminderManager instance() {
		if (instance == null) {
			instance = new BlockingTeleportsReminderManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private BlockingTeleportsReminderManager() {
		logger = new Logger(MartijnsTeleportPlugin.instance(), "Blocking teleports reminders");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsTeleportPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsTeleportPlugin.instance(), player, onlinePlayer -> {
			if (PlayerSettingsManager.instance().getPlayerSettings(onlinePlayer).getBlockingTeleports().get()) {
				player.sendMessage(ChatColor.RED + "You are blocking teleports. Note that this mode is not recommended by Martijn!");
				player.sendMessage(ChatColor.GRAY + "Type " + ChatColor.WHITE + "/blocktp" + ChatColor.GRAY + " again to allow teleports again.");
			}
		}, 2);
	}
	
}
