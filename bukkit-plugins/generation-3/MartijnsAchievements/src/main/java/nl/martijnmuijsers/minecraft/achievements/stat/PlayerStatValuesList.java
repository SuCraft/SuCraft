package nl.martijnmuijsers.minecraft.achievements.stat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import lombok.ToString;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.FilledInStatParameterValues;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameter;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameterValue;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.LongOrDouble;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.player.profile.SaveableToDatabasePlayerProfile;
import nl.martijnmuijsers.util.minecraft.string.MalformedUUIDStringException;

@ToString
public class PlayerStatValuesList extends SaveableToDatabasePlayerProfile {
	
	static final String playerDatabaseKey = "player";
	static final String statsDatabaseKey = "stats";
	static final String filledInParametersEntryKeyDatabaseKey = "parameter_values";
	static final String filledInParametersEntryValueDatabaseKey = "value";
	
	public PlayerStatValuesList(PlayerIdentifier playerIdentifier, Map<Stat, Map<FilledInStatParameterValues, LongOrDouble>> values) {
		super(playerIdentifier);
		this.values = values;
	}
	
	public static PlayerStatValuesList createEmpty(PlayerIdentifier playerIdentifier) {
		return new PlayerStatValuesList(playerIdentifier, new HashMap<>());
	}
	
	private final Map<Stat, Map<FilledInStatParameterValues, LongOrDouble>> values;
	
	@Override
	public void saveToDatabaseWithoutUpdatingWasChangedFlag() {
		StatManager.instance().saveToDatabase(this);
	}
	
	@Override
	public void wasChanged(boolean saveToDatabaseInstantly) {
		throw new UnsupportedOperationException("PlayerStatValuesList.wasChanged(boolean saveToDatabaseInstantly) was called, you must call PlayerStatValuesList.wasChanged(Stat stat, boolean saveToDatabaseInstantly) instead");
	}
	
	public void wasChanged(Stat stat, boolean saveToDatabaseInstantly) {
		Optional<Player> optionalPlayer = getPlayer();
		if (optionalPlayer.isPresent()) {
			Player player = optionalPlayer.get();
			Iterable<Stat> statsToUpdateCountsOf;
			if (stat == null) {
				statsToUpdateCountsOf = StatManager.instance().getStats();
			} else {
				statsToUpdateCountsOf = Collections.singleton(stat);
			}
			for (Stat statToUpdateCountsOf : statsToUpdateCountsOf) {
				statToUpdateCountsOf.notifyCountsWasChanged(player);
			}
		}
		super.wasChanged(saveToDatabaseInstantly);
	}
	
	// TODO everything below here
	
