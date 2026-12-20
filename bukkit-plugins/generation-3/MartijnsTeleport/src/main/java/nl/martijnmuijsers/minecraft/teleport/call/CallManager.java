package nl.martijnmuijsers.minecraft.teleport.call;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.teleport.main.MartijnsTeleportPlugin;
import nl.martijnmuijsers.minecraft.teleport.player.settings.PlayerSettingsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustListsManager;
import nl.martijnmuijsers.minecraft.trust.trust.TrustOptionKey;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;
import nl.martijnmuijsers.util.minecraft.world.WorldUtils;
import nl.martijnmuijsers.util.time.TimeUtils;

public class CallManager {
	
	private static CallManager instance;
	public static CallManager instance() {
		if (instance == null) {
			instance = new CallManager();
		}
		return instance;
	}
	
	// Currently 3 minutes
	public static final int callExpirationTimeInSeconds = 3*60;
	public static final String bringEveryoneSubArgument = "*";
	
	final Logger logger;
	
	private CallManager() {
		logger = new Logger(MartijnsTeleportPlugin.instance(), "Calls");
		logger.info(Logger.initializingText);
	}
	
	/**
	 * Organized by the player that is called
	 */
	public Map<PlayerIdentifier, List<Call>> calls = new HashMap<>();
	
	/**
	 * @return Whether there was an existing call with these players
	 */
	public boolean clearExistingCalls(PlayerIdentifier from, PlayerIdentifier to) {
		List<Call> existingCalls = calls.get(to);
		if (existingCalls == null) {
			return false;
		}
		boolean foundExistingCalls = false;
		Iterator<Call> callIterator = existingCalls.iterator();
		while (callIterator.hasNext()) {
			Call call = callIterator.next();
			if (call.getFrom().equals(from) && call.getTo().equals(to)) {
				callIterator.remove();
				foundExistingCalls = true;
			}
		}
		if (existingCalls.isEmpty()) {
			calls.remove(to);
		}
		return foundExistingCalls;
	}
	
	public void clearExpiredCalls() {
		Set<PlayerIdentifier> keysToRemove = new HashSet<>();
		for (Entry<PlayerIdentifier, List<Call>> entry : calls.entrySet()) {
			List<Call> existingCalls = entry.getValue();
			Iterator<Call> callIterator = existingCalls.iterator();
			while (callIterator.hasNext()) {
				Call call = callIterator.next();
				if (call.hasExpired()) {
					callIterator.remove();
				}
			}
			if (existingCalls.isEmpty()) {
				keysToRemove.add(entry.getKey());
			}
		}
		for (PlayerIdentifier keyToRemove : keysToRemove) {
			calls.remove(keyToRemove);
		}
	}
	
	public void executeCallTeleport(Player player, Player to) {
		WorldUtils.teleport(player, to.getLocation(), MartijnsTeleportPlugin.instance(), true, true, true, true, player, result -> {
			if (result) {
				// Currently sends no message to either player
				logger.info(player.getName() + " was brought by " + to.getName());
			} else {
				logger.info(player.getName() + " tried to be brought by " + to.getName() + ", but the teleport was blocked by a blocker");
			}
		});
	}
	
