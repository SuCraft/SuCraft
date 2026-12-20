package nl.martijnmuijsers.minecraft.shops.player.settings;

import java.util.UUID;

import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;
import nl.martijnmuijsers.util.minecraft.player.settings.TypicalPlayerSettings;

public class PlayerSettings extends TypicalPlayerSettings {
	
	public static final String lastLoginNameDatabaseKey = "last_login_name";
	public static final String sneakShopsEnabledDatabaseKey = "sneak_shops_enabled";
	
	/**
	 * Don't use this constructor except for in TypicalPlayerSettingsManager.onPlayerJoin or fromJSON
	 */
	PlayerSettings(UUID playerUUID) {
		super(playerUUID);
	}
	
	@Getter
	String lastLoginName;
	@Getter
	Setting<Boolean> sneakShopsEnabled = Setting.empty(false, this);
	
	@Override
	public void saveToDatabase() {
		PlayerSettingsManager.instance().saveToDatabase(this);
	}
	
	@Override
	public JSONObject toJSON() {
		JSONObject json = super.toJSON();
		json.put(lastLoginNameDatabaseKey, lastLoginName);
		sneakShopsEnabled.putIntoJSON(json, sneakShopsEnabledDatabaseKey);
		return json;
	}
	
	public static PlayerSettings fromJSON(JSONObject json) {
		UUID playerUUID = UUID.fromString(json.getString(playerUUIDDatabaseKey));
		PlayerSettings playerSettings = new PlayerSettings(playerUUID);
		playerSettings.lastLoginName = json.getString(lastLoginNameDatabaseKey);
		playerSettings.sneakShopsEnabled.setFromJSON(json, sneakShopsEnabledDatabaseKey, json::getBoolean, false);
		return playerSettings;
	}
	
}
