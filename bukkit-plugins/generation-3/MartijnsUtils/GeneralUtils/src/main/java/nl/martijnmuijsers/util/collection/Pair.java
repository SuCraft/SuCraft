package nl.martijnmuijsers.util.collection;

import java.util.AbstractMap.SimpleEntry;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.json.JSONObject;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.Accessors;

@Value@Accessors(fluent = true)@RequiredArgsConstructor
public class Pair<A, B> {
	
	A first;
	B second;
	
	public Pair(Entry<A, B> entry) {
		this(entry.getKey(), entry.getValue());
	}
	
	public <A2> Pair<A2, B> applyFirst(Function<A, A2> function) {
		return new Pair<>(function.apply(first), second);
	}
	
	public <B2> Pair<A, B2> applySecond(Function<B, B2> function) {
		return new Pair<>(first, function.apply(second));
	}
	
	public <A2, B2> Pair<A2, B2> apply(Function<A, A2> aFunction, Function<B, B2> bFunction) {
		return applyFirst(aFunction).applySecond(bFunction);
	}
	
	public Entry<A, B> toEntry() {
		return new SimpleEntry<>(first, second);
	}
	
	public JSONObject toJSON(String aKey, String bKey) {
		JSONObject json = new JSONObject();
		json.put(aKey, first());
		json.put(bKey, second());
		return json;
	}
	
	public static <A, B> void putAll(List<Pair<A, B>> pairs, Map<A, B> map) {
		for (Pair<A, B> pair : pairs) {
			map.put(pair.first(), pair.second());
		}
	}
	
	public static <A, B> Set<Pair<A, B>> pairSet(Map<A, B> map) {
		Set<Pair<A, B>> pairs = new HashSet<>();
		map.entrySet().stream().map(Pair::new).forEach(pairs::add);
		return pairs;
	}
	
	public static <A, B, A2> Function<Pair<A, B>, Pair<A2, B>> mapFirst(Function<A, A2> function) {
		return pair -> pair.applyFirst(function);
	}
	
	public static <A, B, B2> Function<Pair<A, B>, Pair<A, B2>> mapSecond(Function<B, B2> function) {
		return pair -> pair.applySecond(function);
	}
	
	public static <A, B, A2, B2> Function<Pair<A, B>, Pair<A2, B2>> map(Function<A, A2> aFunction, Function<B, B2> bFunction) {
		return pair -> pair.apply(aFunction, bFunction);
	}
	
	public static <A, B> Collector<Pair<A, B>, ?, Map<A, B>> toMapCollector() {
		return Collectors.toMap(Pair::first, Pair::second);
	}
	
	public static <A, B> Comparator<Pair<A, B>> comparator(Comparator<A> firstComparator, Comparator<B> secondComparator, boolean firstFirst) {
		return (pair1, pair2) -> {
			int firstCompare;
			if (firstFirst) {
				firstCompare = firstComparator.compare(pair1.first(), pair2.first());
			} else {
				firstCompare = secondComparator.compare(pair1.second(), pair2.second());
			}
			if (firstCompare != 0) {
				return firstCompare;
			}
			if (firstFirst) {
				return secondComparator.compare(pair1.second(), pair2.second());
			}
			return firstComparator.compare(pair1.first(), pair2.first());
		};
	}
	
	public static <A extends Comparable<A>, B extends Comparable<B>> Comparator<Pair<A, B>> naturalOrderComparator(boolean firstFirst) {
		return comparator((a1, a2) -> a1.compareTo(a2), (b1, b2) -> b1.compareTo(b2), firstFirst);
	}
	
}
