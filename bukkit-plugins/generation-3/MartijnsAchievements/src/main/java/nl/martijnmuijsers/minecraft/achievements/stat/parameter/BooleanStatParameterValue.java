package nl.martijnmuijsers.minecraft.achievements.stat.parameter;

import lombok.Value;

@Value
public class BooleanStatParameterValue implements StatParameterValue {
	
	boolean value;
	
	@Override
	public StatParameterValueType getType() {
		return StatParameterValueType.BOOLEAN;
	}
	
	@Override
	public boolean isCatchAll() {
		return false;
	}
	
	@Override
	public Object getValueForJSONSerialization() {
		return value;
	}
	
	@Override
	public int compareToOfSameType(StatParameterValue o) {
		return Boolean.compare(value, ((BooleanStatParameterValue) o).value);
	}
	
}
