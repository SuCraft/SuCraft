package nl.martijnmuijsers.minecraft.shops.economy;

import java.util.UUID;

import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.economy.api.MartijnsEconomyAPI;
import nl.martijnmuijsers.minecraft.shops.locale.Locale;
import nl.martijnmuijsers.minecraft.shops.main.MartijnsShopsPlugin;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.PlayerOfflineException;

public class EconomyManager {

	private static EconomyManager instance;
	public static EconomyManager instance() {
		if (instance == null) {
			instance = new EconomyManager();
		}
		return instance;
	}
	
	final Logger logger;
	
	private EconomyManager() {
		logger = new Logger(MartijnsShopsPlugin.instance(), "Economy");
		logger.info(Logger.initializingText);
	}
	
	@SuppressWarnings("deprecation")
	public static Money getMoney(Player player) {
		// Deprecated use here is alright: since OpenEconomy will add a bonus epsilon so the flooring is not dangerous
		return Money.getNonOfferPriceFlooredAndPossiblyMaxed(MartijnsEconomyAPI.getMoney(player));
	}
	
	@SuppressWarnings("deprecation")
	public static Money getMoney(UUID uuid) {
		// Deprecated use here is alright: since OpenEconomy will add a bonus epsilon so the flooring is not dangerous
		return Money.getNonOfferPriceFlooredAndPossiblyMaxed(MartijnsEconomyAPI.getMoney(uuid));
	}
	
	public static Money getMoney(PlayerIdentifier playerIdentifier) {
		return getMoney(playerIdentifier.getUUID());
	}
	
	public static boolean addMoney(Player player, Money amount) {
		return MartijnsEconomyAPI.addMoney(player, amount.doubleValue());
	}
	
	public static boolean addMoney(UUID uuid, Money amount) {
		return MartijnsEconomyAPI.addMoney(uuid, amount.doubleValue());
	}
	
	public static boolean addMoney(PlayerIdentifier playerIdentifier, Money amount) {
		return addMoney(playerIdentifier.getUUID(), amount);
	}
	
	public static boolean addMoney(Player player, double amount, boolean sendTakeOutMessage) {
		return addMoney(player.getUniqueId(), amount, sendTakeOutMessage);
	}
	
	public static boolean addMoney(UUID uuid, double amount, boolean sendTakeOutMessage) {
		boolean success = MartijnsEconomyAPI.addMoney(uuid, amount);
		if (sendTakeOutMessage && success && amount > 0) {
			try {
				Locale.sendMoneyTakenOutToWallet(PlayerIdentifier.getByUUID(uuid, false).get().getPlayer(), Money.getNonOfferPriceRoundedAndPossiblyMaxed(amount), getMoney(uuid));
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		return success;
	}
	
	public static boolean addMoney(PlayerIdentifier playerIdentifier, double amount, boolean sendTakeOutMessage) {
		return addMoney(playerIdentifier.getUUID(), amount, sendTakeOutMessage);
	}
	
	public static boolean subtractMoney(Player player, double amount, boolean sendEnterMessage) {
		return subtractMoney(player.getUniqueId(), amount, sendEnterMessage);
	}
	
	public static boolean subtractMoney(UUID uuid, double amount, boolean sendEnterMessage) {
		boolean success = MartijnsEconomyAPI.subtractMoney(uuid, amount);
		if (sendEnterMessage && success && amount > 0) {
			try {
				Locale.sendMoneyEnteredFromWallet(PlayerIdentifier.getByUUID(uuid, false).get().getPlayer(), Money.getNonOfferPriceRoundedAndPossiblyMaxed(amount), getMoney(uuid));
			} catch (@SuppressWarnings("unused") PlayerOfflineException e) {}
		}
		return success;
	}
	
	public static boolean subtractMoney(PlayerIdentifier playerIdentifier, double amount, boolean sendEnterMessage) {
		return subtractMoney(playerIdentifier.getUUID(), amount, sendEnterMessage);
	}
	
	public static boolean subtractMoney(Player player, Money amount, boolean sendEnterMessage) {
		return subtractMoney(player.getUniqueId(), amount.doubleValue(), sendEnterMessage);
	}
	
	public static boolean subtractMoney(UUID uuid, Money amount, boolean sendEnterMessage) {
		return subtractMoney(uuid, amount.doubleValue(), sendEnterMessage);
	}
	
	public static boolean subtractMoney(PlayerIdentifier playerIdentifier, Money amount, boolean sendEnterMessage) {
		return subtractMoney(playerIdentifier.getUUID(), amount, sendEnterMessage);
	}
	
	public static long subtractCentsUntilZero(PlayerIdentifier playerIdentifier, long cents, boolean sendEnterMessage) {
		return subtractMoneyUntilZero(playerIdentifier, Money.getNonOfferPrice(cents), sendEnterMessage).getCents();
	}
	
	public static Money subtractMoneyUntilZero(PlayerIdentifier playerIdentifier, Money amount, boolean sendEnterMessage) {
		Money existing = getMoney(playerIdentifier);
		if (existing.compareTo(amount) >= 0) {
			subtractMoney(playerIdentifier, amount, sendEnterMessage);
			return Money.ZERO;
		}
		subtractMoney(playerIdentifier, existing, sendEnterMessage);
		return amount.subtractNonOfferPrice(existing).first();
	}
	
	public static boolean hasAtLeastMoney(Player player, Money amount) {
		return MartijnsEconomyAPI.hasAtLeastMoney(player, amount.doubleValue());
	}
	
	public static boolean hasAtLeastMoney(UUID uuid, Money amount) {
		return MartijnsEconomyAPI.hasAtLeastMoney(uuid, amount.doubleValue());
	}
	
	public static boolean hasAtLeastMoney(PlayerIdentifier playerIdentifier, Money amount) {
		return hasAtLeastMoney(playerIdentifier.getUUID(), amount);
	}
	
	public static boolean hasAtLeastMoney(Player player, double amount) {
		return MartijnsEconomyAPI.hasAtLeastMoney(player, amount);
	}
	
	public static boolean hasAtLeastMoney(UUID uuid, double amount) {
		return MartijnsEconomyAPI.hasAtLeastMoney(uuid, amount);
	}
	
	public static boolean hasAtLeastMoney(PlayerIdentifier playerIdentifier, double amount) {
		return hasAtLeastMoney(playerIdentifier.getUUID(), amount);
	}
	
	public static String getSingularCurrencyStringPrefix() {
		return MartijnsEconomyAPI.getSingularCurrencyStringPrefixSymbol();
	}
	
	public static String getPluralCurrencyStringPrefix() {
		return MartijnsEconomyAPI.getPluralCurrencyStringPrefixSymbol();
	}
	
	public static String getSingularCurrencyStringSuffixAbbreviated() {
		return MartijnsEconomyAPI.getSingularCurrencyStringSuffixAbbreviated();
	}
	
	public static String getPluralCurrencyStringSuffixAbbreviated() {
		return MartijnsEconomyAPI.getPluralCurrencyStringSuffixAbbreviated();
	}
	
	public static String getSingularCurrencyStringSuffixFull() {
		return MartijnsEconomyAPI.getSingularCurrencyStringSuffixFull();
	}
	
	public static String getPluralCurrencyStringSuffixFull() {
		return MartijnsEconomyAPI.getPluralCurrencyStringSuffixFull();
	}
	
}
