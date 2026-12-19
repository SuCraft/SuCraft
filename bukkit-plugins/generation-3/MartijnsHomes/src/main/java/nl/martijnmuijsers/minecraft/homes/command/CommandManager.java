package nl.martijnmuijsers.minecraft.homes.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.homes.event.PlayerNameHomeEvent;
import nl.martijnmuijsers.minecraft.homes.event.PlayerSetHomeEvent;
import nl.martijnmuijsers.minecraft.homes.event.PlayerTeleportToHomeEvent;
import nl.martijnmuijsers.minecraft.homes.home.HomeSlot;
import nl.martijnmuijsers.minecraft.homes.home.HomesManager;
import nl.martijnmuijsers.minecraft.homes.home.PlayerHomesList;
import nl.martijnmuijsers.minecraft.homes.home.SetHomeSlot;
import nl.martijnmuijsers.minecraft.homes.locale.Locale;
import nl.martijnmuijsers.minecraft.homes.main.MartijnsHomesPlugin;
import nl.martijnmuijsers.minecraft.homes.newmodule.NewModuleHomeWrapper;
import nl.martijnmuijsers.minecraft.homes.player.permission.MartijnsHomesPermission;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;
import nl.martijnmuijsers.util.minecraft.world.WorldDoesNotExistException;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;

public class CommandManager extends TypicalCommandManager {
	
