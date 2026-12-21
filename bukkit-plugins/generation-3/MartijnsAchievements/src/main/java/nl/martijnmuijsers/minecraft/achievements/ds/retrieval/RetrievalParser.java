package nl.martijnmuijsers.minecraft.achievements.ds.retrieval;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.attribute.Attributable;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.both_modifying.EachNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.AttributeValueNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.BlockRelativeNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.BlockStateNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.CastNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.ContextDecorationMethodNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.ContextDecorationMethodNode.ContextDecorationMethodNodeParameters;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.ContextMethodInvocationNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.IsInsideStructureNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.IsInsideStructurePieceNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.IsInsideStructureWithTemplateNameNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.RemoveContextNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.SetContextToPlayerNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying.StaticContextNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.none_modifying.ExplicitProgressNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.none_modifying.MergeProgressValueAndTargetNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.none_modifying.NameProgressNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.none_modifying.RemoveProgressNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.ContextMethodInvocationWithValueParameterNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.CountEventNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.CountStatNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.CustomConditionNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.InstanceOfNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.LiteralNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.ReturnContextNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating.ReturnPlayerNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.AndNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.BinaryOperation;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.BinaryOperatorNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.BinaryOperatorNode.BinaryOperatorNodeValueSide;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.CountNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.FilterTrueNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.NotNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.NullToZeroNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.OrNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.SumNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying.UseAndIgnoreNode;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLMap;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.io.yaml.YAMLValue;
import nl.martijnmuijsers.util.minecraft.log.Logger;
import org.bukkit.util.OldEnum;

public class RetrievalParser {

	private static RetrievalParser instance;
	public static RetrievalParser instance() {
		if (instance == null) {
			instance = new RetrievalParser();
		}
		return instance;
	}

	public static Logger logger;

	private RetrievalParser() {
		logger = new Logger(MartijnsAchievementsPlugin.instance(), "Configuration retrieval node parser");
		logger.info(Logger.initializingText);
	}

	private static final ContextDecorationMethodNodeParameters[] contextDecorationMethods = ContextDecorationMethodNodeParameters.values();

