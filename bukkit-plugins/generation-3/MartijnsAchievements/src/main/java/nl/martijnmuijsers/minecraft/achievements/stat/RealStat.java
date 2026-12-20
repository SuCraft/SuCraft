package nl.martijnmuijsers.minecraft.achievements.stat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.CountEventNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.ReductionNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.SumNode;
import nl.martijnmuijsers.minecraft.achievements.stat.minecraft_statistic.MinecraftStatisticCounter;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.FilledInStatParameterValues;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameter;
import nl.martijnmuijsers.minecraft.achievements.stat.parameter.StatParameterValue;
import nl.martijnmuijsers.util.collection.Pair;
import nl.martijnmuijsers.util.math.LongOrDouble;

@Value
@EqualsAndHashCode(callSuper = true)
public class RealStat extends Stat {
	
	@FieldDefaults(level = AccessLevel.PUBLIC, makeFinal = true)
	@RequiredArgsConstructor
	public static enum StatValueCombineType {
		
		ADD(LongOrDouble::add, LongOrDouble.ZERO, SumNode::new);
		
		StatValueCombineType(BiFunction<LongOrDouble, LongOrDouble, LongOrDouble> combineFunction, LongOrDouble defaultValue, Function<List<RetrievalNode>, ReductionNode> createReductionNodeFunction) {
			this((value1, value2) -> combineFunction.apply(value1.orElse(defaultValue), value2.orElse(defaultValue)), createReductionNodeFunction);
		}
		
		BiFunction<Optional<LongOrDouble>, Optional<LongOrDouble>, LongOrDouble> combineFunction;
		Function<List<RetrievalNode>, ReductionNode> createReductionNodeFunction;
		
	}
	
	public RealStat(String id, StatValueCombineType valueCombineType, CountEventNode countEventNode, List<StatParameter> parameters, List<MinecraftStatisticCounter> minecraftStatisticCounters) {
		super(id, parameters);
		this.valueCombineType = valueCombineType;
		this.countEventNode = countEventNode;
		this.minecraftStatisticCounters = minecraftStatisticCounters;
		this.countEventNode.setStat(this);
		this.defaultValue = this.valueCombineType.combineFunction.apply(Optional.empty(), Optional.empty());
	}
	
	transient StatValueCombineType valueCombineType;
	transient CountEventNode countEventNode;
	transient List<MinecraftStatisticCounter> minecraftStatisticCounters;
	transient LongOrDouble defaultValue;
	
	public void conditionFulfillingEventHappened(Event event, Player player, LongOrDouble multiplier) {
		List<Pair<StatParameter, StatParameterValue>> filledInStatParameters = new ArrayList<>();
		for (StatParameter parameter : getParameters()) {
			Optional<Object> value = parameter.getGetter().get(player, event, false);
			if (value.isPresent()) {
				Optional<StatParameterValue> optionalParameterValue = StatParameterValue.fromObject(value.get());
				// We will throw an exception with clear exception message if the value is not translateable: this is a big problem
				if (!optionalParameterValue.isPresent()) {
					throw new IllegalArgumentException("Tried to translate a value to a parameter value, but the value is untranslateable: '" + value.get() + "' of type '" + value.get().getClass().getName() + "': are you sure the stat count_event event_condition is strict enough? You should make it stricter so that if the condition is fulfilled, all stat parameters are present and translateable!");
				}
				filledInStatParameters.add(new Pair<>(parameter, optionalParameterValue.get()));
			}
		}
		StatManager.instance().getStatValuesList(player).updateValue(this, new FilledInStatParameterValues(filledInStatParameters), multiplier);//TODO .add for this stat for filledInStatParameters the value multiplier
	}
	
}
