package nl.martijnmuijsers.util.io.yaml;

import java.io.InputStream;
import java.util.AbstractMap.SimpleEntry;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;

import lombok.experimental.UtilityClass;

@UtilityClass
public class YAMLParser {
	
	public Yaml createDefaultSnakeYaml() {
		/*try {
			JVMUtils.setEnvironmentVariable("CASC_YAML_MAX_ALIASES", "100");
		} catch (Exception e) {
			e.printStackTrace();
		}
		//System.setProperty("Dcasc.yaml.max.aliases", "100");
		//System.out.println("-----> " + System.getProperty(
				            "Dcasc.yaml.max.aliases",
				            System.getenv("CASC_YAML_MAX_ALIASES")
				        ));
		LoaderOptions x;*/
		//Yaml yaml = new Yaml();
		LoaderOptions options = new LoaderOptions();
        options.setMaxAliasesForCollections(1000000);
        Yaml yaml = new Yaml(options);
		return yaml;
	}
	
	public YAMLNode parse(String yamlString) {
		return parseNodeObject(createDefaultSnakeYaml().load(yamlString));
	}
	
	public YAMLNode parse(InputStream inputStream) {
		return parseNodeObject(createDefaultSnakeYaml().load(inputStream));
	}
	
	@SuppressWarnings("unchecked")
	private YAMLNode parseNodeObject(Object yamlNodeObject) {
		if (yamlNodeObject instanceof Map) {
			return parseMapObject((Map<String, ?>) yamlNodeObject);
		} else if (yamlNodeObject instanceof List) {
			return parseListObject((List<?>) yamlNodeObject);
		} else {
			return parseValueObject(yamlNodeObject);
		}
	}
	
	private YAMLMap parseMapObject(Map<String, ?> yamlMapObject) {
		return new YAMLMap((reduceDotsInMapKeys(yamlMapObject)).entrySet().stream().map(entry -> new SimpleEntry<>(entry.getKey(), parseNodeObject(entry.getValue()))).collect(Collectors.toMap(Entry::getKey, Entry::getValue)));
	}
	
	@SuppressWarnings("unchecked")
	private Map<String, ?> reduceDotsInMapKeys(Map<String, ?> map) {
		// First do a quick check if we can return the map itself for performance
		boolean atLeastOneKeyContainsDot = false;
		checkAllKeysForDot: for (String key : map.keySet()) {
			int currentCheckContainsDotIndex = 0;
			while (currentCheckContainsDotIndex < key.length()) {
				int firstDotIndex = key.indexOf('.', currentCheckContainsDotIndex);
				if (firstDotIndex == -1) {
					break;
				}
				if (firstDotIndex == 0 || key.charAt(firstDotIndex-1) != '\\') {
					atLeastOneKeyContainsDot = true;
					break checkAllKeysForDot;
				}
				currentCheckContainsDotIndex = firstDotIndex+1;
			}
		}
		if (!atLeastOneKeyContainsDot) {
			return map;
		}
		// Otherwise we must build a new map
		Map<String, Object> newMap = new HashMap<>();
		for (Entry<String, ?> entry : map.entrySet()) {
			String key = entry.getKey();
			Object value = entry.getValue();
			// Quick check to see if there is no dot for performance
			boolean containsDot = false;
			int currentCheckContainsDotIndex = 0;
			while (currentCheckContainsDotIndex < key.length()) {
				int firstDotIndex = key.indexOf('.', currentCheckContainsDotIndex);
				if (firstDotIndex == -1) {
					break;
				}
				if (firstDotIndex == 0 || key.charAt(firstDotIndex-1) != '\\') {
					containsDot = true;
					break;
				}
				currentCheckContainsDotIndex = firstDotIndex+1;
			}
			if (!containsDot) {
				newMap.put(key, value);
				continue;
			}
			// Otherwise add the element deeply
			String escapedDotReplacement = "%SLASHWITHDOT%";
			String[] splitKey = key.replace("\\.", escapedDotReplacement).split("\\.");
			for (int i = 0; i < splitKey.length; i++) {
				splitKey[i] = splitKey[i].replace(escapedDotReplacement, "\\.");
			}
			Map<String, Object> currentMap = newMap;
			for (int splitKeyI = 0; splitKeyI < splitKey.length; splitKeyI++) {
				if (splitKeyI == splitKey.length - 1) {
					if (currentMap.containsKey(splitKey[splitKeyI])) {
						throw new IllegalArgumentException("Error while setting deepest key '" + splitKey[splitKeyI] + "' of key with dots '" + key + "': value already exists");
					}
					currentMap.put(splitKey[splitKeyI], value);
					break;
				}
				Object existingValue = currentMap.get(splitKey[splitKeyI]);
				Map<String, Object> submap = null;
				if (existingValue != null) {
					if (!(existingValue instanceof Map)) {
						throw new IllegalArgumentException("Error while getting subkey '" + splitKey[splitKeyI] + "' map of key with dots '" + key + "': value already exists but is not a map");
					}
					try {
						submap = (Map<String, Object>) existingValue;
					} catch (ClassCastException e) {
						throw new IllegalArgumentException("Error while getting subkey '" + splitKey[splitKeyI] + "' map of key with dots '" + key + "': map already exists but is not a Map<String, Object>", e);
					}
				}
				if (submap == null) {
					submap = new HashMap<>();
					currentMap.put(splitKey[splitKeyI], submap);
				}
				currentMap = submap;
			}
		}
		return newMap;
	}
	
	private YAMLList parseListObject(List<?> yamlListObject) {
		return new YAMLList(yamlListObject.stream().map(YAMLParser::parseNodeObject).collect(Collectors.toList()));
	}
	
	private YAMLValue parseValueObject(Object yamlValueObject) {
		return new YAMLValue(yamlValueObject);
	}
	
}
