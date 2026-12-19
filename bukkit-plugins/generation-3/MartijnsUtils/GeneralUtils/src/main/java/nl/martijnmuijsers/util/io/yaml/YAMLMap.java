package nl.martijnmuijsers.util.io.yaml;

import java.util.AbstractMap.SimpleEntry;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

import lombok.Getter;
import lombok.Value;
import lombok.experimental.Delegate;
import lombok.experimental.NonFinal;

@NonFinal@Value
public class YAMLMap implements YAMLNode {
	
	
	@Delegate
	Map<String, YAMLNode> map;
	
	public Optional<YAMLNode> getOptional(String key) {
		return Optional.ofNullable(get(key));
	}
	
	/**
	 * @return null if not present or not of the given type
	 */
	public <T> T get(String key, Class<T> type) {
		return getOptional(key, type).orElse(null);
	}
	
	@SuppressWarnings("unchecked")
	public <T> Optional<T> getOptional(String key, Class<T> type) {
		return getOptional(key).filter(type::isInstance).map(obj -> (T) obj);
	}
	
	public boolean isOneEntry() {
		return map.size() == 1;
	}
	
	@Getter(lazy = true)
	Entry<String, YAMLNode> firstEntry = getFirstEntryUncached();
	private Entry<String, YAMLNode> getFirstEntryUncached() {
		return map.entrySet().iterator().next();
	}
	
	/**
	 * @return null if not of the given type
	 */
	public <V> Entry<String, V> getFirstEntry(Class<V> valueType) {
		return getOptionalFirstEntry(valueType).orElse(null);
	}
	
	@SuppressWarnings("unchecked")
	public <V> Optional<Entry<String, V>> getOptionalFirstEntry(Class<V> valueType) {
		return Optional.of(getFirstEntry()).filter(entry -> valueType.isInstance(entry.getValue())).map(entry -> new SimpleEntry<>(entry.getKey(), (V) entry.getValue()));
	}
	
	public String getFirstEntryKey() {
		return getFirstEntry().getKey();
	}
	
	public YAMLNode getFirstEntryValue() {
		return getFirstEntry().getValue();
	}
	
	/**
	 * @return null if not of the given type
	 */
	public <T> T getFirstEntryValue(Class<T> type) {
		return getOptionalFirstEntryValue(type).orElse(null);
	}
	
	@SuppressWarnings("unchecked")
	public <T> Optional<T> getOptionalFirstEntryValue(Class<T> type) {
		return Optional.of(getFirstEntryValue()).filter(type::isInstance).map(obj -> (T) obj);
	}
	
	@Override
	public String toString() {
		return map.toString();
	}
	
	@Override
	public YAMLMap merge(YAMLNode otherYAMLNode) {
		if (!(otherYAMLNode instanceof YAMLMap)) {
			throw new IllegalArgumentException("Attempted to merge YAML list with another type of YAML node");
		}
		Map<String, YAMLNode> newMap = new HashMap<>(map);
		for (Entry<String, YAMLNode> entry : ((YAMLMap) otherYAMLNode).entrySet()) {
			YAMLNode existingValue = newMap.get(entry.getKey());
			if (existingValue == null) {
				newMap.put(entry.getKey(), entry.getValue());
			} else {
				newMap.put(entry.getKey(), existingValue.merge(entry.getValue()));
			}
		}
		return new YAMLMap(newMap);
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (Entry<String, YAMLNode> entry : this.entrySet()) {
			for (int i = 0; i < tabs; i++) {
				stringBuilder.append("  ");
			}
			stringBuilder.append(entry.getKey() + ":\n");
			stringBuilder.append(entry.getValue().toFormattedString(tabs + 1));
		}
		return stringBuilder.toString();
	}
	
}
