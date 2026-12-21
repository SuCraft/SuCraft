package nl.martijnmuijsers.minecraft.achievements.stat.parameter;

import java.util.UUID;

import org.bukkit.NamespacedKey;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.bukkit.util.OldEnum;

@Value
@RequiredArgsConstructor
public class StringStatParameterValue implements StatParameterValue {

	public StringStatParameterValue(Character character) {
		this(character.toString());
	}

	public StringStatParameterValue(Enum<?> enumInstance) {
		this(enumInstance.name());
	}

	public StringStatParameterValue(OldEnum<?> enumInstance) {
		this(enumInstance.name());
	}

	public StringStatParameterValue(NamespacedKey namespacedKey) {
		this(namespacedKey.toString());
	}

	public StringStatParameterValue(UUID uuid) {
		this(uuid.toString());
	}

	String value;

	@Override
	public StatParameterValueType getType() {
		return StatParameterValueType.STRING;
	}

	@Override
	public boolean isCatchAll() {
		return value.equals("$something");
	}

	@Override
	public Object getValueForJSONSerialization() {
		return value;
	}

	@Override
	public int compareToOfSameType(StatParameterValue o) {
		return value.compareTo(((StringStatParameterValue) o).value);
	}

}