	private static CommandManager instance;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}
	
	private CommandManager() {
		super(MartijnsHomesPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.HOME.name, (player, command, label, arguments) -> {
				PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
				PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
				if (arguments.length == 0) {
					Optional<? extends HomeSlot> optionalHomeSlot = homesList.getSlotByNumber(1);
					if (optionalHomeSlot.isPresent()) {
						HomeSlot homeSlot = optionalHomeSlot.get();
						if (homeSlot.isSet()) {
							CommandManager.instance().executeTeleportHome(player, (SetHomeSlot) homeSlot, null);
							return;
						}
					}
					Locale.sendYouDontHaveHome(player);
					return;
				}
				if (arguments.length >= 2 && MartijnsHomesPermission.HOME_OTHER.has(player)) {
					Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(player, arguments[0], false, true);
					if (optionalFoundPlayer.isPresent()) {
						PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
						PlayerHomesList foundPlayerHomesList = HomesManager.instance().getHomesList(foundPlayer);
						Optional<? extends HomeSlot> optionalHomeSlot = foundPlayerHomesList.getSlotByGivenString(arguments[1], true);
						if (optionalHomeSlot.isPresent()) {
							HomeSlot homeSlot = optionalHomeSlot.get();
							if (homeSlot.isSet()) {
								CommandManager.instance().executeTeleportHome(player, (SetHomeSlot) homeSlot, null);
								return;
							}
						}
						Locale.sendPlayerDoesntHaveHome(player, foundPlayer, arguments[1]);
						return;
					}
					return;
				}
				Optional<? extends HomeSlot> optionalHomeSlot = homesList.getSlotByGivenString(arguments[0], false);
				if (optionalHomeSlot.isPresent()) {
					HomeSlot homeSlot = optionalHomeSlot.get();
					if (homeSlot.isSet()) {
						CommandManager.instance().executeTeleportHome(player, (SetHomeSlot) homeSlot, null);
						return;
					}
				}
				if (MartijnsHomesPermission.HOME_OTHER.has(player)) {
					Optional<PlayerIdentifier> optionalFoundPlayer = findPlayer(player, arguments[0], false, true);
					if (optionalFoundPlayer.isPresent()) {
						PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
						PlayerHomesList foundPlayerHomesList = HomesManager.instance().getHomesList(foundPlayer);
						optionalHomeSlot = foundPlayerHomesList.getSlotByNumber(1);
						if (optionalHomeSlot.isPresent()) {
							HomeSlot homeSlot = optionalHomeSlot.get();
							if (homeSlot.isSet()) {
								CommandManager.instance().executeTeleportHome(player, (SetHomeSlot) homeSlot, null);
								return;
							}
						}
						Locale.sendPlayerDoesntHaveHome(player, foundPlayer);
						return;
					}
				}
				Locale.sendYouDontHaveHome(player, arguments[0]);
			}, (player, command, alias, arguments) -> {
				if (arguments.length == 1) {
					PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
					PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
					// Other players' names are not added at the moment
					return getTabCompletions(homesList, false);
				}
				// Other completions (like other players' homes) are not added at the moment
				return Collections.emptyList();
			}),
			
			TypicalCommand.createOnlyPlayer(CommandName.SET_HOME.name, (player, command, label, arguments) -> {
				PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
				PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
				if (arguments.length == 0) {
					Optional<? extends HomeSlot> optionalHomeSlot = homesList.getSlotByNumber(1);
					if (optionalHomeSlot.isPresent()) {
						CommandManager.instance().executeSetHome(player, optionalHomeSlot.get());
						return;
					}
					Locale.sendYouDontHaveHomeToSet(player);
					return;
				}
				if (arguments.length >= 2 && MartijnsHomesPermission.SET_HOME_OTHER.has(player)) {
					Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(player, arguments[0], false, false);
					if (optionalFoundPlayer.isPresent()) {
						PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
						PlayerHomesList foundPlayerHomesList = HomesManager.instance().getHomesList(foundPlayer);
						Optional<? extends HomeSlot> optionalHomeSlot = foundPlayerHomesList.getSlotByGivenString(arguments[1], false);
						if (optionalHomeSlot.isPresent()) {
							CommandManager.instance().executeSetHome(player, optionalHomeSlot.get());
							return;
						}
						Locale.sendPlayerDoesntHaveHomeToSet(player, foundPlayer, arguments[1]);
						return;
					}
					return;
				}
				Optional<? extends HomeSlot> optionalHomeSlot = homesList.getSlotByGivenString(arguments[0], false);
				if (optionalHomeSlot.isPresent()) {
					CommandManager.instance().executeSetHome(player, optionalHomeSlot.get());
					return;
				}
				if (MartijnsHomesPermission.SET_HOME_OTHER.has(player)) {
					Optional<PlayerIdentifier> optionalFoundPlayer = findPlayer(player, arguments[0], false, false);
					if (optionalFoundPlayer.isPresent()) {
						PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
						PlayerHomesList foundPlayerHomesList = HomesManager.instance().getHomesList(foundPlayer);
						optionalHomeSlot = foundPlayerHomesList.getSlotByNumber(1);
						if (optionalHomeSlot.isPresent()) {
							CommandManager.instance().executeSetHome(player, optionalHomeSlot.get());
							return;
						}
						Locale.sendPlayerDoesntHaveHomeToSet(player, foundPlayer);
						return;
					}
				}
				Locale.sendYouDontHaveHomeToSet(player, arguments[0]);
			}, (player, command, alias, arguments) -> {
				if (arguments.length == 1) {
					PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
					PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
					// Other players' names are not added at the moment
					return getTabCompletions(homesList, true);
				}
				//System.out.println("Arguments: " + Arrays.toString(arguments));
				// Other completions (like other players' homes) are not added at the moment
				return Collections.emptyList();
			}),
			
			TypicalCommand.create(CommandName.LIST_HOMES.name, (sender, command, label, arguments) -> {
				if (arguments.length == 0 || !MartijnsHomesPermission.LIST_HOMES.has(sender)) {
					if (!(sender instanceof Player)) {
						sender.sendMessage("Use /" + CommandName.LIST_HOMES.name + " <player>");
						return;
					}
					PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer((Player) sender);
					PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
					executeListHomes(sender, homesList);
					return;
				}
				Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(sender, arguments[0], false, true);
				if (optionalFoundPlayer.isPresent()) {
					PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
					PlayerHomesList foundPlayerHomesList = HomesManager.instance().getHomesList(foundPlayer);
					executeListHomes(sender, foundPlayerHomesList);
				}
			}),
			
			TypicalCommand.createOnlyPlayer(CommandName.NAME_HOME.name, (player, command, label, arguments) -> {
				if (arguments.length < 2) {
					player.sendMessage(ChatColor.GRAY + "/" + CommandName.NAME_HOME.name + " <num> <name>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Name your home");
					return;
				}
				PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
				PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
				Optional<? extends HomeSlot> optionalHomeSlot = homesList.getSlotByGivenString(arguments[0], false);
				if (optionalHomeSlot.isPresent()) {
					HomeSlot homeSlot = optionalHomeSlot.get();
					if (homeSlot.isSet()) {
						CommandManager.instance().executeNameHome(player, (SetHomeSlot) homeSlot, arguments[1]);
						return;
					}
				}
				Locale.sendYouDontHaveHome(player, arguments[0]);
			}, (player, command, alias, arguments) -> {
				if (arguments.length == 1) {
					PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
					PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
					return getTabCompletions(homesList, false);
				}
				return Collections.emptyList();
			}),
			
			TypicalCommand.create(CommandName.GRANT_HOMES.name, (sender, command, label, arguments) -> {
				if (arguments.length < 2) {
					sender.sendMessage(ChatColor.GRAY + "/" + CommandName.GRANT_HOMES.name + " <player> <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Give the player that amount of extra home slots");
					return;
				}
				Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(sender, arguments[0], false, false);
				if (optionalFoundPlayer.isPresent()) {
					PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
					int amount = 0;
					try {
						amount = Integer.parseInt(arguments[1]);
					} catch (@SuppressWarnings("unused") NumberFormatException e) {}
					if (amount <= 0) {
						sender.sendMessage(ChatColor.RED + "" + amount + " is not a valid amount of home slots to give");
						return;
					}
					PlayerHomesList homesList = HomesManager.instance().getHomesList(foundPlayer);
					homesList.addSlots(amount);
					HomesManager.instance().saveToDatabase(homesList);
					sender.sendMessage(foundPlayer.getNameOrUUIDString(true) + " was granted " + amount + " home slots.");
				}
			})
			
	};
	
	/**
	 * This method will check the necessary permissions and take appropriate action
	 * @param resultConsumer Will be given whether the teleport actually occurred
	 */
	public void executeTeleportHome(Player player, SetHomeSlot home, @Nullable Consumer<Boolean> resultConsumer) {
		if (!MartijnsHomesPermission.HOME.has(player)) {
			sendNoPermission(player);
			if (resultConsumer != null) {
				resultConsumer.accept(false);
			}
			return;
		}
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		boolean isOwn = playerIdentifier.equals(home.getPlayerIdentifier());
		if (!isOwn) {
			if (!MartijnsHomesPermission.HOME_OTHER.has(player)) {
				sendNoPermission(player);
				if (resultConsumer != null) {
					resultConsumer.accept(false);
				}
				return;
			}
			if (home.getPlayerIdentifier().getNameOrUUIDString(false).equalsIgnoreCase(HomesManager.martijnUsername)) {
				if (!MartijnsHomesPermission.HOME_MARTIJN.has(player)) {
					sendNoPermission(player);
					if (resultConsumer != null) {
						resultConsumer.accept(false);
					}
					return;
				}
			}
		}
		if (isOwn) {
			HomesManager.instance().updateLoadingHomesDueToTeleportOrSetOwnHome(playerIdentifier, home);
		}
		try {
			Location location = home.getLocation();
			Bukkit.getPluginManager().callEvent(new PlayerTeleportToHomeEvent(player, home));
			Bukkit.getPluginManager().callEvent(new org.sucraft.modules.homes.event.PlayerTeleportToHomeEvent(player, new NewModuleHomeWrapper(home)));
			WorldUtils.teleport(player, location, MartijnsHomesPlugin.instance(), true, true, true, true, player, result -> {
				if (result) {
					if (isOwn) {
						logger.info(player.getName() + " teleported to their home " + ChatColor.stripColor(home.getColoredName()));
						// Replaced by SuCraft-HomeQuotes
//						Locale.sendHomeQuote(player);
					} else {
						logger.info(player.getName() + " teleported to the home " + ChatColor.stripColor(home.getColoredName()) + " of " + home.getPlayerIdentifier().getNameOrUUIDString(false));
						player.sendMessage(ChatColor.GRAY + "Teleported to home " + home.getColoredName() + ChatColor.GRAY + " of " + ChatColor.WHITE + home.getPlayerIdentifier().getNameOrUUIDString(false) + ChatColor.GRAY + ".");
					}
					if (resultConsumer != null) {
						resultConsumer.accept(true);
					}
					return;
				}
				if (isOwn) {
					logger.info(player.getName() + " tried to teleport to their home " + ChatColor.stripColor(home.getColoredName()) + ", but the teleport was blocked by a blocker");
				} else {
					logger.info(player.getName() + " tried to teleport to the home " + ChatColor.stripColor(home.getColoredName()) + " of " + home.getPlayerIdentifier().getNameOrUUIDString(false) + ", but the teleport was blocked by a blocker");
				}
				if (resultConsumer != null) {
					resultConsumer.accept(false);
				}
				return;
			});
			return;
		} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {
			if (isOwn) {
				logger.info(player.getName() + " tried to teleport to their home " + ChatColor.stripColor(home.getColoredName()) + ", but the world ('" + home.getLocationCoordinates().worldName + "') was not found");
			} else {
				logger.info(player.getName() + " tried to teleport to the home " + ChatColor.stripColor(home.getColoredName()) + " of " + home.getPlayerIdentifier().getNameOrUUIDString(false) + ", but the world ('" + home.getLocationCoordinates().worldName + "') was not found");
			}
			player.sendMessage(ChatColor.WHITE + "The home is in a parallel universe and could not be reached.");
			if (resultConsumer != null) {
				resultConsumer.accept(false);
			}
			return;
		}
	}
	
	/**
	 * This method will check the necessary permissions and take appropriate action
	 */
	public void executeSetHome(Player player, HomeSlot home) {
		if (!MartijnsHomesPermission.SET_HOME.has(player)) {
			sendNoPermission(player);
			return;
		}
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		boolean isOwn = playerIdentifier.equals(home.getPlayerIdentifier());
		if (!isOwn) {
			if (!MartijnsHomesPermission.SET_HOME_OTHER.has(player)) {
				sendNoPermission(player);
				return;
			}
			if (home.getPlayerIdentifier().getNameOrUUIDString(false).equalsIgnoreCase(HomesManager.martijnUsername)) {
				if (!MartijnsHomesPermission.SET_HOME_MARTIJN.has(player)) {
					sendNoPermission(player);
					return;
				}
			}
		}
		if (isOwn && !MartijnsHomesPermission.NO_HOME_SET_DELAY.has(player) && !home.canBeSetAccordingToDelayInterval()) {
			player.sendMessage(HomesManager.inSetDelayMessage);
			return;
		}
		if (isOwn) {
			HomesManager.instance().unloadRadiusAroundHome(home);
		}
		Bukkit.getPluginManager().callEvent(new PlayerSetHomeEvent(player, home));
		String oldHomeString = home.toString();
		home.set(LocationCoordinates.getByLocation(player.getLocation()));
		PlayerHomesList homesList = HomesManager.instance().getHomesList(home.getPlayerIdentifier());
		HomesManager.instance().saveToDatabase(homesList);
		HomeSlot updatedHome = homesList.getSlotByNumber(home.getNumber()).get();
		String newHomeString = updatedHome.toString();
		if (isOwn) {
			logger.info(player.getName() + " Set their home " + oldHomeString + " to " + newHomeString);
			String message = ChatColor.GRAY + "Set home " + updatedHome.getColoredName() + ChatColor.GRAY + "!";
			if (homesList.getSetHomesStream().count() <= 2) {
				String nameCommandString = "";
				if (updatedHome instanceof SetHomeSlot setUpdatedHome) {
					if (setUpdatedHome.getName().isPresent()) {
						nameCommandString = ChatColor.WHITE + "/" + CommandName.HOME.name + " " + setUpdatedHome.getName().get() + ChatColor.GRAY + " or ";
					}
				}
				String numberCommandString = ChatColor.WHITE + "/" + CommandName.HOME.name + (updatedHome.getNumber() == 1 ? "" : " " + updatedHome.getNumber());
				message += " You can now use " + nameCommandString + numberCommandString + ChatColor.GRAY + " to come here.";
			}
			player.sendMessage(message);
			if (updatedHome instanceof SetHomeSlot setUpdatedHome) {
				HomesManager.instance().updateLoadingHomesDueToTeleportOrSetOwnHome(playerIdentifier, setUpdatedHome);
			}
		} else {
			logger.info(player.getName() + " Set the home " + oldHomeString + " of " + home.getPlayerIdentifier().getNameOrUUIDString(false) + " to " + newHomeString);
			player.sendMessage(ChatColor.GRAY + "Set home " + updatedHome.getColoredName() + ChatColor.GRAY + " of " + ChatColor.WHITE + updatedHome.getPlayerIdentifier().getNameOrUUIDString(false) + ChatColor.GRAY + ".");
		}
	}
	
	/**
	 * This method will check the necessary permissions and take appropriate action
	 */
	public void executeNameHome(Player player, SetHomeSlot home, String name) {
		if (!MartijnsHomesPermission.NAME_HOME.has(player)) {
			sendNoPermission(player);
			return;
		}
		try {
			Integer.parseInt(name);
			player.sendMessage(ChatColor.WHITE + "You can't use a number as a home name.");
			return;
		} catch (@SuppressWarnings("unused") Exception e) {}
		PlayerIdentifier playerIdentifier = home.getPlayerIdentifier();
		PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
		Optional<? extends SetHomeSlot> optionalExistingHomeWithName = homesList.getSlotByFullNameIgnoreCase(name);
		if (optionalExistingHomeWithName.isPresent()) {
			SetHomeSlot existingHomeWithName = optionalExistingHomeWithName.get();
			if (existingHomeWithName.getNumber() == home.getNumber()) {
				player.sendMessage(ChatColor.GRAY + "The home is already called " + ChatColor.WHITE + name + ChatColor.GRAY + "!");
			} else {
				player.sendMessage(ChatColor.GRAY + "You can't use a home name for two homes: your home " + ChatColor.WHITE + existingHomeWithName.getNumber() + ChatColor.GRAY + " already has the name " + ChatColor.WHITE + name + ChatColor.GRAY + ".");
			}
			return;
		}
		Bukkit.getPluginManager().callEvent(new PlayerNameHomeEvent(player, home, name));
		logger.info(player.getName() + " (re)named the home " + home + " to '" + name + "'");
		home.setName(Optional.of(name));
		HomesManager.instance().saveToDatabase(homesList);
		player.sendMessage(ChatColor.GRAY + "The name of home " + ChatColor.WHITE + home.getNumber() + ChatColor.GRAY + " is now " + ChatColor.WHITE + name + ChatColor.GRAY + "!");
	}
	
	/**
	 * This method will check the necessary permissions and take appropriate action
	 */
	public static void executeListHomes(CommandSender sender, PlayerHomesList homesList) {
		if (!MartijnsHomesPermission.LIST_HOMES.has(sender)) {
			sendNoPermission(sender);
			return;
		}
		boolean isOwn;
		if (sender instanceof Player) {
			isOwn = PlayerIdentifier.getByPlayer((Player) sender).equals(homesList.getPlayerIdentifier());
		} else {
			isOwn = false;
		}
		if (!isOwn) {
			if (!MartijnsHomesPermission.LIST_HOMES_OTHER.has(sender)) {
				sendNoPermission(sender);
				return;
			}
			if (homesList.getPlayerIdentifier().getNameOrUUIDString(false).equalsIgnoreCase(HomesManager.martijnUsername)) {
				if (!MartijnsHomesPermission.LIST_HOMES_MARTIJN.has(sender)) {
					sendNoPermission(sender);
					return;
				}
			}
		}
		if (isOwn) {
			Locale.sendOwnHomesList((Player) sender, homesList);
		} else {
			Locale.sendOtherHomesList(sender, homesList);
		}
	}
	
	public static List<String> getTabCompletions(PlayerHomesList homesList, boolean includeUnsetHomes) {
		List<String> completions = new ArrayList<>();
		for (HomeSlot homeSlot : homesList.getSlots()) {
			if (homeSlot.isSet() || includeUnsetHomes) {
				completions.add("" + homeSlot.getNumber());
			}
			if (homeSlot.isSet()) {
				SetHomeSlot setHomeSlot = (SetHomeSlot) homeSlot;
				if (setHomeSlot.hasName()) {
					completions.add(setHomeSlot.getName().get());
				}
			}
		}
		//System.out.println(completions + " for " + homesList.getNumberOfSlots());
		return completions;
	}
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
}
