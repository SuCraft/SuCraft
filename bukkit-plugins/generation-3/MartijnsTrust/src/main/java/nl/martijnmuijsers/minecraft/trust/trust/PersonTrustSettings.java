package nl.martijnmuijsers.minecraft.trust.trust;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import lombok.Setter;
import lombok.Value;
import lombok.experimental.Accessors;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

@Value
public class PersonTrustSettings implements Comparable<PersonTrustSettings> {
	
	static final String playerDatabaseKey = "player";
	static final String optionsDatabaseKey = "options";
	static final String optionKeyDatabaseKey = "key";
	static final String optionValueDatabaseKey = "value";
	static final String hasBeenOpenedBeforeDatabaseKey = "opened_before";
	
	private PlayerIdentifier playerIdentifier;
	private Map<TrustOptionKey<?>, Object> options;
	@Accessors(fluent = true)
	private @NonFinal boolean hasBeenOpenedBefore;
	
	public PersonTrustSettings(PlayerIdentifier playerIdentifier, Map<TrustOptionKey<?>, Object> options, boolean hasBeenOpenedBefore) {
		this.playerIdentifier = playerIdentifier;
		this.options = options;
		this.hasBeenOpenedBefore = hasBeenOpenedBefore;
	}
	
	@NonFinal@Setter
	private transient PlayerTrustPeopleList parentList = null;
	
	@SuppressWarnings("unchecked")
	public <V> Optional<V> getOption(TrustOptionKey<V> key) {
		return Optional.ofNullable(options.get(key)).map(value -> (V) value);
	}
	
	@SuppressWarnings("unchecked")
	public <V> V getOptionOrDefault(TrustOptionKey<V> key) {
		//System.out.println("Getting option or default from settings for person " + playerIdentifier.getNameOrUUIDString(false) + " and key " + key.getName() + ": " + Optional.ofNullable(options.get(key)));
		return (V) options.getOrDefault(key, key.getDefaultValue());
	}
	
	public <V> void setOption(TrustOptionKey<V> key, V value, boolean saveToDatabase) {
		options.put(key, value);
		if (saveToDatabase) {
			TrustListsManager.instance().saveToDatabase(parentList);
		}
	}
	
	public void markAsHasBeenOpenedBefore(boolean saveToDatabase) {
		hasBeenOpenedBefore = true;
		if (saveToDatabase) {
			TrustListsManager.instance().saveToDatabase(parentList);
		}
	}
	
	JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(playerDatabaseKey, playerIdentifier.getUUID().toString());
		JSONArray optionsJSON = new JSONArray();
		for (Entry<TrustOptionKey<?>, Object> option : options.entrySet()) {
			JSONObject optionJSON = new JSONObject();
			optionJSON.put(optionKeyDatabaseKey, option.getKey().getName());
			optionJSON.put(optionValueDatabaseKey, option.getKey().serializeValueUnchecked(option.getValue()));
			optionsJSON.put(optionJSON);
		}
		json.put(optionsDatabaseKey, optionsJSON);
		json.put(hasBeenOpenedBeforeDatabaseKey, hasBeenOpenedBefore);
		return json;
	}
	
	/**
	 * @return An empty optional if a problem occurs during parsing
	 */
	static @NotNull Optional<PersonTrustSettings> fromJSON(JSONObject json) {
		String uuidString = json.getString(playerDatabaseKey);
		PlayerIdentifier playerIdentifier;
		try {
			playerIdentifier = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			TrustListsManager.logger.severe("Could not parse a UUID from a string value '" + uuidString + "' for person trust settings: the data has been discarded!");
			e.printStackTrace();
			return Optional.empty();
		} catch (NoSuchElementException e) {
			TrustListsManager.logger.severe("Could not create a player identifier for the UUID '" + uuidString + "' for person trust settings: the data has been discarded!");
			e.printStackTrace();
			return Optional.empty();
		}
		Map<TrustOptionKey<?>, Object> options = new HashMap<>();
		JSONArray optionsJSON = json.getJSONArray(optionsDatabaseKey);
		for (Object optionObject : optionsJSON) {
			JSONObject optionJSON = (JSONObject) optionObject;
			String trustOptionKeyName = optionJSON.getString(optionKeyDatabaseKey);
			TrustOptionKey<?> key = TrustOptionKey.getKeyByName(trustOptionKeyName);
			if (key == null) {
				TrustListsManager.logger.warning("Loaded trust option key with name '" + trustOptionKeyName + "' that is not registered from person trust settings for the trusted player '" + playerIdentifier.getNameOrUUIDString(false) + "': the specific key's data has been discarded!");
			} else {
				String valueSerial = optionJSON.getString(optionValueDatabaseKey);
				try {
					Object value = key.deserializeValue(valueSerial);
					options.put(key, value);
				} catch (IllegalArgumentException e) {
					TrustListsManager.logger.warning("Loaded trust option key with name '" + trustOptionKeyName + "' and value serial '" + valueSerial + "' for the trusted player '" + playerIdentifier.getNameOrUUIDString(false) + "' that is not a valid value (the specific key's data has been discarded!):");
					e.printStackTrace();
				}
			}
		}
		boolean hasBeenOpenedBefore;
		if (json.has(hasBeenOpenedBeforeDatabaseKey)) {
			hasBeenOpenedBefore = json.getBoolean(hasBeenOpenedBeforeDatabaseKey);
		} else {
			hasBeenOpenedBefore = true;
		}
		return Optional.of(new PersonTrustSettings(playerIdentifier, options, hasBeenOpenedBefore));
	}
	
	public static PersonTrustSettings createEmpty(PlayerIdentifier playerIdentifier) {
		return new PersonTrustSettings(playerIdentifier, new HashMap<>(), false);
	}
	
	@Override
	public int compareTo(PersonTrustSettings o) {
		return getPlayerIdentifier().getNameOrUUIDString(false).compareTo(o.getPlayerIdentifier().getNameOrUUIDString(false));
	}
	
}
