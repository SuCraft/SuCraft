package nl.martijnmuijsers.util.minecraft.player.settings;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.json.JSONObject;

import lombok.AccessLevel;
import lombok.Getter;
import nl.martijnmuijsers.serializeintosql.AbstractTableWithRowLookup;
import nl.martijnmuijsers.serializeintosql.TextKeyJSONValueTable;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.plugin.TypicalPlugin;

public abstract class TypicalPlayerSettingsManager<S extends TypicalPlayerSettings> implements Listener {
	
	private final TypicalPlugin plugin;
	private final Logger logger;
	
	protected TypicalPlayerSettingsManager(TypicalPlugin plugin) {
		this.plugin = plugin;
		logger = new Logger(plugin, "Player settings");
		logger.info(Logger.initializingText);
		logger.info(Logger.creatingDatabaseTableText);
		databaseTable = new TextKeyJSONValueTable<>(plugin.getDatabaseManager().getDatabase(), "player_settings", playerIdentifier -> playerIdentifier.getUUID().toString(), playerSettings -> playerSettings.getPlayerUUID().toString(), S::toJSON, this::fromJSON);
		try {
			databaseTable.createIfNotExists();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while creating database tables:");
			e.printStackTrace();
		}
		logger.info(Logger.registeringEventsText);
		plugin.registerEvents(this);
		logger.info(Logger.readingFromDatabaseText);
		readAllFromDatabase();
	}
	
	private final AbstractTableWithRowLookup<PlayerIdentifier, S, S> databaseTable;
	
	@Getter(AccessLevel.PROTECTED)
	private final Map<UUID, S> playerSettingsByUUID = new HashMap<>();
	
	public Optional<S> getPlayerSettings(UUID uuid) {
		return Optional.ofNullable(playerSettingsByUUID.get(uuid));
	}
	
	public Optional<S> getPlayerSettings(PlayerIdentifier playerIdentifier) {
		return getPlayerSettings(playerIdentifier.getUUID());
	}
	
	public S getPlayerSettingsOrCreateNew(PlayerIdentifier playerIdentifier, boolean mustSaveToDatabaseIfNew) {
		Optional<S> existingPlayerSettings = getPlayerSettings(playerIdentifier);
		if (existingPlayerSettings.isPresent()) {
			return existingPlayerSettings.get();
		}
		S playerSettings = construct(playerIdentifier.getUUID());
		playerSettingsByUUID.put(playerIdentifier.getUUID(), playerSettings);
		if (mustSaveToDatabaseIfNew) {
			databaseTable.saveRow(playerSettings, e -> {
				logger.severe("Exception while adding player settings to database:");
				e.printStackTrace();
			});
		}
		return playerSettings;
	}
	
	/**
	 * PlayerSettings are created in onPlayerJoin at EventPriority.LOWEST: this method should only be called after this has finished for a player (since then the player's settings will always exist)
	 */
	public S getPlayerSettings(Player player) {
		return getPlayerSettings(player.getUniqueId()).get();
	}
	
	/**
	 * Do not access outside of TypicalPlayerSettings or a subclass
	 */
	public void saveToDatabase(S playerSettings) {
		databaseTable.saveRow(playerSettings, e -> {
			logger.severe("Exception while updating player settings in to database:");
			e.printStackTrace();
		});
	}
	
	protected abstract S fromJSON(JSONObject json);
	
	protected abstract S construct(UUID uuid);
	
	/**
	 * @return Whether the settings must be saved to the database after being adapted to the player joining
	 */
	protected boolean adaptOnJoin(@SuppressWarnings("unused") S playerSettings, @SuppressWarnings("unused") Player player) {
		return false;
	}
	
	protected void onReadFromDatabase(@SuppressWarnings("unused") S playerSettings) {}
	
	@EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		UUID uuid = player.getUniqueId();
		boolean mustSaveToDatabase = false;
		S playerSettings = playerSettingsByUUID.get(uuid);
		if (playerSettings == null) {
			playerSettings = construct(uuid);
			playerSettingsByUUID.put(uuid, playerSettings);
			mustSaveToDatabase = true;
		}
		mustSaveToDatabase |= adaptOnJoin(playerSettings, player);
		if (mustSaveToDatabase) {
			databaseTable.saveRow(playerSettings, e -> {
				logger.severe("Exception while adding player settings to database:");
				e.printStackTrace();
			});
		}
	}
	
	private void readAllFromDatabase() {
		int version;
		try {
			version = plugin.getDatabaseManager().getDatabase().getVersion();
		} catch (IOException | SQLException e) {
			logger.severe("Exception while reading database version:");
			e.printStackTrace();
			return;
		}
		if (version <= 1) {
			try {
				for (S playerSettings : databaseTable.getAllRowValues()) {
					playerSettingsByUUID.put(playerSettings.getPlayerUUID(), playerSettings);
					onReadFromDatabase(playerSettings);
				}
			} catch (IOException | SQLException e) {
				logger.severe("Exception while reading player settings from database:");
				e.printStackTrace();
			}
		} else {
			logger.severe("Unable to read player settings from database with version " + version);
		}
	}
	
}
