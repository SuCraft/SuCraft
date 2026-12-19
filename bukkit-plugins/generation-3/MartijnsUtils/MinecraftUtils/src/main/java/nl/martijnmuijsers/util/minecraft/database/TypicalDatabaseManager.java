package nl.martijnmuijsers.util.minecraft.database;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

import org.bukkit.scheduler.BukkitRunnable;

import lombok.Getter;
import nl.martijnmuijsers.regularbackups.BackupRegularity;
import nl.martijnmuijsers.regularbackups.RegularBackups;
import nl.martijnmuijsers.serializeintosql.Database;
import nl.martijnmuijsers.util.minecraft.bukkit.SchedulerUtils;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public class TypicalDatabaseManager {
	
	protected final Logger logger;
	
	public TypicalDatabaseManager(TypicalPlugin plugin) {
		this.plugin = plugin;
		logger = new Logger(plugin, "Database");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDirectoriesText);
		new File(getBackupFolderPath()).mkdirs();
		logger.info(Logger.initializingDatabaseConnectionText);
		String databaseAsyncTaskId = plugin.getName()+"_database_async_task";
		database = new Database(getDatabaseName(), getDatabaseFilePath(), logger::info, logger::severe, runnable -> SchedulerUtils.runAsyncIfEnabledAndNotDisabling(plugin, databaseAsyncTaskId, true, runnable));
		logger.info(Logger.connectingToDatabaseText);
		try {
			database.connectIfNotConnected();
			int version = database.getVersion();
			logger.info("Database has version: " + version);
			if (version != getNewestPossibleDatabaseVersion()) {
				logger.info("Upgrading database to version " + getNewestPossibleDatabaseVersion() + "...");
				while (version < getNewestPossibleDatabaseVersion()) {
					version++;
					upgradeDatabaseContents(version);
				}
				database.saveVersion(getNewestPossibleDatabaseVersion(), e -> {
					logger.severe("Exception while saving new database version:");
					e.printStackTrace();
				});
			}
		} catch (IOException | SQLException e) {
			logger.severe("Exception while connecting to database:");
			e.printStackTrace();
		}
		logger.info(Logger.schedulingBackupTask);
		new BukkitRunnable() {
			
			@Override
			public void run() {
				makeBackupIfNecessary();
			}
			
		}.runTaskTimer(plugin, 10, getMakeBackupTaskIntervalInTicks());
		/*logger.info("Scheduling flush connection task...");
		new BukkitRunnable() {
			
			@Override
			public void run() {
				flushConnection();
			}
			
		}.runTaskTimer(plugin, getFlushConnectionTaskIntervalInTicks(), getFlushConnectionTaskIntervalInTicks());*/
	}
	
	private final TypicalPlugin plugin;
	@Getter
	private Database database;
	
	/**
	 * Can be overridden if desired
	 */
	public String getDatabaseName() {
		return plugin.getName();
	}
	
	/**
	 * Can be overridden if desired
	 */
	public String getDatabaseFilePath() {
		return "plugins/" + plugin.getName() + "/database.db";
	}
	
	/**
	 * Can be overridden if desired
	 */
	public String getBackupFolderPath() {
		return "plugins/" + plugin.getName() + "/backups";
	}
	
	/**
	 * Can be overridden if desired
	 */
	public BackupRegularity getBackupRegularity() {
		return BackupRegularity.RECOMMENDED;
		//return new BackupRegularity(24, 10, 12, 1000000, 1000000);
	}
	
	/**
	 * Can be overridden if desired
	 */
	public long getMakeBackupTaskIntervalInTicks() {
		return 20*60*60*3; // 3 hours
	}
	
	/**
	 * Can be overridden if desired
	 */
	public long getFlushConnectionTaskIntervalInTicks() {
		return 20*60*3; // 3 minutes
	}
	
	/**
	 * Must be overridden to have effect (if the database version matters to reading the data)
	 * @return 1 by default
	 */
	public int getNewestPossibleDatabaseVersion() {
		return 1;
	}
	
	/**
	 * This method should read the database contents and change them where necessary to upgrade the database to the newest version
	 * Must be overridden to have effect (if the database version matters to reading the data)
	 */
	private void upgradeDatabaseContents(@SuppressWarnings("unused") int toVersion) {}
	
	void makeBackupIfNecessary() {
		logger.info("Making backup if necessary...");
		RegularBackups.makeBackupIfNecessary(getDatabaseFilePath(), getBackupFolderPath(), getBackupRegularity(), backupFilePath -> {
			if (backupFilePath == null) {
				logger.info("Last backup was sufficiently recent: no new backup file created");
			} else {
				logger.info("New backup made at: " + backupFilePath);
			}
		}, exception -> {
			logger.severe("Exception while making database backup:");
			exception.printStackTrace();
		});
	}
	
	public void makeSureAllChangesAreSaved() {
		database.blockUntilAllScheduledInteractionsExecuted();
	}
	
	/*public void flushConnection() {
		try {
			database.flush();
		} catch (SQLException e) {
			logger.warning("Exception while flushing database connection:");
			e.printStackTrace();
		}
	}*/
	
	public void closeConnection() {
		try {
			database.disconnect();
		} catch (SQLException e) {
			logger.warning("Exception while closing database connection:");
			e.printStackTrace();
		}
	}
	
}
