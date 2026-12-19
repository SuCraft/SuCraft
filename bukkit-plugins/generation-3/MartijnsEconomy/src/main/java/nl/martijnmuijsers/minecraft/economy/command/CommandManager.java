package nl.martijnmuijsers.minecraft.economy.command;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.economy.api.MartijnsEconomyAPI;
import nl.martijnmuijsers.minecraft.economy.locale.Locale;
import nl.martijnmuijsers.minecraft.economy.main.MartijnsEconomyPlugin;
import nl.martijnmuijsers.minecraft.economy.money.MoneyManager;
import nl.martijnmuijsers.minecraft.economy.player.permission.MartijnsEconomyPermission;
import nl.martijnmuijsers.util.minecraft.command.SubArgument;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;


public class CommandManager extends TypicalCommandManager {
	
	private static CommandManager instance = null;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}
	
	private CommandManager() {
		super(MartijnsEconomyPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.create(CommandName.MONEY.name, (sender, command, label, arguments) -> {
				if (arguments.length == 0) {
					if (isPlayerElseLogOnlyPlayerCommandMessage(sender)) {
						processSeeCommand((Player) sender);
					}
					return;
				}
				Optional<SubArgument> optionalSubArgument = getSubArgument(arguments[0], MartijnsEconomySubArgument.MONEY);
				if (!optionalSubArgument.isPresent()) {
					processSeeOtherCommand(sender, arguments[0], false);
					return;
				}
				SubArgument subArgument = optionalSubArgument.get();
				if (subArgument == MartijnsEconomySubArgument.MONEY_ADD) {
					if (arguments.length == 1) {
						sendHelp(sender);
						return;
					}
					if (arguments.length == 2) {
						if (isPlayerElseLogOnlyPlayerCommandMessage(sender)) {
							processChangeCommand((Player) sender, arguments[1], MoneyChangeType.ADD);
						}
						return;
					}
					processChangeOtherCommand(sender, arguments[1], arguments[2], MoneyChangeType.ADD);
					return;
				}
				if (subArgument == MartijnsEconomySubArgument.MONEY_SUBTRACT) {
					if (arguments.length == 1) {
						sendHelp(sender);
						return;
					}
					if (arguments.length == 2) {
						if (isPlayerElseLogOnlyPlayerCommandMessage(sender)) {
							processChangeCommand((Player) sender, arguments[1], MoneyChangeType.SUBTRACT);
						}
						return;
					}
					processChangeOtherCommand(sender, arguments[1], arguments[2], MoneyChangeType.SUBTRACT);
				}
				if (subArgument == MartijnsEconomySubArgument.MONEY_SET) {
					if (arguments.length == 1) {
						sendHelp(sender);
						return;
					}
					if (arguments.length == 2) {
						if (isPlayerElseLogOnlyPlayerCommandMessage(sender)) {
							processChangeCommand((Player) sender, arguments[1], MoneyChangeType.SET);
						}
						return;
					}
					processChangeOtherCommand(sender, arguments[1], arguments[2], MoneyChangeType.SET);
				}
				if (subArgument == MartijnsEconomySubArgument.MONEY_PAY) {
					if (isPlayerElseLogOnlyPlayerCommandMessage(sender)) {
						processPayCommand((Player) sender, Arrays.asList(arguments).subList(1, arguments.length));
					}
					return;
				}
				if (subArgument == MartijnsEconomySubArgument.MONEY_SEE) {
					if (arguments.length == 1) {
						sendHelp(sender);
						return;
					}
					processSeeOtherCommand(sender, arguments[1], true);
					return;
				}
				if (subArgument == MartijnsEconomySubArgument.MONEY_HELP) {
					sendHelp(sender);
					return;
				}
			}),//TODO tab completion
			
			TypicalCommand.createOnlyPlayer(CommandName.PAY.name, (player, command, label, arguments) -> {
				processPayCommand(player, Arrays.asList(arguments));
			})//TODO tab completion
			
	};
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
	private static void processSeeCommand(Player player) {
		if (hasPermissionElseSendNoPermission(player, MartijnsEconomyPermission.MONEY_SEE)) {
			Locale.sendMoneyMessage(player);
		}
	}
	
	private static void processSeeOtherCommand(CommandSender sender, String otherPlayerName, boolean specificallyUsedSeeSubArgument) {
		Optional<PlayerIdentifier> optionalFoundOtherPlayer = findPlayer(sender, otherPlayerName, false, true);
		if (!(MartijnsEconomyPermission.MONEY_SEE_OTHER.has(sender) || (MartijnsEconomyPermission.MONEY_SEE.has(sender) && isFoundPlayerSelf(sender, optionalFoundOtherPlayer)))) {
			if (specificallyUsedSeeSubArgument) {
				sendNoPermission(sender);
				return;
			}
			sendHelp(sender);
			return;
		}
		if (!optionalFoundOtherPlayer.isPresent()) {
			if (specificallyUsedSeeSubArgument) {
				sendPlayerNotFound(sender, otherPlayerName);
				return;
			}
			sendHelp(sender);
		}
		Locale.sendOtherPlayerMoneyMessage(sender, optionalFoundOtherPlayer.get());
	}
	
	private static void processChangeCommand(Player player, String amountString, MoneyChangeType type) {
		if (hasPermissionElseSendNoPermission(player, MartijnsEconomyPermission.MONEY_SET)) {
			processChangeCommandWithPermission(player, PlayerIdentifier.getByPlayer(player), amountString, type);
		}
	}
	
	private static void processChangeOtherCommand(CommandSender sender, String givenOtherPlayerName, String amountString, MoneyChangeType type) {
		Optional<PlayerIdentifier> optionalFoundOtherPlayer = findPlayer(sender, givenOtherPlayerName, false, false);
		if (isFoundPlayerSelf(sender, optionalFoundOtherPlayer)) {
			processChangeCommand((Player) sender, amountString, type);
			return;
		}
		if (hasPermissionElseSendNoPermission(sender, MartijnsEconomyPermission.MONEY_SET_OTHER)) {
			if (!optionalFoundOtherPlayer.isPresent()) {
				sendPlayerNotFound(sender, givenOtherPlayerName);
				return;
			}
			processChangeCommandWithPermission(sender, optionalFoundOtherPlayer.get(), amountString, type);
		}
	}
	
	/**
	 * Permission to do is already checked before calling
	 */
	private static void processChangeCommandWithPermission(CommandSender sender, PlayerIdentifier otherPlayer, String amountString, MoneyChangeType type) {
		double amount = parseEnteredAmount(amountString);
		if (!(amount > 0)) {
			Locale.sendInvalidAmountMessage(sender, amountString);
			return;
		}
		switch (type) {
		case ADD:
		{
			MartijnsEconomyAPI.addMoney(otherPlayer.getUUID(), amount);
			try {
				Locale.sendWasChangedMoneyAddMessage(otherPlayer.getPlayer(), amount);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			Locale.sendChangedMoneyAddMessage(sender, otherPlayer, amount);
			break;
		}
		case SUBTRACT:
		{
			MartijnsEconomyAPI.subtractMoney(otherPlayer.getUUID(), amount);
			try {
				Locale.sendWasChangedMoneySubtractMessage(otherPlayer.getPlayer(), amount);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			Locale.sendChangedMoneySubtractMessage(sender, otherPlayer, amount);
			break;
		}
		case SET:
		{
			MartijnsEconomyAPI.setMoney(otherPlayer.getUUID(), amount);
			try {
				Locale.sendWasChangedMoneySetMessage(otherPlayer.getPlayer(), amount);
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
			Locale.sendChangedMoneySetMessage(sender, otherPlayer, amount);
			break;
		}
		}
	}
	
	private static void processPayCommand(Player player, List<String> arguments) {
		if (!MartijnsEconomyPermission.MONEY_PAY.has(player)) {
			sendNoPermission(player);
			return;
		}
		if (arguments.size() < 2) {
			sendHelp(player);
			return;
		}
		Optional<PlayerIdentifier> optionalFoundOtherPlayer = findPlayerElseSendNotFoundOrOnline(player, arguments.get(0), true, true);
		if (!optionalFoundOtherPlayer.isPresent()) {
			return;
		}
		double amount = parseEnteredAmount(arguments.get(1));
		if (!(amount > 0)) {
			Locale.sendInvalidAmountMessage(player, arguments.get(1));
			return;
		}
		if (!MoneyManager.instance().hasAtLeastMoneyDouble(PlayerIdentifier.getByPlayer(player), amount)) {
			Locale.sendDontHaveEnoughMessage(player, amount);
			return;
		}
		try {
			Player otherPlayer = optionalFoundOtherPlayer.get().getPlayer();
			MoneyManager.instance().subtractMoneyDouble(PlayerIdentifier.getByPlayer(player), amount);
			MoneyManager.instance().addMoneyDouble(optionalFoundOtherPlayer.get(), amount);
			for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
				if (MartijnsEconomyPermission.SEE_TRANSACTIONS_LIVE.has(onlinePlayer)) {
					Locale.sendLiveTransactionMessage(onlinePlayer, player, otherPlayer, amount);
				}
			}
			Locale.sendLiveTransactionMessage(Bukkit.getConsoleSender(), player, otherPlayer, amount);
			Locale.sendPaidMessage(player, otherPlayer, amount);
			Locale.sendReceivedMessage(otherPlayer, player, amount);
		} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
	}
	
	private static void sendHelp(CommandSender sender) {
		boolean hasOnePermission = false;
		if (MartijnsEconomyPermission.MONEY_SEE_OTHER.has(sender)) {
			hasOnePermission = true;
			Locale.sendMoneySeeOtherCommandInstruction(sender);
		} else if (MartijnsEconomyPermission.MONEY_SEE.has(sender)) {
			hasOnePermission = true;
			Locale.sendMoneySeeCommandInstruction(sender);
		}
		if (MartijnsEconomyPermission.MONEY_PAY.has(sender)) {
			hasOnePermission = true;
			Locale.sendMoneyPayCommandInstruction(sender);
		}
		if (MartijnsEconomyPermission.MONEY_SET_OTHER.has(sender)) {
			hasOnePermission = true;
			Locale.sendMoneySetOtherCommandInstruction(sender);
			Locale.sendMoneyAddOtherCommandInstruction(sender);
			Locale.sendMoneySubtractOtherCommandInstruction(sender);
		} else if (MartijnsEconomyPermission.MONEY_SET.has(sender)) {
			hasOnePermission = true;
			Locale.sendMoneySetCommandInstruction(sender);
			Locale.sendMoneyAddCommandInstruction(sender);
			Locale.sendMoneySubtractCommandInstruction(sender);
		}
		if (!hasOnePermission) {
			sendNoPermission(sender);
		}
	}
	
	private static double parseEnteredAmount(String amountString) {
		double amount = 0;
		try {
			amount = Double.parseDouble(amountString);
			amount = (Math.round(amount*100))/100d;
		} catch (@SuppressWarnings("unused") Exception e) {}
		return amount;
	}
	
	private static enum MoneyChangeType {
		
		ADD,
		SUBTRACT,
		SET;
		
	}
	
}
