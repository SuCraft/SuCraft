package nl.martijnmuijsers.minecraft.warps.player.settings;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;
import nl.martijnmuijsers.util.minecraft.player.settings.TypicalPlayerSettings;

public class PlayerSettings extends TypicalPlayerSettings {
	
	public static final String usedWarpIdsDatabaseKey = "used_warp_ids";
	
	/**
	 * Don't use this constructor except for in TypicalPlayerSettingsManager.onPlayerJoin or fromJSON
	 */
	PlayerSettings(UUID playerUUID) {
		super(playerUUID);
	}
	
	@Getter
	Setting<List<String>> usedWarpIds = Setting.empty(() -> null, this);
	
	@Override
	public void saveToDatabase() {
		PlayerSettingsManager.instance().saveToDatabase(this);
	}
	
	@Override
	public JSONObject toJSON() {
		JSONObject json = super.toJSON();
		if (usedWarpIds.isPresent()) {
			JSONArray usedWarpIdsJSON = new JSONArray();
			for (String usedWarpId : usedWarpIds.get()) {
				usedWarpIdsJSON.put(usedWarpId);
			}
			json.put(usedWarpIdsDatabaseKey, usedWarpIdsJSON);
		}
		return json;
	}
	
	public static PlayerSettings fromJSON(JSONObject json) {
		UUID playerUUID = UUID.fromString(json.getString(playerUUIDDatabaseKey));
		PlayerSettings playerSettings = new PlayerSettings(playerUUID);
		playerSettings.usedWarpIds.setFromJSON(json, usedWarpIdsDatabaseKey, key -> {
			JSONArray usedWarpIdsJSON = json.getJSONArray(key);
			List<String> usedWarpIds = new ArrayList<>();
			for (Object usedWarpIdObject : usedWarpIdsJSON) {
				usedWarpIds.add((String) usedWarpIdObject);
			}
			return usedWarpIds;
		}, false);
		return playerSettings;
	}
	
}
