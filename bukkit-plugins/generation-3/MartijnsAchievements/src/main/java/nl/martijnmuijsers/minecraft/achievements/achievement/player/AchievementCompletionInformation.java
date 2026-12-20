package nl.martijnmuijsers.minecraft.achievements.achievement.player;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.json.JSONObject;

import lombok.Value;
import nl.martijnmuijsers.util.minecraft.world.LocationCoordinates;

@Value
public class AchievementCompletionInformation {
	
	static final String achievementIdDatabaseKey = "achievement_id";
	static final String timestampDatabaseKey = "timestamp";
	static final String locationDatabaseKey = "location";
	
	String achievementId;
	Optional<Long> timestampAsMillisSinceUnixEpoch;
	Optional<LocationCoordinates> location;
	
	public static AchievementCompletionInformation createForNow(PlayerAchievementsList list, String achievementId) {
		Optional<Player> optionalPlayer = list.getPlayer();
		long timestampAsMillisSinceUnixEpoch = System.currentTimeMillis();
		Optional<LocationCoordinates> location = optionalPlayer.map(player -> LocationCoordinates.getByLocation(player.getLocation()));
		return new AchievementCompletionInformation(achievementId, Optional.of(timestampAsMillisSinceUnixEpoch), location);
	}
	
	public static AchievementCompletionInformation createWithoutInformation(String achievementId) {
		return new AchievementCompletionInformation(achievementId, Optional.empty(), Optional.empty());
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(achievementIdDatabaseKey, achievementId);
		if (timestampAsMillisSinceUnixEpoch.isPresent()) {
			json.put(timestampDatabaseKey, timestampAsMillisSinceUnixEpoch.get());
		}
		if (location.isPresent()) {
			json.put(locationDatabaseKey, location.get().toJSON());
		}
		return json;
	}
	
	public static AchievementCompletionInformation fromJSON(JSONObject json) {
		return new AchievementCompletionInformation(json.getString(achievementIdDatabaseKey), json.has(timestampDatabaseKey) ? Optional.of(json.getLong(timestampDatabaseKey)) : Optional.empty(), json.has(locationDatabaseKey) ? Optional.of(LocationCoordinates.fromJSON(json.getJSONObject(locationDatabaseKey))) : Optional.empty());
	}
	
}
