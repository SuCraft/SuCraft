package nl.martijnmuijsers.minecraft.chat.locale;

import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.minecraft.chat.auth.AuthManager;
import nl.martijnmuijsers.minecraft.chat.chat.ChatManager;
import nl.martijnmuijsers.minecraft.chat.player.permission.MartijnsChatPermission;
import nl.martijnmuijsers.minecraft.chat.player.settings.PlayerSettings;
import nl.martijnmuijsers.minecraft.chat.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.util.minecraft.string.MinecraftStringUtils;

@UtilityClass
public class Locale {
	
	public final String discordUrl = "https://discord.gg/egH7dGX";
	public final String consoleName = "Console";
	public final String dogeifyWord = "doge";
	public final String echoWord = "echo";
	public final String nameParameter = "%p";
	public final String defaultJoinMessage = nameParameter + " has entered the world of SuCraft.";
	public final String defaultLeaveMessage = nameParameter + " has left the game.";
	public final String moderatorIcon = ChatColor.GOLD + "M";
	public final String stoneDonatorIcon = ChatColor.DARK_GRAY + "D";
	public final String ironDonatorIcon = ChatColor.GRAY + "D";
	public final String goldDonatorIcon = ChatColor.YELLOW + "D";
	public final String diamondDonatorIcon = ChatColor.AQUA + "D";
	public final String creatorIcon = ChatColor.DARK_AQUA + "Creator";
	
	public String getDesiredDisplayName(Player player) {
		String name = ChatColor.WHITE + player.getName();
		PlayerSettings playerSettings = PlayerSettingsManager.instance().getPlayerSettings(player);
		boolean showCreatorIcon = MartijnsChatPermission.CREATOR_ICON.has(player) && playerSettings.getShowCreatorIcon().get();
		boolean showModeratorIcon = MartijnsChatPermission.MODERATOR_ICON.has(player) && playerSettings.getShowModeratorIcon().get();
		boolean showDonatorIcon = MartijnsChatPermission.DONATOR_ICON.has(player) && playerSettings.getShowDonatorIcon().get();
		// If authentication verification for being logged in fails, do not show any icons
		// (If unable to get authentication status, we assume AuthMe is not active for the player and we assume they are logged in as a premium player or something,
		// so we show icons)
		Optional<Boolean> loggedIn = AuthManager.instance().isLoggedIn(player);
		if (loggedIn.isPresent() && !loggedIn.get()) {
			showCreatorIcon = false;
			showModeratorIcon = false;
			showDonatorIcon = false;
		}
		if (showCreatorIcon) {
			name = creatorIcon + " " + name;
		}
		if (showModeratorIcon) {
			name = moderatorIcon + " " + name;
		}
		if (showDonatorIcon) {
			if (!showModeratorIcon) {
				name = " " + name;
			}
			name = getDonatorIcon(player) + name;
		}
		return name;
	}
	
	public String getCommandSenderName(CommandSender sender) {
		if (sender instanceof ConsoleCommandSender) {
			return consoleName;
		}
		return sender.getName();
	}
	
	public void sendPrivateMessageSent(CommandSender sender, String to, String message) {
		sender.sendMessage(ChatColor.GRAY + "To " + ChatColor.WHITE + to + ChatColor.GRAY + ": " + ChatColor.AQUA + message);
	}
	
	public void sendPrivateMessageReceived(CommandSender sender, String from, String message) {
		sender.sendMessage(ChatColor.GRAY + "From " + ChatColor.WHITE + from + ChatColor.GRAY + ": " + ChatColor.AQUA + message);
	}
	
	public void sendPrivateSnoop(CommandSender sender, String from, String to, String message) {
		sender.sendMessage(ChatColor.WHITE + from + ChatColor.GRAY + " -> " + ChatColor.WHITE + to + ChatColor.GRAY + ": " + ChatColor.WHITE + message);
	}
	
	public void moderatorBroadcast(CommandSender from, String message) {
		MinecraftStringUtils.broadcastMessage(ChatColor.GRAY + "| " + ChatColor.GOLD + "Moderator broadcast!" + ChatColor.GRAY + " - " + ChatColor.WHITE + getCommandSenderName(from));
		MinecraftStringUtils.broadcastMessage(ChatColor.GRAY + "| " + ChatColor.WHITE + message);
	}
	
	public void say(Player player, String message) {
		MinecraftStringUtils.broadcastMessage(ChatColor.WHITE + "<" + player.getName() + "> " + message);
	}
	
	public void sendYouAreMuted(Player player) {
		player.sendMessage(ChatColor.DARK_RED + "You have been muted.");
	}
	
	public void sendCannotReply(Player player) {
		player.sendMessage(ChatColor.GRAY + "Couldn't find anyone to reply to.");
	}
	
	public void sendDonationInfo(CommandSender sender) {
		sender.sendMessage(ChatColor.WHITE + "Check the Discord server information channel :) " + ChatColor.GREEN + discordUrl);
	}
	
