package nl.martijnmuijsers.minecraft.trust.trust;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import nl.martijnmuijsers.minecraft.trust.main.MartijnsTrustPlugin;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class TrustListsManager {
	
	private static TrustListsManager instance = null;
	public static TrustListsManager instance() {
		if (instance == null) {
			instance = new TrustListsManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private TrustListsManager() {
		logger = new Logger(MartijnsTrustPlugin.instance(), "Trust lists");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(
				MartijnsTrustPlugin.instance().getDatabaseManager().getDatabase(), "trust_lists", 
				playerIdentifier -> playerIdentifier.getUUID().toString(),
				peopleList -> peopleList.getPlayerIdentifier(),
				PlayerTrustPeopleList::toJSON,
				PlayerTrustPeopleList::fromJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, PlayerTrustPeopleList, PlayerTrustPeopleList> databaseTable;
	
	Map<PlayerIdentifier, PlayerTrustPeopleList> peopleLists = new HashMap<>();
	
	public @NotNull PlayerTrustPeopleList getPeopleList(Player player) {
		return getPeopleList(PlayerIdentifier.getByPlayer(player));
	}
	
	public @NotNull PlayerTrustPeopleList getPeopleList(PlayerIdentifier playerIdentifier) {
		PlayerTrustPeopleList peopleList = peopleLists.get(playerIdentifier);
		if (peopleList == null) {
			peopleList = PlayerTrustPeopleList.createEmpty(playerIdentifier);
			peopleLists.put(playerIdentifier, peopleList);
			saveToDatabase(peopleList);
		}
		return peopleList;
	}
	
	/**
	 * This method is not called automatically when something changes: this method must be called by each external operation that modifies something in the people list 
	 */
	public void saveToDatabase(PlayerTrustPeopleList peopleList) {
		databaseTable.saveRow(peopleList, e -> {
			logger.severe("Exception while saving player trusted people list to database:");
			e.printStackTrace();
		});
	}
	
	private void readAllFromDatabase() {
		int version;
		try {
			version = MartijnsTrustPlugin.instance().getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				for (PlayerTrustPeopleList peopleList : databaseTable.getAllRowValues()) {
					peopleLists.put(peopleList.getPlayerIdentifier(), peopleList);
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player trusted people lists from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player trusted people lists from database with version " + version);
		}
	}
	
}
