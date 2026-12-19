package nl.martijnmuijsers.minecraft.chat.pm;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.chat.auth.AuthManager;
import nl.martijnmuijsers.minecraft.chat.chat.ChatManager;
import nl.martijnmuijsers.minecraft.chat.command.CommandManager;
import nl.martijnmuijsers.minecraft.chat.locale.Locale;
import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.minecraft.chat.player.permission.MartijnsChatPermission;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public class PrivateMessageManager {
	
	private static PrivateMessageManager instance;
	public static PrivateMessageManager instance() {
		if (instance == null) {
			instance = new PrivateMessageManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private PrivateMessageManager() {
		logger = new Logger(MartijnsChatPlugin.instance(), "Private messages");
		logger.info(Logger.initializingText);
	}
	
	private Map<UUID, Supplier<Optional<? extends CommandSender>>> lastMessageReceivedFrom = new HashMap<>();
	
	public void attemptToSend(CommandSender sender, String target, String message) {
		if (target.equalsIgnoreCase("console") || target.equalsIgnoreCase("creator")) {
			send(sender, Bukkit.getConsoleSender(), message);
		} else {
			Optional<PlayerIdentifier> foundPlayer = CommandManager.findPlayerElseSendNotFoundOrOnline(sender, target, true, true);
			if (foundPlayer.isPresent()) {
				try {
					send(sender, foundPlayer.get().getPlayer(), message);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			}
		}
	}
	
	public void attemptToReply(Player player, String message) {
		Optional<? extends CommandSender> foundFrom = Optional.ofNullable(lastMessageReceivedFrom.get(player.getUniqueId())).flatMap(Supplier::get);
		if (foundFrom.isPresent()) {
			send(player, foundFrom.get(), message);
		} else {
			Locale.sendCannotReply(player);
		}
	}
	
	public void send(CommandSender from, CommandSender to, String message) {
		if (to instanceof Player) {
			Supplier<Optional<? extends CommandSender>> fromSupplier;
			if (from instanceof Player) {
				UUID fromUUID = ((Player) from).getUniqueId();
				fromSupplier = () -> Optional.ofNullable(Bukkit.getPlayer(fromUUID)).filter(Player::isOnline);
			} else if (from instanceof ConsoleCommandSender) {
				fromSupplier = () -> Optional.of(from);
			} else {
				fromSupplier = () -> Optional.empty();
			}
			lastMessageReceivedFrom.put(((Player) to).getUniqueId(), fromSupplier);
		}
		String fromName = Locale.getCommandSenderName(from) + ChatManager.instance().getAuthenticationSuffix(from);
		String toName = Locale.getCommandSenderName(to) + ChatManager.instance().getAuthenticationSuffix(to);
		Locale.sendPrivateMessageSent(from, toName, message);
		Locale.sendPrivateMessageReceived(to, fromName, message);
		for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
			if (MartijnsChatPermission.SNOOP.has(otherPlayer) && !(otherPlayer.equals(to) || otherPlayer.equals(from))) {
				if (AuthManager.instance().isLoggedIn(otherPlayer).orElse(false)) {
					Locale.sendPrivateSnoop(otherPlayer, fromName, toName, message);
				}
			}
		}
		if (!(Bukkit.getConsoleSender().equals(to) || Bukkit.getConsoleSender().equals(from))) {
			Locale.sendPrivateSnoop(Bukkit.getConsoleSender(), fromName, toName, message);
		}
	}
	
}
