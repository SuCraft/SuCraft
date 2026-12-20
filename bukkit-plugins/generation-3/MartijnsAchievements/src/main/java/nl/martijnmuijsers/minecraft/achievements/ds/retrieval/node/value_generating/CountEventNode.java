package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import lombok.EqualsAndHashCode;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementParser;
import nl.martijnmuijsers.minecraft.achievements.achievement.player.PlayerAchievementsManager;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.SingleProgress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.AutomaticPlayerDetection;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.AndNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.BinaryOperatorNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.UseAndIgnoreNode;
import nl.martijnmuijsers.minecraft.achievements.event.EventClassListener;
import nl.martijnmuijsers.minecraft.achievements.event.EveryEventListener;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.minecraft.achievements.stat.RealStat;
import nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc.AdHocStatKey;
import nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc.AdHocStatKey.FromGatheredValuesUpdateType;
import nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc.AdHocStatManager;
import nl.martijnmuijsers.minecraft.achievements.stat.ad_hoc.AdHocValueGatherer;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLMap;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.io.yaml.YAMLValue;
import nl.martijnmuijsers.util.math.LongOrDouble;
import nl.martijnmuijsers.util.minecraft.player.PlayerIdentifier;
import nl.martijnmuijsers.util.minecraft.reflection.MinecraftReflectionUtils;

@Value
@EqualsAndHashCode(callSuper = false)
public class CountEventNode extends RetrievalNode implements EventClassListener, AdHocValueGatherer {
	
	public CountEventNode(Class<?> eventClass, boolean saveCountToDatabase, boolean isSometimesWithoutRelevantPlayer, boolean isSometimesWithMultipleRelevantPlayers, boolean alwaysCheckAllPlayers, Optional<RetrievalNode> eventCondition, Optional<YAMLNode> eventConditionYAMLNode, Optional<RetrievalNode> eventMultiplier, Optional<YAMLNode> eventMultiplierYAMLNode, boolean isForStat) {
		
		this.eventClass = eventClass;
		this.saveCountToDatabase = saveCountToDatabase;
		this.isSometimesWithoutRelevantPlayer = isSometimesWithoutRelevantPlayer;
		this.isSometimesWithMultipleRelevantPlayers = isSometimesWithMultipleRelevantPlayers;
		this.alwaysCheckAllPlayers = alwaysCheckAllPlayers;
		this.eventCondition = eventCondition;
		this.eventConditionYAMLNode = eventConditionYAMLNode;
		this.eventMultiplier = eventMultiplier;
		this.eventMultiplierYAMLNode = eventMultiplierYAMLNode;
		
		if (!isForStat) {
			this.gatheredCounts = new HashMap<>();
			this.adHocStatKey = AdHocStatManager.instance().getKeyForGathererAndRegisterGatherer(this);
			if (saveCountToDatabase) {
				//System.out.println("Count event node for " + eventClass.getName() + " marking...");
				//System.out.println(this.adHocStatKey.getDefinition());
				//System.out.println("... as must be saved");
				this.adHocStatKey.markAsMustBeSaved();
			}
		} else {
			this.gatheredCounts = null;
			this.adHocStatKey = null;
		}
		
		// The following subscriptions are unnecessary since updates to this are called by the EveryEventListener
		/*if (this.eventCondition.isPresent()) {
			this.eventCondition.get().subscribe(this);
		}
		if (this.eventMultiplier.isPresent()) {
			this.eventMultiplier.get().subscribe(this);
		}*/
		
	}
	
	Class<?> eventClass;
	boolean saveCountToDatabase;
	boolean isSometimesWithoutRelevantPlayer, isSometimesWithMultipleRelevantPlayers, alwaysCheckAllPlayers;
	Optional<RetrievalNode> eventCondition;
	Optional<YAMLNode> eventConditionYAMLNode;
	Optional<RetrievalNode> eventMultiplier;
	Optional<YAMLNode> eventMultiplierYAMLNode;
	
	// Only for CountEventNode as part of an achievement (else all null)
	
	transient Map<PlayerIdentifier, LongOrDouble> gatheredCounts;
	transient AdHocStatKey adHocStatKey;
	
	// Only for CountEventNode as part of a stat (else all null)
	
	// Will be set by the Stat later since this CountEventNode is instantiated before the Stat
	@NonFinal@Setter
	transient RealStat stat = null;
	
