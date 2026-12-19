package nl.martijnmuijsers.minecraft.economy.money;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import nl.martijnmuijsers.minecraft.economy.main.MartijnsEconomyPlugin;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class MoneyManager {
	
	public static final double atomicSize = 0.0001, bonusEpsilon = 0.0000001;
	
	public static double longMoneyToDoubleMoney(long amount, boolean addBonusEpsilon) {
		double doubleAmount = amount*atomicSize;
		if (addBonusEpsilon) {
			doubleAmount += bonusEpsilon;
		}
		return doubleAmount;
	}
	
	public static long doubleMoneyToLongMoney(double amount) {
		return Math.round(amount/atomicSize);
	}
	
	static final String playerDatabaseKey = "player";
	static final String amountDatabaseKey = "amount";
	
	private static MoneyManager instance = null;
	public static MoneyManager instance() {
		if (instance == null) {
			instance = new MoneyManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private MoneyManager() {
		logger = new Logger(MartijnsEconomyPlugin.instance(), "Money");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsEconomyPlugin.instance().getDatabaseManager().getDatabase(), "money", playerIdentifier -> playerIdentifier.getUUID().toString(), playerIdentifierAndAmount -> playerIdentifierAndAmount.first(), playerIdentifierAndAmount -> playerIdentifierAndAmount.applyFirst(playerIdentifier -> playerIdentifier.getUUID().toString()).toJSON(playerDatabaseKey, amountDatabaseKey), playerIdentifierAndAmountJSON -> new Pair<>(PlayerIdentifier.getByUUIDStringWithoutMandatoryException(playerIdentifierAndAmountJSON.getString(playerDatabaseKey), false).get(), playerIdentifierAndAmountJSON.getLong(amountDatabaseKey)));
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, Pair<PlayerIdentifier, Long>, Pair<PlayerIdentifier, Long>> databaseTable;
	
	Map<PlayerIdentifier, Long> money = new HashMap<>();
	
	public double getMoneyDouble(PlayerIdentifier playerIdentifier) {
		return getMoneyDouble(playerIdentifier, true);
	}
	
	public double getMoneyDouble(PlayerIdentifier playerIdentifier, boolean addBonusEpsilon) {
		return longMoneyToDoubleMoney(getMoneyLong(playerIdentifier), addBonusEpsilon);
	}
	
	public long getMoneyLong(PlayerIdentifier playerIdentifier) {
		return getMoneyLong(Optional.of(playerIdentifier));
	}
	
	public double getMoneyDouble(Optional<PlayerIdentifier> playerIdentifier) {
		return longMoneyToDoubleMoney(getMoneyLong(playerIdentifier), true);
	}
	
	public long getMoneyLong(Optional<PlayerIdentifier> playerIdentifier) {
		if (!playerIdentifier.isPresent()) {
			return 0;
		}
		Long amount = money.get(playerIdentifier.get());
		if (amount == null) {
			return 0;
		}
		return amount;
	}
	
	public boolean addMoneyDouble(PlayerIdentifier playerIdentifier, double amount) {
		return addMoneyLong(playerIdentifier, doubleMoneyToLongMoney(amount));
	}
	
	public boolean addMoneyLong(PlayerIdentifier playerIdentifier, long amount) {
		setMoneyLong(playerIdentifier, getMoneyLong(playerIdentifier)+amount);
		return true;
	}
	
	public boolean subtractMoneyDouble(PlayerIdentifier playerIdentifier, double amount) {
		return subtractMoneyLong(playerIdentifier, doubleMoneyToLongMoney(amount));
	}
	
	public boolean subtractMoneyLong(PlayerIdentifier playerIdentifier, long amount) {
		setMoneyLong(playerIdentifier, getMoneyLong(playerIdentifier)-amount);
		return true;
	}
	
	public boolean setMoneyDouble(PlayerIdentifier playerIdentifier, double amount) {
		return setMoneyLong(playerIdentifier, doubleMoneyToLongMoney(amount));
	}
	
	public boolean setMoneyLong(PlayerIdentifier playerIdentifier, long amount) {
		money.put(playerIdentifier, amount);
		saveToDatabase(playerIdentifier);
		return true;
	}
	
	public boolean hasAtLeastMoneyDouble(PlayerIdentifier playerIdentifier, double amount) {
		return hasAtLeastMoneyLong(playerIdentifier, doubleMoneyToLongMoney(amount));
	}
	
	public boolean hasAtLeastMoneyLong(PlayerIdentifier playerIdentifier, long amount) {
		return hasAtLeastMoneyLong(Optional.of(playerIdentifier), amount);
	}
	
	public boolean hasAtLeastMoneyDouble(Optional<PlayerIdentifier> playerIdentifier, double amount) {
		return hasAtLeastMoneyLong(playerIdentifier, doubleMoneyToLongMoney(amount));
	}
	
	public boolean hasAtLeastMoneyLong(Optional<PlayerIdentifier> playerIdentifier, long amount) {
		return getMoneyLong(playerIdentifier) >= amount;
	}
	
	void saveToDatabase(PlayerIdentifier playerIdentifier) {
		databaseTable.saveRow(new Pair<>(playerIdentifier, money.get(playerIdentifier)), e -> {
			logger.severe("Exception while saving player money to database:");
			e.printStackTrace();
		});
	}
	
	private void readAllFromDatabase() {
		int version;
		try {
			version = MartijnsEconomyPlugin.instance().getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				Pair.putAll(databaseTable.getAllRowValues(), money);
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player money from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player money from database with version " + version);
		}
		// For importing old data
		if (OldDataImporter.read(this)) {
			logger.info("Finished importing old data");
		}
	}
	
}
