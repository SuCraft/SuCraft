package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.context_modifying;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import nl.martijnmuijsers.minecraft.achievements.achievement.AchievementParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.main.MartijnsAchievementsPlugin;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.minecraft.reflection.MinecraftReflectionUtils;

@Value
@EqualsAndHashCode(callSuper = false)
public class CastNode extends ContextModifyingSingleEncapsulatingRetrievalNode {
	
	public CastNode(RetrievalNode innerNode, Class<?> classToCastTo) {
		super(innerNode);
		this.classToCastTo = classToCastTo;
	}
	
	Class<?> classToCastTo;
	
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		if (context == null) {
			return Optional.empty();
		}
		if (!classToCastTo.isInstance(context)) {
			return Optional.empty();
		}
		return innerNode.get(player, context, getSetOfPotentiallyRelevantPlayers);
	}
	
	public static CastNode parse(String classToCastToName, YAMLNode innerYAMLNode) throws ParseException {
		
		Set<Class<?>> classToCastToCandidates = MinecraftReflectionUtils.getClassCandidatesForSimpleNameUsingKnownClassLoaders(classToCastToName, MartijnsAchievementsPlugin.instance(), AchievementParser.contextClassShortcutPackages);
		if (classToCastToCandidates.isEmpty()) {
			throw new ParseException("Attempted to parse instanceof node without a valid class (class name '" + classToCastToName + "' was not found): " + innerYAMLNode);
		}
		if (classToCastToCandidates.size() > 2) {
			throw new ParseException("Attempted to parse instanceof node without a valid class (class name '" + classToCastToName + "' was ambiguous (" + classToCastToCandidates.stream().map(Class::getName).collect(Collectors.toList()) + ")): " + innerYAMLNode);
		}
		Class<?> classToCastTo = classToCastToCandidates.iterator().next();
		
		return new CastNode(RetrievalParser.instance().parse(innerYAMLNode, Optional.of(classToCastTo)), classToCastTo);
		
	}
	
	@Override
	public String getFormattedStringName() {
		return "cast(" + classToCastTo.getSimpleName() + ")";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
