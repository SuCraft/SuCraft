package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.entity.Player;

import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.RetrievalParser;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.MultiEncapsulatingRetrievalNode;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLList;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;

@NonFinal@Value
@EqualsAndHashCode(callSuper = false)
public abstract class ReductionNode extends MultiEncapsulatingRetrievalNode {
	
	public ReductionNode(List<RetrievalNode> innerNodes) {
		super(innerNodes);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Optional<Object> get(Player player, Object context, boolean getSetOfPotentiallyRelevantPlayers) {
		Stream<Optional<Object>> innerValueStream = innerNodes.stream().map(innerNode -> innerNode.get(player, context, getSetOfPotentiallyRelevantPlayers));
		if (getSetOfPotentiallyRelevantPlayers) {
			return Optional.of(innerValueStream.filter(Optional::isPresent).flatMap(innerValue -> ((Set<Player>) innerValue.get()).stream()).collect(Collectors.toSet()));
		}
		return reduce(innerValueStream);
	}
	
	@Override
	public Progress getProgress(Player player) {
		return reduceProgress(innerNodes.stream().map(innerNode -> innerNode.getProgress(player)));
	}
	
	public abstract Optional<Object> reduce(Stream<Optional<Object>> innerValueStream);
	
	/**
	 * @param innerProgresses some of the contained progresses in this stream may be null
	 */
	public abstract Progress reduceProgress(Stream<Progress> innerProgresses);
	
	public static <T extends ReductionNode> T parse(YAMLNode yamlNode, Optional<Class<?>> knownContextType, Function<List<RetrievalNode>, ? extends T> constructor) throws ParseException {
		
		if (!(yamlNode instanceof YAMLList)) {
			throw new ParseException("Attempted to parse reduction node from non-list YAML node: " + yamlNode);
		}
		YAMLList yamlList = (YAMLList) yamlNode;
		
		if (yamlList.size() == 0) {
			throw new ParseException("Attempted to parse reduction node from empty YAML list: " + yamlNode);
		} else if (yamlList.size() == 1) {
			RetrievalParser.logger.warning("Parsing reduction node from YAML list with only one element: " + yamlNode);
		}
		
		List<RetrievalNode> innerNodes = new ArrayList<>(yamlList.size());
		for (YAMLNode innerYAMLNode : yamlList) {
			innerNodes.add(RetrievalParser.instance().parse(innerYAMLNode, knownContextType));
		}
		
		return constructor.apply(innerNodes);
		
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
