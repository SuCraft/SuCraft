package nl.martijnmuijsers.minecraft.economy.locale;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import lombok.experimental.UtilityClass;
import nl.martijnmuijsers.minecraft.economy.api.MartijnsEconomyAPI;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@UtilityClass
public class Locale {
	
	public void sendDontHaveEnoughMessage(Player player, double amount) {
		player.sendMessage(ChatColor.RED + "You don't have " + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, "" + ChatColor.RED) + ChatColor.RED + "!");
	}
	
	public void sendPaidMessage(Player player, Player receiver, double amount) {
		player.sendMessage(ChatColor.GREEN + "Paid " + ChatColor.WHITE + receiver.getName() + " " + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + "!");
	}
	
	public void sendReceivedMessage(Player player, Player sender, double amount) {
		player.sendMessage(ChatColor.GREEN + "Received " + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + " from " + ChatColor.WHITE + sender.getName() + ChatColor.GREEN + "!");
	}
	
	public void sendLiveTransactionMessage(CommandSender messageTarget, Player sender, Player receiver, double amount) {
		messageTarget.sendMessage(ChatColor.WHITE + sender.getName() + ChatColor.GREEN + " paid " + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + " to " + ChatColor.WHITE + receiver.getName() + ChatColor.GREEN + ".");
	}
	
	public void sendOtherPlayerMoneyMessage(CommandSender sender, PlayerIdentifier otherPlayer) {
		sender.sendMessage(getSpecificPlayerMoneyMessage(otherPlayer));
	}
	
	public void sendMoneyMessage(Player player) {
		String message = ChatColor.GRAY + /*"You've got "*/"You have " + formatMoneyWithCurrencySuffixFull(MartijnsEconomyAPI.getMoney(player), "" + ChatColor.WHITE, true);
		if (!getSingularCurrencyStringSuffixFull().equals(getSingularCurrencyStringSuffixAbbreviated())) {
			message += ChatColor.GRAY + " (" + getCurrencyPrefixSymbolColor() + getSingularCurrencyStringSuffixAbbreviated() + ChatColor.GRAY + ")";
		}
		message += ChatColor.GRAY + "!";
		player.sendMessage(message);
	}
	
	public void sendChangedMoneyAddMessage(CommandSender sender, PlayerIdentifier receiver, double amount) {
		sender.sendMessage(ChatColor.GREEN + "Added to " + ChatColor.WHITE + receiver.getNameOrUUIDString(false) + ChatColor.GREEN + ": " + ChatColor.WHITE + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + "!");
	}
	
	public void sendWasChangedMoneyAddMessage(Player player, double amount) {
		player.sendMessage(ChatColor.GREEN + "Received " + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + "!");
	}
	
	public void sendChangedMoneySubtractMessage(CommandSender sender, PlayerIdentifier receiver, double amount) {
		sender.sendMessage(ChatColor.GREEN + "Subtract from " + ChatColor.WHITE + receiver.getNameOrUUIDString(false) + ChatColor.GREEN + ": " + ChatColor.WHITE + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + "!");
	}
	
	public void sendWasChangedMoneySubtractMessage(Player player, double amount) {
		player.sendMessage(formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + " has been subtracted from your account.");
	}
	
	public void sendChangedMoneySetMessage(CommandSender sender, PlayerIdentifier receiver, double amount) {
		sender.sendMessage(ChatColor.GREEN + "Set " + ChatColor.WHITE + receiver.getNameOrUUIDString(false) + ChatColor.GREEN + "'s money to " + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + "!");
	}
	
	public void sendWasChangedMoneySetMessage(Player player, double amount) {
		player.sendMessage(ChatColor.GREEN + "Your balance has been set to " + formatMoneyWithCurrencySuffixFull(amount, "" + ChatColor.WHITE, true) + ChatColor.GREEN + "!");
	}
	
	public void sendInvalidAmountMessage(CommandSender sender, String input) {
		sender.sendMessage(ChatColor.WHITE + input + ChatColor.RED + " is not a valid amount.");
	}
	
	public void sendMoneyAddCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money add <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Add to your money");
	}
	
	public void sendMoneySubtractCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money subtract <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Subtract from your money");
	}
	
	public void sendMoneySetCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money set <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Set your money");
	}
	
	public void sendMoneyAddOtherCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money add [name] <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Add money to someone");
	}
	
	public void sendMoneySubtractOtherCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money subtract [name] <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Subtract money from someone");
	}
	
	public void sendMoneySetOtherCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money set [name] <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Set the amount of money of someone");
	}
	
	public void sendMoneyPayCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money pay <name> <amount>" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "Pay someone");
	}
	
	public void sendMoneySeeCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "See your balance");
	}
	
	public void sendMoneySeeOtherCommandInstruction(CommandSender sender) {
		sender.sendMessage(ChatColor.GOLD + "/money [name]" + ChatColor.DARK_GRAY + " - " + ChatColor.WHITE + "See the amount of money a player has");
	}
	
	public String getSpecificPlayerMoneyMessage(PlayerIdentifier player) {
		return ChatColor.WHITE + player.getNameOrUUIDString(false) + ChatColor.GRAY + " has " + formatMoneyWithCurrencySuffixFull(MartijnsEconomyAPI.getMoney(player.getUUID()), "" + ChatColor.WHITE, true) + ChatColor.GRAY + "!";
	}
	
	public String formatMoney(double amount) {
		long longAmount = (long) (amount*100);
		return (longAmount/100)+"."+((longAmount%100)/10)+""+(longAmount%10);
	}
	
	public String formatMoneyWithCurrencyPrefixSymbol(double amount, String initialColor, String amountColor, boolean useCurrencyColor) {
		return initialColor + (useCurrencyColor?getCurrencyPrefixSymbolColor():"") + ((amount==1)?getSingularCurrencyStringPrefixSymbol():getPluralCurrencyStringPrefixSymbol()) + amountColor + formatMoney(amount);
	}
	
	public String formatMoneyWithCurrencySuffixAbbreviated(double amount, String initialColor, @SuppressWarnings("unused") String amountColor, boolean useCurrencyColor) {
		return initialColor + formatMoney(amount) + (useCurrencyColor?getCurrencySuffixAbbreviatedColor():"") + " " + ((amount==1)?getSingularCurrencyStringSuffixAbbreviated():getPluralCurrencyStringSuffixAbbreviated());
	}
	
	public String formatMoneyWithCurrencySuffixFull(double amount, String initialColor, boolean useCurrencyColor) {
		return formatMoneyWithCurrencySuffixFull(amount, initialColor, useCurrencyColor?getCurrencySuffixFullColor():"");
	}
	
	public String formatMoneyWithCurrencySuffixFull(double amount, String initialColor, String currencyColor) {
		return initialColor + formatMoney(amount) + currencyColor + " " + ((amount==1)?getSingularCurrencyStringSuffixFull():getPluralCurrencyStringSuffixFull());
	}
	
	public String getCurrencyPrefixSymbolColor() {
		return "" + ChatColor.GOLD;
	}
	
	public String getSingularCurrencyStringPrefixSymbol() {
		return "\u20a1";
	}
	
	public String getPluralCurrencyStringPrefixSymbol() {
		return "\u20a1";
	}
	
	public String getCurrencySuffixAbbreviatedColor() {
		return "" + ChatColor.GOLD;
	}
	
	public String getSingularCurrencyStringSuffixAbbreviated() {
		return "\u0262\u1d04";//"ⓖ";//"Ⓖ";//"ɢᴄ";//"Ǥ";//"Gold Credit";//"ｇｃ.";//"ｇｃ";//"₡";//"ɢᴄ";
	}
	
	public String getPluralCurrencyStringSuffixAbbreviated() {
		return "\u0262\u1d04";//"ⓖ";//"Ⓖ";//"ɢᴄ";//"Ǥ";//"Gold Credits";//"ｇｃ.";//"ｇｃ";//"₡";//"ɢᴄ";
	}
	
	public String getCurrencySuffixFullColor() {
		return "" + ChatColor.GOLD;
	}
	
	public String getSingularCurrencyStringSuffixFull() {
		return "Gold Credit";
	}
	
	public String getPluralCurrencyStringSuffixFull() {
		return "Gold Credits";
	}
	
}
