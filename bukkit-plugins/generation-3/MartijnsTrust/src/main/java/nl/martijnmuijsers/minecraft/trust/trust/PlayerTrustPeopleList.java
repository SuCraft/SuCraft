package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import lombok.Getter;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

public class PlayerTrustPeopleList {
	
	static final String playerDatabaseKey = "player";
	static final String peopleDatabaseKey = "people";
	
	@Getter
	private final PlayerIdentifier playerIdentifier;
	@Getter
	private final List<PersonTrustSettings> people;
	
	private transient Map<PlayerIdentifier, PersonTrustSettings> peopleByIdentifier;
	
	public PlayerTrustPeopleList(PlayerIdentifier playerIdentifier, List<PersonTrustSettings> people) {
		this.playerIdentifier = playerIdentifier;
		this.people = people;
		this.people.forEach(person -> person.setParentList(this));
		Collections.sort(this.people);
		this.peopleByIdentifier = new HashMap<>(people.stream().collect(Collectors.toMap(PersonTrustSettings::getPlayerIdentifier, Function.identity())));
	}
	
	public @NotNull Optional<PersonTrustSettings> getSettingsForPersonIfPresent(PlayerIdentifier person) {
		//System.out.println("Getting trust settings for person " + person.getNameOrUUIDString(false) + ": " + Optional.ofNullable(peopleByIdentifier.get(person)));
		return Optional.ofNullable(peopleByIdentifier.get(person));
	}
	
	public @NotNull PersonTrustSettings getSettingsForPersonOrEmptyIfNotPresent(PlayerIdentifier person, boolean saveToDatabase) {
		Optional<PersonTrustSettings> optionalExistingSettings = getSettingsForPersonIfPresent(person);
		if (optionalExistingSettings.isPresent()) {
			return optionalExistingSettings.get();
		}
		PersonTrustSettings newSettings = PersonTrustSettings.createEmpty(person);
		people.add(newSettings);
		newSettings.setParentList(this);
		Collections.sort(people);
		peopleByIdentifier.put(person, newSettings);
		if (saveToDatabase) {
			TrustListsManager.instance().saveToDatabase(this);
		}
		return newSettings;
	}
	
	public <V> V getTrustOptionOrDefault(Player person, TrustOptionKey<V> key) {
		return getTrustOptionOrDefault(PlayerIdentifier.getByPlayer(person), key);
	}
	
	public <V> V getTrustOptionOrDefault(PlayerIdentifier person, TrustOptionKey<V> key) {
		//System.out.println("Getting trust option or default for person " + person.getNameOrUUIDString(false) + " and key " + key.getName());
		return getSettingsForPersonIfPresent(person).map(settings -> settings.getOptionOrDefault(key)).orElse(key.getDefaultValue());
	}
	
	public <V> void setTrustOptionToNext(PlayerIdentifier person, TrustOptionKey<V> key, boolean saveToDatabase) {
		V currentValue = getTrustOptionOrDefault(person, key);
		getSettingsForPersonOrEmptyIfNotPresent(person, false).setOption(key, key.getNextValue(currentValue), saveToDatabase);
	}
	
	JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(playerDatabaseKey, playerIdentifier.getUUID().toString());
		JSONArray peopleJSON = new JSONArray();
		for (PersonTrustSettings person : people) {
			peopleJSON.put(person.toJSON());
		}
		json.put(peopleDatabaseKey, peopleJSON);
		return json;
	}
	
	static @NotNull PlayerTrustPeopleList fromJSON(JSONObject json) {
		String uuidString = json.getString(playerDatabaseKey);
		PlayerIdentifier playerIdentifier;
		try {
			playerIdentifier = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			// Cannot happen unless database has been corrupted
			TrustListsManager.logger.severe("Could not parse a UUID from a string value '" + uuidString + "' for a trusted people list: some data has been discarded!");
			e.printStackTrace();
			return null;
		} catch (NoSuchElementException e) {
			// Cannot happen unless database has been corrupted
			TrustListsManager.logger.severe("Could not create a player identifier for the UUID '" + uuidString + "' for a trusted people list: some data has been discarded!");
			e.printStackTrace();
			return null;
		}
		List<PersonTrustSettings> people = new ArrayList<>();
		JSONArray peopleJSON = json.getJSONArray(peopleDatabaseKey);
		for (Object personObject : peopleJSON) {
			JSONObject personJSON = (JSONObject) personObject;
			PersonTrustSettings.fromJSON(personJSON).ifPresent(people::add);
		}
		return new PlayerTrustPeopleList(playerIdentifier, people);
	}
	
	public static PlayerTrustPeopleList createEmpty(PlayerIdentifier playerIdentifier) {
		return new PlayerTrustPeopleList(playerIdentifier, new ArrayList<>());
	}
	
}
