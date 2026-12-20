package nl.martijnmuijsers.minecraft.votes.vote;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

@RequiredArgsConstructor
public class PlayerVotesList {
	
	static final String playerDatabaseKey = "player";
	static final String votesDatabaseKey = "votes";
	
	@Getter
	private final PlayerIdentifier playerIdentifier;
	@Getter
	private final List<Vote> votes = new ArrayList<>();
	@Getter
	private final transient Map<VoteWebsite, Vote> latestVotePerWebsite = new HashMap<>();
	
	public PlayerVotesList(PlayerIdentifier playerIdentifier, List<Vote> votes) {
		this.playerIdentifier = playerIdentifier;
		for (Vote vote : votes) {
			addVote(vote, false);
		}
	}
	
	/*public void addVote(Vote vote) {
		addVote(vote, true);
	}*/
	
	public void addVote(Vote vote, boolean saveToDatabase) {
		votes.add(vote);
		Vote latestVoteForWebsite = latestVotePerWebsite.get(vote.getWebsite());
		if (latestVoteForWebsite == null || latestVoteForWebsite.getTimestamp() < vote.getTimestamp()) {
			latestVotePerWebsite.put(vote.getWebsite(), vote);
		}
		if (saveToDatabase) {
			VotesManager.instance().saveToDatabase(this);
		}
	}
	
	public Optional<Vote> getLastVoteFor(VoteWebsite website) {
		return Optional.ofNullable(latestVotePerWebsite.get(website));
	}
	
	public Optional<Long> getLastVoteTimestampFor(VoteWebsite website) {
		return getLastVoteFor(website).map(Vote::getTimestamp);
	}
	
	public boolean hasRecentlyVotedFor(VoteWebsite website) {
		return getLastVoteTimestampFor(website).map(timestamp -> System.currentTimeMillis() <= timestamp + website.getVoteTimeoutInMillis()).orElse(false);
	}
	
	JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(playerDatabaseKey, playerIdentifier.getUUID().toString());
		JSONArray votesJSON = new JSONArray();
		for (Vote vote : votes) {
			votesJSON.put(vote.toJSON());
		}
		json.put(votesDatabaseKey, votesJSON);
		return json;
	}
	
	static @NotNull PlayerVotesList fromJSON(JSONObject json) {
		String uuidString = json.getString(playerDatabaseKey);
		PlayerIdentifier playerIdentifier;
		try {
			playerIdentifier = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			// Cannot happen unless database has been corrupted
			VotesManager.logger.severe("Could not parse a UUID from a string value '" + uuidString + "' for a votes list: some data has been discarded!");
			e.printStackTrace();
			return null;
		} catch (NoSuchElementException e) {
			// Cannot happen unless database has been corrupted
			VotesManager.logger.severe("Could not create a player identifier for the UUID '" + uuidString + "' for a votes list: some data has been discarded!");
			e.printStackTrace();
			return null;
		}
		List<Vote> votes = new ArrayList<>();
		JSONArray votesJSON = json.getJSONArray(votesDatabaseKey);
		for (Object voteObject : votesJSON) {
			JSONObject voteJSON = (JSONObject) voteObject;
			Vote vote = Vote.fromJSON(voteJSON, playerIdentifier);
			votes.add(vote);
		}
		return new PlayerVotesList(playerIdentifier, votes);
	}
	
	public static PlayerVotesList createEmpty(PlayerIdentifier playerIdentifier) {
		return new PlayerVotesList(playerIdentifier, new ArrayList<>());
	}
	
}
