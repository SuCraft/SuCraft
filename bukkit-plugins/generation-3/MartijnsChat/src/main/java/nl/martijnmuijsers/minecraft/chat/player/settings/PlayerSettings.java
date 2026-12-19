package nl.martijnmuijsers.minecraft.chat.player.settings;

import java.util.UUID;

import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;
import nl.martijnmuijsers.util.minecraft.player.settings.TypicalPlayerSettings;

public class PlayerSettings extends TypicalPlayerSettings {
	
	public static final String mutedDatabaseKey = "muted";
	public static final String showModeratorIconDatabaseKey = "show_moderator_icon";
	public static final String showDonatorIconDatabaseKey = "show_moderator_icon";
	public static final String showCreatorIconDatabaseKey = "show_creator_icon";
	public static final String joinMessageDatabaseKey = "join_message";
	public static final String leaveMessageDatabaseKey = "leave_message";
	
	/**
	 * Don't use this constructor except for in TypicalPlayerSettingsManager.onPlayerJoin or fromJSON
	 */
	PlayerSettings(UUID playerUUID) {
		super(playerUUID);
	}
	
	@Getter
	Setting<Boolean> muted = Setting.empty(false, this);
	@Getter
	Setting<Boolean> showModeratorIcon = Setting.empty(true, this);
	@Getter
	Setting<Boolean> showDonatorIcon = Setting.empty(true, this);
	@Getter
	Setting<Boolean> showCreatorIcon = Setting.empty(true, this);
	@Getter
	Setting<String> joinMessage = Setting.empty(() -> null, this);
	@Getter
	Setting<String> leaveMessage = Setting.empty(() -> null, this);
	
	@Override
	public void saveToDatabase() {
		PlayerSettingsManager.instance().saveToDatabase(this);
	}
	
	@Override
	public JSONObject toJSON() {
		JSONObject json = super.toJSON();
		muted.putIntoJSON(json, mutedDatabaseKey);
		showModeratorIcon.putIntoJSON(json, showModeratorIconDatabaseKey);
		showDonatorIcon.putIntoJSON(json, showDonatorIconDatabaseKey);
		showCreatorIcon.putIntoJSON(json, showCreatorIconDatabaseKey);
		joinMessage.putIntoJSON(json, joinMessageDatabaseKey);
		leaveMessage.putIntoJSON(json, leaveMessageDatabaseKey);
		return json;
	}
	
	public static PlayerSettings fromJSON(JSONObject json) {
		UUID playerUUID = UUID.fromString(json.getString(playerUUIDDatabaseKey));
		PlayerSettings playerSettings = new PlayerSettings(playerUUID);
		playerSettings.muted.setFromJSON(json, mutedDatabaseKey, json::getBoolean, false);
		playerSettings.showModeratorIcon.setFromJSON(json, showModeratorIconDatabaseKey, json::getBoolean, false);
		playerSettings.showDonatorIcon.setFromJSON(json, showDonatorIconDatabaseKey, json::getBoolean, false);
		playerSettings.showCreatorIcon.setFromJSON(json, showCreatorIconDatabaseKey, json::getBoolean, false);
		playerSettings.joinMessage.setFromJSON(json, joinMessageDatabaseKey, json::getString, false);
		playerSettings.leaveMessage.setFromJSON(json, leaveMessageDatabaseKey, json::getString, false);
		return playerSettings;
	}
	
}
