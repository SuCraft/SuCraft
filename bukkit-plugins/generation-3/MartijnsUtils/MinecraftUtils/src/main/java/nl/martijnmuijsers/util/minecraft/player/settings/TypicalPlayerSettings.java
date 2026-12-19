package nl.martijnmuijsers.util.minecraft.player.settings;

import java.util.UUID;

import org.json.JSONObject;

import lombok.Getter;

public abstract class TypicalPlayerSettings {
	
	public static final String playerUUIDDatabaseKey = "player_id";
	
	/**
	 * Don't use the subconstructor of this constructor except for in TypicalPlayerSettingsManager.onPlayerJoin or a fromJSON method
	 */
	protected TypicalPlayerSettings(UUID playerUUID) {
		this.playerUUID = playerUUID;
	}
	
	@Getter
	UUID playerUUID;
	
	public abstract void saveToDatabase();
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(playerUUIDDatabaseKey, playerUUID.toString());
		return json;
	}
	
}
