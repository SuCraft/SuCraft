package nl.martijnmuijsers.util.minecraft.plugin;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Collections;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import lombok.Getter;
import lombok.experimental.Accessors;
import nl.martijnmuijsers.util.minecraft.command.TypicalCommandManager;
import nl.martijnmuijsers.util.minecraft.database.TypicalDatabaseManager;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerJoinOrPresentAtPluginEnableEvent;
import nl.martijnmuijsers.util.minecraft.event.AfterPlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.event.BeforePlayerJoinOrPresentAtPluginEnableEvent;
import nl.martijnmuijsers.util.minecraft.event.BeforePlayerQuitOrPresentAtPluginDisableEvent;
import nl.martijnmuijsers.util.minecraft.event.EventUtils;
import nl.martijnmuijsers.util.minecraft.interfaceinventory.InterfaceInventoryManager;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.settings.TypicalPlayerSettingsManager;

public abstract class TypicalPlugin extends JavaPlugin {

	public Logger logger;

	@Getter
	private boolean debugLoggingEnabled = true;

	@Getter@Accessors(fluent = true)
	private boolean isEnabling = false;
	@Getter@Accessors(fluent = true)
	private boolean isDisabling = false;

	@Override
	public void onEnable() {
		isEnabling = true;
		File dataFolder = getDataFolder();
		dataFolder.mkdirs();
		debugLoggingEnabled = Paths.get(dataFolder.getPath(), "debug_on").toFile().exists();
		logger = new Logger(this);
		logger.info(Logger.enablingText);
		if (debugLoggingEnabled) {
			logger.debug(() -> "Debug logging enabled");
		}
		onPluginPreEnable();
		if (usesDatabaseManager()) {
			databaseManager = createDatabaseManager();
		}
		commandManager = getCommandManager();
		playerSettingsManager = getPlayerSettingsManager();
		if (usesPlayerHeadProcessing()) {
			// PlayerCustomSkinManager.instance().startPlayerHeadPreprocessing(this);
		}
		onPluginEnable();
		if (fireJoinAndQuitEventsAtEnableAndDisable()) {
			for (Player player : Bukkit.getOnlinePlayers()) {
				EventUtils.fireEventRegardlessOfIfPluginEnabled(new BeforePlayerJoinOrPresentAtPluginEnableEvent(player, this));
				EventUtils.fireEventRegardlessOfIfPluginEnabled(new AfterPlayerJoinOrPresentAtPluginEnableEvent(player, this));
			}
			class TranslateJoinAndQuitEventsListener implements Listener {

				@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
				public void onPlayerJoinLowest(PlayerJoinEvent event) {
					Bukkit.getPluginManager().callEvent(new BeforePlayerJoinOrPresentAtPluginEnableEvent(event.getPlayer(), TypicalPlugin.this));
				}

				@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
				public void onPlayerQuitLowest(PlayerQuitEvent event) {
					Bukkit.getPluginManager().callEvent(new BeforePlayerQuitOrPresentAtPluginDisableEvent(event.getPlayer(), TypicalPlugin.this));
				}

				@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
				public void onPlayerJoinMonitor(PlayerJoinEvent event) {
					Bukkit.getPluginManager().callEvent(new AfterPlayerJoinOrPresentAtPluginEnableEvent(event.getPlayer(), TypicalPlugin.this));
				}

				@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
				public void onPlayerQuitMonitor(PlayerQuitEvent event) {
					Bukkit.getPluginManager().callEvent(new AfterPlayerQuitOrPresentAtPluginDisableEvent(event.getPlayer(), TypicalPlugin.this));
				}

			}
			Bukkit.getPluginManager().registerEvents(new TranslateJoinAndQuitEventsListener(), this);
		}
		logger.info(Logger.enabledText);
		isEnabling = false;
	}

