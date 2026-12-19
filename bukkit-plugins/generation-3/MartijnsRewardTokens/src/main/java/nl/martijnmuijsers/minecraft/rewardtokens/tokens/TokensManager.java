package nl.martijnmuijsers.minecraft.rewardtokens.tokens;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import nl.martijnmuijsers.minecraft.rewardtokens.locale.Locale;
import nl.martijnmuijsers.minecraft.rewardtokens.main.MartijnsRewardTokensPlugin;
import nl.martijnmuijsers.minecraft.rewardtokens.player.permission.MartijnsRewardTokensPermission;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.RewardPack;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.RewardsManager;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.newhomes.NewHomeRewardPack;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.MathUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class TokensManager {
	
	static final String playerDatabaseKey = "player";
	static final String amountDatabaseKey = "amount";
	
	private static TokensManager instance = null;
	public static TokensManager instance() {
		if (instance == null) {
			instance = new TokensManager();
		}
		return instance;
	}
	
	// Possible speed change for tokens, was 3 for anniversary month
	static final double gettingSpeedFactor = 1;
	
	static final double regularTokensPerHour = 5;
	static final double regularTokensPerMinute = regularTokensPerHour/60;
	
	static final double stoneDonatorTokenFactor = 1.2;
	static final double ironDonatorTokenFactor = 1.5;
	static final double goldDonatorTokenFactor = 2;
	static final double diamondDonatorTokenFactor = 3;
	
	public static Logger logger;
	
	private TokensManager() {
		logger = new Logger(MartijnsRewardTokensPlugin.instance(), "Tokens");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsRewardTokensPlugin.instance().getDatabaseManager().getDatabase(), "tokens", playerIdentifier -> playerIdentifier.getUUID().toString(), playerIdentifierAndAmount -> playerIdentifierAndAmount.first(), playerIdentifierAndAmount -> playerIdentifierAndAmount.applyFirst(playerIdentifier -> playerIdentifier.getUUID().toString()).toJSON(playerDatabaseKey, amountDatabaseKey), playerIdentifierAndAmountJSON -> new Pair<>(PlayerIdentifier.getByUUIDStringWithoutMandatoryException(playerIdentifierAndAmountJSON.getString(playerDatabaseKey), false).get(), playerIdentifierAndAmountJSON.getDouble(amountDatabaseKey)));
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
		logger.info(Logger.schedulingTasksText);
		new BukkitRunnable() {
			
			@Override
			public void run() {
				incrementTokensForAMinute();
			}
			
		}.runTaskTimer(MartijnsRewardTokensPlugin.instance(), 60*20L, 60*20L);
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, Pair<PlayerIdentifier, Double>, Pair<PlayerIdentifier, Double>> databaseTable;
	
	Map<PlayerIdentifier, Double> tokens = new HashMap<>();
	
	public int getFlooredTokens(PlayerIdentifier playerIdentifier) {
		return (int) Math.floor(getTokens(playerIdentifier));
	}
	
	public double getTokens(PlayerIdentifier playerIdentifier) {
		return Optional.ofNullable(tokens.get(playerIdentifier)).orElse(0D);
	}
	
	public void addTokens(PlayerIdentifier playerIdentifier, double amount) {
		setTokens(playerIdentifier, getTokens(playerIdentifier)+amount);
	}
	
	public void subtractTokens(PlayerIdentifier playerIdentifier, double amount) {
		setTokens(playerIdentifier, getTokens(playerIdentifier)-amount);
	}
	
	public void setTokens(PlayerIdentifier playerIdentifier, double amount) {
		tokens.put(playerIdentifier, amount);
		saveToDatabase(playerIdentifier);
	}
	
	public boolean hasAtLeastTokens(PlayerIdentifier playerIdentifier, double amount) {
		return getTokens(playerIdentifier) >= amount;
	}
	
	public void incrementTokensForAMinute() {
		for (Player player : Bukkit.getOnlinePlayers()) {
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
			int oldFlooredTokens = getFlooredTokens(playerIdentifier);
			double personalFactor = 1;
			if (MartijnsRewardTokensPermission.DIAMOND_DONATOR_TOKEN_BONUS.has(player)) {
				personalFactor = diamondDonatorTokenFactor;
			} else if (MartijnsRewardTokensPermission.GOLD_DONATOR_TOKEN_BONUS.has(player)) {
				personalFactor = goldDonatorTokenFactor;
			} else if (MartijnsRewardTokensPermission.IRON_DONATOR_TOKEN_BONUS.has(player)) {
				personalFactor = ironDonatorTokenFactor;
			} else if (MartijnsRewardTokensPermission.STONE_DONATOR_TOKEN_BONUS.has(player)) {
				personalFactor = stoneDonatorTokenFactor;
			}
			addTokens(playerIdentifier, regularTokensPerMinute*personalFactor*gettingSpeedFactor);
			int newFlooredTokens = getFlooredTokens(playerIdentifier);
			if (oldFlooredTokens != newFlooredTokens/* && (newFlooredTokens == 10 || newFlooredTokens == 30 || newFlooredTokens == 75 || MathUtils.isDivisable(newFlooredTokens, 50))*/) {
				// If either the number of tokens equals the price of a pack, or it is divisible by 50 and at least the cost of the home pack
				boolean shouldSendMessage = false;
				for (RewardPack pack : RewardsManager.instance().getRewardPacks(player)) {
					if (newFlooredTokens == pack.getPrice() || (pack instanceof NewHomeRewardPack && newFlooredTokens >= pack.getPrice() && MathUtils.isDivisable(newFlooredTokens, 50))) {
						shouldSendMessage = true;
						break;
					}
				}
				if (shouldSendMessage) {
					player.sendMessage(ChatColor.WHITE + "You have " + ChatColor.GOLD + newFlooredTokens + ChatColor.WHITE + " " + Locale.getTokenCurrencyString(newFlooredTokens) + "!");
					player.sendMessage(ChatColor.WHITE + "Try " + ChatColor.GRAY + /*"/tokens" + ChatColor.WHITE + " or " + ChatColor.GRAY + */"/rewards" + ChatColor.WHITE + " to exchange them");
				}
			}
		}
	}
	
	void saveToDatabase(PlayerIdentifier playerIdentifier) {
		databaseTable.saveRow(new Pair<>(playerIdentifier, tokens.get(playerIdentifier)), e -> {
			logger.severe("Exception while saving player reward tokens to database:");
			e.printStackTrace();
		});
	}
	
	private void readAllFromDatabase() {
		int version;
		try {
			version = MartijnsRewardTokensPlugin.instance().getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				Pair.putAll(databaseTable.getAllRowValues(), tokens);
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player reward tokens from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player reward tokens from database with version " + version);
		}
		// For importing old data
		if (OldDataImporter.read(this)) {
			logger.info("Finished importing old data");
		}
	}
	
}
