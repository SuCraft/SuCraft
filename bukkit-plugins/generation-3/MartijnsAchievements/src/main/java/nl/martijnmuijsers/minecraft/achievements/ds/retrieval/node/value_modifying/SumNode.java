package nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.value_modifying;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.EqualsAndHashCode;
import nl.martijnmuijsers.minecraft.achievements.achievement.progress.Progress;
import nl.martijnmuijsers.minecraft.achievements.ds.retrieval.node.RetrievalNode;
import nl.martijnmuijsers.util.exception.ParseException;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;
import nl.martijnmuijsers.util.math.LongOrDouble;

@EqualsAndHashCode(callSuper = true)
public class SumNode extends ReductionNode {
	
	public SumNode(List<RetrievalNode> innerNodes) {
		super(innerNodes);
	}
	
	@Override
	public Optional<Object> reduce(Stream<Optional<Object>> innerValueStream) {
		return Optional.of(innerValueStream.flatMap(innerValue -> innerValue.map(LongOrDouble::fromObject).stream()).reduce(LongOrDouble.ZERO, LongOrDouble::add));
	}
	
	@Override
	public Progress reduceProgress(Stream<Progress> innerProgresses) {
		return Progress.sum(innerProgresses.collect(Collectors.toList()));
	}
	
	public static SumNode parse(YAMLNode yamlNode, Optional<Class<?>> knownContextType) throws ParseException {
		return ReductionNode.parse(yamlNode, knownContextType, SumNode::new);
	}
	
	@Override
	public String getFormattedStringName() {
		return "sum";
	}
	
	@Override
	public String toString() {
		return super.toString();
	}
	
}