	/**
	 * @return whether anything was changed
	 */
	public boolean updateValue(RealStat stat, FilledInStatParameterValues filledInParameters, LongOrDouble amount) {
		return setValue(stat, filledInParameters, stat.getValueCombineType().combineFunction.apply(getValue(stat, filledInParameters), Optional.of(amount)));
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean setValue(Stat stat, FilledInStatParameterValues filledInParameters, LongOrDouble value) {
		return setValue(stat, filledInParameters, value, false);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean setValue(Stat stat, FilledInStatParameterValues filledInParameters, LongOrDouble value, boolean saveToDatabase) {
		
		Map<FilledInStatParameterValues, LongOrDouble> valuesForStat = values.get(stat);
		if (valuesForStat == null) {
			valuesForStat = new HashMap<>();
			values.put(stat, valuesForStat);
		}
		LongOrDouble previousValue = valuesForStat.put(filledInParameters, value);
		if (previousValue != null && previousValue.equals(value)) {
			return false;
		}
		wasChanged(stat, saveToDatabase);
		return true;
		
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clear(Stat stat) {
		return clear(stat, false);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clear(Stat stat, FilledInStatParameterValues filledInParameters) {
		return clear(stat, filledInParameters, false);
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clear(Stat stat, boolean saveToDatabase) {
		Map<FilledInStatParameterValues, LongOrDouble> valuesForStat = values.remove(stat);
		if (valuesForStat != null && !valuesForStat.isEmpty()) {
			wasChanged(stat, saveToDatabase);
			return true;
		}
		return false;
	}
	
	/**
	 * @return whether anything was changed
	 */
	public boolean clear(Stat stat, FilledInStatParameterValues filledInParameters, boolean saveToDatabase) {
		
		Map<FilledInStatParameterValues, LongOrDouble> valuesForStat = values.get(stat);
		if (valuesForStat == null) {
			return false;
		}
		if (valuesForStat.remove(filledInParameters) != null) {
			wasChanged(stat, saveToDatabase);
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
			wasChanged(null, saveToDatabase);
			return true;
		}
		return false;
	}
	
	public Optional<LongOrDouble> getValue(RealStat stat, FilledInStatParameterValues requiredParameterValues) {
		Map<FilledInStatParameterValues, LongOrDouble> valuesForStat = values.get(stat);
		if (valuesForStat == null) {
			return Optional.empty();
		}
		if (requiredParameterValues.getList().size() == stat.getParameters().size()) {
			//System.out.println("Doing direct comparison against filled in parameters: " + requiredParameterValues);
			return Optional.ofNullable(valuesForStat.get(requiredParameterValues));
			//return getValue(stat, requiredParameterValues);
		}
		//System.out.println("Doing indirect comparison");
		// TODO optimize this by using instead of a map from a map to values, use a recursive map that recursively gets deeper per ordered parameter (the recursive order used in memory is just based each server session on whatever order parameters were loaded)
		Optional<LongOrDouble> valueToReturn = Optional.empty();
		/*tryAllFilledInParameterKeys: */for (Entry<FilledInStatParameterValues, LongOrDouble> filledInParametersEntry : valuesForStat.entrySet()) {
			//System.out.println("Filled in parameters key is " + filledInParametersEntry.getKey());
			if (filledInParametersEntry.getKey().fulfills(requiredParameterValues)) {
				//System.out.println("Success, we add " + filledInParametersEntry.getValue());
				valueToReturn = Optional.of(stat.getValueCombineType().combineFunction.apply(valueToReturn, Optional.of(filledInParametersEntry.getValue())));
			}
			/*
			for (StatParameterWithValue requiredParameterValue : requiredParameterValues) {
				Object existingParameterValue = filledInParametersEntry.getKey().get(requiredParameterValue.getParameter());
				if (existingParameterValue == null) {
					//System.out.println("Failed A " + requiredParameterValue);
					continue tryAllFilledInParameterKeys;
				}
				if (!requiredParameterValue.isCatchAll() && !existingParameterValue.equals(requiredParameterValue.getValue())) {
					//System.out.println("Failed B " + requiredParameterValue);
					continue tryAllFilledInParameterKeys;
				}
			}
			// All required parameter values match this key, so we add the value of this entry
			//System.out.println("Success, we add " + filledInParametersEntry.getValue());
			valueToReturn = Optional.of(stat.getValueCombineType().combineFunction.apply(valueToReturn, Optional.of(filledInParametersEntry.getValue())));
			*/
		}
		//System.out.println("As result we have " + valueToReturn);
		return valueToReturn;
	}
	
	/*
	public Optional<LongOrDouble> getValue(Stat stat, Map<StatParameter, Object> filledInParameters) {
		
		Map<StatParameter, Object> immutableFilledInParameters = ImmutableMap.copyOf(filledInParameters);
		
		Map<ImmutableMap<StatParameter, Object>, LongOrDouble> valuesForStat = values.get(stat);
		if (valuesForStat == null) {
			//System.out.println("No values for stat");
			return Optional.empty();
		}
		//System.out.println("All possible values for stat are:");
		//System.out.println(valuesForStat.entrySet().stream().map(entry -> entry.getKey()+"="+entry.getValue()+" (equals: "+entry.getKey().equals(immutableFilledInParameters)+", hashcode equals: "+(entry.getKey().hashCode()==filledInParameters.hashCode())+", found by containsKey: "+values.containsKey(entry.getKey())+")").collect(Collectors.toList()));
		Optional<LongOrDouble> value = Optional.ofNullable(valuesForStat.get(immutableFilledInParameters));
		if (value.isPresent()) {
			//System.out.println("Is present: " + value.get());
			return value;
		}
		return Optional.empty();
		
	}
	*/
	
	public LongOrDouble getValueOrDefault(RealStat stat,FilledInStatParameterValues filledInParameters) {
		return getValue(stat, filledInParameters).orElse(stat.getValueCombineType().combineFunction.apply(Optional.empty(), Optional.empty()));
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(playerDatabaseKey, getPlayerIdentifier().getUUID().toString());
		JSONObject statsJSON = new JSONObject();
		for (Entry<Stat, Map<FilledInStatParameterValues, LongOrDouble>> statEntry : values.entrySet()) {
			JSONArray statValuesJSON = new JSONArray();
			for (Entry<FilledInStatParameterValues, LongOrDouble> valueEntry : statEntry.getValue().entrySet()) {
				if (valueEntry.getValue() != null) {
					JSONObject valueEntryJSON = new JSONObject();
					JSONObject filledInParametersJSON = new JSONObject();
					for (Pair<StatParameter, StatParameterValue> filledInParameterEntry : valueEntry.getKey().getList()) {
						filledInParametersJSON.put(filledInParameterEntry.first().getName(), filledInParameterEntry.second().getValueForJSONSerialization());
					}
					valueEntryJSON.put(filledInParametersEntryKeyDatabaseKey, filledInParametersJSON);
					valueEntryJSON.put(filledInParametersEntryValueDatabaseKey, valueEntry.getValue().toUnformattedString());
					statValuesJSON.put(valueEntryJSON);
				} else {
					StatManager.logger.warning("While serializing to JSON, stat values list for player '" + getPlayer().map(Player::getName).orElse("<none>") + "' has a null value, for stat '" + statEntry.getKey().getId() + "' and parameter values '" + valueEntry.getKey() + "'");
				}
			}
			statsJSON.put(statEntry.getKey().getId(), statValuesJSON);
		}
		json.put(statsDatabaseKey, statsJSON);
		return json;
	}
	
	public static @NotNull PlayerStatValuesList fromJSON(JSONObject json) {
		String uuidString = json.getString(playerDatabaseKey);
		PlayerIdentifier playerIdentifier;
		try {
			playerIdentifier = PlayerIdentifier.getByUUIDString(uuidString, false).get();
		} catch (MalformedUUIDStringException e) {
			// Cannot happen unless database has been corrupted
			StatManager.logger.severe("Could not parse a UUID from a string value '" + uuidString + "' for a stat values list: some data has been discarded!");
			e.printStackTrace();
			return null;
		} catch (NoSuchElementException e) {
			// Cannot happen unless database has been corrupted
			StatManager.logger.severe("Could not create a player identifier for the UUID '" + uuidString + "' for a stat values list: some data has been discarded!");
			e.printStackTrace();
			return null;
		}
		Map<Stat, Map<FilledInStatParameterValues, LongOrDouble>> values = new HashMap<>();
		JSONObject statsJSON = json.getJSONObject(statsDatabaseKey);
		for (String statId : statsJSON.keySet()) {
			Stat stat = StatManager.instance().getStatOrCreateFakeStatById(statId);
			Map<FilledInStatParameterValues, LongOrDouble> statValues = new HashMap<>();
			JSONArray statValuesJSON = statsJSON.getJSONArray(statId);
			for (Object statValueObject : statValuesJSON) {
				JSONObject statValueJSON = (JSONObject) statValueObject;
				List<Pair<StatParameter, StatParameterValue>> filledInParameters = new ArrayList<>();
				JSONObject filledInParametersJSON = statValueJSON.getJSONObject(filledInParametersEntryKeyDatabaseKey);
				for (String parameterName : filledInParametersJSON.keySet()) {
					filledInParameters.add(new Pair<>(stat.getParameterOrCreateFakeParameterByName(parameterName), StatParameterValue.fromObject(filledInParametersJSON.get(parameterName)).get()));
				}
				LongOrDouble value = LongOrDouble.fromString(statValueJSON.getString(filledInParametersEntryValueDatabaseKey));
				statValues.put(new FilledInStatParameterValues(filledInParameters), value);
			}
			values.put(stat, statValues);
		}
		return new PlayerStatValuesList(playerIdentifier, values);
	}
	
}
