package nl.martijnmuijsers.minecraft.chat.chat;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

// import fr.xephi.authme.events.LoginEvent;
// import fr.xephi.authme.events.LogoutEvent;
import nl.martijnmuijsers.minecraft.chat.auth.AuthManager;
import nl.martijnmuijsers.minecraft.chat.locale.Locale;
import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.minecraft.chat.mute.MuteManager;
import nl.martijnmuijsers.minecraft.chat.player.permission.MartijnsChatPermission;
import nl.martijnmuijsers.minecraft.chat.pm.PrivateMessageManager;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.string.StringUtils;

@SuppressWarnings("deprecation")
public class ChatManager implements Listener {

	private static ChatManager instance;
	public static ChatManager instance() {
		if (instance == null) {
			instance = new ChatManager();
		}
		return instance;
	}

	final Logger logger;

	private ChatManager() {
		logger = new Logger(MartijnsChatPlugin.instance(), "Chat");
		logger.info(Logger.initializingText);
		logger.info(Logger.registeringEventsText);
		MartijnsChatPlugin.instance().registerEvents(this);
		logger.info("Updating display names for online players...");
		for (Player player : Bukkit.getOnlinePlayers()) {
			updateDisplayName(player);
		}
		logger.info("This is the new chat manager!");
	}

	Object playerNamesContainingDogeAndEchoLock = new Object();
	int playerNamesContainingDoge = 0;
	int playerNamesContainingEcho = 0;

	public void updateDisplayName(Player player) {
		player.setDisplayName(Locale.getDesiredDisplayName(player));
	}

	public boolean isPlayerNameContaingDoge(String playerName) {
		return playerName.toLowerCase().contains(Locale.dogeifyWord) && !playerName.toLowerCase().equals("feezdoge");
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent event) {
		//logger.info("TEMPORARY CHAT JOIN before: " + event.getPlayer().getName() + " (" + playerNamesContainingDoge + ", " + playerNamesContainingEcho + ")");
		updateDisplayName(event.getPlayer());
		synchronized (playerNamesContainingDogeAndEchoLock) {
			if (isPlayerNameContaingDoge(event.getPlayer().getName())) {
				playerNamesContainingDoge++;
			}
			if (event.getPlayer().getName().toLowerCase().contains(Locale.echoWord)) {
				playerNamesContainingEcho++;
			}
		}
		//logger.info("TEMPORARY CHAT JOIN after: " + event.getPlayer().getName() + " (" + playerNamesContainingDoge + ", " + playerNamesContainingEcho + ")");
	}

	// @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	// public void onAuthMeLogin(LoginEvent event) {
	// 	SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsChatPlugin.instance(), event.getPlayer(), this::updateDisplayName, 1L);
	// }
    //
	// @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	// public void onAuthMeLogout(LogoutEvent event) {
	// 	SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsChatPlugin.instance(), event.getPlayer(), this::updateDisplayName, 1L);
	// }

	@EventHandler(ignoreCancelled = true)
	public void onPlayerQuit(PlayerQuitEvent event) {
		//logger.info("TEMPORARY CHAT QUIT before: " + event.getPlayer().getName() + " (" + playerNamesContainingDoge + ", " + playerNamesContainingEcho + ")");
		synchronized (playerNamesContainingDogeAndEchoLock) {
			if (isPlayerNameContaingDoge(event.getPlayer().getName())) {
				playerNamesContainingDoge--;
			}
			if (event.getPlayer().getName().toLowerCase().contains(Locale.echoWord)) {
				playerNamesContainingEcho--;
			}
		}
		//logger.info("TEMPORARY CHAT QUIT after: " + event.getPlayer().getName() + " (" + playerNamesContainingDoge + ", " + playerNamesContainingEcho + ")");
	}

	public boolean shouldDogeify(String message) {
		return message.toLowerCase().contains(Locale.dogeifyWord) && playerNamesContainingDoge == 0;
	}

	public boolean shouldEcho(String message) {
		return message.toLowerCase().contains(Locale.echoWord) && playerNamesContainingEcho == 0;
	}

