package nl.martijnmuijsers.minecraft.votes.vote;

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@Value
public class Vote {
	
	static final String websiteDatabaseKey = "website";
	static final String timestampDatabaseKey = "timestamp";
	static final String processedDatabaseKey = "processed";
	
	transient PlayerIdentifier playerIdentifier;
	VoteWebsite website;
	/**
	 * Milliseconds since Unix epoch
	 */
	long timestamp;
	/**
	 * Indicates whether the reward for the vote has been given and the casting of the vote has been acknowledged in a message and/or announcement
	 */
	@NonFinal
	boolean processed;
	
	public void markAsProcessed(boolean saveToDatabase) {
		this.processed = true;
		if (saveToDatabase) {
			VotesManager.instance().saveToDatabaseVotesListFor(playerIdentifier);
		}
	}
	
	public static Vote createNewForNow(PlayerIdentifier playerIdentifier, VoteWebsite website) {
		return new Vote(playerIdentifier, website, System.currentTimeMillis(), false);
	}
	
	@NotNull JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(websiteDatabaseKey, website.name());
		json.put(timestampDatabaseKey, timestamp);
		json.put(processedDatabaseKey, processed);
		return json;
	}
	
	static @NotNull Vote fromJSON(JSONObject json, PlayerIdentifier playerIdentifier) {
		VoteWebsite website = null;
		try {
			website = VoteWebsite.valueOf(json.getString(websiteDatabaseKey));
		} catch (IllegalArgumentException e) {
			VotesManager.logger.warning("IllegalArgumentException while parsing vote website for vote from string '" + json.getString(websiteDatabaseKey) + "' (changing website to UNKNOWN: actual website data will be discarded upon next save of the player who cast this vote ('" + playerIdentifier.getNameOrUUIDString(false) + "')):");
			e.printStackTrace();
		}
		if (website == null) {
			website = VoteWebsite.UNKNOWN;
		}
		long timestamp = json.getLong(timestampDatabaseKey);
		boolean processed = json.getBoolean(processedDatabaseKey);
		return new Vote(playerIdentifier, website, timestamp, processed);
	}
	
}
