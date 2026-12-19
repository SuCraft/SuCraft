package nl.martijnmuijsers.minecraft.economy.api;

import java.util.UUID;

import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.economy.locale.Locale;
import nl.martijnmuijsers.minecraft.economy.money.MoneyManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public abstract class MartijnsEconomyAPI {
	
	public static double getMoney(Player player) {
		return MoneyManager.instance().getMoneyDouble(PlayerIdentifier.getByPlayer(player));
	}
	
	public static double getMoney(UUID uuid) {
		return MoneyManager.instance().getMoneyDouble(PlayerIdentifier.getByUUID(uuid, false));
	}
	
	public static boolean addMoney(Player player, double amount) {
		return MoneyManager.instance().addMoneyDouble(PlayerIdentifier.getByPlayer(player), amount);
	}
	
	public static boolean addMoney(UUID uuid, double amount) {
		return MoneyManager.instance().addMoneyDouble(PlayerIdentifier.getByUUID(uuid, false).get(), amount);
	}
	
	public static boolean subtractMoney(Player player, double amount) {
		return MoneyManager.instance().subtractMoneyDouble(PlayerIdentifier.getByPlayer(player), amount);
	}
	
	public static boolean subtractMoney(UUID uuid, double amount) {
		return MoneyManager.instance().subtractMoneyDouble(PlayerIdentifier.getByUUID(uuid, false).get(), amount);
	}
	
	public static boolean setMoney(Player player, double amount) {
		return MoneyManager.instance().setMoneyDouble(PlayerIdentifier.getByPlayer(player), amount);
	}
	
	public static boolean setMoney(UUID uuid, double amount) {
		return MoneyManager.instance().setMoneyDouble(PlayerIdentifier.getByUUID(uuid, false).get(), amount);
	}
	
	public static boolean hasAtLeastMoney(Player player, double amount) {
		return MoneyManager.instance().hasAtLeastMoneyDouble(PlayerIdentifier.getByPlayer(player), amount);
	}
	
	public static boolean hasAtLeastMoney(UUID uuid, double amount) {
		return MoneyManager.instance().hasAtLeastMoneyDouble(PlayerIdentifier.getByUUID(uuid, false).get(), amount);
	}
	
	public static String getSingularCurrencyStringPrefixSymbol() {
		return Locale.getSingularCurrencyStringPrefixSymbol();
	}
	
	public static String getPluralCurrencyStringPrefixSymbol() {
		return Locale.getPluralCurrencyStringPrefixSymbol();
	}
	
	public static String getSingularCurrencyStringSuffixAbbreviated() {
		return Locale.getSingularCurrencyStringSuffixAbbreviated();
	}
	
	public static String getPluralCurrencyStringSuffixAbbreviated() {
		return Locale.getPluralCurrencyStringSuffixAbbreviated();
	}
	
	public static String getSingularCurrencyStringSuffixFull() {
		return Locale.getSingularCurrencyStringSuffixFull();
	}
	
	public static String getPluralCurrencyStringSuffixFull() {
		return Locale.getPluralCurrencyStringSuffixFull();
	}
	
}
