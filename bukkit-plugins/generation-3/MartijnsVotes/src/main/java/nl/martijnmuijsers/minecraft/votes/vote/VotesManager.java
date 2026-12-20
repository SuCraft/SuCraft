package nl.martijnmuijsers.minecraft.votes.vote;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import nl.martijnmuijsers.minecraft.votes.main.MartijnsVotesPlugin;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class VotesManager {
	
	private static VotesManager instance = null;
	public static VotesManager instance() {
		if (instance == null) {
			instance = new VotesManager();
		}
		return instance;
	}
	
	public static Logger logger;
	
	private VotesManager() {
		logger = new Logger(MartijnsVotesPlugin.instance(), "Votes");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsVotesPlugin.instance().getDatabaseManager().getDatabase(), "votes", playerIdentifier -> playerIdentifier.getUUID().toString(), votesList -> votesList.getPlayerIdentifier(), PlayerVotesList::toJSON, PlayerVotesList::fromJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, PlayerVotesList, PlayerVotesList> databaseTable;
	
	Map<PlayerIdentifier, PlayerVotesList> votesLists = new HashMap<>();
	
	public PlayerVotesList getVotesList(PlayerIdentifier playerIdentifier) {
		PlayerVotesList votesList = votesLists.get(playerIdentifier);
		if (votesList == null) {
			votesList = PlayerVotesList.createEmpty(playerIdentifier);
			votesLists.put(playerIdentifier, votesList);
			saveToDatabase(votesList);
		}
		return votesList;
	}
	
	public void saveToDatabaseVotesListFor(PlayerIdentifier playerIdentifier) {
		saveToDatabase(getVotesList(playerIdentifier));
	}
	
	/**
	 * This method is not called automatically when something changes: this method must be called by each external operation that modifies something in the votes list 
	 */
	public void saveToDatabase(PlayerVotesList votesList) {
		databaseTable.saveRow(votesList, e -> {
			logger.severe("Exception while saving player votes list to database:");
			e.printStackTrace();
		});
	}
	
	private void readAllFromDatabase() {
		int version;
		try {
			version = MartijnsVotesPlugin.instance().getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				for (PlayerVotesList votesList : databaseTable.getAllRowValues()) {
					votesLists.put(votesList.getPlayerIdentifier(), votesList);
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player votes from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player votes from database with version " + version);
		}
	}
	
}
