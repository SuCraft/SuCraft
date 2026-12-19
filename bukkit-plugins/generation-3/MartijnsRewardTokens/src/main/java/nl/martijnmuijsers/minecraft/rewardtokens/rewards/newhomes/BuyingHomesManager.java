package nl.martijnmuijsers.minecraft.rewardtokens.rewards.newhomes;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.homes.home.HomesManager;
import nl.martijnmuijsers.minecraft.rewardtokens.main.MartijnsRewardTokensPlugin;
import nl.martijnmuijsers.minecraft.rewardtokens.rewards.RewardsManager;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class BuyingHomesManager {
	
	static final String playerDatabaseKey = "player";
	static final String amountOfBoughtHomesDatabaseKey = "bought_homes_amount";
	
	private static BuyingHomesManager instance;
	public static BuyingHomesManager instance() {
		if (instance == null) {
			instance = new BuyingHomesManager();
		}
		return instance;
	}
	
	private static final int firstHomeCost = 50;
	private static final int marginalHomeCost = 25;
	private static final int maxHomeCost = 500;
	
	private static final String packDescription = "A new home to teleport to";
	
	public static Logger logger;
	
	private BuyingHomesManager() {
		logger = new Logger(RewardsManager.logger, "Buying homes");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsRewardTokensPlugin.instance().getDatabaseManager().getDatabase(), "bought_homes", playerIdentifier -> playerIdentifier.getUUID().toString(), playerIdentifierAndAmount -> playerIdentifierAndAmount.first(), playerIdentifierAndAmount -> playerIdentifierAndAmount.applyFirst(playerIdentifier -> playerIdentifier.getUUID().toString()).toJSON(playerDatabaseKey, amountOfBoughtHomesDatabaseKey), playerIdentifierAndAmountJSON -> new Pair<>(PlayerIdentifier.getByUUIDStringWithoutMandatoryException(playerIdentifierAndAmountJSON.getString(playerDatabaseKey), false).get(), playerIdentifierAndAmountJSON.getInt(amountOfBoughtHomesDatabaseKey)));
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, Pair<PlayerIdentifier, Integer>, Pair<PlayerIdentifier, Integer>> databaseTable;
	
	Map<PlayerIdentifier, Integer> boughtHomes = new HashMap<>();
	
	public int getNumberOfBoughtHomes(PlayerIdentifier playerIdentifier) {
		return Optional.ofNullable(boughtHomes.get(playerIdentifier)).orElse(0);
	}
	
	public void incrementNumberOfBoughtHomes(PlayerIdentifier playerIdentifier) {
		boughtHomes.put(playerIdentifier, getNumberOfBoughtHomes(playerIdentifier)+1);
		saveToDatabase(playerIdentifier);
	}
	
	public NewHomeRewardPack getNewHomePack(Player player) {
		PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
		@SuppressWarnings("hiding")
		int boughtHomes = getNumberOfBoughtHomes(playerIdentifier);
		int homePrice = Math.min(boughtHomes*marginalHomeCost+firstHomeCost, maxHomeCost);
		int existingHomes = HomesManager.instance().getHomesList(playerIdentifier).getNumberOfSlots();
		int homeNumber = existingHomes+1;
		return new NewHomeRewardPack(homePrice, packDescription, homeNumber);
	}
	
	void saveToDatabase(PlayerIdentifier playerIdentifier) {
		databaseTable.saveRow(new Pair<>(playerIdentifier, boughtHomes.get(playerIdentifier)), e -> {
			logger.severe("Exception while saving player bought homes amount to database:");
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
				Pair.putAll(databaseTable.getAllRowValues(), boughtHomes);
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player bought homes amount from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player bought homes amount from database with version " + version);
		}
		// For importing old data
		if (OldDataImporter.read(this)) {
			logger.info("Finished importing old data");
		}
	}
	
}
