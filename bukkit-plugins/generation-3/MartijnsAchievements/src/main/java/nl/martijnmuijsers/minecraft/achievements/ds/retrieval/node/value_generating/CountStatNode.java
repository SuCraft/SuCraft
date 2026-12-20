package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.SingleProgress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.BinaryOperatorNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.UseAndIgnoreNode;
import nl.martijnmuijsers.minecraft.achievements.stat.RealStat;
import nl.martijnmuijsers.minecraft.achievements.stat.Stat;
import nl.martijnmuijsers.minecraft.achievements.stat.StatListener;
import nl.martijnmuijsers.minecraft.achievements.stat.StatManager;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.FilledInStatParameterValues;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameter;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameterValue;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLMap;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.io.yaml.YAMLValue;

@Value
@EqualsAndHashCode(callSuper = false)
public class CountStatNode extends RetrievalNode implements StatListener {
	
	public CountStatNode(RealStat stat, FilledInStatParameterValues requiredParameterValues) {
		this.stat = stat;
		this.requiredParameterValues = requiredParameterValues;
		this.stat.subscribe(this);
		// The following subscriptions are unnecessary since updates to this are called by the EveryEventListener
		/*if (this.eventCondition.isPresent()) {
			this.eventCondition.get().subscribe(this);
		}
		if (this.eventMultiplier.isPresent()) {
			this.eventMultiplier.get().subscribe(this);
		}*/
	}
	
	RealStat stat;
	FilledInStatParameterValues requiredParameterValues;
	
