package nl.martijnmuijsers.minecraft.chat.command;

import java.util.Optional;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.chat.locale.Locale;
import nl.martijnmuijsers.minecraft.chat.main.MartijnsChatPlugin;
import nl.martijnmuijsers.minecraft.chat.mute.MuteManager;
import nl.martijnmuijsers.minecraft.chat.player.permission.MartijnsChatPermission;
import nl.martijnmuijsers.minecraft.chat.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.chat.pm.PrivateMessageManager;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.string.MinecraftStringUtils;
import nl.martijnmuijsers.util.string.StringUtils;

public class CommandManager extends TypicalCommandManager {
	
	private static CommandManager instance;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}
	
	private CommandManager() {
		super(MartijnsChatPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.TOGGLE_MODERATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().toggleShowModeratorIconByPlayer(player);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.SHOW_MODERATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().setShowModeratorIconByPlayer(player, true);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.HIDE_MODERATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().setShowModeratorIconByPlayer(player, false);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.TOGGLE_DONATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().toggleShowDonatorIconByPlayer(player);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.SHOW_DONATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().setShowDonatorIconByPlayer(player, true);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.HIDE_DONATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().setShowDonatorIconByPlayer(player, false);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.TOGGLE_CREATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().toggleShowCreatorIconByPlayer(player);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.SHOW_CREATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().setShowCreatorIconByPlayer(player, true);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.HIDE_CREATOR_ICON.name, (player, command, label, arguments) -> {
				PlayerSettingsManager.instance().setShowCreatorIconByPlayer(player, false);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.ME.name, (player, command, label, arguments) -> {
				if (!MuteManager.instance().isMutedIfSoSendMessage(player)) {
					if (arguments.length > 0) {
						String message = "* "+player.getName()+" "+StringUtils.concatenateSpaced(arguments);
						message = Locale.translateChatColorsOrDogeify(player, message);
						MinecraftStringUtils.broadcastMessage(message);
					} else {
						player.sendMessage(ChatColor.GRAY + "/me <action>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Tell other players about an activity of yours");
					}
				}
			}, TabCompletion.EMPTY),
			
			TypicalCommand.create(CommandName.TELL.name, (sender, command, label, arguments) -> {
				if (!MuteManager.instance().isMutedIfSoSendMessage(sender)) {
					if (arguments.length > 1) {
						PrivateMessageManager.instance().attemptToSend(sender, arguments[0], StringUtils.concatenateSpaced(arguments, 1));
					} else {
						sender.sendMessage(ChatColor.GRAY + "You can send private messages with " + ChatColor.WHITE + "/pm <player> <message>" + ChatColor.GRAY + "!");
					}
				}
			}, (sender, command, alias, arguments) -> {
				if (arguments.length <= 1) {
					return TabCompletion.ONLINE_PLAYERS_EXCEPT_SELF_WITH_CONSOLE.onTabComplete(sender, command, alias, arguments);
				}
				return TabCompletion.EMPTY.onTabComplete(sender, command, alias, arguments);
			}),
			
			TypicalCommand.createOnlyPlayer(CommandName.REPLY.name, (player, command, label, arguments) -> {
				if (!MuteManager.instance().isMutedIfSoSendMessage(player)) {
					if (arguments.length > 0) {
						PrivateMessageManager.instance().attemptToReply(player, StringUtils.concatenateSpaced(arguments));
					} else {
						player.sendMessage(ChatColor.GRAY + "You can reply to private messages with " + ChatColor.WHITE + "/reply <message>" + ChatColor.GRAY + "!");
					}
				}
			}, TabCompletion.EMPTY),
			
			TypicalCommand.create(CommandName.MODERATOR_BROADCAST.name, (sender, command, label, arguments) -> {
				if (!MuteManager.instance().isMutedIfSoSendMessage(sender)) {
					if (arguments.length > 0) {
						Locale.moderatorBroadcast(sender, StringUtils.concatenateSpaced(arguments));
					} else {
						sender.sendMessage(ChatColor.GRAY + "To broadcast, use " + ChatColor.WHITE + "/broadcast <message>" + ChatColor.GRAY + ".");
					}
				}
			}, TabCompletion.EMPTY),
			
			TypicalCommand.create(CommandName.SAY.name, (sender, command, label, arguments) -> {
				if (sender instanceof Player) {
					if (MartijnsChatPermission.SAY.has(sender)) {
						if (!MuteManager.instance().isMutedIfSoSendMessage(sender)) {
							if (arguments.length > 0) {
								Locale.say((Player) sender, StringUtils.concatenateSpaced(arguments));
							} else {
								sender.sendMessage(ChatColor.WHITE + "Got nothing to say? ;)");
							}
						}
					} else {
						sender.sendMessage(ChatColor.AQUA + "You can use vanilla chat by donating!");
						Locale.sendDonationInfo(sender);
					}
				} else {
					if (arguments.length > 0) {
						Locale.fakeSayAtFullHealth("Console", StringUtils.concatenateSpaced(arguments));
					} else {
						sender.sendMessage(ChatColor.WHITE + "Got nothing to say? ;)");
					}
				}
			}, TabCompletion.EMPTY),
			
			TypicalCommand.create(CommandName.LIST.name, (sender, command, label, arguments) -> {
				Locale.sendListOfOnlinePlayers(sender);
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.JOIN_MESSAGE.name, (player, command, label, arguments) -> {
				if (MartijnsChatPermission.JOIN_MESSAGE.has(player)) {
					if (arguments.length > 0) {
						String message = StringUtils.concatenateSpaced(arguments);
						if (message.indexOf(Locale.nameParameter) == -1) {
							Locale.sendMustContainNameParameter(player);
						} else {
							PlayerSettingsManager.instance().getPlayerSettings(player).getJoinMessage().set(message);
							player.sendMessage(ChatColor.AQUA + "Your custom join message has been changed!");
							player.sendMessage(ChatColor.AQUA + "'" + Locale.getFilledInJoinMessage(player) + ChatColor.AQUA + "'");
						}
					} else {
						player.sendMessage(ChatColor.AQUA + "Your current join message is:");
						player.sendMessage(ChatColor.AQUA + "'" + Locale.getFilledInJoinMessage(player) + ChatColor.AQUA + "'");
					}
				} else {
					player.sendMessage(ChatColor.AQUA + "You can set your own custom join message by donating!");
					Locale.sendDonationInfo(player);
				}
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.LEAVE_MESSAGE.name, (player, command, label, arguments) -> {
				if (MartijnsChatPermission.LEAVE_MESSAGE.has(player)) {
					if (arguments.length > 0) {
						String message = StringUtils.concatenateSpaced(arguments);
						if (message.indexOf(Locale.nameParameter) == -1) {
							Locale.sendMustContainNameParameter(player);
						} else {
							PlayerSettingsManager.instance().getPlayerSettings(player).getLeaveMessage().set(message);
							player.sendMessage(ChatColor.AQUA + "Your custom leave message has been changed!");
							player.sendMessage(ChatColor.AQUA + "'" + Locale.getFilledInLeaveMessage(player) + ChatColor.AQUA + "'");
						}
					} else {
						player.sendMessage(ChatColor.AQUA + "Your current leave message is:");
						player.sendMessage(ChatColor.AQUA + "'" + Locale.getFilledInLeaveMessage(player) + ChatColor.AQUA + "'");
					}
				} else {
					player.sendMessage(ChatColor.AQUA + "You can set your own custom leave message by donating!");
					Locale.sendDonationInfo(player);
				}
			}, TabCompletion.EMPTY),
			
			TypicalCommand.create(CommandName.MUTE.name, (sender, command, label, arguments) -> {
				if (arguments.length > 0) {
					Optional<PlayerIdentifier> optionalFoundPlayer = CommandManager.findPlayerElseSendNotFoundOrOnline(sender, arguments[0], true, false);
					if (optionalFoundPlayer.isPresent()) {
						try {
							Player foundPlayer = optionalFoundPlayer.get().getPlayer();
							if (MuteManager.instance().isMuted(foundPlayer)) {
								sender.sendMessage(ChatColor.WHITE + foundPlayer.getName() + ChatColor.YELLOW + " was already muted.");
							} else {
								sender.sendMessage(ChatColor.WHITE + foundPlayer.getName() + ChatColor.YELLOW + " is now muted.");
								sender.sendMessage(ChatColor.GRAY + "Please only use muting for very serious violations, such as repeated high volumes of spam, repeated advertising or spreading information on how to break the rules (such as how to abuse existing unintended bugs). Give a warning first. After muting, immediately explain to the person why they were muted, and do not leave players muted after this. Continued violation should lead to a kick and/or ban (do not leave someone muted).");
								foundPlayer.sendMessage(ChatColor.WHITE + "Your chat has been muted.");
								MuteManager.instance().setMuted(foundPlayer, true);
							}
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					}
				} else {
					sender.sendMessage(ChatColor.GRAY + "/mute <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Mute a person");
				}
			}, (sender, command, alias, arguments) -> {
				if (arguments.length <= 1) {
					return TabCompletion.ONLINE_PLAYERS_EXCEPT_SELF.onTabComplete(sender, command, alias, arguments);
				}
				return TabCompletion.EMPTY.onTabComplete(sender, command, alias, arguments);
			}),
			
			TypicalCommand.create(CommandName.UNMUTE.name, (sender, command, label, arguments) -> {
				if (arguments.length > 0) {
					Optional<PlayerIdentifier> optionalFoundPlayer = CommandManager.findPlayerElseSendNotFoundOrOnline(sender, arguments[0], true, false);
					if (optionalFoundPlayer.isPresent()) {
						try {
							Player foundPlayer = optionalFoundPlayer.get().getPlayer();
							if (!MuteManager.instance().isMuted(foundPlayer)) {
								sender.sendMessage(ChatColor.WHITE + foundPlayer.getName() + ChatColor.YELLOW + " was already not muted.");
							} else {
								sender.sendMessage(ChatColor.WHITE + foundPlayer.getName() + ChatColor.YELLOW + " has been unmuted.");
								foundPlayer.sendMessage(ChatColor.WHITE + "Your chat has been unmuted.");
								MuteManager.instance().setMuted(foundPlayer, false);
							}
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					}
				} else {
					sender.sendMessage(ChatColor.GRAY + "/unmute <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Unmute a person");
				}
			}, (sender, command, alias, arguments) -> {
				if (arguments.length <= 1) {
					return TabCompletion.ONLINE_PLAYERS.onTabComplete(sender, command, alias, arguments);
				}
				return TabCompletion.EMPTY.onTabComplete(sender, command, alias, arguments);
			}),
			
			TypicalCommand.create(CommandName.IS_MUTED.name, (sender, command, label, arguments) -> {
				if (arguments.length > 0) {
					Optional<PlayerIdentifier> optionalFoundPlayer = CommandManager.findPlayerElseSendNotFoundOrOnline(sender, arguments[0], true, false);
					if (optionalFoundPlayer.isPresent()) {
						try {
							Player foundPlayer = optionalFoundPlayer.get().getPlayer();
							sender.sendMessage(ChatColor.WHITE + foundPlayer.getName() + ChatColor.YELLOW + "is " + (MuteManager.instance().isMuted(foundPlayer)?"":"not ") + "muted.");
						} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
					}
				} else {
					sender.sendMessage(ChatColor.GRAY + "/ismuted <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "See if a person is muted");
				}
			}, (sender, command, alias, arguments) -> {
				if (arguments.length <= 1) {
					return TabCompletion.ONLINE_PLAYERS.onTabComplete(sender, command, alias, arguments);
				}
				return TabCompletion.EMPTY.onTabComplete(sender, command, alias, arguments);
			}),
			
	};
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
}
