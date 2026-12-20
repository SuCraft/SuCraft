package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.both_modifying;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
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
public class EachNode extends SingleEncapsulatingRetrievalNode {
	
	public EachNode(RetrievalNode innerNode, Optional<Class<?>> classToCastTo) {
		super(innerNode);
		this.classToCastTo = classToCastTo;
	}
	
	Optional<Class<?>> classToCastTo;
	
	@SuppressWarnings("unchecked")
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		//System.out.println("Getting each for " + player + " of context " + context + " for type " + classToCastTo);
		if (!Collection.class.isInstance(context)) {
			return Optional.empty();
		}
		Collection<?> contextCollection = (Collection<?>) context;
		List<Optional<Object>> innerValues = new ArrayList<>();
		for (Object contextElement : contextCollection) {
			innerValues.add(innerNode.get(player, contextElement, getSetOfPotentiallyRelevantPlayers));
		}
		if (getSetOfPotentiallyRelevantPlayers) {
			return Optional.of(innerValues.stream().filter(Optional::isPresent).map(Optional::get).flatMap(innerValue -> ((Set<Player>) innerValue).stream()).collect(Collectors.toSet()));
		}
		return Optional.of(innerValues.stream().filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList()));
	}
	
	@Override
	public Progress getProgress(Player player) {
		return null;
	}
	
	public static EachNode parse(Optional<String> optionalClassToCastToName, YAMLNode innerYAMLNode) throws ParseException {
		
		Optional<Class<?>> classToCastTo = Optional.empty();
		if (optionalClassToCastToName.isPresent()) {
			String classToCastToName = optionalClassToCastToName.get();
			Set<Class<?>> classToCastToCandidates = MinecraftReflectionUtils.getClassCandidatesForSimpleNameUsingKnownClassLoaders(classToCastToName, MartijnsAchievementsPlugin.instance(), AchievementParser.contextClassShortcutPackages);
			if (classToCastToCandidates.isEmpty()) {
				throw new ParseException("Attempted to parse instanceof node without a valid class (class name '" + classToCastToName + "' was not found): " + innerYAMLNode);
			}
			if (classToCastToCandidates.size() > 2) {
				throw new ParseException("Attempted to parse instanceof node without a valid class (class name '" + classToCastToName + "' was ambiguous (" + classToCastToCandidates.stream().map(Class::getName).collect(Collectors.toList()) + ")): " + innerYAMLNode);
			}
			classToCastTo = Optional.of(classToCastToCandidates.iterator().next());
		}
		
		return new EachNode(RetrievalParser.instance().parse(innerYAMLNode, classToCastTo), classToCastTo);
		
	}
	
	@Override
	public String getFormattedStringName() {
		return "each" + (classToCastTo.isPresent() ? ("(" + classToCastTo.get().getSimpleName() + ")") : "");
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
