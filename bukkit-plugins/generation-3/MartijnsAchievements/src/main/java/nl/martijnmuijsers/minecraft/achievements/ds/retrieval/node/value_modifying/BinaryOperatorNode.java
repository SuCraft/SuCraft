package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Streams;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.SingleProgress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.LiteralNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.ReturnContextNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLMap;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.io.yaml.YAMLValue;
import nl.martijnmuijsers.util.math.LongOrDouble;

@Value
@EqualsAndHashCode(callSuper = false)
public class BinaryOperatorNode extends RetrievalNode {
	
	public BinaryOperatorNode(RetrievalNode leftHandSide, RetrievalNode rightHandSide, BinaryOperation binaryOperation, BinaryOperatorNodeValueSide valueSide) {
		this.leftHandSide = leftHandSide;
		this.rightHandSide = rightHandSide;
		this.binaryOperation = binaryOperation;
		this.valueSide = valueSide;
		this.leftHandSide.subscribe(this);
		this.rightHandSide.subscribe(this);
	}
	
	RetrievalNode leftHandSide, rightHandSide;
	BinaryOperation binaryOperation;
	BinaryOperatorNodeValueSide valueSide;
	
	@SuppressWarnings("unchecked")
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		Optional<Object> leftHandSideValue = leftHandSide.get(player, context, getSetOfPotentiallyRelevantPlayers);
		Optional<Object> rightHandSideValue = rightHandSide.get(player, context, getSetOfPotentiallyRelevantPlayers);
		/*if (binaryOperation == BinaryOperation.SALDO) {
			//System.out.println("Getting with lhs " + leftHandSideValue + " and rhs " + rightHandSideValue);
		}*/
		if (getSetOfPotentiallyRelevantPlayers) {
			Set<Player> potentiallyRelevantPlayersFromBothSides = Streams.concat(((Set<Player>) leftHandSideValue.orElse(Collections.emptySet())).stream(), ((Set<Player>) rightHandSideValue.orElse(Collections.emptySet())).stream()).collect(Collectors.toSet());
			//System.out.println("Returning " + potentiallyRelevantPlayersFromBothSides + " (" + leftHandSide.getClass().getSimpleName() + " , " + rightHandSide.getClass().getSimpleName() + ")");
			return Optional.of(potentiallyRelevantPlayersFromBothSides);
		}
		/*if (!leftHandSideValue.isPresent() || !rightHandSideValue.isPresent()) {
			return Optional.empty();
		}*/
		return Optional.ofNullable(binaryOperation.apply(leftHandSideValue, rightHandSideValue));
	}
	
	@Override
	public @Nullable Progress getProgress(Player player) {
		if (valueSide == BinaryOperatorNodeValueSide.NONE) {
			//System.out.println("For binary none");
			/*if (binaryOperation == BinaryOperation.SALDO) {
				//System.out.println("Getting for progress:");
			}*/
			Optional<Object> optionalValue = get(player, null, false);
			/*//System.out.println("-> For binary none got " + optionalValue);
			if (optionalValue.isEmpty()) {
				return null;
			}
			Object value = optionalValue.get();*/
			Object value = optionalValue.orElse(false);
			/*if (binaryOperation == BinaryOperation.SALDO) {
				//System.out.println("Value is " + optionalValue + " (" + value + ") so returning that");
			}*/
			if (value instanceof Boolean) {
				return SingleProgress.withoutName(((boolean) value) ? LongOrDouble.ONE : LongOrDouble.ZERO, LongOrDouble.ONE);
			}
			return SingleProgress.bySingleValue(value);
		}
		Progress leftHandSideProgress = leftHandSide.getProgress(player);
		Progress rightHandSideProgress = rightHandSide.getProgress(player);
		/*if (this.getOwningAchievement().map(ach -> ach.getId().contains("prex_crazy_miner")).orElse(false)) {
			//System.out.println("Progress for binary operator: based on " + leftHandSideProgress + " and " + rightHandSideProgress);
		}*/
		if (leftHandSideProgress == null || rightHandSideProgress == null) {
			return null;
		}
		if (valueSide == BinaryOperatorNodeValueSide.LEFT) {
			return leftHandSideProgress.mergeAsValue(rightHandSideProgress);
		}
		return rightHandSideProgress.mergeAsValue(leftHandSideProgress);
	}
	
	public static BinaryOperatorNode parse(YAMLNode yamlNode, Optional<Class<?>> knownContextType, BinaryOperation binaryOperation) throws ParseException {
		
		if (!(yamlNode instanceof YAMLMap)) {
			throw new ParseException("Attempted to parse binary operator node '" + binaryOperation.getOperatorString() + "' from non-map YAML node: " + yamlNode);
		}
		YAMLMap yamlMap = (YAMLMap) yamlNode;
		
		YAMLNode leftHandSideYAMLNode = yamlMap.get("lhs");
		if (leftHandSideYAMLNode == null) {
			throw new ParseException("Attempted to parse binary operator node '" + binaryOperation.getOperatorString() + "' without a left-hand side: " + yamlMap);
		}
		
		YAMLNode rightHandSideYAMLNode = yamlMap.get("rhs");
		if (rightHandSideYAMLNode == null) {
			throw new ParseException("Attempted to parse binary operator node '" + binaryOperation.getOperatorString() + "' without a right-hand side: " + yamlMap);
		}
		
		Optional<String> valueSideName = yamlMap.getOptional("value_side", YAMLValue.class).flatMap(valueSideYAMLValue -> valueSideYAMLValue.getOptional(String.class));
		BinaryOperatorNodeValueSide valueSide = binaryOperation.getDefaultValueSide();
		if (valueSideName.isPresent()) {
			try {
				valueSide = BinaryOperatorNodeValueSide.valueOf(valueSideName.get());
			} catch (@SuppressWarnings("unused") Exception e) {
				RetrievalParser.logger.warning("Could not parse binary operator node value side '" + valueSideName.get() + "' (should be one of: " + Arrays.toString(BinaryOperatorNodeValueSide.values()) + "): " + yamlMap);
			}
		}
		
		return new BinaryOperatorNode(RetrievalParser.instance().parse(leftHandSideYAMLNode, knownContextType), RetrievalParser.instance().parse(rightHandSideYAMLNode, knownContextType), binaryOperation, valueSide);
		
	}
	
	public static BinaryOperatorNode equals(RetrievalNode leftHandSide, RetrievalNode rightHandSide, BinaryOperatorNodeValueSide valueSide) {
		return new BinaryOperatorNode(leftHandSide, rightHandSide, BinaryOperation.EQ, valueSide);
	}
	
	public static BinaryOperatorNode equalsContext(RetrievalNode rightHandSide, BinaryOperatorNodeValueSide valueSide) {
		return equals(new ReturnContextNode(), rightHandSide, valueSide);
	}
	
	public static BinaryOperatorNode once(RetrievalNode leftHandSide) {
		return compareToZero(leftHandSide, BinaryOperation.GT, BinaryOperatorNodeValueSide.NONE);
	}
	
	public static BinaryOperatorNode compareToZero(RetrievalNode leftHandSide, BinaryOperation binaryOperation, BinaryOperatorNodeValueSide valueSide) {
		return new BinaryOperatorNode(leftHandSide, new LiteralNode(0), binaryOperation, valueSide);
	}
	
	public static BinaryOperatorNode compareToZero(YAMLNode yamlNode, Optional<Class<?>> knownContextType, BinaryOperation binaryOperation, BinaryOperatorNodeValueSide valueSide) throws ParseException {
		return compareToZero(RetrievalParser.instance().parse(yamlNode, knownContextType), binaryOperation, valueSide);
	}
	
	public static BinaryOperatorNode positive(YAMLNode yamlNode, Optional<Class<?>> knownContextType, BinaryOperatorNodeValueSide valueSide) throws ParseException {
		return compareToZero(yamlNode, knownContextType, BinaryOperation.GT, valueSide);
	}
	
	public static BinaryOperatorNode nonpositive(YAMLNode yamlNode, Optional<Class<?>> knownContextType, BinaryOperatorNodeValueSide valueSide) throws ParseException {
		return compareToZero(yamlNode, knownContextType, BinaryOperation.LEQ, valueSide);
	}
	
	public static BinaryOperatorNode negative(YAMLNode yamlNode, Optional<Class<?>> knownContextType, BinaryOperatorNodeValueSide valueSide) throws ParseException {
		return compareToZero(yamlNode, knownContextType, BinaryOperation.LT, valueSide);
	}
	
	public static BinaryOperatorNode nonnegative(YAMLNode yamlNode, Optional<Class<?>> knownContextType, BinaryOperatorNodeValueSide valueSide) throws ParseException {
		return compareToZero(yamlNode, knownContextType, BinaryOperation.GEQ, valueSide);
	}
	
	public static BinaryOperatorNode nonzero(YAMLNode yamlNode, Optional<Class<?>> knownContextType, BinaryOperatorNodeValueSide valueSide) throws ParseException {
		return compareToZero(yamlNode, knownContextType, BinaryOperation.NEQ, valueSide);
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append(binaryOperation.getOperatorString() + "\n");
		for (int i = 0; i < tabs + 1; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("/lhs\n");
		stringBuilder.append(leftHandSide.toFormattedString(tabs + 2));
		for (int i = 0; i < tabs + 1; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("/rhs\n");
		stringBuilder.append(rightHandSide.toFormattedString(tabs + 2));
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		StringBuilder stringBuilder = new StringBuilder("");
		stringBuilder.append(binaryOperation.getOperatorString()+"{");
		stringBuilder.append("lhs="+leftHandSide.toCondensedString()+",");
		stringBuilder.append("rhs="+rightHandSide.toCondensedString()+",");
		stringBuilder.append("value_side="+valueSide.name()+",");
		stringBuilder.append("}");
		return stringBuilder.toString();
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
	public static enum BinaryOperatorNodeValueSide {
		
		LEFT,
		RIGHT,
		NONE;
		
	}
	
}