	public void startListeningToEvents() {
		EveryEventListener.instance().registerListener(eventClass, this);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void eventHappened(Event event) {
		Collection<? extends Player> potentiallyRelevantPlayers = alwaysCheckAllPlayers ? Bukkit.getOnlinePlayers() : eventCondition.isEmpty() ? Bukkit.getOnlinePlayers() : new ArrayList<>((Set<Player>) eventCondition.get().get(null, event, true).orElse(Collections.emptySet()));
		/*if (event instanceof ExpBottleEvent) {
			ExpBottleEvent e = (ExpBottleEvent) event;
			//System.out.println(e.getEntity().getShooter());
			//System.out.println(e.getHitEntity());
			//System.out.println(this.getOwningAchievementString() + " has relevant: " + potentiallyRelevantPlayers);
		}*/
		if (potentiallyRelevantPlayers.isEmpty()) {
			if (!isSometimesWithoutRelevantPlayer) {
				AchievementManager.logger.warning("For event of type '" + event.getClass().getName() + "'" + (event.getClass().equals(eventClass) ? "" : (" -> '" + eventClass.getName() + "'")) + " for achievement " + getOwningAchievementString() + " an event count found no potentially relevant players: this should only happen for events that really do not involve any players (so for event types that sometimes may not involve any players) (set 'is_sometimes_without_relevant_player: true' for an automatic player detection or for an event count to hide this warning)");
			}
		} else if (potentiallyRelevantPlayers.size() > 1) {
			if (!isSometimesWithMultipleRelevantPlayers) {
				AchievementManager.logger.warning("For event of type '" + event.getClass().getName() + "'" + (event.getClass().equals(eventClass) ? "" : (" -> '" + eventClass.getName() + "'")) + " for achievement " + getOwningAchievementString() + " an event count found more than one (" + potentiallyRelevantPlayers.size() + " / " + Bukkit.getOnlinePlayers().size() + ") potentially relevant player: this is slower to check so make sure the relevant player condition for this event type is strict enough (set 'is_sometimes_with_multiple_relevant_players: true' for an automatic player detection or for an event count to hide this warning)");
			}
		}
		/*if (this.getOwningAchievementString().equals("surprise_sunburn")) {
			//System.out.println(((EntityDeathEvent) event).getEntity().getType() + ", relevant: " + potentiallyRelevantPlayers.stream().map(Player::getName).collect(Collectors.toList()));
		}*/
		for (Player player : potentiallyRelevantPlayers) {
			PlayerAchievementsManager.logger.debug(() -> "Achievement " + getOwningAchievementString() + " event count is being updated for " + player.getName());
			boolean conditionFulfilled = eventCondition.isEmpty() ? true : (boolean) (eventCondition.get().get(player, event, false).orElse(false));
			PlayerAchievementsManager.logger.debug(() -> "^ Is event condition fulfilled: " + conditionFulfilled);
			if (conditionFulfilled) {
				LongOrDouble multiplier = eventMultiplier.isEmpty() ? LongOrDouble.ONE : (eventMultiplier.get().get(player, event, false).map(LongOrDouble::fromObject).orElse(LongOrDouble.ONE));
				if (!multiplier.equals(LongOrDouble.ZERO)) {
					
					PlayerIdentifier playerIdentifier = PlayerIdentifier.getByPlayer(player);
					
					if (stat == null) {
						
						LongOrDouble existingCount = gatheredCounts.getOrDefault(playerIdentifier, LongOrDouble.ZERO);
						gatheredCounts.put(playerIdentifier, existingCount.add(multiplier));
						PlayerAchievementsManager.logger.debug(() -> "Achievement " + getOwningAchievementString() + " gathered count for " + player.getName() + " goes += " + multiplier + " (before applying this, the AdHocStatKey value was already " + getValueFromAdHocStatKey(player, false) + ")");
						this.wasUpdated(this, player);
						
					} else {
						
						stat.conditionFulfillingEventHappened(event, player, multiplier);
						
					}
					
				}
			}
		}
	}
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (getSetOfPotentiallyRelevantPlayers) {
			// Should never happen: (if it does, nothing will go wrong, it's just that this method with getSetOfPotentiallyRelevantPlayers = true should only be called FROM this type of node downwards)
			throw new IllegalStateException("Called CountEventNode.get with getSetOfPotentiallyRelevantPlayers = true");
		}
		return getValueFromAdHocStatKey(player, true);
		//return Optional.of(counts.getOrDefault(PlayerIdentifier.getByPlayer(player), 0L));
	}
	
