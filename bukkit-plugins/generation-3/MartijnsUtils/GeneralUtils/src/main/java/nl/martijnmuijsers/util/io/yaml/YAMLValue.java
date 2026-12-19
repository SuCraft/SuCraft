package nl.martijnmuijsers.util.io.yaml;

import java.util.Optional;

import lombok.Value;
import lombok.experimental.NonFinal;

@NonFinal@Value
public class YAMLValue implements YAMLNode {
	
	Object value;
	
	/**
	 * @return null if not of the given type
	 */
	public <T> T get(Class<T> type) {
		return getOptional(type).orElse(null);
	}
	
	@SuppressWarnings("unchecked")
	public <T> Optional<T> getOptional(Class<T> type) {
		return Optional.of(value).filter(type::isInstance).map(obj -> (T) obj);
	}
	
	@Override
	public String toString() {
		return value.toString();
	}
	
	@Override
	public YAMLValue merge(YAMLNode otherYAMLNode) {
		if (!(otherYAMLNode instanceof YAMLValue)) {
			throw new IllegalArgumentException("Attempted to merge YAML value with another type of YAML node");
		}
		if (!((YAMLValue) otherYAMLNode).value.equals(value)) {
			throw new IllegalArgumentException("Attempted to merge YAML value with another YAML value that is different");
		}
		return this;
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append(value);
		stringBuilder.append('\n');
		return stringBuilder.toString();
	}
	
}
