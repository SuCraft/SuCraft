package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementParser;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.SingleEncapsulatingRetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.minecraft.reflection.MinecraftReflectionUtils;

@Value
@EqualsAndHashCode(callSuper = false)
public class ContextMethodInvocationWithValueParameterNode extends SingleEncapsulatingRetrievalNode {
	
	public ContextMethodInvocationWithValueParameterNode(RetrievalNode innerNode, String methodName, Class<?> parameterType, Method method) {
		super(innerNode);
		this.methodName = methodName;
		this.parameterType = parameterType;
		this.method = method;
	}
	
	String methodName;
	Class<?> parameterType;
	/**
	 * null when unknown
	 */
	Method method;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		//System.out.println("For player " + player + " invoking " + methodName + " with parameter type " + parameterType + " on context: " + context + " of type " + Optional.ofNullable(context).map(Object::getClass).map(Class::getName).orElse("null"));
		if (context == null) {
			return Optional.empty();
		}
		Optional<Object> innerValue = innerNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
		if (!innerValue.isPresent()) {
			return Optional.empty();
		}
		try {
			Method methodToInvoke = (method != null) ? method : context.getClass().getMethod(methodName, parameterType);
			try {
				methodToInvoke.setAccessible(true);
			} catch (@SuppressWarnings("unused") Exception e) {}
			Object newValue = methodToInvoke.invoke(context, innerValue.get());
			if (getSetOfPotentiallyRelevantPlayers) {
				if (newValue instanceof Player) {
					return Optional.of(Collections.singleton(newValue));
				}
				return Optional.empty();
			}
			return Optional.of(newValue);
		} catch (@SuppressWarnings("unused") IllegalAccessException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException e) {
			return Optional.empty();
		}
	}
	
	@Override
	public Progress getProgress(Player player) {
		return innerNode.getProgress(player);
	}
	
	public static ContextMethodInvocationWithValueParameterNode parse(String methodName, String parameterTypeName, YAMLNode innerYAMLNode, Optional<Class<?>> knownContextType) throws ParseException {
		
		Set<Class<?>> parameterTypeCandidates = MinecraftReflectionUtils.getClassCandidatesForSimpleNameUsingKnownClassLoaders(parameterTypeName, MartijnsAchievementsPlugin.instance(), AchievementParser.contextClassShortcutPackages);
		if (parameterTypeCandidates.isEmpty()) {
			throw new ParseException("Attempted to parse parametrized context method invocation node node without a valid class (class name '" + parameterTypeName + "' was not found): " + innerYAMLNode);
		}
		if (parameterTypeCandidates.size() > 2) {
			throw new ParseException("Attempted to parse parametrized context method invocation node without a valid class (class name '" + parameterTypeName + "' was ambiguous (" + parameterTypeCandidates.stream().map(Class::getName).collect(Collectors.toList()) + ")): " + innerYAMLNode);
		}
		Class<?> parameterType = parameterTypeCandidates.iterator().next();
		
		Method method = null;
		if (knownContextType.isPresent()) {
			try {
				method = knownContextType.get().getMethod(methodName, parameterType);
			} catch (@SuppressWarnings("unused") IllegalArgumentException | NoSuchMethodException e) {
				RetrievalParser.logger.warning("Exception while parsing parametrized context method invocation node based on method ('" + methodName + "(" + parameterType.getName() + ")') that does not exist for the known context type ('" + knownContextType.get().getName() + "') (you should cast the context to what you expect before doing this to be sure you are using the method at the right time!): " + innerYAMLNode);
			}
		} else {
			RetrievalParser.logger.warning("No known context type for a parametrized context method invocation ('" + methodName + "(" + parameterType.getName() + ")'): " + innerYAMLNode);
		}
		if (method != null) {
			try {
				method.setAccessible(true);
			} catch (@SuppressWarnings("unused") Exception e) {}
		}
		
		return new ContextMethodInvocationWithValueParameterNode(RetrievalParser.instance().parse(innerYAMLNode, Optional.empty()), methodName, parameterType, method);
		
	}
	
	@Override
	public String getFormattedStringName() {
		return ".$" + methodName + "(" + parameterType.getName() + ")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