	public Optional<Object> getValueFromAdHocStatKey(Player player, boolean updateFromGatheredValuesFirst) {
		if (updateFromGatheredValuesFirst) {
			adHocStatKey.updateAllValuesFromGatheredValues(Collections.singleton(PlayerIdentifier.getByPlayer(player)));
		}
		return Optional.of(AdHocStatManager.instance().getAdHocStatValuesList(player).getValue(adHocStatKey));//.orElse(adHocStatKey.getDefaultValue());
		//return AdHocStatManager.instance().getAdHocStatValuesList(player).getValue(adHocStatKey);
	}
	
	@Override
	public Progress getProgress(Player player) {
		return SingleProgress.bySingleValue(get(player, null, false).orElse(0L));
		//return SingleProgress.bySingleValue(counts.getOrDefault(PlayerIdentifier.getByPlayer(player), 0L));
	}
	
	@Override
	public AdHocStatKey createKey() {
		return new AdHocStatKey(FromGatheredValuesUpdateType.ADD_MAX, toCondensedString());
	}
	
	@Override
	public Optional<Object> getGatheredValueAndClear(PlayerIdentifier playerIdentifier) {
		return Optional.ofNullable(gatheredCounts.remove(playerIdentifier));
	}
	
	public static RetrievalNode parseUpdate(YAMLNode yamlNode) throws ParseException {
		return new UseAndIgnoreNode(new LiteralNode(true), parseOnce(yamlNode, false));
	}
	
	public static RetrievalNode parseOnce(YAMLNode yamlNode, boolean saveCountToDatabaseByDefault) throws ParseException {
		return BinaryOperatorNode.once(parse(yamlNode, saveCountToDatabaseByDefault, false));
	}
	
