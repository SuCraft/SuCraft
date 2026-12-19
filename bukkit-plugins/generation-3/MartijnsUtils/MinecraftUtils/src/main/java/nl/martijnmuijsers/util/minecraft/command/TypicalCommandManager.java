package nl.martijnmuijsers.util.minecraft.command;

import java.util.List;
import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.permission.TypicalPermission;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public abstract class TypicalCommandManager implements TabExecutor {
	
	protected final JavaPlugin plugin;
	
	protected final Logger logger;
	
	protected TypicalCommandManager(TypicalPlugin plugin) {
		this.plugin = plugin;
		logger = new Logger(plugin, "Commands");
		logger.info(Logger.initializingText);
		logger.info("Registering command executor...");
		for (TypicalCommand typicalCommand : getCommands()) {
			typicalCommand.getCommand().setExecutor(this);
			typicalCommand.getCommand().setTabCompleter(this);
		}
	}
	
	public abstract TypicalCommand[] getCommands();
	
	@Override
	public boolean onCommand(CommandSender sender, Command command, String commandLabel, String[] arguments) {
		for (TypicalCommand typicalCommand : getCommands()) {
			if (typicalCommand.matches(command)) {
				typicalCommand.getAction().onCommand(sender, command, commandLabel, arguments);
				return true;
			}
		}
		return false;
	}
	
	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] arguments) {
		for (TypicalCommand typicalCommand : getCommands()) {
			if (typicalCommand.matches(command)) {
				return typicalCommand.getTabCompletion().onTabComplete(sender, command, alias, arguments);
			}
		}
		return null;
	}
	
	public static Optional<SubArgument> getSubArgument(String[] arguments, int index, SubArgument[] subArguments) throws SubArgumentIndexOutOfBoundsException {
		if (!(index >= 0 && index < arguments.length)) {
			throw new SubArgumentIndexOutOfBoundsException();
		}
		return getSubArgument(arguments[index], subArguments);
	}
	
	public static Optional<SubArgument> getSubArgument(String argument, SubArgument[] subArguments) {
		for (SubArgument subArgument : subArguments) {
			if (subArgument.getName().equalsIgnoreCase(argument)) {
				return Optional.of(subArgument);
			}
			for (String alias : subArgument.getAliases()) {
				if (alias.equalsIgnoreCase(argument)) {
					return Optional.of(subArgument);
				}
			}
		}
		return Optional.empty();
	}
	
	public static class SubArgumentIndexOutOfBoundsException extends Exception {
		
		private static final long serialVersionUID = 8774540455399250414L;
		
	}
	
	public static void addSubArgumentsToCompletions(List<String> completions, SubArgument... subArguments) {
		for (SubArgument subArgument : subArguments) {
			completions.add(subArgument.getName());
			for (String alias : subArgument.getAliases()) {
				completions.add(alias);
			}
		}
	}
	
	public static void sendOnlyPlayerCommandMessage(CommandSender sender) {
		sender.sendMessage("This command can only be used as a player.");
	}
	
	public static boolean isPlayerElseLogOnlyPlayerCommandMessage(CommandSender sender) {
		if (sender instanceof Player) {
			return true;
		}
		sendOnlyPlayerCommandMessage(sender);
		return false;
	}
	
	public static boolean hasPermissionElseSendNoPermission(CommandSender sender, TypicalPermission permission) {
		if ((!(sender instanceof Player)) || permission.has(sender)) {
			return true;
		}
		sendNoPermission(sender);
		return false;
	}
	
	public static boolean hasPermissionElseSendNoPermission(CommandSender sender, String permission) {
		if ((!(sender instanceof Player)) || ((Player) sender).hasPermission(permission)) {
			return true;
		}
		sendNoPermission(sender);
		return false;
	}
	
	public static void sendNoPermission(CommandSender sender) {
		sender.sendMessage("You can't do that here.");
	}
	
	public static void sendPlayerNotOnline(CommandSender sender, String givenName) {
		sender.sendMessage(ChatColor.WHITE + givenName + ChatColor.RED + " is not online.");
	}
	
	public static void sendPlayerNotFound(CommandSender sender, String givenName) {
		sender.sendMessage(ChatColor.RED + "No player called " + ChatColor.WHITE + givenName + ChatColor.RED + " was found.");
	}
	
	/**
	 * @return The returned player identifier, if present, will exist
	 */
	public static @NotNull Optional<PlayerIdentifier> findPlayer(@SuppressWarnings("unused") CommandSender sender, String givenName, boolean onlyOnline, boolean prefixIsEnoughForOnlinePlayers) {
		// Check online players
		for (Player player : Bukkit.getOnlinePlayers()) {
			if (player.getName().equalsIgnoreCase(givenName)) {
				return Optional.of(PlayerIdentifier.getByPlayer(player));
			}
		}
		if (!onlyOnline) {
			Optional<PlayerIdentifier> knownOfflinePlayer = PlayerIdentifier.getByCaseInsensitiveName(givenName, true);
			if (knownOfflinePlayer.isPresent()) {
				return knownOfflinePlayer;
			}
			/*
			// Get the UUID from the known UUIDs from .dat files
			Map<String, Pair<String, UUID>> lowerCaseToOriginalCaseNamesAndUUIDs = PlayerUtils.loadLowerCaseToOriginalCasePlayerNameAndUUIDMap();
			Pair<String, UUID> pair = lowerCaseToOriginalCaseNamesAndUUIDs.get(givenName.toLowerCase());
			if (pair != null) {
				return Optional.of(PlayerIdentifier.getByUUID(pair.second()));
			}
			// Check offline players
			OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(givenName);
			if (offlinePlayer != null) {
				return Optional.of(PlayerIdentifier.getByOfflinePlayer(offlinePlayer));
			}
			*/
		}
		if (prefixIsEnoughForOnlinePlayers) {
			// Check online players whose names start with the given
			for (Player player : Bukkit.getOnlinePlayers()) {
				if (player.getName().toLowerCase().startsWith(givenName.toLowerCase())) {
					return Optional.of(PlayerIdentifier.getByPlayer(player));
				}
			}
		}
		// Get player from UUID string (disabled because unnecessary and ambiguous in the case of UUIDs that are valid UUIDs but do not represent an existing player or even a player at all
		/*try {
			return PlayerIdentifier.getByUUID(givenName, false);
		} catch (@SuppressWarnings("unused") Exception e) {}*/
		return Optional.empty();
	}
	
	/**
	 * @return The returned player identifier, if present, will exist
	 */
	public static @NotNull Optional<PlayerIdentifier> findPlayerElseSendNotFoundOrOnline(CommandSender sender, String givenName, boolean onlyOnline, boolean prefixIsEnoughForOnlinePlayers) {
		Optional<PlayerIdentifier> optionalFoundPlayer = findPlayer(sender, givenName, onlyOnline, prefixIsEnoughForOnlinePlayers);
		if (!optionalFoundPlayer.isPresent()) {
			if (onlyOnline) {
				sendPlayerNotOnline(sender, givenName);
			} else {
				sendPlayerNotFound(sender, givenName);
			}
		}
		return optionalFoundPlayer;
	}
	
	public static boolean isFoundPlayerSelf(CommandSender sender, Optional<PlayerIdentifier> optionalFoundPlayer) {
		if (optionalFoundPlayer.isPresent()) {
			return optionalFoundPlayer.get().represents(sender);
		}
		return false;
	}
	
}
