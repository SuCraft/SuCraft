package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;

@Value
@EqualsAndHashCode(callSuper = false)
public class ContextMethodInvocationNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public ContextMethodInvocationNode(RetrievalNode innerNode, String methodName, Method method) {
		super(innerNode);
		this.methodName = methodName;
		this.method = method;
	}
	
	String methodName;
	/**
	 * null when unknown
	 */
	Method method;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (context == null) {
			return Optional.empty();
		}
		try {
			Method methodToInvoke = (method != null) ? method : context.getClass().getMethod(methodName);
			try {
				methodToInvoke.setAccessible(true);
			} catch (@SuppressWarnings("unused") Exception e) {}
			Object newContext = methodToInvoke.invoke(context);
			return innerNode.get(player, newContext, getSetOfPotentiallyRelevantPlayers);
		} catch (@SuppressWarnings("unused") IllegalAccessException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException e) {
			return Optional.empty();
		}
	}
	
	public static ContextMethodInvocationNode parse(String methodName, YAMLNode innerYAMLNode, Optional<Class<?>> knownContextType) throws ParseException {
		Method method = null;
		if (knownContextType.isPresent()) {
			try {
				method = knownContextType.get().getMethod(methodName);
			} catch (@SuppressWarnings("unused") IllegalArgumentException | NoSuchMethodException e) {
				RetrievalParser.logger.warning("Exception while parsing context method invocation node based on method ('" + methodName + "') that does not exist for the known context type ('" + knownContextType.get().getName() + "') (you should cast the context to what you expect before doing this to be sure you are using the method at the right time!): " + innerYAMLNode);
			}
		} else {
			RetrievalParser.logger.warning("No known context type for a context method invocation ('" + methodName + "'): " + innerYAMLNode);
		}
		if (method != null) {
			try {
				method.setAccessible(true);
			} catch (@SuppressWarnings("unused") Exception e) {}
		}
		Optional<Class<?>> knownMethodResultType = Optional.ofNullable(method).map(Method::getReturnType);
		return new ContextMethodInvocationNode(RetrievalParser.instance().parse(innerYAMLNode, knownMethodResultType), methodName, method);
	}
	
	@Override
	public String getFormattedStringName() {
		return "." + methodName;
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
