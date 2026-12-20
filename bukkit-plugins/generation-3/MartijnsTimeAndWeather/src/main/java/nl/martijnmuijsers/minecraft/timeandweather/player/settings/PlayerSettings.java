package nl.martijnmuijsers.minecraft.timeandweather.player.settings;

import java.util.UUID;

import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.minecraft.timeandweather.time.TimeOption;
import nl.martijnmuijsers.minecraft.timeandweather.weather.WeatherOption;
import nl.martijnmuijsers.util.minecraft.player.settings.Setting;
import nl.martijnmuijsers.util.minecraft.player.settings.TypicalPlayerSettings;

public class PlayerSettings extends TypicalPlayerSettings {
	
	public static final String timeChoiceDatabaseKey = "time_choice";
	public static final String weatherChoiceDatabaseKey = "weather_choice";
	
	/**
	 * Don't use this constructor except for in TypicalPlayerSettingsManager.onPlayerJoin or fromJSON
	 */
	PlayerSettings(UUID playerUUID) {
		super(playerUUID);
	}
	
	@Getter
	Setting<TimeOption> timeChoice = Setting.empty(TimeOption.NO_PREFERENCE, this);
	@Getter
	Setting<WeatherOption> weatherChoice = Setting.empty(WeatherOption.NO_PREFERENCE, this);
	
	@Override
	public void saveToDatabase() {
		PlayerSettingsManager.instance().saveToDatabase(this);
	}
	
	@Override
	public JSONObject toJSON() {
		JSONObject json = super.toJSON();
		timeChoice.putIntoJSON(json, timeChoiceDatabaseKey, TimeOption::serialize);
		weatherChoice.putIntoJSON(json, weatherChoiceDatabaseKey, WeatherOption::serialize);
		return json;
	}
	
	public static PlayerSettings fromJSON(JSONObject json) {
		UUID playerUUID = UUID.fromString(json.getString(playerUUIDDatabaseKey));
		PlayerSettings playerSettings = new PlayerSettings(playerUUID);
		playerSettings.timeChoice.setFromJSON(json, timeChoiceDatabaseKey, key -> TimeOption.deserialize(json.getString(key)), false);
		playerSettings.weatherChoice.setFromJSON(json, weatherChoiceDatabaseKey, key -> WeatherOption.deserialize(json.getString(key)), false);
		return playerSettings;
	}
	
}