	public RetrievalNode parse(YAMLNode yamlNode, Optional<Class<?>> knownContextType) throws ParseException {

		if (yamlNode instanceof YAMLValue) {

			YAMLValue yamlValue = (YAMLValue) yamlNode;
			Object value = yamlValue.getValue();

			boolean isInteger = value instanceof Byte || value instanceof Short || value instanceof Integer || value instanceof Long;
			boolean isKnownContextInteger = knownContextType.map(type -> Byte.class.isAssignableFrom(type) || type.equals(Byte.TYPE) || Short.class.isAssignableFrom(type) || type.equals(Short.TYPE) || Integer.class.isAssignableFrom(type) || type.equals(Integer.TYPE) || Long.class.isAssignableFrom(type) || type.equals(Long.TYPE)).orElse(false);
			boolean isNumber = value instanceof Float || value instanceof Double || isInteger;
			boolean isKnownContextNumber = knownContextType.map(type -> Float.class.isAssignableFrom(type) || type.equals(Float.TYPE) || Double.class.isAssignableFrom(type) || type.equals(Double.TYPE)).orElse(false) || isKnownContextInteger;
			boolean isBoolean = value instanceof Boolean;
			boolean isKnownContextBoolean = knownContextType.map(type -> Boolean.class.isAssignableFrom(type) || type.equals(Boolean.TYPE)).orElse(false);
			boolean isString = value instanceof String || value instanceof Character;
			boolean isKnownContextString = knownContextType.map(type -> String.class.isAssignableFrom(type) || Character.class.isAssignableFrom(type) || type.equals(Character.TYPE)).orElse(false);
			boolean isKnownContextEnum = knownContextType.map(type -> Enum.class.isAssignableFrom(type)).orElse(false);
			boolean isKnownContextOldEnum = knownContextType.map(type -> OldEnum.class.isAssignableFrom(type)).orElse(false);
			boolean isValidLiteral = isNumber || isBoolean || isString;
			boolean isKnownContextValidLiteral = isKnownContextNumber || isKnownContextBoolean || isKnownContextString || isKnownContextEnum || isKnownContextOldEnum;

			// Try returning a custom condition node
			if (isString && ((String) value).equals("custom_condition")) {
				return new CustomConditionNode();
			}

			// Try returning 'this'
			if (isString && ((String) value).equals("this")) {
				if (knownContextType.isEmpty()) {
					logger.warning("Returning 'this' at a point where the context type is unknown: " + yamlValue);
				}
				return new ReturnContextNode();
			}

			// Try returning equality condition using the known context
			if (knownContextType.isPresent()) {
				if (isString && ((String) value).equals("me") && (knownContextType.get().isAssignableFrom(Player.class) || Player.class.isAssignableFrom(knownContextType.get()))) {
					return BinaryOperatorNode.equalsContext(new ReturnPlayerNode(), BinaryOperatorNodeValueSide.NONE);
				}
				if (isValidLiteral && isKnownContextValidLiteral) {
					return BinaryOperatorNode.equalsContext(new LiteralNode(value), BinaryOperatorNodeValueSide.NONE);
				}
				logger.warning("Attempted to parse equals-context node from YAML value, with a known context type ('" + knownContextType.get().getName() + "'), that is not a valid literal for that context type (if you want to return a literal, you can add '.literal:' to indicate this explicitly): " + yamlValue);
			}

			// Otherwise, return a literal
			if (isValidLiteral) {
				return new LiteralNode(value);
			}
			throw new ParseException("Attempted to parse retrieval from YAML value, without a known context type, that is not a valid literal: " + yamlValue);

		}

		if (yamlNode instanceof YAMLMap) {

			YAMLMap yamlMap = (YAMLMap) yamlNode;

			if (!yamlMap.isOneEntry()) {
				throw new ParseException("Attempted to parse retrieval from YAML map with more than one entry: " + yamlMap);
			}
			String key = yamlMap.getFirstEntryKey();

			// Value-modifying nodes

			for (BinaryOperation binaryOperation : BinaryOperation.values()) {
				if (key.equals(binaryOperation.getOperatorString())) {
					return BinaryOperatorNode.parse(yamlMap.getFirstEntryValue(), knownContextType, binaryOperation);
				}
			}

			if (key.equals("not")) {
				return new NotNode(parse(yamlMap.getFirstEntryValue(), knownContextType));
			}

			if (key.equals("null_to_zero")) {
				return new NullToZeroNode(parse(yamlMap.getFirstEntryValue(), knownContextType));
			}

			if (key.equals("positive")) {
				return BinaryOperatorNode.positive(yamlMap.getFirstEntryValue(), knownContextType, BinaryOperatorNodeValueSide.NONE);
			} else if (key.equals("nonpositive")) {
				return BinaryOperatorNode.nonpositive(yamlMap.getFirstEntryValue(), knownContextType, BinaryOperatorNodeValueSide.NONE);
			} else if (key.equals("negative")) {
				return BinaryOperatorNode.negative(yamlMap.getFirstEntryValue(), knownContextType, BinaryOperatorNodeValueSide.NONE);
			} else if (key.equals("nonnegative")) {
				return BinaryOperatorNode.nonnegative(yamlMap.getFirstEntryValue(), knownContextType, BinaryOperatorNodeValueSide.NONE);
			} else if (key.equals("nonzero")) {
				return BinaryOperatorNode.nonzero(yamlMap.getFirstEntryValue(), knownContextType, BinaryOperatorNodeValueSide.NONE);
			}

			String atLeastKey = "at_least";
			if (key.startsWith(atLeastKey+"(") && key.endsWith(")") && key.length() > atLeastKey.length()+2) {
				String atLeastAmountString = key.substring(atLeastKey.length()+1, key.length()-1).replace("\\.", ".");
				Object atLeastAmount = null;
				try {
					atLeastAmount = Long.parseLong(atLeastAmountString);
				} catch (@SuppressWarnings("unused") NumberFormatException e) {}
				if (atLeastAmount == null) {
					try {
						atLeastAmount = Double.parseDouble(atLeastAmountString);
					} catch (@SuppressWarnings("unused") NumberFormatException e) {}
				}
				if (atLeastAmount == null) {
					throw new ParseException("Attempted to parse at_least node from YAML map with invalid amount ('" + atLeastAmountString + "'): " + yamlMap);
				}
				return new BinaryOperatorNode(RetrievalParser.instance().parse(yamlMap.getFirstEntryValue(), knownContextType), new LiteralNode(atLeastAmount), BinaryOperation.GEQ, BinaryOperatorNodeValueSide.LEFT);
			}

			if (key.equals("and")) {
				return AndNode.parse(yamlMap.getFirstEntryValue(), knownContextType);
			} else if (key.equals("or")) {
				return OrNode.parse(yamlMap.getFirstEntryValue(), knownContextType);
			}

			if (key.equals("sum")) {
				return SumNode.parse(yamlMap.getFirstEntryValue(), knownContextType);
			}

			if (key.equals("filter_true")) {
				return new FilterTrueNode(parse(yamlMap.getFirstEntryValue(), knownContextType));
			}

			if (key.equals("count")) {
				return new CountNode(parse(yamlMap.getFirstEntryValue(), knownContextType));
			} else if (key.equals("count_true")) {
				return new CountNode(new FilterTrueNode(parse(yamlMap.getFirstEntryValue(), knownContextType)));
			}

			if (key.equals("use_and_ignore")) {
				return UseAndIgnoreNode.parse(yamlMap.getFirstEntryValue(), knownContextType);
			}

			// Value-generating nodes

			if (key.equals("count_event")) {
				return CountEventNode.parse(yamlMap.getFirstEntryValue(), true, false);
			} else if (key.equals("once_event")) {
				return CountEventNode.parseOnce(yamlMap.getFirstEntryValue(), false);
			} else if (key.equals("update_at_event")) {
				return CountEventNode.parseUpdate(yamlMap.getFirstEntryValue());
			} else if (key.equals("count_stat")) {
				return CountStatNode.parse(yamlMap.getFirstEntryValue());
			} else if (key.equals("once_stat")) {
				return CountStatNode.parseOnce(yamlMap.getFirstEntryValue());
			} else if (key.equals("update_at_stat")) {
				return CountStatNode.parseUpdate(yamlMap.getFirstEntryValue());
			} else if (key.equals("instanceof")) {
				return InstanceOfNode.parse(yamlMap.getFirstEntryValue());
			}

			if (key.startsWith("$")) {
				if (key.indexOf('(') == -1 || key.indexOf(')') == -1) {
					throw new ParseException("Misformatted parameterized method definition '" + key.substring(1) + "': " + yamlMap);
				}
				String methodName = key.substring(1, key.indexOf('('));
				String parameterTypeName = key.substring(key.indexOf('(')+1, key.indexOf(')')).replace("\\.", ".");
				return ContextMethodInvocationWithValueParameterNode.parse(methodName, parameterTypeName, yamlMap.getFirstEntryValue(), knownContextType);
			}

			// None-modifying nodes

			String nameProgressKey = "name_progress";
			if (key.startsWith(nameProgressKey+"(") && key.endsWith(")") && key.length() > nameProgressKey.length()+2) {
				String progressName = key.substring(nameProgressKey.length()+1, key.length()-1).replace("\\.", ".");
				return new NameProgressNode(RetrievalParser.instance().parse(yamlMap.getFirstEntryValue(), knownContextType), progressName);
			}

			if (key.equals("remove_progress")) {
				return new RemoveProgressNode(RetrievalParser.instance().parse(yamlMap.getFirstEntryValue(), knownContextType));
			}

			if (key.startsWith("explicit_progress")) {
				return ExplicitProgressNode.parse(yamlMap.getFirstEntryValue(), knownContextType);
			} else if (key.startsWith("merge_progress_value_and_target")) {
				return MergeProgressValueAndTargetNode.parse(yamlMap.getFirstEntryValue(), knownContextType);
			}

			// Context-modifying nodes

			String getAttributeValueKey = "getAttributeValue";
			if (key.startsWith(getAttributeValueKey+"(") && key.endsWith(")") && key.length() > getAttributeValueKey.length()+2) {
				warnIfMismatchingContextType("get block state", knownContextType, new Class<?>[] {Attributable.class}, yamlMap);
				String attributeName = key.substring(getAttributeValueKey.length()+1, key.length()-1).replace("\\.", ".");
				return AttributeValueNode.parse(attributeName, yamlMap.getFirstEntryValue());
			}

			String getBlockStateKey = "getState";
			if (key.startsWith(getBlockStateKey+"(") && key.endsWith(")") && key.length() > getBlockStateKey.length()+2) {
				warnIfMismatchingContextType("get block state", knownContextType, new Class<?>[] {Block.class, BlockState.class, BlockData.class}, yamlMap);
				String blockStateName = key.substring(getBlockStateKey.length()+1, key.length()-1).replace("\\.", ".");
				return BlockStateNode.parse(blockStateName, yamlMap.getFirstEntryValue());
			}

			String getBlockRelativeKey = "getRelative";
			if (key.startsWith(getBlockRelativeKey+"(") && key.endsWith(")") && key.length() > getBlockRelativeKey.length()+2) {
				warnIfMismatchingContextType("get block relative", knownContextType, new Class<?>[] {Block.class, BlockState.class}, yamlMap);
				String blockFaceName = key.substring(getBlockRelativeKey.length()+1, key.length()-1).replace("\\.", ".");
				return BlockRelativeNode.parse(blockFaceName, yamlMap.getFirstEntryValue());
			}

			String isInsideStructureKey = "isInsideStructure";
			if (key.startsWith(isInsideStructureKey+"(") && key.endsWith(")") && key.length() > isInsideStructureKey.length()+2) {
				warnIfMismatchingContextType("is inside structure", knownContextType, new Class<?>[] {Entity.class, Location.class, Block.class}, yamlMap);
				String structureTypeName = key.substring(isInsideStructureKey.length()+1, key.length()-1).replace("\\.", ".");
				return IsInsideStructureNode.parse(structureTypeName, yamlMap.getFirstEntryValue());
			}

			String isInsideStructurePieceKey = "isInsideStructurePiece";
			if (key.startsWith(isInsideStructurePieceKey+"(") && key.endsWith(")") && key.length() > isInsideStructurePieceKey.length()+2) {
				warnIfMismatchingContextType("is inside structure piece", knownContextType, new Class<?>[] {Entity.class, Location.class, Block.class}, yamlMap);
				String structurePieceName = key.substring(isInsideStructurePieceKey.length()+1, key.length()-1).replace("\\.", ".");
				return IsInsideStructurePieceNode.parse(structurePieceName, yamlMap.getFirstEntryValue());
			}

			String isInsideStructureWithTemplateNameKey = "isInsideStructureWithTemplateName";
			if (key.startsWith(isInsideStructureWithTemplateNameKey+"(") && key.endsWith(")") && key.length() > isInsideStructureWithTemplateNameKey.length()+2) {
				warnIfMismatchingContextType("is inside structure with template name", knownContextType, new Class<?>[] {Entity.class, Location.class, Block.class}, yamlMap);
				String structureTemplateName = key.substring(isInsideStructureWithTemplateNameKey.length()+1, key.length()-1).replace("\\.", ".");
				return IsInsideStructureWithTemplateNameNode.parse(structureTemplateName, yamlMap.getFirstEntryValue());
			}

			String castKey = "cast";
			if (key.startsWith(castKey+"(") && key.endsWith(")") && key.length() > castKey.length()+2) {
				String classToCastToName = key.substring(castKey.length()+1, key.length()-1).replace("\\.", ".");
				return CastNode.parse(classToCastToName, yamlMap.getFirstEntryValue());
			}
			String eachKey = "each";
			if (key.startsWith(eachKey)) {
				Optional<String> classToCastToName = Optional.empty();
				if (key.startsWith(eachKey+"(") && key.endsWith(")") && key.length() > eachKey.length()+2) {
					classToCastToName = Optional.of(key.substring(eachKey.length()+1, key.length()-1).replace("\\.", "."));
				}
				return EachNode.parse(classToCastToName, yamlMap.getFirstEntryValue());
			}

			if (key.equals("literal")) {
				return new RemoveContextNode(RetrievalParser.instance().parse(yamlMap.getFirstEntryValue(), Optional.empty()));
			} else if (key.equals("me")) {
				return new SetContextToPlayerNode(RetrievalParser.instance().parse(yamlMap.getFirstEntryValue(), Optional.of(Player.class)));
			}

			String staticKey = "static";
			if (key.startsWith(staticKey+"(") && key.endsWith(")") && key.length() > staticKey.length()+2) {
				String staticContextName = key.substring(staticKey.length()+1, key.length()-1).replace("\\.", ".");
				return StaticContextNode.parse(staticContextName, yamlMap.getFirstEntryValue());
			}

			for (ContextDecorationMethodNodeParameters contextDecorationMethodParameters : contextDecorationMethods) {
				if (key.equals(contextDecorationMethodParameters.getName())) {
					if (knownContextType.isPresent() && contextDecorationMethodParameters.getExpectedType().isPresent() && contextDecorationMethodParameters.getExpectedType().get().isAssignableFrom(knownContextType.get())) {
						return ContextDecorationMethodNode.parse(yamlMap, knownContextType, contextDecorationMethodParameters);
					}
				}
			}

			return ContextMethodInvocationNode.parse(key, yamlMap.getFirstEntryValue(), knownContextType);

		}

		throw new ParseException("Attempted to parse retrieval from invalid YAML node type: " + yamlNode);

	}