	@EventHandler(ignoreCancelled = true)
	public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
		Player player = event.getPlayer();
		if (MuteManager.instance().isMutedIfSoSendMessage(player)) {
			event.setCancelled(true);
			return;
		}
		String message = event.getMessage();
		if (message.startsWith("@")) {
			if (MartijnsChatPermission.TELL.has(player)) {
				if (message.indexOf(" ") != -1) {
					String target = message.substring(1, message.indexOf(" "));
					PrivateMessageManager.instance().attemptToSend(player, target, StringUtils.safeSubstring(message, message.indexOf(" ")+1));
				} else {
					player.sendMessage(ChatColor.GRAY + "You can send private messages with " + ChatColor.WHITE + "/pm <player> <message>" + ChatColor.GRAY + "!");
				}
			} else {
				player.sendMessage(ChatColor.GRAY + "You can't send private messages at the moment.");
			}
			event.setCancelled(true);
			return;
		}
		if (message.startsWith("./") || message.startsWith(".@")) {
			message = message.substring(1);
			event.setMessage(message);
		}
		boolean dogeify;
		boolean echo;
		synchronized (playerNamesContainingDogeAndEchoLock) {
			dogeify = shouldDogeify(message);
			echo = shouldEcho(message);
			//logger.info("TEMPORARY CHAT ON CHAT: " + dogeify + ", " + echo + " (" + playerNamesContainingDoge + ", " + playerNamesContainingEcho + ")");
		}
		if (dogeify) {
			logger.info("Dogeify active for message by " + player.getName());
		}
		if (echo) {
			if (dogeify) {
				logger.info("Echo active for message by " + player.getName());
			}
			new BukkitRunnable() {

				@Override
				public void run() {
					Locale.sendEcho(dogeify);
				}

			}.runTaskLater(MartijnsChatPlugin.instance(), 4L);
		}
		int healthBars = 10;
		int health = (int) Math.round(player.getHealth()/player.getAttribute(Attribute.MAX_HEALTH).getValue()*healthBars);
		ChatColor emptyHealthColor = ChatColor.DARK_GRAY;
		ChatColor healthColor;
		if (health <= 3) {
			healthColor = ChatColor.DARK_RED;
		} else if (health <= 5) {
			healthColor = ChatColor.YELLOW;
		} else {
			healthColor = ChatColor.DARK_GREEN;
		}
		StringBuilder healthStringBuilder = new StringBuilder("" + healthColor);
		for (int i = 0; i < health; i++) {
			healthStringBuilder.append('|');
		}
		healthStringBuilder.append(emptyHealthColor);
		for (int i = 0; i < healthBars-health; i++) {
			healthStringBuilder.append('|');
		}
		healthStringBuilder.append("" + ChatColor.WHITE);
		String authenticationSuffix = getAuthenticationSuffix(player);
		event.setFormat(healthStringBuilder.toString() + "%1$s" + authenticationSuffix + ChatColor.WHITE + ": %2$s");
		message = applyFilters(message);
		message = Locale.translateChatColorsOrDogeify(player, message);
		event.setMessage(message);
	}

	public String getAuthenticationSuffix(CommandSender sender) {
		if (!(sender instanceof Player)) {
			return "";
		}
		Player player = (Player) sender;
		// If authentication verification for being logged in fails, do not show any suffix
		if (AuthManager.instance().isLoggedIn(player).orElse(true)) {
			return "";
		}
		// If authentication verification for being registered fails, show the suffix for not being logged in
		if (AuthManager.instance().isRegistered(player).orElse(true)) {
			return " " + ChatColor.GRAY + /*"(not logged in)"*/"(did not /login)";
		}
		return " " + ChatColor.GRAY + /*"(not registered yet)"*/"(did not /register yet)";
	}

	/*@EventHandler(ignoreCancelled = true)
	public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
		Player player = event.getPlayer();
		if (MuteManager.instance().isMutedIfSoSendMessage(player)) {
			event.setCancelled(true);
			return;
		}
		String message = event.getMessage();
		if (message.startsWith("@")) {
			if (MartijnsChatPermission.TELL.has(player)) {
				if (message.indexOf(" ") != -1) {
					String target = message.substring(1, message.indexOf(" "));
					PrivateMessageManager.instance().attemptToSend(player, target, StringUtils.safeSubstring(message, message.indexOf(" ")+1));
				} else {
					player.sendMessage(ChatColor.GRAY + "You can send private messages with " + ChatColor.WHITE + "/pm <player> <message>" + ChatColor.GRAY + "!");
				}
			} else {
				player.sendMessage(ChatColor.GRAY + "You can't send private messages at the moment.");
			}
			event.setCancelled(true);
			return;
		}
		if (message.startsWith("./") || message.startsWith(".@")) {
			message = message.substring(1);
			event.setMessage(message);
		}
		boolean dogeify;
		boolean echo;
		synchronized (playerNamesContainingDogeAndEchoLock) {
			dogeify = shouldDogeify(message);
			echo = shouldEcho(message);
			//logger.info("TEMPORARY CHAT ON CHAT: " + dogeify + ", " + echo + " (" + playerNamesContainingDoge + ", " + playerNamesContainingEcho + ")");
		}
		if (dogeify) {
			logger.info("Dogeify active for message by " + player.getName());
		}
		if (echo) {
			if (dogeify) {
				logger.info("Echo active for message by " + player.getName());
			}
			new BukkitRunnable() {

				@Override
				public void run() {
					Locale.sendEcho(dogeify);
				}

			}.runTaskLater(MartijnsChatPlugin.instance(), 4L);
		}
		int healthBars = 10;
		int health = (int) Math.round(player.getHealth()/player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()*healthBars);
		ChatColor emptyHealthColor = ChatColor.DARK_GRAY;
		ChatColor healthColor;
		if (health <= 3) {
			healthColor = ChatColor.DARK_RED;
		} else if (health <= 5) {
			healthColor = ChatColor.YELLOW;
		} else {
			healthColor = ChatColor.DARK_GREEN;
		}
		StringBuilder healthStringBuilder = new StringBuilder("" + healthColor);
		for (int i = 0; i < health; i++) {
			healthStringBuilder.append('|');
		}
		healthStringBuilder.append(emptyHealthColor);
		for (int i = 0; i < healthBars-health; i++) {
			healthStringBuilder.append('|');
		}
		healthStringBuilder.append("" + ChatColor.WHITE);
		event.setFormat(healthStringBuilder.toString() + "%1$s: %2$s");
		message = applyFilters(message);
		message = Locale.translateChatColorsOrDogeify(player, message);
		event.setMessage(message);
	}*/

	public String applyFilters(String message) {
		String filteredMessage = StringUtils.replaceKeepCase(message, "melon", "lemon");
		return filteredMessage;
	}

}
