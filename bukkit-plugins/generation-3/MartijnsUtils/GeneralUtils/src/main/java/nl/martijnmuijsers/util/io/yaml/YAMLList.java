package nl.martijnmuijsers.util.io.yaml;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.Value;
import lombok.experimental.Delegate;
import lombok.experimental.NonFinal;
import nl.martijnmuijsers.util.collection.ImmutableList;

@NonFinal@Value
public class YAMLList implements YAMLNode, Iterable<YAMLNode> {
	
	public interface ImmutableListSelfImplemented<E> {
		
		public Stream<E> stream();
		
	}
	
	@Delegate(types=ImmutableList.class, excludes=ImmutableListSelfImplemented.class)
	List<? extends YAMLNode> list;
    
    public Stream<? extends YAMLNode> stream() {
    	return list.stream();
    }
	
	/**
	 * @return null if not of the given type
	 */
	public <T> T get(int index, Class<T> type) {
		return getOptional(index, type).orElse(null);
	}
	
	@SuppressWarnings("unchecked")
	public <T> Optional<T> getOptional(int index, Class<T> type) {
		return Optional.of(get(index)).filter(type::isInstance).map(obj -> (T) obj);
	}
	
	@Override
	public String toString() {
		return list.toString();
	}
	
	@Override
	public YAMLList merge(YAMLNode otherYAMLNode) {
		if (!(otherYAMLNode instanceof YAMLList)) {
			throw new IllegalArgumentException("Attempted to merge YAML list with another type of YAML node");
		}
		return new YAMLList(Stream.concat(stream(), ((YAMLList) otherYAMLNode).stream()).collect(Collectors.toList()));
	}
	
	@Override
	public String toFormattedString(int tabs) {
		StringBuilder stringBuilder = new StringBuilder("");
		for (YAMLNode element : this) {
			for (int i = 0; i < tabs; i++) {
				stringBuilder.append("  ");
			}
			stringBuilder.append("-\n");
			stringBuilder.append(element.toFormattedString(tabs + 1));
		}
		return stringBuilder.toString();
	}
	
}
