package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_generating;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementParser;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.io.yaml.YAMLValue;
import nl.martijnmuijsers.util.minecraft.reflection.MinecraftReflectionUtils;

@Value
@EqualsAndHashCode(callSuper = false)
public class InstanceOfNode extends RetrievalNode {
	
	Class<?> classToCheck;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (getSetOfPotentiallyRelevantPlayers) {
			return Optional.of(Collections.emptySet());
		}
		return Optional.of(classToCheck.isInstance(context));
	}
	
	public static InstanceOfNode parse(YAMLNode yamlNode) throws ParseException {
		
		if (!(yamlNode instanceof YAMLValue)) {
			throw new ParseException("Attempted to parse instanceof node from non-value YAML node: " + yamlNode);
		}
		YAMLValue yamlValue = (YAMLValue) yamlNode;
		
		String classToCheckName = yamlValue.get(String.class);
		if (classToCheckName == null) {
			throw new ParseException("Attempted to parse instanceof node for non-string YAML value: " + yamlValue);
		}
		
		Set<Class<?>> classToCheckCandidates = MinecraftReflectionUtils.getClassCandidatesForSimpleNameUsingKnownClassLoaders(classToCheckName, MartijnsAchievementsPlugin.instance(), AchievementParser.contextClassShortcutPackages);
		if (classToCheckCandidates.isEmpty()) {
			throw new ParseException("Attempted to parse instanceof node without a valid class (class name '" + classToCheckName + "' was not found): " + yamlValue);
		}
		if (classToCheckCandidates.size() > 2) {
			throw new ParseException("Attempted to parse instanceof node without a valid class (class name '" + classToCheckName + "' was ambiguous (" + classToCheckCandidates.stream().map(Class::getName).collect(Collectors.toList()) + ")): " + yamlValue);
		}
		Class<?> classToCheck = classToCheckCandidates.iterator().next();
		
		return new InstanceOfNode(classToCheck);
		
	}
	
	@Override
	public Progress getProgress(Player player) {
		return null;
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (int i = 0; i < tabs; i++) {
			stringBuilder.append("  ");
		}
		stringBuilder.append("instanceof: " + classToCheck);
		stringBuilder.append("\n");
		return stringBuilder.toString();
	}
	
	@Override
	public String toCondensedString() {
		return "instanceof("+classToCheck.getSimpleName()+")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
