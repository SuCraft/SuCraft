package nl.martijnmuijsers.minecraft.achievements.achievement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.AutomaticPlayerDetection;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.CountEventNode;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.minecraft.achievements.main.runnable.ResourcePackInformation;
import nl.martijnmuijsers.minecraft.achievements.stat.RealStat;
import nl.martijnmuijsers.minecraft.achievements.stat.RealStat.StatValueCombineType;
import nl.martijnmuijsers.minecraft.achievements.stat.StatManager;
import nl.martijnmuijsers.minecraft.achievements.stat.minecraft_statistic.MinecraftStatisticCounter;
import nl.martijnmuijsers.minecraft.achievements.stat.minecraft_statistic.StatMinecraftStatistic;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameter;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLList;
import nl.martijnmuijsers.util.io.yaml.YAMLMap;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.io.yaml.YAMLValue;
import nl.martijnmuijsers.util.math.LongOrDouble;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import nl.martijnmuijsers.util.minecraft.reflection.MinecraftReflectionUtils;

public class AchievementParser {
	
	private static AchievementParser instance;
	public static AchievementParser instance() {
		if (instance == null) {
			instance = new AchievementParser();
		}
		return instance;
	}
	
	public static final String[] eventClassShortcutPackages = {
			"nl.martijnmuijsers.minecraft.achievements.event.custom",
			"nl.martijnmuijsers.minecraft.achievements.event.achievement",
			"org.bukkit.event.block",
			"org.bukkit.event.enchantment",
			"org.bukkit.event.entity",
			"org.bukkit.event.hanging",
			"org.bukkit.event.inventory",
			"org.bukkit.event.player",
			"org.bukkit.event.raid",
			"org.bukkit.event.server",
			"org.bukkit.event.vehicle",
			"org.bukkit.event.weather",
			"org.bukkit.event.world",
			"io.papermc.paper.event.block",
			"io.papermc.paper.event.player",
			"nl.martijnmuijsers.minecraft.homes.event",
			"nl.martijnmuijsers.minecraft.votes.event"
	};
	public static final String[] contextClassShortcutPackages = Stream.concat(Arrays.stream(new String[] {
			"java.lang",
			"java.util",
			"org.bukkit",
			"org.bukkit.entity",
			"org.bukkit.advancement",
			"org.bukkit.attribute",
			"org.bukkit.block",
			"org.bukkit.block.data",
			"org.bukkit.block.data.type",
			"org.bukkit.enchantments",
			"org.bukkit.inventory",
			"org.bukkit.inventory.meta",
			"org.bukkit.map",
			"org.bukkit.material",
			"org.bukkit.potion",
			"org.bukkit.projectiles",
			"org.bukkit.util"
	}), Arrays.stream(eventClassShortcutPackages)).collect(Collectors.toList()).toArray(String[]::new);
	
	public static Logger logger;
	
