package nl.martijnmuijsers.minecraft.achievements.stat;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.minecraft.achievements.stat.minecraft_statistic.MinecraftStatisticCounter;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.FilledInStatParameterValues;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.math.LongOrDouble;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.event.BeforePlayerJoinOrPresentAtPluginEnableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.profile.PlayerProfile;

public class StatManager implements Listener {
	
	private static StatManager instance;
	public static StatManager instance() {
		if (instance == null) {
			instance = new StatManager();
		}
		return instance;
	}
	
	public static final long saveToDatabaseTickInterval = 10*60*20; // 10 minutes
	
	public static Logger logger;
	
	private StatManager() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Stats");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsAchievementsPlugin.instance().getDatabaseManager().getDatabase(), "stats", playerIdentifier -> playerIdentifier.getUUID().toString(), PlayerProfile::getPlayerIdentifier, PlayerStatValuesList::toJSON, PlayerStatValuesList::fromJSON);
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
				boolean savedSomeChangesToDatabase = false;
				Map<PlayerIdentifier, PlayerStatValuesList> newStatValuesLists = new HashMap<>();
				for (Entry<PlayerIdentifier, PlayerStatValuesList> entry : getStatValuesLists().entrySet()) {
					if (entry.getValue().saveToDatabaseIfChangedSinceLastSaveToDatabase()) {
						savedSomeChangesToDatabase = true;
					}
					// Remove from internal memory if player is no longer online
					if (entry.getKey().isOnline()) {
						newStatValuesLists.put(entry.getKey(), entry.getValue());
					}
				}
				if (savedSomeChangesToDatabase) {
					logger.info("Saved changes to database");
				}
				setStatValuesLists(newStatValuesLists);
			}
			
		}.runTaskTimer(MartijnsAchievementsPlugin.instance(), saveToDatabaseTickInterval, saveToDatabaseTickInterval);
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, PlayerStatValuesList, PlayerStatValuesList> databaseTable;
	
	@Getter
	private List<Stat> stats = new ArrayList<>();
	private Map<String, Stat> statsById = new HashMap<>();
	@Getter(AccessLevel.PROTECTED)@Setter(AccessLevel.PROTECTED)
	private Map<PlayerIdentifier, PlayerStatValuesList> statValuesLists = new HashMap<>();
	
	public List<RealStat> getRealStats() {
		return stats.stream().filter(stat -> stat instanceof RealStat).map(stat -> (RealStat) stat).collect(Collectors.toList());
	}
	
	public Optional<Stat> getStatById(String statId) {
		return Optional.ofNullable(statsById.get(statId));
	}
	
	public Stat getStatOrCreateFakeStatById(String statId) {
		Optional<Stat> foundStat = getStatById(statId);
		if (foundStat.isPresent()) {
			return foundStat.get();
		}
		FakeStat fakeStat = new FakeStat(statId, new ArrayList<>());
		stats.add(fakeStat);
		statsById.put(fakeStat.getId(), fakeStat);
		logger.warning("Had to create a stat with id '" + statId + "' that is not actually defined in the configuration (but probably still exists in the database): this is not a problem but you are being warned just in case the removal of this stat from the configuration was unintended");
		return fakeStat;
	}
	
	/**
	 * Should only be called by AchievementParser
	 */
	public void addParsedStat(RealStat stat) {
		stats.add(stat);
		statsById.put(stat.getId(), stat);
	}
	
	public PlayerStatValuesList getStatValuesList(Player player) {
		return getStatValuesList(PlayerIdentifier.getByPlayer(player));
	}
	
	public PlayerStatValuesList getStatValuesList(PlayerIdentifier playerIdentifier) {
		return statValuesLists.get(playerIdentifier);
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(BeforePlayerJoinOrPresentAtPluginEnableEvent event) {
		Player player = event.getPlayer();
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			readFromDatabaseOrCreateEmptyIfNotAlreadyInInternalMemory(PlayerIdentifier.getByPlayer(player));
			PlayerStatValuesList statValuesList = getStatValuesList(player);
			for (RealStat stat : getRealStats()) {
				logger.debug(() -> "Determing Minecraft counters for stat '" + stat.getId() + "'");
				for (MinecraftStatisticCounter minecraftStatisticCounter : stat.getMinecraftStatisticCounters()) {
					logger.debug(() -> "One counter (with type '" + minecraftStatisticCounter.getStatisticType() + "' and names '" + minecraftStatisticCounter.getStatisticNames() + "' has values:");
					Map<FilledInStatParameterValues, LongOrDouble> values = minecraftStatisticCounter.getValues(player);
					for (Entry<FilledInStatParameterValues, LongOrDouble> entry : values.entrySet()) {
						LongOrDouble existingValue = statValuesList.getValueOrDefault(stat, entry.getKey());
						LongOrDouble newValue = LongOrDouble.max(entry.getValue(), existingValue);
						logger.debug(() -> entry.getKey() + " = " + entry.getValue());
						if (!newValue.equals(existingValue)) {
							statValuesList.setValue(stat, entry.getKey(), newValue, false);
						}
					}
				}
			}
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			Player player = event.getPlayer();
			PlayerStatValuesList statValuesList = getStatValuesList(player);
			if (statValuesList != null) {
				statValuesList.saveToDatabaseIfChangedSinceLastSaveToDatabase();
			}
		}
	}
	
	private void readFromDatabaseOrCreateEmptyIfNotAlreadyInInternalMemory(PlayerIdentifier playerIdentifier) {
		if (statValuesLists.containsKey(playerIdentifier)) {
			return;
		}
		readFromDatabase(playerIdentifier);
		if (!statValuesLists.containsKey(playerIdentifier)) {
			statValuesLists.put(playerIdentifier, PlayerStatValuesList.createEmpty(playerIdentifier));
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
				Optional<PlayerStatValuesList> statValuesList = databaseTable.getRowValueByLookup(playerIdentifier);
				if (statValuesList.isPresent()) {
					statValuesLists.put(playerIdentifier, statValuesList.get());
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player stat values from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player stat values from database with version " + version);
		}
	}
	
	/**
	 * This method is called automatically by PlayerStatValuesList when updated and a database update is appropriate (currently shouldn't happen, since we don't want this to be saved to the database for every update)
	 * This method is also called by PlayerStatValuesList.saveToDatabaseIfChangedSinceLastSaveToDatabase during the regular saving to the database of all stats
	 */
	public void saveToDatabase(PlayerStatValuesList statValuesList) {
		databaseTable.saveRow(statValuesList, e -> {
			logger.severe("Exception while saving player stat values list to database:");
			e.printStackTrace();
		});
		//System.out.println("saved row " + statValuesList);
	}
	
}