	public String getFilledInJoinMessage(Player player) {
		return ChatColor.YELLOW + getParametrizedJoinMessage(player).replaceFirst("%p", ChatColor.WHITE + player.getName() + ChatColor.YELLOW);
	}
	
	public String getParametrizedJoinMessage(Player player) {
		String customJoinMessage = PlayerSettingsManager.instance().getPlayerSettings(player).getJoinMessage().get();
		if (customJoinMessage != null) {
			return customJoinMessage;
		}
		return defaultJoinMessage;
	}
	
	public String getFilledInLeaveMessage(Player player) {
		return ChatColor.YELLOW + getParametrizedLeaveMessage(player).replaceFirst(nameParameter, ChatColor.WHITE + player.getName() + ChatColor.YELLOW);
	}
	
	public String getParametrizedLeaveMessage(Player player) {
		String customLeaveMessage = PlayerSettingsManager.instance().getPlayerSettings(player).getLeaveMessage().get();
		if (customLeaveMessage != null) {
			return customLeaveMessage;
		}
		return defaultLeaveMessage;
	}
	
	public void sendMustContainNameParameter(Player player) {
		player.sendMessage(ChatColor.RED + "A message must contain '" + nameParameter + "', your name will be at that place.");
	}
	
	public String getDonatorIcon(Player player) {
		if (MartijnsChatPermission.DONATOR_ICON_DIAMOND.has(player)) {
			return diamondDonatorIcon;
		} else if (MartijnsChatPermission.DONATOR_ICON_GOLD.has(player)) {
			return goldDonatorIcon;
		} else if (MartijnsChatPermission.DONATOR_ICON_IRON.has(player)) {
			return ironDonatorIcon;
		} else if (MartijnsChatPermission.DONATOR_ICON_STONE.has(player)) {
			return stoneDonatorIcon;
		}
		return null;
	}
	
	public void sendShowModeratorIconSettingSet(Player player, boolean set) {
		sendShowIconSettingSet(player, moderatorIcon, set);
	}
	
	public void sendShowDonatorIconSettingSet(Player player, boolean set) {
		sendShowIconSettingSet(player, getDonatorIcon(player), set);
	}
	
	public void sendShowCreatorIconSettingSet(Player player, boolean set) {
		sendShowIconSettingSet(player, creatorIcon, set);
	}
	
	public void sendShowIconSettingSet(Player player, String icon, boolean set) {
		player.sendMessage(ChatColor.WHITE + "Your " + icon + ChatColor.WHITE + " is now " + (set?"shown":"hidden") + ".");
	}
	
	public void sendListOfOnlinePlayers(CommandSender sender) {
		StringBuilder messageBuilder = new StringBuilder(ChatColor.GRAY + "Online (" + Bukkit.getOnlinePlayers().size() + "/" + Bukkit.getMaxPlayers() + "): ");
		boolean first = true;
		for (Player player : Bukkit.getOnlinePlayers()) {
			if (first) {
				first = false;
			} else {
				messageBuilder.append(ChatColor.WHITE + ", ");
			}
			messageBuilder.append(ChatColor.WHITE + player.getName());
		}
		sender.sendMessage(messageBuilder.toString());
	}
	
	public String translateChatColorsOrDogeify(CommandSender sender, String text) {
		boolean dogeify = ChatManager.instance().shouldDogeify(text);
		if (dogeify) {
			return dogeify(text);
		}
		return translateChatColors(sender, text);
	}
	
	public String translateChatColors(CommandSender sender, String text) {
		if (MartijnsChatPermission.USE_COLOR_CODES.has(sender)) {
			return ChatColor.translateAlternateColorCodes('&', text);
		}
		return text;
	}
	
	public String dogeify(String text) {
		String newText= "";
		for (int i = 0; i < text.length(); i++) {
			newText += getRandomHappyChatColor() + text.substring(i, i+1);
		}
		return newText;
	}
	
	public ChatColor getRandomHappyChatColor() {
		ChatColor[] actualChatColors = new ChatColor[] {
				ChatColor.AQUA,
				//ChatColor.BLUE,
				//ChatColor.DARK_AQUA,
				//ChatColor.DARK_GREEN,
				//ChatColor.DARK_PURPLE,
				ChatColor.LIGHT_PURPLE,
				ChatColor.GOLD,
				ChatColor.GREEN,
				ChatColor.RED,
				ChatColor.WHITE,
				ChatColor.YELLOW
		};
		return actualChatColors[(int) (Math.random()*actualChatColors.length)];
	}
	
	public void sendEcho(boolean dogeify) {
		String message = "Echo!";
		if (dogeify) {
			message = dogeify(message);
		} else {
			message = ChatColor.GRAY + message;
		}
		fakeSayAtFullHealth("Ambiance", message);
	}
	
	public void fakeSayAtFullHealth(String name, String message) {
		MinecraftStringUtils.broadcastMessage(ChatColor.DARK_GREEN + "||||||||||" + ChatColor.WHITE + name + ": " + message);
	}
	
}
