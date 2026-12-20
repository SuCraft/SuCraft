package nl.martijnmuijsers.minecraft.teleport.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.teleport.call.Call;
import nl.martijnmuijsers.minecraft.teleport.call.CallManager;
import nl.martijnmuijsers.minecraft.teleport.main.MartijnsTeleportPlugin;
import nl.martijnmuijsers.minecraft.teleport.player.permission.MartijnsTeleportPermission;
import nl.martijnmuijsers.minecraft.teleport.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.teleport.tplast.LastLogoutLocationManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.minecraft.block.BlockCoordinates;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.player.PlayerUtils;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;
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
		super(MartijnsTeleportPlugin.instance());
	}
	
	public static TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.CALL.name, (player, command, label, arguments) -> {
				CallManager.instance().executeCallCommand(player, arguments);
			}, TabCompletion.ONLINE_PLAYERS_EXCEPT_SELF),
			
			TypicalCommand.createOnlyPlayer(CommandName.BRING.name, (player, command, label, arguments) -> {
				CallManager.instance().executeBringCommand(player, arguments);
			}, (player, command, alias, arguments) -> {
				PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
				List<String> completions = new ArrayList<>();
				List<Call> existingCalls = CallManager.instance().calls.get(playerIdentifier);
				if (existingCalls != null) {
					for (Call call : existingCalls) {
						call.getFrom().getName(true).ifPresent(completions::add);
					}
					if (existingCalls.size() > 1) {
						completions.add(CallManager.bringEveryoneSubArgument);
					}
				}
				return completions;
			}),
			
			TypicalCommand.createOnlyPlayer(CommandName.TELEPORT.name, (player, command, label, arguments) -> {
				if (!MartijnsTeleportPermission.TELEPORT.has(player)) {
					CallManager.instance().executeCallCommand(player, arguments);
					return;
				}
				if (arguments.length == 0) {
					player.sendMessage(ChatColor.WHITE + "/tp <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Teleport to a player");
					if (MartijnsTeleportPermission.TELEPORT_OTHER.has(player)) {
						player.sendMessage(ChatColor.WHITE + "/tphere <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Teleport a player to you");
						player.sendMessage(ChatColor.WHITE + "/tp <player1> <player2>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Teleport a player to another player");
					}
					if (MartijnsTeleportPermission.TELEPORT_COORDINATES.has(player)) {
						player.sendMessage(ChatColor.WHITE + "/tp <x>,<y>,<z>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Teleport to coordinates");
					}
					return;
				}
				if (MartijnsTeleportPermission.TELEPORT_COORDINATES.has(player)) {
					try {
						String[] split = arguments[0].split("\\,");
						if (split.length == 3) {
							double x = Double.parseDouble(split[0]);
							double y = Double.parseDouble(split[1]);
							double z = Double.parseDouble(split[2]);
							// Doesn't use safer location
							WorldUtils.teleport(player, new Location(player.getWorld(), x, y, z, player.getLocation().getYaw(), player.getLocation().getPitch()), MartijnsTeleportPlugin.instance(), false, true, false, false, player, result -> {
								if (result) {
									CommandManager.instance().logger.info(player.getName() + " teleported to coordinates " + x + " , " + y + " , " + z + " in world '" + player.getWorld().getName() + "'");
								} else {
									CommandManager.instance().logger.info(player.getName() + " tried to teleport to coordinates " + x + " , " + y + " , " + z + " in world '" + player.getWorld().getName() + "', but the teleport was blocked by a blocker");
								}
							});
							return;
						}
					} catch (@SuppressWarnings("unused") Exception e) {}
				}
				Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(player, arguments[0], true, true);
				if (!optionalFoundPlayer.isPresent()) {
					return;
				}
				if (arguments.length > 1 && MartijnsTeleportPermission.TELEPORT_OTHER.has(player)) {
					Optional<PlayerIdentifier> optionalFoundOtherPlayer = findPlayerElseSendNotFoundOrOnline(player, arguments[1], true, true);
					if (!optionalFoundOtherPlayer.isPresent()) {
						return;
					}
					if (optionalFoundPlayer.get().equals(optionalFoundOtherPlayer.get())) {
						player.sendMessage(ChatColor.RED + "You can't teleport a player to themselves.");
						return;
					}
					try {
						CommandManager.instance().executeTeleportPlayerToPlayer(player, optionalFoundPlayer.get().getPlayer(), optionalFoundOtherPlayer.get().getPlayer());
						return;
					} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
				}
				if (PlayerIdentifier.getByPlayer(player).equals(optionalFoundPlayer.get())) {
					player.sendMessage(ChatColor.RED + "You can't teleport to yourself, you might get stuck in a singularity!");
					return;
				}
				try {
					CommandManager.instance().executeTeleportPlayerToPlayer(player, player, optionalFoundPlayer.get().getPlayer());
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			}, TabCompletion.ONLINE_PLAYERS_EXCEPT_SELF),
			
			TypicalCommand.createOnlyPlayer(CommandName.TELEPORT_HERE.name, (player, command, label, arguments) -> {
				if (arguments.length == 0) {
					player.sendMessage(ChatColor.WHITE + "/tphere <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Teleport a player to you");
					return;
				}
				Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(player, arguments[0], true, true);
				if (!optionalFoundPlayer.isPresent()) {
					return;
				}
				if (PlayerIdentifier.getByPlayer(player).equals(optionalFoundPlayer.get())) {
					player.sendMessage(ChatColor.RED + "You are already here, in the now and present.");
					return;
				}
				try {
					CommandManager.instance().executeTeleportPlayerToPlayer(player, optionalFoundPlayer.get().getPlayer(), player);
				} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			}, TabCompletion.ONLINE_PLAYERS_EXCEPT_SELF),
			
			TypicalCommand.createOnlyPlayer(CommandName.TELEPORT_TO_LAST_LOGOUT_LOCATION.name, (player, command, label, arguments) -> {
				if (arguments.length == 0) {
					player.sendMessage(ChatColor.WHITE + "/tplast <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Teleport to someone's last logout location");
					return;
				}
				Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(player, arguments[0], false, false);
				if (!optionalFoundPlayer.isPresent()) {
					return;
				}
				Optional<Location> optionalLastLogoutLocation = LastLogoutLocationManager.instance().getLastLogoutLocation(optionalFoundPlayer.get());
				if (!optionalLastLogoutLocation.isPresent()) {
					CommandManager.instance().logger.info(player.getName() + " tried to teleport to the last logout location of " + optionalFoundPlayer.get().getNameOrUUIDString(true) + " (query: '" + arguments[0] + "'), but it is unknown");
					player.sendMessage(ChatColor.WHITE + "The last logout location of " + optionalFoundPlayer.get().getNameOrUUIDString(true) + " is unknown.");
					return;
				}
				WorldUtils.teleport(player, optionalLastLogoutLocation.get(), MartijnsTeleportPlugin.instance(), true, true, true, true, player, result -> {
					if (result) {
						CommandManager.instance().logger.info(player.getName() + " teleported to the last logout location of " + optionalFoundPlayer.get().getNameOrUUIDString(true) + " (query: '" + arguments[0] + "'), which is " + optionalLastLogoutLocation.get());
					} else {
						CommandManager.instance().logger.info(player.getName() + " tried to teleport to the last logout location of " + optionalFoundPlayer.get().getNameOrUUIDString(true) + " (query: '" + arguments[0] + "'), which is " + optionalLastLogoutLocation.get() + ", but the teleport was blocked by a blocker");
					}
				});
			}, TabCompletion.ONLINE_PLAYERS),
			
			TypicalCommand.createOnlyPlayer(CommandName.PUT.name, (player, command, label, arguments) -> {
				Block targetBlock = player.getTargetBlockExact(1000, FluidCollisionMode.NEVER);
				if (targetBlock == null) {
					targetBlock = player.getTargetBlockExact(1000, FluidCollisionMode.SOURCE_ONLY);
				}
				if (targetBlock == null) {
					targetBlock = player.getTargetBlockExact(1000, FluidCollisionMode.ALWAYS);
				}
				if (targetBlock == null) {
					return;
				}
				Location location = targetBlock.getLocation();
				// Doesn't use safer location
				//WorldUtils.teleport(player, location, MartijnsTeleportPlugin.instance(), false, true, false, false);
				// Actually, let's use a safer location, otherwise will fall off wall edges all the time
				BlockCoordinates targetBlockCoordinates = BlockCoordinates.getByBlock(targetBlock);
				WorldUtils.teleport(player, location, MartijnsTeleportPlugin.instance(), true, true, false, false, player, result -> {
					if (result) {
						CommandManager.instance().logger.info(player.getName() + " put themselves to the block " + targetBlockCoordinates);
					} else {
						CommandManager.instance().logger.info(player.getName() + " tried to put themselves to the block " + targetBlockCoordinates + ", but the teleport was blocked by a blocker");
					}
				});
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.BLOCK_TELEPORTS.name, (player, command, label, arguments) -> {
				Setting<Boolean> blockingTeleportsSetting = PlayerSettingsManager.instance().getPlayerSettings(player).getBlockingTeleports();
				blockingTeleportsSetting.set(!blockingTeleportsSetting.get());
				if (blockingTeleportsSetting.get()) {
					CommandManager.instance().logger.info(player.getName() + " is now blocking teleports");
					player.sendMessage(ChatColor.WHITE + "You are now blocking teleports.");
				} else {
					CommandManager.instance().logger.info(player.getName() + " is no longer blocking teleports");
					player.sendMessage(ChatColor.GREEN + "You are no longer blocking teleports.");
				}
			}, TabCompletion.EMPTY),
			
			TypicalCommand.createOnlyPlayer(CommandName.ALLOW_ALL_CALLS.name, (player, command, label, arguments) -> {
				Setting<Boolean> allowingAllCallsSetting = PlayerSettingsManager.instance().getPlayerSettings(player).getAllowingAllCalls();
				allowingAllCallsSetting.set(!allowingAllCallsSetting.get());
				if (allowingAllCallsSetting.get()) {
					CommandManager.instance().logger.info(player.getName() + " is now allowing all calls");
					player.sendMessage(ChatColor.WHITE + "You are now allowing all calls.");
				} else {
					CommandManager.instance().logger.info(player.getName() + " is no longer allowing all calls");
					player.sendMessage(ChatColor.WHITE + "You are no longer allowing all calls.");
				}
			}, TabCompletion.EMPTY)
			
	};
	
	public void executeTeleportPlayerToPlayer(Player executor, Player teleported, Player to) {
		if (
				!MartijnsTeleportPermission.OVERRIDE_BLOCK_TELEPORTS.has(executor)
				&& !(
						TrustListsManager.instance().getPeopleList(to).getTrustOptionOrDefault(executor, TrustOptionKey.TELEPORT_WITHOUT_CONFIRM)
						&& TrustListsManager.instance().getPeopleList(to).getTrustOptionOrDefault(teleported, TrustOptionKey.TELEPORT_WITHOUT_CONFIRM)
				)
		) {
			if (!teleported.equals(executor) && PlayerSettingsManager.instance().getPlayerSettings(teleported).getBlockingTeleports().get()) {
				logger.info(executor.getName() + " tried teleporting " + teleported.getName() + " to " + to.getName() + " but the teleported person (" + teleported.getName() + ") is blocking teleports");
				CallManager.instance().executeCall(executor, to);
				//sendBlockingTeleport(executor, teleported);
				return;
			}
			if (!to.equals(executor) && PlayerSettingsManager.instance().getPlayerSettings(to).getBlockingTeleports().get()) {
				sendBlockingTeleport(executor, to);
				if (teleported.equals(executor)) {
					logger.info(executor.getName() + " tried teleporting to " + to.getName() + " but the destination (" + to.getName() + ") is blocking teleports");
					executor.sendMessage(ChatColor.WHITE + "You can use /call to teleport to them instead.");
				} else {
					logger.info(executor.getName() + " tried teleporting " + teleported.getName() + " to " + to.getName() + " but the destination (" + to.getName() + ") is blocking teleports");
				}
				return;
			}
		}
		WorldUtils.teleport(teleported, to.getLocation(), MartijnsTeleportPlugin.instance(), true, true, true, true, teleported, result -> {
			if (result) {
				if (executor.equals(teleported)) {
					logger.info(executor.getName() + " teleported to " + to.getName());
					if (!PlayerSettingsManager.instance().getPlayerSettings(to).getAllowingAllCalls().get()) {
						if (PlayerSettingsManager.instance().getPlayerSettings(to).getBlockingTeleports().get()) {
							if (!MartijnsTeleportPermission.IGNORE_TELEPORTING_TO_PLAYER_THAT_IS_BLOCKING_TELEPORTS_MESSAGE.has(executor)) {
								executor.sendMessage(ChatColor.GRAY + "Note: " + to.getName() + " is blocking teleports.");
							}
						} else {
							if (!MartijnsTeleportPermission.CAN_BE_TELEPORTED_TO_WITHOUT_SHOULD_USE_CALL_MESSAGE.has(executor)) {
								if (!MartijnsTeleportPermission.IGNORE_SHOULD_USE_CALL_MESSAGE.has(executor)) {
									if (!PlayerUtils.isVanished(teleported)) {
										/**
										 * Disabled because it's just too annoying
										 */
										//executor.sendMessage(ChatColor.GRAY + "(Try to use /call instead of /tp when the teleport is not urgent/important or asked for)");
									}
								}
							}
						}
					}
				} else {
					if (executor.equals(to)) {
						logger.info(executor.getName() + " teleported " + teleported.getName() + " to themselves (" + to.getName() + ")");
					} else {
						logger.info(executor.getName() + " teleported " + teleported.getName() + " to " + to.getName());
					}
				}
			} else {
				if (executor.equals(teleported)) {
					logger.info(executor.getName() + " tried to teleport to " + to.getName() + ", but the teleport was blocked by a blocker");
				} else {
					if (executor.equals(to)) {
						logger.info(executor.getName() + " tried to teleport " + teleported.getName() + " to themselves (" + to.getName() + "), but the teleport was blocked by a blocker");
					} else {
						logger.info(executor.getName() + " tried to teleport " + teleported.getName() + " to " + to.getName() + ", but the teleport was blocked by a blocker");
					}
				}
			}
		});
	}
	
	public static void sendBlockingTeleport(Player executor, Player blocking) {
		executor.sendMessage(ChatColor.RED + blocking.getName() + " is blocking teleports.");
	}
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
}