	/**
	 * 
	 * @param saveCountToDatabaseByDefault only has effect if isForStat is false
	 */
	public static CountEventNode parse(YAMLNode yamlNode, boolean saveCountToDatabaseByDefault, boolean isForStat) throws ParseException {
		
		if (!(yamlNode instanceof YAMLMap)) {
			throw new ParseException("Attempted to parse count event node from non-map YAML node: " + yamlNode);
		}
		YAMLMap yamlMap = (YAMLMap) yamlNode;
		
		String eventClassName = yamlMap.getOptional("class", YAMLValue.class).flatMap(eventClassNameYAMLValue -> eventClassNameYAMLValue.getOptional(String.class)).orElse(null);
		if (eventClassName == null) {
			throw new ParseException("Attempted to parse count event node without a valid event class name: " + yamlMap);
		}
		
		Set<Class<?>> eventClassCandidates = MinecraftReflectionUtils.getClassCandidatesForSimpleNameUsingKnownClassLoaders(eventClassName, MartijnsAchievementsPlugin.instance(), AchievementParser.eventClassShortcutPackages);
		if (eventClassCandidates.isEmpty()) {
			throw new ParseException("Attempted to parse count event node without a valid event class (class name '" + eventClassName + "' was not found): " + yamlMap);
		}
		if (eventClassCandidates.size() > 2) {
			throw new ParseException("Attempted to parse count event node without a valid event class (class name '" + eventClassName + "' was ambiguous (" + eventClassCandidates.stream().map(Class::getName).collect(Collectors.toList()) + ")): " + yamlMap);
		}
		Class<?> eventClass = eventClassCandidates.iterator().next();
		
		boolean saveCountToDatabase = yamlMap.getOptional("save_to_database", YAMLValue.class).flatMap(nameYAMLValue -> nameYAMLValue.getOptional(Boolean.class)).orElse(saveCountToDatabaseByDefault);
		
		boolean autoCheckPlayer = yamlMap.getOptional("auto_check_player", YAMLValue.class).flatMap(nameYAMLValue -> nameYAMLValue.getOptional(Boolean.class)).orElse(true);
		Optional<AutomaticPlayerDetection> automaticPlayerDetection = Optional.empty();
		Optional<YAMLNode> autoCheckPlayerConditionYAMLNode = Optional.empty();
		if (autoCheckPlayer) {
			automaticPlayerDetection = AchievementParser.instance().getAutomaticPlayerDetection(eventClass);
			if (automaticPlayerDetection.isPresent()) {
				autoCheckPlayerConditionYAMLNode = Optional.ofNullable(automaticPlayerDetection.get().relevantPlayerConditionYAMLNode);
			}
		}
		
		Optional<RetrievalNode> eventCondition = Optional.empty();
		YAMLNode eventConditionYAMLNode = yamlMap.get("event_condition");
		if (eventConditionYAMLNode != null) {
			eventCondition = Optional.of(RetrievalParser.instance().parse(eventConditionYAMLNode, Optional.of(eventClass)));
		}
		if (autoCheckPlayerConditionYAMLNode.isPresent()) {
			RetrievalNode autoCheckPlayerCondition = RetrievalParser.instance().parse(autoCheckPlayerConditionYAMLNode.get(), Optional.of(eventClass));
			if (eventCondition.isPresent()) {
				eventCondition = Optional.of(new AndNode(Arrays.asList(new RetrievalNode[] {eventCondition.get(), autoCheckPlayerCondition})));
			} else {
				eventCondition = Optional.of(autoCheckPlayerCondition);
			}
		}
		
		Optional<RetrievalNode> eventMultiplier = Optional.empty();
		YAMLNode eventMultiplierYAMLNode = yamlMap.get("event_multiplier");
		if (eventMultiplierYAMLNode != null) {
			eventMultiplier = Optional.of(RetrievalParser.instance().parse(eventMultiplierYAMLNode, Optional.of(eventClass)));
		}
		
		boolean isSometimesWithoutRelevantPlayer = yamlMap.getOptional("is_sometimes_without_relevant_player", YAMLValue.class).flatMap(isSometimesYAMLValue -> isSometimesYAMLValue.getOptional(Boolean.class)).orElse(false);
		//System.out.println(eventClass.getName() + " : " + isSometimesWithoutRelevantPlayer);
		if (automaticPlayerDetection.isPresent()) {
			isSometimesWithoutRelevantPlayer |= automaticPlayerDetection.get().isSometimesWithoutRelevantPlayer;
			//System.out.println(eventClass.getName() + " -> " + isSometimesWithoutRelevantPlayer);
		}
		boolean isSometimesWithMultipleRelevantPlayers = yamlMap.getOptional("is_sometimes_with_multiple_relevant_players", YAMLValue.class).flatMap(isSometimesYAMLValue -> isSometimesYAMLValue.getOptional(Boolean.class)).orElse(false);
		if (automaticPlayerDetection.isPresent()) {
			isSometimesWithMultipleRelevantPlayers |= automaticPlayerDetection.get().isSometimesWithMultipleRelevantPlayers;
		}
		boolean alwaysCheckAllPlayers = yamlMap.getOptional("always_check_all_players", YAMLValue.class).flatMap(alwaysCheckAllPlayersYAMLValue -> alwaysCheckAllPlayersYAMLValue.getOptional(Boolean.class)).orElse(false);
		if (automaticPlayerDetection.isPresent()) {
			alwaysCheckAllPlayers |= automaticPlayerDetection.get().alwaysCheckAllPlayers;
		}
		isSometimesWithoutRelevantPlayer |= alwaysCheckAllPlayers;
		isSometimesWithMultipleRelevantPlayers |= alwaysCheckAllPlayers;
		
		/*if (!EventUtils.checkIfEventClassHasHandlerList((Class<? extends Event>) eventClass)) {
			isSometimesWithoutRelevantPlayer = true;
			isSometimesWithMultipleRelevantPlayers = true;
		}*/
		
		CountEventNode countEventNode = new CountEventNode(eventClass, saveCountToDatabase, isSometimesWithoutRelevantPlayer, isSometimesWithMultipleRelevantPlayers, alwaysCheckAllPlayers, eventCondition, Optional.ofNullable(eventConditionYAMLNode), eventMultiplier, Optional.ofNullable(eventMultiplierYAMLNode), isForStat);
		countEventNode.startListeningToEvents();
		return countEventNode;
		
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("count_event " + eventClass.getName() + "\n");
		for (int i = 0; i < tabs + 1; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("/condition\n");
		stringBuilder.append(eventCondition.isPresent() ? eventCondition.get().toFormattedString(tabs + 2) : "<none>");
		for (int i = 0; i < tabs + 1; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("/multiplier\n");
		stringBuilder.append(eventMultiplier.isPresent() ? eventMultiplier.get().toFormattedString(tabs + 2) : "<none>");
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		stringBuilder.append("count_event(" + eventClass.getSimpleName() + "){");
		if (eventCondition.isPresent()) {
			stringBuilder.append("condition="+eventCondition.get().toCondensedString()+",");
		}
		if (eventMultiplier.isPresent()) {
			stringBuilder.append("multiplier="+eventMultiplier.get().toCondensedString()+",");
		}
		stringBuilder.append("}");
		return stringBuilder.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
