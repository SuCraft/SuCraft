package nl.martijnmuijsers.minecraft.chat.chat;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import nl.martijnmuijsers.minecraft.chat.locale.Locale;
import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class WelcomeMessageManager implements Listener {
	
	private static WelcomeMessageManager instance;
	public static WelcomeMessageManager instance() {
		if (instance == null) {
			instance = new WelcomeMessageManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private WelcomeMessageManager() {
		logger = new Logger(MartijnsChatPlugin.instance(), "Welcome message");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsChatPlugin.instance().registerEvents(this);
	}
	
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		player.sendMessage(ChatColor.WHITE + "Welcome " + ChatColor.GOLD + player.getName() + ChatColor.WHITE + "!");
		player.sendMessage(ChatColor.WHITE + "You're in world 'SuCraft'. Type " + ChatColor.AQUA + "/help" + ChatColor.WHITE + " for a quick overview.");
		if (player.hasPlayedBefore()) {
			player.sendMessage(ChatColor.GRAY + "Continue your adventure today!");
			//p.sendMessage(ChatColor.GREEN + "3x Reward Tokens during 5th anniversary month! :D");
			Locale.sendListOfOnlinePlayers(player);
		}
		player.sendMessage(" ");
	}
	
	/*@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		if (PlaytimeCount.instance.hasPlayedAtLeast(player, 60)) {
			player.sendMessage(ChatColor.WHITE + "Welcome back " + ChatColor.GOLD + player.getName() + ChatColor.WHITE + "!");
		} else {
			player.sendMessage(ChatColor.WHITE + "Welcome " + ChatColor.GOLD + player.getName() + ChatColor.WHITE + "!");
		}
		if (!PlaytimeCount.instance.hasPlayedAtLeast(player, 3600)) {
			player.sendMessage(ChatColor.WHITE + "Type " + ChatColor.AQUA + "/help" + ChatColor.WHITE + " for a quick overview.");
		} else {
			Locale.sendListOfOnlinePlayers(player);
		}
		player.sendMessage(" ");
	}*/
	
}
