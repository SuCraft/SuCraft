package nl.martijnmuijsers.minecraft.rewardtokens.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.bukkit.ChatColor;

import nl.martijnmuijsers.minecraft.rewardtokens.locale.Locale;
import nl.martijnmuijsers.minecraft.rewardtokens.main.MartijnsRewardTokensPlugin;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.RewardPack;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.RewardsManager;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.newhomes.NewHomeRewardPack;
import nl.martijnmuijsers.minecraft.rewardtokens.tokens.TokensManager;
import nl.martijnmuijsers.util.minecraft.command.TabCompletion;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommand;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class CommandManager extends TypicalCommandManager {
	
	private static CommandManager instance;
	public static CommandManager instance() {
		if (instance == null) {
			instance = new CommandManager();
		}
		return instance;
	}
	
	private CommandManager() {
		super(MartijnsRewardTokensPlugin.instance());
	}
	
	public static final TypicalCommand[] commands = {
			
			TypicalCommand.createOnlyPlayer(CommandName.REWARDS.name, (player, command, label, arguments) -> {
				List<RewardPack> packs = RewardsManager.instance().getRewardPacks(player);
				PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
				int tokens = TokensManager.instance().getFlooredTokens(playerIdentifier);
				if (arguments.length == 0) {
					int packNumber = 1;
					for (RewardPack pack : packs) {
						player.sendMessage(ChatColor.GREEN + "- " + ChatColor.WHITE + packNumber + " " + ChatColor.GREEN + pack.getName() + ChatColor.WHITE + " (" + ChatColor.GOLD + pack.getPrice() + ChatColor.WHITE + " " + Locale.tokenShortCurrencyString + ")" + ChatColor.GREEN + " -");
						player.sendMessage(ChatColor.LIGHT_PURPLE + " " + pack.getDescription());
						packNumber++;
					}
					player.sendMessage(ChatColor.WHITE + "Use " + ChatColor.GRAY + "/rewards <num>" + ChatColor.WHITE + " to buy a pack");// - make sure you have enough free space!!");
					player.sendMessage(ChatColor.WHITE + "You have " + ChatColor.GOLD + tokens + ChatColor.WHITE + " " + Locale.getTokenCurrencyString(tokens));
					return;
				}
				int packNumber = 0;
				try {
					packNumber = Integer.parseInt(arguments[0]);
				} catch (@SuppressWarnings("unused") NumberFormatException e) {}
				if (packNumber == 6 && player.getFirstPlayed() <= 1664496000000L) { // For players who first joined strictly before 30 September 2022 UTC, translate the old number of the home pack
					for (int i = 0; i < packs.size(); i++) {
						if (packs.get(i) instanceof NewHomeRewardPack) {
							packNumber = i;
							break;
						}
					}
				}
				if (packNumber <= 0 || packNumber > packs.size()) {
					player.sendMessage(ChatColor.RED + "The pack " + arguments[0] + " does not exist.");
					return;
				}
				RewardPack pack = packs.get(packNumber-1);
				if (tokens < pack.getPrice()) {
					player.sendMessage(ChatColor.GRAY + "You don't have enough tokens yet.");
					return;
				}
				player.sendMessage(ChatColor.WHITE + "You bought the " + ChatColor.GREEN + pack.getName() + ChatColor.WHITE + " for " + ChatColor.GOLD + pack.getPrice() + ChatColor.WHITE + " " + Locale.tokenShortCurrencyString + "!");
				CommandManager.instance().logger.info(player.getName() + " bought the " + pack.getName() + " for " + pack.getPrice() + " " + Locale.getTokenCurrencyString(pack.getPrice()));
				TokensManager.instance().subtractTokens(playerIdentifier, pack.getPrice());
				tokens = TokensManager.instance().getFlooredTokens(playerIdentifier);
				player.sendMessage(ChatColor.WHITE + "You have " + ChatColor.GOLD + tokens + ChatColor.WHITE + " " + Locale.getTokenCurrencyString(tokens) + " left.");
				pack.onBuy(player);
			}, (player, command, alias, arguments) -> {
				List<String> completions = new ArrayList<>();
				if (arguments.length <= 1) {
					int numberOfPacks = RewardsManager.instance().getNumberOfRewardPacks(player);
					for (int i = 1; i <= numberOfPacks; i++) {
						completions.add("" + i);
					}
				}
				return completions;
			}),
			
			TypicalCommand.create(CommandName.SEE_OTHER_TOKENS.name, (sender, command, label, arguments) -> {
				if (arguments.length < 1) {
					sender.sendMessage(ChatColor.GRAY + "/" + CommandName.SEE_OTHER_TOKENS.name + " <player>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "See the number of " + Locale.tokenCurrencyString + " a player has");
					return;
				}
				Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(sender, arguments[0], false, false);
				if (optionalFoundPlayer.isPresent()) {
					PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
					double amount = TokensManager.instance().getTokens(foundPlayer);
					sender.sendMessage(foundPlayer.getNameOrUUIDString(true) + " has " + amount + " " + Locale.getTokenCurrencyString(amount) + ".");
				}
			}, (sender, command, alias, arguments) -> {
				if (arguments.length <= 1) {
					return TabCompletion.ONLINE_PLAYERS.onTabComplete(sender, command, alias, arguments);
				}
				return Collections.emptyList();
			}),
			
			TypicalCommand.create(CommandName.ADD_TOKENS.name, (sender, command, label, arguments) -> {
				if (arguments.length < 2) {
					sender.sendMessage(ChatColor.GRAY + "/" + CommandName.ADD_TOKENS.name + " <player> <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Add that amount of " + Locale.tokenCurrencyString + " to the player");
					return;
				}
				Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(sender, arguments[0], false, false);
				if (optionalFoundPlayer.isPresent()) {
					PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
					double amount = 0;
					try {
						amount = Double.parseDouble(arguments[1]);
					} catch (@SuppressWarnings("unused") NumberFormatException e) {}
					if (amount <= 0) {
						sender.sendMessage(ChatColor.RED + "" + amount + " is not a valid amount of " + Locale.tokenCurrencyString + " to add");
						return;
					}
					TokensManager.instance().addTokens(foundPlayer, amount);
					sender.sendMessage("Added " + amount + " " + Locale.getTokenCurrencyString(amount) + " to " + foundPlayer.getNameOrUUIDString(true) + ".");
				}
			}, (sender, command, alias, arguments) -> {
				if (arguments.length == 1) {
					return TabCompletion.ONLINE_PLAYERS.onTabComplete(sender, command, alias, arguments);
				}
				return Collections.emptyList();
			}),
			
			TypicalCommand.create(CommandName.SUBTRACT_TOKENS.name, (sender, command, label, arguments) -> {
				if (arguments.length < 2) {
					sender.sendMessage(ChatColor.GRAY + "/" + CommandName.SUBTRACT_TOKENS.name + " <player> <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Subtract that amount of " + Locale.tokenCurrencyString + " from the player");
					return;
				}
				Optional<PlayerIdentifier> optionalFoundPlayer = findPlayerElseSendNotFoundOrOnline(sender, arguments[0], false, false);
				if (optionalFoundPlayer.isPresent()) {
					PlayerIdentifier foundPlayer = optionalFoundPlayer.get();
					double amount = 0;
					try {
						amount = Double.parseDouble(arguments[1]);
					} catch (@SuppressWarnings("unused") NumberFormatException e) {}
					if (amount <= 0) {
						sender.sendMessage(ChatColor.RED + "" + amount + " is not a valid amount of " + Locale.tokenCurrencyString + " to subtract");
						return;
					}
					TokensManager.instance().subtractTokens(foundPlayer, amount);
					sender.sendMessage("Subtracted " + amount + " " + Locale.getTokenCurrencyString(amount) + " from " + foundPlayer.getNameOrUUIDString(true) + ".");
				}
			}, (sender, command, alias, arguments) -> {
				if (arguments.length == 1) {
					return TabCompletion.ONLINE_PLAYERS.onTabComplete(sender, command, alias, arguments);
				}
				return Collections.emptyList();
			})
			
	};
	
	@Override
	public TypicalCommand[] getCommands() {
		return commands;
	}
	
}
