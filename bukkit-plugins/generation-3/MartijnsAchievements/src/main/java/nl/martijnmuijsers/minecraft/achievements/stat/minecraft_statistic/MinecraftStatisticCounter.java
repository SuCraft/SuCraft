package nl.martijnmuijsers.minecraft.achievements.stat.minecraft_statistic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.FilledInStatParameterValues;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameter;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameterValue;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.LongOrDouble;

@Value
public class MinecraftStatisticCounter {
	
	String statisticType;
	List<String> statisticNames;
	Optional<RetrievalNode> statisticCondition;
	LongOrDouble multiplier;
	List<Pair<StatParameter, RetrievalNode>> statisticParameterGetters;
	
	public Map<FilledInStatParameterValues, LongOrDouble> getValues(Player player) {
		Map<FilledInStatParameterValues, LongOrDouble> values = new HashMap<>();
		for (String statisticName : statisticNames) {
			StatMinecraftStatistic statistic = new StatMinecraftStatistic(statisticType, statisticName);
			LongOrDouble value = statistic.getValue(player);
			if (value.compareTo(LongOrDouble.ZERO) > 0) {
				if (!multiplier.equals(LongOrDouble.ONE)) {
					value = value.multiply(multiplier);
				}
				if (value.compareTo(LongOrDouble.ZERO) > 0) {
					boolean conditionFulfilled;
					if (statisticCondition.isEmpty()) {
						conditionFulfilled = true;
					} else {
						Optional<Object> conditionValue = statisticCondition.get().get(player, statistic, false);
						//System.out.println("For type " + statisticType + " name " + statisticName + " (subtype " + statistic.getSubtype() + ") condition is " + conditionValue + ":\n" + statisticCondition.get());
						conditionFulfilled = (boolean) conditionValue.orElse(false);
					}
					if (conditionFulfilled) {
						List<Pair<StatParameter, StatParameterValue>> filledInParametersList = new ArrayList<>();
						for (Pair<StatParameter, RetrievalNode> statisticParameterGetterPair : statisticParameterGetters) {
							filledInParametersList.add(new Pair<>(statisticParameterGetterPair.first(), StatParameterValue.fromObject(statisticParameterGetterPair.second().get(player, statistic, false).get()).get()));
						}
						FilledInStatParameterValues filledInParameters = new FilledInStatParameterValues(filledInParametersList);
						LongOrDouble existingValue = Optional.ofNullable(values.get(filledInParameters)).orElse(LongOrDouble.ZERO);
						values.put(filledInParameters, existingValue.add(value));
					}
				}
			}
		}
		return values;
	}
	
}
