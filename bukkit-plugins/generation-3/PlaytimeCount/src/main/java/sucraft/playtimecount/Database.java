package sucraft.playtimecount;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Database {
	
	public static final String
	folder = "plugins/PlaytimeCount",
	file = "PlaytimeCount.db";
	
	private static Database instance = null;
	public static void initialize() {
		if (instance != null) {
			throw new IllegalStateException("Already initialized");
		}
		instance = new Database();
		instance.connect();
		instance.createTables();
	}
	public static Database get() {
		if (instance == null) {
			throw new IllegalStateException("Not initialized");
		}
		return instance;
	}
	
	private Connection connection = null;
	
	public void connect() {
		connect(false);
	}
	
	public void connect(boolean retryIfAlreadyConnected) {
		if (connection == null || retryIfAlreadyConnected) {
			Log.info("Checking directories...");
			new File(folder).mkdirs();
			Log.info("Establishing connection...");
			try {
				String url = "jdbc:sqlite:"+folder+"/"+file;
				connection = DriverManager.getConnection(url);
				Log.info("Connection to database has been established");
			} catch (SQLException e) {
				Log.warning(e.getMessage());
			}
			if (connection == null) {
				Log.warning("Failed to establish connection to database");
				throw new IllegalStateException("Failed to establish connection to PlaytimeCount database");
			}
		}
	}
	
	public void createTables() {
		Log.info("Creating tables...");
		try {
			Statement statement = connection.createStatement();
			// Playtime
			statement.addBatch(
					"CREATE TABLE IF NOT EXISTS \"playtime\" (" +
					"\"player_id\" TEXT NOT NULL," +
					"\"time\" INTEGER NOT NULL," +
					"PRIMARY KEY(\"player_id\")" +
					");"
			);
			// Can skip timeout
			statement.addBatch(
					"CREATE TABLE IF NOT EXISTS \"can_skip_timeout\" (" +
					"\"player_id\" TEXT NOT NULL," +
					"\"can\" TEXT NOT NULL," +
					"PRIMARY KEY(\"player_id\")" +
					");"
			);
			statement.executeBatch();
		} catch (SQLException e) {
			Log.warning("SQLException while creating tables:");
			e.printStackTrace();
		}
	}
	
	public void savePlayer(UUID uuid) {
		try {
			{
				// Playtime
				PreparedStatement statement = connection.prepareStatement("REPLACE INTO playtime VALUES(?, ?);");
				statement.setString(1, uuid.toString());
				statement.setLong(2, PlaytimeCount.instance.secondsPlaytimeByPlayer.get(uuid));
				statement.executeUpdate();
			}
			{
				// Can skip timeout
				PreparedStatement statement = connection.prepareStatement("REPLACE INTO can_skip_timeout VALUES(?, ?);");
				statement.setString(1, uuid.toString());
				statement.setString(2, PlaytimeCount.instance.canSkipTimeoutByPlayer.get(uuid).toString());
				statement.executeUpdate();
			}
		} catch (SQLException e) {
			Log.warning("SQLException while saving PlaytimeCount player data:");
			e.printStackTrace();
		}
	}
	
	public void loadPlayer(UUID uuid) {
		try {
			{
				// Playtime
				PreparedStatement statement = connection.prepareStatement("SELECT * FROM playtime WHERE player_id = ?;");
				statement.setString(1, uuid.toString());
				ResultSet result = statement.executeQuery();
				if (result.next()) {
					PlaytimeCount.instance.secondsPlaytimeByPlayer.put(uuid, result.getLong(2));
				} else {
					PlaytimeCount.instance.secondsPlaytimeByPlayer.put(uuid, 0L);
				}
			}
			{
				// Can skip timeout
				PreparedStatement statement = connection.prepareStatement("SELECT * FROM can_skip_timeout WHERE player_id = ?;");
				statement.setString(1, uuid.toString());
				ResultSet result = statement.executeQuery();
				if (result.next()) {
					PlaytimeCount.instance.canSkipTimeoutByPlayer.put(uuid, Boolean.valueOf(result.getString(2)));
				} else {
					PlaytimeCount.instance.canSkipTimeoutByPlayer.put(uuid, false);
				}
			}
		} catch (SQLException e) {
			Log.warning("SQLException while loading PlaytimeCount player data:");
			e.printStackTrace();
		}
	}
	
}
