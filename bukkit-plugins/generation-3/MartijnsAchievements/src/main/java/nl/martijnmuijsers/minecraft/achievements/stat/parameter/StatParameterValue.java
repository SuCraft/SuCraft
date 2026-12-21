package nl.martijnmuijsers.minecraft.achievements.stat.parameter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.bukkit.NamespacedKey;

import nl.martijnmuijsers.util.io.yaml.YAMLValue;
import nl.martijnmuijsers.util.math.LongOrDouble;
import org.bukkit.util.OldEnum;

public interface StatParameterValue extends Comparable<StatParameterValue> {

	public static enum StatParameterValueType {

		BOOLEAN,
		NUMBER,
		STRING;

	}

	public StatParameterValueType getType();

	public boolean isCatchAll();

	public Object getValueForJSONSerialization();

	@Override
	public default int compareTo(StatParameterValue o) {
		int typeCompare = getType().compareTo(o.getType());
		if (typeCompare != 0) {
			return typeCompare;
		}
		return compareToOfSameType(o);
	}

	public int compareToOfSameType(StatParameterValue o);

	public static Optional<StatParameterValue> fromObject(Object obj) {
		if (obj instanceof StatParameterValue) {
			return Optional.of((StatParameterValue) obj);
		}
		if (obj instanceof Boolean) {
			return Optional.of(new BooleanStatParameterValue((Boolean) obj));
		}
		if (obj instanceof Number) {
			return Optional.of(new NumberStatParameterValue((Number) obj));
		}
		if (obj instanceof LongOrDouble) {
			return Optional.of(new NumberStatParameterValue((LongOrDouble) obj));
		}
		if (obj instanceof String) {
			return Optional.of(new StringStatParameterValue((String) obj));
		}
		if (obj instanceof Character) {
			return Optional.of(new StringStatParameterValue((Character) obj));
		}
		if (obj instanceof Enum) {
			return Optional.of(new StringStatParameterValue((Enum<?>) obj));
		}
        if (obj instanceof OldEnum) {
            return Optional.of(new StringStatParameterValue((OldEnum<?>) obj));
        }
		if (obj instanceof YAMLValue) {
			return fromObject(((YAMLValue) obj).getValue());
		}
		if (obj instanceof NamespacedKey) {
			return Optional.of(new StringStatParameterValue((NamespacedKey) obj));
		}
		if (obj instanceof UUID) {
			return Optional.of(new StringStatParameterValue((UUID) obj));
		}
		return Optional.empty();
	}

	public static Optional<List<StatParameterValue>> maybeMultipleFromObject(Object obj) {
		if (obj instanceof Iterable<?>) {
			Set<StatParameterValue> values = new HashSet<>();
			for (Object element : ((Iterable<?>) obj)) {
				Optional<List<StatParameterValue>> elementValues = maybeMultipleFromObject(element);
				if (elementValues.isEmpty()) {
					return Optional.empty();
				}
				values.addAll(elementValues.get());
			}
			return Optional.of(new ArrayList<>(values));
		}
		return fromObject(obj).map(Collections::singletonList);
	}

}
