package nl.martijnmuijsers.minecraft.achievements.achievement.player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.json.JSONArray;
import org.json.JSONObject;

import lombok.ToString;
import nl.martijnmuijsers.minecraft.achievements.achievement.Achievement;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementCompleteAnnouncementManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementDifficulty;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementManager;
import nl.martijnmuijsers.minecraft.achievements.event.achievement.PlayerAchievementCompleteEvent;
import nl.martijnmuijsers.util.collection.Wrapper;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.profile.PlayerProfile;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

@ToString
public class PlayerAchievementsList extends PlayerProfile {
	
	static final String playerDatabaseKey = "player";
	static final String achievementCompletionsDatabaseKey = "achievement_completions";
	
	public PlayerAchievementsList(PlayerIdentifier playerIdentifier, Map<String, AchievementCompletionInformation> achievementCompletions) {
		super(playerIdentifier);
		this.achievementCompletions = achievementCompletions;
	}
	
	public static PlayerAchievementsList createEmpty(PlayerIdentifier playerIdentifier) {
		return new PlayerAchievementsList(playerIdentifier, new HashMap<>());
	}
	
	private final Map<String, AchievementCompletionInformation> achievementCompletions;
	
	private List<Achievement> cachedCompletedAchievements = null;
	private Map<AchievementDifficulty, Integer> cachedNumberOfCompletedAchievementsPerDifficulty = new HashMap<>();
	