	private AchievementParser() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Achievement parsing");
		logger.info(Logger.initializingText);
	}
	
	private Map<Class<?>, AutomaticPlayerDetection> automaticPlayerDetections = new HashMap<>();
	
	public Optional<AutomaticPlayerDetection> getAutomaticPlayerDetection(Class<?> eventClass) {
		return Optional.ofNullable(automaticPlayerDetections.get(eventClass));
	}
	
	public List<Achievement> parseAchievementsFromFileNode(YAMLNode yamlNode) throws ParseException {
		
		//System.out.println("\n"+yamlNode.toFormattedString());
		
		if (!(yamlNode instanceof YAMLMap)) {
			throw new ParseException("Attempted to parse achievements from non-map YAML file node: " + yamlNode);
		}
		YAMLMap yamlMap = (YAMLMap) yamlNode;
		
		YAMLList automaticPlayerDetectionsYAMLList = yamlMap.get("automatic_player_detections", YAMLList.class);
		if (automaticPlayerDetectionsYAMLList == null) {
			logger.warning("No automatic player detections found in achievement file");
		} else {
			
			for (YAMLNode automaticPlayerDetectionYAMLNode : automaticPlayerDetectionsYAMLList) {
				
				if (!(automaticPlayerDetectionYAMLNode instanceof YAMLMap)) {
					throw new ParseException("Attempted to parse automatic player detection from non-map YAML node: " + automaticPlayerDetectionYAMLNode);
				}
				YAMLMap automaticPlayerDetectionYAMLMap = (YAMLMap) automaticPlayerDetectionYAMLNode;
				
				String eventClassName = automaticPlayerDetectionYAMLMap.getOptional("class", YAMLValue.class).flatMap(eventClassNameYAMLValue -> eventClassNameYAMLValue.getOptional(String.class)).orElse(null);
				if (eventClassName == null) {
					throw new ParseException("Attempted to parse automatic player detection without a valid event class name: " + automaticPlayerDetectionYAMLMap);
				}
				logger.info("Parsing automatic player detection for event '" + eventClassName + "'...");
				Set<Class<?>> eventClassCandidates = MinecraftReflectionUtils.getClassCandidatesForSimpleNameUsingKnownClassLoaders(eventClassName, MartijnsAchievementsPlugin.instance(), eventClassShortcutPackages);
				if (eventClassCandidates.isEmpty()) {
					throw new ParseException("Attempted to parse automatic player detection without a valid event class (class name '" + eventClassName + "' was not found): " + automaticPlayerDetectionYAMLMap);
				}
				if (eventClassCandidates.size() > 2) {
					throw new ParseException("Attempted to parse automatic player detection without a valid event class (class name '" + eventClassName + "' was ambiguous (" + eventClassCandidates.stream().map(Class::getName).collect(Collectors.toList()) + ")): " + automaticPlayerDetectionYAMLMap);
				}
				Class<?> eventClass = eventClassCandidates.iterator().next();
				if (automaticPlayerDetections.containsKey(eventClass)) {
					throw new ParseException("Attempted to parse automatic player detection twice for the same event class ('" + eventClass.getName() + "' " + automaticPlayerDetectionYAMLMap);
				}
				
				boolean isSometimesWithoutRelevantPlayer = automaticPlayerDetectionYAMLMap.getOptional("is_sometimes_without_relevant_player", YAMLValue.class).flatMap(isSometimesYAMLValue -> isSometimesYAMLValue.getOptional(Boolean.class)).orElse(false);
				boolean isSometimesWithMultipleRelevantPlayers = automaticPlayerDetectionYAMLMap.getOptional("is_sometimes_with_multiple_relevant_players", YAMLValue.class).flatMap(isSometimesYAMLValue -> isSometimesYAMLValue.getOptional(Boolean.class)).orElse(false);
				boolean alwaysCheckAllPlayers = automaticPlayerDetectionYAMLMap.getOptional("always_check_all_players", YAMLValue.class).flatMap(alwaysCheckAllPlayersYAMLValue -> alwaysCheckAllPlayersYAMLValue.getOptional(Boolean.class)).orElse(false);
				YAMLNode relevantPlayerConditionYAMLNode = automaticPlayerDetectionYAMLMap.get("relevant_player_condition");
				if (relevantPlayerConditionYAMLNode == null && !alwaysCheckAllPlayers) {
					throw new ParseException("Attempted to parse automatic player detection without a relevant player condition: " + automaticPlayerDetectionYAMLMap);
				}
				
				automaticPlayerDetections.put(eventClass, new AutomaticPlayerDetection(relevantPlayerConditionYAMLNode, isSometimesWithoutRelevantPlayer, isSometimesWithMultipleRelevantPlayers, alwaysCheckAllPlayers));
				
			}
			
		}
		
		YAMLList statsYAMLList = yamlMap.get("stats", YAMLList.class);
		if (statsYAMLList == null) {
			logger.warning("No stats found in achievement file");
		} else {
			
			for (YAMLNode statYAMLNode : statsYAMLList) {
				
				if (!(statYAMLNode instanceof YAMLMap)) {
					throw new ParseException("Attempted to parse stat from non-map YAML node: " + statYAMLNode);
				}
				YAMLMap statYAMLMap = (YAMLMap) statYAMLNode;
				
				String id = statYAMLMap.getOptional("id", YAMLValue.class).flatMap(idYAMLValue -> idYAMLValue.getOptional(String.class)).orElse(null);
				if (id == null) {
					throw new ParseException("Attempted to parse stat without a valid id: " + statYAMLMap);
				}
				
				boolean isDisabled = statYAMLMap.getOptional("disabled", YAMLValue.class).flatMap(nameYAMLValue -> nameYAMLValue.getOptional(Boolean.class)).orElse(false);
				if (isDisabled) {
					logger.info("Skipping disabled stat '" + id + "'");
					continue;
				}
				logger.info("Parsing stat '" + id + "'...");
				
				YAMLNode countEventYAMLNode = statYAMLMap.get("count_event");
				if (countEventYAMLNode == null) {
					throw new ParseException("Attempted to parse stat '" + id + "' without a count_event: " + statYAMLMap);
				}
				CountEventNode countEventNode = null;
				try {
					countEventNode = CountEventNode.parse(countEventYAMLNode, false, true);
				} catch (ParseException e) {
					throw new ParseException("Attempted to parse stat '" + id + "' with an invalid count_event: " + statYAMLMap, e);
				}
				
				Optional<String> valueCombineTypeName = statYAMLMap.getOptional("value_combine_type", YAMLValue.class).flatMap(valueCombineTypeYAMLValue -> valueCombineTypeYAMLValue.getOptional(String.class));
				StatValueCombineType valueCombineType = StatValueCombineType.ADD;
				if (valueCombineTypeName.isPresent()) {
					try {
						valueCombineType = StatValueCombineType.valueOf(valueCombineTypeName.get());
					} catch (@SuppressWarnings("unused") IllegalArgumentException e) {
						RetrievalParser.logger.warning("Could not parse stat value_combine_type '" + valueCombineTypeName.get() + "' (should be one of: " + Arrays.toString(StatValueCombineType.values()) + "): " + statYAMLMap);
					}
				}
				
				List<StatParameter> parameters = new ArrayList<>();
				YAMLList parametersYAMLList = statYAMLMap.get("parameters", YAMLList.class);
				if (parametersYAMLList != null) {
					for (YAMLNode parameterYAMLNode : parametersYAMLList) {
						
						if (!(parameterYAMLNode instanceof YAMLMap)) {
							throw new ParseException("Attempted to parse stat parameter for '" + id + "' from non-map YAML node: " + parameterYAMLNode);
						}
						YAMLMap parameterYAMLMap = (YAMLMap) parameterYAMLNode;
						
						if (!parameterYAMLMap.isOneEntry()) {
							throw new ParseException("Attempted to parse stat parameter for '" + id + "' from YAML map with more than one entry: " + parameterYAMLMap);
						}
						String parameterName = parameterYAMLMap.getFirstEntryKey();
						YAMLNode parameterSettingsYAMLNode = parameterYAMLMap.getFirstEntryValue();
						
						if (!(parameterSettingsYAMLNode instanceof YAMLMap)) {
							throw new ParseException("Attempted to parse stat parameter '" + id + "/" + parameterName + "' settings from non-map YAML node: " + parameterSettingsYAMLNode);
						}
						YAMLMap parameterSettingsYAMLMap = (YAMLMap) parameterSettingsYAMLNode;
						
						YAMLNode getterYAMLNode = parameterSettingsYAMLMap.get("getter");
						if (getterYAMLNode == null) {
							throw new ParseException("Attempted to parse stat parameter '" + id + "/" + parameterName + "' settings without a getter: " + parameterSettingsYAMLMap);
						}
						RetrievalNode getter;
						try {
							getter = RetrievalParser.instance().parse(getterYAMLNode, Optional.of(countEventNode.getEventClass()));
						} catch (ParseException e) {
							throw new ParseException("Attempted to parse stat parameter '" + id + "/" + parameterName + "' with an invalid getter: " + getterYAMLNode, e);
						}
						
						parameters.add(new StatParameter(id, parameterName, getter));
						
					}
				}
				
				Optional<YAMLList> optionalMinecraftStatisticCountersYAMLList = statYAMLMap.getOptional("minecraft_statistic_counters", YAMLList.class);
				List<MinecraftStatisticCounter> minecraftStatisticCounters = new ArrayList<>();
				if (optionalMinecraftStatisticCountersYAMLList.isPresent()) {
					for (YAMLNode minecraftStatisticCounterYAMLNode : optionalMinecraftStatisticCountersYAMLList.get()) {
						
						if (!(minecraftStatisticCounterYAMLNode instanceof YAMLMap)) {
							throw new ParseException("Attempted to parse Minecraft statistic counter for stat '" + id + "' from non-map YAML node: " + minecraftStatisticCounterYAMLNode);
						}
						YAMLMap minecraftStatisticCounterYAMLMap = (YAMLMap) minecraftStatisticCounterYAMLNode;
						
						String statisticType = minecraftStatisticCounterYAMLMap.getOptional("type", YAMLValue.class).flatMap(typeYAMLValue -> typeYAMLValue.getOptional(String.class)).orElse(null);
						if (statisticType == null) {
							throw new ParseException("Attempted to parse Minecraft statistic counter for stat '" + id + "' without a type: " + minecraftStatisticCounterYAMLMap);
						}
						if (!StatMinecraftStatistic.isValidType(statisticType)) {
							throw new ParseException("Attempted to parse Minecraft statistic counter for stat '" + id + "' with an invalid type '" + statisticType + "': " + minecraftStatisticCounterYAMLMap);
						}
						
						logger.debug(() -> "Parsing names for stat '" + id + "' Minecraft counter with YAML value: " + minecraftStatisticCounterYAMLMap.get("names"));
						
						List<String> statisticNames;
						YAMLList givenStatisticNamesYAMLList = minecraftStatisticCounterYAMLMap.get("names", YAMLList.class);
						if (givenStatisticNamesYAMLList != null) {
							statisticNames = new ArrayList<>();
							for (YAMLNode statisticStringYAMLNode : givenStatisticNamesYAMLList) {
								if (!(statisticStringYAMLNode instanceof YAMLValue)) {
									throw new ParseException("Attempted to parse Minecraft statistic counter for stat '" + id + "' with an invalid name '" + statisticType + "." + statisticStringYAMLNode + "': " + minecraftStatisticCounterYAMLMap);
								}
								String statisticName = ((YAMLValue) statisticStringYAMLNode).get(String.class);
								if (statisticName == null || !StatMinecraftStatistic.isValidName(statisticType, statisticName)) {
									throw new ParseException("Attempted to parse Minecraft statistic counter for stat '" + id + "' with an invalid name '" + statisticType + "." + statisticName + "': " + minecraftStatisticCounterYAMLMap);
								}
								statisticNames.add(statisticName);
							}
						} else {
							statisticNames = StatMinecraftStatistic.getNamesForType(statisticType);
						}
						
						Optional<RetrievalNode> statisticCondition = Optional.empty();
						YAMLNode statisticConditionYAMLNode = minecraftStatisticCounterYAMLMap.get("statistic_condition", YAMLNode.class);
						if (statisticConditionYAMLNode != null) {
							statisticCondition = Optional.of(RetrievalParser.instance().parse(statisticConditionYAMLNode, Optional.of(StatMinecraftStatistic.class)));
						}
						
						LongOrDouble multiplier = minecraftStatisticCounterYAMLMap.getOptional("multiplier", YAMLValue.class).flatMap(multiplierYAMLValue -> Optional.ofNullable(LongOrDouble.fromObject(multiplierYAMLValue))).orElse(LongOrDouble.ONE);
						
						List<Pair<StatParameter, RetrievalNode>> statisticParameterGetters = new ArrayList<>();
						for (StatParameter parameter : parameters) {
							YAMLNode statisticParameterGetterYAMLNode = minecraftStatisticCounterYAMLMap.getOptional(parameter.getName(), YAMLMap.class).flatMap(statisticParameterYAMLMap -> statisticParameterYAMLMap.getOptional("getter")).orElse(null);
							if (statisticParameterGetterYAMLNode == null) {
								throw new ParseException("Attempted to parse Minecraft statistic counter for stat '" + id + "' without a parameter getter for parameter '" + parameter.getName() + "': " + minecraftStatisticCounterYAMLMap);
							}
							statisticParameterGetters.add(new Pair<>(parameter, RetrievalParser.instance().parse(statisticParameterGetterYAMLNode, Optional.of(StatMinecraftStatistic.class))));
						}
						
						minecraftStatisticCounters.add(new MinecraftStatisticCounter(statisticType, statisticNames, statisticCondition, multiplier, statisticParameterGetters));
						
					}
				}
				
				StatManager.instance().addParsedStat(new RealStat(id, valueCombineType, countEventNode, parameters, minecraftStatisticCounters));
				
			}
			
		}
		
		List<Achievement> achievements = new ArrayList<>();
		YAMLList achievementsYAMLList = yamlMap.get("achievements", YAMLList.class);
		if (automaticPlayerDetectionsYAMLList == null) {
			logger.warning("No achievements found in achievement file");
		} else {
			
			for (YAMLNode achievementYAMLNode : achievementsYAMLList) {
				/*try {*/
				parse(achievementYAMLNode).ifPresent(achievements::add);
				/*} catch (ParseException e) {
					logger.warning("Parse exception while parsing achievement:");
					e.printStackTrace();
				}*/
			}
			
		}
		
		return achievements;
		
	}
	
	/**
	 * @return the parsed achievement, or an empty Optional if the achievement is disabled
	 * @throws ParseException when something goes wrong during parsing
	 */
	public Optional<Achievement> parse(YAMLNode yamlNode) throws ParseException {
		
		if (!(yamlNode instanceof YAMLMap)) {
			throw new ParseException("Attempted to parse achievement from non-map YAML node: " + yamlNode);
		}
		YAMLMap yamlMap = (YAMLMap) yamlNode;
		
		String id = yamlMap.getOptional("id", YAMLValue.class).flatMap(idYAMLValue -> idYAMLValue.getOptional(String.class)).orElse(null);
		if (id == null) {
			throw new ParseException("Attempted to parse achievement without a valid id: " + yamlMap);
		}
		if (!id.matches("[a-z_]+")) {
			logger.warning("Parsed achievement id that has characters other than lowercase letters and underscores: " + id);
		}
		
		boolean isDisabled = yamlMap.getOptional("disabled", YAMLValue.class).flatMap(nameYAMLValue -> nameYAMLValue.getOptional(Boolean.class)).orElse(false);
		if (isDisabled) {
			logger.info("Skipping disabled achievement '" + id + "'");
			return Optional.empty();
		}
		logger.info("Parsing achievement '" + id + "'...");
		
		String name = yamlMap.getOptional("name", YAMLValue.class).flatMap(nameYAMLValue -> nameYAMLValue.getOptional(String.class)).orElse(null);
		if (name == null) {
			throw new ParseException("Attempted to parse achievement '" + id + "' without a valid name: " + yamlMap);
		}
		
		Optional<String> description = yamlMap.getOptional("description", YAMLValue.class).flatMap(descriptionYAMLValue -> descriptionYAMLValue.getOptional(String.class));
		if (description.isEmpty()) {
			logger.warning("Achievement '" + id + "' has no description");
		}
		
		AchievementDifficulty difficulty;
		Optional<String> difficultyName = yamlMap.getOptional("difficulty", YAMLValue.class).flatMap(difficultyYAMLValue -> difficultyYAMLValue.getOptional(String.class));
		if (difficultyName.isEmpty()) {
			throw new ParseException("Attempted to parse achievement '" + id + "' without a difficulty: " + yamlMap);
		}
		try {
			difficulty = AchievementDifficulty.valueOf(difficultyName.get().toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new ParseException("Attempted to parse achievement '" + id + "' with an invalid difficulty: " + yamlMap, e);
		}
		
		Optional<String> guiInventoryItemDescriptor = yamlMap.getOptional("gui_inventory_item_descriptor", YAMLValue.class).flatMap(descriptorYAMLValue -> descriptorYAMLValue.getOptional(String.class));
		if (guiInventoryItemDescriptor.isEmpty()) {
			logger.warning("Achievement '" + id + "' has no GUI inventory item descriptor");
		}
		Optional<Integer> guiInventoryItemCustomModelData = guiInventoryItemDescriptor.flatMap(descriptor -> Optional.ofNullable(ResourcePackInformation.instance().getCustomModelDataForDescriptor(descriptor)));
		if (guiInventoryItemDescriptor.isPresent() && guiInventoryItemCustomModelData.isEmpty()) {
			logger.warning("Achievement '" + id + "' has an invalid GUI inventory item descriptor '" + guiInventoryItemDescriptor + "'");
		}
		
		AchievementVisibility visibility = AchievementVisibility.VISIBLE;
		Optional<String> visibilityName = yamlMap.getOptional("visibility", YAMLValue.class).flatMap(visibilityYAMLValue -> visibilityYAMLValue.getOptional(String.class));
		if (visibilityName.isPresent()) {
			try {
				visibility = AchievementVisibility.valueOf(visibilityName.get().toUpperCase());
			} catch (Exception e) {
				logger.warning("Exception while getting visibility '" + visibilityName + "': " + yamlMap);
				e.printStackTrace();
			}
		}
		
		YAMLNode conditionYAMLNode = yamlMap.get("condition");
		if (conditionYAMLNode == null) {
			throw new ParseException("Attempted to parse achievement '" + id + "' without a condition: " + yamlMap);
		}
		RetrievalNode condition;
		try {
			condition = RetrievalParser.instance().parse(conditionYAMLNode, Optional.empty());
		} catch (IllegalArgumentException e) {
			throw new ParseException("Attempted to parse achievement '" + id + "' with an invalid condition: " + yamlMap, e);
		}
		
		//TODO read itemstacks from configuration
		Achievement achievement = new Achievement(id, name, description, guiInventoryItemDescriptor, guiInventoryItemCustomModelData, condition, visibility, difficulty, Optional.empty(), Optional.empty());
		PlayerAchievementsManager.logger.debug(() -> "Parsed achievement " + achievement);
		return Optional.of(achievement);
		
	}
	
}
