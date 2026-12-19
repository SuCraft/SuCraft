package nl.martijnmuijsers.minecraft.homes.home;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.sucraft.common.chunk.ChunkCoordinates;

import net.md_5.bungee.api.ChatColor;
import nl.martijnmuijsers.minecraft.homes.main.MartijnsHomesPlugin;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.collection.Wrapper;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.world.MultipleChunkTickets;
import nl.martijnmuijsers.util.minecraft.world.WorldDoesNotExistException;

public class HomesManager {
	
	private static HomesManager instance = null;
	public static HomesManager instance() {
		if (instance == null) {
			instance = new HomesManager();
		}
		return instance;
	}
	
	public static final String martijnUsername = "Martijn";
	
	public static final long setDelayIntervalInSeconds = 10*60;
	public static final String inSetDelayMessage = ChatColor.WHITE + "You can only change a home every 10 minutes!";
	
	public static final boolean keepHomesLoaded = false;
	public static final int numberOfHomesToKeepLoadedPerPlayer = 4;
	public static final int keepLoadedRadius = 2;
	
	public static Logger logger;
	
	private HomesManager() {
		logger = new Logger(MartijnsHomesPlugin.instance(), "Homes");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsHomesPlugin.instance().getDatabaseManager().getDatabase(), "homes", playerIdentifier -> playerIdentifier.getUUID().toString(), homesList -> homesList.getPlayerIdentifier(), PlayerHomesList::toJSON, PlayerHomesList::fromJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, PlayerHomesList, PlayerHomesList> databaseTable;
	
	Map<PlayerIdentifier, PlayerHomesList> homesLists = new HashMap<>();
	
	public Stream<HomeSlot> getAllHomesStream() {
		return homesLists.values().stream().flatMap(homesList -> homesList.getSlots().stream());
	}
	
	public Stream<HomeSlot> getAllHomesExceptMartijnsStream() {
		return homesLists.values().stream().filter(homesList -> !homesList.getPlayerIdentifier().getNameOrUUIDString(false).equalsIgnoreCase(martijnUsername)).flatMap(homesList -> homesList.getSlots().stream());
	}
	
	public Stream<SetHomeSlot> getAllSetHomesStream() {
		return getAllHomesStream().filter(home -> home.isSet()).map(home -> (SetHomeSlot) home);
	}
	
	public Stream<SetHomeSlot> getAllSetHomesExceptMartijnsStream() {
		return getAllHomesExceptMartijnsStream().filter(home -> home.isSet()).map(home -> (SetHomeSlot) home);
	}
	
	public PlayerHomesList getHomesList(PlayerIdentifier playerIdentifier) {
		PlayerHomesList homesList = homesLists.get(playerIdentifier);
		if (homesList == null) {
			homesList = PlayerHomesList.createEmpty(playerIdentifier);
			homesLists.put(playerIdentifier, homesList);
			saveToDatabase(homesList);
		}
		return homesList;
	}
	
	public Optional<SetHomeSlot> getClosestHome(Player player) {
		return getClosestHome(player.getLocation(), Double.POSITIVE_INFINITY);
	}
	
	public Optional<SetHomeSlot> getClosestHome(Player player, double maxDistance) {
		return getClosestHome(player.getLocation(), getHomesList(PlayerIdentifier.getByPlayer(player)).getSetHomesStream(), maxDistance);
	}
	
	public Optional<SetHomeSlot> getClosestHome(Location location) {
		return getClosestHome(location, Double.POSITIVE_INFINITY);
	}
	
	public Optional<SetHomeSlot> getClosestHome(Location location, double maxDistance) {
		return getClosestHome(location, getAllSetHomesStream(), maxDistance);
	}
	
	public Optional<SetHomeSlot> getClosestHome(Location location, Stream<SetHomeSlot> possibleHomes) {
		return getClosestHome(location, possibleHomes, Double.POSITIVE_INFINITY);
	}
	
	public Optional<SetHomeSlot> getClosestHome(Location location, Stream<SetHomeSlot> possibleHomes, double maxDistance) {
		Wrapper<SetHomeSlot> foundHome = new Wrapper<>();
		possibleHomes.forEach(possibleHome -> {
			try {
				if (possibleHome.getLocation().getWorld().equals(location.getWorld())) {
					double distance = possibleHome.getLocation().distance(location);
					if (distance < maxDistance || maxDistance == Double.POSITIVE_INFINITY) {
						if (foundHome.getValue() == null || distance < foundHome.getValue().getLocation().distance(location)) {
							foundHome.setValue(possibleHome);
						}
					}
				}
			} catch (@SuppressWarnings("unused") WorldDoesNotExistException e) {}
		});
		return Optional.ofNullable(foundHome.getValue());
	}
	
	public void updateLoadingHomesDueToTeleportOrSetOwnHome(PlayerIdentifier playerIdentifier, SetHomeSlot home) {
		if (!keepHomesLoaded) {
			return;
		}
		PlayerHomesList homesList = HomesManager.instance().getHomesList(playerIdentifier);
		if (homesList.getLastUseIndexOfHomeNumber(home.getNumber()) != 0) {
			homesList.setMostRecentlyUsedHomeNumber(home.getNumber());
			HomesManager.instance().saveToDatabase(homesList);
		}
		if (HomesManager.numberOfHomesToKeepLoadedPerPlayer > 0) {
			// The home is the most recently loaded (and we want to keep some homes loaded), so we must load it
			loadRadiusAroundHome(home);
			// Since this home moved from outside of the top to inside of the top, we may have pushed a home out of the top, check for such a home and unload it
			if (homesList.getHomeNumbersOrderedByLastUse().size() > HomesManager.numberOfHomesToKeepLoadedPerPlayer) {
				homesList.getSlotByNumber(homesList.getHomeNumbersOrderedByLastUse().get(HomesManager.numberOfHomesToKeepLoadedPerPlayer)).ifPresent(homeToUnload -> unloadRadiusAroundHome(homeToUnload));
			}
		}
	}
	
	private final Set<HomeSlot> loadedHomes = new HashSet<>();
	
	public void loadRadiusAroundHome(HomeSlot home) {
		if (!keepHomesLoaded) {
			return;
		}
		if (home instanceof SetHomeSlot setHome) {
			if (!loadedHomes.add(home)) {
				return;
			}
			ChunkCoordinates chunkCoordinates = setHome.getChunk();
			for (int dx = -keepLoadedRadius; dx <= keepLoadedRadius; dx++) {
				for (int dz = -keepLoadedRadius; dz <= keepLoadedRadius; dz++) {
					MultipleChunkTickets.incrementTicketCount(MartijnsHomesPlugin.instance(), chunkCoordinates.getRelative(dx, dz));
				}
			}
		}
	}
	
	public void unloadRadiusAroundHome(HomeSlot home) {
		if (!keepHomesLoaded) {
			return;
		}
		if (home instanceof SetHomeSlot setHome) {
			if (!loadedHomes.remove(home)) {
				return;
			}
			ChunkCoordinates chunkCoordinates = setHome.getChunk();
			for (int dx = -keepLoadedRadius; dx <= keepLoadedRadius; dx++) {
				for (int dz = -keepLoadedRadius; dz <= keepLoadedRadius; dz++) {
					MultipleChunkTickets.decrementTicketCount(MartijnsHomesPlugin.instance(), chunkCoordinates.getRelative(dx, dz));
				}
			}
		}
	}
	
	/**
	 * This method is not called automatically when something changes: this method must be called by each external operation that modifies something in the homes list 
	 */
	public void saveToDatabase(PlayerHomesList homesList) {
		databaseTable.saveRow(homesList, e -> {
			logger.severe("Exception while saving player homes list to database:");
			e.printStackTrace();
		});
	}
	
	private void readAllFromDatabase() {
		int version;
		try {
			version = MartijnsHomesPlugin.instance().getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				for (PlayerHomesList homesList : databaseTable.getAllRowValues()) {
					homesLists.put(homesList.getPlayerIdentifier(), homesList);
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player homes from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player homes from database with version " + version);
		}
		// For importing old data
		if (OldDataImporter.read(this)) {
			logger.info("Finished importing old data");
		}
	}
	
}