	public void executeCallCommand(Player player, String[] arguments) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		if (arguments.length == 0) {
			player.sendMessage(ChatColor.WHITE + "/call <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.GRAY + "Request to teleport to someone.");
			return;
		}
		Optional<PlayerIdentifier> optionalFoundPlayer = TypicalCommandManager.findPlayerElseSendNotFoundOrOnline(player, arguments[0], true, true);
		if (!optionalFoundPlayer.isPresent()) {
			return;
		}
		PlayerIdentifier foundPlayerIdentifier = optionalFoundPlayer.get();
		if (foundPlayerIdentifier.equals(playerIdentifier)) {
			player.sendMessage(ChatColor.GRAY + "You can't be in two places at one time, so why call yourself?");
			return;
		}
		try {
			Player foundPlayer = foundPlayerIdentifier.getPlayer();
			executeCall(player, foundPlayer);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	public void executeCall(Player caller, Player called) {
		if (
				TrustListsManager.instance().getPeopleList(called).getTrustOptionOrDefault(caller, TrustOptionKey.TELEPORT_WITHOUT_CONFIRM)
				|| (
						PlayerSettingsManager.instance().getPlayerSettings(called).getAllowingAllCalls().get()
						&& !PlayerSettingsManager.instance().getPlayerSettings(called).getBlockingTeleports().get()
				)
		) {
			executeCallTeleport(caller, called);
			return;
		}
		PlayerIdentifier callerPlayerIdentifier = PlayerIdentifier.getByPlayer(caller);
		PlayerIdentifier calledPlayerIdentifier = PlayerIdentifier.getByPlayer(called);
		clearExpiredCalls();
		clearExistingCalls(callerPlayerIdentifier, calledPlayerIdentifier);
		List<Call> existingCalls = calls.get(calledPlayerIdentifier);
		if (existingCalls == null) {
			existingCalls = new ArrayList<>();
			calls.put(calledPlayerIdentifier, existingCalls);
		}
		existingCalls.add(new Call(callerPlayerIdentifier, calledPlayerIdentifier, TimeUtils.getUnixEpochTime()));
		logger.info(caller.getName() + " called " + called.getName());
		caller.sendMessage(ChatColor.GREEN + "Request sent to " + called.getName() + "!");
		called.sendMessage(ChatColor.YELLOW + "" + ChatColor.ITALIC + "Ding ding!");
		called.sendMessage(ChatColor.WHITE + caller.getName() + ChatColor.GRAY + " would like to come to you!");
		called.sendMessage(ChatColor.GRAY + "Use " + ChatColor.WHITE + "/bring " + caller.getName() + ChatColor.GRAY + " to accept.");
	}
	
	public void executeBringCommand(Player player, String[] arguments) {
		/*
		System.out.println("Before clear expired");
		for (Entry<PlayerIdentifier, List<Call>> playerCalls : calls.entrySet()) {
			logger.color("\t" + playerCalls.getKey().getOfflinePlayerNameOrUUIDString());
			for (Call call : playerCalls.getValue()) {
				logger.color("\t* " + call.getFrom().getOfflinePlayerNameOrUUIDString() + " (" + new Date(call.getTime()).toString() + ")");
			}
		}
		*/
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		Set<PlayerIdentifier> foundPlayerIdentifiers = new HashSet<>();
		clearExpiredCalls();
		/*
		System.out.println("After clear expired");
		for (Entry<PlayerIdentifier, List<Call>> playerCalls : calls.entrySet()) {
			logger.color("\t" + playerCalls.getKey().getOfflinePlayerNameOrUUIDString());
			for (Call call : playerCalls.getValue()) {
				logger.color("\t* " + call.getFrom().getOfflinePlayerNameOrUUIDString() + " (" + new Date(call.getTime()).toString() + ")");
			}
		}
		*/
		List<Call> existingCalls = calls.get(playerIdentifier);
		if (existingCalls == null || existingCalls.isEmpty()) {
			player.sendMessage(ChatColor.WHITE + "You don't have any pending calls.");
			return;
		}
		if (arguments.length == 0) {
			if (existingCalls.size() == 1) {
				foundPlayerIdentifiers.add(existingCalls.get(0).getFrom());
			} else {
				player.sendMessage(ChatColor.WHITE + "You have calls from:");
				for (Call call : existingCalls) {
					call.getFrom().getName(true).ifPresent(name -> player.sendMessage(ChatColor.GRAY + "* " + ChatColor.WHITE + name + (call.getFrom().isOnline()?"":ChatColor.GRAY + " (offline)")));
				}
				player.sendMessage(ChatColor.GRAY + "Use " + ChatColor.WHITE + "/bring <name>" + ChatColor.GRAY + " to bring a specific person.");
				return;
			}
		} else {
			if (arguments[0].trim().equalsIgnoreCase(bringEveryoneSubArgument)) {
				for (Call call : existingCalls) {
					foundPlayerIdentifiers.add(call.getFrom());
				}
			} else {
				Optional<PlayerIdentifier> optionalFoundPlayer = TypicalCommandManager.findPlayerElseSendNotFoundOrOnline(player, arguments[0], true, true);
				if (!optionalFoundPlayer.isPresent()) {
					return;
				}
				foundPlayerIdentifiers.add(optionalFoundPlayer.get());
			}
		}
		for (PlayerIdentifier foundPlayerIdentifier : foundPlayerIdentifiers) {
			try {
				Player foundPlayer = foundPlayerIdentifier.getPlayer();
				if (!clearExistingCalls(foundPlayerIdentifier, playerIdentifier)) {
					player.sendMessage(ChatColor.WHITE + foundPlayer.getName() + ChatColor.GRAY + " did not call you!");
					return;
				}
				executeCallTeleport(foundPlayer, player);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {
				player.sendMessage(ChatColor.WHITE + foundPlayerIdentifier.getNameOrUUIDString(false) + ChatColor.GRAY + " is not online anymore.");
			}
		}
	}
	
}
