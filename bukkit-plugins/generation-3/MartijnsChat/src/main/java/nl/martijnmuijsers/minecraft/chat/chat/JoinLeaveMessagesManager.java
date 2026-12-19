package nl.martijnmuijsers.minecraft.chat.chat;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import nl.martijnmuijsers.minecraft.chat.locale.Locale;
import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;

public class JoinLeaveMessagesManager implements Listener {
	
	private static JoinLeaveMessagesManager instance;
	public static JoinLeaveMessagesManager instance() {
		if (instance == null) {
			instance = new JoinLeaveMessagesManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private JoinLeaveMessagesManager() {
		logger = new Logger(MartijnsChatPlugin.instance(), "Join/leave messages");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsChatPlugin.instance().registerEvents(this);
	}
	
	@SuppressWarnings("deprecation")
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onJoinHighest(PlayerJoinEvent event) {
		event.setJoinMessage(Locale.getFilledInJoinMessage(event.getPlayer()));
	}
	
	@SuppressWarnings("deprecation")
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onQuitHighest(PlayerQuitEvent event) {
		event.setQuitMessage(Locale.getFilledInLeaveMessage(event.getPlayer()));
	}
	
}
