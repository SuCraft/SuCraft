package nl.martijnmuijsers.minecraft.teleport.player.settings;

import java.util.UUID;

import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;
import nl.martijnmuijsers.util.minecraft.player.settings.TypicalPlayerSettings;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;

public class PlayerSettings extends TypicalPlayerSettings {
	
	public static final String blockingTeleportsDatabaseKey = "blocking_teleports";
	public static final String allowingAllCallsDatabaseKey = "allowing_all_calls";
	public static final String lastLogoutLocationDatabaseKey = "last_logout_location";
	
	/**
	 * Don't use this constructor except for in TypicalPlayerSettingsManager.onPlayerJoin or fromJSON
	 */
	PlayerSettings(UUID playerUUID) {
		super(playerUUID);
	}
	
	@Getter
	Setting<Boolean> blockingTeleports = Setting.empty(false, this);
	@Getter
	Setting<Boolean> allowingAllCalls = Setting.empty(false, this);
	@Getter
	Setting<LocationCoordinates> lastLogoutLocation = Setting.empty(() -> null, this);
	
	@Override
	public void saveToDatabase() {
		PlayerSettingsManager.instance().saveToDatabase(this);
	}
	
	@Override
	public JSONObject toJSON() {
		JSONObject json = super.toJSON();
		blockingTeleports.putIntoJSON(json, blockingTeleportsDatabaseKey);
		allowingAllCalls.putIntoJSON(json, allowingAllCallsDatabaseKey);
		lastLogoutLocation.putIntoJSON(json, lastLogoutLocationDatabaseKey, LocationCoordinates::toJSON);
		return json;
	}
	
	public static PlayerSettings fromJSON(JSONObject json) {
		UUID playerUUID = UUID.fromString(json.getString(playerUUIDDatabaseKey));
		PlayerSettings playerSettings = new PlayerSettings(playerUUID);
		playerSettings.blockingTeleports.setFromJSON(json, blockingTeleportsDatabaseKey, json::getBoolean, false);
		playerSettings.allowingAllCalls.setFromJSON(json, allowingAllCallsDatabaseKey, json::getBoolean, false);
		playerSettings.lastLogoutLocation.setFromJSON(json, lastLogoutLocationDatabaseKey, key -> LocationCoordinates.fromJSON(json.getJSONObject(key)), false);
		return playerSettings;
	}
	
}
