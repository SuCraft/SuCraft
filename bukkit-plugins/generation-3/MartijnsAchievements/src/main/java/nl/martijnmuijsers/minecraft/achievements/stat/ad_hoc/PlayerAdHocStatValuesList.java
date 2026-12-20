package nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import lombok.ToString;
import nl.martijnmuijsers.minecraft.achievements.stat.StatManager;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.profile.SaveableToDatabasePlayerProfile;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

@ToString
public class PlayerAdHocStatValuesList extends SaveableToDatabasePlayerProfile {
	
	static final String playerDatabaseKey = "player";
	static final String valuesDatabaseKey = "values";
	static final String valueEntryKeyDatabaseKey = "key";
	static final String valueEntryValueDatabaseKey = "value";
	
	public PlayerAdHocStatValuesList(PlayerIdentifier playerIdentifier, Map<AdHocStatKey, Object> values) {
		super(playerIdentifier);
		this.values = values;
		this.preExistingKeys = new HashSet<>(values.keySet());
	}
	
	public static PlayerAdHocStatValuesList createEmpty(PlayerIdentifier playerIdentifier) {
		return new PlayerAdHocStatValuesList(playerIdentifier, new HashMap<>());
	}
	
	private final Map<AdHocStatKey, Object> values;
	// Pre-existing keys will always be saved back, even if not marked as needed now
	private final Set<AdHocStatKey> preExistingKeys;
	
	@Override
	public void saveToDatabaseWithoutUpdatingWasChangedFlag() {
		AdHocStatManager.instance().saveToDatabase(this);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean setValue(AdHocStatKey key, Object value) {
		return setValue(key, value, false);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean setValue(AdHocStatKey key, Object value, boolean saveToDatabase) {
		Object previousValue = values.put(key, value);
		if (previousValue != null && previousValue.equals(value)) {
			return false;
		}
		wasChanged(saveToDatabase);
		return true;
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clear(AdHocStatKey key) {
		return clear(key, false);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clear(AdHocStatKey key, boolean saveToDatabase) {
		if (values.remove(key) != null) {
			wasChanged(saveToDatabase);
			return true;
		}
		return false;
	}
	
	public void clearAll() {
		clearAll(true);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clearAll(boolean saveToDatabase) {
		if (!values.isEmpty()) {
			values.clear();
			wasChanged(saveToDatabase);
			return true;
		}
		return false;
	}
	
	public Object getValue(AdHocStatKey key) {
		return Optional.ofNullable(values.get(key)).orElse(key.getDefaultValue());
		/*if (value.isPresent()) {
			return value.get();
		}
		return key.getFromGatheredValuesUpdateType().defaultValue;*/
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(playerDatabaseKey, getPlayerIdentifier().getUUID().toString());
		JSONArray valuesJSON = new JSONArray();
		for (Entry<AdHocStatKey, Object> valueEntry : values.entrySet()) {
			if (!preExistingKeys.contains(valueEntry.getKey()) && !valueEntry.getKey().mustBeSaved()) {
				continue;
			}
			if (valueEntry.getValue() != null) {
				//System.out.println(valueEntry.getKey().getDefinition());
				//System.out.println("-> must be saved: " + valueEntry.getKey().mustBeSaved());
				JSONObject valueEntryJSON = new JSONObject();
				valueEntryJSON.put(valueEntryKeyDatabaseKey, valueEntry.getKey().toJSON());
				valueEntryJSON.put(valueEntryValueDatabaseKey, valueEntry.getKey().getFromGatheredValuesUpdateType().valueSerialization.apply(valueEntry.getValue()));
				valuesJSON.put(valueEntryJSON);
			} else {
				StatManager.logger.warning("While serializing to JSON, ad hoc stat values list for player '" + getPlayer().map(Player::getName).orElse("<none>") + "' has a null value, for ad hoc stat key '" + valueEntry.getKey() + "'");
			}
		}
		json.put(valuesDatabaseKey, valuesJSON);
		return json;
	}
	
	public static @NotNull PlayerAdHocStatValuesList fromJSON(JSONObject json) {
		String uuidString = json.getString(playerDatabaseKey);
		PlayerIdentifier playerIdentifier;
		try {
			playerIdentifier = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			// Cannot happen unless database has been corrupted
			AdHocStatManager.logger.severe("Could not parse a UUID from a string value '" + uuidString + "' for an ad hoc stat values list: some data has been discarded!");
			e.printStackTrace();
			return null;
		} catch (NoSuchElementException e) {
			// Cannot happen unless database has been corrupted
			AdHocStatManager.logger.severe("Could not create a player identifier for the UUID '" + uuidString + "' for an ad hoc stat values list: some data has been discarded!");
			e.printStackTrace();
			return null;
		}
		Map<AdHocStatKey, Object> values = new HashMap<>();
		JSONArray valuesJSON = json.getJSONArray(valuesDatabaseKey);
		for (Object valueEntryObject : valuesJSON) {
			JSONObject valueEntryJSON = (JSONObject) valueEntryObject;
			AdHocStatKey readKey = AdHocStatKey.fromJSON(valueEntryJSON.getJSONObject(valueEntryKeyDatabaseKey));
			AdHocStatKey key = AdHocStatManager.instance().getExistingKeyOrAdd(readKey);
			Object value = key.getFromGatheredValuesUpdateType().valueDeserialization.apply(valueEntryJSON.get(valueEntryValueDatabaseKey));
			values.put(key, value);
		}
		return new PlayerAdHocStatValuesList(playerIdentifier, values);
	}
	
}