	@Override
	public void onDisable() {
		isDisabling = true;
		logger.info(Logger.disablingText);
		if (fireJoinAndQuitEventsAtEnableAndDisable()) {
			for (Player player : Bukkit.getOnlinePlayers()) {
				//setIsEnabledField(true);
				EventUtils.fireEventRegardlessOfIfPluginEnabled(new BeforePlayerQuitOrPresentAtPluginDisableEvent(player, this));
				EventUtils.fireEventRegardlessOfIfPluginEnabled(new AfterPlayerQuitOrPresentAtPluginDisableEvent(player, this));
				//setIsEnabledField(false);
			}
		}
		if (InterfaceInventoryManager.isInUse()) {
			InterfaceInventoryManager.instance().closeOpenInventories();
		}
		onPluginDisable();
		if (usesDatabaseManager()) {
			logger.info("Saving all changes to database...");
			databaseManager.makeSureAllChangesAreSaved();
			logger.info("Closing connection to database...");
			databaseManager.closeConnection();
		}
		logger.info(Logger.disabledText);
		isDisabling = false;
	}

	protected TypicalDatabaseManager databaseManager = null;
	protected TypicalCommandManager commandManager = null;
	protected TypicalPlayerSettingsManager<?> playerSettingsManager = null;

	/**
	 * The logger of this plugin has been created, nothing else has been done
	 */
	protected void onPluginPreEnable() {}

	protected void onPluginEnable() {}

	protected void onPluginDisable() {}

	/**
	 * Must be overridden to return true if you wish to use a database manager
	 * @return false by default
	 */
	protected boolean usesDatabaseManager() {
		return false;
	}

	/**
	 * Can be overridden if desired, but not necessary
	 */
	protected TypicalDatabaseManager createDatabaseManager() {
		return new TypicalDatabaseManager(this);
	}

	/**
	 * @return null if this plugin doesn't use a database manager
	 */
	public TypicalDatabaseManager getDatabaseManager() {
		return databaseManager;
	}

	/**
	 * Must be overridden to return a non-null value if you wish to use a command manager
	 * @return null by default
	 */
	protected TypicalCommandManager getCommandManager() {
		return null;
	}

	/**
	 * Must be overridden to return a non-null value if you wish to use a player settings manager
	 * @return null by default
	 */
	protected TypicalPlayerSettingsManager<?> getPlayerSettingsManager() {
		return null;
	}

	public void registerEvents(Listener listener) {
		Bukkit.getPluginManager().registerEvents(listener, this);
	}

	public NamespacedKey getNamespacedKey(String key) {
		return new NamespacedKey(this, key);
	}

	/**
	 * Must be overridden to return true if you wish to use the PlayerJoinOrPresentAtPluginEnableEvent and PlayerQuitOrPresentAtPluginDisableEvent events
	 * @return false by default
	 */
	protected boolean fireJoinAndQuitEventsAtEnableAndDisable() {
		return false;
	}

	/**
	 * @return whether the resulting value of the isEnabled field can confirmed to be correct (it this method returns false, either the value was confirmed to be incorrect, or it might be correct but it could still not be confirmed)
	 */
	public boolean setIsEnabledField(boolean enabled) {
		try {
			Field field = JavaPlugin.class.getDeclaredField("isEnabled");
			field.setAccessible(true);
			field.set(this, enabled);
			return field.getBoolean(this) == enabled;
		} catch (@SuppressWarnings("unused") Exception e) {}
		return false;
	}

	/**
	 * Must be overridden to return true if you wish to preprocess player heads
	 * @return an empty list by default
	 */
	public boolean usesPlayerHeadProcessing() {
		return false;
	}

	/**
	 * Must be overridden to return a non-empty value if you wish to preprocess player heads
	 * @return an empty list by default
	 */
	public Collection<PlayerIdentifier> getPlayerHeadsToPreprocess() {
		return Collections.emptyList();
	}

	public ClassLoader getPluginClassLoader() {
		return super.getClassLoader();
	}

}
