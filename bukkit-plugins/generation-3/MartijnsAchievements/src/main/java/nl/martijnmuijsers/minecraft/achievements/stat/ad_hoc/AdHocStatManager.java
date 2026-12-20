package nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.event.BeforePlayerJoinOrPresentAtPluginEnableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.profile.PlayerProfile;

public class AdHocStatManager implements Listener {
	
	private static AdHocStatManager instance;
	public static AdHocStatManager instance() {
		if (instance == null) {
			instance = new AdHocStatManager();
		}
		return instance;
	}
	
	public static final long saveToDatabaseTickInterval = 3*60*20; // 3 minutes
	
	public static Logger logger;
	
	private AdHocStatManager() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Ad hoc stats");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsAchievementsPlugin.instance().getDatabaseManager().getDatabase(), "ad_hoc_stats", playerIdentifier -> playerIdentifier.getUUID().toString(), PlayerProfile::getPlayerIdentifier, PlayerAdHocStatValuesList::toJSON, PlayerAdHocStatValuesList::fromJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.registeringEventsText);
		MartijnsAchievementsPlugin.instance().registerEvents(this);
		logger.info(Logger.schedulingTasksText);
		new BukkitRunnable() {
			
			@Override
			public void run() {
				Set<PlayerIdentifier> playerIdentifiersToUpdatesValuesOf = new HashSet<>();
				playerIdentifiersToUpdatesValuesOf.addAll(getAdHocStatValuesLists().keySet());
				playerIdentifiersToUpdatesValuesOf.addAll(Bukkit.getOnlinePlayers().stream().map(PlayerIdentifier::getByPlayer).collect(Collectors.toList()));
				for (AdHocStatKey key : getKeys()) {
					key.updateAllValuesFromGatheredValues(playerIdentifiersToUpdatesValuesOf);
				}
				boolean savedSomeChangesToDatabase = false;
				Map<PlayerIdentifier, PlayerAdHocStatValuesList> newAdHocStatValuesLists = new HashMap<>();
				for (Entry<PlayerIdentifier, PlayerAdHocStatValuesList> entry : getAdHocStatValuesLists().entrySet()) {
					if (entry.getValue().saveToDatabaseIfChangedSinceLastSaveToDatabase()) {
						savedSomeChangesToDatabase = true;
					}
					// Remove from internal memory if player is no longer online
					if (entry.getKey().isOnline()) {
						newAdHocStatValuesLists.put(entry.getKey(), entry.getValue());
					}
				}
				if (savedSomeChangesToDatabase) {
					logger.info("Saved changes to database");
				}
				setAdHocStatValuesLists(newAdHocStatValuesLists);
			}
			
		}.runTaskTimer(MartijnsAchievementsPlugin.instance(), saveToDatabaseTickInterval, saveToDatabaseTickInterval);
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, PlayerAdHocStatValuesList, PlayerAdHocStatValuesList> databaseTable;
	
	@Getter(AccessLevel.PROTECTED)
	private List<AdHocStatKey> keys = new ArrayList<>();
	@Getter(AccessLevel.PROTECTED)@Setter(AccessLevel.PROTECTED)
	private Map<PlayerIdentifier, PlayerAdHocStatValuesList> adHocStatValuesLists = new HashMap<>();
	
	public AdHocStatKey getKeyForGathererAndRegisterGatherer(AdHocValueGatherer valueGatherer) {
		AdHocStatKey keyForGatherer = getExistingKeyOrAdd(valueGatherer.createKey());
		keyForGatherer.valueGatherers.add(valueGatherer);
		return keyForGatherer;
	}
	
	public AdHocStatKey getExistingKeyOrAdd(AdHocStatKey givenKey) {
		for (AdHocStatKey existingKey : keys) {
			if (existingKey.equals(givenKey)) {
				return existingKey;
			}
		}
		keys.add(givenKey);
		return givenKey;
	}
	
	public PlayerAdHocStatValuesList getAdHocStatValuesList(Player player) {
		return getAdHocStatValuesList(PlayerIdentifier.getByPlayer(player));
	}
	
	public PlayerAdHocStatValuesList getAdHocStatValuesList(PlayerIdentifier playerIdentifier) {
		PlayerAdHocStatValuesList adHocStatValuesList = adHocStatValuesLists.get(playerIdentifier);
		// Don't create an empty one: do this when the player joins so to make sure no-one gets a result before we had a chance to load from the database
		/*if (adHocStatValuesList == null) {
			adHocStatValuesList = PlayerAdHocStatValuesList.createEmpty(playerIdentifier);
			adHocStatValuesLists.put(playerIdentifier, adHocStatValuesList);
		}*/
		return adHocStatValuesList;
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(BeforePlayerJoinOrPresentAtPluginEnableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			readFromDatabaseOrCreateEmptyIfNotAlreadyInInternalMemory(PlayerIdentifier.getByPlayer(event.getPlayer()));
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			Player player = event.getPlayer();
			PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
			Collection<PlayerIdentifier> playerIdentifierSingleton = Collections.singleton(playerIdentifier);
			for (AdHocStatKey key : keys) {
				key.updateAllValuesFromGatheredValues(playerIdentifierSingleton);
			}
			PlayerAdHocStatValuesList adHocStatValuesList = getAdHocStatValuesList(player);
			if (adHocStatValuesList != null) {
				adHocStatValuesList.saveToDatabaseIfChangedSinceLastSaveToDatabase();
			}
		}
	}
	
	private void readFromDatabaseOrCreateEmptyIfNotAlreadyInInternalMemory(PlayerIdentifier playerIdentifier) {
		if (adHocStatValuesLists.containsKey(playerIdentifier)) {
			return;
		}
		readFromDatabase(playerIdentifier);
		if (!adHocStatValuesLists.containsKey(playerIdentifier)) {
			adHocStatValuesLists.put(playerIdentifier, PlayerAdHocStatValuesList.createEmpty(playerIdentifier));
		}
	}
	
	private void readFromDatabase(PlayerIdentifier playerIdentifier) {
		int version;
		try {
			version = MartijnsAchievementsPlugin.instance().getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				Optional<PlayerAdHocStatValuesList> adHocStatValuesList = databaseTable.getRowValueByLookup(playerIdentifier);
				if (adHocStatValuesList.isPresent()) {
					adHocStatValuesLists.put(playerIdentifier, adHocStatValuesList.get());
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player ad hoc stat values from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player ad hoc stat values from database with version " + version);
		}
	}
	
	/**
	 * This method is called automatically by PlayerAdHocStatValuesList when updated and a database update is appropriate (currently shouldn't happen, since we don't want this to be saved to the database for every update)
	 * This method is also called by PlayerAdHocStatValuesList.saveToDatabaseIfChangedSinceLastSaveToDatabase during the regular saving to the database of all ad hoc stats
	 */
	public void saveToDatabase(PlayerAdHocStatValuesList adHocStatValuesList) {
		databaseTable.saveRow(adHocStatValuesList, e -> {
			logger.severe("Exception while saving player ad hoc stat values list to database:");
			e.printStackTrace();
		});
		//System.out.println("saved row " + adHocStatValuesList);
	}
	
}
