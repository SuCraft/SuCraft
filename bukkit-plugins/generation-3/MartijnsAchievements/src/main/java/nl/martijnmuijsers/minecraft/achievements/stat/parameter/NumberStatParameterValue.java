package nl.martijnmuijsers.minecraft.achievements.stat.parameter;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import nl.martijnmuijsers.util.math.LongOrDouble;

@Value
@RequiredArgsConstructor
public class NumberStatParameterValue implements StatParameterValue {
	
	public NumberStatParameterValue(Number number) {
		this(LongOrDouble.fromObject(number));
	}
	
	LongOrDouble value;
	
	@Override
	public StatParameterValueType getType() {
		return StatParameterValueType.NUMBER;
	}
	
	@Override
	public boolean isCatchAll() {
		return false;
	}
	
	@Override
	public Object getValueForJSONSerialization() {
		return value.value();
	}
	
	@Override
	public int compareToOfSameType(StatParameterValue o) {
		return value.compareTo(((NumberStatParameterValue) o).value);
	}
	
}
