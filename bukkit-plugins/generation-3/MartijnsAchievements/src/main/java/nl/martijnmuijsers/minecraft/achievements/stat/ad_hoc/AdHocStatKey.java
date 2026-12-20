package nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.json.JSONObject;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import nl.martijnmuijsers.util.math.LongOrDouble;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;

@RequiredArgsConstructor
public class AdHocStatKey {
	
	@RequiredArgsConstructor
	public static enum FromGatheredValuesUpdateType {
		
		ADD_MAX((existingValue, gatheredValues) -> {
			LongOrDouble currentValue = (LongOrDouble) existingValue;
			LongOrDouble maxAddition = LongOrDouble.ZERO;
			for (Optional<Object> gatheredValue : gatheredValues) {
				if (gatheredValue.isPresent()) {
					maxAddition = LongOrDouble.max(maxAddition, (LongOrDouble) gatheredValue.get());
				}
			}
			currentValue = currentValue.add(maxAddition);
			if (currentValue.equals(LongOrDouble.ZERO)) {
				return Optional.empty();
			}
			return Optional.of(currentValue);
		}, obj -> ((LongOrDouble) obj).toUnformattedString(), serialized -> LongOrDouble.fromString((String) serialized), LongOrDouble.ZERO);
		
		public final BiFunction<Object, List<Optional<Object>>, Optional<Object>> reduction;
		public final Function<Object, Object> valueSerialization;
		public final Function<Object, Object> valueDeserialization;
		public final Object defaultValue;
		
	}
	
	static final String fromGatheredValuesUpdateTypeDatabaseKey = "gather_reduction_type";
	static final String definitionDatabaseKey = "definition";
	
	@Getter
	private final FromGatheredValuesUpdateType fromGatheredValuesUpdateType;
	/*@Getter
	private Optional<String> name = Optional.empty();*/
	@Getter
	private final String definition;
	//private String definition = Optional.empty();
	@Getter@Accessors(fluent = true)
	private boolean mustBeSaved = false;
	
	public Object getDefaultValue() {
		return fromGatheredValuesUpdateType.defaultValue;
	}
	
	public void markAsMustBeSaved() {
		mustBeSaved = true;
	}
	
	public final List<AdHocValueGatherer> valueGatherers = new ArrayList<>();
	
	/**
	 * @return whether anything was changed
	 */
	public boolean updateAllValuesFromGatheredValues(Collection<PlayerIdentifier> playerIdentifiers) {
		boolean someChangesMade = false;
		for (PlayerIdentifier playerIdentifier : playerIdentifiers) {
			PlayerAdHocStatValuesList adHocStatValuesList = AdHocStatManager.instance().getAdHocStatValuesList(playerIdentifier);
			Object existingValue = adHocStatValuesList.getValue(this);
			Optional<Object> newValue = fromGatheredValuesUpdateType.reduction.apply(existingValue, valueGatherers.stream().map(valueGatherer -> valueGatherer.getGatheredValueAndClear(playerIdentifier)).collect(Collectors.toList()));
			if (newValue.isPresent()) {
				if (adHocStatValuesList.setValue(this, newValue.get())) {
					someChangesMade = true;
				}
			}
		}
		return someChangesMade;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof AdHocStatKey)) {
			return false;
		}
		AdHocStatKey o = (AdHocStatKey) obj;
		if (!fromGatheredValuesUpdateType.equals(o.fromGatheredValuesUpdateType)) {
			return false;
		}
		/*if (name.isPresent() && o.name.isPresent() && !name.get().equals(o.name.get())) {
			return false;
		}*/
		return definition.equals(o.definition);
	}
	
	@Override
	public int hashCode() {
		return fromGatheredValuesUpdateType.hashCode()+37*definition.hashCode();
	}
	
	@Override
	public String toString() {
		return fromGatheredValuesUpdateType.toString() + ": " + definition;
	}
	
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
		json.put(fromGatheredValuesUpdateTypeDatabaseKey, fromGatheredValuesUpdateType.name());
		json.put(definitionDatabaseKey, definition);
		return json;
	}
	
	public static AdHocStatKey fromJSON(JSONObject json) {
		return new AdHocStatKey(FromGatheredValuesUpdateType.valueOf(json.getString(fromGatheredValuesUpdateTypeDatabaseKey)), json.getString(definitionDatabaseKey));
	}
	
}