	@Override
	public void statWasChanged(@SuppressWarnings("hiding") Stat stat, Player player) {
		this.wasUpdated(this, player);
	}
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (getSetOfPotentiallyRelevantPlayers) {
			// Should never happen (if it does, nothing will go wrong, it's just that it shouldn't happen because this node shouldn't exist below a CountEventNode)
			throw new IllegalStateException("Called CountStatNode.get with getSetOfPotentiallyRelevantPlayers = true");
		}
		return getValueFromStat(player);
	}
	
	public Optional<Object> getValueFromStat(Player player) {
		//System.out.println("Getting count stat node (for achievement '" + getOwningAchievementString() + "') for stat '" + stat.getId() + "' value with required parameters: " + requiredParameterValues);
		return Optional.of(StatManager.instance().getStatValuesList(player).getValue(stat, requiredParameterValues).orElse(stat.getDefaultValue()));
		//return StatManager.instance().getStatValuesList(player).getValue(stat, requiredParameterValues).map(Function.identity());
	}
	
	@Override
	public Progress getProgress(Player player) {
		return SingleProgress.bySingleValue(get(player, null, false).orElse(0L));
	}
	
	public static RetrievalNode parseUpdate(YAMLNode yamlNode) throws ParseException {
		return new UseAndIgnoreNode(new LiteralNode(true), parseOnce(yamlNode));
	}
	
	public static RetrievalNode parseOnce(YAMLNode yamlNode) throws ParseException {
		return BinaryOperatorNode.once(parse(yamlNode));
	}
	
	public static RetrievalNode parse(YAMLNode yamlNode) throws ParseException {
		
		if (!(yamlNode instanceof YAMLMap)) {
			throw new ParseException("Attempted to parse count stat node from non-map YAML node: " + yamlNode);
		}
		YAMLMap yamlMap = (YAMLMap) yamlNode;
		
		String statIdKey = "stat";
		String statId = yamlMap.getOptional(statIdKey, YAMLValue.class).flatMap(statIdYAMLValue -> statIdYAMLValue.getOptional(String.class)).orElse(null);
		if (statId == null) {
			throw new ParseException("Attempted to parse count stat node without a valid stat id: " + yamlMap);
		}
		Optional<Stat> optionalStat = StatManager.instance().getStatById(statId);
		if (!optionalStat.isPresent()) {
			throw new ParseException("Attempted to parse count stat node with an invalid stat '" + statId + "': " + yamlMap);
		}
		Stat possiblyFakeStat = optionalStat.get();
		if (!(possiblyFakeStat instanceof RealStat)) {
			throw new ParseException("Attempted to parse count stat node with a stat '" + statId + "' that doesn't appear in the configuration: " + yamlMap);
		}
		RealStat stat = (RealStat) possiblyFakeStat;
		
		/*
		List<Pair<StatParameter, StatParameterValue>> requiredStatParameters = new ArrayList<>();
		for (String parameterName : yamlMap.keySet()) {
			if (!parameterName.equals(statIdKey)) {
				Optional<StatParameter> optionalParameter = stat.getParameterByName(parameterName);
				if (!optionalParameter.isPresent()) {
					throw new ParseException("Attempted to parse count stat '" + statId + "' node with an invalid parameter '" + parameterName + "': " + yamlMap);
				}
				StatParameter parameter = optionalParameter.get();
				if (!parameter.isReal()) {
					throw new ParseException("Attempted to parse count stat '" + statId + "' node with a parameter '" + parameterName + "' that doesn't appear in the configuration: " + yamlMap);
				}
				Optional<StatParameterValue> optionalParameterValue = StatParameterValue.fromObject(yamlMap.get(parameterName));
				if (!optionalParameterValue.isPresent()) {
					throw new ParseException("Attempted to parse count stat '" + statId + "' node with a parameter '" + parameterName + "' for which the given value '" + yamlMap.get(parameterName) + "' of type '" + yamlMap.get(parameterName).getClass().getName() + "' is invalid: " + yamlMap);
				}
				requiredStatParameters.add(new Pair<>(parameter, optionalParameterValue.get()));
			}
		}
		
		return new CountStatNode(stat, new FilledInStatParameterValues(requiredStatParameters));
		*/
		
		boolean containsValueMultiples = false;
		List<Pair<StatParameter, List<StatParameterValue>>> requiredStatParameters = new ArrayList<>();
		for (String parameterName : yamlMap.keySet()) {
			if (!parameterName.equals(statIdKey)) {
				Optional<StatParameter> optionalParameter = stat.getParameterByName(parameterName);
				if (!optionalParameter.isPresent()) {
					throw new ParseException("Attempted to parse count stat '" + statId + "' node with an invalid parameter '" + parameterName + "': " + yamlMap);
				}
				StatParameter parameter = optionalParameter.get();
				if (!parameter.isReal()) {
					throw new ParseException("Attempted to parse count stat '" + statId + "' node with a parameter '" + parameterName + "' that doesn't appear in the configuration: " + yamlMap);
				}
				Optional<List<StatParameterValue>> optionalParameterValues = StatParameterValue.maybeMultipleFromObject(yamlMap.get(parameterName));
				if (!optionalParameterValues.isPresent()) {
					throw new ParseException("Attempted to parse count stat '" + statId + "' node with a parameter '" + parameterName + "' for which the given value(s) '" + yamlMap.get(parameterName) + "' of type '" + yamlMap.get(parameterName).getClass().getName() + "' is invalid: " + yamlMap);
				}
				if (optionalParameterValues.get().isEmpty()) {
					throw new ParseException("Attempted to parse count stat '" + statId + "' node with a parameter '" + parameterName + "' for which the given value(s) '" + yamlMap.get(parameterName) + "' of type '" + yamlMap.get(parameterName).getClass().getName() + "' appear to be an empty list: " + yamlMap);
				}
				if (optionalParameterValues.get().size() > 1) {
					containsValueMultiples = true;
				}
				requiredStatParameters.add(new Pair<>(parameter, optionalParameterValues.get()));
			}
		}
		
		if (containsValueMultiples) {
			List<RetrievalNode> countStatNodes = new ArrayList<>();
			int[] valuesIs = new int[requiredStatParameters.size()];
			while (true) {
				List<Pair<StatParameter, StatParameterValue>> requiredStatParametersForThisCountStatNode = new ArrayList<>(requiredStatParameters.size());
				for (int i = 0; i < requiredStatParameters.size(); i++) {
					int finalI = i;
					requiredStatParametersForThisCountStatNode.add(requiredStatParameters.get(i).applySecond(multipleValues -> multipleValues.get(valuesIs[finalI])));
				}
				countStatNodes.add(new CountStatNode(stat, new FilledInStatParameterValues(requiredStatParametersForThisCountStatNode)));
				int parameterIToIncrement = requiredStatParameters.size() - 1;
				while (parameterIToIncrement >= 0) {
					valuesIs[parameterIToIncrement]++;
					if (valuesIs[parameterIToIncrement] == requiredStatParameters.get(parameterIToIncrement).second().size()) {
						valuesIs[parameterIToIncrement] = 0;
						parameterIToIncrement--;
					} else {
						break;
					}
				}
				if (parameterIToIncrement < 0) {
					break;
				}
			}
			return stat.getValueCombineType().createReductionNodeFunction.apply(countStatNodes);
		}
		return new CountStatNode(stat, new FilledInStatParameterValues(requiredStatParameters.stream().map(Pair.mapSecond(values -> values.get(0))).collect(Collectors.toList())));
		
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("count_stat " + stat.getId() + "\n");
		for (Pair<StatParameter, StatParameterValue> requiredParameterValue : requiredParameterValues.getList()) {
			for (int i = 0; i < tabs + 1; i++) {
				stringBuilder.append("  ");
			}
			stringBuilder.append(requiredParameterValue.first().getName() + ": " + requiredParameterValue.second());
			stringBuilder.append("\n");
		}
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		stringBuilder.append("count_stat(" + stat.getId() + "){");
		for (Pair<StatParameter, StatParameterValue> requiredParameterValue : requiredParameterValues.getList()) {
			stringBuilder.append(requiredParameterValue.first().getName()+"="+requiredParameterValue.second());
		}
		stringBuilder.append("}");
		return stringBuilder.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