	/**
	 * @return whether anything was changed
	 */
	public boolean markAsCompleted(String achievementId) {
		return markAsCompleted(achievementId, true);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean markAsCompleted(String achievementId, boolean saveToDatabase) {
		return markAsCompleted(achievementId, saveToDatabase, AchievementCompletionInformation.createForNow(this, achievementId));
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean markAsCompleted(String achievementId, boolean saveToDatabase, AchievementCompletionInformation completion) {
		if (achievementCompletions.containsKey(achievementId)) {
			return false;
		}
		achievementCompletions.put(achievementId, completion);
		cachedCompletedAchievements = null;
		cachedNumberOfCompletedAchievementsPerDifficulty.clear();
		if (saveToDatabase) {
			PlayerAchievementsManager.instance().saveToDatabase(this);
		}
		getPlayer().ifPresent(player -> {
			AchievementManager.instance().getAchievementById(achievementId).ifPresent(achievement -> {
				AchievementManager.logger.info(player.getName() + " just completed achievement " + achievement.getName());
				AchievementCompleteAnnouncementManager.instance().addAnnouncement(player, achievement);
				Bukkit.getPluginManager().callEvent(new PlayerAchievementCompleteEvent(player, achievement));
			});
		});
		return true;
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean markAsCompleted(Achievement achievement) {
		return markAsCompleted(achievement.getId());
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clearWhetherCompleted(String achievementId) {
		return clearWhetherCompleted(achievementId, true);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clearWhetherCompleted(String achievementId, boolean saveToDatabase) {
		if (achievementCompletions.remove(achievementId) != null) {
			cachedCompletedAchievements = null;
			cachedNumberOfCompletedAchievementsPerDifficulty.clear();
			if (saveToDatabase) {
				PlayerAchievementsManager.instance().saveToDatabase(this);
			}
			return true;
		}
		return false;
	}
	
	public void clearWhetherCompleted(Achievement achievement) {
		clearWhetherCompleted(achievement.getId());
	}
	
	public void clearAll() {
		clearAll(true);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clearAll(boolean saveToDatabase) {
		if (!achievementCompletions.isEmpty()) {
			achievementCompletions.clear();
			cachedCompletedAchievements = null;
			cachedNumberOfCompletedAchievementsPerDifficulty.clear();
			if (saveToDatabase) {
				PlayerAchievementsManager.instance().saveToDatabase(this);
			}
			return true;
		}
		return false;
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean checkAndUpdateAllAchievements() {
		if (!getPlayer().map(PlayerAchievementsManager.instance()::canCheckPlayerAchievements).orElse(false)) {
			return false;
		}
		return checkAndUpdateAllAchievements(true);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean checkAndUpdateAllAchievements(boolean saveToDatabase) {
		if (!getPlayer().map(PlayerAchievementsManager.instance()::canCheckPlayerAchievements).orElse(false)) {
			return false;
		}
		Wrapper<Boolean> updated = new Wrapper<>(false);
		getPlayer().ifPresent(player -> {
			for (Achievement achievement : AchievementManager.instance().getAchievements()) {
				if (checkAndUpdate(achievement, false)) {
					updated.setValue(true);
				}
			}
			if (updated.getValue()) {
				if (saveToDatabase) {
					PlayerAchievementsManager.instance().saveToDatabase(this);
				}
			}
		});
		return updated.getValue();
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean checkAndUpdate(Achievement achievement) {
		if (!getPlayer().map(PlayerAchievementsManager.instance()::canCheckPlayerAchievements).orElse(false)) {
			return false;
		}
		return checkAndUpdate(achievement, true);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean checkAndUpdate(Achievement achievement, boolean saveToDatabase) {
		if (!getPlayer().map(PlayerAchievementsManager.instance()::canCheckPlayerAchievements).orElse(false)) {
			return false;
		}
		if (hasCompleted(achievement)) {
			PlayerAchievementsManager.logger.debug(() -> achievement.getId() + " was check-and-updated for " + getPlayerIdentifier().getNameOrUUIDString(false) + " -> already completed");
			return false;
		}
		Wrapper<Boolean> updated = new Wrapper<>(false);
		getPlayer().ifPresent(player -> {
			if (achievement.checkCondition(player)) {
				if (markAsCompleted(achievement.getId(), saveToDatabase)) {
					updated.setValue(true);
				}
			}
		});
		PlayerAchievementsManager.logger.debug(() -> achievement.getId() + " was check-and-updated for " + getPlayerIdentifier().getNameOrUUIDString(false) + " -> " + updated.getValue());
		return updated.getValue();
	}
	
	public Set<String> getCompletedAchievementIds() {
		return achievementCompletions.keySet();
	}
	
	public int getNumberOfCompletedAchievements() {
		return getCompletedAchievements().size();
	}
	
	public int getNumberOfCompletedAchievementsForDifficulty(AchievementDifficulty difficulty) {
		Integer number = cachedNumberOfCompletedAchievementsPerDifficulty.get(difficulty);
		if (number == null) {
			number = (int) getCompletedAchievements().stream().filter(achievement -> achievement.getDifficulty().equals(difficulty)).count();
			cachedNumberOfCompletedAchievementsPerDifficulty.put(difficulty, number);
		}
		return number;
	}
	
	public List<Achievement> getCompletedAchievements() {
		if (cachedCompletedAchievements == null) {
			cachedCompletedAchievements = AchievementManager.instance().getAchievements().stream().filter(this::hasCompleted).collect(Collectors.toList());
		}
		return cachedCompletedAchievements;
	}
	
	public Optional<AchievementCompletionInformation> getCompletionInformation(Achievement achievement) {
		return Optional.ofNullable(achievementCompletions.get(achievement.getId()));
	}
	
	public boolean hasCompleted(Achievement achievement) {
		return hasCompleted(achievement.getId());
	}
	
	public boolean hasCompleted(String achievementId) {
		return achievementCompletions.containsKey(achievementId);
	}
	
	public List<Achievement> getCanSeeInListAchievements() {
		return AchievementManager.instance().getAchievementsVisibleInList(getPlayer().get());
	}
	
	public boolean canSeeInList(Achievement achievement) {
		return achievement.getVisibility().allowsToSeeInList() || hasCompleted(achievement);
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(playerDatabaseKey, getPlayerIdentifier().getUUID().toString());
		JSONArray achievementCompletionsJSON = new JSONArray();
		for (AchievementCompletionInformation completion : achievementCompletions.values()) {
			achievementCompletionsJSON.put(completion.toJSON());
		}
		json.put(achievementCompletionsDatabaseKey, achievementCompletionsJSON);
		return json;
	}
	
	public static PlayerAchievementsList fromJSON(JSONObject json) {
		String uuidString = json.getString(playerDatabaseKey);
		PlayerIdentifier playerIdentifier;
		try {
			playerIdentifier = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			// Cannot happen unless database has been corrupted
			PlayerAchievementsManager.logger.severe("Could not parse a UUID from a string value '" + uuidString + "' for a player achievements list: some data has been discarded!");
			e.printStackTrace();
			return null;
		} catch (NoSuchElementException e) {
			// Cannot happen unless database has been corrupted
			PlayerAchievementsManager.logger.severe("Could not create a player identifier for the UUID '" + uuidString + "' for a player achievements list: some data has been discarded!");
			e.printStackTrace();
			return null;
		}
		Map<String, AchievementCompletionInformation> achievementCompletions = new HashMap<>();
		JSONArray achievementCompletionsJSON = json.getJSONArray(achievementCompletionsDatabaseKey);
		for (Object achievementCompletionObject : achievementCompletionsJSON) {
			AchievementCompletionInformation completion = AchievementCompletionInformation.fromJSON((JSONObject) achievementCompletionObject);
			achievementCompletions.put(completion.getAchievementId(), completion);
		}
		return new PlayerAchievementsList(playerIdentifier, achievementCompletions);
	}
	
}
