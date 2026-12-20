package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.EqualsAndHashCode;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.MultiProgress;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;

@EqualsAndHashCode(callSuper = true)
public class OrNode extends ReductionNode {
	
	public OrNode(List<RetrievalNode> innerNodes) {
		super(innerNodes);
	}
	
	@Override
	public Optional<Object> reduce(Stream<Optional<Object>> innerValueStream) {
		return Optional.of(innerValueStream.map(innerValue -> (Boolean) innerValue.orElse(false)).reduce(false, Boolean::logicalOr));
	}
	
	@Override
	public Progress reduceProgress(Stream<Progress> innerProgresses) {
		List<Progress> progressesList = innerProgresses.collect(Collectors.toList());
		if (progressesList.contains(null) || progressesList.isEmpty()) {
			return null;
		}
		if (progressesList.size() == 1) {
			return progressesList.get(0);
		}
		return MultiProgress.withoutName(progressesList);
	}
	
	public static OrNode parse(YAMLNode yamlNode, Optional<Class<?>> knownContextType) throws ParseException {
		return ReductionNode.parse(yamlNode, knownContextType, OrNode::new);
	}
	
	@Override
	public String getFormattedStringName() {
		return "or";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
