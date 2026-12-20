package nl.martijnmuijsers.minecraft.achievements.achievement.player;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementManager;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerJoinOrPresentAtPluginEnableEvent;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

public class PlayerAchievementsManager implements Listener {
	
	private static PlayerAchievementsManager instance;
	@SuppressWarnings("unused")
	public static PlayerAchievementsManager instance() {
		if (instance == null) {
			new PlayerAchievementsManager();
		}
		return instance;
	}
	
	public static final long checkAllAchievementsAfterJoinDelay = 10;
	
	public static Logger logger;
	
	private PlayerAchievementsManager() {
		instance = this;
		logger = new Logger(AchievementManager.logger, "Players' achievements");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = TextKeyJSONValueTable.throughLookupFunction(MartijnsAchievementsPlugin.instance().getDatabaseManager().getDatabase(), "achievements", playerIdentifier -> playerIdentifier.getUUID().toString(), achievementsList -> achievementsList.getPlayerIdentifier(), PlayerAchievementsList::toJSON, PlayerAchievementsList::fromJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database table:");
			e.printStackTrace();
		}
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
		logger.info(Logger.registeringEventsText);
		MartijnsAchievementsPlugin.instance().registerEvents(this);
	}
	
	final AbstractTableWithRowLookup<PlayerIdentifier, PlayerAchievementsList, PlayerAchievementsList> databaseTable;
	
	private Map<PlayerIdentifier, PlayerAchievementsList> achievementsLists = new HashMap<>();
	private Set<PlayerIdentifier> canCheckAchievementsPlayers = new HashSet<>();
	
	public boolean canCheckPlayerAchievements(Player player) {
		return canCheckAchievementsPlayers.contains(PlayerIdentifier.getByPlayer(player));
	}
	
	public Collection<PlayerAchievementsList> getAchievementsLists() {
		return achievementsLists.values();
	}
	
	public @Nullable PlayerAchievementsList getAchievementsListOrNullIfNotExists(PlayerIdentifier playerIdentifier) {
		return achievementsLists.get(playerIdentifier);
	}
	
	public @NotNull PlayerAchievementsList getAchievementsListOrNew(PlayerIdentifier playerIdentifier) {
		PlayerAchievementsList achievementsList = achievementsLists.get(playerIdentifier);
		if (achievementsList == null) {
			achievementsList = PlayerAchievementsList.createEmpty(playerIdentifier);
			achievementsLists.put(playerIdentifier, achievementsList);
			saveToDatabase(achievementsList);
		}
		return achievementsList;
	}
	
	public @NotNull PlayerAchievementsList getAchievementsListOrNew(Player player) {
		return getAchievementsListOrNew(PlayerIdentifier.getByPlayer(player));
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerJoin(AfterPlayerJoinOrPresentAtPluginEnableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			SchedulerUtils.runLaterForPlayerIfStillOnline(MartijnsAchievementsPlugin.instance(), event.getPlayer(), onlinePlayer -> {
				canCheckAchievementsPlayers.add(PlayerIdentifier.getByPlayer(onlinePlayer));
				getAchievementsListOrNew(onlinePlayer).checkAndUpdateAllAchievements();
			}, checkAllAchievementsAfterJoinDelay);
		}
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerQuit(AfterPlayerQuitOrPresentAtPluginDisableEvent event) {
		if (event.getPlugin().equals(MartijnsAchievementsPlugin.instance())) {
			canCheckAchievementsPlayers.remove(PlayerIdentifier.getByPlayer(event.getPlayer()));
		}
	}
	
	/**
	 * This method is called automatically by PlayerAchievementsList when updated and a database update is appropriate
	 */
	public void saveToDatabase(PlayerAchievementsList achievementsList) {
		databaseTable.saveRow(achievementsList, e -> {
			logger.severe("Exception while saving player achievements list to database:");
			e.printStackTrace();
		});
		//System.out.println("saved row " + achievementsList);
	}
	
	private void readAllFromDatabase() {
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
				for (PlayerAchievementsList achievementsList : databaseTable.getAllRowValues()) {
					achievementsLists.put(achievementsList.getPlayerIdentifier(), achievementsList);
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player achievements from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player achievements from database with version " + version);
		}
		// For importing old data
		if (OldDataImporter.read(this)) {
			logger.info("Finished importing old data");
		}
	}
	
}
