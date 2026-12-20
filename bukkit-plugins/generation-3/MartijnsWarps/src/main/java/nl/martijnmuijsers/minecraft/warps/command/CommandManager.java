package nl.martijnmuijsers.minecraft.warps.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bukkit.inventory.ItemStack;

import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.warps.locale.Locale;
import nl.martijnmuijsers.minecraft.warps.main.MartijnsWarpsPlugin;
import nl.martijnmuijsers.minecraft.warps.warp.KeepLoaded;
import nl.martijnmuijsers.minecraft.warps.warp.OverviewVisibility;
import nl.martijnmuijsers.minecraft.warps.warp.Warp;
import nl.martijnmuijsers.minecraft.warps.warp.WarpsManager;
import nl.martijnmuijsers.util.minecraft.command.SubArgument;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.item.ItemDescription;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;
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
		super(MartijnsWarpsPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.WARP.name, (player, command, label, arguments) -> {
				WarpsManager.instance().executeWarpCommand(player, arguments);
			}, (player, command, alias, arguments) -> {
				if (arguments.length <= 1) {
					return WarpsManager.instance().getVisibleWarps(player).stream().flatMap(warp -> warp.getAliases().orElse(Collections.emptyList()).stream()).collect(Collectors.toList());
				}
				return Collections.emptyList();
			}),
			
			TypicalCommand.createOnlyPlayer(CommandName.SET_WARP.name, (player, command, label, arguments) -> {
				Optional<SubArgument> optionalSubArgument = arguments.length >= 2 ? getSubArgument(arguments[0], MartijnsWarpsSubArgument.SET_WARP) : Optional.empty();
				if (!optionalSubArgument.isPresent()) {
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_CREATE.getName() + " <id>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Create a warp here");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_ALIASES.getName() + " <id> [alias1] [alias2] ..." + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set a warp's aliases (aliases cannot contain spaces)");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_OVERVIEW_VISIBILITY.getName() + " <id> <" + String.join("|", Arrays.stream(OverviewVisibility.values()).map(OverviewVisibility::name).collect(Collectors.toList())) + ">" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set a warp's visibility");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_DISPLAY_ORDER_INDEX.getName() + " <id> <index>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set a warp's display order index");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_DISPLAY_NAME.getName() + " <id> <name>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set a warp's display name (can contain spaces)");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_DISPLAY_ITEM.getName() + " <id>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set a warp's display item to the currently held item, or clear if holding air");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_DISPLAY_LORE.getName() + " <id> <line number> <line>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set a warp's lore line");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_DISPLAY_LORE.getName() + " <id> <line number> clear" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Clear a warp's lore line");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_LOCATION.getName() + " <id>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set a warp's location to here");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_KEEP_LOADED.getName() + " <id> <" + String.join("|", Arrays.stream(KeepLoaded.values()).map(KeepLoaded::name).collect(Collectors.toList())) + ">" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set whether a warp stays loaded");
					player.sendMessage(ChatColor.WHITE + "/" + CommandName.SET_WARP.name + " " + MartijnsWarpsSubArgument.SET_WARP_KEEP_LOADED_RADIUS.getName() + " <id> <radius>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Set a warp's radius to keep loaded (or clear the warp's already set radius, by giving a negative input)");
					return;
				}
				SubArgument subArgument = optionalSubArgument.get();
				Optional<Warp> optionalWarp = WarpsManager.instance().getWarpById(arguments[1]);
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_CREATE) {
					if (optionalWarp.isPresent()) {
						player.sendMessage(ChatColor.GRAY + "Warp " + ChatColor.WHITE + arguments[1] + ChatColor.GRAY + " already exists.");
						return;
					}
					Warp warp = new Warp(arguments[1], LocationCoordinates.getByLocation(player.getLocation()));
					WarpsManager.instance().addWarp(warp);
					Locale.sendWarpCreated(player, warp);
					Locale.warnIfWarpIsIncomplete(player, warp);
					return;
				}
				if (!optionalWarp.isPresent()) {
					player.sendMessage(ChatColor.GRAY + "Warp " + ChatColor.WHITE + arguments[1] + ChatColor.GRAY + " doesn't exist.");
					return;
				}
				Warp warp = optionalWarp.get();
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_ALIASES) {
					List<String> aliases = new ArrayList<>();
					for (int i = 2; i < arguments.length; i++) {
						aliases.add(arguments[i]);
					}
					warp.setAliases(Optional.of(aliases));
					WarpsManager.instance().saveToDatabase(warp);
					WarpsManager.instance().recalculateWarpsByIdOrLowerCaseAlias();
					Locale.sendWarpUpdated(player, warp);
					Locale.warnIfWarpIsIncomplete(player, warp);
					return;
				}
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_OVERVIEW_VISIBILITY) {
					if (arguments.length < 3) {
						player.sendMessage(ChatColor.GRAY + "You must specify a visibility.");
						return;
					}
					OverviewVisibility visibility = null;
					try {
						visibility = OverviewVisibility.valueOf(arguments[2].toUpperCase());
					} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
					if (visibility == null) {
						player.sendMessage(ChatColor.WHITE + arguments[2] + ChatColor.GRAY + " is not a valid visibility.");
						return;
					}
					warp.setOverviewVisibility(Optional.of(visibility));
					WarpsManager.instance().saveToDatabase(warp);
					Locale.sendWarpUpdated(player, warp);
					Locale.warnIfWarpIsIncomplete(player, warp);
					return;
				}
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_DISPLAY_ORDER_INDEX) {
					if (arguments.length < 3) {
						player.sendMessage(ChatColor.GRAY + "You must specify an order index.");
						return;
					}
					try {
						long displayOrderIndex = Long.parseLong(arguments[2]);
						warp.setDisplayOrderIndex(Optional.of(displayOrderIndex));
						WarpsManager.instance().saveToDatabase(warp);
						Locale.sendWarpUpdated(player, warp);
						Locale.warnIfWarpIsIncomplete(player, warp);
					} catch (@SuppressWarnings("unused") NumberFormatException e) {
						player.sendMessage(ChatColor.WHITE + arguments[2] + ChatColor.GRAY + " is not a valid display order index.");
					}
					return;
				}
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_DISPLAY_NAME) {
					if (arguments.length < 3) {
						player.sendMessage(ChatColor.GRAY + "You must specify a name.");
						return;
					}
					String displayName = StringUtils.concatenateSpaced(arguments, 2);
					if (!displayName.startsWith("&")) {
						displayName = ChatColor.WHITE + displayName;
					}
					displayName = ChatColor.translateAlternateColorCodes('&', displayName);
					warp.setDisplayName(Optional.of(displayName));
					WarpsManager.instance().saveToDatabase(warp);
					WarpsManager.instance().recalculateWarpsByIdOrLowerCaseAlias();
					Locale.sendWarpUpdated(player, warp);
					Locale.warnIfWarpIsIncomplete(player, warp);
					return;
				}
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_DISPLAY_ITEM) {
					ItemStack itemStack = player.getInventory().getItemInMainHand();
					if (itemStack == null || itemStack.getType().isAir()) {
						warp.setDisplayItemDescription(Optional.empty());
					} else {
						warp.setDisplayItemDescription(Optional.of(ItemDescription.getByItemStack(itemStack)));
					}
					WarpsManager.instance().saveToDatabase(warp);
					Locale.sendWarpUpdated(player, warp);
					Locale.warnIfWarpIsIncomplete(player, warp);
					return;
				}
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_DISPLAY_LORE) {
					if (arguments.length < 3) {
						player.sendMessage(ChatColor.GRAY + "You must specify some line index.");
						return;
					}
					try {
						int lineIndex = Integer.parseInt(arguments[2]);
						if (lineIndex > 20 || lineIndex < 0) {
							throw new IllegalArgumentException();
						}
						if (arguments.length < 4) {
							player.sendMessage(ChatColor.GRAY + "You must specify some line content or 'clear'.");
							return;
						}
						String lineContent = StringUtils.concatenateSpaced(arguments, 3);
						boolean clearLine = lineContent.trim().equals("clear");
						if (!clearLine) {
							if (!lineContent.isBlank() && !lineContent.startsWith("&")) {
								lineContent = ChatColor.GRAY + lineContent;
							}
							lineContent = ChatColor.translateAlternateColorCodes('&', lineContent);
						}
						List<String> newLoreLines = warp.getDisplayLore().orElse(new ArrayList<>());
						if (clearLine) {
							if (lineIndex < newLoreLines.size()) {
								newLoreLines.set(lineIndex, "");
							}
						} else {
							while (newLoreLines.size() <= lineIndex) {
								newLoreLines.add("");
							}
							newLoreLines.set(lineIndex, lineContent);
						}
						while (!newLoreLines.isEmpty() && newLoreLines.get(newLoreLines.size()-1).isEmpty()) {
							newLoreLines.remove(newLoreLines.size()-1);
						}
						warp.setDisplayLore(Optional.of(newLoreLines));
						WarpsManager.instance().saveToDatabase(warp);
						Locale.sendWarpUpdated(player, warp);
						Locale.warnIfWarpIsIncomplete(player, warp);
					} catch (@SuppressWarnings("unused") NumberFormatException e) {
						player.sendMessage(ChatColor.WHITE + arguments[2] + ChatColor.GRAY + " is not a valid line index.");
					}
					return;
				}
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_LOCATION) {
					if (WarpsManager.keepWarpsLoaded) { 
						WarpsManager.instance().unloadRadiusAroundWarp(warp);
					}
					warp.setLocation(LocationCoordinates.getByLocation(player.getLocation()));
					if (WarpsManager.keepWarpsLoaded && warp.getKeepLoaded().isPresent() && warp.getKeepLoaded().get() == KeepLoaded.ALWAYS) {
						WarpsManager.instance().loadRadiusAroundWarp(warp);
					}
					WarpsManager.instance().saveToDatabase(warp);
					Locale.sendWarpUpdated(player, warp);
					Locale.warnIfWarpIsIncomplete(player, warp);
					return;
				}
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_KEEP_LOADED) {
					if (arguments.length < 3) {
						player.sendMessage(ChatColor.GRAY + "You must specify whether to keep the warp loaded.");
						return;
					}
					KeepLoaded keepLoaded = null;
					try {
						keepLoaded = KeepLoaded.valueOf(arguments[2].toUpperCase());
					} catch (@SuppressWarnings("unused") IllegalArgumentException e) {}
					if (keepLoaded == null) {
						player.sendMessage(ChatColor.WHITE + arguments[2] + ChatColor.GRAY + " is not a valid keep loaded condition.");
						return;
					}
					if (WarpsManager.keepWarpsLoaded) { 
						WarpsManager.instance().unloadRadiusAroundWarp(warp);
					}
					warp.setKeepLoaded(Optional.of(keepLoaded));
					if (WarpsManager.keepWarpsLoaded && keepLoaded == KeepLoaded.ALWAYS) {
						WarpsManager.instance().loadRadiusAroundWarp(warp);
					}
					WarpsManager.instance().saveToDatabase(warp);
					Locale.sendWarpUpdated(player, warp);
					Locale.warnIfWarpIsIncomplete(player, warp);
					return;
				}
				if (subArgument == MartijnsWarpsSubArgument.SET_WARP_KEEP_LOADED_RADIUS) {
					if (arguments.length < 3) {
						player.sendMessage(ChatColor.GRAY + "You must specify a radius.");
						return;
					}
					try {
						int keepLoadedRadius = Integer.parseInt(arguments[2]);
						if (WarpsManager.keepWarpsLoaded) {
							WarpsManager.instance().unloadRadiusAroundWarp(warp);
						}
						warp.setKeepLoadedRadius(keepLoadedRadius < 0 ? Optional.empty() : Optional.of(keepLoadedRadius));
						if (WarpsManager.keepWarpsLoaded && warp.getKeepLoaded().isPresent() && warp.getKeepLoaded().get() == KeepLoaded.ALWAYS) {
							WarpsManager.instance().loadRadiusAroundWarp(warp);
						}
						WarpsManager.instance().saveToDatabase(warp);
						Locale.sendWarpUpdated(player, warp);
						Locale.warnIfWarpIsIncomplete(player, warp);
					} catch (@SuppressWarnings("unused") NumberFormatException e) {
						player.sendMessage(ChatColor.WHITE + arguments[2] + ChatColor.GRAY + " is not a valid radius.");
					}
					return;
				}
			}, (player, command, alias, arguments) -> {
				if (arguments.length == 1) {
					return Arrays.stream(MartijnsWarpsSubArgument.SET_WARP).map(SubArgument::getName).collect(Collectors.toList());
				} else if (arguments.length == 2) {
					return WarpsManager.instance().getWarps().stream().map(Warp::getId).collect(Collectors.toList());
				}
				return Collections.emptyList();
			}),
			
			TypicalCommand.createOnlyPlayer(CommandName.REMOVE_WARP.name, (player, command, label, arguments) -> {
				Optional<Warp> warp = WarpsManager.instance().getWarpByGivenArguments(arguments);
				if (!warp.isPresent()) {
					Locale.sendNoWarpExists(player, String.join(" ", arguments));
					return;
				}
				WarpsManager.instance().removeWarp(warp.get());
			}, (player, command, alias, arguments) -> WarpsManager.instance().getWarps().stream().map(Warp::getId).collect(Collectors.toList())),
			
			TypicalCommand.createOnlyPlayer(CommandName.SPAWN.name, (player, command, label, arguments) -> {
				WarpsManager.instance().executeWarpCommand(player, WarpsManager.spawnWarpName);
			}, TabCompletion.EMPTY)
			
	};
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
}