	public static boolean warnIfMismatchingContextType(String description, Optional<Class<?>> knownContextType, Optional<Class<?>> expectedType, YAMLNode yamlNode) {
		return warnIfMismatchingContextType(description, knownContextType, expectedType.stream().collect(Collectors.toList()).toArray(Class<?>[]::new), yamlNode);
	}

	/**
	 * @return whether a warning was issued
	 */
	public static boolean warnIfMismatchingContextType(String description, Optional<Class<?>> knownContextType, Class<?>[] correctTypes, YAMLNode yamlNode) {
		if (correctTypes.length == 0) {
			return false;
		}
		if (knownContextType.isEmpty()) {
			logger.warning("Parsing a " + description + " node, with no known context type (was expected to be one of '" + Arrays.stream(correctTypes).map(Class::getName).collect(Collectors.toList()) + "' or a subclass thereof): " + yamlNode);
			return true;
		}
		boolean isCorrect = false;
		for (Class<?> correctType : correctTypes) {
			if (correctType.isAssignableFrom(knownContextType.get())) {
				isCorrect = true;
				break;
			}
		}
		if (!isCorrect) {
			logger.warning("Parsing a " + description + " node, with a known context type ('" + knownContextType.get().getName() + "'), that is not the expected '" +  Arrays.stream(correctTypes).map(Class::getName).collect(Collectors.toList()) + "' or a subclass thereof): " + yamlNode);
			return true;
		}
		return false;
	}

}
